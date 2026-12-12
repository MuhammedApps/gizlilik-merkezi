package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Bağlantı / QR kod içeriği için çevrimdışı sezgisel kontrol (PDF 11: QR kod güvenliği).
 * Bir bağlantının güvenli olduğunu kanıtlamaz; yalnızca bilinen risk işaretlerini listeler.
 */
public final class UrlChecker {
    public static final class Finding {
        public final int severity; // 1 bilgi, 2 dikkat, 3 yüksek
        public final String text;

        Finding(int severity, String text) {
            this.severity = severity;
            this.text = text;
        }
    }

    public static final class Result {
        public String verdict;
        public int level; // 0 belirgin işaret yok, 1 dikkat, 2 yüksek risk
        public String host = "";
        public String scheme = "";
        public final List<Finding> findings = new ArrayList<Finding>();
    }

    private static final Set<String> SHORTENERS = new HashSet<String>(Arrays.asList("bit.ly", "tinyurl.com", "t.co", "goo.gl",
            "is.gd", "cutt.ly", "rb.gy", "ow.ly", "t.ly", "shorturl.at", "s.id", "tiny.cc", "buff.ly", "rebrand.ly",
            "lnkd.in", "bit.do", "v.gd", "qr.io"));
    private static final Set<String> RISKY_TLDS = new HashSet<String>(Arrays.asList("zip", "mov", "top", "xyz", "click",
            "link", "gq", "tk", "ml", "ga", "cf", "work", "support", "country", "kim", "rest", "buzz", "cfd", "sbs", "icu"));
    private static final Set<String> SECOND_LEVEL = new HashSet<String>(Arrays.asList("com", "net", "org", "gov", "edu",
            "k12", "bel", "av", "gen", "web", "info", "biz", "tv", "co"));
    private static final String[] PHISH_WORDS = {"login", "signin", "verify", "secure", "update", "account", "giris",
            "giriş", "dogrula", "doğrula", "guvenlik", "güvenlik", "odeme", "ödeme", "bloke", "iade", "kargo", "hediye",
            "kampanya", "confirm", "wallet"};

    private static final Map<String, String[]> BRANDS = new HashMap<String, String[]>();

    static {
        BRANDS.put("paypal", new String[]{"paypal.com"});
        BRANDS.put("apple", new String[]{"apple.com"});
        BRANDS.put("microsoft", new String[]{"microsoft.com"});
        BRANDS.put("google", new String[]{"google.com", "google.com.tr"});
        BRANDS.put("amazon", new String[]{"amazon.com", "amazon.com.tr"});
        BRANDS.put("instagram", new String[]{"instagram.com"});
        BRANDS.put("facebook", new String[]{"facebook.com"});
        BRANDS.put("whatsapp", new String[]{"whatsapp.com"});
        BRANDS.put("netflix", new String[]{"netflix.com"});
        BRANDS.put("trendyol", new String[]{"trendyol.com"});
        BRANDS.put("hepsiburada", new String[]{"hepsiburada.com"});
        BRANDS.put("turkcell", new String[]{"turkcell.com.tr"});
        BRANDS.put("vodafone", new String[]{"vodafone.com.tr", "vodafone.com"});
        BRANDS.put("turktelekom", new String[]{"turktelekom.com.tr"});
        BRANDS.put("ptt", new String[]{"ptt.gov.tr"});
        BRANDS.put("edevlet", new String[]{"turkiye.gov.tr"});
        BRANDS.put("e-devlet", new String[]{"turkiye.gov.tr"});
        BRANDS.put("ziraat", new String[]{"ziraatbank.com.tr"});
        BRANDS.put("isbank", new String[]{"isbank.com.tr"});
        BRANDS.put("garanti", new String[]{"garantibbva.com.tr"});
        BRANDS.put("akbank", new String[]{"akbank.com"});
        BRANDS.put("yapikredi", new String[]{"yapikredi.com.tr"});
        BRANDS.put("halkbank", new String[]{"halkbank.com.tr"});
        BRANDS.put("vakifbank", new String[]{"vakifbank.com.tr"});
        BRANDS.put("denizbank", new String[]{"denizbank.com"});
        BRANDS.put("papara", new String[]{"papara.com"});
        BRANDS.put("enpara", new String[]{"enpara.com"});
        BRANDS.put("dhl", new String[]{"dhl.com"});
        BRANDS.put("yurtici", new String[]{"yurticikargo.com"});
        BRANDS.put("araskargo", new String[]{"araskargo.com.tr"});
    }

