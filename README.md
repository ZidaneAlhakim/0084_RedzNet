# Redz Net — Aplikasi Reservasi iCafe (Android)

Aplikasi mobile reservasi unit layanan internet café (**iCafe**) berbasis **Kotlin** dan **Jetpack Compose** dengan arsitektur **MVVM**, terhubung ke **REST API Supabase (PostgreSQL)** menggunakan autentikasi **JWT** (*Access Token* & *Refresh Token*), serta mengelola penyimpanan dan pembacaan bukti reservasi secara lokal menggunakan **Android File Storage** (tanpa Room Database).

---

## Identitas & Repositori
- **Pengembang:** M. Zidane Al Hakim S. (`20240140084` — Kelas B)
- **Repositori Mobile (Public):** `0084_RedzNet`
- **Repositori Backend / SQL (Public):** `0084_API_RedzNet`
- **Dokumen Spesifikasi:** `SRS-REDZNET-v0.2`

---

## Tech Stack & Batasan Teknis
- **Bahasa & UI:** Kotlin 2.2.10, Jetpack Compose (Compose BOM `2026.02.01`), Navigation Compose `2.8.8`
- **SDK Target:** `minSdk = 24` (Android 7.0) — `targetSdk = 35` (Android 15), Java 11
- **Arsitektur:** MVVM (`data`, `model`, `network`, `ui`, `utils`, `viewmodel`)
- **Jaringan & Backend:** Retrofit `2.11.0`, OkHttp `4.12.0`, REST API Supabase / PostgreSQL (tanpa Room DB)
- **Autentikasi & Keamanan:** JWT (*Access Token* & *Refresh Token*) dengan `SharedPreferences` privat (`TokenManager`) dan *Role-Based Access Control* (`admin` / `user`)
- **Penyimpanan File Lokal:** Android File Storage (`redznet_files/receipts`, `exports`, `temp`)
- **Aturan Pembayaran:** Tidak menggunakan *payment gateway* in-app; seluruh pembayaran dilakukan secara langsung (**on-site**) di kasir iCafe berdasarkan rincian/bukti reservasi.

---

## Hak Akses Pengguna
- **Admin (`role = "admin"`):**
  - Mengelola CRUDS penuh data pengguna (`users`), unit PC (`stations`), dan paket layanan (`pakets`).
  - Meninjau seluruh reservasi (`bookings`), memverifikasi/mengubah status (`"pending"`, `"confirmed"`, `"cancelled"`), serta mengelola bukti lokal.
- **User (`role = "user"`):**
  - Registrasi, login, refresh token otomatis, dan logout.
  - Membaca dan memperbarui profil miliknya sendiri (`users`), serta melihat/mencari katalog `stations` dan `pakets`.
  - Membuat reservasi (`bookings`) dengan status awal `"pending"`, mengubah/membatalkan reservasi miliknya **hanya selama status masih `"pending"`** (bersifat *read-only* setelah dikonfirmasi/dibatalkan), serta mengelola file bukti reservasi lokal (`redznet_files`).

---

## Entitas Utama & Fitur CRUDS (SRS v0.2)
Aplikasi menerapkan 5 modul dengan operasi **CRUDS** (*Create, Read, Update, Delete, Search*) yang terhubung pada 4 entitas basis data serta penyimpanan file lokal:
1. **`users`** — Manajemen akun & profil pengguna (`id`, `nama`, `email`, `role`, `created_at`). Pencarian seluruh pengguna dibatasi khusus peran `admin`.
2. **`stations`** — Manajemen unit PC iCafe (`id`, `nomor_pc`, `kategori`, `tarif_per_hour`, `status`, `spesifikasi`).
3. **`pakets`** — Manajemen paket layanan & durasi (`id`, `nama_paket`, `durasi_jam`, `harga`, `deskripsi`).
4. **`bookings`** — Transaksi reservasi yang menghubungkan `users`, `stations`, dan `pakets` (`id`, `user_id`, `station_id`, `paket_id`, `jadwal_waktu`, `durasi_jam`, `total_biaya`, `status_booking`, `bukti_reservasi_path`) dengan validasi anti-bentrok jadwal (*time-slot overlap*) dan penguncian status `"pending"`.
5. **Android File Storage (`redznet_files`)** — Pengelolaan berkas struk/bukti reservasi lokal (`file_name`, `relative_path`, `directory_type`, `file_size`, `last_modified`) tanpa Room Database.

