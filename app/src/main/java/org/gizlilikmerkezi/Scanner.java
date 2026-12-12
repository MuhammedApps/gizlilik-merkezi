package org.gizlilikmerkezi;

import android.app.AppOpsManager;
import android.app.admin.DevicePolicyManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ServiceInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import org.gizlilikmerkezi.core.AppFacts;
import org.gizlilikmerkezi.core.Diff;
import org.gizlilikmerkezi.core.PermGroup;
import org.gizlilikmerkezi.core.RiskEngine;
import org.gizlilikmerkezi.core.TrackerDb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Yüklü uygulamaları yalnızca yerel PackageManager verisiyle inceler. Ağ erişimi yoktur. */
public final class Scanner {
    private Scanner() {
    }

    public static final class AppInfo {
        public AppFacts f = new AppFacts();
        public String label = "", pkg = "", versionName = "", installer;
        public int versionCode, targetSdk;
        public long firstInstall, lastUpdate;
        public boolean system;
        public RiskEngine.Assessment risk;

        public boolean granted(String groupId) {
            return f.hasGroup(groupId);
        }

        /** Verilen gruptaki verilmiş izinlerin okunur adları. */
        public List<String> grantedLabels(String groupId) {
            List<String> l = new ArrayList<String>();
            PermGroup g = PermGroup.byId(groupId);
            if (g == null) return l;
            for (String p : g.perms) if (f.granted.contains(p)) l.add(PermGroup.label(p));
            return l;
        }

        public List<String> requestedOnlyLabels(String groupId) {
            List<String> l = new ArrayList<String>();
            PermGroup g = PermGroup.byId(groupId);
            if (g == null) return l;
            for (String p : g.perms) if (f.requested.contains(p) && !f.granted.contains(p)) l.add(PermGroup.label(p));
            return l;
        }
    }

    public static final class ScanData {
        public final List<AppInfo> apps = new ArrayList<AppInfo>();
        public final Map<String, AppInfo> byPkg = new HashMap<String, AppInfo>();
        public long time;
        public Set<String> a11yPkgs = new HashSet<String>();
        public Set<String> listenerPkgs = new HashSet<String>();
        public Set<String> adminPkgs = new HashSet<String>();
        public final List<AppInfo> overlayApps = new ArrayList<AppInfo>();
        public final List<AppInfo> installerApps = new ArrayList<AppInfo>();
        public final List<AppInfo> usageApps = new ArrayList<AppInfo>();
        public final List<AppInfo> sideloaded = new ArrayList<AppInfo>();

        public List<AppInfo> userApps() {
            List<AppInfo> l = new ArrayList<AppInfo>();
            for (AppInfo a : apps) if (!a.system) l.add(a);
            return l;
        }

        public int count(int level, boolean userOnly) {
            int n = 0;
            for (AppInfo a : apps) if ((!userOnly || !a.system) && a.risk.level == level) n++;
            return n;
        }

        public int trackerApps() {
            int n = 0;
            for (AppInfo a : apps) if (!a.system && !a.f.trackers.isEmpty()) n++;
            return n;
        }

        public Map<String, Diff.AppSnap> snapshot() {
            Map<String, Diff.AppSnap> m = new HashMap<String, Diff.AppSnap>();
            for (AppInfo a : apps) {
                if (a.system) continue;
                Set<String> g = new HashSet<String>();
                for (PermGroup pg : PermGroup.ALL) if (a.f.hasGroup(pg.id)) g.add(pg.id);
                m.put(a.pkg, new Diff.AppSnap(a.label, g));
            }
            return m;
        }
    }

    public interface Callback {
        void done(ScanData d);
    }

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile ScanData cache;
    private static boolean running;
    private static final List<Callback> waiting = new ArrayList<Callback>();

    public static ScanData cached() {
        return cache;
    }

    public static void invalidate() {
        cache = null;
    }

    /** Arka planda tarar; sonuç ana iş parçacığında iletilir. Önbellek 5 dakika geçerlidir. */
    public static void get(final Context ctx, boolean force, Callback cb) {
        final Context app = ctx.getApplicationContext();
        ScanData c = cache;
        if (!force && c != null && System.currentTimeMillis() - c.time < 5 * 60 * 1000L) {
            cb.done(c);
            return;
        }
        synchronized (waiting) {
            waiting.add(cb);
            if (running) return;
            running = true;
        }
        EXEC.execute(new Runnable() {
            public void run() {
                ScanData d;
                try {
                    d = scan(app);
                } catch (Throwable t) {
                    d = new ScanData();
                    d.time = System.currentTimeMillis();
                }
                cache = d;
                final ScanData result = d;
                final List<Callback> cbs;
                synchronized (waiting) {
                    cbs = new ArrayList<Callback>(waiting);
                    waiting.clear();
                    running = false;
                }
                MAIN.post(new Runnable() {
                    public void run() {
                        for (Callback k : cbs) k.done(result);
                    }
                });
            }
        });
    }

