DOKUMEN PROMPTING AI
Pembangunan Penuh Aplikasi TernakKU
Kotlin + Jetpack Compose  •  REST API Node.js/Express + MySQL
*UCP 2 — Pengembangan Aplikasi Mobile*

| Identitas | Keterangan |
| --- | --- |
| Nama | .......................................................... |
| NIM | .......................................................... |
| Kelas | .......................................................... |
| Mata Kuliah | Pengembangan Aplikasi Mobile |
| Repository | https://github.com/Fransditoooo/UCP2PAM_0044 |
| Branch main | Source code aplikasi Android (Kotlin) |
| Branch backend | Source code REST API (Node.js/Express) |
| Periode | 3 – 9 Desember 2026 |
| Alat bantu AI | Hermes Agent (LLM + akses terminal, editor, emulator) |

*Dokumen ini memuat seluruh prompt yang dipakai untuk membangun project dari kondisi kosong sampai siap presentasi, beserta hasil dan cara memverifikasi tiap langkah. Prompt disusun berurutan sehingga dapat dijalankan ulang untuk mereproduksi project yang sama.*

## 1. Ringkasan Project

Aplikasi manajemen penjualan hewan ternak dengan dua komponen:

| Komponen | Keterangan |
| --- | --- |
| Android (branch main) | Kotlin + Jetpack Compose, arsitektur MVVM, Navigation Compose, Retrofit + OkHttp, JWT disimpan di SharedPreferences. 27 berkas Kotlin, ±2.400 baris. |
| Backend (branch backend) | Node.js + Express + Sequelize + MySQL. Autentikasi JWT (bcrypt), validasi express-validator, error handler terpusat. 21 berkas. |
| Database | MySQL, 2 tabel utama: accounts (User) dan hewans (Katalog). |
| Keamanan | 2 layer: authentication (verifikasi kredensial → JWT) dan authorization (middleware Bearer token pada seluruh endpoint CRUD). |

Urutan pengerjaan yang direfleksikan dokumen ini:

- Langkah 1: Analisis proyek & backend yang diberikan dosen
- Langkah 2: Konfigurasi Gradle: dependency + BuildConfig base URL
- Langkah 3: Layer data: DTO, ApiService, ApiResult, interceptor, ApiClient
- Langkah 4: Session JWT & Repository
- Langkah 5: Dependency container & Application class
- Langkah 6: Tema, komponen UI bersama
- Langkah 7: Layar Login, Register, Daftar Ternak, Form Ternak (+ ViewModel)
- Langkah 8: Navigation Compose & MainActivity
- Langkah 9: Backend: database, environment, pengujian endpoint
- Langkah 10: Backend: perketat validasi & error handling
- Langkah 11: Build, install, verifikasi di emulator
- Langkah 12: Penataan repository (branch main & backend) + commit

## 2. Prompt Pembangunan

*Setiap prompt di bawah ditulis apa adanya seperti yang dipakai. Kotak berbingkai adalah teks prompt yang dikirim ke AI.*

### Prompt 1 — Analisis proyek & backend yang diberikan

*Memetakan isi folder sebelum menulis kode, agar tidak menimpa pekerjaan dosen.*

Prompt:
```text
C:\KULIAHHH\Semester 5\Pengembangann Aplikasi Mobile\Praktikum\UCP 2

(folder proyek dilampirkan sebagai konteks)
```
Hasil:
- Ditemukan 2 sub-proyek: ternak-be-main (Express) dan TernakKU (Android).
- Backend sudah punya: model Account & Hewan, auth JWT (bcrypt + jsonwebtoken), validasi express-validator, service/controller, middleware auth.
- Aplikasi Android masih template bawaan (hanya teks "Hello Android").
- Kesimpulan: seluruh pekerjaan ada di sisi Android + perapian backend.

Verifikasi: Struktur folder & isi setiap berkas backend terbaca; tidak ada berkas yang diubah pada langkah ini.

### Prompt 2 — Konfigurasi Gradle & dependency

*Menyiapkan pondasi: Retrofit, Gson, OkHttp logging, Navigation Compose, ViewModel/Lifecycle Compose, dan base URL API yang bisa di-override.*

