# TurfLogic — Pengenal Gulma, Dial Pupuk N-P-K, & Almanak Rumput

**TurfLogic** (`com.northfield.turflogic`) adalah stasiun kerja agronomi Android offline-first yang dibangun dengan Jetpack Compose dan Material 3 untuk menghitung takaran sebar pupuk N-P-K secara presisi, melacak anggaran nitrogen tahunan, menentukan waktu jendela pre-emergent `55°F` / `70°F`, serta memeriksa keamanan herbisida selektif pada rumput musim dingin dan musim panas.

## Fitur Utama
- **Dial Interaktif Rasio Kantong N-P-K & Kalibrasi Alat Sebar**: Dial putar kustom Compose `Canvas` yang menghitung berat produk persis (`lbs / 1,000 sq ft` & `kg / 100 m²`), jumlah kantong, pengaturan alat sebar (Scotts, Echo, Lesco, EarthWay), dan batas anggaran nitrogen tahunan langsung.
- **Almanak Suhu Tanah 55°F / 70°F & Kalender 12 Bulan**: Ketinggian pemotongan yang disesuaikan dengan kultivar, peringatan pre-emergent crabgrass musim semi (`55°F`), pemicu Poa annua musim gugur (`70°F`), penguncian volatilitas herbisida `85°F+`, dan ekspor CSV yang disanitasi.
- **Kunci Botani Rumput & Matriks Keamanan Herbisida Gulma**: Saring Bermuda, Zoysia, St. Augustine, Tall Fescue, Kentucky Bluegrass, dan Perennial Ryegrass berdasarkan ligula, aurikel, vernasi, dan kebiasaan tumbuh, serta lencana keamanan herbisida selektif.
- **Kekuatan Super Asli Android**: Widget Layar Beranda Jendela Rumput Musim Jetpack Glance & Pintasan Aplikasi 'Quick NPK Calc'.
- **TurfLogic Pro (Google Play Billing v8)**: Identifikasi foto gulma & rumput multimodal Gemini 2.5 Flash melalui Pemilih Foto Android tanpa izin, pelacakan multi-zona tak terbatas, laporan nutrisi PDF HOA bermerek, serta Masuk Google opsional & sinkronisasi Cloud Firestore.

## Privasi & Arsitektur
- **Tanpa Iklan · Tanpa Pendaftaran Wajib · Tanpa Izin Sensitif**
- Semua kalkulator inti, kunci botani, aturan keamanan herbisida, dan catatan aplikasi berjalan 100% secara offline.

## Membangun dari Sumber
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Dikembangkan oleh **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
