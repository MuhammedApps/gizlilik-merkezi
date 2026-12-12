package org.gizlilikmerkezi;

import android.content.Context;
import android.os.Build;

import org.gizlilikmerkezi.core.Codec;
import org.gizlilikmerkezi.core.Diff;
import org.gizlilikmerkezi.core.Fmt;
import org.gizlilikmerkezi.core.PermGroup;
import org.gizlilikmerkezi.core.ReportDoc;
import org.gizlilikmerkezi.core.RiskEngine;
import org.gizlilikmerkezi.core.Status;

import java.util.ArrayList;
import java.util.List;

/** Gizlilik raporlarını (PDF 9) yerel verilerden üretir. */
public final class ReportBuilder {
    public static final int GENERAL = 0, PERMS_NET = 1, SECURITY = 2, WEEKLY = 3;

    private ReportBuilder() {
    }

    public static String name(int type) {
        switch (type) {
            case GENERAL: return "Genel gizlilik raporu";
            case PERMS_NET: return "Uygulama izinleri ve ağ gizliliği raporu";
            case SECURITY: return "Güvenlik kontrol raporu";
            default: return "Haftalık gizlilik raporu";
        }
    }

    private static String stamp(Context c) {
        return Fmt.date(System.currentTimeMillis()) + "  •  " + Build.MANUFACTURER + " " + Build.MODEL + "  •  Android "
                + org.gizlilikmerkezi.core.NetRules.androidName(Build.VERSION.SDK_INT);
    }

    public static ReportDoc build(Context c, Store st, Summary s, int type) {
        ReportDoc d = new ReportDoc(name(type), stamp(c));
        switch (type) {
            case GENERAL:
                general(d, s);
                break;
            case PERMS_NET:
                permsNet(d, s);
                break;
            case SECURITY:
                security(d, s);
                break;
            default:
                weekly(d, st, s);
                break;
        }
        d.section("Sınırlar").line("Android, uygulamaların başka uygulamaların özel verilerine veya tüm ağ trafiğine erişmesine izin vermez; bu rapor yalnızca sistemin açıkça verdiği bilgilere dayanır.")
                .line("‘Ölçülemedi’ yazan maddeler bu cihazda okunamamıştır ve kesin sonuç olarak yorumlanmamalıdır.")
                .line("Risk puanları izin ve imza tabanlı tahminlerdir; bir uygulamanın kötü niyetli olduğunu göstermez.");
        return d;
    }

    private static void general(ReportDoc d, Summary s) {
        ReportDoc.Section a = d.section("Özet");
        a.line("Genel gizlilik puanı: " + s.score.score + " / 100 (" + s.score.band + ")");
        a.line("Kullanıcı uygulaması: " + s.data.userApps().size() + "  •  Yüksek risk: " + s.highUser + "  •  Orta risk: " + s.medUser);
        a.line("Takipçi SDK'sı bulunan uygulama: " + s.trackerApps);
        a.line("Güvenlik kontrolleri: " + s.secFail + " riskli, " + s.secWarn + " dikkat");
        a.line("Kontrol listesi: " + s.checklistDone + " / " + s.checklistTotal + " tamamlandı");
        ReportDoc.Section why = d.section("Puan neden böyle?");
        for (String r : s.score.reasons) why.line(r);
        ReportDoc.Section top = d.section("En yüksek riskli uygulamalar");
        int n = 0;
        for (Scanner.AppInfo ap : s.data.apps) {
            if (ap.system) continue;
            if (n++ >= 8 || ap.risk.score == 0) break;
            top.line(ap.label + " (" + ap.pkg + ") — risk " + ap.risk.levelLabel() + ", puan " + ap.risk.score);
        }
        if (n == 0) top.line("Riskli uygulama bulunamadı.");
        ReportDoc.Section act = d.section("Önerilen adımlar");
        boolean any = false;
        for (SystemChecks.Check ck : s.sec) {
            if (ck.status == Status.FAIL || ck.status == Status.WARN) {
                act.line(ck.title + ": " + ck.detail);
                any = true;
            }
        }
        if (!any) act.line("Acil bir güvenlik adımı gerekmiyor.");
    }

