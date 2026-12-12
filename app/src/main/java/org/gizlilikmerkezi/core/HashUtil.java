package org.gizlilikmerkezi.core;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/** Dosya SHA-256 özeti (PDF 11). */
public final class HashUtil {
    public interface Progress {
        /** @return false dönerse işlem iptal edilir */
        boolean onBytes(long total);
    }

    private HashUtil() {
    }

    public static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (int i = 0; i < b.length; i++) {
            int v = b[i] & 0xff;
            sb.append(Character.forDigit(v >> 4, 16)).append(Character.forDigit(v & 15, 16));
        }
        return sb.toString();
    }

    /** İptal edilirse null döner. */
    public static String sha256(InputStream in, Progress p) throws IOException {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 desteklenmiyor");
        }
        byte[] buf = new byte[64 * 1024];
        long total = 0;
        int n;
        while ((n = in.read(buf)) > 0) {
            md.update(buf, 0, n);
            total += n;
            if (p != null && !p.onBytes(total)) return null;
        }
        return hex(md.digest());
    }

    public static String sha256(byte[] data) {
        try {
            return hex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Boşlukları, iki noktaları ve "sha256:" önekini temizler, küçük harfe çevirir. */
    public static String normalize(String s) {
        if (s == null) return "";
        String t = s.trim().toLowerCase(Locale.ROOT);
        if (t.startsWith("sha256:") || t.startsWith("sha-256:")) t = t.substring(t.indexOf(':') + 1);
        return t.replaceAll("[\\s:]", "");
    }

    public static boolean matches(String a, String b) {
        String x = normalize(a), y = normalize(b);
        return x.length() > 0 && x.equals(y);
    }
}