    private static Set<String> pkgsFromSetting(Context c, String key) {
        Set<String> out = new HashSet<String>();
        try {
            String s = Settings.Secure.getString(c.getContentResolver(), key);
            if (s == null || s.length() == 0) return out;
            for (String part : s.split(":")) {
                ComponentName cn = ComponentName.unflattenFromString(part);
                if (cn != null) out.add(cn.getPackageName());
            }
        } catch (Throwable t) {
            // okunamadı
        }
        return out;
    }

    private static int category(ApplicationInfo ai) {
        try {
            return ai.getClass().getField("category").getInt(ai);
        } catch (Throwable t) {
            return -1;
        }
    }

    private static boolean opAllowed(AppOpsManager aom, String op, int uid, String pkg) {
        if (aom == null) return false;
        try {
            return aom.checkOpNoThrow(op, uid, pkg) == AppOpsManager.MODE_ALLOWED;
        } catch (Throwable t) {
            return false;
        }
    }

    public static ScanData scan(Context c) {
        PackageManager pm = c.getPackageManager();
        ScanData d = new ScanData();
        d.time = System.currentTimeMillis();
        d.a11yPkgs = pkgsFromSetting(c, "enabled_accessibility_services");
        d.listenerPkgs = pkgsFromSetting(c, "enabled_notification_listeners");
        try {
            DevicePolicyManager dpm = (DevicePolicyManager) c.getSystemService(Context.DEVICE_POLICY_SERVICE);
            List<ComponentName> admins = dpm == null ? null : dpm.getActiveAdmins();
            if (admins != null) for (ComponentName cn : admins) d.adminPkgs.add(cn.getPackageName());
        } catch (Throwable t) {
            // okunamadı
        }
        AppOpsManager aom = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
        List<ApplicationInfo> installed;
        try {
            installed = pm.getInstalledApplications(0);
        } catch (Throwable t) {
            installed = new ArrayList<ApplicationInfo>();
        }
        int full = PackageManager.GET_PERMISSIONS | PackageManager.GET_ACTIVITIES | PackageManager.GET_SERVICES
                | PackageManager.GET_RECEIVERS | PackageManager.GET_PROVIDERS | PackageManager.GET_META_DATA;
        for (ApplicationInfo ai : installed) {
            try {
                if (ai.packageName.equals(c.getPackageName())) continue;
                PackageInfo pi;
                try {
                    pi = pm.getPackageInfo(ai.packageName, full);
                } catch (Throwable t) {
                    pi = pm.getPackageInfo(ai.packageName, PackageManager.GET_PERMISSIONS);
                }
                AppInfo a = new AppInfo();
                a.pkg = ai.packageName;
                CharSequence lbl = pm.getApplicationLabel(ai);
                a.label = lbl == null ? a.pkg : lbl.toString();
                a.versionName = pi.versionName == null ? "" : pi.versionName;
                a.versionCode = pi.versionCode;
                a.targetSdk = ai.targetSdkVersion;
                a.firstInstall = pi.firstInstallTime;
                a.lastUpdate = pi.lastUpdateTime;
                boolean sys = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0 && (ai.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0;
                a.system = sys;
                try {
                    a.installer = pm.getInstallerPackageName(a.pkg);
                } catch (Throwable t) {
                    a.installer = null;
                }
                AppFacts f = a.f;
                f.pkg = a.pkg;
                f.label = a.label;
                f.system = sys;
                f.category = category(ai);
                if (pi.requestedPermissions != null) {
                    for (int i = 0; i < pi.requestedPermissions.length; i++) {
                        String p = pi.requestedPermissions[i];
                        f.requested.add(p);
                        int fl = pi.requestedPermissionsFlags != null && i < pi.requestedPermissionsFlags.length ? pi.requestedPermissionsFlags[i] : 0;
                        if ((fl & PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0) f.granted.add(p);
                    }
                }
                f.accessibilityOn = d.a11yPkgs.contains(a.pkg);
                f.notifListenerOn = d.listenerPkgs.contains(a.pkg);
                f.deviceAdmin = d.adminPkgs.contains(a.pkg);
                if (f.requested.contains(PermGroup.OVERLAY)) f.overlayAllowed = opAllowed(aom, "android:system_alert_window", ai.uid, a.pkg);
                if (f.requested.contains(PermGroup.INSTALL)) f.installUnknownAllowed = opAllowed(aom, "android:request_install_packages", ai.uid, a.pkg);
                if (f.requested.contains(PermGroup.USAGE)) f.usageAccessAllowed = opAllowed(aom, "android:get_usage_stats", ai.uid, a.pkg);

                List<String> comps = new ArrayList<String>();
                if (pi.activities != null) for (ActivityInfo x : pi.activities) comps.add(x.name);
                if (pi.receivers != null) for (ActivityInfo x : pi.receivers) comps.add(x.name);
                if (pi.services != null) for (ServiceInfo x : pi.services) comps.add(x.name);
                if (pi.providers != null) for (ProviderInfo x : pi.providers) comps.add(x.name);
                List<String> metaKeys = new ArrayList<String>();
                if (pi.applicationInfo != null && pi.applicationInfo.metaData != null) {
                    Bundle b = pi.applicationInfo.metaData;
                    metaKeys.addAll(b.keySet());
                }
                f.trackers.addAll(TrackerDb.match(comps, metaKeys));
                a.risk = RiskEngine.assess(f);
                d.apps.add(a);
                d.byPkg.put(a.pkg, a);
                if (f.overlayAllowed) d.overlayApps.add(a);
                if (f.installUnknownAllowed) d.installerApps.add(a);
                if (f.usageAccessAllowed) d.usageApps.add(a);
                if (!sys && a.installer == null) d.sideloaded.add(a);
            } catch (Throwable t) {
                // tek bir uygulama okunamazsa diğerlerine devam edilir
            }
        }
        Collections.sort(d.apps, new Comparator<AppInfo>() {
            public int compare(AppInfo x, AppInfo y) {
                if (x.risk.score != y.risk.score) return y.risk.score - x.risk.score;
                return x.label.compareToIgnoreCase(y.label);
            }
        });
        return d;
    }

    // ---------- Anlık görüntü karşılaştırma ----------

    /** Yeni taramayı kayıtlı görüntüyle karşılaştırır, olayları saklar. İlk çalıştırmada yalnızca taban çizgisi oluşturur. */
    public static List<Diff.Event> record(Store st, ScanData d) {
        Map<String, Diff.AppSnap> cur = d.snapshot();
        Map<String, Diff.AppSnap> old = st.snapshot();
        List<Diff.Event> ev = new ArrayList<Diff.Event>();
        if (old != null && !old.isEmpty()) {
            ev = Diff.compare(old, cur, d.time);
            st.addEvents(ev);
        }
        st.saveSnapshot(cur);
        return ev;
    }

    // ---------- Kullanım erişimi (isteğe bağlı) ----------

    public static boolean usageAccessGranted(Context c) {
        try {
            AppOpsManager aom = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
            int mode = aom.checkOpNoThrow("android:get_usage_stats", android.os.Process.myUid(), c.getPackageName());
            if (mode == AppOpsManager.MODE_DEFAULT) {
                return c.checkCallingOrSelfPermission("android.permission.PACKAGE_USAGE_STATS") == PackageManager.PERMISSION_GRANTED;
            }
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Paket → son kullanım zamanı (yalnızca kullanıcı Kullanım erişimi verdiyse dolu). */
    public static Map<String, Long> lastUsed(Context c) {
        Map<String, Long> m = new LinkedHashMap<String, Long>();
        if (!usageAccessGranted(c)) return m;
        try {
            UsageStatsManager u = (UsageStatsManager) c.getSystemService(Context.USAGE_STATS_SERVICE);
            long now = System.currentTimeMillis();
            List<UsageStats> l = u.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, now - 14L * 86400000L, now);
            if (l != null) {
                for (UsageStats s : l) {
                    Long old = m.get(s.getPackageName());
                    if (s.getLastTimeUsed() > 0 && (old == null || old < s.getLastTimeUsed())) m.put(s.getPackageName(), s.getLastTimeUsed());
                }
            }
        } catch (Throwable t) {
            // okunamadı
        }
        return m;
    }
}