    private static void permsNet(ReportDoc d, Summary s) {
        ReportDoc.Section g = d.section("İzin grupları (kullanıcı uygulamaları)");
        for (PermGroup pg : PermGroup.ALL) {
            int granted = 0;
            List<String> names = new ArrayList<String>();
            for (Scanner.AppInfo ap : s.data.apps) {
                if (!ap.system && ap.granted(pg.id)) {
                    granted++;
                    if (names.size() < 6) names.add(ap.label);
                }
            }
            StringBuilder sb = new StringBuilder(pg.title + ": " + granted + " uygulama");
            if (!names.isEmpty()) {
                sb.append(" — ");
                for (int i = 0; i < names.size(); i++) sb.append(i > 0 ? ", " : "").append(names.get(i));
                if (granted > names.size()) sb.append(" …");
            }
            g.line(sb.toString());
        }
        ReportDoc.Section risky = d.section("Uyarı içeren uygulamalar");
        int n = 0;
        for (Scanner.AppInfo ap : s.data.apps) {
            if (ap.system) continue;
            for (RiskEngine.Warning w : ap.risk.warnings) {
                if (w.severity >= 2 && n < 40) {
                    risky.line(ap.label + ": " + w.title);
                    n++;
                }
            }
        }
        if (n == 0) risky.line("Uyarı içeren uygulama yok.");
        ReportDoc.Section net = d.section("Ağ gizliliği");
        net.line("Bağlantı: " + s.ni.type);
        if (s.ni.wifi) net.line("Wi-Fi güvenliği: " + (s.ni.security != null ? s.ni.security : "okunamadı"));
        for (SystemChecks.Check ck : s.net) net.line(ck.title + " [" + ck.status.label + "]: " + ck.detail);
        ReportDoc.Section tr = d.section("Takipçi SDK'ları");
        tr.line(s.trackerApps + " kullanıcı uygulamasında bilinen takipçi imzası bulundu.");
        int m = 0;
        for (Scanner.AppInfo ap : s.data.apps) {
            if (ap.system || ap.f.trackers.isEmpty() || m++ >= 15) continue;
            StringBuilder sb = new StringBuilder(ap.label + ": ");
            for (int i = 0; i < ap.f.trackers.size(); i++) sb.append(i > 0 ? ", " : "").append(ap.f.trackers.get(i).name);
            tr.line(sb.toString());
        }
    }

    private static void security(ReportDoc d, Summary s) {
        String group = null;
        ReportDoc.Section sec = null;
        for (SystemChecks.Check ck : s.sec) {
            if (!ck.group.equals(group)) {
                group = ck.group;
                sec = d.section(group);
            }
            sec.line(ck.title + " [" + ck.status.label + "]: " + ck.detail);
            for (String it : ck.items) sec.line("    • " + it);
        }
        ReportDoc.Section l = d.section("Kontrol listesi");
        l.line(s.checklistDone + " / " + s.checklistTotal + " madde tamamlandı.");
    }

    private static void weekly(ReportDoc d, Store st, Summary s) {
        long now = System.currentTimeMillis();
        long week = now - 7L * 86400000L;
        ReportDoc.Section a = d.section("Bu hafta");
        List<Diff.Event> ev = st.events();
        int inst = 0, rem = 0, gain = 0, lost = 0;
        for (Diff.Event e : ev) {
            if (e.time < week) continue;
            if (e.type == Diff.INSTALLED) inst++;
            else if (e.type == Diff.REMOVED) rem++;
            else if (e.type == Diff.GAINED) gain++;
            else lost++;
        }
        a.line("Yeni yüklenen: " + inst + "  •  Kaldırılan: " + rem + "  •  Yeni verilen izin: " + gain + "  •  Geri alınan izin: " + lost);
        a.line("Yükleme tarihine göre son 7 günde eklenen uygulama: " + s.newAppsSince(week));
        List<Codec.Hist> h = st.history();
        Codec.Hist prev = null;
        for (Codec.Hist x : h) if (x.time <= week) prev = x;
        if (prev != null) {
            int diff = s.score.score - prev.score;
            a.line("Puan: " + s.score.score + " (geçen hafta " + prev.score + ", " + (diff >= 0 ? "+" : "") + diff + ")");
        } else {
            a.line("Puan: " + s.score.score + " (karşılaştırılacak eski kayıt yok)");
        }
        ReportDoc.Section e = d.section("Değişiklik listesi");
        int n = 0;
        for (int i = ev.size() - 1; i >= 0 && n < 40; i--) {
            if (ev.get(i).time < week) continue;
            e.line(Fmt.date(ev.get(i).time) + " — " + ev.get(i).describe());
            n++;
        }
        if (n == 0) e.line("Bu hafta kayıtlı değişiklik yok.");
        ReportDoc.Section hist = d.section("Kontrol geçmişi");
        int cnt = 0;
        for (int i = h.size() - 1; i >= 0 && cnt < 15; i--, cnt++) {
            Codec.Hist x = h.get(i);
            hist.line(Fmt.date(x.time) + " — puan " + x.score + ", yüksek risk " + x.highRisk + ", takipçili uygulama " + x.trackerApps + ", güvenlik uyarısı " + x.secIssues);
        }
        if (h.isEmpty()) hist.line("Henüz kayıt yok.");
    }
}