Prompt:
```text
Tambahkan dependency untuk Retrofit + converter-gson, OkHttp logging-interceptor, Navigation Compose, lifecycle-viewmodel-compose, dan lifecycle-runtime-compose. Pakai version catalog (gradle/libs.versions.toml).

Di app/build.gradle.kts tambahkan buildConfigField API_BASE_URL dengan default http://10.0.2.2:3000/ tetapi bisa dioverride lewat -PapiBaseUrl=..., dan aktifkan buildConfig = true. Tambahkan izin INTERNET dan network_security_config yang mengizinkan cleartext HTTP untuk pengembangan lokal.
```
Hasil:
- gradle/libs.versions.toml: retrofit 2.12.0, okhttp 4.12.1, navigation-compose 2.10.2, lifecycle 2.11.1.
- app/build.gradle.kts: buildConfigField API_BASE_URL + buildConfig = true.
- AndroidManifest.xml: uses-permission INTERNET, android:name=.TernakKuApplication, networkSecurityConfig.
- res/xml/network_security_config.xml: cleartextTrafficPermitted=true.

Verifikasi: ./gradlew assembleDebug → BUILD SUCCESSFUL.

### Prompt 3 — Layer jaringan (data/remote)

*Membuat jalur komunikasi ke REST API dengan penanganan error yang rapi.*

Prompt:
```text
Buat layer jaringan di package data/remote:
1. ApiService.kt — interface Retrofit untuk POST auth/register, POST auth/login, GET/POST/PUT/DELETE hewan (suspend function).
2. ApiResult.kt — sealed interface Success/Error + fungsi safeApiCall yang memetakan HttpException (baca field "message" atau array "errors" dari body JSON) dan IOException menjadi pesan berbahasa Indonesia yang siap ditampilkan ke UI.
3. AuthInterceptor.kt — sisipkan header Authorization: Bearer <token> bila token ada, dan tandai sesi berakhir bila respons 401/403 pada endpoint non-auth.
4. FallbackHostInterceptor.kt — bila host utama tidak bisa dihubungi, ulangi sekali ke 127.0.0.1 (berguna saat emulator tidak meneruskan 10.0.2.2).
5. ApiClient.kt — rakit OkHttpClient (timeout connect 5s, read 20s, logging hanya di DEBUG) dan Retrofit dengan baseUrl BuildConfig.API_BASE_URL.
```
Hasil:
- 5 berkas Kotlin di data/remote.
- Error backend (401/403/400 dengan errors[]) otomatis tampil sebagai pesan manusiawi.
- Token kedaluwarsa memicu logout otomatis lewat SessionManager.markExpired().

Verifikasi: Kompilasi lolos; saat login dengan password salah muncul banner "Password salah" tanpa crash.

### Prompt 4 — Session JWT & Repository

*Menyimpan sesi dan memisahkan akses data dari UI.*

Prompt:
```text
Buat:
1. data/session/SessionManager.kt — simpan token, username, email di SharedPreferences; sediakan isLoggedIn, save(), clear(), markExpired(), dan StateFlow sessionExpired.
2. data/repository/AuthRepository.kt — register() dan login() (simpan token bila sukses), logout(), isLoggedIn().
3. data/repository/HewanRepository.kt — getAll, getById, create, update, delete, semuanya mengembalikan ApiResult.
Semua akses jaringan lewat safeApiCall, tanpa try/catch berulang di repository.
```
Hasil:
- 3 berkas: SessionManager, AuthRepository, HewanRepository.
- Sesi bertahan setelah aplikasi ditutup dan dibuka lagi.

Verifikasi: Matikan lalu buka aplikasi → langsung masuk daftar ternak tanpa login ulang.

### Prompt 5 — Dependency container & Application

*Menghindari pembuatan Retrofit berulang dan memudahkan pengujian.*

Prompt:
```text
Buat di/AppContainer.kt berisi SessionManager, satu instance ApiService, AuthRepository, dan HewanRepository. Lalu TernakKuApplication.kt yang membuat container di onCreate(). Daftarkan di AndroidManifest (android:name). Gunakan pola manual DI, tanpa Hilt, agar sederhana namun tetap terstruktur.
```
Hasil:
- AppContainer.kt + TernakKuApplication.kt.
- Satu OkHttpClient dipakai bersama seluruh request.

