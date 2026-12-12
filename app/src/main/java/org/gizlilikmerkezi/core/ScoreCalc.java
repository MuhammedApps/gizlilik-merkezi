package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.List;

/** Genel gizlilik puanı: şeffaf, açıklanabilir kesintiler (100'den başlar). */
public final class ScoreCalc {
    public static final class Input {
        public int secFail, secWarn, netFail, netWarn;
        public int highRiskApps, mediumRiskApps, trackerApps;
        public int checklistDone, checklistTotal;
    }

    public static final class Result {
        public int score;
        public String band;
        public final List<String> reasons = new ArrayList<String>();
    }

    private ScoreCalc() {
    }

    public static String band(int score) {
        if (score >= 85) return "Çok iyi";
        if (score >= 70) return "İyi";
        if (score >= 50) return "Geliştirilebilir";
        return "Riskli";
    }

    private static int cap(int v, int max) {
        return v > max ? max : v;
    }

    public static Result compute(Input in) {
        Result r = new Result();
        int s = 100;
        int d;
        d = cap(in.secFail * 10, 40);
        if (d > 0) { s -= d; r.reasons.add("−" + d + "  Telefon güvenliği: " + in.secFail + " riskli ayar"); }
        d = cap(in.secWarn * 4, 16);
        if (d > 0) { s -= d; r.reasons.add("−" + d + "  Telefon güvenliği: " + in.secWarn + " dikkat gerektiren ayar"); }
        d = cap(in.highRiskApps * 3, 18);
        if (d > 0) { s -= d; r.reasons.add("−" + d + "  " + in.highRiskApps + " yüksek riskli uygulama"); }
        d = cap(in.mediumRiskApps, 8);
        if (d > 0) { s -= d; r.reasons.add("−" + d + "  " + in.mediumRiskApps + " orta riskli uygulama"); }
        d = cap(in.trackerApps / 2, 8);
        if (d > 0) { s -= d; r.reasons.add("−" + d + "  " + in.trackerApps + " uygulamada takipçi SDK'sı"); }
        d = cap(in.netFail * 8, 16);
        if (d > 0) { s -= d; r.reasons.add("−" + d + "  Ağ gizliliği: " + in.netFail + " riskli durum"); }
        d = cap(in.netWarn * 3, 9);
        if (d > 0) { s -= d; r.reasons.add("−" + d + "  Ağ gizliliği: " + in.netWarn + " dikkat gerektiren durum"); }
        if (in.checklistTotal > 0) {
            d = Math.round(10f * (1f - (float) in.checklistDone / in.checklistTotal));
            if (d > 0) { s -= d; r.reasons.add("−" + d + "  Gizlilik kontrol listesi " + in.checklistDone + "/" + in.checklistTotal + " tamamlandı"); }
        }
        if (s < 0) s = 0;
        r.score = s;
        r.band = band(s);
        if (r.reasons.isEmpty()) r.reasons.add("Kesinti yok: ölçülebilen tüm kontroller iyi durumda.");
        return r;
    }
}
