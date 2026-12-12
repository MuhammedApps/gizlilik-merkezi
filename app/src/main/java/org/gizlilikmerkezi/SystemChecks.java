package org.gizlilikmerkezi;

import android.app.KeyguardManager;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.Settings;

import org.gizlilikmerkezi.core.Fmt;
import org.gizlilikmerkezi.core.NetRules;
import org.gizlilikmerkezi.core.Status;

import java.net.InetAddress;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;

/** Gerçek cihaz verisine dayalı güvenlik ve ağ kontrolleri. Ölçülemeyen her durum UNKNOWN döner. */
public final class SystemChecks {
    private SystemChecks() {
    }

    public static final class Check {
        public final String id, group, title;
        public Status status;
        public String detail = "";
        public String actionLabel;
        public Intent[] action;
        public final List<String> items = new ArrayList<String>();

        Check(String id, String group, String title, Status st, String detail) {
            this.id = id;
            this.group = group;
            this.title = title;
            this.status = st;
            this.detail = detail;
        }

        Check action(String label, Intent[] a) {
            this.actionLabel = label;
            this.action = a;
            return this;
        }
    }

    private static List<String> labels(Set<String> pkgs, Scanner.ScanData d, boolean skipSystem) {
        List<String> out = new ArrayList<String>();
        for (String p : pkgs) {
            Scanner.AppInfo a = d == null ? null : d.byPkg.get(p);
            if (a != null && skipSystem && a.system) continue;
            out.add(a != null ? a.label + "  (" + p + ")" : p);
        }
        Collections.sort(out);
        return out;
    }

    private static List<String> appLabels(List<Scanner.AppInfo> apps, boolean skipSystem) {
        List<String> out = new ArrayList<String>();
        for (Scanner.AppInfo a : apps) if (!(skipSystem && a.system)) out.add(a.label + "  (" + a.pkg + ")");
        Collections.sort(out);
        return out;
    }