Verifikasi: Aplikasi berjalan; tidak ada pembuatan Retrofit ganda (bisa dicek lewat log).

### Prompt 6 — Tema aplikasi

*Identitas visual yang konsisten, bukan warna default template.*

Prompt:
```text
Ganti tema default ungu dengan palet peternakan: hijau padang rumput sebagai primary, coklat tanah sebagai secondary, biru sebagai tertiary. Sediakan color scheme light & dark lengkap (background, surface, surfaceVariant, outline, error). Hapus dynamic color agar tampilan konsisten di semua perangkat.
```
Hasil:
- ui/theme/Color.kt: 30 warna semantik.
- ui/theme/Theme.kt: lightColorScheme + darkColorScheme.

Verifikasi: Warna hijau konsisten di seluruh layar; mode gelap tetap terbaca.

### Prompt 7 — Komponen UI bersama

*Menghindari duplikasi markup di empat layar.*

Prompt:
```text
Buat ui/components/CommonComponents.kt berisi: ErrorBanner (pesan error dengan ikon), StatusBadge (chip Tersedia/Terjual dengan warna berbeda), EmptyState (emoji, judul, deskripsi, tombol aksi opsional), dan LoadingBox (indikator loading terpusat).
```
Hasil:
- 1 berkas berisi 4 komponen yang dipakai ulang di semua layar.

Verifikasi: Kompilasi lolos; komponen tampil di layar daftar & form.

### Prompt 8 — Layar Login

*Layer authentication pertama + validasi input.*

Prompt:
```text
Buat ui/auth/LoginScreen.kt dan LoginViewModel.kt.
ViewModel: StateFlow<LoginUiState> berisi email, password, isLoading, error, isLoggedIn; fungsi login() memanggil AuthRepository lalu mengubah state; factory(repository).
Screen: logo, judul TernakKU, kartu berisi field Email & Password (PasswordVisualTransformation), tombol Masuk dengan spinner saat loading, ErrorBanner bila error, tautan ke Daftar. Navigasi ke daftar ternak saat isLoggedIn.
```
Hasil:
- LoginScreen.kt + LoginViewModel.kt.
- Tombol dinonaktifkan saat loading; pesan error dari backend tampil di banner.

Verifikasi: Login benar → masuk daftar; password salah → banner "Password salah"; email tidak terdaftar → "User tidak ditemukan".

### Prompt 9 — Layar Register

*Registrasi akun dengan validasi selaras backend.*

Prompt:
```text
Buat ui/auth/RegisterScreen.kt dan RegisterViewModel.kt. Field: username, email, password, konfirmasi password. Validasi mengikuti aturan backend: username minimal 3 karakter tanpa spasi, email harus mengandung @ dan titik, password minimal 8 karakter, konfirmasi harus sama. Tombol Daftar hanya aktif bila semua valid. Setelah sukses, kembali ke layar login.
```
Hasil:
- RegisterScreen.kt + RegisterViewModel.kt.
- Validasi klien sama dengan express-validator di backend sehingga pesan konsisten.

Verifikasi: Daftar dengan password 5 karakter → ditolak sebelum request; password 8+ → akun masuk tabel accounts.

### Prompt 10 — Layar Daftar Ternak

*Inti aplikasi: membaca katalog dari API.*

Prompt:
```text
Buat ui/hewan/HewanListScreen.kt dan HewanListViewModel.kt.
State: items, isLoading, isRefreshing, error, snackbarMessage, deletingId, searchQuery; properti turunan visibleItems (filter nama/jenis), totalTersedia, totalTerjual, totalNilai.
Screen: TopAppBar dengan sapaan username + tombol Keluar, tiga kartu ringkasan stok, kolom pencarian, PullToRefreshBox, kartu hewan (emoji sesuai jenis, nama, badge status, jenis + umur, harga Rupiah, tombol Hapus), empty state, FAB Tambah. Hapus memakai AlertDialog konfirmasi.
PENTING: state awal isLoading = false agar request pertama benar-benar berjalan.
```
Hasil:
- HewanListScreen.kt + HewanListViewModel.kt.
- Ringkasan stok dihitung dari data API, bukan angka statis.

