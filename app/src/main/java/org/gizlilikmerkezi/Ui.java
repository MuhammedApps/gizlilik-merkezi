package org.gizlilikmerkezi;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.gizlilikmerkezi.core.Status;

/** Tasarım sistemi: renkler, bileşen yardımcıları ve çizilmiş ikonlar. Harici kaynak/kütüphane kullanmaz. */
public final class Ui {
    public static boolean dark = true;
    public static int BG, CARD, CARD2, TEXT, MUTED, ACCENT, ON_ACCENT, WARN, DANGER, INFO, DIVIDER;
    public static float density = 3f;

    public static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    public static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Ui() {
    }

    public static void init(Context c, int mode) {
        boolean sys = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        dark = mode == 2 || (mode == 0 && sys);
        density = c.getResources().getDisplayMetrics().density;
        if (dark) {
            BG = 0xFF0A0A0B;
            CARD = 0xFF1C1C1E;
            CARD2 = 0xFF2A2A2D;
            TEXT = 0xFFFFFFFF;
            MUTED = 0xFF9A9AA2;
            ACCENT = 0xFF22C55E;
            ON_ACCENT = 0xFF04210F;
            WARN = 0xFFF5A524;
            DANGER = 0xFFF2555A;
            INFO = 0xFF4DA3FF;
            DIVIDER = 0xFF2C2C2E;
        } else {
            BG = 0xFFF2F3F5;
            CARD = 0xFFFFFFFF;
            CARD2 = 0xFFE8EAED;
            TEXT = 0xFF111113;
            MUTED = 0xFF63636B;
            ACCENT = 0xFF15803D;
            ON_ACCENT = 0xFFFFFFFF;
            WARN = 0xFFB45309;
            DANGER = 0xFFC62828;
            INFO = 0xFF1D6FD1;
            DIVIDER = 0xFFD9DBE0;
        }
    }

    public static int dp(float v) {
        return Math.round(v * density);
    }

