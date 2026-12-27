# Kebijakan Privasi — TurfLogic (`com.northfield.turflogic`)

**Tanggal Berlaku:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Kontak Dukungan:** `maanindersinghsidhu@gmail.com`  
**URL Kebijakan Online:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#turf-logic`

## 1. Arsitektur Offline-First & Bebas Iklan
TurfLogic dirancang untuk bekerja 100% secara offline untuk semua kalkulasi pupuk N-P-K inti, kalibrasi alat sebar, identifikasi botani rumput, pemeriksaan keamanan herbisida selektif, dan catatan musiman zona tunggal. Aplikasi ini **tidak berisi SDK iklan pihak ketiga** atau **pelacak analisis perilaku**.

## 2. Izin
TurfLogic meminta **nol izin运行时 yang sensitif** (tanpa lokasi, kontak, mikrofon, kamera, atau izin penyimpanan eksternal yang luas). Pemilihan foto untuk identifikasi gulma AI menggunakan Pemilih Foto Android tanpa izin.

## 3. Fitur Cloud Pro Opsional
- **Google Play Billing:** Langganan (`turflogic_pro_monthly`, `turflogic_pro_yearly`, `turflogic_pro_lifetime`) diproses secara eksklusif oleh Google Play. Northfield Software LTD tidak pernah menerima detail kartu pembayaran Anda.
- **Masuk Google Opsional & Sinkronisasi Cloud Firestore:** Hanya jika Anda secara eksplisit masuk dari Pengaturan, zona rumput, catatan aplikasi, catatan gulma, dan preferensi Anda disimpan di bawah catatan pengguna terisolasi penyewa di Google Cloud Firestore (`fleet-03-maani` / `turf-logic`).
- **Identifikasi Gulma AI Gemini 2.5 Flash Opsional (Pro):** Foto rumput yang dipilih ditransmisikan semata-mata ketika Anda memulai pemindaian AI saat online untuk mengidentifikasi ciri-ciri gulma/rumput melalui Firebase AI Logic dan tidak dijual atau digunakan untuk periklanan.

## 4. Ekspor & Penghapusan Data
Anda dapat mengekspor catatan aplikasi Anda kapan saja sebagai file CSV atau PDF yang disanitasi, menghapus catatan individu atau zona rumput di dalam aplikasi, atau meminta penghapusan akun cloud penuh dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