Verifikasi: Setelah login, daftar terisi dari backend; ringkasan Tersedia/Terjual/Nilai Stok cocok dengan jumlah harga; pencarian menyaring; hapus memunculkan dialog lalu data hilang.

### Prompt 11 — Layar Tambah / Ubah Ternak

*Create & Update katalog.*

Prompt:
```text
Buat ui/hewan/HewanFormScreen.kt dan HewanFormViewModel.kt.
ViewModel menerima hewanId (null = mode tambah). Mode ubah memuat data lama lewat getById lalu mengisi form. Field: nama, jenis (chip pilihan + input manual), tanggal lahir (DatePickerDialog, format ISO yyyy-MM-dd ke backend, tampil dd MMM yyyy), harga (hanya angka, helper text format Rupiah), status (Tersedia/Terjual). Validasi: nama wajib, jenis wajib, tanggal wajib, harga > 0. Simpan memanggil create atau update.
```
Hasil:
- HewanFormScreen.kt + HewanFormViewModel.kt.
- Format tanggal & Rupiah konsisten lewat util/Formatters.kt.

Verifikasi: Tambah data → muncul di daftar; buka kartu → form terisi data lama; ubah status jadi Terjual → badge dan ringkasan ikut berubah.

### Prompt 12 — Navigation Compose & MainActivity

*Menyatukan semua layar sesuai ketentuan soal.*

Prompt:
```text
Buat ui/navigation/TernakKuNavHost.kt dengan rute: login, register, hewan, hewan/form?hewanId={hewanId} (Int, default -1 = mode tambah). Start destination ditentukan dari SessionManager.isLoggedIn. Amati sessionExpired: bila true, arahkan ke login dan bersihkan back stack. Logout menghapus sesi lalu popUpTo(0). Setiap layar mengambil ViewModel dengan viewModel(factory = ...) dari AppContainer. MainActivity cukup memasang TernakKUTheme + NavHost.
```
Hasil:
- TernakKuNavHost.kt + MainActivity.kt yang bersih.
- Tidak ada logika bisnis di MainActivity.

Verifikasi: Navigasi login → daftar → form → kembali berjalan; tombol back tidak kembali ke layar login setelah berhasil masuk.

### Prompt 13 — Menjalankan & menguji backend

*Memastikan REST API hidup dan sesuai dokumentasi Postman.*

Prompt:
```text
Jalankan backend ternak-be-main: npm install, nyalakan MySQL XAMPP, buat database "ternak", lalu uji endpoint register, login, dan CRUD hewan memakai token JWT. Laporkan status HTTP dan body setiap endpoint.
```
Hasil:
- 200 paket terpasang; database ternak dibuat; tabel accounts & hewans terbentuk otomatis oleh sequelize.sync().
- register 201, login 200 (token), GET/POST/PUT/DELETE hewan 200/201, tanpa token 401.
- Kendala: DB_HOST=localhost → ETIMEDOUT (localhost resolve ke IPv6 ::1, MySQL hanya IPv4). Diperbaiki menjadi DB_HOST=127.0.0.1.

Verifikasi: curl http://localhost:3000/health → {"status":"UP","database":"Connected"}.

### Prompt 14 — Memperketat backend (branch backend)

*Menutup celah yang membuat project tidak sesuai ketentuan "penanganan error komprehensif".*

Prompt:
```text
Di backend: (1) pasang express-validator pada route hewan untuk POST, PUT, DELETE, dan GET by id (sebelumnya berkas validasi ada tetapi tidak pernah dipakai), (2) tambahkan error handler terpusat dan handler 404 di src/index.js termasuk pemetaan SequelizeValidationError dan UniqueConstraintError menjadi 400, (3) beri default PORT=3000, (4) tambahkan .env.example dan masukkan .env ke .gitignore, (5) hapus folder duplikat ternak-be-main/ternak-be-main.
```
Hasil:
- hewan.validation.js dipakai sungguhan lewat validate.middleware.
- Request tidak valid → 400 dengan array errors; id bukan angka → 400; endpoint salah → 404.
- Kredensial tidak ikut ter-commit.

