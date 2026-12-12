package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.List;

/** Elle işaretlenen gizlilik kontrol listesi (PDF 11) ve ağ güvenliği listesi (PDF 5). */
public final class Checklists {
    public static final class Item {
        public final String id, group, text, hint;

        Item(String id, String group, String text, String hint) {
            this.id = id;
            this.group = group;
            this.text = text;
            this.hint = hint;
        }
    }

    public static final List<Item> PRIVACY = new ArrayList<Item>();
    public static final List<Item> NETWORK = new ArrayList<Item>();

    private static void p(String id, String g, String t, String h) {
        PRIVACY.add(new Item(id, g, t, h));
    }

    private static void n(String id, String t, String h) {
        NETWORK.add(new Item(id, "Ağ güvenliği", t, h));
    }

    static {
        p("p_lock", "Hesap ve cihaz", "Ekran kilidi (PIN/parola/desen) açık", "Ayarlar → Güvenlik → Ekran kilidi");
        p("p_2fa", "Hesap ve cihaz", "Önemli hesaplarda (e-posta, banka, sosyal medya) 2 adımlı doğrulama açık", "Hesap güvenliği ayarlarından");
        p("p_manager", "Hesap ve cihaz", "Parola yöneticisi kullanıyorum, parolalarım benzersiz", "Bitwarden, KeePassXC gibi");
        p("p_update", "Hesap ve cihaz", "Telefon ve uygulamalar güncel", "Ayarlar → Sistem güncellemesi");
        p("p_backup", "Hesap ve cihaz", "Düzenli yedek alıyorum", "Ayarlar → Yedekleme");
        p("p_find", "Hesap ve cihaz", "‘Cihazımı Bul’ açık", "Google → Cihazımı Bul");
        p("p_sim", "Hesap ve cihaz", "SIM kartımda PIN var", "Ayarlar → Güvenlik → SIM kilidi");
        p("p_perm", "İzinler", "Uygulama izinlerini son 30 günde gözden geçirdim", "İzin yöneticisi ekranı");
        p("p_loc", "İzinler", "‘Her zaman konum’ izni gerekmeyen uygulamalardan kaldırdım", "İzin yöneticisi → Konum");
        p("p_unused", "İzinler", "Kullanmadığım uygulamaları kaldırdım", "Uygulama analizi");
        p("p_access", "İzinler", "Erişilebilirlik ve bildirim erişimi verilen uygulamaları kontrol ettim", "Güvenlik kontrolü");
        p("p_ads", "Takip", "Reklam kimliğimi sildim veya reklam kişiselleştirmeyi kapattım", "Takipçi analizi → Reklam ayarları");
        p("p_dns", "Takip", "Özel DNS veya izleyici engelleyici kullanıyorum", "Ağ gizliliği");
        p("p_browser", "Takip", "Tarayıcımda üçüncü taraf çerezleri ve izleyiciler kısıtlı", "Tarayıcı ayarları");
        p("p_play", "Yükleme", "Google Play Protect açık", "Play Store → Profil → Play Protect");
        p("p_unknown", "Yükleme", "Bilinmeyen kaynaktan yüklemeye izin veren uygulama yok", "Güvenlik kontrolü");
        p("p_lockscreen", "Kişisel veri", "Kilit ekranında hassas bildirim içeriği gizli", "Ayarlar → Bildirimler → Kilit ekranı");
        p("p_clip", "Kişisel veri", "Parola kopyaladıktan sonra panoyu temizliyorum", "Kişisel veri → Pano");
        p("p_photo", "Kişisel veri", "Fotoğraf paylaşırken konum bilgisini kaldırıyorum", "Paylaşım menüsü → Konumu kaldır");
        p("p_phish", "Farkındalık", "Doğrulama kodlarını ve parolamı kimseyle paylaşmıyorum", "Eğitim merkezi → Kimlik avı");

        n("n_wpa", "Evdeki Wi-Fi WPA2/WPA3 ile korunuyor", "Modem arayüzü → Kablosuz güvenlik");
        n("n_router", "Modem yönetim parolası ve Wi-Fi adı varsayılandan değiştirildi", "Modem yönetim paneli");
        n("n_wps", "Modemde WPS kapalı", "Modem yönetim paneli");
        n("n_guest", "Misafirler için ayrı bir ağ kullanıyorum", "Modem → Misafir ağı");
        n("n_autoopen", "Açık ağlara otomatik bağlanma kapalı", "Ayarlar → Wi-Fi → Wi-Fi tercihleri");
        n("n_forget", "Kullanmadığım kayıtlı ağları sildim", "Ayarlar → Wi-Fi → Kayıtlı ağlar");
        n("n_mac", "Rastgele MAC adresi kullanılıyor", "Wi-Fi ağı ayrıntıları → Gizlilik");
        n("n_vpn", "Halka açık ağda hassas işlem için VPN/mobil veri kullanıyorum", "VPN rehberi");
        n("n_cert", "Kullanıcı sertifikası yüklü değil veya hepsini tanıyorum", "Ayarlar → Güvenlik → Şifreleme ve kimlik bilgileri");
    }

    private Checklists() {
    }

    public static int total() {
        return PRIVACY.size() + NETWORK.size();
    }
}
