package org.gizlilikmerkezi.core;

/** Rehber ve bilgilendirme metinleri (PDF 4–8, 10, 11). Hepsi çevrimdışı, sabit içeriktir. */
public final class Guides {
    public static final class Guide {
        public final String id, title, intro;
        public final String[] points;

        public Guide(String id, String title, String intro, String... points) {
            this.id = id;
            this.title = title;
            this.intro = intro;
            this.points = points;
        }
    }

    private Guides() {
    }

    public static final Guide WIFI_RISKS = new Guide("wifi", "Açık Wi-Fi riskleri ve güvenli bağlantı",
            "Parolasız (açık) veya herkesle paylaşılan Wi-Fi ağlarında trafiğin başkaları tarafından izlenebilir ya da yönlendirilebilir.",
            "Açık ağda şifrelenmemiş (http) siteler ve bazı uygulamalar verilerini herkesin okuyabileceği şekilde gönderir.",
            "Sahte erişim noktaları (aynı adlı ‘evil twin’ ağlar) seni kendi ağına bağlayıp trafiğini izleyebilir.",
            "Kafe/otel ağlarında bağlandıktan sonra çıkan ‘giriş yap’ sayfalarına banka veya e-posta parolası girme.",
            "Mümkünse mobil veriyi kullan; zorundaysan güvendiğin bir VPN aç.",
            "Bankacılık, e-Devlet ve alışveriş gibi hassas işlemleri açık ağda yapma.",
            "Telefonda ‘açık ağlara otomatik bağlan’ ve paylaşılan ağ bildirimlerini kapat; kullanmadığın kayıtlı ağları sil.",
            "Evde WPA2 veya WPA3 kullan, modem yönetim parolasını değiştir, WPS'i kapat.",
            "Adres çubuğunda https ve kilit simgesini kontrol et; sertifika uyarılarını asla ‘yine de devam et’ ile geçme.");

    public static final Guide VPN = new Guide("vpn", "VPN rehberi",
            "VPN, trafiğini şifreleyerek sağlayıcının veya ağ sahibinin görmesini engeller; ancak güveni VPN sağlayıcısına devreder.",
            "VPN IP adresini ve açık ağdaki dinlemeyi gizler; seni reklam takipçilerinden ya da sitelerdeki oturumundan korumaz.",
            "‘Ücretsiz’ VPN'lerin birçoğu veriyi satarak veya reklam göstererek gelir elde eder; dikkatli seç.",
            "Bağımsız güvenlik denetimi yaptırmış, kayıt tutmama (no-logs) politikasını açıklamış ve istemcisi açık kaynak olan hizmetleri tercih et.",
            "Örnekler (tavsiye değildir, araştırarak karar ver): Mullvad, Proton VPN, Riseup/Calyx.",
            "Android Ayarlar → Ağ → VPN bölümünde ‘Her zaman açık VPN’ ve ‘VPN olmadan bağlantıyı engelle’ seçeneklerini kullanabilirsin.",
            "VPN'i yalnızca açık Wi-Fi'da ve hassas işlemlerde açmak da makul bir başlangıçtır.");

    public static final Guide DNS = new Guide("dns", "Güvenli (Özel) DNS rehberi",
            "DNS, alan adlarını adrese çeviren sistemdir. Varsayılan DNS sorguları çoğunlukla şifresizdir; Özel DNS (DNS-over-TLS) bunları şifreler.",
            "Android 9+ ‘Özel DNS’ ayarını ‘Özel DNS sağlayıcısı ana makine adı’ olarak ayarlayabilirsin.",
            "Ayar yolu cihaza göre değişir: genelde Ayarlar → Ağ ve internet → Gelişmiş → Özel DNS.",
            "Örnek ana makine adları: dns.quad9.net (kötü amaçlı alan adlarını engeller), one.one.one.one (Cloudflare), dns.google (Google), dns.adguard-dns.com (reklam/izleyici engelleyen), dns.mullvad.net.",
            "Bu liste öneri değildir; sağlayıcıların gizlilik politikalarını inceleyip kendin seç.",
            "Özel DNS, trafiğin içeriğini değil yalnızca DNS sorgularını korur; VPN'in yerini tutmaz.");