---

## Struktur Paket MVVM (`com.example.redznet`)
- `data` — `RedzNetRepository`, `Resource`, `session/TokenManager`, dan `local/LocalFileRepository`.
- `model` — Model data entitas (`User`, `Station`, `Paket`, `Booking`, `LocalReceiptFile`).
- `network` — `ApiConfig`, `ApiClient`, `AuthInterceptor`, `AuthModels`, dan `ApiService`.
- `ui` — `navigation` (`ScreenRoute`, `RedzNetNavGraph`), `theme`, `components` reusable, dan layar UI Compose (`screens`).
- `utils` — `Constants` dan `ValidationUtils` (validasi form & bentrok jadwal).
- `viewmodel` — `RedzNetViewModelFactory`, `RedzNetUiState`, dan 6 pengelola state MVVM (`Auth`, `User`, `Station`, `Paket`, `Booking`, `LocalFile`).

---

## Status Pengembangan Modul
| Modul / Lapisan | Status | Keterangan |
| :--- | :---: | :--- |
| Dokumen SRS & Diagram UML/ERD (`v0.2`) | Selesai | Use Case, ERD, 2 Activity Diagram, dan Data Dictionary 30 atribut |
| Struktur MVVM, Konstanta, & Validasi (`utils`) | Selesai | `Constants.kt` & `ValidationUtils.kt` (validasi form & *time-slot overlap*) |
| Model Entitas (`model`) | Selesai | `User`, `Station`, `Paket`, `Booking`, dan `LocalReceiptFile` |
| Lapisan Jaringan & JWT (`network` & `TokenManager`) | Selesai | Retrofit, OkHttp, `AuthInterceptor`, Refresh Token DTO, & `BuildConfig` |
| Repository REST API & Aturan Bisnis (`RedzNetRepository`) | Selesai | CRUDS API, pengecekan bentrok jadwal, kunci `"pending"`, & pembatasan peran |
| Penyimpanan File Lokal (`data/local/LocalFileRepository.kt`) | Selesai | CRUDS berkas struk lokal pada `redznet_files` tanpa Room DB |
| Lapisan ViewModel & Factory (`viewmodel`) | Selesai | `RedzNetViewModelFactory` + 6 kelas ViewModel lengkap |
| Layar Auth, Dashboard, & Profil (`ui/screens` Tahap 1) | Selesai | `LoginScreen`, `RegisterScreen`, `HomeUserScreen` & `HomeAdminScreen` (redesain), `ProfileScreen` |
| Layar CRUDS Entitas & Penyambungan Navigasi Akhir | Selesai | `Stations`, `Pakets`, `Bookings` (*DateTimePicker*), `Users`, `LocalFiles`, & `RedzNetNavGraph` |

---

## Progress Mingguan (Riwayat Commit)
- **Minggu 1 (Fondasi Proyek & Struktur Awal):**
  - `a3d5bd0` — Inisialisasi proyek Jetpack Compose Redz Net.
  - `be5475a` — Pembuatan struktur paket MVVM dan konstanta dasar.
