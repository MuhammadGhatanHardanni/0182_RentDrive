# RentDrive — Sistem Manajemen Rental Kendaraan (`0182_RentDrive`)

Proyek Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

- **Mahasiswa:** Muhammad Ghatan Hardanni (`20240140182`)
- **Repositori Mobile:** `0182_RentDrive`
- **Repositori API:** `0182_API_RentDrive`

**RentDrive** adalah aplikasi mobile Android berbasis **100% Jetpack Compose** (Material Design 3) dengan arsitektur **MVVM** dan navigasi **Navigation Compose** untuk mendigitalkan layanan penyewaan kendaraan bagi **Pelanggan** dan **Admin**, terintegrasi dengan REST API + **PostgreSQL** (`0182_API_RentDrive`), autentikasi **JWT (Access & Refresh Token)**, serta penyimpanan nota dan laporan **PDF** lokal menggunakan **Android File Storage**.

---

## 1. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa perkembangan pengerjaan proyek **RentDrive (`0182_RentDrive`)** yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 📅 Minggu 10 (17 – 20 November 2026)
- **Inisialisasi & Setup Lingkungan** ( `65e6ad5`, `07f37ab`, `5902608`, `164d2de`, `9f10a74` ): Inisialisasi repositori proyek Android Jetpack Compose, konfigurasi dependensi Navigation Compose dan Retrofit (`minSdk = 26`), izin jaringan dan `FileProvider`, pembaruan `.gitignore`, serta penghapusan berkas template bawaan yang tidak terpakai.
- **Sumber Daya & Tema Jetpack Compose Material 3** ( `a8bfbf5`, `dbf070a`, `329f338`, `3757517`, `99eb7f7` ): Penambahan aset gambar armada studio per kategori, pengelolaan dimensi dan teks antarmuka terpusat melalui `dimens.xml` dan `strings.xml`, serta penerapan palet **Deep Slate Teal** dan tipografi Material Design 3.
- **Pondasi Utilitas & Validasi Data** ( `244c06e`, `b96ff89`, `1fa86df` ): Pembuatan konstanta peran dan status bisnis (`AppConstants`), pemformatan Rupiah, tanggal, durasi sewa, dan denda (`Formatters`), serta validasi formulir, nomor KTP 16 digit, nomor SIM, dan rentang tanggal (`Validators`).

### 📅 Minggu 11 (23 – 27 November 2026)
- **Model Data 5 Entitas Inti** ( `26aab59`, `039a790`, `ef6acaa`, `9006181`, `e60a7cd`, `7458f44`, `154db97` ): Pembuatan struktur respons API serta model DTO untuk autentikasi, pengguna beserta status verifikasi KTP/SIM, kategori kendaraan, armada dengan tarif harian per unit, transaksi penyewaan, dan pengembalian beserta biaya kerusakan.
- **Lapisan Jaringan Retrofit, JWT & Repository** ( `8cd177b`, `f258e82`, `9080380`, `76f83e2`, `b2fc1b6`, `29d902a`, `65d06c2`, `284a286`, `0510beb`, `3021c72`, `c54045b`, `0f47fed`, `385a0f6` ): Penyimpanan sesi JWT terenkripsi (`SessionManager`), interceptor dan auto-refresh token OkHttp (`AuthInterceptor`, `TokenAuthenticator`), konfigurasi Retrofit + unggah multipart dokumen KTP/SIM (`RentDriveApiService`), repositori 5 entitas, serta `AppContainer` dan `RentDriveViewModelFactory`.
- **Komponen UI Modular Jetpack Compose** ( `13633de`, `4d4c194`, `4feb2e8`, `718bfa5`, `4ba3786`, `b005080`, `3e272b2`, `7d624d1`, `0f95817` ): Pembangunan komponen reusable (`RentDriveWordmark`, `RentDriveSegmentedTabs`, `RentDriveSearchBar`, `StatusBadge`, `AuthenticatedDocumentImage` terproteksi JWT, `CarShowcaseCard`, `VehicleCard`, dan dialog konfirmasi).
- **Lapisan ViewModel MVVM Berbasis StateFlow** ( `6ac7d1a`, `33c55c5`, `44ed473`, `6c2b956`, `4acb8e0`, `2b7483d`, `8c29001`, `6cf6e0a`, `463c557`, `7c09af2`, `9933374`, `32e5336`, `c69634e`, `f207833` ): Implementasi 8 ViewModel terpisah dari UI (`Auth`, `Profile`, `Category`, `LocalArchive`, `UserManagement`, `Vehicle`, `Rental`, `Return`).

