package org.gizlilikmerkezi;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.gizlilikmerkezi.core.Guides;
import org.gizlilikmerkezi.core.RiskEngine;
import org.gizlilikmerkezi.core.Status;

import java.util.List;

/** Tüm ekranların tabanı ve ortak bileşenler. */
public abstract class Screen {
    public int scrollY;
    public boolean scroll = true;

    /** Üst çubuk başlığı; null ise ana ekran (üst çubuk yok). */
    public abstract String title();

    public abstract View build(MainActivity a);

    public interface ScanUser {
        void render(LinearLayout host, Scanner.ScanData d);
    }

    public static View section(Context c, String s) {
        return Ui.section(c, s);
    }

    public static LinearLayout page(Context c) {
        LinearLayout l = Ui.vbox(c);
        l.setPadding(Ui.dp(16), Ui.dp(8), Ui.dp(16), Ui.dp(32));
        return l;
    }

    /** Tarama bitene kadar yükleniyor kartı gösterir, sonra içeriği çizer. */
    public static void withScan(final MainActivity a, final LinearLayout host, final ScanUser u) {
        Scanner.ScanData cached = Scanner.cached();
        if (cached != null && System.currentTimeMillis() - cached.time < 5 * 60 * 1000L) {
            safeRender(a, host, u, cached);
            return;
        }
        LinearLayout card = Ui.card(a);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(new ProgressBar(a), Ui.lp(Ui.dp(40), Ui.dp(40)));
        TextView t = Ui.muted(a, "Yüklü uygulamalar cihazında yerel olarak inceleniyor…");
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(10), 0, 0);
        card.addView(t);
        host.addView(card);
        Scanner.get(a, false, new Scanner.Callback() {
            public void done(Scanner.ScanData d) {
                host.removeAllViews();
                safeRender(a, host, u, d);
            }
        });
    }

    private static void safeRender(MainActivity a, LinearLayout host, ScanUser u, Scanner.ScanData d) {
        try {
            u.render(host, d);
        } catch (Throwable t) {
            host.addView(errorCard(a, t));
        }
    }

    public static View errorCard(Context c, Throwable t) {
        LinearLayout card = Ui.card(c);
        card.addView(Ui.text(c, "Bu bölüm yüklenemedi", 16, Ui.DANGER, true));
        card.addView(Ui.muted(c, "Beklenmeyen bir hata oluştu: " + t.getClass().getSimpleName()
                + (t.getMessage() != null ? " — " + t.getMessage() : "") + ". Diğer bölümler çalışmaya devam eder."));
        return card;
    }

    public static View guideCard(Context c, Guides.Guide g) {
        LinearLayout card = Ui.card(c);
        card.addView(Ui.h2(c, g.title));
        card.addView(Ui.body(c, g.intro));
        for (String p : g.points) card.addView(bullet(c, p));
        return card;
    }

    public static View bullet(Context c, String s) {
        LinearLayout r = Ui.hbox(c);
        r.setGravity(Gravity.TOP);
        TextView dot = Ui.text(c, "•", 14.5f, Ui.ACCENT, true);
        dot.setLayoutParams(Ui.lpm(Ui.WRAP, Ui.WRAP, 2, 0, 8, 0));
        r.addView(dot);
        TextView t = Ui.text(c, s, 14, Ui.TEXT, false);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
        r.addView(t);
        r.setPadding(0, Ui.dp(3), 0, Ui.dp(3));
        return r;
    }

    public static View statCell(Context c, String value, String label, int color) {
        LinearLayout l = Ui.vbox(c);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.addView(Ui.text(c, value, 24, color, true));
        TextView t = Ui.text(c, label, 11.5f, Ui.MUTED, false);
        t.setGravity(Gravity.CENTER);
        t.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 4, 0, 0));
        l.addView(t);
        l.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
        return l;
    }

    public static View statRow(Context c, View... cells) {
        LinearLayout r = Ui.hbox(c);
        for (View v : cells) r.addView(v);
        return r;
    }

    public static View appRow(final MainActivity a, final Scanner.AppInfo ap, CharSequence sub, boolean showBadge) {
        View badge = null;
        if (showBadge) badge = Ui.badge(a, ap.risk.levelLabel(), Ui.levelColor(ap.risk.level));
        return Ui.row(a, Ui.appIcon(a, ap.pkg, 40), ap.label, sub, badge, new Runnable() {
            public void run() {
                a.push(new Screens.AppDetail(ap.pkg));
            }
        });
    }

    public static View checkCard(final MainActivity a, final SystemChecks.Check ck) {
        LinearLayout card = Ui.card(a);
        LinearLayout top = Ui.hbox(a);
        top.addView(Ui.iconBox(a, Ui.statusIcon(ck.status), Ui.statusColor(ck.status)));
        TextView t = Ui.text(a, ck.title, 15.5f, Ui.TEXT, true);
        top.addView(t, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
        top.addView(Ui.statusPill(a, ck.status));
        card.addView(top);
        TextView d = Ui.text(a, ck.detail, 13.5f, Ui.MUTED, false);
        d.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 10, 0, 0));
        d.setTextIsSelectable(false);
        card.addView(d);
        List<String> items = ck.items;
        for (int i = 0; i < items.size(); i++) card.addView(bullet(a, items.get(i)));
        if (ck.action != null && ck.actionLabel != null) {
            final android.content.Intent[] act = ck.action;
            TextView b = Ui.button(a, ck.actionLabel, 1, new Runnable() {
                public void run() {
                    a.open(act);
                }
            });
            b.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 12, 0, 0));
            card.addView(b);
        }
        return card;
    }

    public static View warningRow(Context c, RiskEngine.Warning w) {
        LinearLayout l = Ui.vbox(c);
        l.setPadding(0, Ui.dp(8), 0, Ui.dp(8));
        LinearLayout top = Ui.hbox(c);
        top.addView(new Ui.IconView(c, w.severity >= 2 ? "warning" : "info", Ui.dp(18), Ui.severityColor(w.severity)));
        TextView t = Ui.text(c, w.title, 14.5f, Ui.TEXT, true);
        t.setLayoutParams(Ui.lpm(0, Ui.WRAP, 8, 0, 0, 0));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1f;
        top.addView(t);
        l.addView(top);
        TextView d = Ui.text(c, w.detail, 13, Ui.MUTED, false);
        d.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 26, 4, 0, 0));
        l.addView(d);
        return l;
    }

    public static String statusSummary(Status s) {
        return s.label;
    }
}
