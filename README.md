# Gizlilik Merkezi

Android için **ücretsiz, reklamsız, açık kaynaklı (MIT)** gizlilik ve güvenlik kontrol merkezi. Veri toplamaz,
`INTERNET` izni istemez, tamamen çevrimdışı çalışır. Arayüz Türkçedir; açık/koyu tema vardır.

## Ekran görüntüleri
<p>
<img src="docs/screenshots/ana-ekran.png" width="200" alt="Ana ekran">
<img src="docs/screenshots/izin-yoneticisi.png" width="200" alt="İzin yöneticisi">
<img src="docs/screenshots/gizlilik-panosu.png" width="200" alt="Gizlilik panosu">
<img src="docs/screenshots/ag-gizliligi.png" width="200" alt="Ağ gizliliği">
</p>

## İndirme
APK dosyasını [Sürümler](../../releases/latest) sayfasından indirebilirsin.

## Özellikler (özellik kataloğu 1–13)
| # | Bölüm | Uygulamada |
|---|-------|-----------|
| 1 | Uygulama izinleri | İzin yöneticisi: 12 izin grubu, uygulama bazında izin listesi, Android ayarlarına yönlendirme |
| 2 | Gizlilik panosu | Kamera/mikrofon/konum yetkili uygulamalar, son kullanılan uygulamalar (isteğe bağlı kullanım erişimi), izin değişiklik geçmişi, sistem panosu kısayolu |
| 3 | Uygulama analizi | Tüm uygulamalar, ad/paket/sürüm, sistem ayrımı, arama/sıralama, açıklanabilir risk puanı, beklenmedik izin açıklamaları |
| 4 | Reklam ve takipçi | Reklam kimliği ayarına yönlendirme, ~70 SDK imzasıyla yerel takipçi taraması, açıklamalar, Exodus Privacy vb. kaynaklar |
| 5 | Ağ gizliliği | Wi-Fi bilgisi/güvenliği, VPN, Özel DNS, proxy, kullanıcı sertifikaları, kontrol listesi, rehberler |
| 6 | Telefon güvenliği | Ekran kilidi, şifreleme, güvenlik yaması, Play Protect, bilinmeyen kaynak, özel erişimler, kontrol listesi, rehber |
| 7 | Kişisel veri | Pano temizleme, fotoğraf/dosya/kişi erişimi, bildirim gizliliği, ekran paylaşımı rehberi |
| 8 | Uyarılar | Yeni uygulamalar, izin değişiklikleri, riskli birleşimler, gösterge açıklamaları |
| 9 | Raporlar | 4 rapor; PDF / Markdown / HTML / metin paylaşımı; puan geçmişi; haftalık özet |
| 10 | Eğitim | 6 ders + mini sınavlar |
| 11 | Araçlar | Parola üretici, parola gücü, dosya SHA-256, QR/bağlantı kontrolü, VPN-DNS rehberi, kontrol listesi |
| 12 | Ayarlar | Tema, bildirim tercihleri, dışa aktarma/silme, gizlilik politikası, lisans |
| 13 | Dürüstlük | Ölçülemeyen durumlar “Ölçülemedi” olarak gösterilir; sınırlar ekranı |

## Derleme (Gradle gerekmez)
```bash
sudo apt install openjdk-21-jdk aapt apksigner zipalign dalvik-exchange libandroid-23-java android-sdk-platform-23
./build.sh                 # build/GizlilikMerkezi.apk (imzalı)
./tools/run-tests.sh       # çekirdek mantık birim testleri (JVM)
```
`release.keystore` yoksa otomatik üretilir (depoya EKLEME). Kendi anahtarın için `KEYSTORE`, `KS_PASS`, `KEY_ALIAS` ortam
değişkenlerini kullan. Android Studio için `build.gradle` dosyaları da vardır (bu ortamda denenmedi).

## Mimari
`core/` Android'den bağımsız saf Java (test edilir). Üst katman: `Scanner` (PackageManager), `SystemChecks`
(güvenlik/ağ), `Screens*` (programatik arayüz), `Store` (yerel saklama), `WeeklyJob` (haftalık yerel kontrol).
Hiçbir harici kütüphane yoktur.

## Sınırlar
Android, başka uygulamaların erişim geçmişini veya ağ trafiğini okumaya izin vermez; bu konularda sistem ayarlarına
yönlendirilir. Takipçi taraması yalnızca manifestte iz bırakan bilinen SDK'ları bulur.