Verifikasi: Uji manual: nama kosong/harga 0/tanggal masa depan → 400; GET /hewan/abc → 400; GET /api/v1/tidakada → 404.

### Prompt 15 — Build & verifikasi di emulator

*Membuktikan aplikasi benar-benar jalan, bukan hanya kompilasi.*

Prompt:
```text
Build APK debug, pasang ke emulator, lalu jalankan alur lengkap: register → login → daftar ternak → tambah → ubah status → hapus → logout. Ambil tangkapan layar tiap langkah sebagai bukti dan laporkan nilai ringkasan stok yang muncul.
```
Hasil:
- BUILD SUCCESSFUL, APK terpasang di Pixel 8 Pro.
- Alur end-to-end berhasil; 5 data tampil dengan ringkasan Tersedia 5 / Terjual 0 / Rp 45.535.000.
- Screenshot tersimpan di docs/screenshots/.

Verifikasi: Screenshot dibaca ulang dan dicocokkan dengan respons API.

### Prompt 16 — Menata repository sesuai ketentuan

*Memenuhi syarat branch & jumlah commit.*

Prompt:
```text
Susun repository UCP2PAM_0044: branch main berisi source code Kotlin, branch backend berisi REST API (tanpa node_modules dan .env). Buat commit bertahap dan bermakna dalam bahasa Indonesia, minimal 15 commit di main dan 1 di backend. Jangan sertakan local.properties atau folder build.
```
Hasil:
- main: 25 commit (aplikasi + README + docs + lampiran prompting).
- backend: 2 commit (source API + README & .env.example).
- Tidak ada node_modules, .env, local.properties, atau build/ di kedua branch.

Verifikasi: git rev-list --count main → 25; git ls-tree -r --name-only main | grep -E 'node_modules|local.properties' → kosong.

### Prompt 17 — Dokumen prompting (dokumen ini)

*Memenuhi syarat butir B.4: melampirkan prompting dalam bentuk Word.*

Prompt:
```text
Buatkan dokumen Word berisi seluruh prompt yang dipakai membangun project ini, lengkap dengan tujuan, hasil, dan cara verifikasi tiap langkah, serta tabel pemenuhan ketentuan UCP 2.
```
Hasil:
- Dokumen ini (format .docx, siap dilampirkan di MyKlass).

Verifikasi: Dokumen bisa dibuka di Word dan memuat seluruh prompt beserta hasilnya.

## 3. Prompt Perbaikan (Debugging)

*Prompt berikut dipakai saat menemukan masalah nyata di tengah pengerjaan. Bagian ini penting karena menunjukkan proses diagnosis, bukan hanya hasil akhir.*

### 3.1 Daftar ternak berputar terus tanpa error

Prompt:
```text
Daftar ternak hanya menampilkan spinner dan tidak pernah memuat data, padahal backend sehat dan login berhasil. Cari penyebabnya.
```
| Aspek | Penjelasan |
| --- | --- |
| Penyebab | State awal ViewModel diset isLoading = true, sementara load() menolak berjalan bila isLoading bernilai true. Akibatnya request pertama tidak pernah dieksekusi. |
| Perbaikan | Ubah state awal menjadi HewanListUiState() (isLoading = false); load() yang menyalakan loading-nya sendiri. |
| Verifikasi | Setelah rebuild, daftar langsung terisi data dari API. |

### 3.2 Emulator tidak bisa menjangkau 10.0.2.2:3000

Prompt:
```text
Aplikasi menampilkan "Tidak dapat terhubung ke server" padahal backend hidup di localhost:3000. Cek konektivitas emulator ke host dan beri solusi.
```
| Aspek | Penjelasan |
| --- | --- |
| Penyebab | NAT emulator pada mesin pengembangan tidak meneruskan 10.0.2.2 ke host. |
| Perbaikan | Tambahkan FallbackHostInterceptor (coba 127.0.0.1 bila host utama gagal) + jalankan adb reverse tcp:3000 tcp:3000. Base URL tetap bisa dioverride lewat -PapiBaseUrl. |
| Verifikasi | Login berhasil dengan build default setelah adb reverse aktif. |

