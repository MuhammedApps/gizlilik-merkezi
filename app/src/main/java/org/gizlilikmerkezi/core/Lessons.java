package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.List;

/** Gizlilik eğitim merkezi: dersler ve kısa sınavlar (PDF 10). */
public final class Lessons {
    public static final class Question {
        public final String text;
        public final String[] options;
        public final int correct;
        public final String explain;

        Question(String text, String[] options, int correct, String explain) {
            this.text = text;
            this.options = options;
            this.correct = correct;
            this.explain = explain;
        }
    }

    public static final class Lesson {
        public final String id, title, summary, icon;
        public final String[] points;
        public final Question[] quiz;

        Lesson(String id, String title, String icon, String summary, String[] points, Question... quiz) {
            this.id = id;
            this.title = title;
            this.icon = icon;
            this.summary = summary;
            this.points = points;
            this.quiz = quiz;
        }
    }

    private static Question q(String t, int c, String e, String... o) {
        return new Question(t, o, c, e);
    }

    public static final List<Lesson> ALL = new ArrayList<Lesson>();

    static {
        ALL.add(new Lesson("social", "İnternet ve sosyal medya gizliliği", "globe",
                "Paylaştığın her şey kopyalanabilir ve uzun süre kalabilir. Ne, kiminle paylaştığını sen belirle.",
                new String[]{
                        "Profilini ‘yalnızca arkadaşlar’ veya özel yap; eski gönderileri ve etiketleri gözden geçir.",
                        "Konum etiketini anlık değil, ayrıldıktan sonra paylaş. Ev, okul ve iş adresini açık etme.",
                        "Bilet, kimlik, kart, boarding pass ve uçuş kodu fotoğrafı paylaşma; arka plandaki bilgilere de dikkat et.",
                        "Tanımadığın kişilerin arkadaşlık isteklerini kabul etme; sahte profiller bilgi toplamak için kullanılır.",
                        "Üçüncü taraf uygulamalara ‘hesabınla giriş’ izni verme ve verdiğin izinleri düzenli sil.",
                        "Şirket, çocuk ve aile üyeleri hakkında paylaşım yapmadan önce onların da rızasını düşün.",
                        "Hesabında 2 adımlı doğrulamayı aç; farklı hesaplarda aynı parolayı kullanma."},
                q("Boarding pass (uçuş kartı) fotoğrafını paylaşmak neden risklidir?", 1,
                        "Üzerindeki barkod/PNR kodu kişisel bilgilerinizle rezervasyona erişim sağlayabilir.",
                        "Fotoğraf kalitesi bozulur", "Barkod ve rezervasyon kodu hesabına erişim sağlayabilir", "Hiçbir riski yoktur"),
                q("Sosyal medyada tatil fotoğrafını paylaşmanın en güvenli zamanı ne zamandır?", 2,
                        "Evde olmadığını anlık göstermek hırsızlık ve takip riski doğurur.",
                        "Anında, konum etiketiyle", "Planlarken, tarihleri ile", "Döndükten sonra"),
                q("Bilmediğin birinden arkadaşlık isteği geldi. En doğru davranış?", 0,
                        "Sahte profiller, bilgi toplama ve dolandırıcılık için sık kullanılır.",
                        "Profili incele, tanımıyorsan kabul etme", "Hemen kabul et", "Mesaj atıp bilgi ver")));

        ALL.add(new Lesson("password", "Güçlü parola kullanımı", "lock",
                "Uzun, benzersiz parolalar ve 2 adımlı doğrulama hesap güvenliğinin temelidir.",
                new String[]{
                        "Uzunluk karmaşıklıktan önemlidir: 16+ karakterli rastgele veya 5–6 sözcüklük bir parola cümlesi hedefle.",
                        "Her hesap için ayrı parola kullan. Bir site sızarsa diğer hesapların da düşer (credential stuffing).",
                        "Adın, doğum tarihin, takım adın, ‘123456’, ‘qwerty’ gibi tahmin edilebilir parolalardan kaçın.",
                        "Parola yöneticisi (ör. Bitwarden, KeePassXC gibi açık kaynak seçenekler) kullanmak güvenli ve pratiktir.",
                        "Mümkünse SMS yerine uygulama tabanlı (TOTP) veya donanım anahtarı ve geçiş anahtarı (passkey) kullan.",
                        "Parolalarını tarayıcıya veya not uygulamasına düz metin olarak kaydetme.",
                        "Parolayı kimseyle, bankanın ‘çağrı merkezi’ dahil, paylaşma; gerçek kurumlar parolanı istemez."},
                q("Hangisi daha güçlü bir parolaya örnektir?", 2,
                        "Uzun ve rastgele parola cümleleri, kısa ‘karmaşık’ parolalardan daha güçlüdür.",
                        "P@ssw0rd1", "Mehmet1990!", "mavi-kedi-tren-12-bulut-kalem"),
                q("Aynı parolayı birçok sitede kullanmanın en büyük riski nedir?", 1,
                        "Bir sitede sızan parola diğer hesaplarında otomatik denenir.",
                        "Parolayı unutmak", "Bir sızıntıda tüm hesapların ele geçirilmesi", "Siteleri yavaşlatması"),
                q("‘2 adımlı doğrulama’ ne sağlar?", 0,
                        "Parolan ele geçse bile ikinci bir doğrulama olmadan giriş yapılamaz.",
                        "Parola çalınsa bile hesabı korur", "Parolayı gereksiz kılar", "İnterneti hızlandırır")));

        ALL.add(new Lesson("phishing", "Kimlik avı ve dolandırıcılık farkındalığı", "warning",
                "Dolandırıcılar acele ve korku yaratarak seni hızlı karar vermeye iter. Dur, kontrol et, sonra işlem yap.",
                new String[]{
                        "Aciliyet, korku veya büyük kazanç vaat eden mesajlara şüpheyle yaklaş: ‘hesabınız bloke edildi’, ‘kargonuz bekliyor’, ‘iade hakkınız var’, ‘hediyeniz hazır’.",
                        "Bağlantıya tıklamak yerine resmî uygulamayı veya sitenin adresini kendin aç.",
                        "Bankalar, e-Devlet, PTT/kargo şirketleri ve polis; SMS/telefonda parola, kart bilgisi, doğrulama kodu veya uygulama yükleme istemez.",
                        "Doğrulama kodunu (SMS/OTP) kimseyle paylaşma; kodu soran kişi dolandırıcıdır.",
                        "Telefonda ‘hesabınızı güvenli hesaba aktarın’ diyen kişi dolandırıcıdır; hiçbir kamu kurumu bunu istemez.",
                        "Gönderici adresini, alan adını (turkiye.gov.tr gibi) ve yazım hatalarını kontrol et.",
                        "Şüpheli durumda aramayı kapat, kurumu kendi bildiğin resmî numaradan ara.",
                        "Bir dolandırıcılığa kurban olduysan bankanı hemen ara, şifreleri değiştir ve şikâyetini ilgili makamlara bildir."},
                q("Bankadan aradığını söyleyen biri doğrulama kodunu soruyor. Ne yaparsın?", 2,
                        "Gerçek kurumlar doğrulama kodunu asla istemez; aramayı kapat, bankayı kendin ara.",
                        "Kodu söylerim, banka olduğunu söylüyor", "Kodun yarısını söylerim", "Kapatır, bankayı resmî numaradan ararım"),
                q("‘Kargonuz teslim edilemedi, adresi güncelleyin: kisa.link/abc’ SMS'i için doğru yaklaşım?", 1,
                        "Bağlantıya tıklamak yerine kargo şirketinin resmî uygulamasından takip numaranı kontrol et.",
                        "Hemen tıklarım", "Bağlantıya tıklamaz, resmî uygulamadan kontrol ederim", "Arkadaşlarıma iletirim"),
                q("Hangisi kimlik avı belirtisi DEĞİLDİR?", 0,
                        "Bilinen adresten gelen ve beklediğin bir işlemle ilgili bildirim kendi başına bir işaret değildir; yine de bağlantıları kontrol et.",
                        "Beklediğin bir siparişin uygulama içi bildirimi", "Aciliyet ve tehdit içeren mesaj", "Alan adında yazım hatası")));

        ALL.add(new Lesson("wifi", "Güvenli Wi-Fi kullanımı", "wifi",
                "Wi-Fi'ın kimin ağı olduğunu ve ne kadar güvenli olduğunu bil; açık ağda hassas işlem yapma.",
                new String[]{
                        "Evde WPA2/WPA3 kullan; modemin yönetim parolasını ve Wi-Fi adını varsayılandan değiştir.",
                        "WPS'i kapat, modem yazılımını güncelle ve misafirler için ayrı bir ağ aç.",
                        "Halka açık ağlarda ağın adını mekân çalışanına doğrulat; benzer adlı sahte ağlara dikkat et.",
                        "Açık ağda bankacılık, e-Devlet ve alışveriş yapma; zorundaysan güvendiğin bir VPN kullan veya mobil veriye geç.",
                        "Telefonda ‘açık ağlara otomatik bağlan’ ve ‘ağ bildirimi’ seçeneklerini kapat.",
                        "Kullanmadığında Wi-Fi ve Bluetooth'u kapatmak hem pili korur hem de görünürlüğünü azaltır.",
                        "Android'in ‘rastgele MAC adresi’ ayarını açık tut."},
                q("Kafedeki parolasız Wi-Fi'da bankacılık uygulamasını açmak?", 0,
                        "Açık ağda trafik izlenebilir ve yönlendirilebilir; mobil veri veya güvenilir VPN daha güvenlidir.",
                        "Önerilmez; mobil veri veya VPN kullan", "Güvenlidir çünkü uygulama şifrelidir", "Yalnızca Salı günleri güvenlidir"),
                q("Modem için en iyi Wi-Fi güvenlik türü hangisidir?", 2,
                        "WPA3 en güncel ve güvenli olandır; olmazsa WPA2 (AES).",
                        "Açık (parolasız)", "WEP", "WPA3 veya WPA2"),
                q("‘Evil twin’ (sahte erişim noktası) nedir?", 1,
                        "Meşru ağ adını taklit eden sahte bir erişim noktasıdır.",
                        "Hızlı bir modem türü", "Meşru ağın adını taklit eden sahte erişim noktası", "Bir VPN protokolü")));

        ALL.add(new Lesson("data", "Veri güvenliği ve uygulama izinlerinin önemi", "shield",
                "Bir uygulamaya verdiğin her izin, ona ait kodun (ve gömülü SDK'ların) neye erişebileceğini belirler.",
                new String[]{
                        "En az yetki ilkesi: uygulama yalnızca işini yapmak için gereken izne sahip olmalı.",
                        "Konum ve kamera gibi izinleri ‘Yalnızca uygulama kullanılırken’ veya ‘Her seferinde sor’ olarak ver.",
                        "Android 13+ fotoğraf/video için ‘seçili öğelere erişim’ imkânı sunar; tüm galeriye gerek yoksa bunu seç.",
                        "Kullanmadığın uygulamaların izinleri otomatik sıfırlanır (Android 11+); yine de kullanmadığın uygulamayı kaldır.",
                        "Erişilebilirlik, bildirim erişimi ve cihaz yöneticisi izinleri en güçlü izinlerdir; yalnızca çok güvendiğin uygulamalara ver.",
                        "Uygulama güncellemelerinde yeni izin istenirse nedenini sorgula.",
                        "Düzenli olarak Gizlilik panosunu ve bu uygulamanın uyarılarını incele."},
                q("Bir hava durumu uygulaması ‘Arka planda konum’ istiyor. En makul seçim?", 1,
                        "Çoğu hava durumu uygulaması için ‘yalnızca kullanırken’ yeterlidir.",
                        "Her zaman izin ver", "Yalnızca uygulama kullanılırken izin ver", "Kişileri de aç"),
                q("Hangi izin en güçlü ve riskli olanlardan biridir?", 2,
                        "Erişilebilirlik hizmeti ekran içeriğini okuyabilir ve kullanıcı adına işlem yapabilir.",
                        "Bildirim gönderme", "Titreşim", "Erişilebilirlik hizmeti"),
                q("Android 13+ galeri erişiminde güvenli tercih hangisi?", 0,
                        "Yalnızca gereken fotoğrafları seçmek, tüm galeriyi vermekten daha güvenlidir.",
                        "Yalnızca seçili öğelere izin vermek", "Tüm medyaya her zaman izin vermek", "İzni hiç sormamak")));

        ALL.add(new Lesson("device", "Telefon ve hesap güvenliği", "phone",
                "Cihazını güncel tut, kilitle, yedekle ve hesaplarını koru.",
                new String[]{
                        "Ekran kilidi kullan: PIN en az 6 hane, tercihen parola; yüz/parmak izi ek kolaylıktır, yedek PIN güçlü olmalı.",
                        "Güvenlik güncellemelerini yükle; üretici desteğini bitirmiş cihazları hassas işlemlerde kullanma.",
                        "Google Play Protect'i açık tut; bilinmeyen kaynaklardan yüklemeyi kapalı bırak.",
                        "‘Cihazımı Bul’ özelliğini aç; kaybolursa kilitle veya sil.",
                        "Yedekleme aç ve yedeklerinin de güvenli hesapta durduğundan emin ol.",
                        "Geliştirici seçeneklerini ve USB hata ayıklamayı yalnızca ihtiyaç anında aç.",
                        "SIM kartına PIN koy; SIM değiştirme (SIM swap) saldırılarına karşı operatörünle ek doğrulama ayarla."},
                q("Güvenlik yaması neden önemlidir?", 0,
                        "Yamalar bilinen açıkları kapatır; güncellemeyen cihaz bilinen saldırılara açık kalır.",
                        "Bilinen güvenlik açıklarını kapatır", "Sadece görünümü değiştirir", "Pil ömrünü uzatır"),
                q("Bilinmeyen kaynaklardan yükleme izni ne zaman açılmalı?", 2,
                        "Yalnızca güvendiğin kaynak için, gerektiği anda ve sonra kapatılmalı.",
                        "Her zaman açık", "Hiçbir zaman kapatılmamalı", "Yalnızca güvendiğin kaynaktan yüklerken, sonra kapatılmalı"),
                q("Telefon kaybolursa ilk yapılacak?", 1,
                        "Uzaktan kilitle/sil, hesap parolalarını değiştir ve SIM'i operatöre kapattır.",
                        "Beklemek", "Cihazımı Bul ile kilitlemek ve parolaları değiştirmek", "Yeni bir telefon almak")));
    }

    private Lessons() {
    }

    public static Lesson byId(String id) {
        for (Lesson l : ALL) if (l.id.equals(id)) return l;
        return null;
    }
}
