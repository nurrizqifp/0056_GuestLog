# 0056_GuestLog

Aplikasi Android (Kotlin + Jetpack Compose + Material 3 + Navigation Compose + MVVM) untuk mengelola acara pernikahan, konfirmasi kehadiran tamu dengan kode konfirmasi, verifikasi bukti undangan, ucapan tamu, dan ekspor CSV ke penyimpanan lokal perangkat.

## Arsitektur & Struktur Paket (`com.rizqi.guestlog`)

Menggunakan pendekatan *layer-based* (Single Activity + Navigation Compose + MVVM + Repository Pattern + Manual DI):

- `apiservice/` — Definisi endpoint Retrofit (`GuestLogApiService`, `AuthApiService`), interceptor auth, retry `GET` (maks 2x), `TokenRefreshAuthenticator`, dan parser error JSON (`ApiErrorParser`).
- `modeldata/` — DTO `@Serializable`, `ApiResult`, `UserSession`, `InputValidators`, `RegionModels`, form state, dan mapper.
- `repositori/` — `ContainerApp` & `GuestLogApplication`, `TokenCrypto` (Android Keystore AES-GCM), `TokenDataStore` (Preferences DataStore terenkripsi), repository per domain, `AssetRegionRepository` (dataset wilayah offline di `assets/`), serta `AndroidLocalFileRepository` (MediaStore + FileProvider).
- `uicontroller/` & `uicontroller/route/` — Kontrak `NavDestination`, `GuestLogNavGraph` yang dipecah per peran (`Auth`, `Panitia`, `Mempelai`, `Guest`), dan `PrototypeBottomBar`.
- `view/` — Layar Jetpack Compose untuk Tamu, Panitia, dan Mempelai, komponen UI modular (`Prototype*`, dialog/bagian fitur), serta `Formatters`.
- `viewmodel/` — `StateFlow`-based ViewModels (termasuk `EventDetailViewModel`) dan `GuestLogViewModelProvider.Factory`.
- `ui/theme/` — Tema Material 3 (*Warm Ivory, Sage & Gold Accent*).

## Konfigurasi Base URL

- **Debug (`BuildConfig.BASE_URL`):** `http://10.0.2.2:3000/` (terhubung ke backend `0056_API_GuestLog` yang dijalankan lokal di `localhost:3000` untuk Android Emulator, cleartext hanya diizinkan pada `10.0.2.2` / `localhost` di `src/debug/res/xml/network_security_config.xml`).
- **Release (`BuildConfig.BASE_URL`):** HTTPS wajib (`network_security_config.xml` menolak cleartext).

## Status Fitur (F1 – F8)

| Fitur | Keterangan | Status |
|---|---|---|
| F1 | Splash cek sesi, Login Staf, Registrasi Mempelai, Refresh token otomatis & Logout | Selesai |
| F2 | Manajemen Acara Panitia (CRUDS + Arsip otomatis jika ada kehadiran) | Selesai |
| F3 | Kategori acara tetap (`Akad` & `Resepsi`) tanpa CRUD | Selesai |
| F4 | Manajemen Pengguna Mempelai Panitia (CRUDS + Aktivasi/Nonaktif) | Selesai |
| F5 | Mode Tamu: Daftar acara aktif, Kirim kehadiran + Photo/PDF Picker (≤ 2 MB), Cek/Ubah/Batal via kode 8 karakter | Selesai |
| F6 | Verifikasi Panitia: Antrian per acara, Input manual wajib catatan, Pratinjau bukti JPG/PNG & PDF, Verifikasi/Tolak | Selesai |
| F7 | Ucapan Tamu (CRUD via kode setelah TERVERIFIKASI) & Manajemen Ucapan Mempelai | Selesai |
| F8 | Daftar Kehadiran Mempelai, Unduh CSV via MediaStore ke `Download/GuestLog`, & Kelola Berkas Lokal | Selesai |

## 4. Progress Mingguan (Weekly Progress)

Linimasa pengembangan GuestLog ini direkonstruksi dari perubahan proyek yang sudah tersedia. Periode dan tanggal commit menggunakan zona waktu WIB.

### 📅 Minggu 1 (23–29 November 2026)

- **Konfigurasi Proyek** (`290f08a`, `457e4c9`). Penyiapan dependensi Gradle, konfigurasi jaringan Android, dan pengaturan proyek di Android Studio.
- **Tema dan Komponen Visual** (`e70c9be`, `8bd6779`). Penerapan tema Material 3, teks antarmuka, dan dimensi layout.
- **Aset Pernikahan** (`8bd6779`). Penambahan ikon navigasi dan ilustrasi pernikahan.