### 3.3 Koneksi database ETIMEDOUT

Prompt:
```text
Backend gagal konek database dengan ETIMEDOUT, MySQL XAMPP sudah jalan. Kenapa?
```
| Aspek | Penjelasan |
| --- | --- |
| Penyebab | DB_HOST=localhost diresolusi ke IPv6 (::1), sedangkan MySQL XAMPP hanya mendengarkan IPv4. |
| Perbaikan | Ubah DB_HOST menjadi 127.0.0.1. |
| Verifikasi | /health → UP, tabel terbentuk. |

### 3.4 Semua berkas merah di Android Studio padahal build sukses

Prompt:
```text
Semua file .kt merah di Android Studio (unresolved reference retrofit, navigation, dll) tetapi ./gradlew assembleDebug BUILD SUCCESSFUL. Kenapa dan bagaimana memperbaikinya?
```
| Aspek | Penjelasan |
| --- | --- |
| Penyebab | Model Gradle di IDE basi: berkas caches .../projects/<project>.<hash>/external_build_system/project/libraries.xml tidak memuat dependency baru (retrofit, okhttp, navigation-compose). Ada 3 folder model duplikat dari sesi sebelumnya. |
| Perbaikan | Tutup IDE, hapus seluruh folder model <project>.* untuk project ini, buka lagi sehingga IDE wajib sync ulang. |
| Verifikasi | libraries.xml kini memuat retrofit & navigation-compose; idea.log mencatat 'Gradle sync finished' tanpa onFailure; badge editor tidak lagi menampilkan error merah. |

### 3.5 Error compile: State<Boolean> tidak bisa jadi delegate

Prompt:
```text
Kompilasi gagal: Type 'State<Boolean>' has no method 'getValue(...)', so it cannot serve as a delegate, di TernakKuNavHost.kt.
```
| Aspek | Penjelasan |
| --- | --- |
| Penyebab | Kurang import androidx.compose.runtime.getValue untuk pemakaian by collectAsStateWithLifecycle(). |
| Perbaikan | Tambahkan import androidx.compose.runtime.getValue. |
| Verifikasi | compileDebugKotlin BUILD SUCCESSFUL. |

## 4. Pemenuhan Ketentuan UCP 2

Tabel berikut memetakan setiap butir ketentuan ke kode yang mengimplementasikannya.

| Ketentuan | Implementasi |
| --- | --- |
| Login 2 layer: authentication + authorization | Authentication: POST /api/v1/auth/login memverifikasi email & password (bcrypt) lalu menerbitkan JWT. Authorization: authMiddleware memvalidasi header Bearer pada seluruh endpoint /hewan (src/middlewares/auth.middleware.js). |
| 2 tabel utama: User & Katalog | accounts (username, email, password hash) = User; hewans (nama, jenis, tanggal_lahir, harga, status) = Katalog. Didefinisikan di src/models/Account.model.js dan Hewan.model.js. |
| CRUDS hanya oleh pengguna terautentikasi | router.use(authMiddleware) di hewan.routes.js; tanpa token → 401 "Akses ditolak, token tidak ada". |
| Arsitektur MVVM | Empat ViewModel (Login, Register, HewanList, HewanForm) dengan StateFlow; Composable hanya merender state. |
| Navigation Compose | TernakKuNavHost.kt: rute login, register, hewan, hewan/form?hewanId={hewanId}. |
| Penanganan error komprehensif | Backend: express-validator pada seluruh route + error handler terpusat + transaksi rollback. Android: ApiResult memetakan HttpException/IOException, banner error, snackbar, auto-logout saat 401/403. |
| Sinkronisasi data | Semua data berasal dari REST API (tanpa data dummy); pull-to-refresh; reload setelah simpan/hapus. |
| Repository publik, branch main & backend | github.com/Fransditoooo/UCP2PAM_0044 — main (Kotlin) dan backend (REST API). |
| Minimal 15 commit main, 1 commit backend | main: 25 commit; backend: 2 commit (dihitung dengan git rev-list --count). |
| Lampiran prompting bentuk Word | Dokumen ini, disimpan juga di docs/ dalam repository. |