    private static Integer globalInt(Context c, String k) {
        try {
            int v = Settings.Global.getInt(c.getContentResolver(), k, Integer.MIN_VALUE);
            return v == Integer.MIN_VALUE ? null : v;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Integer secureInt(Context c, String k) {
        try {
            int v = Settings.Secure.getInt(c.getContentResolver(), k, Integer.MIN_VALUE);
            return v == Integer.MIN_VALUE ? null : v;
        } catch (Throwable t) {
            return null;
        }
    }

    public static List<Check> security(Context c, Scanner.ScanData d) {
        List<Check> l = new ArrayList<Check>();
        long now = System.currentTimeMillis();
        final String G1 = "Cihaz koruması", G2 = "Özel erişimler", G3 = "Uygulama yükleme", G4 = "Gizlilik ayarları";

        // Ekran kilidi
        try {
            KeyguardManager km = (KeyguardManager) c.getSystemService(Context.KEYGUARD_SERVICE);
            boolean secure = km.isDeviceSecure();
            l.add(new Check("lock", G1, "Ekran kilidi", secure ? Status.OK : Status.FAIL,
                    secure ? "Cihazın PIN, parola, desen veya biyometrik bir kilitle korunuyor."
                            : "Ekran kilidi yok. Telefonunu bulan herkes verilerine erişebilir.")
                    .action("Ekran kilidi ayarla", Intents.setLock()));
        } catch (Throwable t) {
            l.add(new Check("lock", G1, "Ekran kilidi", Status.UNKNOWN, "Okunamadı."));
        }
        // Depolama şifreleme
        try {
            DevicePolicyManager dpm = (DevicePolicyManager) c.getSystemService(Context.DEVICE_POLICY_SERVICE);
            int s = dpm.getStorageEncryptionStatus();
            Status st = (s == 3 || s == 5) ? Status.OK : s == 1 ? Status.FAIL : s == 2 ? Status.INFO : Status.UNKNOWN;
            String dt = (s == 3 || s == 5) ? "Depolama şifrelenmiş."
                    : s == 1 ? "Depolama şifreli değil." : s == 2 ? "Şifreleme etkinleştiriliyor." : "Şifreleme durumu bu cihazda raporlanmıyor.";
            l.add(new Check("encryption", G1, "Depolama şifreleme", st, dt));
        } catch (Throwable t) {
            l.add(new Check("encryption", G1, "Depolama şifreleme", Status.UNKNOWN, "Okunamadı."));
        }
        // Güvenlik yaması
        long patch = Fmt.parsePatch(Build.VERSION.SECURITY_PATCH);
        Status ps = NetRules.patchStatus(patch, now);
        String pd = patch <= 0 ? "Güvenlik yaması tarihi okunamadı."
                : "Yama düzeyi: " + Fmt.day(patch) + " (" + NetRules.patchAgeDays(patch, now) + " gün önce)."
                + (ps == Status.OK ? "" : " Üreticiden güncelleme gelip gelmediğini kontrol et.");
        l.add(new Check("patch", G1, "Android güvenlik güncellemesi", ps, pd).action("Sistem güncellemesi", Intents.systemUpdate()));
        // Sürüm
        int sdk = Build.VERSION.SDK_INT;
        Status vs = NetRules.androidVersionStatus(sdk);
        l.add(new Check("version", G1, "Android sürümü", vs, "Android " + NetRules.androidName(sdk) + " (API " + sdk + "). "
                + (vs == Status.OK ? "Güncel sürümlerden biri."
                : "Güvenlik desteğinin sürdüğünü üreticinin duyurularından doğrula; eski sürümler yeni açıklara karşı korumasız kalabilir.")));
        // Play Protect
        Integer pp = globalInt(c, "package_verifier_enable");
        Status pst = pp == null ? Status.UNKNOWN : pp == 1 ? Status.OK : Status.FAIL;
        l.add(new Check("protect", G3, "Google Play Protect", pst,
                pp == null ? "Durum bu cihazda okunamadı (Google Play hizmetleri olmayabilir). Elle kontrol et."
                        : pp == 1 ? "Uygulama doğrulama açık."
                        : "Uygulama doğrulama kapalı. Play Protect'i açman önerilir.")
                .action("Play Protect'i aç", Intents.playProtect()));
        // Bilinmeyen kaynaklar
        Check unk = new Check("unknown", G3, "Bilinmeyen uygulama yükleme izni",
                d == null ? Status.UNKNOWN : d.installerApps.isEmpty() ? Status.OK : Status.WARN,
                d == null ? "Taranamadı." : d.installerApps.isEmpty() ? "Başka uygulama yükleyebilen yetkili uygulama bulunamadı."
                        : d.installerApps.size() + " uygulama diğer uygulamaları yükleme yetkisine sahip:");
        if (d != null) unk.items.addAll(appLabels(d.installerApps, false));
        l.add(unk.action("Ayarlara git", Intents.unknownSources()));
        Check side = new Check("sideload", G3, "Mağaza dışı yüklenmiş uygulamalar",
                d == null ? Status.UNKNOWN : d.sideloaded.isEmpty() ? Status.OK : Status.INFO,
                d == null ? "Taranamadı." : d.sideloaded.isEmpty() ? "Yükleyici bilgisi boş olan kullanıcı uygulaması yok."
                        : d.sideloaded.size() + " uygulamanın yükleyici (mağaza) bilgisi yok. Bunlar APK ile elle veya adb ile yüklenmiş olabilir; bilmediklerini incele:");
        if (d != null) {
            List<String> s = appLabels(d.sideloaded, true);
            side.items.addAll(s.size() > 25 ? s.subList(0, 25) : s);
        }
        l.add(side);
        // Erişilebilirlik
        Check a11y = new Check("a11y", G2, "Erişilebilirlik hizmetleri", Status.OK, "Etkin üçüncü taraf erişilebilirlik hizmeti yok.");
        List<String> al = labels(d == null ? java.util.Collections.<String>emptySet() : d.a11yPkgs, d, true);
        if (!al.isEmpty()) {
            a11y.status = Status.WARN;
            a11y.detail = "Bu hizmetler ekranı okuyabilir ve senin adına dokunabilir. Tanımıyorsan kapat:";
            a11y.items.addAll(al);
        }
        l.add(a11y.action("Erişilebilirlik ayarları", Intents.accessibility()));
        // Bildirim erişimi
        Check nl = new Check("listener", G2, "Bildirim erişimi olan uygulamalar", Status.OK, "Bildirimlerini okuyabilen üçüncü taraf uygulama yok.");
        List<String> nll = labels(d == null ? java.util.Collections.<String>emptySet() : d.listenerPkgs, d, true);
        if (!nll.isEmpty()) {
            nl.status = Status.WARN;
            nl.detail = "Bu uygulamalar tüm bildirimlerini (doğrulama kodları dahil) okuyabilir:";
            nl.items.addAll(nll);
        }
        l.add(nl.action("Bildirim erişimi ayarları", Intents.notificationListeners()));
        // Cihaz yöneticisi
        Check da = new Check("admin", G2, "Cihaz yöneticisi uygulamaları", Status.OK, "Etkin üçüncü taraf cihaz yöneticisi yok.");
        List<String> dl = labels(d == null ? java.util.Collections.<String>emptySet() : d.adminPkgs, d, true);
        if (!dl.isEmpty()) {
            da.status = Status.INFO;
            da.detail = "Bu uygulamalar ekran kilidi ve cihaz ayarları üzerinde yetkili (kurumsal/uzaktan silme uygulamaları normal olabilir):";
            da.items.addAll(dl);
        }
        l.add(da.action("Güvenlik ayarları", Intents.security()));
        // Overlay
        Check ov = new Check("overlay", G2, "Diğer uygulamaların üzerinde çizim", Status.OK, "İzin verilmiş üçüncü taraf uygulama bulunamadı.");
        List<String> ol = d == null ? new ArrayList<String>() : appLabels(d.overlayApps, true);
        if (!ol.isEmpty()) {
            ov.status = Status.INFO;
            ov.detail = "Bu uygulamalar diğer uygulamaların üstüne çizim yapabilir (sohbet balonları gibi meşru kullanımlar vardır):";
            ov.items.addAll(ol);
        }
        l.add(ov.action("Ayarlara git", Intents.overlay()));
        // Kullanım erişimi
        Check ua = new Check("usage", G2, "Kullanım erişimi", Status.OK, "Kullanım erişimi verilmiş üçüncü taraf uygulama bulunamadı.");
        List<String> ul = d == null ? new ArrayList<String>() : appLabels(d.usageApps, true);
        if (!ul.isEmpty()) {
            ua.status = Status.INFO;
            ua.detail = "Bu uygulamalar hangi uygulamayı ne zaman kullandığını görebilir:";
            ua.items.addAll(ul);
        }
        l.add(ua.action("Ayarlara git", Intents.usageAccess()));
        // Geliştirici seçenekleri / USB hata ayıklama
        Integer dev = globalInt(c, "development_settings_enabled");
        Integer adb = globalInt(c, "adb_enabled");
        Status ds = adb != null && adb == 1 ? Status.WARN : dev != null && dev == 1 ? Status.INFO : (dev == null && adb == null) ? Status.UNKNOWN : Status.OK;
        String dd = adb != null && adb == 1 ? "USB hata ayıklama açık. Bilgisayara bağlandığında cihazına tam erişim sağlanabilir; kullanmıyorsan kapat."
                : dev != null && dev == 1 ? "Geliştirici seçenekleri açık; USB hata ayıklama kapalı."
                : ds == Status.UNKNOWN ? "Okunamadı." : "Geliştirici seçenekleri kapalı.";
        l.add(new Check("developer", G1, "Geliştirici seçenekleri / USB hata ayıklama", ds, dd).action("Geliştirici seçenekleri", Intents.developer()));
        // Ekran zaman aşımı
        try {
            long to = Settings.System.getLong(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, -1);
            Status ts = NetRules.lockTimeoutStatus(to);
            l.add(new Check("timeout", G1, "Otomatik ekran kapanma süresi", ts,
                    to <= 0 ? "Okunamadı." : "Ekran " + (to >= 60000 ? (to / 60000) + " dk" : (to / 1000) + " sn")
                            + " sonra kapanır. " + (ts == Status.WARN ? "Daha kısa bir süre (≤ 1 dk) kilitli kalmayı hızlandırır." : "")));
        } catch (Throwable t) {
            l.add(new Check("timeout", G1, "Otomatik ekran kapanma süresi", Status.UNKNOWN, "Okunamadı."));
        }
        // Kilit ekranı bildirimleri
        Integer show = secureInt(c, "lock_screen_show_notifications");
        Integer priv = secureInt(c, "lock_screen_allow_private_notifications");
        Status ns;
        String nd;
        if (show == null && priv == null) {
            ns = Status.UNKNOWN;
            nd = "Bu cihazda okunamadı. Ayarlar → Bildirimler → Kilit ekranı bölümünden hassas içeriği gizlemeni öneririz.";
        } else if (show != null && show == 0) {
            ns = Status.OK;
            nd = "Kilit ekranında bildirim gösterilmiyor.";
        } else if (priv != null && priv == 0) {
            ns = Status.OK;
            nd = "Kilit ekranında hassas bildirim içeriği gizli.";
        } else {
            ns = Status.WARN;
            nd = "Kilit ekranında bildirim içerikleri (mesajlar, doğrulama kodları) görünebilir.";
        }
        l.add(new Check("lockscreen", G4, "Kilit ekranı bildirimleri", ns, nd).action("Bildirim ayarları", Intents.notificationSettings()));
        return l;
    }

    // ---------------- Ağ ----------------

    public static final class NetInfo {
        public String type = "Bağlantı yok";
        public boolean connected, wifi, cellular, vpn, ethernet;
        public boolean locationGranted;
        public String ssid, security, band, ip, bssid;
        public int rssi = Integer.MIN_VALUE, linkSpeed = -1, freq = -1;
        public final List<String> dns = new ArrayList<String>();
        public String privateMode, privateHost, proxy;
        public boolean privateActive;
        public int userCerts = -1;
    }

    private static boolean has(NetworkCapabilities nc, int transport) {
        return nc != null && nc.hasTransport(transport);
    }

    public static NetInfo netInfo(Context c) {
        NetInfo n = new NetInfo();
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network act = cm.getActiveNetwork();
            if (act != null) {
                NetworkCapabilities nc = cm.getNetworkCapabilities(act);
                n.connected = nc != null && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                LinkProperties lp = cm.getLinkProperties(act);
                if (lp != null) {
                    for (InetAddress a : lp.getDnsServers()) n.dns.add(a.getHostAddress());
                    try {
                        n.privateActive = (Boolean) lp.getClass().getMethod("isPrivateDnsActive").invoke(lp);
                        n.privateHost = (String) lp.getClass().getMethod("getPrivateDnsServerName").invoke(lp);
                    } catch (Throwable t) {
                        // API 28 öncesi
                    }
                }
            }
            Network[] all = cm.getAllNetworks();
            for (Network nw : all) {
                NetworkCapabilities nc = cm.getNetworkCapabilities(nw);
                if (nc == null) continue;
                if (has(nc, NetworkCapabilities.TRANSPORT_VPN)) n.vpn = true;
                else if (nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    if (has(nc, NetworkCapabilities.TRANSPORT_WIFI)) n.wifi = true;
                    if (has(nc, NetworkCapabilities.TRANSPORT_CELLULAR)) n.cellular = true;
                    if (has(nc, NetworkCapabilities.TRANSPORT_ETHERNET)) n.ethernet = true;
                }
            }
            StringBuilder sb = new StringBuilder();
            if (n.wifi) sb.append("Wi-Fi");
            if (n.cellular) sb.append(sb.length() > 0 ? " + " : "").append("Mobil veri");
            if (n.ethernet) sb.append(sb.length() > 0 ? " + " : "").append("Ethernet");
            if (n.vpn) sb.append(sb.length() > 0 ? " + " : "").append("VPN");
            n.type = sb.length() == 0 ? (n.connected ? "Bağlı" : "Bağlantı yok") : sb.toString();
            try {
                Object px = ConnectivityManager.class.getMethod("getDefaultProxy").invoke(cm);
                if (px != null) {
                    Object host = px.getClass().getMethod("getHost").invoke(px);
                    Object port = px.getClass().getMethod("getPort").invoke(px);
                    if (host != null && host.toString().length() > 0) n.proxy = host + ":" + port;
                }
            } catch (Throwable t) {
                // okunamadı
            }
        } catch (Throwable t) {
            // ağ bilgisi okunamadı
        }
        try {
            n.privateMode = Settings.Global.getString(c.getContentResolver(), "private_dns_mode");
            if (n.privateHost == null || n.privateHost.length() == 0) n.privateHost = Settings.Global.getString(c.getContentResolver(), "private_dns_specifier");
        } catch (Throwable t) {
            // okunamadı
        }
        n.locationGranted = c.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") == PackageManager.PERMISSION_GRANTED;
        if (n.wifi) {
            try {
                WifiManager wm = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                WifiInfo wi = wm.getConnectionInfo();
                if (wi != null) {
                    String s = wi.getSSID();
                    if (s != null && !s.equals("<unknown ssid>") && !s.equals("0x")) {
                        n.ssid = s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2 ? s.substring(1, s.length() - 1) : s;
                    }
                    n.bssid = wi.getBSSID();
                    n.rssi = wi.getRssi();
                    n.linkSpeed = wi.getLinkSpeed();
                    n.ip = NetRules.ipv4(wi.getIpAddress());
                    try {
                        n.freq = (Integer) wi.getClass().getMethod("getFrequency").invoke(wi);
                    } catch (Throwable t) {
                        n.freq = -1;
                    }
                    if (n.freq > 0) n.band = NetRules.band(n.freq);
                    if (n.locationGranted && n.bssid != null) {
                        List<ScanResult> res = wm.getScanResults();
                        if (res != null) {
                            for (ScanResult r : res) {
                                if (n.bssid.equalsIgnoreCase(r.BSSID)) {
                                    n.security = NetRules.wifiSecurity(r.capabilities);
                                    break;
                                }
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                // izin yok veya okunamadı
            }
        }
        try {
            KeyStore ks = KeyStore.getInstance("AndroidCAStore");
            ks.load(null, null);
            int cnt = 0;
            Enumeration<String> en = ks.aliases();
            while (en.hasMoreElements()) if (en.nextElement().startsWith("user:")) cnt++;
            n.userCerts = cnt;
        } catch (Throwable t) {
            n.userCerts = -1;
        }
        return n;
    }

    public static List<Check> network(Context c, NetInfo n) {
        List<Check> l = new ArrayList<Check>();
        final String G = "Ağ durumu";
        l.add(new Check("conn", G, "Bağlantı türü", n.connected ? Status.INFO : Status.UNKNOWN,
                n.connected ? n.type : "Şu anda internet bağlantısı yok veya okunamadı."));
        if (n.wifi) {
            Status ws = NetRules.wifiStatus(n.security);
            String det;
            if (n.security != null) {
                det = (n.ssid != null ? "“" + n.ssid + "” ağı: " : "") + n.security + " güvenliği. "
                        + (ws == Status.OK ? "Modern ve şifreli bir ağ."
                        : ws == Status.WARN ? "Eski WPA protokolü; modem ayarlarında WPA2/WPA3'e geç."
                        : n.security.equals("Açık") ? "Parolasız açık ağ: trafiğin başkalarınca izlenebilir. Hassas işlem yapma veya VPN kullan."
                        : "WEP kolayca kırılır; ağı kullanma/modemi güncelle.");
            } else if (!n.locationGranted) {
                det = "Wi-Fi güvenlik türü okunamadı: Android, ağ bilgilerini okumak için konum izni ister. İsteğe bağlı olarak izin verebilirsin; uygulama konumunu kullanmaz ve kaydetmez.";
            } else {
                det = "Güvenlik türü okunamadı (konum servisi kapalı olabilir veya tarama sonucu yok).";
            }
            l.add(new Check("wifi", G, "Wi-Fi güvenliği", ws, det).action("Wi-Fi ayarları", Intents.wifi()));
        }
        boolean openWifi = n.wifi && n.security != null && NetRules.wifiStatus(n.security) == Status.FAIL;
        Status vs = n.vpn ? Status.OK : openWifi ? Status.WARN : Status.INFO;
        l.add(new Check("vpn", G, "VPN bağlantısı", vs,
                n.vpn ? "Etkin bir VPN bağlantısı var."
                        : openWifi ? "Açık Wi-Fi'dasın ve VPN etkin değil. Hassas işlemler için VPN kullanman önerilir."
                        : "VPN etkin değil. Her zaman gerekli değildir; açık ağlarda ve hassas işlemlerde faydalıdır.")
                .action("VPN ayarları", Intents.vpn()));
        Status ds = NetRules.privateDnsStatus(n.privateMode);
        String dd = "Özel DNS: " + NetRules.privateDnsLabel(n.privateMode, n.privateHost) + ". "
                + (ds == Status.WARN ? "DNS sorguların şifresiz gidiyor; Özel DNS açman önerilir."
                : ds == Status.INFO ? "Android sunucu destekliyorsa otomatik şifreler. Belirli bir sağlayıcı seçerek şifrelemeyi garanti edebilirsin."
                : ds == Status.UNKNOWN ? "Okunamadı." : "DNS sorguların şifreli (DNS-over-TLS) gidiyor.");
        if (!n.dns.isEmpty()) dd += " DNS sunucusu: " + n.dns.get(0);
        l.add(new Check("dns", G, "Özel DNS", ds, dd).action("Ağ ayarları", Intents.privateDns()));
        l.add(new Check("proxy", G, "HTTP proxy", n.proxy != null ? Status.WARN : Status.OK,
                n.proxy != null ? "Bir proxy tanımlı (" + n.proxy + "). Tanımadığın bir proxy trafiğini görebilir."
                        : "Sistem düzeyinde proxy tanımlı değil."));
        Status cs = n.userCerts < 0 ? Status.UNKNOWN : n.userCerts == 0 ? Status.OK : Status.WARN;
        l.add(new Check("certs", G, "Kullanıcı sertifikaları", cs,
                n.userCerts < 0 ? "Okunamadı."
                        : n.userCerts == 0 ? "Kullanıcı tarafından yüklenmiş güvenilir CA sertifikası yok."
                        : n.userCerts + " kullanıcı sertifikası yüklü. Tanımadığın bir sertifika şifreli trafiğinin izlenmesine olanak verebilir."));
        return l;
    }
}