### 📅 Minggu 12 (1 – 5 Desember 2026)
- **Autentikasi, Profil & Verifikasi KTP-SIM** ( `18c7489`, `d348a4d`, `0f1616b`, `0063442`, `e812026`, `f7d6bcd`, `d72ee23`, `f7f237b`, `e2bbd76`, `17ab44d` ): Halaman masuk (`LoginScreen`), pendaftaran pelanggan (`RegisterScreen`), pengaturan profil dan sandi (`ProfileScreen`, `ProfileDialogs`), serta unggah foto KTP/SIM via `ActivityResultContracts` (`ProfileVerificationCard`).
- **Layar Pelanggan (Katalog, Pemesanan & Riwayat)** ( `b8acffb`, `78c9bc6`, `a8c2217`, `59cf8a6`, `5de65de`, `55629b3`, `f72b8d3`, `61e33dc`, `4c65d3c`, `de39a15`, `770c910`, `2614605`, `939e1f4`, `0674259` ): Katalog armada dengan pencarian/filter, detail unit beserta gerbang validasi verifikasi akun, formulir pemesanan dengan `DatePicker` dan estimasi otomatis, riwayat pesanan bertab segmen (`Pesanan | Nota Tersimpan`), serta rincian transaksi dan pembatalan.
- **Dasbor Admin & 5 Modul CRUDS Penuh** ( `9a4395b`, `4e8551c`, `8b8da89`, `e802d7c`, `4245671`, `d1c8677`, `529bb37`, `69285d7`, `247b806`, `70a158e`, `8a1133d`, `6450c84`, `c0704c1`, `4d9b303`, `7299636`, `a63da7b`, `db8544f`, `bec2e8c`, `4183e7a` ): Dasbor KPI Admin, peninjauan dokumen KTP/SIM & CRUDS pengguna, kategori & tarif denda, armada dengan tarif per unit, transaksi penyewaan, serta pengembalian dengan denda dan biaya kerusakan.
- **Android File Storage PDF Luring, Navigasi Compose & Pengujian** ( `8699168`, `8aecb15`, `105be02`, `65e0e58`, `68d31aa`, `5dad50f`, `3eea20f`, `35f8316`, `e285bc3`, `c835fff`, `8f93841`, `c903114`, `45d6668` ): Generator dan pengelola berkas PDF A4 lokal (`PdfDocumentGenerator`, `LocalFileStorageManager`), pratinjau luring `PdfRenderer` dan ekspor SAF (`LocalArchiveScreen`, `DocumentPreviewDialog`), navigasi berbasis peran dengan Navigation Compose (`RentDriveNavGraph`, `RentDriveBottomBar`, `MainActivity`), serta *unit test* (`FormattersAndValidatorsTest`).

