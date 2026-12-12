package org.gizlilikmerkezi;

import java.io.ByteArrayInputStream;
import java.security.SecureRandom;
import java.util.*;
import org.gizlilikmerkezi.core.*;

/** Bağımlılıksız mini test koşucusu: `tools/run-tests.sh` ile çalışır. */
public class CoreTests {
    static int pass = 0, fail = 0;

    static void check(boolean cond, String name) {
        if (cond) pass++;
        else {
            fail++;
            System.out.println("BAŞARISIZ: " + name);
        }
    }

    static void eq(Object a, Object b, String name) {
        boolean ok = a == null ? b == null : a.equals(b);
        if (!ok) System.out.println("   beklenen=" + b + " bulunan=" + a);
        check(ok, name);
    }

    public static void main(String[] args) throws Exception {
        permGroups();
        risk();
        score();
        trackers();
        passwords();
        urls();
        hashing();
        fmt();
        diff();
        reports();
        content();
        netRules();
        codec();
        System.out.println("Geçen: " + pass + "  Kalan: " + fail);
        if (fail > 0) System.exit(1);
    }

    static void permGroups() {
        check(PermGroup.ALL.size() == 12, "12 izin grubu");
        eq(PermGroup.forPermission("android.permission.CAMERA").id, "camera", "CAMERA→camera");
        eq(PermGroup.forPermission("android.permission.READ_SMS").id, "sms", "READ_SMS→sms");
        eq(PermGroup.forPermission("android.permission.BLUETOOTH_SCAN").id, "nearby", "BT→nearby");
        eq(PermGroup.forPermission("android.permission.POST_NOTIFICATIONS").id, "notif", "notif");
        check(PermGroup.forPermission("android.permission.INTERNET") == null, "INTERNET grup dışı");
        eq(PermGroup.label("android.permission.CAMERA"), "Kamera", "etiket");
        eq(PermGroup.label("x.y.UNKNOWN_PERM"), "UNKNOWN_PERM", "bilinmeyen etiket");
        Set<String> seen = new HashSet<String>();
        for (PermGroup g : PermGroup.ALL) for (String p : g.perms) check(seen.add(p), "yinelenen izin yok " + p);
    }

    static AppFacts facts(String label, String... granted) {
        AppFacts f = new AppFacts();
        f.label = label;
        f.pkg = "x." + label;
        for (String g : granted) {
            f.granted.add(g);
            f.requested.add(g);
        }
        return f;
    }

    static boolean hasWarn(RiskEngine.Assessment a, String title) {
        for (RiskEngine.Warning w : a.warnings) if (w.title.equals(title)) return true;
        return false;
    }

