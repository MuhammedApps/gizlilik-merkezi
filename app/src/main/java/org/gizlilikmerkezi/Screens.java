package org.gizlilikmerkezi;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.gizlilikmerkezi.core.Codec;
import org.gizlilikmerkezi.core.Diff;
import org.gizlilikmerkezi.core.Fmt;
import org.gizlilikmerkezi.core.PermGroup;
import org.gizlilikmerkezi.core.RiskEngine;
import org.gizlilikmerkezi.core.Status;
import org.gizlilikmerkezi.core.TrackerDb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Ana ekran, izin yöneticisi, uygulama analizi ve uygulama ayrıntısı. */
public final class Screens {
    private Screens() {
    }

    // ============================================================ İlk açılış
    public static final class Onboarding extends Screen {
        public String title() {
            return null;
        }

        public View build(final MainActivity a) {
            LinearLayout p = page(a);
            p.setPadding(Ui.dp(20), Ui.dp(36), Ui.dp(20), Ui.dp(32));
            LinearLayout logo = Ui.hbox(a);
            logo.addView(new Ui.IconView(a, "shield", Ui.dp(40), Ui.ACCENT));
            p.addView(logo);
            p.addView(Ui.spacer(a, 14));
            p.addView(Ui.h1(a, "Gizlilik Merkezi"));
            p.addView(Ui.muted(a, "Telefonunun gizlilik ve güvenlik durumunu anlamana, izinleri incelemene ve Android ayarlarına kolayca ulaşmana yardım eden güvenilir bir kontrol merkezi."));
            p.addView(Ui.spacer(a, 8));
            String[][] pts = {
                    {"lock", "Verini toplamaz", "Analizler yalnızca cihazında yapılır. Hiçbir veri bir sunucuya gönderilmez."},
                    {"globe", "İnternet izni istemez", "Uygulama internete bağlanamaz; bunu Ayarlar → Gizlilik politikası ekranından kendin doğrulayabilirsin."},
                    {"eye", "Reklam yok, izleyici yok", "Hiçbir reklam, analitik veya takip kütüphanesi içermez. Tamamen açık kaynak ve ücretsizdir."},
                    {"info", "Dürüst sonuçlar", "Ölçülemeyen durumları kesin sonuç gibi sunmaz; ‘Ölçülemedi’ der."}};
            for (String[] r : pts) {
                LinearLayout card = Ui.card(a);
                card.addView(Ui.row(a, Ui.iconBox(a, r[0], Ui.ACCENT), r[1], r[2], null, null));
                p.addView(card);
            }
            p.addView(Widgets.note(a, "Yüklü uygulamaları listeleyebilmek için Android'in ‘tüm uygulamaları gör’ iznini kullanır. Bu bilgi cihazdan çıkmaz."));
            p.addView(Ui.button(a, "Başla", 0, new Runnable() {
                public void run() {
                    a.store.setOnboarded();
                    a.replace(new Home());
                }
            }));
            return p;
        }
    }

    // ============================================================ Ana ekran
    public static final class Home extends Screen implements MainActivity.Refreshable {
        public String title() {
            return null;
        }