    public static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | (a << 24);
    }

    public static int statusColor(Status s) {
        switch (s) {
            case OK: return ACCENT;
            case WARN: return WARN;
            case FAIL: return DANGER;
            case INFO: return INFO;
            default: return MUTED;
        }
    }

    public static String statusIcon(Status s) {
        switch (s) {
            case OK: return "check";
            case WARN: return "warning";
            case FAIL: return "warning";
            case INFO: return "info";
            default: return "info";
        }
    }

    public static int levelColor(int level) {
        return level >= 2 ? DANGER : level == 1 ? WARN : ACCENT;
    }

    public static int severityColor(int sev) {
        return sev >= 3 ? DANGER : sev == 2 ? WARN : INFO;
    }

    // ---------- Temel görünümler ----------

    public static GradientDrawable round(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    public static void ripple(View v, int fill, float radiusDp) {
        GradientDrawable base = round(fill, radiusDp);
        GradientDrawable mask = round(0xFFFFFFFF, radiusDp);
        int rc = dark ? 0x33FFFFFF : 0x22000000;
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(rc), base, mask));
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lpm(int w, int h, float l, float t, float r, float b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    public static LinearLayout vbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout hbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static TextView text(Context c, CharSequence s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setIncludeFontPadding(false);
        t.setLineSpacing(0, 1.18f);
        return t;
    }

    public static TextView h1(Context c, String s) {
        TextView t = text(c, s, 30, TEXT, true);
        t.setLayoutParams(lpm(MATCH, WRAP, 0, 0, 0, 6));
        return t;
    }

    public static TextView h2(Context c, String s) {
        TextView t = text(c, s, 18, TEXT, true);
        t.setLayoutParams(lpm(MATCH, WRAP, 0, 0, 0, 6));
        return t;
    }

    public static TextView body(Context c, CharSequence s) {
        TextView t = text(c, s, 14.5f, TEXT, false);
        t.setLayoutParams(lpm(MATCH, WRAP, 0, 0, 0, 8));
        return t;
    }

    public static TextView muted(Context c, CharSequence s) {
        TextView t = text(c, s, 13, MUTED, false);
        t.setLayoutParams(lpm(MATCH, WRAP, 0, 0, 0, 8));
        return t;
    }

    public static TextView section(Context c, String s) {
        TextView t = text(c, s.toUpperCase(new java.util.Locale("tr", "TR")), 12, MUTED, true);
        t.setLetterSpacing(0.06f);
        t.setLayoutParams(lpm(MATCH, WRAP, 4, 14, 0, 8));
        return t;
    }

    public static View spacer(Context c, float h) {
        View v = new View(c);
        v.setLayoutParams(lp(MATCH, dp(h)));
        return v;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(DIVIDER);
        v.setLayoutParams(lpm(MATCH, 1, 0, 8, 0, 8));
        return v;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = vbox(c);
        l.setBackground(round(CARD, 20));
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        l.setLayoutParams(lpm(MATCH, WRAP, 0, 0, 0, 12));
        return l;
    }

    public static LinearLayout clickCard(Context c, final Runnable onClick) {
        LinearLayout l = vbox(c);
        ripple(l, CARD, 20);
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        l.setLayoutParams(lpm(MATCH, WRAP, 0, 0, 0, 12));
        if (onClick != null) {
            l.setClickable(true);
            l.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    onClick.run();
                }
            });
        }
        return l;
    }

    /** Ana ekran döşemesi (ekran görüntüsündeki gibi: ikon üstte, başlık altta). */
    public static View tile(Context c, String icon, String title, final Runnable onClick) {
        LinearLayout l = vbox(c);
        ripple(l, CARD, 20);
        l.setPadding(dp(18), dp(18), dp(14), dp(16));
        l.setMinimumHeight(dp(116));
        l.setClickable(true);
        l.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                onClick.run();
            }
        });
        l.addView(new IconView(c, icon, dp(24), TEXT));
        View sp = new View(c);
        sp.setLayoutParams(new LinearLayout.LayoutParams(1, 0, 1f));
        l.addView(sp);
        TextView t = text(c, title, 17, TEXT, true);
        l.addView(t, lp(MATCH, WRAP));
        return l;
    }

    public static TextView button(Context c, String label, int style, final Runnable onClick) {
        TextView t = text(c, label, 14.5f, style == 0 ? ON_ACCENT : style == 2 ? DANGER : TEXT, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(16), dp(13), dp(16), dp(13));
        int fill = style == 0 ? ACCENT : style == 2 ? alpha(DANGER, 0x26) : CARD2;
        ripple(t, fill, 14);
        t.setClickable(true);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                onClick.run();
            }
        });
        t.setLayoutParams(lpm(MATCH, WRAP, 0, 0, 0, 8));
        return t;
    }

    public static TextView badge(Context c, String label, int color) {
        TextView t = text(c, label, 11.5f, color, true);
        t.setPadding(dp(9), dp(4), dp(9), dp(4));
        t.setBackground(round(alpha(color, 0x2B), 20));
        return t;
    }

    public static View iconBox(Context c, String icon, int color) {
        FrameLayout f = new FrameLayout(c);
        f.setBackground(round(alpha(color, 0x26), 12));
        IconView iv = new IconView(c, icon, dp(20), color);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER);
        f.addView(iv, p);
        f.setLayoutParams(lpm(dp(40), dp(40), 0, 0, 12, 0));
        return f;
    }

    /** Standart satır: [ikon] başlık/alt başlık [sağ görünüm] */
    public static LinearLayout row(Context c, View leading, CharSequence title, CharSequence sub, View trailing, final Runnable onClick) {
        LinearLayout r = hbox(c);
        r.setPadding(0, dp(8), 0, dp(8));
        if (leading != null) r.addView(leading);
        LinearLayout mid = vbox(c);
        TextView t = text(c, title, 15, TEXT, true);
        mid.addView(t, lp(MATCH, WRAP));
        if (sub != null && sub.length() > 0) {
            TextView s = text(c, sub, 12.5f, MUTED, false);
            s.setLayoutParams(lpm(MATCH, WRAP, 0, 2, 0, 0));
            mid.addView(s);
        }
        r.addView(mid, new LinearLayout.LayoutParams(0, WRAP, 1f));
        if (trailing != null) {
            LinearLayout.LayoutParams tp = lp(WRAP, WRAP);
            tp.leftMargin = dp(8);
            r.addView(trailing, tp);
        }
        if (onClick != null) {
            r.setClickable(true);
            ripple(r, 0x00000000, 12);
            r.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    onClick.run();
                }
            });
        }
        return r;
    }

    public static View chevron(Context c) {
        return new IconView(c, "chevron", dp(18), MUTED);
    }

    public static View statusDot(Context c, Status s) {
        View v = new View(c);
        v.setBackground(round(statusColor(s), 8));
        v.setLayoutParams(lpm(dp(10), dp(10), 0, 0, 8, 0));
        return v;
    }

    public static TextView statusPill(Context c, Status s) {
        return badge(c, s.label, statusColor(s));
    }

    public static ImageView appIcon(Context c, String pkg, int sizeDp) {
        ImageView iv = new ImageView(c);
        try {
            PackageManager pm = c.getPackageManager();
            Drawable d = pm.getApplicationIcon(pkg);
            iv.setImageDrawable(d);
        } catch (Throwable e) {
            iv.setImageDrawable(round(CARD2, 10));
        }
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setLayoutParams(lpm(dp(sizeDp), dp(sizeDp), 0, 0, 12, 0));
        return iv;
    }

    public static View bar(Context c, final float frac, final int color) {
        View v = new View(c) {
            protected void onDraw(Canvas cv) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                float h = getHeight();
                p.setColor(CARD2);
                cv.drawRoundRect(new RectF(0, 0, getWidth(), h), h / 2, h / 2, p);
                p.setColor(color);
                float w = Math.max(h, getWidth() * Math.max(0f, Math.min(1f, frac)));
                cv.drawRoundRect(new RectF(0, 0, w, h), h / 2, h / 2, p);
            }
        };
        v.setLayoutParams(lpm(MATCH, dp(8), 0, 4, 0, 4));
        return v;
    }

    // ---------- İkonlar ----------

    public static final class IconView extends View {
        private final String name;
        private final int color;
        private final int size;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        public IconView(Context c, String name, int sizePx, int color) {
            super(c);
            this.name = name;
            this.color = color;
            this.size = sizePx;
            setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(size, size);
        }

        @Override
        protected void onDraw(Canvas c) {
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.8f);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            c.save();
            float s = size / 24f;
            c.scale(s, s);
            Icons.draw(c, name, p);
            c.restore();
        }
    }

    static final class Icons {
        private Icons() {
        }

        static void line(Canvas c, Paint p, float x1, float y1, float x2, float y2) {
            c.drawLine(x1, y1, x2, y2, p);
        }

        static void rr(Canvas c, Paint p, float l, float t, float r, float b, float rad) {
            c.drawRoundRect(new RectF(l, t, r, b), rad, rad, p);
        }

        static void arc(Canvas c, Paint p, float l, float t, float r, float b, float start, float sweep) {
            c.drawArc(new RectF(l, t, r, b), start, sweep, false, p);
        }

        static void dot(Canvas c, Paint p, float x, float y, float r) {
            Paint.Style st = p.getStyle();
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(x, y, r, p);
            p.setStyle(st);
        }

        static void poly(Canvas c, Paint p, boolean close, float... xy) {
            Path path = new Path();
            path.moveTo(xy[0], xy[1]);
            for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i], xy[i + 1]);
            if (close) path.close();
            c.drawPath(path, p);
        }

        static void draw(Canvas c, String n, Paint p) {
            if ("key".equals(n)) {
                c.drawCircle(8.5f, 15.5f, 4f, p);
                line(c, p, 11.5f, 12.5f, 20f, 4f);
                line(c, p, 17f, 7f, 19.5f, 9.5f);
            } else if ("grid".equals(n)) {
                rr(c, p, 3.5f, 3.5f, 10.5f, 10.5f, 1.8f);
                rr(c, p, 13.5f, 3.5f, 20.5f, 10.5f, 1.8f);
                rr(c, p, 3.5f, 13.5f, 10.5f, 20.5f, 1.8f);
                rr(c, p, 13.5f, 13.5f, 20.5f, 20.5f, 1.8f);
            } else if ("phone".equals(n)) {
                rr(c, p, 6.5f, 2.5f, 17.5f, 21.5f, 2.5f);
                dot(c, p, 12f, 18.3f, 0.9f);
            } else if ("antenna".equals(n)) {
                dot(c, p, 12f, 9f, 1.5f);
                arc(c, p, 8f, 5f, 16f, 13f, -45f, 90f);
                arc(c, p, 8f, 5f, 16f, 13f, 135f, 90f);
                arc(c, p, 4.5f, 1.5f, 19.5f, 16.5f, -45f, 90f);
                arc(c, p, 4.5f, 1.5f, 19.5f, 16.5f, 135f, 90f);
                line(c, p, 12f, 10.5f, 8.5f, 21f);
                line(c, p, 12f, 10.5f, 15.5f, 21f);
                line(c, p, 9.8f, 16.5f, 14.2f, 16.5f);
            } else if ("shield".equals(n) || "shieldplain".equals(n)) {
                Path s = new Path();
                s.moveTo(12f, 2.8f);
                s.lineTo(19.8f, 5.6f);
                s.lineTo(19.8f, 11.8f);
                s.cubicTo(19.8f, 16.5f, 16.5f, 20f, 12f, 21.4f);
                s.cubicTo(7.5f, 20f, 4.2f, 16.5f, 4.2f, 11.8f);
                s.lineTo(4.2f, 5.6f);
                s.close();
                c.drawPath(s, p);
                if ("shield".equals(n)) poly(c, p, false, 8.6f, 12f, 11f, 14.4f, 15.6f, 9.6f);
            } else if ("fingerprint".equals(n)) {
                arc(c, p, 9f, 9f, 15f, 15f, 200f, 300f);
                arc(c, p, 6f, 6f, 18f, 18f, 170f, 240f);
                arc(c, p, 3.2f, 3.2f, 20.8f, 20.8f, 190f, 220f);
                line(c, p, 12f, 12f, 12f, 16.5f);
                line(c, p, 8.2f, 14f, 8.2f, 19f);
                line(c, p, 15.8f, 11f, 15.8f, 17.5f);
                line(c, p, 4.8f, 15f, 5.2f, 18f);
                line(c, p, 19.2f, 14f, 18.5f, 19f);
            } else if ("doc".equals(n)) {
                rr(c, p, 5f, 3f, 19f, 21f, 2.8f);
                line(c, p, 8.5f, 9f, 15.5f, 9f);
                line(c, p, 8.5f, 13f, 15.5f, 13f);
                line(c, p, 8.5f, 17f, 12.5f, 17f);
            } else if ("book".equals(n)) {
                Path s = new Path();
                s.moveTo(12f, 6f);
                s.cubicTo(10f, 4.5f, 7f, 4f, 3f, 4.5f);
                s.lineTo(3f, 18.5f);
                s.cubicTo(7f, 18f, 10f, 18.5f, 12f, 20f);
                s.cubicTo(14f, 18.5f, 17f, 18f, 21f, 18.5f);
                s.lineTo(21f, 4.5f);
                s.cubicTo(17f, 4f, 14f, 4.5f, 12f, 6f);
                s.close();
                c.drawPath(s, p);
                line(c, p, 12f, 6f, 12f, 20f);
            } else if ("tools".equals(n)) {
                line(c, p, 4f, 7f, 20f, 7f);
                line(c, p, 4f, 12f, 20f, 12f);
                line(c, p, 4f, 17f, 20f, 17f);
                Paint f = new Paint(p);
                f.setStyle(Paint.Style.FILL);
                f.setColor(Ui.CARD);
                c.drawCircle(9f, 7f, 2.3f, f);
                c.drawCircle(15f, 12f, 2.3f, f);
                c.drawCircle(8f, 17f, 2.3f, f);
                c.drawCircle(9f, 7f, 2.3f, p);
                c.drawCircle(15f, 12f, 2.3f, p);
                c.drawCircle(8f, 17f, 2.3f, p);
            } else if ("user".equals(n)) {
                c.drawCircle(12f, 8f, 4f, p);
                Path s = new Path();
                s.moveTo(4.5f, 21f);
                s.cubicTo(4.5f, 16.5f, 8f, 14f, 12f, 14f);
                s.cubicTo(16f, 14f, 19.5f, 16.5f, 19.5f, 21f);
                c.drawPath(s, p);
            } else if ("eye".equals(n)) {
                Path s = new Path();
                s.moveTo(2f, 12f);
                s.cubicTo(5f, 6.5f, 9f, 5f, 12f, 5f);
                s.cubicTo(15f, 5f, 19f, 6.5f, 22f, 12f);
                s.cubicTo(19f, 17.5f, 15f, 19f, 12f, 19f);
                s.cubicTo(9f, 19f, 5f, 17.5f, 2f, 12f);
                s.close();
                c.drawPath(s, p);
                c.drawCircle(12f, 12f, 3f, p);
            } else if ("bell".equals(n)) {
                Path s = new Path();
                s.moveTo(6f, 16.5f);
                s.lineTo(6f, 11f);
                s.cubicTo(6f, 7.5f, 8.5f, 5f, 12f, 5f);
                s.cubicTo(15.5f, 5f, 18f, 7.5f, 18f, 11f);
                s.lineTo(18f, 16.5f);
                s.lineTo(20f, 18.5f);
                s.lineTo(4f, 18.5f);
                s.close();
                c.drawPath(s, p);
                line(c, p, 12f, 3f, 12f, 5f);
                arc(c, p, 9.5f, 17f, 14.5f, 22f, 0f, 180f);
            } else if ("gear".equals(n)) {
                c.drawCircle(12f, 12f, 3.2f, p);
                c.drawCircle(12f, 12f, 7.2f, p);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * i / 4;
                    float cs = (float) Math.cos(a), sn = (float) Math.sin(a);
                    line(c, p, 12f + cs * 7.2f, 12f + sn * 7.2f, 12f + cs * 9.8f, 12f + sn * 9.8f);
                }
            } else if ("camera".equals(n)) {
                rr(c, p, 3f, 7f, 21f, 20f, 2.8f);
                c.drawCircle(12f, 13.5f, 3.6f, p);
                poly(c, p, false, 8.5f, 7f, 10f, 4.5f, 14f, 4.5f, 15.5f, 7f);
            } else if ("mic".equals(n)) {
                rr(c, p, 9f, 3f, 15f, 14f, 3f);
                arc(c, p, 5.5f, 6f, 18.5f, 19f, 0f, 180f);
                line(c, p, 12f, 19f, 12f, 22f);
            } else if ("pin".equals(n)) {
                Path s = new Path();
                s.moveTo(12f, 21.5f);
                s.cubicTo(7f, 15.5f, 5f, 12.5f, 5f, 9.5f);
                s.cubicTo(5f, 5.6f, 8.1f, 2.5f, 12f, 2.5f);
                s.cubicTo(15.9f, 2.5f, 19f, 5.6f, 19f, 9.5f);
                s.cubicTo(19f, 12.5f, 17f, 15.5f, 12f, 21.5f);
                s.close();
                c.drawPath(s, p);
                c.drawCircle(12f, 9.5f, 2.5f, p);
            } else if ("chat".equals(n)) {
                rr(c, p, 3f, 4f, 21f, 16f, 3f);
                poly(c, p, false, 8f, 16f, 8f, 21f, 13f, 16f);
            } else if ("call".equals(n)) {
                Path s = new Path();
                s.moveTo(5f, 4f);
                s.lineTo(9f, 4f);
                s.lineTo(11f, 9f);
                s.lineTo(8.5f, 10.5f);
                s.cubicTo(9.7f, 13f, 11f, 14.3f, 13.5f, 15.5f);
                s.lineTo(15f, 13f);
                s.lineTo(20f, 15f);
                s.lineTo(20f, 19f);
                s.cubicTo(20f, 20f, 19f, 21f, 18f, 21f);
                s.cubicTo(10f, 20.5f, 3.5f, 14f, 3f, 6f);
                s.cubicTo(3f, 5f, 4f, 4f, 5f, 4f);
                s.close();
                c.drawPath(s, p);
            } else if ("calendar".equals(n)) {
                rr(c, p, 3f, 5f, 21f, 21f, 2.8f);
                line(c, p, 3f, 10f, 21f, 10f);
                line(c, p, 8f, 2.5f, 8f, 6.5f);
                line(c, p, 16f, 2.5f, 16f, 6.5f);
            } else if ("image".equals(n)) {
                rr(c, p, 3f, 4f, 21f, 20f, 2.8f);
                c.drawCircle(9f, 10f, 1.8f, p);
                poly(c, p, false, 3.5f, 17.5f, 9f, 12.5f, 13f, 16f, 16f, 13.5f, 20.5f, 18f);
            } else if ("folder".equals(n)) {
                Path s = new Path();
                s.moveTo(3f, 7f);
                s.cubicTo(3f, 5.8f, 3.8f, 5f, 5f, 5f);
                s.lineTo(9.5f, 5f);
                s.lineTo(11.5f, 7.5f);
                s.lineTo(19f, 7.5f);
                s.cubicTo(20.2f, 7.5f, 21f, 8.3f, 21f, 9.5f);
                s.lineTo(21f, 18f);
                s.cubicTo(21f, 19.2f, 20.2f, 20f, 19f, 20f);
                s.lineTo(5f, 20f);
                s.cubicTo(3.8f, 20f, 3f, 19.2f, 3f, 18f);
                s.close();
                c.drawPath(s, p);
            } else if ("radar".equals(n)) {
                dot(c, p, 12f, 12f, 1.8f);
                c.drawCircle(12f, 12f, 5.5f, p);
                c.drawCircle(12f, 12f, 9.5f, p);
            } else if ("heart".equals(n)) {
                Path s = new Path();
                s.moveTo(12f, 20.5f);
                s.cubicTo(5f, 15.5f, 3f, 11.5f, 3f, 8.5f);
                s.cubicTo(3f, 5.8f, 5f, 4f, 7.3f, 4f);
                s.cubicTo(9.3f, 4f, 11f, 5.2f, 12f, 7f);
                s.cubicTo(13f, 5.2f, 14.7f, 4f, 16.7f, 4f);
                s.cubicTo(19f, 4f, 21f, 5.8f, 21f, 8.5f);
                s.cubicTo(21f, 11.5f, 19f, 15.5f, 12f, 20.5f);
                s.close();
                c.drawPath(s, p);
            } else if ("wifi".equals(n)) {
                arc(c, p, 7f, 13f, 17f, 23f, 225f, 90f);
                arc(c, p, 3f, 9f, 21f, 27f, 228f, 84f);
                arc(c, p, -1f, 5f, 25f, 31f, 230f, 80f);
                dot(c, p, 12f, 19.5f, 1.3f);
            } else if ("lock".equals(n)) {
                rr(c, p, 5f, 10.5f, 19f, 21f, 2.8f);
                arc(c, p, 8f, 3f, 16f, 13f, 180f, 180f);
                dot(c, p, 12f, 15.7f, 1.3f);
            } else if ("info".equals(n)) {
                c.drawCircle(12f, 12f, 9f, p);
                line(c, p, 12f, 11f, 12f, 16.5f);
                dot(c, p, 12f, 7.8f, 0.9f);
            } else if ("warning".equals(n)) {
                poly(c, p, true, 12f, 3.5f, 21.5f, 20f, 2.5f, 20f);
                line(c, p, 12f, 9.5f, 12f, 14f);
                dot(c, p, 12f, 17f, 0.9f);
            } else if ("check".equals(n)) {
                poly(c, p, false, 5f, 12.5f, 10f, 17.5f, 19f, 7f);
            } else if ("chevron".equals(n)) {
                poly(c, p, false, 9f, 5.5f, 15.5f, 12f, 9f, 18.5f);
            } else if ("back".equals(n)) {
                line(c, p, 20f, 12f, 5f, 12f);
                poly(c, p, false, 11f, 6f, 5f, 12f, 11f, 18f);
            } else if ("search".equals(n)) {
                c.drawCircle(10.5f, 10.5f, 6.5f, p);
                line(c, p, 15.5f, 15.5f, 21f, 21f);
            } else if ("copy".equals(n)) {
                rr(c, p, 8f, 8f, 20f, 21f, 2.5f);
                Path s = new Path();
                s.moveTo(16f, 8f);
                s.lineTo(16f, 5.5f);
                s.cubicTo(16f, 4.4f, 15.1f, 3.5f, 14f, 3.5f);
                s.lineTo(5.5f, 3.5f);
                s.cubicTo(4.4f, 3.5f, 3.5f, 4.4f, 3.5f, 5.5f);
                s.lineTo(3.5f, 14f);
                s.cubicTo(3.5f, 15.1f, 4.4f, 16f, 5.5f, 16f);
                s.lineTo(8f, 16f);
                c.drawPath(s, p);
            } else if ("share".equals(n)) {
                c.drawCircle(18f, 5.5f, 2.5f, p);
                c.drawCircle(6f, 12f, 2.5f, p);
                c.drawCircle(18f, 18.5f, 2.5f, p);
                line(c, p, 8.2f, 10.8f, 15.8f, 6.7f);
                line(c, p, 8.2f, 13.2f, 15.8f, 17.3f);
            } else if ("download".equals(n)) {
                line(c, p, 12f, 3.5f, 12f, 15f);
                poly(c, p, false, 6.5f, 10.5f, 12f, 16f, 17.5f, 10.5f);
                line(c, p, 4.5f, 20.5f, 19.5f, 20.5f);
            } else if ("trash".equals(n)) {
                line(c, p, 4f, 6.5f, 20f, 6.5f);
                poly(c, p, false, 6.5f, 6.5f, 6.5f, 19f, 8.5f, 21f, 15.5f, 21f, 17.5f, 19f, 17.5f, 6.5f);
                poly(c, p, false, 9.5f, 6.5f, 9.5f, 4.5f, 14.5f, 4.5f, 14.5f, 6.5f);
                line(c, p, 10f, 10.5f, 10f, 17f);
                line(c, p, 14f, 10.5f, 14f, 17f);
            } else if ("qr".equals(n)) {
                rr(c, p, 3.5f, 3.5f, 10.5f, 10.5f, 1.2f);
                rr(c, p, 13.5f, 3.5f, 20.5f, 10.5f, 1.2f);
                rr(c, p, 3.5f, 13.5f, 10.5f, 20.5f, 1.2f);
                dot(c, p, 6.9f, 6.9f, 1.2f);
                dot(c, p, 17f, 6.9f, 1.2f);
                dot(c, p, 6.9f, 17f, 1.2f);
                dot(c, p, 14.5f, 14.5f, 1f);
                dot(c, p, 19f, 14.5f, 1f);
                dot(c, p, 14.5f, 19f, 1f);
                dot(c, p, 19f, 19f, 1f);
            } else if ("globe".equals(n)) {
                c.drawCircle(12f, 12f, 9f, p);
                arc(c, p, 8f, 3f, 16f, 21f, 0f, 360f);
                line(c, p, 3f, 12f, 21f, 12f);
            } else if ("clip".equals(n)) {
                rr(c, p, 5f, 5f, 19f, 21f, 2.8f);
                rr(c, p, 9f, 2.5f, 15f, 7f, 1.6f);
            } else if ("history".equals(n)) {
                c.drawCircle(12f, 12f, 9f, p);
                poly(c, p, false, 12f, 7f, 12f, 12f, 15.5f, 14f);
            } else if ("chart".equals(n)) {
                line(c, p, 4f, 20f, 20f, 20f);
                rr(c, p, 6f, 12f, 9f, 20f, 0.8f);
                rr(c, p, 10.5f, 7f, 13.5f, 20f, 0.8f);
                rr(c, p, 15f, 14f, 18f, 20f, 0.8f);
            } else if ("refresh".equals(n)) {
                arc(c, p, 4.5f, 4.5f, 19.5f, 19.5f, -40f, 280f);
                poly(c, p, false, 17.5f, 2.8f, 18.7f, 7.4f, 14.2f, 8.3f);
            } else if ("external".equals(n)) {
                poly(c, p, false, 14f, 4f, 20f, 4f, 20f, 10f);
                line(c, p, 20f, 4f, 11f, 13f);
                poly(c, p, false, 17f, 14f, 17f, 19f, 5f, 19f, 5f, 7f, 10f, 7f);
            } else if ("bolt".equals(n)) {
                poly(c, p, true, 13f, 2.5f, 5f, 13.5f, 11f, 13.5f, 10f, 21.5f, 19f, 10f, 12.5f, 10f);
            } else {
                c.drawCircle(12f, 12f, 8f, p);
            }
        }
    }

    // ---------- Puan göstergesi ve çizgi grafik ----------

    public static final class GaugeView extends View {
        private final int score;
        private final String sub;
        private final int color;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        public GaugeView(Context c, int score, String sub) {
            super(c);
            this.score = score;
            this.sub = sub;
            this.color = score >= 70 ? ACCENT : score >= 50 ? WARN : DANGER;
            setLayoutParams(new LinearLayout.LayoutParams(dp(112), dp(112)));
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), stroke = dp(10);
            RectF r = new RectF(stroke / 2, stroke / 2, w - stroke / 2, w - stroke / 2);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(CARD2);
            c.drawArc(r, 0, 360, false, p);
            p.setColor(color);
            c.drawArc(r, -90, 360f * score / 100f, false, p);
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.CENTER);
            p.setColor(TEXT);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(dp(34));
            c.drawText(String.valueOf(score), w / 2, w / 2 + dp(8), p);
            p.setTypeface(Typeface.DEFAULT);
            p.setColor(MUTED);
            p.setTextSize(dp(11));
            c.drawText(sub, w / 2, w / 2 + dp(26), p);
        }
    }

    public static final class SparkView extends View {
        private final int[] vals;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        public SparkView(Context c, int[] vals) {
            super(c);
            this.vals = vals;
            setLayoutParams(lpm(MATCH, dp(90), 0, 4, 0, 4));
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), pad = dp(6);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1);
            p.setColor(DIVIDER);
            for (int g = 0; g <= 2; g++) {
                float y = pad + (h - 2 * pad) * g / 2f;
                c.drawLine(0, y, w, y, p);
            }
            if (vals.length == 0) return;
            Path path = new Path();
            p.setStrokeWidth(dp(2.2f));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(ACCENT);
            float[] xs = new float[vals.length], ys = new float[vals.length];
            for (int i = 0; i < vals.length; i++) {
                xs[i] = vals.length == 1 ? w / 2 : pad + (w - 2 * pad) * i / (vals.length - 1);
                ys[i] = pad + (h - 2 * pad) * (1f - Math.max(0, Math.min(100, vals[i])) / 100f);
                if (i == 0) path.moveTo(xs[i], ys[i]);
                else path.lineTo(xs[i], ys[i]);
            }
            c.drawPath(path, p);
            p.setStyle(Paint.Style.FILL);
            for (int i = 0; i < vals.length; i++) c.drawCircle(xs[i], ys[i], dp(3), p);
        }
    }
}
