package org.gizlilikmerkezi;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;

/** Tek etkinlikli uygulama: ekran yığını, sistem yönlendirmeleri ve dosya/izin yardımcıları. */
public class MainActivity extends Activity {
    public interface Writer {
        void write(OutputStream os) throws IOException;
    }

    public interface UriCallback {
        void picked(Uri uri);
    }

    private static final int REQ_SAVE = 101, REQ_PICK = 102, REQ_PERM = 103;

    public Store store;
    private final ArrayList<Screen> stack = new ArrayList<Screen>();
    private LinearLayout root, topBar;
    private TextView titleView;
    private FrameLayout content;
    private ScrollView scrollView;
    private Writer pendingWriter;
    private UriCallback pendingPick;
    private Runnable pendingPerm;
    private boolean alive;
    private boolean leftForSettings;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle b) {
        store = new Store(this);
        Ui.init(this, store.theme());
        setTheme(Ui.dark ? R.style.AppDark : R.style.AppLight);
        super.onCreate(b);
        alive = true;
        buildShell();
        if (!store.onboarded()) push(new Screens.Onboarding());
        else push(new Screens.Home());
        if (store.weekly()) WeeklyJob.schedule(this, true);
    }

    @Override
    protected void onDestroy() {
        alive = false;
        super.onDestroy();
    }

    public boolean alive() {
        return alive && !isFinishing();
    }

    private void buildShell() {
        try {
            getWindow().setStatusBarColor(0x00000000);
            getWindow().setNavigationBarColor(Ui.BG);
            int flags = 0;
            if (!Ui.dark) flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | 0x10;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        } catch (Throwable t) {
            // görsel ayrıntı
        }
        root = Ui.vbox(this);
        root.setBackgroundColor(Ui.BG);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(), in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
                return in.consumeSystemWindowInsets();
            }
        });

        topBar = Ui.hbox(this);
        topBar.setPadding(Ui.dp(8), Ui.dp(6), Ui.dp(16), Ui.dp(6));
        FrameLayout back = new FrameLayout(this);
        Ui.ripple(back, 0x00000000, 22);
        back.addView(new Ui.IconView(this, "back", Ui.dp(22), Ui.TEXT), new FrameLayout.LayoutParams(Ui.dp(22), Ui.dp(22), Gravity.CENTER));
        back.setClickable(true);
        back.setContentDescription("Geri");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                onBackPressed();
            }
        });
        topBar.addView(back, new LinearLayout.LayoutParams(Ui.dp(44), Ui.dp(44)));
        titleView = Ui.text(this, "", 19, Ui.TEXT, true);
        topBar.addView(titleView, new LinearLayout.LayoutParams(0, Ui.WRAP, 1f));
        root.addView(topBar, Ui.lp(Ui.MATCH, Ui.WRAP));

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(Ui.MATCH, 0, 1f));
        setContentView(root);
        root.requestApplyInsets();
    }

    // ---------- Gezinme ----------

    public void push(Screen s) {
        if (!stack.isEmpty()) stack.get(stack.size() - 1).scrollY = scrollView != null ? scrollView.getScrollY() : 0;
        stack.add(s);
        render(s, false);
    }

    public void pop() {
        if (stack.size() <= 1) return;
        stack.remove(stack.size() - 1);
        render(stack.get(stack.size() - 1), true);
    }

    public void replace(Screen s) {
        if (!stack.isEmpty()) stack.remove(stack.size() - 1);
        stack.add(s);
        render(s, false);
    }

    public void reload() {
        if (stack.isEmpty()) return;
        Screen s = stack.get(stack.size() - 1);
        s.scrollY = scrollView != null ? scrollView.getScrollY() : 0;
        render(s, true);
    }

    private void render(final Screen s, boolean restore) {
        content.removeAllViews();
        scrollView = null;
        String t = s.title();
        topBar.setVisibility(t == null ? View.GONE : View.VISIBLE);
        titleView.setText(t == null ? "" : t);
        View v;
        try {
            v = s.build(this);
        } catch (Throwable e) {
            LinearLayout p = Screen.page(this);
            p.addView(Screen.errorCard(this, e));
            v = p;
        }
        if (s.scroll) {
            final ScrollView sv = new ScrollView(this);
            sv.setFillViewport(false);
            sv.setVerticalScrollBarEnabled(false);
            sv.addView(v, new FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP));
            content.addView(sv, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
            scrollView = sv;
            if (restore && s.scrollY > 0) {
                final int y = s.scrollY;
                sv.post(new Runnable() {
                    public void run() {
                        sv.scrollTo(0, y);
                    }
                });
            }
        } else {
            content.addView(v, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        }
        content.setAlpha(0f);
        content.animate().alpha(1f).setDuration(140).start();
    }

    @Override
    public void onBackPressed() {
        if (stack.size() > 1) pop();
        else super.onBackPressed();
    }

    /** Tema değişince tüm etkinliği yeniden oluşturur. */
    public void restartTheme() {
        Intent i = getIntent();
        finish();
        startActivity(i);
        overridePendingTransition(0, 0);
    }

    // ---------- Yardımcılar ----------

    public void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    /** Aday intent'lerden ilk açılabileni başlatır. */
    public void open(Intent[] chain) {
        for (Intent i : chain) {
            try {
                startActivity(i);
                leftForSettings = true;
                return;
            } catch (Throwable t) {
                // sıradaki adayı dene
            }
        }
        toast("Bu ayar bu cihazda doğrudan açılamadı. Ayarlar uygulamasından elle ulaşabilirsin.");
    }

    public void copy(String label, String text, boolean sensitive) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData cd = ClipData.newPlainText(label, text);
            if (sensitive) {
                try {
                    android.os.PersistableBundle pb = new android.os.PersistableBundle();
                    pb.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    cd.getDescription().getClass().getMethod("setExtras", android.os.PersistableBundle.class).invoke(cd.getDescription(), pb);
                } catch (Throwable t) {
                    // eski Android: işaretlenemez
                }
            }
            cm.setPrimaryClip(cd);
            toast("Kopyalandı");
        } catch (Throwable t) {
            toast("Kopyalanamadı");
        }
    }

    public void clearClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (Build.VERSION.SDK_INT >= 28) {
                cm.getClass().getMethod("clearPrimaryClip").invoke(cm);
            } else {
                cm.setPrimaryClip(ClipData.newPlainText("", ""));
            }
            toast("Pano temizlendi");
        } catch (Throwable t) {
            try {
                ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("", ""));
                toast("Pano temizlendi");
            } catch (Throwable t2) {
                toast("Pano temizlenemedi");
            }
        }
    }

    public void share(String title, String text) {
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, title);
            i.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(i, title));
        } catch (Throwable t) {
            toast("Paylaşılamadı");
        }
    }

    public void saveFile(String name, String mime, Writer w) {
        pendingWriter = w;
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType(mime);
            i.putExtra(Intent.EXTRA_TITLE, name);
            startActivityForResult(i, REQ_SAVE);
        } catch (Throwable t) {
            pendingWriter = null;
            toast("Dosya kaydetme ekranı açılamadı");
        }
    }

    public void pickFile(UriCallback cb) {
        pendingPick = cb;
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_PICK);
        } catch (Throwable t) {
            pendingPick = null;
            toast("Dosya seçme ekranı açılamadı");
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) {
            pendingWriter = null;
            pendingPick = null;
            return;
        }
        Uri uri = data.getData();
        if (req == REQ_SAVE && pendingWriter != null) {
            Writer w = pendingWriter;
            pendingWriter = null;
            OutputStream os = null;
            try {
                os = getContentResolver().openOutputStream(uri);
                w.write(os);
                os.flush();
                toast("Dosya kaydedildi");
            } catch (Throwable t) {
                toast("Dosya kaydedilemedi");
            } finally {
                try {
                    if (os != null) os.close();
                } catch (IOException e) {
                    // yoksay
                }
            }
        } else if (req == REQ_PICK && pendingPick != null) {
            UriCallback cb = pendingPick;
            pendingPick = null;
            cb.picked(uri);
        }
    }

    /** İsteğe bağlı çalışma zamanı izni; sonuç ne olursa olsun geri çağrı çalışır. */
    public void requestPerms(String[] perms, Runnable after) {
        pendingPerm = after;
        try {
            requestPermissions(perms, REQ_PERM);
        } catch (Throwable t) {
            pendingPerm = null;
            if (after != null) after.run();
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQ_PERM && pendingPerm != null) {
            Runnable r = pendingPerm;
            pendingPerm = null;
            r.run();
        }
    }

    public void confirm(String title, String msg, String yes, final Runnable onYes) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(msg)
                .setPositiveButton(yes, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        onYes.run();
                    }
                }).setNegativeButton("Vazgeç", null).show();
    }

    public void info(String title, String msg) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(msg).setPositiveButton("Tamam", null).show();
    }

    public void later(Runnable r, long ms) {
        handler.postDelayed(r, ms);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ayarlardan dönüldüğünde durum değişmiş olabilir: bayat önbelleği at ve ekranı tazele.
        if (leftForSettings) {
            leftForSettings = false;
            if (!stack.isEmpty() && stack.get(stack.size() - 1) instanceof Refreshable) {
                Scanner.invalidate();
                reload();
            }
        }
    }

    /** Ayarlardan dönünce otomatik yenilenen ekranlar için işaret arayüzü. */
    public interface Refreshable {
    }
}
