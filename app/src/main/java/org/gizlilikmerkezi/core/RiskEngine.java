package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** İzin ve erişim bilgilerinden açıklanabilir risk puanı ve uyarılar üretir (PDF 3 ve 8). */
public final class RiskEngine {
    public static final int LOW = 0, MEDIUM = 1, HIGH = 2;

    public static final class Warning {
        public final int severity; // 1 bilgi, 2 dikkat, 3 yüksek
        public final String title;
        public final String detail;

        Warning(int severity, String title, String detail) {
            this.severity = severity;
            this.title = title;
            this.detail = detail;
        }
    }

    public static final class Assessment {
        public int score;
        public int level;
        public final List<Warning> warnings = new ArrayList<Warning>();
        public final List<String> sensitiveGroups = new ArrayList<String>();

        public String levelLabel() {
            return RiskEngine.levelLabel(level);
        }
    }

    public static String levelLabel(int level) {
        return level == HIGH ? "Yüksek" : level == MEDIUM ? "Orta" : "Düşük";
    }

    private static final String[] SIMPLE_TOOL_WORDS = {"fener", "flashlight", "torch", "hesap makinesi", "calculator",
            "duvar kağıdı", "wallpaper", "pusula", "compass", "saat", "clock"};

    private RiskEngine() {
    }

    public static boolean isSimpleTool(String label) {
        if (label == null) return false;
        String l = label.toLowerCase(Locale.ROOT);
        for (String w : SIMPLE_TOOL_WORDS) {
            if (l.contains(w)) return true;
        }
        return false;
    }

    private static boolean contentCategory(int c) {
        return c == AppFacts.CAT_GAME || c == AppFacts.CAT_AUDIO || c == AppFacts.CAT_VIDEO
                || c == AppFacts.CAT_IMAGE || c == AppFacts.CAT_NEWS;
    }

    private static String categoryName(int c) {
        switch (c) {
            case AppFacts.CAT_GAME: return "oyun";
            case AppFacts.CAT_AUDIO: return "müzik/ses";
            case AppFacts.CAT_VIDEO: return "video";
            case AppFacts.CAT_IMAGE: return "fotoğraf";
            case AppFacts.CAT_NEWS: return "haber";
            default: return "bu";
        }
    }