### 📅 Minggu 13 (21 – 24 Desember 2026)
- **Penguatan Validasi Aturan Bisnis Inti & Unit Test** ( `8f13302`, `725da28`, `e2d2820` ): Penambahan validasi dan normalisasi format nomor polisi Indonesia, nomor telepon Indonesia (`0`/`62`/`+62`), panjang SIM (`VARCHAR(20)`), pencegahan tanggal mulai sewa masa lalu & batas durasi 60 hari, validasi silang biaya kerusakan terhadap catatan kondisi kendaraan, URL foto opsional, integrasi ke ViewModel MVVM, serta perluasan *unit test* JUnit.
- **Validasi Berkas Dokumen KTP-SIM Sebelum Unggah Multipart** ( `7934046`, `10f38ec`, `2a0a479` ): Pembuatan `DocumentFileValidator` berbasis `ContentResolver` (`MIME` JPG/PNG dan ukuran ≤ 2 MB tanpa memuat berkas besar ke memori lebih dulu), umpan balik pratinjau ukuran berkas di `ProfileVerificationCard`, pengaman di `ProfileViewModel` & `AuthRepository`, serta *unit test* batas ukuran dan MIME.
- **Konfirmasi Kata Sandi & Validasi Inline Material 3 pada Formulir Compose** ( `c1ffead`, `cc0e2d2`, `5c357b8` ): Penambahan input konfirmasi kata sandi pada `RegisterScreen`, pengetatan pengecekan catatan kondisi bawaan saat ada biaya kerusakan, serta penerapan error *inline* (`isError` dan `supportingText`) pada dialog formulir armada (`AdminVehicleFormDialog`) dan pengembalian (`AdminReturnDialogs`).

### 📅 Minggu 14 (27 – 28 Desember 2026)
- **Penguatan Penanganan Error Jaringan, Coroutines & Pembersihan Warning Kotlin** ( `f240b34`, `a05ebfe`, `bf67280` ): Refaktor `NetworkResult` (`safeApiCall` & `safeUnitApiCall`) agar tidak duplikatif dan meneruskan `CancellationException` secara aman, pemetaan pesan ramah untuk `SSLHandshakeException`, `JsonSyntaxException`, serta kode HTTP `413`/`422`/`429`, perbaikan target anotasi `@param:StringRes` pada `RentDriveBottomBar`, serta penambahan `NetworkErrorMappingTest`.

### 📅 Minggu 15 (29 Desember 2026)
- **Polish Tata Letak Nota & Laporan PDF A4 serta Perluasan Unit Test Formatters** ( `d2090c4`, `2484ac2` ): Penambahan helper `truncateWithEllipsis` dan `formatDateRangeDisplay` di `Formatters`, perapihan kotak ringkasan **Total Biaya Akhir** (sewa + denda + biaya kerusakan) dan pembatasan teks panjang pada `PdfDocumentGenerator` agar tidak melampaui margin A4, serta perluasan `FormattersAndValidatorsTest` untuk format Rupiah, rentang tanggal, ellipsis, dan kelayakan pembatalan `REQ-42`.

### 📅 Minggu 16 (30 Desember 2026 — Finalisasi)
- **Audit Menyeluruh, Validasi Inline Dialog Akhir & Verifikasi Release Build** ( `a08f7b7`, `7f9f2b5` ): Penyelesaian validasi *inline* Material 3 (`isError` & `supportingText`) pada seluruh dialog tersisa (`UserFormDialog`, `EditPersonalInfoDialog`, `ChangePasswordDialog` lengkap dengan konfirmasi kata sandi baru, dan `CategoryFormDialog`), sinkronisasi batas panjang kategori 50 karakter pada `CategoryViewModel`, audit akhir 100% kepatuhan Pedoman PAM 2026 & SRS `REQ-1`–`REQ-59` (tanpa Room/SQLite), serta verifikasi penuh `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` (**`BUILD SUCCESSFUL`** tanpa *warning*).

---

## 2. Status Fitur Berdasarkan SRS