- **Minggu 2 (Navigasi, Model Entitas, & Konfigurasi Jaringan):**
  - `e79da6c` — Definisi rute navigasi (`ScreenRoute.kt`).
  - `a54e33d` — Grafik navigasi awal (`RedzNetNavGraph.kt`) dan entri `MainActivity.kt`.
  - `1ac6344` — Kerangka model data awal (`EntityModels.kt`).
  - `9add6ce` — Kerangka awal `RedzNetRepository.kt`.
  - `59acc36` — Konfigurasi jaringan awal (`ApiConfig.kt`, `ApiClient.kt`, `AuthInterceptor.kt`).
  - `99e8fd1` — Implementasi `TokenManager.kt` untuk menyimpan, membaca, dan menghapus Access Token, Refresh Token, serta sesi/peran.
- **Minggu 3 (Sinkronisasi Skema API, Refresh Token, & Repository CRUDS):**
  - `93e97bf` — Penyempurnaan alur Refresh Token dan kelengkapan field entitas (`User`, `Station`, `Paket`, `Booking`) sesuai SRS dan skema API.
  - `60959e9` — Penambahan DTO `AuthModels` dan endpoint Retrofit pada `ApiService`.
  - `c19dd8a` — Penambahan sealed class `Resource` untuk state respons UI.
  - `81e3df6` — Implementasi `RedzNetRepository` dengan penanganan jaringan CRUDS yang aman.
- **Minggu 4 (Android File Storage, Aturan Bisnis SRS, ViewModel, & Layar Auth/Dashboard):**
  - `24fec6e` — Implementasi `LocalFileRepository` untuk CRUDS file bukti reservasi lokal pada Android File Storage.
  - `1a1c767` — Penambahan model `LocalReceiptFile` sesuai Data Dictionary SRS.
  - `69e0566` — Penambahan validasi format jadwal dan pengecekan bentrok waktu (*time-slot overlap*) pada `ValidationUtils`.
  - `74cfc2b` — Penerapan aturan bisnis SRS pada `RedzNetRepository` (cek bentrok jadwal, kunci status `"pending"`, dan pembatasan akses peran).
  - `9cc42ad` — Implementasi `RedzNetViewModelFactory`, `AuthViewModel`, dan `UserViewModel`.
  - `f7453d5` — Implementasi `StationViewModel`, `PaketViewModel`, `BookingViewModel`, dan `LocalFileViewModel`.
  - `39b0de6` — Implementasi layar `LoginScreen` dan `RegisterScreen` beserta validasi input.
  - `3461adc` — Implementasi layar `HomeUserScreen`, `HomeAdminScreen`, dan `ProfileScreen`.
- **Minggu 5 (Layar CRUDS Lengkap, Integrasi Navigasi, & Perbaikan Akhir):**
  - `d41604d3` — Implementasi `StationsScreen` dengan fitur CRUDS dan filter status.
  - `64bc1d64` — Implementasi `PaketsScreen` dengan fitur CRUDS dan pencarian.
  - `3bf09bdb` — Implementasi `BookingsScreen` dengan pengecekan bentrok jadwal dan penguncian status `"pending"`.
  - `2866be01` — Implementasi `UsersScreen` untuk manajemen CRUDS pengguna khusus peran `admin`.
  - `1f5cf9ee` — Implementasi `LocalFilesScreen` untuk CRUDS bukti reservasi lokal berbasis Android File Storage.
  - `d65ef30d` — Penyambungan seluruh layar dan ViewModel pada `RedzNetNavGraph`.
  - `29594eff` — Konfigurasi `BASE_URL` dan `apikey` Supabase melalui `BuildConfig`.
  - `f304739c` — Penggantian pesan error teknis HTTP menjadi teks yang ramah pengguna.
  - `d3ad470f` — Penambahan *trailing slash* pada `BASE_URL` dan penyesuaian konfigurasi `BuildConfig`.
  - `d5968430` — Sinkronisasi peran pengguna (`admin`/`user`) dari tabel `public.users` dan penyempurnaan penanganan error autentikasi.
  - `21a29c54` — Perbaikan payload `POST` reservasi (`PGRST204`), penambahan *DatePicker & TimePickerDialog* pada jadwal booking, serta redesain dashboard `HomeUserScreen` dan `HomeAdminScreen`.