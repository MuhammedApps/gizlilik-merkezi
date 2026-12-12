package org.gizlilikmerkezi.core;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/** Parola oluşturma ve parola gücü tahmini (PDF 11). Tamamen yerel; hiçbir şey kaydedilmez. */
public final class PasswordTools {
    public static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    public static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static final String DIGITS = "0123456789";
    public static final String SYMBOLS = "!@#$%^&*()-_=+[]{};:,.?/";
    private static final String AMBIGUOUS = "O0oIl1|`'\"";

    private PasswordTools() {
    }

    private static String filter(String set, boolean avoidAmbiguous) {
        if (!avoidAmbiguous) return set;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < set.length(); i++) {
            if (AMBIGUOUS.indexOf(set.charAt(i)) < 0) sb.append(set.charAt(i));
        }
        return sb.toString();
    }

    /** En az bir karakter her seçili sınıftan gelir; sonuç karıştırılır. Seçim yoksa null. */
    public static String generate(int len, boolean lower, boolean upper, boolean digits, boolean symbols,
                                  boolean avoidAmbiguous, Random rnd) {
        List<String> sets = new ArrayList<String>();
        if (lower) sets.add(filter(LOWER, avoidAmbiguous));
        if (upper) sets.add(filter(UPPER, avoidAmbiguous));
        if (digits) sets.add(filter(DIGITS, avoidAmbiguous));
        if (symbols) sets.add(filter(SYMBOLS, avoidAmbiguous));
        if (sets.isEmpty()) return null;
        if (len < sets.size()) len = sets.size();
        StringBuilder all = new StringBuilder();
        for (String s : sets) all.append(s);
        char[] out = new char[len];
        for (int i = 0; i < sets.size(); i++) {
            String s = sets.get(i);
            out[i] = s.charAt(rnd.nextInt(s.length()));
        }
        for (int i = sets.size(); i < len; i++) out[i] = all.charAt(rnd.nextInt(all.length()));
        for (int i = len - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            char t = out[i];
            out[i] = out[j];
            out[j] = t;
        }
        return new String(out);
    }

    public static String generate(int len, boolean lower, boolean upper, boolean digits, boolean symbols, boolean avoidAmbiguous) {
        return generate(len, lower, upper, digits, symbols, avoidAmbiguous, new SecureRandom());
    }

    public static final class Strength {
        public int score; // 0..4
        public String label;
        public double bits;
        public String crackTime;
        public final List<String> issues = new ArrayList<String>();
        public final List<String> tips = new ArrayList<String>();
    }

    private static final Set<String> COMMON = new HashSet<String>(Arrays.asList(
            "123456", "1234567", "12345678", "123456789", "1234567890", "12345", "1234", "111111", "000000", "123123",
            "654321", "666666", "121212", "112233", "password", "passw0rd", "parola", "sifre", "şifre", "parola123",
            "sifre123", "qwerty", "qwertyuiop", "asdfgh", "asdfghjkl", "zxcvbnm", "qazwsx", "1q2w3e4r", "q1w2e3r4",
            "iloveyou", "sevgilim", "askim", "aşkım", "seni seviyorum", "admin", "admin123", "root", "letmein",
            "welcome", "monkey", "dragon", "football", "abc123", "abcd1234", "test", "test123", "deneme", "deneme123",
            "galatasaray", "fenerbahce", "besiktas", "trabzonspor", "istanbul", "ankara", "izmir", "turkiye", "türkiye",
            "mustafa", "ataturk", "atatürk", "gs1905", "fb1907", "bjk1903", "ts1967", "sifre1", "123456a", "a123456",
            "qwe123", "11111111", "00000000", "12341234", "iloveyou1", "master", "login", "princess", "sunshine"));

    private static final String[] COMMON_WORDS = {"password", "parola", "sifre", "şifre", "qwerty", "admin", "welcome",
            "istanbul", "ankara", "galatasaray", "fenerbahce", "besiktas", "trabzon", "sevgi", "aşk", "ask", "love"};

    private static final String[] SEQUENCES = {"abcdefghijklmnopqrstuvwxyz", "0123456789", "qwertyuiop", "asdfghjkl",
            "zxcvbnm", "qazwsxedcrfv", "1q2w3e4r5t"};

    private static String normalizeLeet(String s) {
        return s.replace('0', 'o').replace('1', 'i').replace('3', 'e').replace('4', 'a').replace('5', 's')
                .replace('7', 't').replace('@', 'a').replace('$', 's').replace('!', 'i');
    }

    private static int sequenceChars(String lower) {
        int count = 0;
        for (String seq : SEQUENCES) {
            String rev = new StringBuilder(seq).reverse().toString();
            for (String sq : new String[]{seq, rev}) {
                for (int i = 0; i + 3 <= sq.length(); i++) {
                    String part = sq.substring(i, i + 3);
                    int from = 0;
                    while (true) {
                        int idx = lower.indexOf(part, from);
                        if (idx < 0) break;
                        count += 3;
                        from = idx + 3;
                    }
                }
            }
        }
        return count;
    }

    public static Strength evaluate(String pw) {
        Strength s = new Strength();
        if (pw == null || pw.length() == 0) {
            s.score = 0;
            s.label = "Boş";
            s.bits = 0;
            s.crackTime = "-";
            return s;
        }
        String lower = pw.toLowerCase(Locale.ROOT);
        int pool = 0;
        boolean hasL = false, hasU = false, hasD = false, hasS = false, hasO = false;
        for (int i = 0; i < pw.length(); i++) {
            char c = pw.charAt(i);
            if (Character.isLowerCase(c)) hasL = true;
            else if (Character.isUpperCase(c)) hasU = true;
            else if (Character.isDigit(c)) hasD = true;
            else if (c < 128) hasS = true;
            else hasO = true;
        }
        if (hasL) pool += 29; // Türkçe harfler dahil
        if (hasU) pool += 29;
        if (hasD) pool += 10;
        if (hasS) pool += 33;
        if (hasO) pool += 30;
        int len = pw.length();

        java.util.HashSet<Character> uniq = new java.util.HashSet<Character>();
        for (int i = 0; i < len; i++) uniq.add(pw.charAt(i));
        double effLen = uniq.size() + (len - uniq.size()) * 0.25;
        int seq = sequenceChars(lower);
        if (seq > 0) {
            effLen -= Math.min(seq, len) * 0.7;
            s.issues.add("Ardışık veya klavye sırasına dayalı karakterler içeriyor.");
        }
        if (uniq.size() <= len / 2 && len >= 4) s.issues.add("Çok fazla tekrar eden karakter var.");
        if (effLen < 1) effLen = 1;
        double bits = effLen * (Math.log(Math.max(pool, 2)) / Math.log(2));

        String stripped = lower.replaceAll("[0-9!@#$%^&*._-]+$", "");
        String leet = normalizeLeet(lower);
        boolean common = COMMON.contains(lower) || COMMON.contains(stripped) || COMMON.contains(leet);
        if (common) {
            s.issues.add("Çok yaygın bir parola; saldırganların ilk deneyeceği listelerde bulunur.");
            bits = Math.min(bits, 12);
        } else {
            for (String w : COMMON_WORDS) {
                if (lower.contains(w) || leet.contains(w)) {
                    s.issues.add("Yaygın bir sözcük içeriyor (\"" + w + "\").");
                    bits -= 10;
                    break;
                }
            }
        }
        if (lower.matches(".*(19|20)[0-9]{2}.*")) {
            s.issues.add("Bir yıl (doğum yılı vb.) içeriyor; tahmin edilmesi kolay.");
            bits -= 6;
        }
        if (hasD && !hasL && !hasU && !hasS) s.issues.add("Yalnızca rakamlardan oluşuyor.");
        if (bits < 0) bits = 0;
        s.bits = bits;

        s.score = bits < 28 ? 0 : bits < 40 ? 1 : bits < 60 ? 2 : bits < 80 ? 3 : 4;
        s.label = new String[]{"Çok zayıf", "Zayıf", "Orta", "Güçlü", "Çok güçlü"}[s.score];
        s.crackTime = crackTime(bits);

        if (len < 12) s.tips.add("En az 12–16 karakter kullan; uzunluk en etkili güvenlik unsurudur.");
        if (!(hasL && hasU) || !hasD) s.tips.add("Büyük/küçük harf, rakam ve sembolleri karıştır ya da uzun bir parola cümlesi kullan.");
        s.tips.add("Her hesap için ayrı parola kullan; bir parola yöneticisi kullanmayı düşün.");
        s.tips.add("Adın, doğum tarihin, takım adın gibi kişisel bilgileri kullanma.");
        s.tips.add("Mümkünse 2 adımlı doğrulamayı da aç.");
        return s;
    }

    /** Çevrimdışı, hızlı özetleme (saniyede 10 milyar tahmin) varsayımıyla ortalama kırılma süresi. */
    public static String crackTime(double bits) {
        double seconds = Math.pow(2, bits) / 1e10 / 2;
        if (seconds < 1) return "anında";
        if (seconds < 60) return Math.round(seconds) + " saniye";
        double minutes = seconds / 60;
        if (minutes < 60) return Math.round(minutes) + " dakika";
        double hours = minutes / 60;
        if (hours < 24) return Math.round(hours) + " saat";
        double days = hours / 24;
        if (days < 31) return Math.round(days) + " gün";
        double months = days / 30.4;
        if (months < 12) return Math.round(months) + " ay";
        double years = days / 365;
        if (years < 1000) return Math.round(years) + " yıl";
        if (years < 1e6) return "binlerce yıl";
        if (years < 1e9) return "milyonlarca yıl";
        return "milyarlarca yıl";
    }
}