    static void risk() {
        RiskEngine.Assessment a = RiskEngine.assess(facts("temiz"));
        eq(a.level, RiskEngine.LOW, "izinsiz uygulama düşük");
        eq(a.score, 0, "izinsiz skor 0");

        AppFacts f = facts("Mesajlar", "android.permission.READ_SMS", "android.permission.READ_CONTACTS", "android.permission.CAMERA",
                "android.permission.RECORD_AUDIO", "android.permission.ACCESS_FINE_LOCATION", PermGroup.BG_LOCATION);
        a = RiskEngine.assess(f);
        check(hasWarn(a, "SMS okuma yetkisi"), "SMS uyarısı");
        check(hasWarn(a, "Arka planda konum erişimi"), "arka plan konum uyarısı");
        check(hasWarn(a, "Kamera, mikrofon ve konum bir arada"), "üçlü kombinasyon");
        check(hasWarn(a, "Kişiler + mesaj/arama kaydı"), "kişi+sms");
        check(a.level >= RiskEngine.MEDIUM, "çok izinli uygulama ≥ orta: " + a.score);

        f = facts("Bir Oyun", "android.permission.READ_SMS");
        f.category = AppFacts.CAT_GAME;
        check(hasWarn(RiskEngine.assess(f), "Beklenmedik olabilir"), "oyun+SMS beklenmedik");
        f.category = AppFacts.CAT_SOCIAL;
        check(!hasWarn(RiskEngine.assess(f), "Beklenmedik olabilir"), "sosyal+SMS beklenmedik değil");

        f = facts("Fener Pro", "android.permission.ACCESS_FINE_LOCATION");
        check(hasWarn(RiskEngine.assess(f), "Basit araç için fazla izin"), "fener+konum");
        f = facts("Fener Pro", "android.permission.CAMERA");
        check(!hasWarn(RiskEngine.assess(f), "Basit araç için fazla izin"), "fener+kamera sorun değil");
        check(RiskEngine.isSimpleTool("Hesap Makinesi Plus"), "hesap makinesi basit araç");
        check(!RiskEngine.isSimpleTool("Banka Uygulaması"), "banka basit araç değil");

        f = facts("Erişim");
        f.accessibilityOn = true;
        f.overlayAllowed = true;
        a = RiskEngine.assess(f);
        eq(a.level, RiskEngine.HIGH, "erişilebilirlik+overlay yüksek: skor " + a.score);
        AppFacts only = facts("Sadece erişim");
        only.accessibilityOn = true;
        eq(RiskEngine.assess(only).level, RiskEngine.MEDIUM, "yalnız erişilebilirlik orta");
        check(hasWarn(a, "Erişilebilirlik + diğer uygulamaların üzerinde çizim"), "a11y+overlay uyarısı");
        f.notifListenerOn = true;
        a = RiskEngine.assess(f);
        eq(a.level, RiskEngine.HIGH, "a11y+overlay+listener yüksek");

        f = facts("Takipçili", "android.permission.ACCESS_COARSE_LOCATION");
        f.trackers.addAll(TrackerDb.match(Arrays.asList("com.google.android.gms.ads.AdActivity"), null));
        check(hasWarn(RiskEngine.assess(f), "Konum + reklam SDK'sı"), "konum+reklam");
        check(RiskEngine.assess(f).score <= 100, "skor ≤100");

        f = facts("Sistem");
        for (PermGroup g : PermGroup.ALL) f.granted.add(g.perms[0]);
        f.granted.add(PermGroup.BG_LOCATION);
        f.granted.add(PermGroup.ALL_FILES);
        f.accessibilityOn = f.deviceAdmin = f.notifListenerOn = true;
        check(RiskEngine.assess(f).score == 100, "skor tavanı 100");
    }

    static void score() {
        ScoreCalc.Input in = new ScoreCalc.Input();
        in.checklistTotal = 10;
        in.checklistDone = 10;
        ScoreCalc.Result r = ScoreCalc.compute(in);
        eq(r.score, 100, "kusursuz puan");
        in.secFail = 2;
        in.secWarn = 1;
        in.highRiskApps = 3;
        in.mediumRiskApps = 4;
        in.trackerApps = 6;
        in.netFail = 1;
        in.netWarn = 1;
        in.checklistDone = 5;
        r = ScoreCalc.compute(in);
        // 20 + 4 + 9 + 4 + 3 + 8 + 3 + 5 = 56
        eq(r.score, 44, "kesintili puan");
        eq(r.band, "Riskli", "bant riskli");
        in.secFail = 10;
        in.highRiskApps = 100;
        in.netFail = 10;
        in.secWarn = 10;
        in.netWarn = 10;
        in.mediumRiskApps = 100;
        in.trackerApps = 100;
        in.checklistDone = 0;
        r = ScoreCalc.compute(in);
        check(r.score >= 0, "puan negatif olmaz");
        eq(ScoreCalc.band(90), "Çok iyi", "bant 90");
        eq(ScoreCalc.band(70), "İyi", "bant 70");
        eq(ScoreCalc.band(50), "Geliştirilebilir", "bant 50");
    }