    public static final Guide SAFE_INSTALL = new Guide("install", "Güvenli uygulama yükleme rehberi",
            "Kötü amaçlı uygulamaların çoğu resmî mağaza dışındaki kaynaklardan gelir.",
            "Uygulamaları yalnızca Google Play, üreticinin mağazası veya F-Droid gibi güvenilir kaynaklardan yükle.",
            "APK dosyalarını sohbetlerde, sosyal medyada veya ‘kırık (crack/mod)’ sitelerde gelen bağlantılardan yükleme.",
            "Yüklemeden önce geliştiriciyi, indirme sayısını, yorumları ve istenen izinleri kontrol et.",
            "Sahte uygulamalar bilinen adları taklit eder: adı harf harf kontrol et, geliştirici adını doğrula.",
            "‘Bilinmeyen kaynaklardan yükleme’ iznini yalnızca gerektiği an, tek bir uygulamaya ver, işin bitince kapat.",
            "Google Play Protect'i açık tut; cihazını düzenli tara.",
            "Kullanmadığın uygulamaları kaldır: her uygulama saldırı yüzeyini ve veri toplama noktasını artırır.",
            "Açık kaynak/yan yükleme yaptıysan imza ve SHA-256 özetini (Gizlilik araçları'nda) yayıncının verdiği değerle karşılaştır.");

    public static final Guide CLIPBOARD = new Guide("clipboard", "Pano (clipboard) gizliliği",
            "Kopyaladığın metinler (parolalar, kart numaraları, doğrulama kodları) panoda durur ve izin verilen uygulamalar tarafından okunabilir.",
            "Android 10 ve sonrasında arka plandaki uygulamalar panoyu okuyamaz; yalnızca ön plandaki uygulama ve varsayılan klavye okuyabilir.",
            "Android 12+ bir uygulama panoyu okuduğunda kısa bir bildirim gösterir; beklenmedik okuma görürsen o uygulamayı sorgula.",
            "Android 13+ klavye ve panoya kopyalama önizlemesinde kopyalanan içeriği gösterir; parola yöneticilerinde ‘hassas’ işaretli kopyalar gizlenir.",
            "Parola veya kod kopyaladıktan sonra panoyu temizle (aşağıdaki düğme).",
            "Üçüncü taraf klavyeler yazdığın her şeyi görebilir: yalnızca güvendiğin klavyeleri kullan.");

    public static final Guide SCREEN_RECORD = new Guide("screen", "Ekran kaydı ve ekran paylaşımı",
            "Ekran paylaşımı sırasında bildirimlerin, mesajların ve parolaların karşı tarafa görünebilir.",
            "Android, ekran kaydı/paylaşımı başladığında durum çubuğunda göstergeyle sana haber verir; bilmediğin bir gösterge görürsen hemen durdur.",
            "Android 15+ ekran paylaşımı sırasında hassas bildirim içeriğini gizleyebilir; yine de ‘Rahatsız Etme’ modunu aç.",
            "Uzaktan destek uygulamaları (AnyDesk, TeamViewer vb.) tam kontrol verir. Dolandırıcılar ‘bankadan arıyoruz’ diyerek bunları yükletir; yabancı birinin isteğiyle asla yükleme.",
            "Erişilebilirlik hizmeti ve ekran yansıtma izni isteyen bilinmeyen uygulamalara izin verme.",
            "Parola alanlarını gösteren ekranları paylaşmadan önce kapat.");

    public static final Guide INDICATORS = new Guide("indicators", "Kamera, mikrofon ve konum göstergeleri",
            "Android 12 ve sonrası, kamera ve mikrofon kullanıldığında durum çubuğunun sağ üstünde yeşil bir nokta/simge gösterir.",
            "Yeşil gösterge: kamera veya mikrofon şu anda bir uygulama tarafından kullanılıyor. Dokununca hızlı ayarlarda hangi uygulama olduğunu görürsün.",
            "Konum kullanımı için durum çubuğunda konum simgesi görünür (Android 12+ yaklaşık/kesin konum seçimi vardır).",
            "Hızlı ayarlarda ‘Kamera erişimi’ ve ‘Mikrofon erişimi’ düğmeleri tüm uygulamalar için donanım benzeri bir kapatma sağlar (cihazına göre).",
            "Kullanmadığın bir anda gösterge yanıyorsa Ayarlar → Gizlilik → Gizlilik panosu'ndan hangi uygulamanın eriştiğine bak.",
            "Eski Android sürümlerinde (11 ve öncesi) bu göstergeler yoktur; izin kontrolünü elle yapman gerekir.");