### 📅 Minggu 2 (30 November–6 Desember 2026)

- **Kontrak API dan Autentikasi** (`01b3793`, `a1ada01`). Penambahan model respons, parser galat, model sesi, dan endpoint autentikasi.
- **Penyimpanan dan Pembaruan Sesi** (`2406c10`, `be599c2`). Penyimpanan token menggunakan Android Keystore dan DataStore, penambahan header autentikasi, refresh token, dan retry GET.
- **Repository Autentikasi** (`be599c2`). Implementasi akses sesi staf melalui repository.

### 📅 Minggu 3 (7–13 Desember 2026)

- **Model Data GuestLog** (`bf461e9`, `24983b8`, `2f82c9a`). Pemodelan acara, kategori, pengguna, kehadiran, dan ucapan.
- **Endpoint Operasional** (`6b7388b`). Definisi endpoint Retrofit untuk fitur GuestLog.
- **Repository Pengelolaan Panitia** (`6b7388b`). Implementasi repository acara, kategori, dan pengguna.

### 📅 Minggu 4 (14–20 Desember 2026)

- **Kehadiran, Ucapan, dan Berkas Lokal** (`998de82`, `e020ac9`). Penambahan repository kehadiran dan ucapan serta penyimpanan dan berbagi berkas lokal.
- **Integrasi Aplikasi dan Komponen Compose** (`6d1513f`, `6491715`). Penyambungan dependency container ke manifest serta penambahan komponen Compose dan formatter.
- **Layar Autentikasi** (`6491715`). Penambahan splash, pemilihan mode, login staf, dan registrasi mempelai.

### 📅 Minggu 5 (21–27 Desember 2026)

- **Beranda Panitia dan Pengelolaan Acara** (`afce691`, `c63d660`). Penambahan beranda, panduan, daftar acara, detail acara, dan formulir acara.
- **Kategori dan Akun Mempelai** (`3619e94`, `7ccdb66`). Penambahan layar dan ViewModel untuk pengelolaan kategori dan akun mempelai.
- **Akses Awal Tamu** (`7ccdb66`). Penambahan daftar acara aktif dan pencarian kode konfirmasi.

### 📅 Minggu 6 (28–30 Desember 2026)

- **Kehadiran Tamu dan Verifikasi Panitia** (`4954f11`, `6fc0cdf`). Penambahan formulir kehadiran dan ucapan serta antrean dan detail verifikasi.
- **Pengelolaan oleh Mempelai** (`db8a9fd`). Penambahan layar kehadiran dan ucapan, ekspor CSV, serta pengelolaan berkas lokal.
- **Integrasi Navigasi** (`8edd6ea`). Penyambungan alur tamu, panitia, dan mempelai ke navigasi utama.
- **Validasi Input dan Koneksi Lokal** (`6c70110`, `e61c776`). Penyesuaian `targetSdk` 36 untuk koneksi API lokal emulator, penambahan `InputValidators`, normalisasi spasi, serta pemeriksaan ukuran dan magic bytes unggahan.
- **Modularisasi Komponen dan Layar** (`8b6d35b`, `312194f`). Pemecahan `CommonComponents` ke modul `Prototype*`, penambahan helper DRY, pemisahan dialog dan bagian formulir, serta pembaruan salin kode ke `LocalClipboard`.
- **Penyempurnaan MVVM dan Navigasi** (`03ab2d6`, `b4dc560`). Ekstraksi `EventDetailViewModel`, penghapusan muat awal ganda, pemecahan `GuestLogNavGraph` per peran, serta sentralisasi dialog logout melalui `AuthViewModel`.
- **Filter Akun Mempelai dan Kategori Tetap** (`588f8a8`). Penambahan tab filter `Semua` (default aktif) pada layar Akun Mempelai, penghapusan layar/CRUD kategori, serta penguncian pilihan kategori acara ke `Akad` atau `Resepsi`.
- **Pemilih Alamat Wilayah Indonesia Offline** (`85efc28`). Penambahan aset wilayah resmi offline (`38` Provinsi, `514` Kab/Kota, `7.285` Kecamatan, `83.762` Kelurahan/Desa), dialog 4 tab `AddressRegionPickerDialog`, input manual `Lokasi` di bawah `Alamat`, serta validasi format terstruktur yang selaras dengan API.

**Total 41 commit lokal** di atas 3 commit awal proyek (total 44 commit di repositori).
