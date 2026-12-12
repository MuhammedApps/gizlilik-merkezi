# Gizlilik Politikası

Gizlilik Merkezi **hiçbir kişisel veri toplamaz**, sunucuya veri göndermez, hesap gerektirmez, reklam içermez ve
üçüncü taraf analiz/takip kütüphanesi kullanmaz. Uygulama `INTERNET` iznini istemez; teknik olarak internete bağlanamaz.

Yerel olarak işlenenler (yalnızca cihazda): yüklü uygulamaların adı/paket adı/sürümü/izinleri/bileşen adları, telefonun
güvenlik ve ağ ayarları, Wi-Fi bağlantı bilgisi. Ayarlar, kontrol listesi, sınav sonuçları ve geçmiş kayıtları uygulamanın
özel depolamasında tutulur; uygulama içinden dışa aktarılabilir veya silinebilir.

İzinler: `QUERY_ALL_PACKAGES` (uygulama listesi), `ACCESS_NETWORK_STATE`/`ACCESS_WIFI_STATE` (VPN/DNS/Wi-Fi durumu),
`ACCESS_FINE_LOCATION` (isteğe bağlı; Android, Wi-Fi adı/güvenlik türü için ister, konum okunmaz), `POST_NOTIFICATIONS`
(isteğe bağlı haftalık özet), `RECEIVE_BOOT_COMPLETED` (haftalık kontrol), `PACKAGE_USAGE_STATS` (isteğe bağlı, sistem
ayarından; son kullanılan uygulamalar).
