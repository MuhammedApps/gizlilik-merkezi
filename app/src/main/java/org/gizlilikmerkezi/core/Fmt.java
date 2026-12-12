package org.gizlilikmerkezi.core;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Türkçe tarih/boyut biçimlendirme yardımcıları. */
public final class Fmt {
    private static final Locale TR = new Locale("tr", "TR");

    private Fmt() {
    }

    public static String date(long ms) {
        return date(ms, TimeZone.getDefault());
    }

    public static String date(long ms, TimeZone tz) {
        if (ms <= 0) return "-";
        SimpleDateFormat f = new SimpleDateFormat("dd.MM.yyyy HH:mm", TR);
        f.setTimeZone(tz);
        return f.format(new Date(ms));
    }

    public static String day(long ms) {
        if (ms <= 0) return "-";
        return new SimpleDateFormat("dd.MM.yyyy", TR).format(new Date(ms));
    }

    public static String ago(long ms, long now) {
        if (ms <= 0) return "bilinmiyor";
        long d = now - ms;
        if (d < 0) d = 0;
        long min = d / 60000;
        if (min < 1) return "az önce";
        if (min < 60) return min + " dakika önce";
        long h = min / 60;
        if (h < 24) return h + " saat önce";
        long days = h / 24;
        if (days < 31) return days + " gün önce";
        long months = days / 30;
        if (months < 12) return months + " ay önce";
        return (days / 365) + " yıl önce";
    }

    public static String size(long b) {
        if (b < 1024) return b + " B";
        double k = b / 1024.0;
        if (k < 1024) return String.format(TR, "%.1f KB", k);
        double m = k / 1024;
        if (m < 1024) return String.format(TR, "%.1f MB", m);
        return String.format(TR, "%.2f GB", m / 1024);
    }

    /** "yyyy-MM-dd" güvenlik yaması tarihini ms'e çevirir; çözülemezse -1. */
    public static long parsePatch(String s) {
        if (s == null) return -1;
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            return f.parse(s.trim()).getTime();
        } catch (Exception e) {
            return -1;
        }
    }
}
