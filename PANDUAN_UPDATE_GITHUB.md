# Pembaruan Aplikasi lewat GitHub

Cara kerja: Anda membuat **tag versi** (mis. `v1.1`) di GitHub → **GitHub Actions** membangun APK bertanda tangan
dan menerbitkannya sebagai **Release** → aplikasi di HP pengguna mengecek Release terbaru saat dibuka
(atau lewat tombol *Cek pembaruan* di beranda) → pengguna menekan **Unduh & Pasang**.

> Pembaruan sepenuhnya diam-diam (tanpa konfirmasi) tidak mungkin di luar Play Store. Android selalu meminta
> pengguna menekan Pasang. Izin "pasang aplikasi dari sumber ini" juga diminta satu kali.

## A. Persiapan satu kali

### 1. Isi username dan nama repository di kode
Buka `app/src/main/java/com/example/disctest/update/Updater.kt`, lalu ubah:
```kotlin
const val GITHUB_OWNER = "USERNAME_GITHUB_ANDA"
const val GITHUB_REPO = "disctest"
```
Repository di GitHub harus **Public** (agar APK dapat diunduh tanpa login).

### 2. Buat kunci penandatanganan (keystore) — SIMPAN BAIK-BAIK
Pembaruan hanya dapat menimpa aplikasi lama jika APK ditandatangani dengan kunci yang **sama**. Jika kunci hilang,
pengguna harus menghapus aplikasi lalu memasang ulang. **Jangan pernah mengunggah file kunci ke GitHub.**

Buka *PowerShell* (Windows) lalu jalankan (satu baris):
```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore "$HOME\disctest-release.jks" -alias disctest -keyalg RSA -keysize 2048 -validity 10000
```
Isi kata sandi dan data diri saat diminta, lalu **catat kata sandinya** dan salin file `disctest-release.jks` ke tempat aman (cadangan).

Ubah file kunci menjadi teks base64 dan salin ke clipboard:
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$HOME\disctest-release.jks")) | Set-Clipboard
```

### 3. Buat repository dan simpan rahasia (Secrets)
1. Di github.com: **New repository** → nama `disctest` → **Public** → jangan centang README → *Create*.
2. Di repository itu: **Settings → Secrets and variables → Actions → New repository secret**. Buat empat secret:

| Nama | Isi |
|---|---|
| `KEYSTORE_BASE64` | tempel isi clipboard dari langkah 2 |
| `KEYSTORE_PASSWORD` | kata sandi keystore |
| `KEY_ALIAS` | `disctest` |
| `KEY_PASSWORD` | kata sandi kunci (sama dengan keystore bila tidak dibedakan) |

### 4. Unggah proyek ke GitHub
Di folder `DiscTest` (yang berisi `settings.gradle.kts`), buka **Terminal** Android Studio:
```
git init
git add .
git commit -m "Versi pertama"
git branch -M main
git remote add origin https://github.com/USERNAME_GITHUB_ANDA/disctest.git
git push -u origin main
```
(Jika Git belum terpasang, Android Studio akan menawarkan mengunduhnya. Saat `git push`, masuk ke GitHub lewat jendela browser.)

## B. Menerbitkan versi (tiap kali ada pembaruan)
1. Ubah kode, lalu:
```
git add .
git commit -m "Perbaikan ..."
git push
git tag v1.1
git push origin v1.1
```
2. Buka tab **Actions** di GitHub; tunggu ±5–10 menit sampai hijau. Hasilnya muncul di **Releases** sebagai `DiscTest-v1.1.apk`.
3. Pengguna yang membuka aplikasi akan melihat dialog **Pembaruan tersedia**.

Nomor versi di aplikasi otomatis diambil dari nama tag (`v1.1` → versi 1.1). Gunakan nomor yang selalu naik (v1.0, v1.1, v1.2, v2.0 …).

## C. Pemasangan pertama
APK dari Android Studio (Run) ditandatangani kunci *debug* yang berbeda, sehingga **tidak bisa ditimpa** oleh APK dari GitHub.
Untuk pemasangan pertama:
1. Terbitkan Release pertama dengan tag `v1.0`.
2. **Hapus** aplikasi lama dari HP/emulator.
3. Unduh `DiscTest-v1.0.apk` dari halaman Release dan pasang.
4. Mulai dari sini, semua pembaruan (v1.1, v1.2 …) dapat dipasang langsung dari dalam aplikasi.

Bagikan ke pengguna tautan halaman Release terbaru: `https://github.com/USERNAME_GITHUB_ANDA/disctest/releases/latest`