    public static final Guide TRACKING = new Guide("tracking", "Takip teknolojileri nedir?",
            "Takip; davranışlarını uygulamalar ve siteler arasında birleştirerek profilini çıkarmaya yarayan tekniklerin tümüdür.",
            "Reklam kimliği (Advertising ID): cihazını uygulamalar arasında tanıtan, sıfırlanabilen rastgele bir numaradır.",
            "SDK'lar: uygulamalara gömülü hazır kodlar (reklam, analitik, çökme raporu). Aynı SDK'yı kullanan birçok uygulamada veriler birleşebilir.",
            "Parmak izi (fingerprinting): ekran boyutu, dil, yüklü yazı tipi gibi bilgilerle çerez olmadan seni tanıma.",
            "Çerezler ve piksel izleyiciler: sitelerde ve e-postalarda seni tanıyan küçük kayıtlar ve görünmez görseller.",
            "Konum, Wi-Fi/Bluetooth tarama ve veri komisyoncuları: konum geçmişi satın alınabilir veya satılabilir.",
            "Savunma: reklam kimliğini sil/sıfırla, gereksiz izinleri kapat, izleyici engelleyen DNS veya uygulama kullan, açık kaynak alternatifleri tercih et.");

    public static final Guide AD_ID = new Guide("adid", "Reklam kimliği ve reklam takibi",
            "Android'de reklam kimliği ayarı cihaza ve sürüme göre değişir; Gizlilik Merkezi bu kimliği okuyamaz ve değiştiremez, yalnızca ayara yönlendirir.",
            "Ayarlar → Gizlilik → Reklamlar (veya Google → Reklamlar) bölümünü aç.",
            "‘Reklam kimliğini sil’ seçeneğini kullan: Android 12+ uygulamalara boş (sıfırlanmış) bir kimlik gönderir.",
            "Eski sürümlerde ‘Reklam kişiselleştirmeyi kapat’ seçeneği reklam kimliğini sıfırlar ve kişiselleştirmeyi durdurur.",
            "Bu, reklamların tamamen kalkacağı anlamına gelmez; yalnızca profilinin kimlikle eşleştirilmesini zorlaştırır.",
            "Ayrıca Google hesabında Etkinlik denetimleri ve Reklam kişiselleştirme ayarlarını gözden geçir.");

    public static final Guide PERSONAL_DATA = new Guide("personal", "Kişisel veri güvenliği rehberi",
            "Kişisel verin yalnızca bir kez sızdığında bile uzun süre kötüye kullanılabilir.",
            "Gerektiğinden fazla bilgi paylaşma: kimlik no, adres ve doğum tarihi gibi bilgileri yalnızca resmî ve gerekli yerlere ver.",
            "Fotoğrafların konum (EXIF) bilgisini paylaşmadan önce kaldır; birçok sosyal ağ bunu otomatik yapar ama hepsi yapmaz.",
            "Yedeklerini şifrele ve düzenli al; kayıp/çalıntı durumunda uzaktan silme (Cihazımı Bul) özelliğini aç.",
            "Kişisel belgelerin fotoğraflarını galeride/bulut yedeğinde tutuyorsan hesabında 2 adımlı doğrulamayı aç.",
            "Kullanmadığın hesapları sil; veri ihlallerini haveibeenpwned.com gibi hizmetlerde e-postanla kontrol edebilirsin.",
            "KVKK kapsamında verinin işlenmesine itiraz etme, silinmesini isteme ve bilgi talep etme haklarına sahipsin.");

    public static final Guide NOTIF_PRIVACY = new Guide("notif", "Bildirim gizliliği",
            "Kilit ekranındaki bildirimler mesaj içeriğini, doğrulama kodlarını ve kişi adlarını yanındaki herkese gösterebilir.",
            "Ayarlar → Bildirimler → Kilit ekranında → ‘Hassas içeriği gizle’ seçeneğini kullan.",
            "‘Bildirim erişimi’ verilen uygulamalar tüm bildirimlerini okuyabilir; listeyi düzenli kontrol et.",
            "Doğrulama kodu gelen bildirimleri başkalarına göstermemek için bankacılık ve mesaj uygulamalarında bildirim önizlemesini kapat.",
            "Kullanmadığın uygulamaların bildirimlerini kapat: hem dikkatini hem gizliliğini korur.");