    public static Assessment assess(AppFacts f) {
        Assessment a = new Assessment();
        int score = 0;
        for (PermGroup g : PermGroup.ALL) {
            if (f.hasGroup(g.id)) {
                score += g.weight;
                if (g.weight >= 3) a.sensitiveGroups.add(g.id);
            }
        }
        boolean bgLoc = f.has(PermGroup.BG_LOCATION);
        boolean allFiles = f.has(PermGroup.ALL_FILES);
        boolean sms = f.has("android.permission.READ_SMS") || f.has("android.permission.RECEIVE_SMS");
        boolean callLog = f.has("android.permission.READ_CALL_LOG");
        boolean contacts = f.has("android.permission.READ_CONTACTS");
        boolean loc = f.hasGroup("location");
        boolean cam = f.hasGroup("camera"), mic = f.hasGroup("mic");

        if (bgLoc) score += 10;
        if (allFiles) score += 8;
        if (f.accessibilityOn) score += 25;
        if (f.notifListenerOn) score += 15;
        if (f.deviceAdmin) score += 15;
        if (f.overlayAllowed) score += 8;
        if (f.installUnknownAllowed) score += 8;
        if (f.usageAccessAllowed) score += 5;
        score += Math.min(15, 3 * f.trackers.size());
        if (score > 100) score = 100;
        a.score = score;

        if (bgLoc) a.warnings.add(new Warning(2, "Arka planda konum erişimi",
                "Uygulama kapalıyken bile konumunu alabilir. Gerekmiyorsa izni 'Yalnızca uygulama kullanılırken' olarak değiştir."));
        if (cam && mic && loc) a.warnings.add(new Warning(2, "Kamera, mikrofon ve konum bir arada",
                "Bu üç izin birlikte verildiğinde uygulama görüntü, ses ve yer bilgini birleştirebilir. Gerçekten gerekip gerekmediğini düşün."));
        if (sms) a.warnings.add(new Warning(2, "SMS okuma yetkisi",
                "SMS ile gelen tek kullanımlık doğrulama kodlarını (banka, e-Devlet, hesap girişi) okuyabilir. Yalnızca mesajlaşma/doğrulama uygulamalarında beklenir."));
        if (contacts && (sms || callLog)) a.warnings.add(new Warning(2, "Kişiler + mesaj/arama kaydı",
                "Rehberin ile iletişim geçmişini birlikte okuyabilir; sosyal ilişki haritası çıkarılabilir."));
        if (f.accessibilityOn) a.warnings.add(new Warning(3, "Erişilebilirlik hizmeti açık",
                "Ekrandaki içeriği okuyabilir ve senin adına dokunabilir. Yalnızca gerçekten erişilebilirlik amaçlı veya güvendiğin uygulamalarda açık olmalı."));
        if (f.accessibilityOn && f.overlayAllowed) a.warnings.add(new Warning(3, "Erişilebilirlik + diğer uygulamaların üzerinde çizim",
                "Bu birleşim sahte ekranlarla parola/kart bilgisi çalmak için kötüye kullanılabilen klasik bir kombinasyondur."));
        if (f.notifListenerOn && sms) a.warnings.add(new Warning(3, "Bildirim erişimi + SMS",
                "Doğrulama kodlarını hem SMS'ten hem bildirimlerden okuyabilir."));
        else if (f.notifListenerOn) a.warnings.add(new Warning(2, "Bildirim erişimi açık",
                "Tüm bildirimlerini (mesaj önizlemeleri, doğrulama kodları dahil) okuyabilir."));
        if (f.deviceAdmin) a.warnings.add(new Warning(2, "Cihaz yöneticisi",
                "Ekran kilidi ve cihaz ayarları üzerinde yetkili. Kaldırmak zorlaşabilir."));
        if (allFiles) a.warnings.add(new Warning(2, "Tüm dosyalara erişim",
                "Depolamandaki tüm dosyaları okuyup değiştirebilir. Dosya yöneticisi/yedekleme dışında nadiren gerekir."));
        if (f.overlayAllowed && !f.accessibilityOn) a.warnings.add(new Warning(2, "Diğer uygulamaların üzerinde çizim",
                "Diğer uygulamaların üstüne ekran öğesi çizebilir; kötü niyetli kullanımda sahte giriş ekranı gösterilebilir."));
        if (f.installUnknownAllowed) a.warnings.add(new Warning(2, "Bilinmeyen uygulama yükleyebilir",
                "Başka uygulamaları yükleme yetkisi verilmiş. Tarayıcı/dosya yöneticisi dışında beklenmez."));
        if (f.usageAccessAllowed) a.warnings.add(new Warning(1, "Kullanım erişimi",
                "Hangi uygulamayı ne zaman kullandığını görebilir."));
        if (loc && f.hasAds()) a.warnings.add(new Warning(2, "Konum + reklam SDK'sı",
                "Reklam SDK'sı içeren bir uygulamada konum izni var; konum tabanlı reklam profili oluşturulabilir. (Bu, verinin paylaşıldığını kanıtlamaz.)"));
        if (f.trackers.size() >= 5) a.warnings.add(new Warning(2, "Çok sayıda takipçi SDK'sı",
                f.trackers.size() + " bilinen reklam/analitik bileşeni bulundu."));
        else if (!f.trackers.isEmpty()) a.warnings.add(new Warning(1, "Takipçi SDK'sı bulundu",
                f.trackers.size() + " bilinen reklam/analitik bileşeni bulundu."));

        if (contentCategory(f.category)) {
            boolean odd = sms || contacts || callLog || bgLoc || f.hasGroup("calendar");
            if (odd) a.warnings.add(new Warning(2, "Beklenmedik olabilir",
                    "Bir " + categoryName(f.category) + " uygulaması için SMS, kişiler, arama kaydı, takvim veya arka plan konumu olağan değildir. Gerekçesini sorgula."));
        }
        if (isSimpleTool(f.label)) {
            boolean odd = loc || contacts || sms || f.hasGroup("phone") || mic || f.hasGroup("calendar");
            if (odd) a.warnings.add(new Warning(2, "Basit araç için fazla izin",
                    "Fener, hesap makinesi, saat gibi basit araçlar genellikle konum, kişiler, SMS veya mikrofona ihtiyaç duymaz."));
        }
        int count = a.sensitiveGroups.size();
        if (count >= 6) a.warnings.add(new Warning(1, "Çok sayıda hassas izin",
                count + " farklı hassas izin grubuna erişimi var."));

        int lvl = score >= 60 ? HIGH : score >= 30 ? MEDIUM : LOW;
        int sev3 = 0;
        for (Warning w : a.warnings) if (w.severity >= 3) sev3++;
        if (sev3 >= 1 && lvl == LOW) lvl = MEDIUM;
        if (sev3 >= 2) lvl = HIGH;
        a.level = lvl;
        return a;
    }
}
