package org.gizlilikmerkezi;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import org.gizlilikmerkezi.core.Checklists;
import org.gizlilikmerkezi.core.Codec;
import org.gizlilikmerkezi.core.Fmt;
import org.gizlilikmerkezi.core.Guides;
import org.gizlilikmerkezi.core.HashUtil;
import org.gizlilikmerkezi.core.Lessons;
import org.gizlilikmerkezi.core.PasswordTools;
import org.gizlilikmerkezi.core.ReportDoc;
import org.gizlilikmerkezi.core.UrlChecker;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/** Raporlar, eğitim merkezi, araçlar ve ayarlar. */
public final class Screens3 {
    private Screens3() {
    }

    // ============================================================ Ortak: kontrol listesi
    public static View checklistCard(final MainActivity a, List<Checklists.Item> items) {
        LinearLayout card = Ui.card(a);
        String group = null;
        int done = 0;
        for (Checklists.Item it : items) if (a.store.checked(it.id)) done++;
        card.addView(Ui.text(a, done + " / " + items.size() + " tamamlandı", 13, Ui.MUTED, true));
        card.addView(Ui.bar(a, items.isEmpty() ? 0 : (float) done / items.size(), Ui.ACCENT));
        for (final Checklists.Item it : items) {
            if (!it.group.equals(group)) {
                group = it.group;
                TextView g = Ui.text(a, group, 12, Ui.ACCENT, true);
                g.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 12, 0, 2));
                card.addView(g);
            }
            card.addView(Widgets.checkRow(a, it.text, it.hint, a.store.checked(it.id), new Widgets.Change() {
                public void changed(boolean on) {
                    a.store.setChecked(it.id, on);
                }
            }));
        }
        card.addView(Widgets.note(a, "İşaretlerin yalnızca bu cihazda saklanır ve genel gizlilik puanına yansır (ana ekranda yeniden tarayınca)."));
        return card;
    }

    public static final class TextPage extends Screen {
        private final String title;
        private final Guides.Guide[] guides;

        public TextPage(String title, Guides.Guide... guides) {
            this.title = title;
            this.guides = guides;
        }

        public String title() {
            return title;
        }

        public View build(MainActivity a) {
            LinearLayout p = page(a);
            for (Guides.Guide g : guides) p.addView(guideCard(a, g));
            return p;
        }
    }

    // ============================================================ Raporlar
    public static final class Reports extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Gizlilik raporları";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Raporlar yalnızca cihazında oluşturulur. PDF, Markdown veya HTML olarak kaydedebilir ya da paylaşabilirsin."));
            int[] types = {ReportBuilder.GENERAL, ReportBuilder.PERMS_NET, ReportBuilder.SECURITY, ReportBuilder.WEEKLY};
            String[] icons = {"shield", "key", "lock", "calendar"};
            String[] subs = {"Puan, riskli uygulamalar ve önerilen adımlar", "İzin grupları, takipçiler, Wi-Fi/VPN/DNS durumu",
                    "Telefon güvenliği kontrollerinin ayrıntılı çıktısı", "Son 7 günün değişiklikleri ve kontrol geçmişi"};
            for (int i = 0; i < types.length; i++) {
                final int t = types[i];
                LinearLayout c = Ui.clickCard(a, new Runnable() {
                    public void run() {
                        a.push(new ReportView(t));
                    }
                });
                c.addView(Ui.row(a, Ui.iconBox(a, icons[i], Ui.ACCENT), ReportBuilder.name(t), subs[i], Ui.chevron(a), null));
                p.addView(c);
            }
            p.addView(section(a, "Kontrol geçmişi"));
            LinearLayout h = Ui.card(a);
            List<Codec.Hist> hist = a.store.history();
            if (hist.isEmpty()) {
                h.addView(Ui.muted(a, "Henüz kayıt yok. Ana ekran her açıldığında (günde en fazla bir kez) puan geçmişine kayıt eklenir."));
            } else {
                int from = Math.max(0, hist.size() - 20);
                int[] vals = new int[hist.size() - from];
                for (int i = from; i < hist.size(); i++) vals[i - from] = hist.get(i).score;
                h.addView(Ui.text(a, "Gizlilik puanı (son " + vals.length + " kayıt)", 13, Ui.MUTED, true));
                h.addView(new Ui.SparkView(a, vals));
                for (int i = hist.size() - 1, n = 0; i >= 0 && n < 8; i--, n++) {
                    Codec.Hist x = hist.get(i);
                    h.addView(Ui.row(a, null, "Puan " + x.score, Fmt.date(x.time) + "  •  yüksek risk " + x.highRisk + "  •  uyarı " + x.secIssues, null, null));
                }
            }
            p.addView(h);
            p.addView(Ui.button(a, "Kontrolü şimdi kaydet", 1, new Runnable() {
                public void run() {
                    Scanner.invalidate();
                    Scanner.get(a, true, new Scanner.Callback() {
                        public void done(Scanner.ScanData d) {
                            Summary s = Summary.build(a, a.store, d);
                            a.store.addHistory(new Codec.Hist(System.currentTimeMillis(), s.score.score, s.highUser, s.trackerApps, s.secIssues(), 0));
                            a.store.setLastRecord(System.currentTimeMillis());
                            Scanner.record(a.store, d);
                            a.toast("Kontrol kaydedildi");
                            a.reload();
                        }
                    });
                    a.toast("Taranıyor…");
                }
            }));
            return p;
        }
    }

    public static final class ReportView extends Screen {
        private final int type;

        public ReportView(int type) {
            this.type = type;
        }

        public String title() {
            return "Rapor";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    Summary s = Summary.build(a, a.store, d);
                    final ReportDoc doc = ReportBuilder.build(a, a.store, s, type);
                    LinearLayout head = Ui.card(a);
                    head.addView(Ui.h2(a, doc.title));
                    head.addView(Ui.muted(a, doc.subtitle));
                    final String base = "gizlilik-raporu-" + new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.ROOT).format(new java.util.Date());
                    head.addView(Ui.button(a, "PDF olarak kaydet", 0, new Runnable() {
                        public void run() {
                            a.saveFile(base + ".pdf", "application/pdf", new MainActivity.Writer() {
                                public void write(OutputStream os) throws IOException {
                                    PdfExport.write(doc, os);
                                }
                            });
                        }
                    }));
                    head.addView(Ui.button(a, "Markdown olarak kaydet", 1, new Runnable() {
                        public void run() {
                            a.saveFile(base + ".md", "text/markdown", new MainActivity.Writer() {
                                public void write(OutputStream os) throws IOException {
                                    os.write(doc.toMarkdown().getBytes("UTF-8"));
                                }
                            });
                        }
                    }));
                    head.addView(Ui.button(a, "HTML olarak kaydet", 1, new Runnable() {
                        public void run() {
                            a.saveFile(base + ".html", "text/html", new MainActivity.Writer() {
                                public void write(OutputStream os) throws IOException {
                                    os.write(doc.toHtml().getBytes("UTF-8"));
                                }
                            });
                        }
                    }));
                    head.addView(Ui.button(a, "Metni paylaş", 1, new Runnable() {
                        public void run() {
                            a.share(doc.title, doc.toText());
                        }
                    }));
                    h.addView(head);
                    for (ReportDoc.Section sec : doc.sections) {
                        LinearLayout c = Ui.card(a);
                        c.addView(Ui.h2(a, sec.heading));
                        for (String l : sec.lines) c.addView(bullet(a, l));
                        h.addView(c);
                    }
                }
            });
            return p;
        }
    }

    // ============================================================ Eğitim merkezi
    public static final class Education extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Eğitim merkezi";
        }

        public View build(final MainActivity a) {
            LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Kısa dersler ve her derste 3 soruluk bir mini sınav. İlerleme yalnızca bu cihazda saklanır."));
            int done = 0;
            for (Lessons.Lesson l : Lessons.ALL) if (a.store.quiz(l.id) >= 0) done++;
            LinearLayout prog = Ui.card(a);
            prog.addView(Ui.text(a, done + " / " + Lessons.ALL.size() + " ders tamamlandı", 14, Ui.TEXT, true));
            prog.addView(Ui.bar(a, (float) done / Lessons.ALL.size(), Ui.ACCENT));
            p.addView(prog);
            for (final Lessons.Lesson l : Lessons.ALL) {
                int sc = a.store.quiz(l.id);
                View badge = sc >= 0 ? Ui.badge(a, sc + "/" + l.quiz.length, sc == l.quiz.length ? Ui.ACCENT : Ui.WARN) : Ui.chevron(a);
                LinearLayout c = Ui.clickCard(a, new Runnable() {
                    public void run() {
                        a.push(new LessonScreen(l.id));
                    }
                });
                c.addView(Ui.row(a, Ui.iconBox(a, l.icon, Ui.ACCENT), l.title, l.summary, badge, null));
                p.addView(c);
            }
            return p;
        }
    }

    public static final class LessonScreen extends Screen {
        private final String id;

        public LessonScreen(String id) {
            this.id = id;
        }

        public String title() {
            return "Ders";
        }

        public View build(final MainActivity a) {
            final Lessons.Lesson l = Lessons.byId(id);
            LinearLayout p = page(a);
            LinearLayout c = Ui.card(a);
            c.addView(Ui.h2(a, l.title));
            c.addView(Ui.body(a, l.summary));
            for (String pt : l.points) c.addView(bullet(a, pt));
            p.addView(c);
            p.addView(section(a, "Mini sınav"));
            final RadioGroup[] groups = new RadioGroup[l.quiz.length];
            final LinearLayout[] cards = new LinearLayout[l.quiz.length];
            for (int i = 0; i < l.quiz.length; i++) {
                Lessons.Question q = l.quiz[i];
                LinearLayout qc = Ui.card(a);
                qc.addView(Ui.text(a, (i + 1) + ". " + q.text, 15, Ui.TEXT, true));
                RadioGroup rg = new RadioGroup(a);
                rg.setPadding(0, Ui.dp(8), 0, 0);
                for (int k = 0; k < q.options.length; k++) {
                    RadioButton rb = new RadioButton(a);
                    rb.setId(1000 + k);
                    rb.setText(q.options[k]);
                    rb.setTextColor(Ui.TEXT);
                    rb.setTextSize(14);
                    rb.setPadding(Ui.dp(6), Ui.dp(8), 0, Ui.dp(8));
                    rg.addView(rb);
                }
                qc.addView(rg);
                groups[i] = rg;
                cards[i] = qc;
                p.addView(qc);
            }
            final LinearLayout result = Ui.vbox(a);
            p.addView(result);
            p.addView(Ui.button(a, "Sonucu gör", 0, new Runnable() {
                public void run() {
                    int score = 0;
                    result.removeAllViews();
                    for (int i = 0; i < l.quiz.length; i++) {
                        int sel = groups[i].getCheckedRadioButtonId() - 1000;
                        Lessons.Question q = l.quiz[i];
                        boolean ok = sel == q.correct;
                        if (ok) score++;
                        LinearLayout rc = Ui.card(a);
                        String head = sel < 0 ? "Soru " + (i + 1) + ": işaretlenmedi" : "Soru " + (i + 1) + ": " + (ok ? "Doğru" : "Yanlış");
                        rc.addView(Ui.text(a, head, 14.5f, ok ? Ui.ACCENT : Ui.DANGER, true));
                        rc.addView(Ui.body(a, (ok ? "" : "Doğru cevap: " + q.options[q.correct] + ". ") + q.explain));
                        result.addView(rc);
                    }
                    a.store.setQuiz(l.id, score);
                    TextView t = Ui.h2(a, "Sonuç: " + score + " / " + l.quiz.length);
                    result.addView(t, 0);
                }
            }));
            return p;
        }
    }

    // ============================================================ Araçlar
    public static final class Tools extends Screen {
        public String title() {
            return "Gizlilik araçları";
        }

        private void add(final MainActivity a, LinearLayout p, String icon, String t, String s, final Screen target) {
            LinearLayout c = Ui.clickCard(a, new Runnable() {
                public void run() {
                    a.push(target);
                }
            });
            c.addView(Ui.row(a, Ui.iconBox(a, icon, Ui.ACCENT), t, s, Ui.chevron(a), null));
            p.addView(c);
        }

        public View build(MainActivity a) {
            LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Hepsi çevrimdışı çalışır; girdiğin hiçbir şey kaydedilmez veya gönderilmez."));
            add(a, p, "lock", "Güvenli parola oluşturucu", "Kriptografik rastgele, ayarlanabilir uzunluk ve karakterler", new PasswordGen());
            add(a, p, "chart", "Parola gücü kontrolü", "Tahmini entropi, kırılma süresi ve ipuçları", new PasswordCheck());
            add(a, p, "doc", "Dosya SHA-256 özeti", "Seçtiğin dosyanın özetini hesapla ve karşılaştır", new FileHash());
            add(a, p, "qr", "QR kod ve bağlantı güvenliği", "Bağlantının risk işaretlerini çevrimdışı kontrol et", new UrlCheck());
            add(a, p, "globe", "VPN ve güvenli DNS rehberi", "Özel DNS ve VPN seçimi için yönergeler", new TextPage("VPN ve güvenli DNS", Guides.VPN, Guides.DNS));
            add(a, p, "check", "Gizlilik kontrol listesi", "Kendi kendine yapabileceğin 20 adım", new ChecklistPage());
            return p;
        }
    }

    public static final class ChecklistPage extends Screen {
        public String title() {
            return "Gizlilik kontrol listesi";
        }

        public View build(MainActivity a) {
            LinearLayout p = page(a);
            p.addView(checklistCard(a, Checklists.PRIVACY));
            p.addView(section(a, "Ağ güvenliği"));
            p.addView(checklistCard(a, Checklists.NETWORK));
            return p;
        }
    }

    public static final class PasswordGen extends Screen {
        private int len = 20;
        private boolean lower = true, upper = true, digits = true, symbols = true, ambiguous = false;
        private String current = "";

        public String title() {
            return "Parola oluşturucu";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            final TextView out = Ui.text(a, "", 19, Ui.TEXT, true);
            out.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            out.setTextIsSelectable(true);
            final TextView strength = Ui.muted(a, "");
            final LinearLayout res = Ui.card(a);
            res.addView(out);
            res.addView(strength);
            p.addView(res);
            final Runnable gen = new Runnable() {
                public void run() {
                    String s = PasswordTools.generate(len, lower, upper, digits, symbols, ambiguous);
                    if (s == null) {
                        out.setText("En az bir karakter türü seç");
                        strength.setText("");
                        current = "";
                        return;
                    }
                    current = s;
                    out.setText(s);
                    PasswordTools.Strength st = PasswordTools.evaluate(s);
                    strength.setText(st.label + "  •  ~" + Math.round(st.bits) + " bit  •  tahmini kırılma: " + st.crackTime);
                }
            };
            p.addView(Ui.button(a, "Yeni parola oluştur", 0, gen));
            p.addView(Ui.button(a, "Kopyala (60 sn sonra pano temizlenir)", 1, new Runnable() {
                public void run() {
                    if (current.length() == 0) return;
                    final String c = current;
                    a.copy("Parola", c, true);
                    a.later(new Runnable() {
                        public void run() {
                            if (a.alive()) a.clearClipboard();
                        }
                    }, 60000);
                }
            }));
            LinearLayout opts = Ui.card(a);
            final TextView lenLabel = Ui.text(a, "Uzunluk: " + len, 14, Ui.TEXT, true);
            opts.addView(lenLabel);
            SeekBar sb = new SeekBar(a);
            sb.setMax(56);
            sb.setProgress(len - 8);
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int v, boolean user) {
                    len = v + 8;
                    lenLabel.setText("Uzunluk: " + len);
                    if (user) gen.run();
                }

                public void onStartTrackingTouch(SeekBar s) {
                }

                public void onStopTrackingTouch(SeekBar s) {
                }
            });
            opts.addView(sb);
            opts.addView(Widgets.switchRow(a, "Küçük harf (a–z)", null, lower, new Widgets.Change() {
                public void changed(boolean on) {
                    lower = on;
                    gen.run();
                }
            }));
            opts.addView(Widgets.switchRow(a, "Büyük harf (A–Z)", null, upper, new Widgets.Change() {
                public void changed(boolean on) {
                    upper = on;
                    gen.run();
                }
            }));
            opts.addView(Widgets.switchRow(a, "Rakam (0–9)", null, digits, new Widgets.Change() {
                public void changed(boolean on) {
                    digits = on;
                    gen.run();
                }
            }));
            opts.addView(Widgets.switchRow(a, "Sembol (!@#…)", null, symbols, new Widgets.Change() {
                public void changed(boolean on) {
                    symbols = on;
                    gen.run();
                }
            }));
            opts.addView(Widgets.switchRow(a, "Benzer karakterleri çıkar", "O, 0, l, 1, I gibi karışanlar", ambiguous, new Widgets.Change() {
                public void changed(boolean on) {
                    ambiguous = on;
                    gen.run();
                }
            }));
            p.addView(opts);
            p.addView(guideCard(a, new Guides.Guide("pw", "İpuçları", "Oluşturulan parolayı bir parola yöneticisine kaydet; aynı parolayı iki yerde kullanma.",
                    "Parola cihazında, Android'in SecureRandom üreteciyle oluşturulur; hiçbir yere gönderilmez ve kaydedilmez.",
                    "Kopyalanan parola ‘hassas’ olarak işaretlenir (Android 13+) ve 60 saniye sonra panodan silinmeye çalışılır.")));
            gen.run();
            return p;
        }
    }

    public static final class PasswordCheck extends Screen {
        public String title() {
            return "Parola gücü kontrolü";
        }

        public View build(final MainActivity a) {
            LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Parolan yalnızca bu ekranda değerlendirilir; kaydedilmez ve hiçbir yere gönderilmez. Gerçek parolanı yazmak yerine benzer bir örnek denemen daha güvenlidir."));
            final EditText e = Widgets.edit(a, "Parola yaz", true);
            p.addView(e);
            final boolean[] shown = {false};
            p.addView(Widgets.chip(a, "Göster / gizle", false, new Runnable() {
                public void run() {
                    shown[0] = !shown[0];
                    e.setInputType(InputType.TYPE_CLASS_TEXT | (shown[0] ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : InputType.TYPE_TEXT_VARIATION_PASSWORD));
                    e.setSelection(e.getText().length());
                }
            }));
            final LinearLayout result = Ui.vbox(a);
            p.addView(result);
            e.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int st, int c, int af) {
                }

                public void onTextChanged(CharSequence s, int st, int b, int c) {
                    render(a, result, s.toString());
                }

                public void afterTextChanged(Editable ed) {
                }
            });
            render(a, result, "");
            return p;
        }

        private void render(MainActivity a, LinearLayout host, String pw) {
            host.removeAllViews();
            if (pw.length() == 0) return;
            PasswordTools.Strength st = PasswordTools.evaluate(pw);
            int col = st.score <= 1 ? Ui.DANGER : st.score == 2 ? Ui.WARN : Ui.ACCENT;
            LinearLayout c = Ui.card(a);
            c.addView(Ui.text(a, st.label, 22, col, true));
            c.addView(Ui.bar(a, (st.score + 1) / 5f, col));
            c.addView(Ui.body(a, "Tahmini entropi: ~" + Math.round(st.bits) + " bit\nTahmini kırılma süresi: " + st.crackTime
                    + "\n(Çevrimdışı saldırıda saniyede 10 milyar tahmin varsayımıyla; kabaca bir tahmindir.)"));
            host.addView(c);
            if (!st.issues.isEmpty()) {
                LinearLayout i = Ui.card(a);
                i.addView(Ui.h2(a, "Zayıf noktalar"));
                for (String s : st.issues) i.addView(bullet(a, s));
                host.addView(i);
            }
            LinearLayout t = Ui.card(a);
            t.addView(Ui.h2(a, "İpuçları"));
            for (String s : st.tips) t.addView(bullet(a, s));
            host.addView(t);
        }
    }

    public static final class FileHash extends Screen {
        public String title() {
            return "Dosya SHA-256 özeti";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "İndirdiğin bir dosyanın (ör. APK) yayıncının verdiği özetle aynı olup olmadığını doğrula. Dosya cihazından çıkmaz."));
            final LinearLayout res = Ui.vbox(a);
            p.addView(Ui.button(a, "Dosya seç", 0, new Runnable() {
                public void run() {
                    a.pickFile(new MainActivity.UriCallback() {
                        public void picked(Uri uri) {
                            compute(a, res, uri);
                        }
                    });
                }
            }));
            p.addView(res);
            return p;
        }

        private void compute(final MainActivity a, final LinearLayout res, final Uri uri) {
            res.removeAllViews();
            final LinearLayout wait = Ui.card(a);
            final TextView prog = Ui.muted(a, "Hesaplanıyor…");
            wait.addView(prog);
            res.addView(wait);
            new Thread(new Runnable() {
                public void run() {
                    String name = "dosya";
                    long size = -1;
                    Cursor cur = null;
                    try {
                        cur = a.getContentResolver().query(uri, null, null, null, null);
                        if (cur != null && cur.moveToFirst()) {
                            int ni = cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            int si = cur.getColumnIndex(OpenableColumns.SIZE);
                            if (ni >= 0) name = cur.getString(ni);
                            if (si >= 0 && !cur.isNull(si)) size = cur.getLong(si);
                        }
                    } catch (Throwable t) {
                        // ad okunamadı
                    } finally {
                        if (cur != null) cur.close();
                    }
                    final String fname = name;
                    final long fsize = size;
                    String hash = null;
                    String err = null;
                    InputStream in = null;
                    try {
                        in = a.getContentResolver().openInputStream(uri);
                        final long total = size;
                        hash = HashUtil.sha256(in, new HashUtil.Progress() {
                            long last = 0;

                            public boolean onBytes(final long n) {
                                if (!a.alive()) return false;
                                if (n - last > 2_000_000) {
                                    last = n;
                                    a.runOnUiThread(new Runnable() {
                                        public void run() {
                                            prog.setText("Hesaplanıyor… " + Fmt.size(n) + (total > 0 ? " / " + Fmt.size(total) : ""));
                                        }
                                    });
                                }
                                return true;
                            }
                        });
                    } catch (Throwable t) {
                        err = "Dosya okunamadı: " + t.getClass().getSimpleName();
                    } finally {
                        try {
                            if (in != null) in.close();
                        } catch (IOException e) {
                            // yoksay
                        }
                    }
                    final String fh = hash, ferr = err;
                    a.runOnUiThread(new Runnable() {
                        public void run() {
                            res.removeAllViews();
                            if (fh == null) {
                                LinearLayout c = Ui.card(a);
                                c.addView(Ui.body(a, ferr != null ? ferr : "İşlem iptal edildi."));
                                res.addView(c);
                                return;
                            }
                            showResult(a, res, fname, fsize, fh);
                        }
                    });
                }
            }).start();
        }

        private void showResult(final MainActivity a, LinearLayout res, String name, long size, final String hash) {
            LinearLayout c = Ui.card(a);
            c.addView(Ui.h2(a, name));
            if (size >= 0) c.addView(Ui.muted(a, Fmt.size(size)));
            c.addView(Ui.text(a, "SHA-256", 12, Ui.MUTED, true));
            TextView h = Ui.text(a, hash, 14, Ui.TEXT, false);
            h.setTypeface(Typeface.MONOSPACE);
            h.setTextIsSelectable(true);
            h.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 4, 0, 10));
            c.addView(h);
            c.addView(Ui.button(a, "Özeti kopyala", 1, new Runnable() {
                public void run() {
                    a.copy("SHA-256", hash, false);
                }
            }));
            c.addView(Ui.text(a, "Karşılaştır", 12, Ui.MUTED, true));
            final EditText cmp = Widgets.edit(a, "Yayıncının verdiği SHA-256 özetini yapıştır", false);
            c.addView(cmp);
            final TextView verdict = Ui.text(a, "", 14.5f, Ui.TEXT, true);
            c.addView(verdict);
            cmp.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int st, int cc, int af) {
                }

                public void onTextChanged(CharSequence s, int st, int b, int cc) {
                    if (s.length() == 0) {
                        verdict.setText("");
                    } else if (HashUtil.matches(s.toString(), hash)) {
                        verdict.setTextColor(Ui.ACCENT);
                        verdict.setText("✓ Özetler eşleşiyor");
                    } else {
                        verdict.setTextColor(Ui.DANGER);
                        verdict.setText("✗ Özetler eşleşmiyor: dosyaya güvenme");
                    }
                }

                public void afterTextChanged(Editable ed) {
                }
            });
            res.addView(c);
        }
    }

    public static final class UrlCheck extends Screen {
        public String title() {
            return "QR kod ve bağlantı güvenliği";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(guideCard(a, Guides.QR));
            final EditText e = Widgets.edit(a, "Bağlantıyı veya QR içeriğini yapıştır", false);
            e.setSingleLine(false);
            e.setMinLines(2);
            p.addView(e);
            final LinearLayout res = Ui.vbox(a);
            p.addView(Ui.button(a, "Kontrol et", 0, new Runnable() {
                public void run() {
                    render(a, res, e.getText().toString());
                }
            }));
            p.addView(res);
            return p;
        }

        private void render(MainActivity a, LinearLayout res, String s) {
            res.removeAllViews();
            UrlChecker.Result r = UrlChecker.check(s);
            LinearLayout c = Ui.card(a);
            int col = r.level >= 2 ? Ui.DANGER : r.level == 1 ? Ui.WARN : Ui.ACCENT;
            c.addView(Ui.text(a, r.verdict, 19, col, true));
            if (r.host.length() > 0) c.addView(Ui.muted(a, "Alan adı: " + r.host));
            for (UrlChecker.Finding f : r.findings) {
                LinearLayout row = Ui.hbox(a);
                row.setPadding(0, Ui.dp(6), 0, Ui.dp(6));
                row.addView(new Ui.IconView(a, f.severity >= 2 ? "warning" : "info", Ui.dp(18), Ui.severityColor(f.severity)));
                TextView t = Ui.text(a, f.text, 13.5f, Ui.TEXT, false);
                t.setLayoutParams(Ui.lpm(0, Ui.WRAP, 8, 0, 0, 0));
                ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1f;
                row.addView(t);
                c.addView(row);
            }
            c.addView(Widgets.note(a, "Bu kontrol yalnızca bilinen risk işaretlerine bakar ve bağlantıyı açmaz. ‘Belirgin risk işareti yok’ sonucu bağlantının güvenli olduğunu garanti etmez."));
            res.addView(c);
        }
    }

    // ============================================================ Ayarlar
    public static final class Settings extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "Ayarlar";
        }

        public View build(final MainActivity a) {
            LinearLayout p = page(a);
            p.addView(section(a, "Görünüm"));
            LinearLayout th = Ui.card(a);
            th.addView(Ui.text(a, "Tema", 15, Ui.TEXT, true));
            LinearLayout chips = Widgets.chipRow(a);
            chips.setPadding(0, Ui.dp(10), 0, 0);
            String[] names = {"Sistem", "Açık", "Koyu"};
            for (int i = 0; i < 3; i++) {
                final int idx = i;
                chips.addView(Widgets.chip(a, names[i], a.store.theme() == i, new Runnable() {
                    public void run() {
                        if (a.store.theme() != idx) {
                            a.store.setTheme(idx);
                            a.restartTheme();
                        }
                    }
                }));
            }
            th.addView(chips);
            th.addView(Ui.row(a, null, "Dil", "Türkçe (uygulamanın tüm metinleri Türkçedir)", null, null));
            p.addView(th);

            p.addView(section(a, "Bildirim tercihleri"));
            LinearLayout nt = Ui.card(a);
            nt.addView(Widgets.switchRow(a, "Haftalık gizlilik özeti", "Haftada bir yerel olarak taranır ve bildirim gelir", a.store.weekly(), new Widgets.Change() {
                public void changed(boolean on) {
                    a.store.setWeekly(on);
                    if (on) {
                        if (Build.VERSION.SDK_INT >= 33
                                && a.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            a.requestPerms(new String[]{"android.permission.POST_NOTIFICATIONS"}, new Runnable() {
                                public void run() {
                                }
                            });
                        }
                        WeeklyJob.schedule(a, true);
                    } else {
                        WeeklyJob.schedule(a, false);
                    }
                }
            }));
            nt.addView(Widgets.switchRow(a, "Yeni uygulama uyarısı", "Haftalık taramada yeni uygulama bulunursa", a.store.notifyNewApp(), new Widgets.Change() {
                public void changed(boolean on) {
                    a.store.setNotifyNewApp(on);
                }
            }));
            nt.addView(Widgets.switchRow(a, "İzin değişikliği uyarısı", "Bir uygulama yeni hassas izin alırsa", a.store.notifyPerm(), new Widgets.Change() {
                public void changed(boolean on) {
                    a.store.setNotifyPerm(on);
                }
            }));
            nt.addView(Ui.button(a, "Android bildirim ayarlarını aç", 1, new Runnable() {
                public void run() {
                    a.open(Intents.ownNotifications(a.getPackageName()));
                }
            }));
            p.addView(nt);

            p.addView(section(a, "Çevrimdışı çalışma ve yerel veri"));
            LinearLayout off = Ui.card(a);
            boolean net = false;
            StringBuilder perms = new StringBuilder();
            try {
                PackageInfo pi = a.getPackageManager().getPackageInfo(a.getPackageName(), android.content.pm.PackageManager.GET_PERMISSIONS);
                if (pi.requestedPermissions != null) {
                    for (String r : pi.requestedPermissions) {
                        if (r.equals("android.permission.INTERNET")) net = true;
                        perms.append("• ").append(r.substring(r.lastIndexOf('.') + 1)).append('\n');
                    }
                }
            } catch (Throwable t) {
                perms.append("Okunamadı");
            }
            off.addView(Ui.row(a, Ui.iconBox(a, net ? "warning" : "check", net ? Ui.DANGER : Ui.ACCENT),
                    net ? "İnternet izni VAR (beklenmiyor!)" : "İnternet izni yok",
                    net ? "Bu paket resmî sürüm olmayabilir." : "Bu uygulama internete bağlanamaz; hiçbir veri cihazından çıkamaz. (Kendi manifestinden okundu.)", null, null));
            off.addView(Ui.text(a, "İstenen Android izinleri", 12, Ui.MUTED, true));
            TextView pt = Ui.text(a, perms.toString().trim(), 12.5f, Ui.TEXT, false);
            pt.setTypeface(Typeface.MONOSPACE);
            pt.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 4, 0, 0));
            off.addView(pt);
            p.addView(off);

            p.addView(section(a, "Verilerin"));
            LinearLayout data = Ui.card(a);
            data.addView(Ui.body(a, "Tüm ayarlar, kontrol listesi işaretleri, sınav sonuçları, değişiklik ve puan geçmişi yalnızca bu cihazda saklanır."));
            data.addView(Ui.button(a, "Verilerimi dışa aktar (JSON)", 1, new Runnable() {
                public void run() {
                    a.saveFile("gizlilik-merkezi-verilerim.json", "application/json", new MainActivity.Writer() {
                        public void write(OutputStream os) throws IOException {
                            os.write(a.store.exportJson().getBytes("UTF-8"));
                        }
                    });
                }
            }));
            data.addView(Ui.button(a, "Tüm verilerimi sil", 2, new Runnable() {
                public void run() {
                    a.confirm("Tüm veriler silinsin mi?", "Ayarların, kontrol listesi işaretlerin, sınav sonuçların ve geçmiş kayıtların bu cihazdan kalıcı olarak silinir.", "Sil", new Runnable() {
                        public void run() {
                            WeeklyJob.schedule(a, false);
                            a.store.clearAll();
                            Scanner.invalidate();
                            a.toast("Tüm veriler silindi");
                            a.restartTheme();
                        }
                    });
                }
            }));
            p.addView(data);

            p.addView(section(a, "Hakkında"));
            LinearLayout about = Ui.card(a);
            String ver = "1.0.0";
            try {
                ver = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName;
            } catch (Throwable t) {
                // varsayılan
            }
            about.addView(Ui.row(a, Ui.iconBox(a, "shield", Ui.ACCENT), "Gizlilik Merkezi " + ver,
                    "Ücretsiz, reklamsız, açık kaynak (MIT). Veri toplamaz.", null, null));
            about.addView(Ui.button(a, "Gizlilik politikası", 1, new Runnable() {
                public void run() {
                    a.push(new PolicyPage());
                }
            }));
            about.addView(Ui.button(a, "Açık kaynak lisansı", 1, new Runnable() {
                public void run() {
                    a.push(new LicensePage());
                }
            }));
            about.addView(Ui.button(a, "Bu uygulamanın sınırları", 1, new Runnable() {
                public void run() {
                    a.push(new TextPage("Sınırlar", Guides.LIMITS));
                }
            }));
            p.addView(about);
            return p;
        }
    }

    public static final class PolicyPage extends Screen {
        public String title() {
            return "Gizlilik politikası";
        }

        public View build(MainActivity a) {
            LinearLayout p = page(a);
            for (String[] s : POLICY) {
                LinearLayout c = Ui.card(a);
                c.addView(Ui.h2(a, s[0]));
                c.addView(Ui.body(a, s[1]));
                p.addView(c);
            }
            return p;
        }

        static final String[][] POLICY = {
                {"Kısaca", "Gizlilik Merkezi hiçbir kişisel veri toplamaz, saklamak için sunucuya göndermez, hesap gerektirmez, reklam göstermez ve üçüncü taraf analiz/takip kütüphanesi içermez. Uygulama INTERNET iznini hiç istemez; bu nedenle teknik olarak internete bağlanamaz."},
                {"Cihazında ne işlenir?", "Yüklü uygulamaların adı, paket adı, sürümü, izinleri ve bileşen adları; telefonunun güvenlik ve ağ ayarları; Wi-Fi bağlantı bilgileri. Bu bilgiler yalnızca ekranda gösterilmek ve raporlamak için cihazında işlenir."},
                {"Yerel saklama", "Ayarların, kontrol listesi işaretlerin, sınav sonuçların, puan geçmişin ve izin değişikliği kayıtların uygulamanın özel depolamasında tutulur. Ayarlar → Verilerimi dışa aktar ile görebilir, Tüm verilerimi sil ile kaldırabilirsin. Uygulamayı kaldırmak da hepsini siler."},
                {"İstenen izinler ve nedenleri", "QUERY_ALL_PACKAGES: yüklü uygulamaları listelemek ve analiz etmek için.\nACCESS_NETWORK_STATE / ACCESS_WIFI_STATE: VPN, DNS ve Wi-Fi durumunu okumak için (ağ trafiği izlenmez).\nACCESS_FINE_LOCATION (isteğe bağlı): Android, Wi-Fi adı ve güvenlik türünü okumak için bunu şart koşar; konum hiçbir şekilde okunmaz, saklanmaz.\nPOST_NOTIFICATIONS (isteğe bağlı): haftalık özet bildirimi için.\nRECEIVE_BOOT_COMPLETED: haftalık kontrolün yeniden başlatmadan sonra devam etmesi için.\nPACKAGE_USAGE_STATS (isteğe bağlı, sistem ayarından): son kullanılan uygulamaları göstermek için."},
                {"Dış bağlantılar", "‘Exodus Privacy raporunu aç’ gibi düğmeler seni tarayıcına yönlendirir; o siteler kendi gizlilik politikalarına tabidir. Uygulamanın kendisi bu siteler ile iletişim kurmaz, paket adı yalnızca sen düğmeye bastığında tarayıcıya iletilir."},
                {"Çocuklar", "Uygulama kişisel veri toplamadığı için çocuklardan da veri toplamaz."},
                {"Değişiklikler", "Bu politika kaynak kodla birlikte açık kaynak olarak yayımlanır; değişiklikler sürüm geçmişinde görülür."}
        };
    }

    public static final class LicensePage extends Screen {
        public String title() {
            return "Açık kaynak lisansı";
        }

        public View build(MainActivity a) {
            LinearLayout p = page(a);
            LinearLayout c = Ui.card(a);
            c.addView(Ui.h2(a, "MIT Lisansı"));
            TextView t = Ui.text(a, LICENSE, 13, Ui.TEXT, false);
            t.setTextIsSelectable(true);
            c.addView(t);
            p.addView(c);
            p.addView(Widgets.note(a, "Uygulama harici kütüphane kullanmaz; yalnızca Android çerçevesi ve Java standart kütüphanesi kullanılır."));
            return p;
        }

        static final String LICENSE = "MIT License\n\nCopyright (c) 2026 Gizlilik Merkezi katkıcıları\n\n"
                + "Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the \"Software\"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:\n\n"
                + "The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.\n\n"
                + "THE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.";
    }
}