| Kode SRS | Modul / Fitur | Status |
| :--- | :--- | :---: |
| `REQ-1` – `REQ-9` | Autentikasi & Manajemen Sesi JWT (Register, Login, Auto-Refresh, Role-Based UI, Logout) | Selesai |
| `REQ-10` – `REQ-17` | Profil Pribadi, Verifikasi Identitas KTP & SIM, dan Manajemen Pengguna (CRUDS) | Selesai |
| `REQ-18` – `REQ-25` | Manajemen Kategori & Tarif Denda Keterlambatan (CRUDS) | Selesai |
| `REQ-26` – `REQ-33` | Katalog Pelanggan & Manajemen Armada Kendaraan dengan Tarif per Unit (CRUDS) | Selesai |
| `REQ-34` – `REQ-43` | Pengajuan Sewa (Wajib Terverifikasi), Cek Bentrok Jadwal & Manajemen Transaksi (CRUDS) | Selesai |
| `REQ-44` – `REQ-52` | Pencatatan Pengembalian, Kalkulasi Denda, Biaya Kerusakan & Kondisi Unit (CRUDS) | Selesai |
| `REQ-53` – `REQ-59` | Pengelolaan Berkas Nota & Laporan PDF Lokal (Simpan, Ekspor SAF, Baca Luring `PdfRenderer`) | Selesai |

---

## 3. Arsitektur & Pemenuhan Persyaratan Proyek

| No | Kategori Pedoman | Implementasi di RentDrive |
| :-: | :--- | :--- |
| 1 | **Authentication** | Register Pelanggan, Login Admin & Pelanggan, Access Token (JWT) + Refresh Token otomatis (`TokenAuthenticator`), Logout. |
| 2 | **Authorization** | Role-Based UI untuk 2 peran (**Pelanggan** & **Admin**), pembatasan penyewaan khusus akun `Terverifikasi`, serta akses dokumen KTP/SIM terproteksi JWT. |
| 3 | **Navigasi & Routing** | Multi-page app 100% menggunakan **Navigation Compose** (`NavHost`, Bottom Navigation per peran, argumen rute dinamis). |
| 4 | **State Management** | Arsitektur **MVVM** (`ViewModel` + `StateFlow`, 8 ViewModel & 6 Repository terpisah dari UI). |
| 5 | **Tabel / Entitas Data** | **5 entitas inti berelasi** (`users`, `categories`, `vehicles`, `rentals`, `returns`) tampil dinamis di UI. |
| 6 | **Fitur CRUDS Penuh** | **5 modul CRUDS penuh**: Pengguna, Kategori & Denda, Armada Kendaraan, Transaksi Penyewaan, dan Pengembalian & Kerusakan. |
| 7 | **REST API Integration** | Retrofit + OkHttp + Gson (`JSON` dan `multipart/form-data` untuk unggah dokumen). |
| 8 | **Database** | **PostgreSQL** pada repositori backend (`0182_API_RentDrive`), **tanpa Room Database / SQLite** di sisi Android. |
| 9 | **File Storage Lokal** | Simpan dan baca nota/laporan **PDF** di App-Specific Internal Storage (`filesDir`), ekspor SAF, dan pratinjau luring via `PdfRenderer`. |
| 10 | **UI / UX** | 100% **Jetpack Compose** + **Material Design 3** dengan sumber daya `dimens.xml` & `strings.xml`, validasi real-time, serta dialog konfirmasi. |

---

## 4. Cara Menjalankan & Menguji Proyek

1. Jalankan server backend **`0182_API_RentDrive`** pada port `3000` yang terhubung ke basis data PostgreSQL (`npm run db:init` kemudian `npm start`).
2. Pastikan `BASE_URL` di `app/build.gradle.kts` (atau `rentdrive.baseUrl` di `local.properties`) mengarah ke `http://10.0.2.2:3000/api/v1/` untuk Android Emulator atau IP lokal komputer untuk perangkat fisik.
3. Buka proyek di Android Studio dan jalankan pada perangkat/emulator minimal **Android 8.0 (API 26)**.
4. Untuk menjalankan seluruh *unit test* dan membangun APK debug:
   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
   ```
5. **Akun Uji Coba Bawaan:**
   - **Admin:** `admin@rentdrive.id` / `admin123`
   - **Pelanggan (Terverifikasi):** `pelanggan@rentdrive.id` / `pelanggan123`
   - **Pelanggan (Menunggu Verifikasi):** `budi@rentdrive.id` / `pelanggan123`
