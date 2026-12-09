# UCP2PAM_0044 — TernakKU (Aplikasi Mobile Kotlin)

Aplikasi Android **TernakKU** untuk UCP 2 mata kuliah Pengembangan Aplikasi Mobile.
Dibangun dengan **Kotlin + Jetpack Compose**, arsitektur **MVVM**, **Navigation Compose**,
dan **Retrofit** untuk mengonsumsi RESTful API Node.js/Express + MySQL.

> Branch `main` berisi source code **aplikasi Android**.
> Source code **backend** (REST API) ada di branch **`backend`**.

---

## 1. Ketentuan UCP 2 — pemenuhan

| Ketentuan | Implementasi |
| --- | --- |
| Login dengan 2 layer keamanan (**authentication** + **authorization**) | `POST /api/v1/auth/login` memverifikasi email & password (bcrypt) lalu menerbitkan **JWT** (*authentication*). Setiap request CRUD hewan wajib membawa `Authorization: Bearer <token>` yang divalidasi `authMiddleware` (*authorization*). |
| 2 tabel utama (User & Katalog) | Tabel **`accounts`** = User (menyimpan credentials: username, email, password hash) dan tabel **`hewans`** = Katalog (data katalog hewan ternak). Struktur tabel didefinisikan pada model Sequelize `Account.model.js` dan `Hewan.model.js` di branch `backend`. |
| CRUDS hanya oleh pengguna terautentikasi | `router.use(authMiddleware)` pada `hewan.routes.js`; tanpa token → `401 Akses ditolak, token tidak ada`. |
| Arsitektur **MVVM** | Setiap layar punya ViewModel dengan `StateFlow`; Composable hanya merender state dan mengirim event. |
| **Navigation Compose** | `TernakKuNavHost.kt` mengatur rute `login`, `register`, `hewan`, `hewan/form?hewanId={id}`. |
| Sinkronisasi data & penanganan error | `ApiResult` memetakan `HttpException`/`IOException` menjadi pesan siap tampil; token kedaluwarsa (401/403) otomatis logout. Backend memakai `express-validator` + error handler terpusat. |
| Repository publik, branch `main` & `backend`, min. 15 commit (`main`) & 1 commit (`backend`) | Repository ini: `main` = Kotlin, `backend` = REST API. |
| Lampiran prompting AI (Word) | `docs/Lampiran_Prompting_UCP2PAM.docx` |

---

## 2. Menjalankan aplikasi

### Prasyarat
- Android Studio (JDK 17+, Android SDK 37) — `local.properties` dibuat otomatis oleh Android Studio.
- Backend sudah berjalan (lihat branch **`backend`** → README di sana).

### Langkah
1. Buka folder project ini di Android Studio, tunggu **Gradle sync**.
2. Jalankan backend lebih dulu:

   ```bash
   git clone -b backend https://github.com/Fransditoooo/UCP2PAM_0044.git ternak-be
   cd ternak-be
   npm install
   cp .env.example .env      # sesuaikan DB_HOST=127.0.0.1
   npm start
   ```

   Pastikan `curl http://localhost:3000/health` → `{"status":"UP", ...}`.
3. Run app di emulator (`Run ▶`).

### Base URL API

Diatur di `app/build.gradle.kts`:

```kotlin
val apiBaseUrl = (project.findProperty("apiBaseUrl") as String?) ?: "http://10.0.2.2:3000/"
buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
```

| Skenario | Base URL |
| --- | --- |
| Emulator (NAT standar) | `http://10.0.2.2:3000/` — default, tanpa konfigurasi |
| Emulator tanpa NAT ke host | `adb reverse tcp:3000 tcp:3000` → otomatis fallback ke `http://127.0.0.1:3000/` |
| HP fisik (satu Wi-Fi) | `http://<IP-LAN-komputer>:3000/` |

Override tanpa mengubah kode:

```bash
./gradlew installDebug -PapiBaseUrl=http://192.168.1.10:3000/
```

HTTP cleartext diizinkan lewat `res/xml/network_security_config.xml` (khusus pengembangan).

---

## 3. Fitur

- **Login** — email + password, token JWT disimpan di `SharedPreferences`
- **Register** — username (min 3, tanpa spasi), email, password (min 8) + konfirmasi
- **Daftar ternak** — kartu hewan, pencarian nama/jenis, ringkasan stok (tersedia/terjual/nilai), pull-to-refresh
- **Filter status** — tampilkan semua, hanya tersedia, atau hanya terjual
- **Pengurutan** — berdasarkan data terbaru, nama, atau harga tertinggi
- **Penanda jumlah** — teks "Menampilkan X dari Y ternak" mengikuti filter yang aktif
- **Tambah / Ubah ternak** — nama, jenis (chip + input manual), tanggal lahir (date picker), harga (format Rupiah otomatis), status tersedia/terjual
- **Validasi isian** — nama dan jenis dibatasi panjangnya, harga wajib lebih dari 0 dan maksimal Rp 1.000.000.000
- **Konfirmasi membuang isian** — menekan tombol kembali saat form belum disimpan akan memunculkan dialog
- **Hapus ternak** — dialog konfirmasi
- **Gagal memuat data** — banner error disertai tombol "Coba lagi"
- **Logout** — dialog konfirmasi, lalu sesi dihapus
- Sesi dipakai ulang saat app dibuka kembali; token kedaluwarsa → kembali ke login

### Pengujian

```bash
./gradlew testDebugUnitTest
```

Berisi 11 pengujian unit untuk `util/Formatters.kt` (format Rupiah, tanggal ISO, umur hewan, emoji jenis ternak).

---

## 4. Struktur kode

```
app/src/main/java/com/example/ternakku/
├── TernakKuApplication.kt          # Application + dependency container
├── MainActivity.kt                 # Entry point Compose
├── di/AppContainer.kt              # Manual DI (Retrofit, repository, session)
├── data/
│   ├── model/                      # DTO request/response (Gson)
│   ├── remote/                     # ApiService, ApiClient, AuthInterceptor,
│   │                               # FallbackHostInterceptor, ApiResult
│   ├── repository/                 # AuthRepository, HewanRepository
│   └── session/SessionManager.kt   # Simpan token JWT
├── ui/
│   ├── auth/                       # LoginScreen, RegisterScreen + ViewModel
│   ├── hewan/                      # HewanListScreen, HewanFormScreen + ViewModel
│   ├── navigation/TernakKuNavHost.kt
│   ├── components/                 # ErrorBanner, StatusBadge, EmptyState, LoadingBox
│   └── theme/                      # Palet hijau peternakan (light & dark)
└── util/Formatters.kt              # Format Rupiah, tanggal, umur hewan
```

---

## 5. Bukti pengujian

Diuji pada emulator Pixel 8 Pro dengan backend lokal (MySQL XAMPP):

| Skenario | Hasil |
| --- | --- |
| Register akun baru | 201, akun tersimpan di tabel `accounts` (password bcrypt) |
| Login | 200, JWT diterima & disimpan |
| Daftar ternak | Data tampil dari API, ringkasan stok sesuai jumlah harga |
| Tambah ternak | 201, langsung muncul di daftar |
| Ubah status → terjual | Berhasil, badge & ringkasan ikut berubah |
| Hapus ternak | Dialog konfirmasi → data hilang, empty state tampil |
| Request tanpa token | `401 Akses ditolak, token tidak ada` |
| Validasi backend | Nama kosong / harga 0 / tanggal masa depan → `400` dengan `errors[]` |

Tangkapan layar: `docs/screenshots/`.
