# GuestLog

Aplikasi Android untuk mengelola daftar tamu undangan, konfirmasi kehadiran, dan buku ucapan pada acara pernikahan.

## Deskripsi

GuestLog membantu pasangan mempelai dan panitia penerima tamu mengelola undangan pernikahan secara digital. Mempelai dapat mengatur detail acara dan daftar tamu, tamu dapat mengonfirmasi kehadiran serta menulis ucapan doa, dan panitia dapat mencatat pengambilan suvenir di hari H. Rekap kehadiran dan bukti undangan dapat diunduh sebagai file di perangkat.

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