    static void trackers() {
        List<TrackerDb.Tracker> m = TrackerDb.match(Arrays.asList(
                "com.google.android.gms.ads.AdActivity", "com.facebook.FacebookActivity", "com.example.MainActivity",
                "com.appsflyer.SingleInstallBroadcastReceiver", "io.sentry.android.core.SentryInitProvider"), null);
        Set<String> names = new HashSet<String>();
        for (TrackerDb.Tracker t : m) names.add(t.name);
        check(names.contains("Google AdMob / Google Ads"), "AdMob bulundu");
        check(names.contains("Facebook SDK"), "Facebook bulundu");
        check(names.contains("AppsFlyer"), "AppsFlyer bulundu");
        check(names.contains("Sentry"), "Sentry bulundu");
        eq(names.size(), 4, "yalnızca 4 takipçi");
        eq(TrackerDb.match(Arrays.asList("com.google.android.gms.adsfake.X", "com.example.ads.Foo"), null).size(), 0, "yanlış pozitif yok");
        eq(TrackerDb.match(null, Arrays.asList("com.google.android.gms.ads.APPLICATION_ID")).size(), 1, "meta-data eşleşmesi");
        eq(TrackerDb.match(Arrays.asList("com.google.firebase.analytics.Foo", "com.google.android.gms.measurement.AppMeasurementService"), null).size(), 1, "aynı takipçi tekrarsız");
        check(TrackerDb.size() > 50, "imza sayısı > 50");
        for (TrackerDb.Tracker t : TrackerDb.all()) check(TrackerDb.categoryInfo(t.category).length() > 10, "kategori açıklaması " + t.name);
    }

    static void passwords() {
        SecureRandom r = new SecureRandom();
        for (int i = 0; i < 200; i++) {
            String p = PasswordTools.generate(16, true, true, true, true, false, r);
            eq(p.length(), 16, "uzunluk 16");
            check(p.matches(".*[a-z].*") && p.matches(".*[A-Z].*") && p.matches(".*[0-9].*") && p.matches(".*[^A-Za-z0-9].*"), "her sınıftan karakter: " + p);
        }
        String amb = PasswordTools.generate(64, true, true, true, false, true, r);
        check(!amb.matches(".*[O0oIl1].*"), "belirsiz karakter yok: " + amb);
        check(PasswordTools.generate(10, false, false, false, false, false, r) == null, "seçim yoksa null");
        eq(PasswordTools.generate(2, true, true, true, true, false, r).length(), 4, "uzunluk sınıf sayısına yükseltilir");
        String digits = PasswordTools.generate(12, false, false, true, false, false, r);
        check(digits.matches("[0-9]{12}"), "yalnız rakam");
        Set<String> uniq = new HashSet<String>();
        for (int i = 0; i < 100; i++) uniq.add(PasswordTools.generate(20, true, true, true, true, false, r));
        eq(uniq.size(), 100, "çıktılar benzersiz");

        eq(PasswordTools.evaluate("123456").score, 0, "123456 çok zayıf");
        eq(PasswordTools.evaluate("password").score, 0, "password çok zayıf");
        eq(PasswordTools.evaluate("Galatasaray1905").score <= 1, true, "takım adı zayıf");
        eq(PasswordTools.evaluate("P@ssw0rd").score, 0, "leet parola çok zayıf");
        check(PasswordTools.evaluate("abc12345").score <= 1, "ardışık zayıf");
        check(PasswordTools.evaluate("mavi-kedi-tren-12-bulut-kalem").score >= 3, "parola cümlesi güçlü");
        check(PasswordTools.evaluate("Zx9#qL!v2Rm@8wPt").score == 4, "rastgele parola çok güçlü: " + PasswordTools.evaluate("Zx9#qL!v2Rm@8wPt").bits);
        eq(PasswordTools.evaluate("").label, "Boş", "boş parola");
        check(PasswordTools.evaluate("aaaaaaaaaaaa").score <= 1, "tekrar eden zayıf");
        check(PasswordTools.evaluate("Zx9#qL!v2Rm@8wPt").bits > PasswordTools.evaluate("Zx9#qL").bits, "uzun > kısa");
        eq(PasswordTools.crackTime(0), "anında", "kırma süresi anında");
        eq(PasswordTools.crackTime(100), "milyarlarca yıl", "kırma süresi milyarlarca yıl");
        check(PasswordTools.crackTime(50).endsWith("gün") || PasswordTools.crackTime(50).endsWith("saat") || PasswordTools.crackTime(50).endsWith("ay") || PasswordTools.crackTime(50).endsWith("dakika"), "orta süre: " + PasswordTools.crackTime(50));
    }

    static boolean hasFinding(UrlChecker.Result r, String part) {
        for (UrlChecker.Finding f : r.findings) if (f.text.contains(part)) return true;
        return false;
    }