    private UrlChecker() {
    }

    /** Alan adının kayıtlı kısmı (sezgisel): example.com, example.com.tr */
    public static String registrable(String host) {
        String[] p = host.split("\\.");
        int n = p.length;
        if (n <= 2) return host;
        String last = p[n - 1], second = p[n - 2];
        if (last.length() == 2 && SECOND_LEVEL.contains(second)) return p[n - 3] + "." + second + "." + last;
        return second + "." + last;
    }

    private static boolean isIpv4(String h) {
        return h.matches("^[0-9]{1,3}(\\.[0-9]{1,3}){3}$");
    }

    public static Result check(String input) {
        Result r = new Result();
        String s = input == null ? "" : input.trim();
        if (s.length() == 0) {
            r.verdict = "Boş";
            return r;
        }
        String low = s.toLowerCase(Locale.ROOT);

        // URL olmayan yaygın QR yükleri
        if (low.startsWith("wifi:")) {
            r.scheme = "wifi";
            r.findings.add(new Finding(1, "Bu bir Wi-Fi yapılandırması. Ağın gerçekten size/mekâna ait olduğundan emin olmadan bağlanmayın."));
            if (low.contains("t:nopass") || !low.contains("t:")) r.findings.add(new Finding(2, "Ağ parolasız (açık) görünüyor; trafik şifrelenmez."));
            return finish(r);
        }
        if (low.startsWith("tel:") || low.startsWith("sms:") || low.startsWith("smsto:") || low.startsWith("mailto:")) {
            r.scheme = low.substring(0, low.indexOf(':'));
            r.findings.add(new Finding(2, "Bu kod bir arama/mesaj/e-posta başlatabilir. Numarayı veya adresi göndermeden önce kontrol edin; ücretli hat olabilir."));
            return finish(r);
        }
        if (low.startsWith("javascript:") || low.startsWith("data:") || low.startsWith("file:") || low.startsWith("intent:")) {
            r.scheme = low.substring(0, low.indexOf(':'));
            r.findings.add(new Finding(3, "Bu şema bağlantı değil, çalıştırılabilir içerik/uygulama niyeti taşır. Açmayın."));
            return finish(r);
        }
        if (low.startsWith("upi:") || low.startsWith("bitcoin:") || low.startsWith("ethereum:")) {
            r.scheme = low.substring(0, low.indexOf(':'));
            r.findings.add(new Finding(2, "Bu bir ödeme bağlantısı. Göndermeden önce alıcıyı ve tutarı doğrulayın."));
            return finish(r);
        }
        if (low.startsWith("begin:vcard") || low.startsWith("mecard:")) {
            r.scheme = "kişi";
            r.findings.add(new Finding(1, "Bu bir kişi kartı. İçeriği kaydetmeden önce kontrol edin."));
            return finish(r);
        }

        String rest;
        int sch = s.indexOf("://");
        if (sch > 0) {
            r.scheme = low.substring(0, sch);
            rest = s.substring(sch + 3);
        } else {
            r.scheme = "";
            rest = s;
            r.findings.add(new Finding(1, "Şema (http/https) belirtilmemiş; adres olarak değerlendirildi."));
        }
        if (r.scheme.length() > 0 && !r.scheme.equals("http") && !r.scheme.equals("https")) {
            r.findings.add(new Finding(2, "Alışılmadık bir bağlantı şeması: " + r.scheme + "://"));
        }
        if (r.scheme.equals("http")) r.findings.add(new Finding(2, "Şifrelenmemiş bağlantı (http). Girdiğiniz bilgiler ağda okunabilir."));

        int end = rest.length();
        for (char c : new char[]{'/', '?', '#'}) {
            int i = rest.indexOf(c);
            if (i >= 0 && i < end) end = i;
        }
        String authority = rest.substring(0, end);
        String path = rest.substring(end);
        String host = authority;
        int at = authority.lastIndexOf('@');
        if (at >= 0) {
            host = authority.substring(at + 1);
            r.findings.add(new Finding(3, "Adreste '@' işareti var: gerçek adres '@' işaretinden sonraki kısımdır (" + host + "). Bu, aldatma için sık kullanılır."));
        }
        int colon = host.lastIndexOf(':');
        if (colon > 0 && host.indexOf(']') < 0) {
            String port = host.substring(colon + 1);
            host = host.substring(0, colon);
            if (!port.equals("80") && !port.equals("443") && port.length() > 0) {
                r.findings.add(new Finding(1, "Standart olmayan port: " + port));
            }
        }
        host = host.toLowerCase(Locale.ROOT);
        r.host = host;

        if (host.length() == 0) {
            r.findings.add(new Finding(2, "Geçerli bir alan adı bulunamadı."));
            return finish(r);
        }
        if (isIpv4(host)) r.findings.add(new Finding(2, "Alan adı yerine IP adresi kullanılıyor; meşru hizmetler nadiren böyle yapar."));
        if (host.contains("xn--")) r.findings.add(new Finding(2, "Punycode (xn--) içeriyor: görünüşte tanıdık harflerle sahte alan adı (homograf saldırısı) olabilir."));
        String reg = registrable(host);
        if (SHORTENERS.contains(reg) || SHORTENERS.contains(host)) {
            r.findings.add(new Finding(2, "Kısaltılmış bağlantı: gerçek hedef gizlenmiş. Açmadan önce hedefi gösteren bir önizleme kullanın."));
        }
        String tld = host.substring(host.lastIndexOf('.') + 1);
        if (RISKY_TLDS.contains(tld)) r.findings.add(new Finding(2, "'." + tld + "' uzantısı kötüye kullanım için sık tercih edilir."));
        int labels = host.split("\\.").length;
        if (labels >= 5) r.findings.add(new Finding(2, "Çok fazla alt alan adı var (" + labels + " parça); gerçek alan adı sonda yer alır: " + reg));
        if (host.length() > 40) r.findings.add(new Finding(1, "Alan adı olağandışı uzun."));
        int hy = host.length() - host.replace("-", "").length();
        if (hy >= 3) r.findings.add(new Finding(1, "Alan adında çok sayıda tire var."));

        for (Map.Entry<String, String[]> e : BRANDS.entrySet()) {
            if (host.replace("-", "").contains(e.getKey().replace("-", ""))) {
                boolean legit = false;
                for (String d : e.getValue()) {
                    if (reg.equals(d) || host.endsWith("." + d) || host.equals(d)) legit = true;
                }
                if (!legit) {
                    r.findings.add(new Finding(3, "Alan adı '" + e.getKey() + "' markasını andırıyor ama bilinen resmi alan adı değil (" + e.getValue()[0] + "). Kimlik avı olabilir."));
                    break;
                }
            }
        }
        String hp = (host + path).toLowerCase(Locale.ROOT);
        for (String w : PHISH_WORDS) {
            if (hp.contains(w)) {
                r.findings.add(new Finding(1, "Kimlik avı bağlantılarında sık görülen sözcük içeriyor: \"" + w + "\"."));
                break;
            }
        }
        if (s.length() > 150) r.findings.add(new Finding(1, "Bağlantı olağandışı uzun."));
        return finish(r);
    }

    private static Result finish(Result r) {
        double pts = 0;
        for (Finding f : r.findings) pts += f.severity == 3 ? 3 : f.severity == 2 ? 2 : 0.5;
        if (pts >= 3) {
            r.level = 2;
            r.verdict = "Yüksek risk işareti";
        } else if (pts >= 1.5) {
            r.level = 1;
            r.verdict = "Dikkatli olun";
        } else {
            r.level = 0;
            r.verdict = "Belirgin risk işareti bulunamadı";
        }
        return r;
    }
}