    public static final Guide INTERNET_PRIVACY = new Guide("internet", "İnternet gizliliği bilgilendirmesi",
            "İnternet kullanırken kimlik ve konum bilgin birden çok katmanda ortaya çıkar: tarayıcı, uygulama, ağ ve hesap.",
            "https her zaman içeriği şifreler ama hangi siteye girdiğini (alan adını) bağlantı sağlayıcıdan gizlemez; Özel DNS ve VPN bunu kısmen azaltır.",
            "Tarayıcıda izleyici engelleyici, üçüncü taraf çerezlerini kapatma ve ‘Takip edilmeyi reddet’ ayarlarını kullan.",
            "Arama motoru, e-posta ve harita hizmetlerinde veri minimizasyonu yapan alternatifleri değerlendir.",
            "Uygulamalara ve sitelere ‘Google/Facebook ile giriş yap’ yerine e-posta+benzersiz parola ile kayıt olmak, hesaplar arası izlemeyi azaltır.",
            "Halka açık bilgisayarda oturum açtıysan çıkış yap ve tarayıcı verilerini sil.");

    public static final Guide QR = new Guide("qr", "QR kod güvenliği",
            "QR kodlar yalnızca bir bağlantı veya metin saklar; asıl risk kodun seni nereye götürdüğüdür.",
            "Sokakta, otoparkta ve restoranlarda üzerine yapıştırılmış sahte QR kodlara dikkat et (‘quishing’).",
            "Kodu okuttuktan sonra açılan adresi tam göster ve alan adını kontrol et; kısaltılmış bağlantılara temkinli yaklaş.",
            "QR kodla gelen ‘ödeme’, ‘giriş’ veya ‘uygulama yükle’ taleplerinde resmî uygulamayı kendin aç.",
            "Ödeme ve para transferi QR kodlarında alıcı adı ve tutarı onaylamadan işlem yapma.",
            "Aşağıdaki aracı, kodun içeriğini (metin olarak yapıştırarak) çevrimdışı kontrol etmek için kullanabilirsin. Bu uygulama kamerayı kullanmaz.");

    public static final Guide TRUSTED_SOURCES = new Guide("sources", "Güvenilir kaynaklar ve entegrasyon",
            "Takipçi analizi için aşağıdaki bağımsız, açık projeleri inceleyebilirsin. Bu uygulama internete bağlanmaz; bağlantılar tarayıcında açılır.",
            "Exodus Privacy (exodus-privacy.eu.org): uygulamalardaki takipçileri statik analizle raporlayan kâr amacı gütmeyen bir proje.",
            "TrackerControl (trackercontrol.org): açık kaynak, cihaz üzerinde yerel VPN ile uygulama ağ trafiğini izleyicilere karşı engelleyip raporlar.",
            "DuckDuckGo Uygulama İzleme Koruması: Android'de uygulamalardaki üçüncü taraf izleyicileri engeller.",
            "F-Droid (f-droid.org): açık kaynak uygulama mağazası; ‘Anti-Features’ etiketleriyle takip ve reklam içeren uygulamaları işaretler.",
            "Rethink DNS / Blokada / AdGuard DNS: DNS düzeyinde reklam ve izleyici engelleme seçenekleri.");

    public static final Guide LIMITS = new Guide("limits", "Bu uygulamanın sınırları",
            "Android güvenlik modeli, bir uygulamanın başka uygulamaların özel verilerine veya tüm ağ trafiğine erişmesine izin vermez.",
            "Başka uygulamaların kamera/mikrofon/konum kullanımını anlık veya geçmiş olarak okuyamayız; bunun için sistemin Gizlilik panosuna yönlendiriyoruz.",
            "Hangi uygulamanın ne kadar veri gönderdiğini ölçemeyiz. Bu uygulamanın kendisi internet izni istemez.",
            "Takipçi tespiti yalnızca manifest bileşenlerinde ve meta-verilerde görülen bilinen imzalara dayanır; bulunmaması takipçi olmadığını kanıtlamaz.",
            "‘Ölçülemedi’ yazan her durum gerçekten ölçülemeyen bir durumdur ve kesin sonuç gibi yorumlanmamalıdır.",
            "Özellikler Android sürümüne ve üretici arayüzüne göre değişebilir.");
}