    static void urls() {
        UrlChecker.Result r = UrlChecker.check("https://www.turkiye.gov.tr/giris");
        eq(r.level, 0, "resmî e-Devlet temiz: " + r.verdict + r.findings.size());
        eq(r.host, "www.turkiye.gov.tr", "host");
        r = UrlChecker.check("http://e-devlet-giris.example.top/dogrula");
        eq(r.level, 2, "sahte e-Devlet yüksek risk");
        check(hasFinding(r, "Şifrelenmemiş"), "http uyarısı");
        r = UrlChecker.check("https://paypal.com@evil.example/login");
        check(hasFinding(r, "'@'"), "@ aldatması");
        eq(r.host, "evil.example", "@ sonrası host");
        eq(r.level, 2, "@ yüksek risk");
        r = UrlChecker.check("http://192.168.1.10/panel");
        check(hasFinding(r, "IP adresi"), "IP adresi");
        r = UrlChecker.check("https://bit.ly/abc123");
        check(hasFinding(r, "Kısaltılmış"), "kısaltıcı");
        r = UrlChecker.check("https://xn--pypal-4ve.com/");
        check(hasFinding(r, "Punycode"), "punycode");
        r = UrlChecker.check("WIFI:T:nopass;S:Cafe;;");
        check(hasFinding(r, "parolasız"), "açık wifi QR");
        r = UrlChecker.check("javascript:alert(1)");
        eq(r.level, 2, "javascript yüksek risk");
        r = UrlChecker.check("https://github.com/user/repo");
        eq(r.level, 0, "github temiz");
        r = UrlChecker.check("https://ziraatbank.com.tr/tr/bireysel");
        eq(r.level, 0, "resmî banka temiz");
        r = UrlChecker.check("https://ziraat-bank-mobil.xyz/giris");
        eq(r.level, 2, "sahte banka yüksek risk");
        r = UrlChecker.check("");
        eq(r.verdict, "Boş", "boş giriş");
        r = UrlChecker.check("example.com");
        check(hasFinding(r, "Şema"), "şemasız adres");
        eq(UrlChecker.registrable("a.b.c.example.com.tr"), "example.com.tr", "registrable com.tr");
        eq(UrlChecker.registrable("www.example.com"), "example.com", "registrable com");
        eq(UrlChecker.check("https://a.b.c.d.example.com/").level >= 1, true, "çok alt alan adı");
    }

