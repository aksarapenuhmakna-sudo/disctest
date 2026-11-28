# Tes Kepribadian D.I.S.C — Aplikasi Android (Offline)

Aplikasi Android (Kotlin + Jetpack Compose) yang dibuat dari file `SOAL & Lembar Jawaban DISC.pdf`
dan `APLIKASI SKORING DISC.xlsx`. Seluruh proses (soal, skoring, grafik, PDF) berjalan di perangkat —
**tanpa internet** (internet hanya dipakai bila Anda menekan/membiarkan pengecekan pembaruan).

## Cara menjalankan / membuat APK
1. Install **Android Studio** (Koala / Ladybug atau lebih baru). JDK 17 sudah ikut terpasang.
2. `File > Open` → pilih folder `DiscTest` ini, tunggu *Gradle Sync* selesai (butuh internet **sekali** untuk mengunduh dependensi).
3. Colokkan HP (USB debugging aktif) atau buat emulator, lalu tekan **Run ▶**.
4. Untuk file APK: `Build > Build Bundle(s) / APK(s) > Build APK(s)`, atau di terminal:
   `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`

Syarat perangkat: Android 10 (API 29) ke atas.

## Alur aplikasi
Beranda → Data Diri (Nama, Usia, Jenis Kelamin, Tanggal Tes + petunjuk) → 24 soal (tiap soal: 1 pilihan **P** = paling
menggambarkan, 1 pilihan **K** = paling tidak menggambarkan) → Hasil (3 grafik, rekap skor, deskripsi, profesi, profil huruf dominan)
→ **Unduh PDF** (tersimpan di folder *Download*), buka, atau bagikan.

## Logo, WhatsApp, dan QRIS
* Logo aplikasi (ikon peluncur, beranda, dan header PDF) memakai gambar logo DISC: `res/drawable-nodpi/logo_disc.png` dan `ic_launcher_fg.png`.
* Tombol **WhatsApp** (beranda dan halaman hasil) membuka `https://wa.me/62817301113` di aplikasi WhatsApp. Nomor ada di `ui/Support.kt` (`WHATSAPP_NUMBER`).
* Tombol **cangkir merah (Traktir Kopi)** menampilkan gambar QRIS dalam dialog: `res/drawable-nodpi/qris.png`. Ganti file itu untuk memperbarui QRIS.

## Pembaruan otomatis
Lihat **PANDUAN_UPDATE_GITHUB.md** (GitHub Actions + Releases + pengecekan di dalam aplikasi). Aplikasi memakai izin INTERNET hanya untuk mengecek/mengunduh pembaruan; fitur tes tetap offline.

## Struktur kode
| Berkas | Isi |
|---|---|
| `data/DiscData.kt` | Soal, peta P/K → huruf, tabel Sheet3, 40 pola, deskripsi (di-generate dari file Excel) |
| `data/DiscEngine.kt` | Mesin skoring murni Kotlin (terjemahan rumus Excel) |
| `ui/Screens.kt`, `ui/ResultScreen.kt`, `ui/Chart.kt`, `ui/Theme.kt`, `ui/Support.kt` | Tampilan (tema gelap navy–cyan–indigo) |
| `pdf/PdfReport.kt`, `pdf/PdfExporter.kt` | Pembuat PDF (A4, banyak halaman) dan penyimpanan/berbagi |
| `app/src/test/.../DiscEngineTest.kt` | Uji unit: contoh "John" pada Excel harus menghasilkan nilai yang sama |

Jalankan uji dengan `./gradlew test`.

## Catatan skoring
* Hasil identik dengan Excel (Grafik 1 = jumlah P, Grafik 2 = jumlah K, Grafik 3 = P − K → tabel Sheet3 → 40 pola → sheet Def).
* Beberapa rumus pola di Excel berbentuk berantai, mis. `BC7>=BB7>=BE7`. Excel menghitungnya sebagai `(BC7>=BB7)>=BE7` yang
  selalu TRUE, sehingga hanya perbandingan pertama yang berlaku. Aplikasi meniru perilaku ini agar hasilnya sama persis dengan Excel.
* Jika tidak ada pola yang cocok (Excel menampilkan `#N/A`, misalnya semua titik ≤ 0), aplikasi memakai tipe tunggal dari titik tertinggi.
* Satu pernyataan tidak dapat dipilih sebagai P sekaligus K pada nomor yang sama.
