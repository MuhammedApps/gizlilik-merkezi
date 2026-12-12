package org.gizlilikmerkezi;

import android.content.Context;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/** Birden çok ekranın kullandığı küçük bileşenler. */
public final class Widgets {
    private Widgets() {
    }

    public interface RowMaker {
        View make(int index);
    }

    public interface Change {
        void changed(boolean on);
    }

    public static TextView chip(Context c, String label, boolean selected, final Runnable onClick) {
        TextView t = Ui.text(c, label, 13, selected ? Ui.ON_ACCENT : Ui.TEXT, true);
        t.setPadding(Ui.dp(14), Ui.dp(8), Ui.dp(14), Ui.dp(8));
        Ui.ripple(t, selected ? Ui.ACCENT : Ui.CARD2, 20);
        t.setClickable(true);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                onClick.run();
            }
        });
        t.setLayoutParams(Ui.lpm(Ui.WRAP, Ui.WRAP, 0, 0, 8, 8));
        return t;
    }

    /** Sığmayan çipleri alt satıra saran basit akış düzeni yerine yatay satırlar. */
    public static LinearLayout chipRow(Context c) {
        LinearLayout r = Ui.hbox(c);
        r.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 0, 0, 4));
        return r;
    }

    public static View scroll(Context c, LinearLayout inner) {
        android.widget.HorizontalScrollView h = new android.widget.HorizontalScrollView(c);
        h.setHorizontalScrollBarEnabled(false);
        h.addView(inner);
        h.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 0, 0, 4));
        return h;
    }

    public static EditText edit(Context c, String hint, boolean password) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setTextColor(Ui.TEXT);
        e.setHintTextColor(Ui.MUTED);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12));
        e.setBackground(Ui.round(Ui.CARD2, 14));
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        e.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 0, 0, 10));
        return e;
    }

    public static View switchRow(Context c, String title, String sub, boolean on, final Change ch) {
        LinearLayout r = Ui.hbox(c);
        r.setPadding(0, Ui.dp(8), 0, Ui.dp(8));
        LinearLayout mid = Ui.vbox(c);
        mid.addView(Ui.text(c, title, 15, Ui.TEXT, true));
        if (sub != null && sub.length() > 0) {
            TextView s = Ui.text(c, sub, 12.5f, Ui.MUTED, false);
            s.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 2, 0, 0));
            mid.addView(s);
        }
        r.addView(mid, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
        Switch sw = new Switch(c);
        sw.setChecked(on);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                ch.changed(checked);
            }
        });
        LinearLayout.LayoutParams p = Ui.lp(Ui.WRAP, Ui.WRAP);
        p.leftMargin = Ui.dp(10);
        r.addView(sw, p);
        return r;
    }

    /** Onay kutulu liste maddesi (kontrol listeleri). */
    public static View checkRow(Context c, String text, String hint, boolean on, final Change ch) {
        LinearLayout r = Ui.hbox(c);
        r.setGravity(Gravity.TOP);
        r.setPadding(0, Ui.dp(8), 0, Ui.dp(8));
        android.widget.CheckBox cb = new android.widget.CheckBox(c);
        cb.setChecked(on);
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                ch.changed(checked);
            }
        });
        r.addView(cb, Ui.lpm(Ui.WRAP, Ui.WRAP, 0, 0, 6, 0));
        LinearLayout mid = Ui.vbox(c);
        mid.addView(Ui.text(c, text, 14.5f, Ui.TEXT, false));
        if (hint != null && hint.length() > 0) {
            TextView s = Ui.text(c, hint, 12, Ui.MUTED, false);
            s.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 3, 0, 0));
            mid.addView(s);
        }
        r.addView(mid, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
        return r;
    }

    /** Uzun listeleri 40'ar satırla gösterir, "Daha fazla" ile devam eder. */
    public static void paged(final Context c, final LinearLayout host, final int total, final RowMaker rm, int from) {
        final int page = 40;
        int to = Math.min(total, from + page);
        for (int i = from; i < to; i++) host.addView(rm.make(i));
        if (to < total) {
            final int next = to;
            final View[] btn = new View[1];
            btn[0] = Ui.button(c, "Daha fazla göster (" + (total - to) + ")", 1, new Runnable() {
                public void run() {
                    host.removeView(btn[0]);
                    paged(c, host, total, rm, next);
                }
            });
            host.addView(btn[0]);
        }
    }

    public static TextView note(Context c, String s) {
        TextView t = Ui.text(c, s, 12.5f, Ui.MUTED, false);
        t.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 4, 4, 4, 12));
        return t;
    }
}