    static void hashing() throws Exception {
        eq(HashUtil.sha256(new ByteArrayInputStream("abc".getBytes("UTF-8")), null),
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", "sha256(abc)");
        eq(HashUtil.sha256(new ByteArrayInputStream(new byte[0]), null),
                "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", "sha256(boş)");
        eq(HashUtil.sha256("abc".getBytes("UTF-8")), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", "sha256(byte[])");
        byte[] big = new byte[1_000_000];
        Arrays.fill(big, (byte) 7);
        String h1 = HashUtil.sha256(new ByteArrayInputStream(big), null);
        eq(h1, HashUtil.sha256(big), "akış = toplu");
        check(HashUtil.sha256(new ByteArrayInputStream(big), new HashUtil.Progress() {
            public boolean onBytes(long t) {
                return false;
            }
        }) == null, "iptal null döner");
        check(HashUtil.matches("BA:78:16:BF 8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), "biçim toleransı");
        check(HashUtil.matches("SHA256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), "sha256: öneki");
        check(!HashUtil.matches("", ""), "boş eşleşmez");
        check(!HashUtil.matches("aa", "bb"), "farklı eşleşmez");
    }

    static void fmt() {
        eq(Fmt.date(1700000000000L, TimeZone.getTimeZone("UTC")), "14.11.2023 22:13", "tarih biçimi");
        eq(Fmt.ago(0, 1000), "bilinmiyor", "ago bilinmiyor");
        eq(Fmt.ago(1000, 1000 + 3 * 86400000L), "3 gün önce", "ago gün");
        eq(Fmt.ago(1000, 1000 + 2 * 3600000L), "2 saat önce", "ago saat");
        eq(Fmt.size(512), "512 B", "boyut B");
        eq(Fmt.size(1536), "1,5 KB", "boyut KB");
        eq(Fmt.parsePatch("2024-03-05") > 0, true, "yama çözümleme");
        eq(Fmt.parsePatch("bozuk"), -1L, "bozuk yama");
        eq(Fmt.parsePatch(null), -1L, "null yama");
    }

    static void diff() {
        Map<String, Diff.AppSnap> old = new HashMap<String, Diff.AppSnap>();
        Map<String, Diff.AppSnap> cur = new HashMap<String, Diff.AppSnap>();
        old.put("a", new Diff.AppSnap("A", new HashSet<String>(Arrays.asList("camera"))));
        old.put("b", new Diff.AppSnap("B", new HashSet<String>(Arrays.asList("mic"))));
        old.put("gone", new Diff.AppSnap("Gone", new HashSet<String>()));
        cur.put("a", new Diff.AppSnap("A", new HashSet<String>(Arrays.asList("camera", "location"))));
        cur.put("b", new Diff.AppSnap("B", new HashSet<String>()));
        cur.put("new", new Diff.AppSnap("New", new HashSet<String>(Arrays.asList("sms"))));
        List<Diff.Event> ev = Diff.compare(old, cur, 5L);
        eq(ev.size(), 4, "4 olay");
        int g = 0, l = 0, i = 0, rm = 0;
        for (Diff.Event e : ev) {
            if (e.type == Diff.GAINED) { g++; eq(e.detail, "Konum", "grup başlığı"); }
            if (e.type == Diff.LOST) { l++; eq(e.detail, "Mikrofon", "kayıp izin"); }
            if (e.type == Diff.INSTALLED) i++;
            if (e.type == Diff.REMOVED) rm++;
        }
        check(g == 1 && l == 1 && i == 1 && rm == 1, "olay türleri");
        eq(Diff.compare(cur, cur, 5L).size(), 0, "aynı durumda olay yok");
        eq(ev.get(0).describe().length() > 5, true, "açıklama");
    }

    static void reports() {
        ReportDoc d = new ReportDoc("Başlık <x>", "alt");
        d.section("Bölüm").line("satır & 1").line("satır 2");
        String t = d.toText(), m = d.toMarkdown(), h = d.toHtml();
        check(t.contains("BÖLÜM") && t.contains("satır & 1"), "metin raporu");
        check(m.contains("## Bölüm") && m.contains("- satır 2"), "markdown raporu");
        check(h.contains("&lt;x&gt;") && h.contains("&amp;") && !h.contains("<x>"), "html kaçışı");
    }


    static void netRules() {
        eq(NetRules.wifiSecurity("[WPA2-PSK-CCMP][RSN-PSK-CCMP][ESS]"), "WPA2", "WPA2 çözümleme");
        eq(NetRules.wifiSecurity("[RSN-SAE-CCMP][ESS]"), "WPA3", "WPA3 çözümleme");
        eq(NetRules.wifiSecurity("[WPA-PSK-TKIP][ESS]"), "WPA", "WPA çözümleme");
        eq(NetRules.wifiSecurity("[WEP][ESS]"), "WEP", "WEP çözümleme");
        eq(NetRules.wifiSecurity("[ESS]"), "Açık", "açık ağ çözümleme");
        eq(NetRules.wifiSecurity("[RSN-OWE-CCMP][ESS]"), "OWE", "OWE çözümleme");
        eq(NetRules.wifiSecurity(null), null, "null yetenek");
        eq(NetRules.wifiStatus("Açık"), Status.FAIL, "açık ağ riskli");
        eq(NetRules.wifiStatus("WEP"), Status.FAIL, "WEP riskli");
        eq(NetRules.wifiStatus("WPA"), Status.WARN, "WPA dikkat");
        eq(NetRules.wifiStatus("WPA2"), Status.OK, "WPA2 iyi");
        eq(NetRules.wifiStatus(null), Status.UNKNOWN, "bilinmeyen");
        eq(NetRules.band(2437), "2,4 GHz", "2.4 bandı");
        eq(NetRules.band(5180), "5 GHz", "5 bandı");
        eq(NetRules.band(6115), "6 GHz", "6 bandı");
        eq(NetRules.privateDnsStatus("hostname"), Status.OK, "özel DNS hostname");
        eq(NetRules.privateDnsStatus("off"), Status.WARN, "özel DNS kapalı");
        eq(NetRules.privateDnsStatus(null), Status.UNKNOWN, "özel DNS okunamadı");
        long now = 1_800_000_000_000L;
        eq(NetRules.patchStatus(now - 30L * 86400000L, now), Status.OK, "taze yama");
        eq(NetRules.patchStatus(now - 200L * 86400000L, now), Status.WARN, "eski yama");
        eq(NetRules.patchStatus(now - 400L * 86400000L, now), Status.FAIL, "çok eski yama");
        eq(NetRules.patchStatus(-1, now), Status.UNKNOWN, "yama bilinmiyor");
        eq(NetRules.lockTimeoutStatus(30000), Status.OK, "kilit süresi 30sn");
        eq(NetRules.lockTimeoutStatus(600000), Status.WARN, "kilit süresi 10dk");
        eq(NetRules.androidVersionStatus(35), Status.OK, "Android 15");
        eq(NetRules.androidVersionStatus(33), Status.WARN, "Android 13");
        eq(NetRules.androidVersionStatus(28), Status.FAIL, "Android 9");
        eq(NetRules.androidName(34), "14", "Android adı");
        eq(NetRules.ipv4(0x0101A8C0), "192.168.1.1", "IPv4 çözümleme");
    }

    static void codec() {
        Map<String, Diff.AppSnap> m = new HashMap<String, Diff.AppSnap>();
        m.put("a.b", new Diff.AppSnap("Uygulama \"A\"", new HashSet<String>(Arrays.asList("camera", "sms"))));
        m.put("c.d", new Diff.AppSnap("Çğış", new HashSet<String>()));
        Map<String, Diff.AppSnap> back = Codec.snapshotFromJson(Codec.snapshotToJson(m));
        check(back != null && back.size() == 2, "snapshot gidiş-dönüş");
        eq(back.get("a.b").label, "Uygulama \"A\"", "etiket kaçışı");
        eq(back.get("a.b").groups.size(), 2, "grup sayısı");
        eq(back.get("c.d").label, "Çğış", "Türkçe karakter");
        check(Codec.snapshotFromJson("") == null && Codec.snapshotFromJson("{bozuk") == null, "bozuk snapshot null");
        List<Diff.Event> ev = Arrays.asList(new Diff.Event(10L, Diff.GAINED, "p", "L", "Kamera"), new Diff.Event(11L, Diff.INSTALLED, "q", "M", ""));
        List<Diff.Event> eb = Codec.eventsFromJson(Codec.eventsToJson(ev));
        eq(eb.size(), 2, "olay sayısı");
        eq(eb.get(0).detail, "Kamera", "olay ayrıntısı");
        eq(eb.get(1).type, Diff.INSTALLED, "olay türü");
        eq(Codec.eventsFromJson("zzz").size(), 0, "bozuk olay boş");
        List<Codec.Hist> h = Arrays.asList(new Codec.Hist(5L, 77, 2, 9, 3, 1));
        List<Codec.Hist> hb = Codec.historyFromJson(Codec.historyToJson(h));
        eq(hb.size(), 1, "geçmiş sayısı");
        eq(hb.get(0).score, 77, "geçmiş puan");
        eq(hb.get(0).trackerApps, 9, "geçmiş takipçi");
        eq(Codec.historyFromJson(null).size(), 0, "null geçmiş");
    }

    static void content() {
        for (Lessons.Lesson l : Lessons.ALL) {
            check(l.points.length >= 5, "ders maddeleri " + l.id);
            check(l.quiz.length == 3, "3 soru " + l.id);
            for (Lessons.Question q : l.quiz) {
                check(q.correct >= 0 && q.correct < q.options.length, "doğru şık aralıkta " + l.id);
                check(q.options.length == 3, "3 şık");
            }
        }
        eq(Lessons.ALL.size(), 6, "6 ders");
        check(Lessons.byId("wifi") != null && Lessons.byId("yok") == null, "ders arama");
        Set<String> ids = new HashSet<String>();
        for (Checklists.Item it : Checklists.PRIVACY) check(ids.add(it.id), "benzersiz madde " + it.id);
        for (Checklists.Item it : Checklists.NETWORK) check(ids.add(it.id), "benzersiz madde " + it.id);
        eq(Checklists.total(), ids.size(), "toplam madde");
        check(Guides.LIMITS.points.length > 3 && Guides.VPN.points.length > 3, "rehberler dolu");
    }
}
