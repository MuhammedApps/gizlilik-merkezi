package org.gizlilikmerkezi;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.gizlilikmerkezi.core.Diff;
import org.gizlilikmerkezi.core.Fmt;
import org.gizlilikmerkezi.core.Guides;
import org.gizlilikmerkezi.core.NetRules;
import org.gizlilikmerkezi.core.PermGroup;
import org.gizlilikmerkezi.core.Status;
import org.gizlilikmerkezi.core.TrackerDb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Gizlilik panosu, ağ gizliliği, güvenlik kontrolü, takipçi analizi, kişisel veri ve uyarılar. */
public final class Screens2 {
    private Screens2() {
    }

    // ============================================================ Gizlilik panosu
    public static final class Dashboard extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Gizlilik panosu";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Kamera, mikrofon ve konuma hangi uygulamaların erişebildiğini gör."));
            p.addView(Ui.button(a, "Android gizlilik panosunu aç", 0, new Runnable() {
                public void run() {
                    a.open(Intents.privacyDashboard());
                }
            }));
            LinearLayout limit = Ui.card(a);
            limit.addView(Ui.row(a, Ui.iconBox(a, "info", Ui.INFO), "Neden sistem panosu?",
                    "Android, bir uygulamanın başka uygulamaların kamera/mikrofon/konum erişim geçmişini okumasına izin vermez. Anlık ve geçmiş erişimleri yalnızca sistemin kendi panosu (Android 12+) gösterir. Aşağıda ölçülebilen bilgiler yer alır.", null, null));
            p.addView(limit);
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    draw(a, h, d);
                }
            });
            return p;
        }

        private void draw(final MainActivity a, LinearLayout h, Scanner.ScanData d) {
            h.addView(section(a, "Erişim yetkisi olan uygulamalar"));
            String[] ids = {"camera", "mic", "location"};
            LinearLayout cards = Ui.card(a);
            for (final String id : ids) {
                final PermGroup g = PermGroup.byId(id);
                int user = 0, sys = 0, bg = 0;
                for (Scanner.AppInfo ap : d.apps) {
                    if (!ap.granted(id)) continue;
                    if (ap.system) sys++;
                    else user++;
                    if (id.equals("location") && !ap.system && ap.f.has(PermGroup.BG_LOCATION)) bg++;
                }
                String sub = user + " kullanıcı uygulaması" + (sys > 0 ? ", " + sys + " sistem uygulaması" : "")
                        + (id.equals("location") ? "  •  " + bg + " tanesi arka planda" : "");
                cards.addView(Ui.row(a, Ui.iconBox(a, g.icon, user > 0 ? Ui.WARN : Ui.ACCENT), g.title, sub, Ui.chevron(a), new Runnable() {
                    public void run() {
                        a.push(new Screens.GroupApps(id));
                    }
                }));
            }
            h.addView(cards);

            h.addView(section(a, "Son kullanılan hassas izinli uygulamalar"));
            LinearLayout lastCard = Ui.card(a);
            final Map<String, Long> used = Scanner.lastUsed(a);
            if (!Scanner.usageAccessGranted(a)) {
                lastCard.addView(Ui.body(a, "Uygulamaların son kullanım zamanını göstermek için Android'in isteğe bağlı ‘Kullanım erişimi’ iznine ihtiyaç var. Bu izin yalnızca bu cihazda okunur, hiçbir yere gönderilmez."));
                lastCard.addView(Ui.button(a, "Kullanım erişimi ver (isteğe bağlı)", 1, new Runnable() {
                    public void run() {
                        a.open(Intents.usageAccess());
                    }
                }));
            } else {
                final List<Scanner.AppInfo> rows = new ArrayList<Scanner.AppInfo>();
                for (Scanner.AppInfo ap : d.apps) {
                    if (ap.system || !used.containsKey(ap.pkg)) continue;
                    if (ap.granted("camera") || ap.granted("mic") || ap.granted("location")) rows.add(ap);
                }
                Collections.sort(rows, new Comparator<Scanner.AppInfo>() {
                    public int compare(Scanner.AppInfo x, Scanner.AppInfo y) {
                        return used.get(y.pkg).compareTo(used.get(x.pkg));
                    }
                });
                if (rows.isEmpty()) {
                    lastCard.addView(Ui.muted(a, "Son 14 günde kullanılan, kamera/mikrofon/konum izinli uygulama bulunamadı."));
                } else {
                    long now = System.currentTimeMillis();
                    for (int i = 0; i < Math.min(rows.size(), 12); i++) {
                        Scanner.AppInfo ap = rows.get(i);
                        StringBuilder sb = new StringBuilder("Son kullanım: " + Fmt.ago(used.get(ap.pkg), now) + "  •  ");
                        boolean first = true;
                        for (String id : ids) {
                            if (ap.granted(id)) {
                                sb.append(first ? "" : ", ").append(PermGroup.byId(id).title);
                                first = false;
                            }
                        }
                        lastCard.addView(appRow(a, ap, sb.toString(), false));
                    }
                }
                lastCard.addView(Widgets.note(a, "Bu liste uygulamanın ne zaman AÇILDIĞINI gösterir; kamera, mikrofon veya konuma gerçekten ne zaman eriştiğini göstermez."));
            }
            h.addView(lastCard);

            h.addView(section(a, "Hassas izin değişiklik geçmişi"));
            LinearLayout hist = Ui.card(a);
            List<Diff.Event> ev = a.store.events();
            if (ev.isEmpty()) {
                hist.addView(Ui.muted(a, "Henüz değişiklik kaydı yok. Uygulama her taramada izinleri karşılaştırır; yeni izin, yeni veya kaldırılan uygulama burada listelenir."));
            } else {
                long now = System.currentTimeMillis();
                for (int i = ev.size() - 1, n = 0; i >= 0 && n < 25; i--, n++) {
                    Diff.Event e = ev.get(i);
                    String ic = e.type == Diff.GAINED ? "warning" : e.type == Diff.INSTALLED ? "download" : e.type == Diff.LOST ? "check" : "trash";
                    int col = e.type == Diff.GAINED ? Ui.WARN : e.type == Diff.LOST ? Ui.ACCENT : Ui.INFO;
                    hist.addView(Ui.row(a, Ui.iconBox(a, ic, col), e.describe(), Fmt.date(e.time) + "  (" + Fmt.ago(e.time, now) + ")", null, null));
                }
            }
            h.addView(hist);
            h.addView(guideCard(a, Guides.INDICATORS));
        }
    }

    // ============================================================ Ağ gizliliği
    public static final class Network extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Ağ gizliliği";
        }

        public View build(final MainActivity a) {
            LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Wi-Fi, VPN ve DNS durumunu gerçek cihaz verisiyle gör. Bu uygulama ağ trafiğini izleyemez; yalnızca ayarlarını okur."));
            SystemChecks.NetInfo ni = SystemChecks.netInfo(a);
            List<SystemChecks.Check> checks = SystemChecks.network(a, ni);

            LinearLayout wifi = Ui.card(a);
            wifi.addView(Ui.h2(a, "Bağlantı bilgileri"));
            wifi.addView(info(a, "Bağlantı", ni.type));
            if (ni.wifi) {
                wifi.addView(info(a, "Wi-Fi adı", ni.ssid != null ? ni.ssid : "okunamadı (konum izni gerekir)"));
                wifi.addView(info(a, "Güvenlik", ni.security != null ? ni.security : "okunamadı"));
                if (ni.band != null) wifi.addView(info(a, "Bant", ni.band));
                if (ni.rssi != Integer.MIN_VALUE && ni.rssi < 0) wifi.addView(info(a, "Sinyal", ni.rssi + " dBm (" + NetRules.rssiLabel(ni.rssi) + ")"));
                if (ni.linkSpeed > 0) wifi.addView(info(a, "Bağlantı hızı", ni.linkSpeed + " Mbps"));
                if (ni.ip != null && !ni.ip.equals("0.0.0.0")) wifi.addView(info(a, "Yerel IP", ni.ip));
            }
            wifi.addView(info(a, "VPN", ni.vpn ? "Etkin" : "Etkin değil"));
            wifi.addView(info(a, "DNS sunucusu", ni.dns.isEmpty() ? "okunamadı" : ni.dns.get(0)));
            wifi.addView(info(a, "Özel DNS", NetRules.privateDnsLabel(ni.privateMode, ni.privateHost)));
            p.addView(wifi);

            if (ni.wifi && !ni.locationGranted) {
                LinearLayout loc = Ui.card(a);
                loc.addView(Ui.body(a, "Android, Wi-Fi adını ve güvenlik türünü okumak için konum izni ister. İzin isteğe bağlıdır; Gizlilik Merkezi konumunu kullanmaz, saklamaz ve internete bağlanamaz."));
                loc.addView(Ui.button(a, "Konum izni ver (isteğe bağlı)", 1, new Runnable() {
                    public void run() {
                        a.requestPerms(new String[]{"android.permission.ACCESS_FINE_LOCATION"}, new Runnable() {
                            public void run() {
                                a.reload();
                            }
                        });
                    }
                }));
                p.addView(loc);
            }

            p.addView(section(a, "Ağ güvenliği kontrolleri"));
            for (SystemChecks.Check c : checks) p.addView(checkCard(a, c));

            p.addView(section(a, "Ağ güvenliği kontrol listesi"));
            p.addView(Screens3.checklistCard(a, org.gizlilikmerkezi.core.Checklists.NETWORK));
            p.addView(guideCard(a, Guides.WIFI_RISKS));
            p.addView(guideCard(a, Guides.VPN));
            p.addView(guideCard(a, Guides.DNS));
            p.addView(guideCard(a, Guides.INTERNET_PRIVACY));
            return p;
        }

        private View info(MainActivity a, String k, String v) {
            LinearLayout r = Ui.hbox(a);
            r.setPadding(0, Ui.dp(5), 0, Ui.dp(5));
            r.addView(Ui.text(a, k, 13, Ui.MUTED, false), new LinearLayout.LayoutParams(Ui.dp(116), Ui.WRAP));
            r.addView(Ui.text(a, v, 13.5f, Ui.TEXT, false), new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
            return r;
        }
    }

    // ============================================================ Güvenlik kontrolü
    public static final class Security extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Güvenlik kontrolü";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Telefonunun güvenlik ayarlarını gerçek verilerle kontrol et. ‘Ölçülemedi’ yazan satırlar bu cihazda okunamayan ayarlardır; elle kontrol et."));
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    List<SystemChecks.Check> list = SystemChecks.security(a, d);
                    int ok = 0, warn = 0, fail = 0, unk = 0;
                    for (SystemChecks.Check c : list) {
                        if (c.status == Status.OK) ok++;
                        else if (c.status == Status.WARN) warn++;
                        else if (c.status == Status.FAIL) fail++;
                        else if (c.status == Status.UNKNOWN) unk++;
                    }
                    LinearLayout sum = Ui.card(a);
                    sum.addView(statRow(a, statCell(a, String.valueOf(ok), "iyi", Ui.ACCENT), statCell(a, String.valueOf(warn), "dikkat", Ui.WARN),
                            statCell(a, String.valueOf(fail), "riskli", Ui.DANGER), statCell(a, String.valueOf(unk), "ölçülemedi", Ui.MUTED)));
                    h.addView(sum);
                    String group = "";
                    for (SystemChecks.Check c : list) {
                        if (!c.group.equals(group)) {
                            group = c.group;
                            h.addView(section(a, group));
                        }
                        h.addView(checkCard(a, c));
                    }
                }
            });
            p.addView(section(a, "Güvenlik kontrol listesi"));
            p.addView(Screens3.checklistCard(a, org.gizlilikmerkezi.core.Checklists.PRIVACY));
            p.addView(guideCard(a, Guides.SAFE_INSTALL));
            return p;
        }
    }

    // ============================================================ Takipçi analizi
    public static final class Trackers extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Takipçi analizi";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Uygulamalara gömülü bilinen reklam ve analitik SDK'larını yerel imza listesiyle ara. " + TrackerDb.size() + " bilinen takipçi imzası kullanılır."));
            LinearLayout ad = Ui.card(a);
            ad.addView(Ui.h2(a, "Reklam kimliği ve reklam takibi"));
            ad.addView(Ui.body(a, "Reklam kimliğin, uygulamalar arasında seni tanıyan sıfırlanabilir bir numaradır. Silmek veya kişiselleştirmeyi kapatmak için sistem ayarlarına git."));
            ad.addView(Ui.button(a, "Reklam ayarlarını aç", 0, new Runnable() {
                public void run() {
                    a.open(Intents.adsSettings());
                }
            }));
            p.addView(ad);
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    draw(a, h, d);
                }
            });
            p.addView(guideCard(a, Guides.AD_ID));
            p.addView(guideCard(a, Guides.TRACKING));
            LinearLayout src = Ui.card(a);
            src.addView(Ui.h2(a, Guides.TRUSTED_SOURCES.title));
            src.addView(Ui.body(a, Guides.TRUSTED_SOURCES.intro));
            String[][] links = {{"Exodus Privacy", "https://exodus-privacy.eu.org"}, {"TrackerControl", "https://trackercontrol.org"},
                    {"DuckDuckGo Uygulama İzleme Koruması", "https://spreadprivacy.com/introducing-app-tracking-protection/"}, {"F-Droid", "https://f-droid.org"}};
            for (int i = 0; i < links.length; i++) {
                final String url = links[i][1];
                src.addView(Ui.button(a, links[i][0] + " ↗", 1, new Runnable() {
                    public void run() {
                        a.open(Intents.web(url));
                    }
                }));
            }
            p.addView(src);
            p.addView(guideCard(a, Guides.LIMITS));
            return p;
        }

        private void draw(final MainActivity a, LinearLayout h, Scanner.ScanData d) {
            final Map<String, List<Scanner.AppInfo>> byTracker = new LinkedHashMap<String, List<Scanner.AppInfo>>();
            final Map<String, TrackerDb.Tracker> info = new LinkedHashMap<String, TrackerDb.Tracker>();
            Map<String, Integer> byCat = new LinkedHashMap<String, Integer>();
            int withTr = 0;
            for (Scanner.AppInfo ap : d.apps) {
                if (ap.system || ap.f.trackers.isEmpty()) continue;
                withTr++;
                for (TrackerDb.Tracker t : ap.f.trackers) {
                    List<Scanner.AppInfo> l = byTracker.get(t.name);
                    if (l == null) {
                        l = new ArrayList<Scanner.AppInfo>();
                        byTracker.put(t.name, l);
                        info.put(t.name, t);
                    }
                    l.add(ap);
                    Integer c = byCat.get(t.category);
                    byCat.put(t.category, c == null ? 1 : c + 1);
                }
            }
            LinearLayout sum = Ui.card(a);
            sum.addView(statRow(a, statCell(a, String.valueOf(withTr), "takipçili uygulama", Ui.WARN),
                    statCell(a, String.valueOf(byTracker.size()), "farklı takipçi", Ui.TEXT),
                    statCell(a, String.valueOf(d.userApps().size() - withTr), "imza bulunmayan", Ui.ACCENT)));
            h.addView(sum);
            if (byTracker.isEmpty()) {
                LinearLayout c = Ui.card(a);
                c.addView(Ui.body(a, "Kullanıcı uygulamalarında bilinen bir takipçi imzası bulunamadı. Bu, takipçi olmadığını kanıtlamaz."));
                h.addView(c);
                return;
            }
            h.addView(section(a, "Kategoriler"));
            LinearLayout cats = Ui.card(a);
            for (Map.Entry<String, Integer> e : byCat.entrySet()) {
                cats.addView(Ui.row(a, null, e.getKey() + "  (" + e.getValue() + " eşleşme)", TrackerDb.categoryInfo(e.getKey()), null, null));
            }
            h.addView(cats);
            h.addView(section(a, "En yaygın takipçiler"));
            List<String> names = new ArrayList<String>(byTracker.keySet());
            Collections.sort(names, new Comparator<String>() {
                public int compare(String x, String y) {
                    return byTracker.get(y).size() - byTracker.get(x).size();
                }
            });
            LinearLayout list = Ui.card(a);
            for (int i = 0; i < Math.min(names.size(), 20); i++) {
                final String n = names.get(i);
                list.addView(Ui.row(a, Ui.iconBox(a, "fingerprint", Ui.WARN), n, info.get(n).category + "  •  " + byTracker.get(n).size() + " uygulama",
                        Ui.chevron(a), new Runnable() {
                    public void run() {
                        a.push(new TrackerApps(n));
                    }
                }));
            }
            h.addView(list);
        }
    }

    public static final class TrackerApps extends Screen {
        private final String tracker;

        public TrackerApps(String t) {
            this.tracker = t;
        }

        public String title() {
            return tracker;
        }

        public View build(final MainActivity a) {
            LinearLayout p = page(a);
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    LinearLayout card = Ui.card(a);
                    int n = 0;
                    for (Scanner.AppInfo ap : d.apps) {
                        if (ap.system) continue;
                        for (TrackerDb.Tracker t : ap.f.trackers) {
                            if (t.name.equals(tracker)) {
                                card.addView(appRow(a, ap, ap.pkg, false));
                                n++;
                            }
                        }
                    }
                    if (n == 0) card.addView(Ui.muted(a, "Bu takipçiyi içeren uygulama bulunamadı."));
                    h.addView(card);
                }
            });
            return p;
        }
    }

    // ============================================================ Kişisel veri
    public static final class PersonalData extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Kişisel veri";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Panon, fotoğrafların, dosyaların, kişilerin ve bildirimlerinle ilgili gizlilik durumun."));
            p.addView(section(a, "Pano (clipboard)"));
            LinearLayout clip = Ui.card(a);
            clip.addView(Ui.body(a, "Kopyaladığın parola veya kod panoda kalır. Bu düğme panonun içeriğini siler."));
            clip.addView(Ui.button(a, "Panoyu şimdi temizle", 0, new Runnable() {
                public void run() {
                    a.clearClipboard();
                }
            }));
            p.addView(clip);
            p.addView(guideCard(a, Guides.CLIPBOARD));

            p.addView(section(a, "Fotoğraf, dosya ve kişi erişimi"));
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    String[] ids = {"media", "files", "contacts", "calendar", "sms"};
                    LinearLayout c = Ui.card(a);
                    for (final String id : ids) {
                        PermGroup g = PermGroup.byId(id);
                        int n = 0;
                        for (Scanner.AppInfo ap : d.apps) if (!ap.system && ap.granted(id)) n++;
                        int all = 0;
                        for (Scanner.AppInfo ap : d.apps) if (!ap.system && ap.f.has(PermGroup.ALL_FILES)) all++;
                        String sub = n + " kullanıcı uygulamasının erişimi var" + (id.equals("files") && all > 0 ? "  •  " + all + " tanesi tüm dosyalara erişebilir" : "");
                        c.addView(Ui.row(a, Ui.iconBox(a, g.icon, n > 0 ? Ui.WARN : Ui.ACCENT), g.title, sub, Ui.chevron(a), new Runnable() {
                            public void run() {
                                a.push(new Screens.GroupApps(id));
                            }
                        }));
                    }
                    h.addView(c);
                }
            });

            p.addView(section(a, "Bildirim gizliliği"));
            final LinearLayout nHost = Ui.vbox(a);
            p.addView(nHost);
            withScan(a, nHost, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    for (SystemChecks.Check c : SystemChecks.security(a, d)) {
                        if (c.id.equals("lockscreen") || c.id.equals("listener")) h.addView(checkCard(a, c));
                    }
                }
            });
            p.addView(guideCard(a, Guides.NOTIF_PRIVACY));
            p.addView(guideCard(a, Guides.SCREEN_RECORD));
            p.addView(guideCard(a, Guides.PERSONAL_DATA));
            return p;
        }
    }

    // ============================================================ Takip ve erişim uyarıları
    public static final class Alerts extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Takip ve erişim uyarıları";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Yeni yüklenen uygulamalar, değişen hassas izinler ve riskli izin birleşimleri."));
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    draw(a, h, d);
                }
            });
            p.addView(guideCard(a, Guides.INDICATORS));
            return p;
        }

        private void draw(final MainActivity a, LinearLayout h, Scanner.ScanData d) {
            long now = System.currentTimeMillis();
            h.addView(section(a, "Yeni yüklenen uygulamalar (son 14 gün)"));
            LinearLayout nc = Ui.card(a);
            List<Scanner.AppInfo> fresh = new ArrayList<Scanner.AppInfo>();
            for (Scanner.AppInfo ap : d.apps) if (!ap.system && ap.firstInstall >= now - 14L * 86400000L) fresh.add(ap);
            Collections.sort(fresh, new Comparator<Scanner.AppInfo>() {
                public int compare(Scanner.AppInfo x, Scanner.AppInfo y) {
                    return x.firstInstall < y.firstInstall ? 1 : -1;
                }
            });
            if (fresh.isEmpty()) nc.addView(Ui.muted(a, "Son 14 günde yeni uygulama yüklenmedi."));
            for (Scanner.AppInfo ap : fresh) nc.addView(appRow(a, ap, "Yüklendi: " + Fmt.ago(ap.firstInstall, now) + "  •  risk " + ap.risk.levelLabel(), true));
            h.addView(nc);

            h.addView(section(a, "Hassas izin değişiklikleri (son 30 gün)"));
            LinearLayout ec = Ui.card(a);
            int n = 0;
            List<Diff.Event> ev = a.store.events();
            for (int i = ev.size() - 1; i >= 0 && n < 30; i--) {
                Diff.Event e = ev.get(i);
                if (e.time < now - 30L * 86400000L) continue;
                if (e.type == Diff.GAINED || e.type == Diff.LOST) {
                    ec.addView(Ui.row(a, Ui.iconBox(a, e.type == Diff.GAINED ? "warning" : "check", e.type == Diff.GAINED ? Ui.WARN : Ui.ACCENT),
                            e.describe(), Fmt.ago(e.time, now), null, null));
                    n++;
                }
            }
            if (n == 0) ec.addView(Ui.muted(a, "Kayıtlı izin değişikliği yok. Değişiklikler, bir önceki taramaya göre bulunur."));
            h.addView(ec);

            h.addView(section(a, "Riskli izin birleşimleri"));
            LinearLayout rc = Ui.card(a);
            int shown = 0;
            for (final Scanner.AppInfo ap : d.apps) {
                if (ap.system) continue;
                String worst = null;
                int sev = 0;
                for (org.gizlilikmerkezi.core.RiskEngine.Warning w : ap.risk.warnings) {
                    if (w.severity >= 2 && w.severity > sev) {
                        sev = w.severity;
                        worst = w.title;
                    }
                }
                if (worst == null) continue;
                if (shown++ >= 15) break;
                rc.addView(appRow(a, ap, worst, true));
            }
            if (shown == 0) rc.addView(Ui.muted(a, "Belirgin riskli birleşim bulunmadı."));
            h.addView(rc);

            h.addView(section(a, "Özel erişimler"));
            LinearLayout sc = Ui.card(a);
            int sp = 0;
            for (SystemChecks.Check c : SystemChecks.security(a, d)) {
                if ((c.id.equals("a11y") || c.id.equals("listener") || c.id.equals("admin") || c.id.equals("overlay") || c.id.equals("unknown")) && c.status != Status.OK) {
                    sc.addView(Ui.row(a, Ui.iconBox(a, "warning", Ui.statusColor(c.status)), c.title, c.items.size() + " uygulama", null, null));
                    sp++;
                }
            }
            if (sp == 0) sc.addView(Ui.muted(a, "Dikkat gerektiren özel erişim bulunmadı."));
            h.addView(sc);
        }
    }
}