        private View tileRow(MainActivity a, View l, View r) {
            LinearLayout row = Ui.hbox(a);
            row.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 0, 0, 12));
            row.setBaselineAligned(false);
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, Ui.WRAP, 1f);
            lp1.rightMargin = Ui.dp(6);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, Ui.WRAP, 1f);
            lp2.leftMargin = Ui.dp(6);
            row.addView(l, lp1);
            row.addView(r, lp2);
            return row;
        }

        public View build(final MainActivity a) {
            LinearLayout p = page(a);
            p.setPadding(Ui.dp(16), Ui.dp(14), Ui.dp(16), Ui.dp(32));
            LinearLayout head = Ui.hbox(a);
            TextView brand = Ui.text(a, "GİZLİLİK MERKEZİ", 15, Ui.TEXT, true);
            head.addView(brand, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
            head.addView(new Ui.IconView(a, "shield", Ui.dp(28), Ui.ACCENT));
            head.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 4, 6, 4, 22));
            p.addView(head);
            TextView h = Ui.h1(a, "Gizliliğini yönet.");
            h.setTextSize(32);
            p.addView(h);
            TextView sub = Ui.muted(a, "Telefonunun gizlilik ve güvenlik araçları");
            sub.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 4, 0, 16));
            p.addView(sub);

            final LinearLayout scoreHost = Ui.vbox(a);
            p.addView(scoreHost);
            withScan(a, scoreHost, new ScanUser() {
                public void render(LinearLayout host, Scanner.ScanData d) {
                    renderScore(a, host, d);
                }
            });

            p.addView(tileRow(a,
                    Ui.tile(a, "key", "İzin yöneticisi", new Runnable() {
                        public void run() {
                            a.push(new PermManager());
                        }
                    }),
                    Ui.tile(a, "grid", "Gizlilik panosu", new Runnable() {
                        public void run() {
                            a.push(new Screens2.Dashboard());
                        }
                    })));
            p.addView(tileRow(a,
                    Ui.tile(a, "phone", "Uygulama analizi", new Runnable() {
                        public void run() {
                            a.push(new Analysis());
                        }
                    }),
                    Ui.tile(a, "antenna", "Ağ gizliliği", new Runnable() {
                        public void run() {
                            a.push(new Screens2.Network());
                        }
                    })));
            p.addView(tileRow(a,
                    Ui.tile(a, "shield", "Güvenlik kontrolü", new Runnable() {
                        public void run() {
                            a.push(new Screens2.Security());
                        }
                    }),
                    Ui.tile(a, "fingerprint", "Takipçi analizi", new Runnable() {
                        public void run() {
                            a.push(new Screens2.Trackers());
                        }
                    })));
            p.addView(tileRow(a,
                    Ui.tile(a, "doc", "Gizlilik raporları", new Runnable() {
                        public void run() {
                            a.push(new Screens3.Reports());
                        }
                    }),
                    Ui.tile(a, "book", "Eğitim merkezi", new Runnable() {
                        public void run() {
                            a.push(new Screens3.Education());
                        }
                    })));
            p.addView(tileRow(a,
                    Ui.tile(a, "user", "Kişisel veri", new Runnable() {
                        public void run() {
                            a.push(new Screens2.PersonalData());
                        }
                    }),
                    Ui.tile(a, "bell", "Takip ve erişim uyarıları", new Runnable() {
                        public void run() {
                            a.push(new Screens2.Alerts());
                        }
                    })));
            p.addView(tileRow(a,
                    Ui.tile(a, "tools", "Gizlilik araçları", new Runnable() {
                        public void run() {
                            a.push(new Screens3.Tools());
                        }
                    }),
                    Ui.tile(a, "gear", "Ayarlar", new Runnable() {
                        public void run() {
                            a.push(new Screens3.Settings());
                        }
                    })));
            TextView foot = Widgets.note(a, "Veri toplamaz  •  Reklam yok  •  İnternet izni yok  •  Açık kaynak");
            foot.setGravity(Gravity.CENTER);
            p.addView(foot);
            return p;
        }

        private void renderScore(final MainActivity a, LinearLayout host, Scanner.ScanData d) {
            final Summary s = Summary.build(a, a.store, d);
            long now = System.currentTimeMillis();
            if (now - a.store.lastRecord() > 20L * 3600000L) {
                try {
                    List<Diff.Event> ev = Scanner.record(a.store, d);
                    int newApps = 0;
                    for (Diff.Event e : ev) if (e.type == Diff.INSTALLED) newApps++;
                    a.store.addHistory(new Codec.Hist(now, s.score.score, s.highUser, s.trackerApps, s.secIssues(), newApps));
                    a.store.setLastRecord(now);
                } catch (Throwable t) {
                    // geçmiş kaydı başarısız olursa ekran etkilenmez
                }
            }
            LinearLayout card = Ui.card(a);
            LinearLayout top = Ui.hbox(a);
            top.addView(new Ui.GaugeView(a, s.score.score, "/ 100"));
            LinearLayout right = Ui.vbox(a);
            right.setPadding(Ui.dp(16), 0, 0, 0);
            int col = s.score.score >= 70 ? Ui.ACCENT : s.score.score >= 50 ? Ui.WARN : Ui.DANGER;
            right.addView(Ui.text(a, s.score.band, 20, col, true));
            right.addView(Ui.muted(a, "Genel gizlilik puanı"));
            right.addView(Ui.text(a, s.highUser + " yüksek riskli uygulama", 13, Ui.TEXT, false));
            right.addView(Ui.text(a, s.secIssues() + " güvenlik uyarısı  •  " + s.trackerApps + " takipçili uygulama", 13, Ui.MUTED, false));
            top.addView(right, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
            card.addView(top);
            final LinearLayout why = Ui.vbox(a);
            why.setVisibility(View.GONE);
            why.setPadding(0, Ui.dp(10), 0, 0);
            for (String r : s.score.reasons) why.addView(bullet(a, r));
            why.addView(Widgets.note(a, "Puan 100'den başlar ve ölçülen bulgulara göre düşer. Ölçülemeyen durumlar puanı etkilemez."));
            final TextView toggle = Ui.button(a, "Neden bu puan?", 1, new Runnable() {
                public void run() {
                }
            });
            toggle.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    boolean show = why.getVisibility() != View.VISIBLE;
                    why.setVisibility(show ? View.VISIBLE : View.GONE);
                    toggle.setText(show ? "Gizle" : "Neden bu puan?");
                }
            });
            toggle.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 14, 0, 8));
            card.addView(toggle);
            card.addView(why);
            card.addView(Ui.button(a, "Yeniden tara", 1, new Runnable() {
                public void run() {
                    Scanner.invalidate();
                    a.reload();
                }
            }));
            host.addView(card);

            int sensitive = 0;
            for (Diff.Event e : s.recent) if (e.isSensitive()) sensitive++;
            if (sensitive > 0) {
                LinearLayout alert = Ui.clickCard(a, new Runnable() {
                    public void run() {
                        a.push(new Screens2.Alerts());
                    }
                });
                alert.addView(Ui.row(a, Ui.iconBox(a, "bell", Ui.WARN), sensitive + " yeni uyarı",
                        "Son 7 günde yeni uygulama veya yeni verilen izinler var.", Ui.chevron(a), null));
                host.addView(alert);
            }
        }
    }

    // ============================================================ İzin yöneticisi
    public static final class PermManager extends Screen implements MainActivity.Refreshable {
        public String title() {
            return "İzin yöneticisi";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            p.addView(Ui.muted(a, "Hangi uygulamaların hangi hassas izne sahip olduğunu gör. Bir izne dokunarak uygulamaları listele; değişiklikleri Android'in kendi ayarlarında yaparsın."));
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    for (final PermGroup g : PermGroup.ALL) {
                        int granted = 0, denied = 0, sys = 0;
                        for (Scanner.AppInfo ap : d.apps) {
                            if (ap.system) {
                                if (ap.granted(g.id)) sys++;
                                continue;
                            }
                            if (ap.granted(g.id)) granted++;
                            else if (ap.f.requestedGroup(g.id)) denied++;
                        }
                        String sub = granted + " uygulama izinli  •  " + denied + " talep etti, izin verilmedi"
                                + (sys > 0 ? "  •  sistem: " + sys : "");
                        LinearLayout card = Ui.clickCard(a, new Runnable() {
                            public void run() {
                                a.push(new GroupApps(g.id));
                            }
                        });
                        card.addView(Ui.row(a, Ui.iconBox(a, g.icon, granted > 0 ? Ui.WARN : Ui.ACCENT), g.title, sub, Ui.chevron(a), null));
                        h.addView(card);
                    }
                }
            });
            p.addView(Ui.button(a, "Android izin yöneticisini aç", 1, new Runnable() {
                public void run() {
                    a.open(Intents.permissionManager());
                }
            }));
            p.addView(Widgets.note(a, "Özel erişimler (erişilebilirlik, bildirim erişimi, cihaz yöneticisi vb.) için Güvenlik kontrolü ekranına bak."));
            return p;
        }
    }

    public static final class GroupApps extends Screen {
        private final String groupId;
        private boolean showSystem = false;
        private int mode = 0; // 0 izinli, 1 talep etti ama verilmedi

        public GroupApps(String groupId) {
            this.groupId = groupId;
        }

        public String title() {
            PermGroup g = PermGroup.byId(groupId);
            return g == null ? "İzin" : g.title;
        }

        public View build(final MainActivity a) {
            final PermGroup g = PermGroup.byId(groupId);
            final LinearLayout p = page(a);
            LinearLayout info = Ui.card(a);
            info.addView(Ui.row(a, Ui.iconBox(a, g.icon, Ui.ACCENT), g.title, g.summary, null, null));
            p.addView(info);
            final LinearLayout controls = Ui.vbox(a);
            final LinearLayout list = Ui.vbox(a);
            p.addView(controls);
            p.addView(list);
            withScan(a, list, new ScanUser() {
                public void render(LinearLayout host, Scanner.ScanData d) {
                    draw(a, g, controls, host, d);
                }
            });
            return p;
        }

        private void draw(final MainActivity a, final PermGroup g, final LinearLayout controls, final LinearLayout list, final Scanner.ScanData d) {
            controls.removeAllViews();
            list.removeAllViews();
            LinearLayout chips = Widgets.chipRow(a);
            chips.addView(Widgets.chip(a, "İzin verilmiş", mode == 0, new Runnable() {
                public void run() {
                    mode = 0;
                    draw(a, g, controls, list, d);
                }
            }));
            chips.addView(Widgets.chip(a, "Talep etti, verilmedi", mode == 1, new Runnable() {
                public void run() {
                    mode = 1;
                    draw(a, g, controls, list, d);
                }
            }));
            chips.addView(Widgets.chip(a, showSystem ? "Sistem uygulamaları: açık" : "Sistem uygulamaları: gizli", showSystem, new Runnable() {
                public void run() {
                    showSystem = !showSystem;
                    draw(a, g, controls, list, d);
                }
            }));
            controls.addView(Widgets.scroll(a, chips));
            final List<Scanner.AppInfo> rows = new ArrayList<Scanner.AppInfo>();
            for (Scanner.AppInfo ap : d.apps) {
                if (ap.system && !showSystem) continue;
                boolean ok = mode == 0 ? ap.granted(g.id) : (ap.f.requestedGroup(g.id) && !ap.granted(g.id));
                if (ok) rows.add(ap);
            }
            Collections.sort(rows, new Comparator<Scanner.AppInfo>() {
                public int compare(Scanner.AppInfo x, Scanner.AppInfo y) {
                    return x.label.compareToIgnoreCase(y.label);
                }
            });
            LinearLayout card = Ui.card(a);
            if (rows.isEmpty()) {
                card.addView(Ui.muted(a, mode == 0 ? "Bu izne sahip uygulama bulunamadı." : "Bu izni talep edip reddedilen uygulama bulunamadı."));
            } else {
                card.addView(Ui.text(a, rows.size() + " uygulama", 13, Ui.MUTED, true));
                final LinearLayout inner = Ui.vbox(a);
                card.addView(inner);
                Widgets.paged(a, inner, rows.size(), new Widgets.RowMaker() {
                    public View make(int i) {
                        Scanner.AppInfo ap = rows.get(i);
                        List<String> l = mode == 0 ? ap.grantedLabels(g.id) : ap.requestedOnlyLabels(g.id);
                        StringBuilder sb = new StringBuilder();
                        for (int k = 0; k < l.size(); k++) sb.append(k > 0 ? ", " : "").append(l.get(k));
                        return appRow(a, ap, sb.toString(), false);
                    }
                }, 0);
            }
            list.addView(card);
        }
    }

    // ============================================================ Uygulama analizi
    public static final class Analysis extends Screen implements MainActivity.Refreshable {
        private String query = "";
        private int filter = 0; // 0 kullanıcı, 1 sistem, 2 tümü
        private int sort = 0; // 0 risk, 1 ad, 2 yeni

        public String title() {
            return "Uygulama analizi";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    draw(a, h, d);
                }
            });
            return p;
        }

        private void draw(final MainActivity a, final LinearLayout host, final Scanner.ScanData d) {
            host.removeAllViews();
            int user = d.userApps().size();
            LinearLayout stats = Ui.card(a);
            stats.addView(statRow(a,
                    statCell(a, String.valueOf(user), "kullanıcı uygulaması", Ui.TEXT),
                    statCell(a, String.valueOf(d.apps.size() - user), "sistem uygulaması", Ui.MUTED),
                    statCell(a, String.valueOf(d.count(2, true)), "yüksek risk", Ui.DANGER),
                    statCell(a, String.valueOf(d.count(1, true)), "orta risk", Ui.WARN)));
            stats.addView(Widgets.note(a, "Risk puanı; verilmiş hassas izinlere, özel erişimlere ve bulunan takipçi SDK'larına göre hesaplanır. Bir uygulamanın kötü niyetli olduğu anlamına gelmez."));
            host.addView(stats);

            final EditText search = Widgets.edit(a, "Uygulama adı veya paket adı ara", false);
            search.setText(query);
            host.addView(search);
            LinearLayout chips = Widgets.chipRow(a);
            String[] f = {"Kullanıcı", "Sistem", "Tümü"};
            for (int i = 0; i < f.length; i++) {
                final int idx = i;
                chips.addView(Widgets.chip(a, f[i], filter == i, new Runnable() {
                    public void run() {
                        filter = idx;
                        draw(a, host, d);
                    }
                }));
            }
            String[] s = {"Risk", "Ad", "Yeni yüklenen"};
            for (int i = 0; i < s.length; i++) {
                final int idx = i;
                chips.addView(Widgets.chip(a, "Sırala: " + s[i], sort == i, new Runnable() {
                    public void run() {
                        sort = idx;
                        draw(a, host, d);
                    }
                }));
            }
            host.addView(Widgets.scroll(a, chips));
            final LinearLayout listHost = Ui.vbox(a);
            host.addView(listHost);
            fill(a, listHost, d);
            search.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence c, int s1, int c1, int a1) {
                }

                public void onTextChanged(CharSequence c, int s1, int b1, int c1) {
                    query = c.toString();
                    fill(a, listHost, d);
                }

                public void afterTextChanged(Editable e) {
                }
            });
        }

        private void fill(final MainActivity a, LinearLayout listHost, Scanner.ScanData d) {
            listHost.removeAllViews();
            final List<Scanner.AppInfo> rows = new ArrayList<Scanner.AppInfo>();
            String q = query.trim().toLowerCase(java.util.Locale.ROOT);
            for (Scanner.AppInfo ap : d.apps) {
                if (filter == 0 && ap.system) continue;
                if (filter == 1 && !ap.system) continue;
                if (q.length() > 0 && !ap.label.toLowerCase(java.util.Locale.ROOT).contains(q) && !ap.pkg.toLowerCase(java.util.Locale.ROOT).contains(q)) continue;
                rows.add(ap);
            }
            if (sort == 1) {
                Collections.sort(rows, new Comparator<Scanner.AppInfo>() {
                    public int compare(Scanner.AppInfo x, Scanner.AppInfo y) {
                        return x.label.compareToIgnoreCase(y.label);
                    }
                });
            } else if (sort == 2) {
                Collections.sort(rows, new Comparator<Scanner.AppInfo>() {
                    public int compare(Scanner.AppInfo x, Scanner.AppInfo y) {
                        return x.firstInstall < y.firstInstall ? 1 : x.firstInstall > y.firstInstall ? -1 : 0;
                    }
                });
            }
            LinearLayout card = Ui.card(a);
            if (rows.isEmpty()) {
                card.addView(Ui.muted(a, "Eşleşen uygulama yok."));
            } else {
                card.addView(Ui.text(a, rows.size() + " uygulama", 13, Ui.MUTED, true));
                final LinearLayout inner = Ui.vbox(a);
                card.addView(inner);
                Widgets.paged(a, inner, rows.size(), new Widgets.RowMaker() {
                    public View make(int i) {
                        Scanner.AppInfo ap = rows.get(i);
                        String sub = ap.pkg + "  •  " + (ap.versionName.length() > 0 ? "v" + ap.versionName : "sürüm yok")
                                + (ap.system ? "  •  sistem" : "") + (ap.f.trackers.isEmpty() ? "" : "  •  " + ap.f.trackers.size() + " takipçi");
                        return appRow(a, ap, sub, true);
                    }
                }, 0);
            }
            listHost.addView(card);
        }
    }

    // ============================================================ Uygulama ayrıntısı
    public static final class AppDetail extends Screen implements MainActivity.Refreshable {
        private final String pkg;

        public AppDetail(String pkg) {
            this.pkg = pkg;
        }

        public String title() {
            return "Uygulama ayrıntısı";
        }

        public View build(final MainActivity a) {
            final LinearLayout p = page(a);
            final LinearLayout host = Ui.vbox(a);
            p.addView(host);
            withScan(a, host, new ScanUser() {
                public void render(LinearLayout h, Scanner.ScanData d) {
                    Scanner.AppInfo ap = d.byPkg.get(pkg);
                    if (ap == null) {
                        LinearLayout c = Ui.card(a);
                        c.addView(Ui.muted(a, "Uygulama bulunamadı; kaldırılmış olabilir."));
                        h.addView(c);
                        return;
                    }
                    draw(a, h, ap);
                }
            });
            return p;
        }

        private void draw(final MainActivity a, LinearLayout h, final Scanner.AppInfo ap) {
            LinearLayout head = Ui.card(a);
            LinearLayout top = Ui.hbox(a);
            top.addView(Ui.appIcon(a, ap.pkg, 56));
            LinearLayout mid = Ui.vbox(a);
            mid.addView(Ui.text(a, ap.label, 19, Ui.TEXT, true));
            TextView pk = Ui.text(a, ap.pkg, 12.5f, Ui.MUTED, false);
            pk.setTextIsSelectable(true);
            pk.setLayoutParams(Ui.lpm(Ui.MATCH, Ui.WRAP, 0, 3, 0, 0));
            mid.addView(pk);
            top.addView(mid, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
            head.addView(top);
            LinearLayout badges = Ui.hbox(a);
            badges.setPadding(0, Ui.dp(12), 0, 0);
            TextView b1 = Ui.badge(a, "Risk: " + ap.risk.levelLabel(), Ui.levelColor(ap.risk.level));
            badges.addView(b1);
            TextView b2 = Ui.badge(a, ap.system ? "Sistem uygulaması" : "Kullanıcı uygulaması", Ui.MUTED);
            b2.setLayoutParams(Ui.lpm(Ui.WRAP, Ui.WRAP, 8, 0, 0, 0));
            badges.addView(b2);
            head.addView(badges);
            h.addView(head);

            LinearLayout info = Ui.card(a);
            info.addView(kv(a, "Sürüm", (ap.versionName.length() > 0 ? ap.versionName : "-") + "  (kod " + ap.versionCode + ")"));
            info.addView(kv(a, "Yükleyen", ap.installer == null ? "Bilinmiyor (mağaza dışı veya sistem)" : ap.installer));
            info.addView(kv(a, "İlk yüklenme", Fmt.date(ap.firstInstall)));
            info.addView(kv(a, "Son güncelleme", Fmt.date(ap.lastUpdate)));
            info.addView(kv(a, "Hedef Android API", String.valueOf(ap.targetSdk)));
            h.addView(info);

            LinearLayout risk = Ui.card(a);
            risk.addView(Ui.h2(a, "Gizlilik değerlendirmesi"));
            risk.addView(Ui.text(a, "Risk puanı " + ap.risk.score + " / 100", 13, Ui.MUTED, false));
            risk.addView(Ui.bar(a, ap.risk.score / 100f, Ui.levelColor(ap.risk.level)));
            if (ap.risk.warnings.isEmpty()) {
                risk.addView(Ui.body(a, "Belirgin bir uyarı bulunmadı. Verilmiş hassas izin sayısı düşük."));
            } else {
                for (RiskEngine.Warning w : ap.risk.warnings) risk.addView(warningRow(a, w));
            }
            risk.addView(Widgets.note(a, "Bu değerlendirme izinlere ve yerel imzalara dayanan bir tahmindir; uygulamanın verileri gerçekte nasıl kullandığını göstermez."));
            h.addView(risk);

            LinearLayout perms = Ui.card(a);
            perms.addView(Ui.h2(a, "İzinler"));
            boolean any = false;
            for (PermGroup g : PermGroup.ALL) {
                boolean gr = ap.granted(g.id);
                boolean rq = ap.f.requestedGroup(g.id);
                if (!gr && !rq) continue;
                any = true;
                List<String> labels = gr ? ap.grantedLabels(g.id) : ap.requestedOnlyLabels(g.id);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < labels.size(); i++) sb.append(i > 0 ? ", " : "").append(labels.get(i));
                Status st = gr ? (g.weight >= 5 ? Status.WARN : Status.INFO) : Status.OK;
                perms.addView(Ui.row(a, Ui.iconBox(a, g.icon, Ui.statusColor(st)), g.title,
                        (gr ? "İzinli: " : "Talep edildi, verilmedi: ") + sb, Ui.badge(a, gr ? "Verildi" : "Verilmedi", Ui.statusColor(st)), null));
            }
            if (!any) perms.addView(Ui.muted(a, "Bu uygulama hassas izin grubu talep etmiyor."));
            h.addView(perms);

            List<String> special = new ArrayList<String>();
            if (ap.f.accessibilityOn) special.add("Erişilebilirlik hizmeti etkin");
            if (ap.f.notifListenerOn) special.add("Bildirimlere erişebilir");
            if (ap.f.deviceAdmin) special.add("Cihaz yöneticisi");
            if (ap.f.overlayAllowed) special.add("Diğer uygulamaların üzerinde çizebilir");
            if (ap.f.installUnknownAllowed) special.add("Bilinmeyen uygulama yükleyebilir");
            if (ap.f.usageAccessAllowed) special.add("Kullanım erişimi var");
            if (ap.f.has(PermGroup.ALL_FILES)) special.add("Tüm dosyalara erişebilir");
            if (!special.isEmpty()) {
                LinearLayout sp = Ui.card(a);
                sp.addView(Ui.h2(a, "Özel erişimler"));
                for (String s : special) sp.addView(bullet(a, s));
                h.addView(sp);
            }

            LinearLayout tr = Ui.card(a);
            tr.addView(Ui.h2(a, "Takipçi SDK'ları"));
            if (ap.f.trackers.isEmpty()) {
                tr.addView(Ui.body(a, "Bilinen bir takipçi imzası bulunmadı."));
                tr.addView(Widgets.note(a, "Bu, takipçi olmadığını kanıtlamaz: yalnızca manifestte iz bırakan bilinen SDK'lar aranır."));
            } else {
                for (TrackerDb.Tracker t : ap.f.trackers) {
                    tr.addView(Ui.row(a, null, t.name, t.category + " — " + TrackerDb.categoryInfo(t.category), null, null));
                }
            }
            h.addView(tr);

            h.addView(Ui.button(a, "İzinleri Android'de yönet", 0, new Runnable() {
                public void run() {
                    a.open(Intents.appPermissions(ap.pkg));
                }
            }));
            h.addView(Ui.button(a, "Uygulama bilgisi (Android ayarları)", 1, new Runnable() {
                public void run() {
                    a.open(Intents.appDetails(ap.pkg));
                }
            }));
            h.addView(Ui.button(a, "Exodus Privacy raporunu tarayıcıda aç", 1, new Runnable() {
                public void run() {
                    a.open(Intents.web("https://reports.exodus-privacy.eu.org/en/search/" + ap.pkg + "/"));
                }
            }));
        }

        private View kv(MainActivity a, String k, String v) {
            LinearLayout r = Ui.hbox(a);
            r.setPadding(0, Ui.dp(5), 0, Ui.dp(5));
            TextView kt = Ui.text(a, k, 13, Ui.MUTED, false);
            r.addView(kt, new LinearLayout.LayoutParams(Ui.dp(116), Ui.WRAP));
            TextView vt = Ui.text(a, v, 13.5f, Ui.TEXT, false);
            vt.setTextIsSelectable(true);
            r.addView(vt, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
            return r;
        }
    }
}
