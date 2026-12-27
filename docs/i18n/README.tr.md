# TurfLogic — Yabani Ot Tanımlayıcı, N-P-K Gübre Kadranı ve Çim Almanağı

**TurfLogic** (`com.northfield.turflogic`), tam olarak N-P-K gübre serpme oranlarını hesaplamak, yıllık azot bütçelerini takip etmek, `55°F` / `70°F` çim çıkış öncesi (pre-emergent) pencerelerini zamanlamak ve serin/sıcak iklim çimlerinde seçici herbisit güvenliğini kontrol etmek için Jetpack Compose ve Material 3 ile oluşturulmuş, tamamen çevrimdışı çalışan bir Android agronomi iş istasyonudur.

## Temel Özellikler
- **Etkileşimli N-P-K Torba Oranı ve Serpme Makinesi Kalibrasyon Kadranı**: Kesin ürün ağırlığını (`lbs / 1,000 sq ft` ve `kg / 100 m²`), torba sayısını, serpme makinesi ayarlarını (Scotts, Echo, Lesco, EarthWay) ve canlı yıllık azot bütçesi üst sınırlarını hesaplayan özel Compose `Canvas` döner kadranı.
- **55°F / 70°F Toprak Sıcaklığı Almanağı ve 12 Aylık Takvim**: Çeşit uyumlu biçme yüksekliği bantları, ilkbahar crabgrass (tavşan otu) çıkış öncesi uyarıları (`55°F`), sonbahar Poa annua tetikleyicileri (`70°F`), `85°F+` herbisit uçuculuk kilitleri ve temizlenmiş CSV dışa aktarımı.
- **Botanik Çim Anahtarı ve Yabani Ot Herbisit Güvenlik Matrisi**: Bermuda, Zoysia, St. Augustine, Tall Fescue, Kentucky Bluegrass ve Perennial Ryegrass çimlerini ligül, aurikül, vernasyon ve büyüme alışkanlığına göre filtreleyin; ayrıca seçici herbisit güvenlik rozetleri.
- **Yerel Android Süper Güçleri**: Jetpack Glance Ana Ekran Mevsimsel Çim Penceresi Widget'ı ve 'Quick NPK Calc' Uygulama Kısayolu.
- **TurfLogic Pro (Google Play Billing v8)**: İzin gerektirmeyen Android Fotoğraf Seçici ile Gemini 2.5 Flash çok modlu yabani ot ve çim fotoğraflı tanımlama, sınırsız çoklu bölge takibi, markalı HOA PDF besin raporları ve isteğe bağlı Google ile Oturum Açma ve Cloud Firestore senkronizasyonu.

## Gizlilik ve Mimari
- **Sıfır Reklam · Sıfır Zorunlu Kayıt · Sıfır Hassas İzin**
- Tüm temel hesaplayıcılar, botanik anahtarlar, herbisit güvenlik kuralları ve uygulama günlükleri %100 çevrimdışı çalışır.

## Kaynak Koddan Derleme
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Geliştiren: **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