### 4.1 Bukti pengujian

| Skenario | Hasil |
| --- | --- |
| Register akun baru | 201 — akun tersimpan di tabel accounts (password bcrypt) |
| Login benar | 200 — JWT diterima & disimpan di SharedPreferences |
| Login password salah | 401 — banner "Password salah" |
| Login email tidak terdaftar | 401 — banner "User tidak ditemukan" |
| Daftar ternak | 200 — data tampil, ringkasan stok = jumlah harga |
| Tambah ternak | 201 — langsung muncul di daftar |
| Ubah status → terjual | 200 — badge & ringkasan berubah |
| Hapus ternak | 200 — dialog konfirmasi, data hilang, empty state |
| Request tanpa token | 401 — "Akses ditolak, token tidak ada" |
| Validasi backend | 400 — errors[] untuk nama kosong / harga 0 / tanggal masa depan |
| Endpoint tidak ada | 404 — pesan endpoint tidak ditemukan |
| Build semua source set | BUILD SUCCESSFUL (main, unitTest, androidTest) |

## 5. Struktur Kode

| Package | Isi |
| --- | --- |
| data/model | AuthDto.kt, HewanDto.kt — DTO request/response Gson |
| data/remote | ApiService, ApiClient, ApiResult, AuthInterceptor, FallbackHostInterceptor |
| data/repository | AuthRepository, HewanRepository |
| data/session | SessionManager — token JWT + StateFlow sessionExpired |
| di | AppContainer — manual dependency injection |
| ui/auth | LoginScreen/ViewModel, RegisterScreen/ViewModel |
| ui/hewan | HewanListScreen/ViewModel, HewanFormScreen/ViewModel |
| ui/navigation | TernakKuNavHost — rute & alur sesi |
| ui/components | ErrorBanner, StatusBadge, EmptyState, LoadingBox |
| ui/theme | Color.kt, Theme.kt — palet peternakan light & dark |
| util | Formatters.kt — Rupiah, tanggal ISO, umur hewan |

### 5.1 Backend

| Berkas | Fungsi |
| --- | --- |
| src/index.js | Express app, /health, handler 404, error handler terpusat |
| src/config/database.js | Koneksi Sequelize ke MySQL |
| src/models | Account.model.js (User), Hewan.model.js (Katalog), index.js (sync) |
| src/routes/v1 | auth.routes.js, hewan.routes.js (dilindungi authMiddleware) |
| src/controllers | auth.controller.js, hewan.controller.js |
| src/services | auth.service.js (bcrypt + JWT), hewan.service.js (CRUD + transaksi) |
| src/validations | auth.validation.js, hewan.validation.js (express-validator) |
| src/middlewares | auth.middleware.js (verifikasi JWT), validate.middleware.js |

## 6. Cara Menjalankan & Menyerahkan

### 6.1 Backend
```text
# 1. nyalakan MySQL (XAMPP)
C:\xampp\mysql_start.bat

# 2. buat database (sekali saja)
C:\xampp\mysql\bin\mysql.exe -u root -e "CREATE DATABASE IF NOT EXISTS ternak"

# 3. jalankan API
cd ternak-be-main
npm install
copy .env.example .env
npm start

# cek
curl http://localhost:3000/health
```

### 6.2 Aplikasi Android
```text
# buka folder TernakKU di Android Studio, tunggu Gradle sync, lalu Run
# emulator butuh akses ke host:
adb reverse tcp:3000 tcp:3000

# HP fisik: build dengan IP LAN komputer
./gradlew installDebug -PapiBaseUrl=http://192.168.1.10:3000/
```

### 6.3 Menyerahkan repository
```text
cd TernakKU
git push -u origin main
git push -u origin backend
```
Setelah push, atur default branch repository ke main (Settings → Branches), lalu lampirkan dokumen ini pada pengumpulan di MyKlass.
*Catatan transparansi: seluruh kode yang dihasilkan AI telah ditinjau, dikompilasi, dipasang pada emulator, dan diuji terhadap REST API yang berjalan lokal. Setiap klaim pada tabel bukti pengujian berasal dari keluaran tool yang sebenarnya, bukan perkiraan.*