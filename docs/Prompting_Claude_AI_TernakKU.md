PROMPTING CLAUDE AI CHAT
Panduan Bertahap Membangun Aplikasi TernakKU
Kotlin + Jetpack Compose  •  REST API Node.js/Express + MySQL
*UCP 2 — Pengembangan Aplikasi Mobile*

| Identitas | Keterangan |
| --- | --- |
| Nama | .......................................................... |
| NIM | .......................................................... |
| Kelas | .......................................................... |
| Alat bantu | Claude AI Chat (web & aplikasi desktop) |
| Jumlah tahap | 27 tahap (22 tahap Android + 5 tahap backend) |
| Repository | https://github.com/Fransditoooo/UCP2PAM_0044 |
| Periode | 3 – 9 Desember 2026 |

*Dokumen ini berisi prompt siap tempel untuk Claude AI Chat. Prompt disusun bertahap: satu tahap menghasilkan satu berkas kode, sehingga mudah dikontrol, mudah diperbaiki bila ada yang salah, dan tidak membuat percakapan terlalu panjang.*

## 1. Cara Menggunakan Dokumen Ini

Claude AI Chat berbeda dengan coding agent: ia tidak bisa menjalankan terminal, Gradle, atau emulator. Ia hanya menulis kode. Karena itu alurnya:
Buka Claude, buat percakapan baru, lalu pilih model terbaru yang tersedia.
Tempel blok Konteks Tetap (bagian 2) sebagai pesan pertama. Tunggu Claude membalas singkat.
Kerjakan tahap berurutan. Tempel satu prompt, salin hasilnya ke berkas yang disebutkan.
Setelah tiap tahap, jalankan pemeriksaan singkat di bagian "Cek" tahap tersebut.
Bila Claude memotong kode, balas: "lanjutkan kodenya dari baris terakhir, jangan ulangi dari awal".
Bila muncul error saat build, pakai prompt perbaikan di bagian 5 — sertakan teks error apa adanya.
Aturan penting agar hasilnya rapi:

- Satu tahap = satu berkas (kecuali tahap yang memang menggabungkan berkas kecil). Jangan minta 5 berkas sekaligus; hasilnya sering terpotong.
- Selalu minta kode lengkap, bukan potongan. Contoh kalimat: "berikan isi berkas secara utuh, siap tempel".
- Simpan percakapan yang sama untuk seluruh tahap. Bila percakapan sudah sangat panjang dan Claude mulai lupa, tempel ulang Konteks Tetap.
- Jangan pernah menempelkan token JWT asli atau password ke dalam chat.
- Kode dari Claude tetap harus kamu baca. Saat presentasi, dosen akan bertanya "kenapa pakai ini?" — jawabannya harus dari pemahamanmu.
Struktur folder yang harus kamu siapkan lebih dulu:
```text
TernakKU/
└── app/src/main/java/com/example/ternakku/
    ├── TernakKuApplication.kt
    ├── MainActivity.kt
    ├── di/AppContainer.kt
    ├── data/{model, remote, repository, session}/
    ├── ui/{auth, hewan, navigation, components, theme}/
    └── util/Formatters.kt
```

## 2. Konteks Tetap (tempel sekali di awal)

*Blok ini memberi Claude gambaran project dan aturan output. Tanpa ini, Claude akan menebak-nebak struktur dan hasilnya tidak konsisten antar tahap.*
```text
Saya mengerjakan UCP 2 mata kuliah Pengembangan Aplikasi Mobile. Saya membangun
aplikasi Android TernakKU (sistem penjualan hewan ternak) yang memakai REST API
Node.js/Express + MySQL yang sudah disediakan dosen.

KONTRAK API (jangan diubah)
Base URL: http://10.0.2.2:3000/   (10.0.2.2 = localhost host dari emulator)

POST   /api/v1/auth/register
       body {username, email, password}
       -> 201 {message, data:{id, username, email}}

POST   /api/v1/auth/login
       body {email, password}
       -> 200 {message, token, user:{id, username}}

GET    /api/v1/hewan            (header Authorization: Bearer <token>)
       -> 200 {success, message, data:[Hewan]}

GET    /api/v1/hewan/{id}       -> 200 {success, message, data:Hewan}
POST   /api/v1/hewan            -> 201
PUT    /api/v1/hewan/{id}       -> 200
DELETE /api/v1/hewan/{id}       -> 200 {success, message}

Bentuk Hewan:
  {id:Int, nama:String, jenis:String, tanggal_lahir:String?,
   harga:Long, status:"tersedia"|"terjual", createdAt, updatedAt}

Bentuk error:
  400 validasi -> {success:false, errors:[{msg, path}]}
  401 / 403    -> {message:"..."}

STACK & ARSITEKTUR WAJIB

- Kotlin + Jetpack Compose (Material 3), arsitektur MVVM.
- Navigation Compose untuk navigasi antar layar.
- Retrofit 2 + converter-gson; OkHttp interceptor menyisipkan token JWT.
- Token disimpan di SharedPreferences lewat SessionManager.
- ViewModel memakai StateFlow; Composable hanya merender state.
- Tanpa Hilt/Dagger; dependency disusun manual di AppContainer.
- Tanpa data dummy; seluruh data dari API.
- minSdk 24, targetSdk 37, package com.example.ternakku.

ATURAN OUTPUT UNTUKMU
1. Balas HANYA kode lengkap berkas yang saya minta, dalam satu blok kode.
2. Sertakan baris package dan seluruh import. Jangan tulis "// ... sisanya sama".
3. Tanpa penjelasan panjang setelah kode; cukup satu baris catatan bila perlu.
4. Jangan mengganti nama kelas/fungsi yang sudah saya tetapkan.
5. Bila saya bilang "lanjutkan", lanjutkan kode yang terpotong, jangan ulangi.

Balas "Siap" saja bila kamu sudah memahami konteks ini.
```
*Contoh balasan yang benar: "Siap." Kalau Claude langsung menulis kode atau bertanya balik panjang, berarti konteks belum terserap — kirim ulang blok di atas.*

## 3. Tahap Android (22 Tahap)

*Kerjakan berurutan. Setiap tahap menyebut berkas tujuan, prompt, bentuk keluaran, dan cara mengecek.*

### Tahap 1 — gradle/libs.versions.toml + app/build.gradle.kts

*Menyiapkan dependency dan base URL API.*
Prompt untuk Claude:
```text
Tambahkan dependency berikut ke project Android saya memakai version catalog (gradle/libs.versions.toml):

- retrofit 2.12.0 dan converter-gson 2.12.0
- okhttp logging-interceptor 4.12.1
- androidx.navigation:navigation-compose 2.10.2
- androidx.lifecycle:lifecycle-viewmodel-compose 2.11.1
- androidx.lifecycle:lifecycle-runtime-compose 2.11.1

Lalu di app/build.gradle.kts:
1. Aktifkan buildFeatures { buildConfig = true }.
2. Tambahkan buildConfigField "String", "API_BASE_URL" dengan nilai default "http://10.0.2.2:3000/" tetapi bisa dioverride lewat properti Gradle -PapiBaseUrl=... (pakai project.findProperty).
3. Daftarkan semua dependency di atas pada blok dependencies.

Berikan dua berkas itu secara utuh: gradle/libs.versions.toml dan app/build.gradle.kts.
```
Yang diharapkan: Dua blok kode lengkap. Bagian [versions], [libraries], [plugins] tetap ada.
Cek setelah tempel: Buka Gradle sync di Android Studio. Harus sukses tanpa 'Unresolved reference'.

### Tahap 2 — AndroidManifest.xml + res/xml/network_security_config.xml

*Izin internet, cleartext HTTP lokal, dan pendaftaran Application class.*
Prompt untuk Claude:
```text
Buat dua berkas untuk project TernakKU.

1. app/src/main/AndroidManifest.xml — tambahkan:
   - <uses-permission android:name="android.permission.INTERNET" />
   - atribut android:name=".TernakKuApplication" pada <application>
   - atribut android:networkSecurityConfig="@xml/network_security_config"
   - activity MainActivity dengan windowSoftInputMode="adjustResize" dan intent-filter LAUNCHER

2. app/src/main/res/xml/network_security_config.xml — izinkan cleartextTrafficPermitted="true" untuk seluruh domain, dengan komentar bahwa ini hanya untuk pengembangan lokal.

Berikan kedua berkas secara utuh.
```
Yang diharapkan: Manifest lengkap (bukan potongan) + satu berkas XML baru.
Cek setelah tempel: Build → tidak ada error 'Attribute android:name not found' atau resource xml hilang.

### Tahap 3 — data/model/AuthDto.kt

*DTO autentikasi dengan anotasi Gson.*
Prompt untuk Claude:
```text
Buat berkas data/model/AuthDto.kt berisi data class Kotlin dengan anotasi @SerializedName Gson:

- RegisterRequest(username, email, password)
- LoginRequest(email, password)
- UserDto(id: String?, username: String?, email: String?)
- LoginResponse(message: String?, token: String?, user: UserDto?)
- RegisterResponse(message: String?, data: UserDto?)
- MessageResponse(message: String?)

Semua field punya nilai default null kecuali pada request class. Package com.example.ternakku.data.model.
```
Yang diharapkan: Satu berkas berisi 6 data class, import com.google.gson.annotations.SerializedName.
Cek setelah tempel: Tidak ada garis merah pada @SerializedName.

### Tahap 4 — data/model/HewanDto.kt

*DTO katalog hewan.*
Prompt untuk Claude:
```text
Buat berkas data/model/HewanDto.kt:

- HewanDto(id: Int, nama: String, jenis: String, tanggalLahir: String?, harga: Long, status: String?, createdAt: String?, updatedAt: String?) dengan @SerializedName("tanggal_lahir") untuk tanggalLahir, field lain mengikuti nama JSON apa adanya.
- HewanListResponse(success: Boolean?, message: String?, data: List<HewanDto>?)
- HewanResponse(success: Boolean?, message: String?, data: HewanDto?)
- HewanRequest(nama, jenis, tanggalLahir @SerializedName("tanggal_lahir"), harga: Long, status: String)
- SimpleResponse(success: Boolean?, message: String?)

Package com.example.ternakku.data.model. Berikan berkas utuh.
```
Yang diharapkan: Satu berkas, 5 data class.
Cek setelah tempel: Nama field tanggalLahir terpetakan ke JSON tanggal_lahir.

### Tahap 5 — data/remote/ApiService.kt

*Interface Retrofit untuk seluruh endpoint.*
Prompt untuk Claude:
```text
Buat data/remote/ApiService.kt — interface Retrofit dengan suspend function:

@POST("api/v1/auth/register") register(@Body RegisterRequest): RegisterResponse
@POST("api/v1/auth/login") login(@Body LoginRequest): LoginResponse
@GET("api/v1/hewan") getHewan(): HewanListResponse
@GET("api/v1/hewan/{id}") getHewanById(@Path("id") id: Int): HewanResponse
@POST("api/v1/hewan") createHewan(@Body HewanRequest): HewanResponse
@PUT("api/v1/hewan/{id}") updateHewan(@Path("id") id: Int, @Body HewanRequest): HewanResponse
@DELETE("api/v1/hewan/{id}") deleteHewan(@Path("id") id: Int): SimpleResponse

Gunakan import DTO dari package com.example.ternakku.data.model. Berikan berkas utuh.
```
Yang diharapkan: Satu interface, 7 fungsi.
Cek setelah tempel: Semua tipe respons cocok dengan DTO tahap 3–4.

### Tahap 6 — data/remote/ApiResult.kt

*Pembungkus hasil API + pesan error siap tampil.*
Prompt untuk Claude:
```text
Buat data/remote/ApiResult.kt:

1. sealed interface ApiResult<out T> dengan data class Success<T>(data: T) dan data class Error(message: String, code: Int? = null).
2. suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> yang menangkap:
   - CancellationException -> dilempar ulang (rethrow), jangan ditelan
   - retrofit2.HttpException -> baca errorBody, ambil field "message"; kalau tidak ada, ambil elemen pertama array "errors" lalu field "msg"; kalau tetap kosong pakai "Terjadi kesalahan (kode X)"
   - java.io.IOException -> "Tidak dapat terhubung ke server. Pastikan backend sudah berjalan."
   - Exception lain -> pesan default Indonesia
3. private fun extractMessage(raw: String?): String? memakai com.google.gson.JsonParser.

Berikan berkas utuh.
```
Yang diharapkan: Satu berkas, sealed interface + 2 fungsi.
Cek setelah tempel: Tidak ada import yang hilang; JsonParser dari Gson.

### Tahap 7 — data/remote/AuthInterceptor.kt

*Menyisipkan Bearer token + mendeteksi sesi berakhir.*
Prompt untuk Claude:
```text
Buat data/remote/AuthInterceptor.kt — OkHttp Interceptor yang:

1. Mengambil token dari SessionManager (class ini akan dibuat tahap berikutnya; anggap punya properti val token: String? dan val isLoggedIn: Boolean serta fungsi markExpired()).
2. Bila token tidak kosong, tambahkan header "Authorization" = "Bearer $token" pada request.
3. Setelah chain.proceed(), bila request BUKAN endpoint /auth/ dan respons.code 401 atau 403 dan sessionManager.isLoggedIn masih true, panggil sessionManager.markExpired().
4. Kembalikan response.

Constructor: class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor. Berikan berkas utuh.
```
Yang diharapkan: Satu class, fungsi intercept lengkap.
Cek setelah tempel: Logika pengecualian endpoint /auth/ ada, agar login gagal tidak memicu logout.

### Tahap 8 — data/remote/FallbackHostInterceptor.kt

*Cadangan host agar tetap bisa konek dari emulator.*
Prompt untuk Claude:
```text
Buat data/remote/FallbackHostInterceptor.kt — OkHttp Interceptor yang menerima fallbackBaseUrl: String.

Perilaku:
1. Coba chain.proceed(request) seperti biasa.
2. Bila melempar IOException, dan host/port request berbeda dari fallback, ubah URL request ke skema/host/port fallback lalu chain.proceed sekali lagi.
3. Bila fallback null atau sama dengan host asal, lempar ulang IOException aslinya.

Pakai okhttp3.HttpUrl.Companion.toHttpUrlOrNull(). Berikan berkas utuh dengan komentar singkat penjelasan dalam bahasa Indonesia.
```
Yang diharapkan: Satu class dengan penanganan IOException.
Cek setelah tempel: Import toHttpUrlOrNull ada; tidak ada NPE saat fallback null.

### Tahap 9 — data/remote/ApiClient.kt

*Merakit OkHttp + Retrofit.*
Prompt untuk Claude:
```text
Buat data/remote/ApiClient.kt — object dengan fungsi create(sessionManager: SessionManager): ApiService.

Ketentuan:

- HttpLoggingInterceptor dengan level BODY bila BuildConfig.DEBUG, NONE bila tidak.
- OkHttpClient.Builder dengan urutan interceptor: FallbackHostInterceptor("http://127.0.0.1:3000/"), AuthInterceptor(sessionManager), logging.
- connectTimeout 5 detik (supaya fallback cepat dicoba), readTimeout 20 detik.
- Retrofit.Builder baseUrl BuildConfig.API_BASE_URL, client di atas, GsonConverterFactory.

Package com.example.ternakku.data.remote. Berikan berkas utuh.
```
Yang diharapkan: Satu object dengan konstanta FALLBACK_BASE_URL.
Cek setelah tempel: Tidak ada import BuildConfig yang salah (com.example.ternakku.BuildConfig).

### Tahap 10 — data/session/SessionManager.kt

*Penyimpanan token JWT + event sesi berakhir.*
Prompt untuk Claude:
```text
Buat data/session/SessionManager.kt:

- Constructor (context: Context), pakai SharedPreferences bernama "ternakku_session".
- Properti: token: String?, username: String, email: String, isLoggedIn: Boolean (token tidak blank).
- StateFlow<Boolean> sessionExpired yang bisa dibaca sebagai StateFlow (private MutableStateFlow di dalam).
- fun save(token, username, email) — simpan semua, set sessionExpired = false.
- fun clear() — hapus semua.
- fun markExpired() — clear() lalu sessionExpired = true.
- fun onExpiryHandled() — sessionExpired = false.

Berikan berkas utuh. Sertakan import kotlinx.coroutines.flow.*.
```
Yang diharapkan: Satu class dengan StateFlow.
Cek setelah tempel: Nama kunci SharedPreferences konsisten (token, username, email).

### Tahap 11 — data/repository/AuthRepository.kt

*Registrasi & login lewat repository.*
Prompt untuk Claude:
```text
Buat data/repository/AuthRepository.kt:

class AuthRepository(private val api: ApiService, private val sessionManager: SessionManager)

- suspend fun register(username, email, password): ApiResult<Unit> — panggil api.register, bungkus dengan safeApiCall, Success -> Success(Unit).
- suspend fun login(email, password): ApiResult<UserDto> — panggil api.login; bila token kosong kembalikan Error("Token tidak diterima dari server"); bila ada, sessionManager.save(token, user.username ?: "", user.email ?: email) lalu Success(user).
- fun isLoggedIn(): Boolean
- fun logout() = sessionManager.clear()

Pakai when pada ApiResult, jangan try/catch. Berikan berkas utuh.
```
Yang diharapkan: Satu class, 4 fungsi.
Cek setelah tempel: Token tersimpan hanya saat login sukses.

### Tahap 12 — data/repository/HewanRepository.kt

*CRUD katalog lewat repository.*
Prompt untuk Claude:
```text
Buat data/repository/HewanRepository.kt:

class HewanRepository(private val api: ApiService)

- suspend fun getAll(): ApiResult<List<HewanDto>> — ambil data.data ?: emptyList()
- suspend fun getById(id: Int): ApiResult<HewanDto> — bila data null -> Error("Data hewan tidak ditemukan")
- suspend fun create(body: HewanRequest): ApiResult<HewanDto>
- suspend fun update(id: Int, body: HewanRequest): ApiResult<HewanDto>
- suspend fun delete(id: Int): ApiResult<Unit>

Semua memakai safeApiCall dan when. Berikan berkas utuh.
```
Yang diharapkan: Satu class, 5 fungsi.
Cek setelah tempel: Tidak ada pemanggilan api tanpa safeApiCall.

### Tahap 13 — di/AppContainer.kt + TernakKuApplication.kt

*Dependency container manual.*
Prompt untuk Claude:
```text
Buat dua berkas:

1. di/AppContainer.kt — class AppContainer(context: Context) yang membuat:
   - val sessionManager = SessionManager(context)
   - private val apiService: ApiService = ApiClient.create(sessionManager)
   - val authRepository = AuthRepository(apiService, sessionManager)
   - val hewanRepository = HewanRepository(apiService)

2. TernakKuApplication.kt — class TernakKuApplication : Application() dengan lateinit var container: AppContainer (private set), dibuat di onCreate().

Berikan kedua berkas utuh.
```
Yang diharapkan: Dua berkas; container hanya dibuat sekali.
Cek setelah tempel: Manifest sudah memakai .TernakKuApplication (tahap 2).

### Tahap 14 — ui/theme/Color.kt + Theme.kt

*Tema hijau peternakan, light & dark.*
Prompt untuk Claude:
```text
Buat dua berkas tema untuk TernakKU:

1. ui/theme/Color.kt — palet bertema peternakan: hijau padang rumput sebagai primary (#2E7D4F), hijau muda untuk container (#C6F0D2), coklat tanah sebagai secondary (#7A5A34), biru sebagai tertiary (#3F6E8C). Sertakan juga warna netral untuk background, surface, surfaceVariant, onSurfaceVariant, outline, serta varian dark dan warna status (StatusTersedia hijau tua, StatusTerjual coklat, DangerRed).
2. ui/theme/Theme.kt — TernakKUTheme(darkTheme: Boolean = isSystemInDarkTheme(), content) memakai lightColorScheme/darkColorScheme dari Color.kt dan Typography yang sudah ada. Jangan memakai dynamic color.

Berikan kedua berkas utuh.
```
Yang diharapkan: Dua berkas; Theme.kt hanya berisi composable theme.
Cek setelah tempel: Tidak ada referensi ke Purple/Pink bawaan template.

### Tahap 15 — ui/components/CommonComponents.kt

*Empat komponen UI yang dipakai ulang.*
Prompt untuk Claude:
```text
Buat ui/components/CommonComponents.kt berisi 4 composable:

1. ErrorBanner(message: String, modifier) — baris berisi ikon "⚠️" dan teks, latar colorScheme.errorContainer, sudut membulat 12.dp.
2. StatusBadge(status: String?, modifier) — chip kecil; "terjual" -> label "Terjual" warna coklat, selain itu "Tersedia" warna hijau, latar warna transparan 12% alpha.
3. EmptyState(emoji, title, description, modifier, actionLabel: String? = null, onAction: (() -> Unit)? = null) — kolom terpusat berisi emoji besar, judul, deskripsi, tombol OutlinedButton bila actionLabel tidak null.
4. LoadingBox(modifier) — CircularProgressIndicator 36.dp terpusat dengan padding vertikal 48.dp.

Pakai Material 3 dan warna dari ui/theme. Berikan berkas utuh.
```
Yang diharapkan: Satu berkas, 4 fungsi @Composable.
Cek setelah tempel: Tidak ada warna hardcoded selain alpha; memakai MaterialTheme.colorScheme.

### Tahap 16 — ui/auth/LoginViewModel.kt

*State login + pemanggilan repository.*
Prompt untuk Claude:
```text
Buat ui/auth/LoginViewModel.kt:

data class LoginUiState(email: String = "", password: String = "", isLoading: Boolean = false, error: String? = null, isLoggedIn: Boolean = false)

class LoginViewModel(private val repository: AuthRepository) : ViewModel()

- private val _uiState = MutableStateFlow(LoginUiState(isLoggedIn = repository.isLoggedIn()))
- val uiState: StateFlow<LoginUiState>
- fun onEmailChange(value), fun onPasswordChange(value) — update state, error = null
- fun login() — validasi email/password tidak blank (set error "Email dan password wajib diisi"), lalu viewModelScope.launch, set isLoading, panggil repository.login, Success -> isLoggedIn = true dan password dikosongkan, Error -> set error
- fun onLoginHandled() — set isLoggedIn = false
- companion object { fun factory(repository) = viewModelFactory { initializer { LoginViewModel(repository) } } }

Berikan berkas utuh.
```
Yang diharapkan: Satu berkas, ViewModel + UiState + factory.
Cek setelah tempel: Import androidx.lifecycle.viewmodel.initializer dan viewModelFactory ada.

### Tahap 17 — ui/auth/LoginScreen.kt

*Layar login.*
Prompt untuk Claude:
```text
Buat ui/auth/LoginScreen.kt:

@Composable fun LoginScreen(viewModel: LoginViewModel, onLoggedIn: () -> Unit, onNavigateToRegister: () -> Unit)

Ketentuan:

- Ambil state dengan collectAsStateWithLifecycle().
- LaunchedEffect(state.isLoggedIn): bila true, panggil viewModel.onLoginHandled() lalu onLoggedIn().
- Layout: kolom terpusat, scrollable, imePadding. Logo bulat berisi emoji 🐄, judul "TernakKU" (headlineLarge, bold, warna primary), subjudul "Sistem Penjualan Hewan Ternak".
- Card berisi: judul "Masuk", ErrorBanner bila state.error != null, OutlinedTextField Email (keyboardType Email), OutlinedTextField Password (PasswordVisualTransformation), tombol Button "Masuk" tinggi 52.dp yang menampilkan CircularProgressIndicator saat loading, lalu baris "Belum punya akun?" + TextButton "Daftar".
- Semua input disabled saat isLoading.

Berikan berkas utuh dengan seluruh import.
```
Yang diharapkan: Satu berkas composable lengkap.
Cek setelah tempel: Tidak ada state lokal duplikat; semua dari ViewModel.

### Tahap 18 — ui/auth/RegisterViewModel.kt + RegisterScreen.kt

*Registrasi dengan validasi selaras backend.*
Prompt untuk Claude:
```text
Buat dua berkas registrasi untuk TernakKU.

1. ui/auth/RegisterViewModel.kt
   data class RegisterUiState(username, email, password, confirmPassword, isLoading, error, isRegistered) dengan properti canSubmit (username tidak blank, email tidak blank, password.length >= 8, confirmPassword == password, !isLoading) dan konstanta MIN_PASSWORD = 8.
   ViewModel dengan onUsernameChange (buang semua spasi), onEmailChange, onPasswordChange, onConfirmPasswordChange, register() yang memvalidasi: username minimal 3 karakter, tanpa spasi, email mengandung @ dan titik, password minimal 8, konfirmasi sama. Sukses -> isRegistered = true dan kosongkan password. Sertakan factory.

2. ui/auth/RegisterScreen.kt
   Empat OutlinedTextField (Username, Email, Password, Konfirmasi Password) dengan placeholder aturan masing-masing, isError + supportingText pada konfirmasi bila tidak sama, tombol "Daftar" (enabled = state.canSubmit) dengan spinner, tautan "← Kembali" dan "Sudah punya akun? Masuk". LaunchedEffect(isRegistered) memanggil onRegistered().

Berikan kedua berkas utuh.
```
Yang diharapkan: Dua berkas lengkap.
Cek setelah tempel: Aturan validasi sama dengan backend (min 8, tanpa spasi, email valid).

### Tahap 19 — ui/hewan/HewanListViewModel.kt

*State daftar + ringkasan + hapus.*
Prompt untuk Claude:
```text
Buat ui/hewan/HewanListViewModel.kt:

data class HewanListUiState(items: List<HewanDto> = emptyList(), isLoading: Boolean = false, isRefreshing: Boolean = false, error: String? = null, snackbarMessage: String? = null, deletingId: Int? = null, searchQuery: String = "") dengan properti turunan:

- visibleItems: filter nama/jenis mengandung searchQuery (ignore case)
- totalTersedia: count status != "terjual"
- totalTerjual: count status == "terjual"
- totalNilai: sum harga dari item yang status != "terjual"

class HewanListViewModel(private val repository: HewanRepository) : ViewModel()

- PENTING: state awal MutableStateFlow(HewanListUiState()) — isLoading HARUS false, kalau true request pertama tidak akan jalan.
- init { load() }
- fun load(isRefresh: Boolean = false) — guard if (isLoading && !isRefresh) return, set isLoading = !isRefresh && items.isEmpty(), panggil getAll, isi items
- fun onSearchChange(query)
- fun delete(id: Int) — guard deletingId != null, panggil repository.delete, hapus dari list, set snackbarMessage "Data hewan berhasil dihapus"
- fun onSnackbarShown()
- private fun describe(error: ApiResult.Error): String — 401/403 -> "Sesi berakhir, silakan login kembali", 404 -> "Data ternak tidak ditemukan", else error.message
- companion object factory

Berikan berkas utuh.
```
Yang diharapkan: Satu berkas dengan UiState + ViewModel.
Cek setelah tempel: isLoading awal false — ini sumber bug 'spinner abadi' kalau salah.

### Tahap 20 — ui/hewan/HewanListScreen.kt + util/Formatters.kt

*Layar daftar ternak + format Rupiah/tanggal/umur.*
Prompt untuk Claude:
```text
Buat dua berkas.

1. util/Formatters.kt — object Formatters dengan:
   - formatRupiah(value: Long): String -> "Rp 18.500.000" (NumberFormat locale in-ID)
   - toIsoDate(millis: Long): String -> yyyy-MM-dd
   - formatDisplayDate(isoDate: String?): String -> "15 Des 2024", "-" bila kosong
   - toMillis(isoDate: String?): Long?
   - umur(isoDate: String?): String? -> "1 th 11 bln", "4 bln", "< 1 bln"
   - emojiFor(jenis: String): String -> sapi 🐄, kambing 🐐, domba 🐑, ayam 🐔, bebek 🦆, kerbau 🐃, kuda 🐴, lainnya 🐾
   Pakai java.text.SimpleDateFormat (bukan java.time, agar aman di minSdk 24) dan Locale.forLanguageTag("in-ID").

2. ui/hewan/HewanListScreen.kt — Scaffold dengan:
   - TopAppBar: judul "Daftar Ternak", subjudul "Halo, <username>", aksi TextButton "Keluar"
   - Baris 3 kartu ringkasan: Tersedia, Terjual, Nilai Stok
   - OutlinedTextField pencarian dengan ikon 🔍
   - ErrorBanner bila error
   - PullToRefreshBox (Material 3) berisi: LoadingBox saat loading, EmptyState saat kosong, LazyColumn kartu hewan saat ada data
   - Kartu hewan: kotak emoji jenis, nama, StatusBadge, baris "jenis • umur", harga format Rupiah, TextButton "Hapus" (spinner bila deletingId == id)
   - ExtendedFloatingActionButton "＋ Tambah"
   - AlertDialog konfirmasi hapus
   - SnackbarHost yang menampilkan state.snackbarMessage lalu memanggil onSnackbarShown()

Parameter: viewModel, username: String, onAddClick, onItemClick: (HewanDto) -> Unit, onLogout.

Berikan kedua berkas utuh.
```
Yang diharapkan: Dua berkas; PullToRefreshBox dipakai benar (butuh @OptIn ExperimentalMaterial3Api).
Cek setelah tempel: Ringkasan cocok dengan jumlah harga; pencarian menyaring list.

### Tahap 21 — ui/hewan/HewanFormViewModel.kt + HewanFormScreen.kt

*Form tambah/ubah ternak.*
Prompt untuk Claude:
```text
Buat dua berkas form ternak.

1. ui/hewan/HewanFormViewModel.kt
   data class HewanFormUiState(hewanId: Int? = null, nama, jenis, tanggalLahir, harga: String, status = "tersedia", isLoading, isSaving, error, isSaved) dengan isEditMode (hewanId != null), konstanta STATUS_TERSEDIA/STATUS_TERJUAL, dan JENIS_OPTIONS = listOf("Sapi","Kambing","Domba","Ayam","Bebek","Kerbau","Kuda").
   class HewanFormViewModel(repository, hewanId: Int?) — init memuat getById bila hewanId != null; onNamaChange, onJenisChange, onTanggalLahirChange(isoDate), onHargaChange (filter hanya digit), onStatusChange, save() dengan validasi (nama wajib, jenis wajib, tanggal wajib, harga > 0) lalu create/update, onSavedHandled(), factory.

2. ui/hewan/HewanFormScreen.kt
   Scaffold + TopAppBar judul "Tambah Ternak"/"Ubah Data Ternak" + tombol "← Kembali".
   Field: Nama Hewan; chip FilterChip untuk JENIS_OPTIONS; OutlinedTextField jenis manual; tanggal lahir readOnly dengan tombol "Pilih" yang membuka DatePickerDialog (maxDate hari ini, simpan sebagai ISO); harga (keyboardType Number, supportingText menampilkan format Rupiah); chip status Tersedia/Terjual; tombol simpan 52.dp dengan spinner.
   LaunchedEffect(isSaved) -> onSaved().

Berikan kedua berkas utuh.
```
Yang diharapkan: Dua berkas; DatePicker memakai android.app.DatePickerDialog.
Cek setelah tempel: Mode ubah memuat data lama; simpan menutup layar dan daftar ikut berubah.

### Tahap 22 — ui/navigation/TernakKuNavHost.kt + MainActivity.kt

*Menyatukan seluruh layar.*
Prompt untuk Claude:
```text
Buat dua berkas terakhir untuk Android.

1. ui/navigation/TernakKuNavHost.kt
   - object Routes: LOGIN="login", REGISTER="register", HEWAN_LIST="hewan", HEWAN_FORM="hewan/form?hewanId={hewanId}", fun hewanForm(id: Int? = null) yang menghasilkan "hewan/form?hewanId=-1" untuk mode tambah.
   - @Composable fun TernakKuNavHost(container: AppContainer)
   - startDestination dari container.sessionManager.isLoggedIn
   - Amati container.sessionManager.sessionExpired dengan collectAsStateWithLifecycle; bila true -> onExpiryHandled() lalu navigate(LOGIN) dengan popUpTo(0) inclusive
   - composable login: ambil LoginViewModel dengan viewModel(factory = LoginViewModel.factory(container.authRepository)); onLoggedIn -> navigate(HEWAN_LIST) popUpTo(LOGIN) inclusive
   - composable register: RegisterViewModel; onRegistered -> navigate(LOGIN) popUpTo(REGISTER) inclusive
   - composable hewan: HewanListViewModel; LaunchedEffect(Unit) memuat ulang; onLogout -> authRepository.logout() lalu navigate(LOGIN) popUpTo(0) inclusive
   - composable hewan/form dengan navArgument hewanId Int default -1: nilai > 0 berarti mode ubah, selain itu tambah; gunakan viewModel(key = "hewan_form_$hewanId", factory = ...)
   - JANGAN lupa import androidx.compose.runtime.getValue (untuk delegate by) — ini penyebab error compile yang umum.

2. MainActivity.kt — ComponentActivity, enableEdgeToEdge(), ambil container dari (application as TernakKuApplication).container, setContent { TernakKUTheme { Surface(fillMaxSize) { TernakKuNavHost(container) } } }.

Berikan kedua berkas utuh.
```
Yang diharapkan: Dua berkas; semua rute terdaftar.
Cek setelah tempel: Build sukses; back setelah login tidak kembali ke layar login.

## 4. Tahap Backend (5 Tahap, Opsional)

*Backend sudah disediakan dosen lewat repository ternak-be. Bagian ini dipakai bila kamu ingin membangunnya ulang dari nol atau merapikannya. Kalau backend dosen sudah jalan, lewati bagian ini.*

### Tahap B1 — package.json + .env.example + src/config/database.js

*Fondasi backend & konfigurasi database.*
Prompt untuk Claude:
```text
Buat fondasi backend Node.js untuk aplikasi TernakKU.

1. package.json — name ternak-backend, main src/index.js, scripts: start (node src/index.js), dev (nodemon src/index.js). Dependency: express 4.19.2, sequelize 6.37.8, mysql2 3.22.3, bcrypt 5.1.1, jsonwebtoken 9.0.2, express-validator 7.3.2, dotenv 16.4.5. DevDependency: nodemon 3.1.0.

2. .env.example — PORT=3000, DB_NAME=ternak, DB_USER=root, DB_PASSWORD=, DB_HOST=127.0.0.1, DB_PORT=3306, JWT_SECRET=... Sertakan komentar bahwa DB_HOST harus 127.0.0.1 bukan localhost (di Windows localhost bisa resolve ke IPv6 ::1 sementara MySQL hanya IPv4, menyebabkan ETIMEDOUT).

3. src/config/database.js — instance Sequelize dari process.env dengan dialect mysql, logging false, pool max 5.

Berikan ketiga berkas utuh.
```
Yang diharapkan: Tiga berkas; .env.example punya komentar peringatan DB_HOST.
Cek setelah tempel: npm install berjalan tanpa error.

### Tahap B2 — src/models/*

*Dua tabel utama: User dan Katalog.*
Prompt untuk Claude:
```text
Buat tiga berkas model Sequelize untuk backend TernakKU.

1. src/models/Account.model.js — tabel User: id UUID primaryKey defaultValue UUIDV4, username STRING allowNull false unique, email STRING allowNull false unique, password STRING allowNull false.
2. src/models/Hewan.model.js — tabel Katalog: id INTEGER autoIncrement primaryKey, nama STRING notNull, jenis STRING notNull, tanggal_lahir DATEONLY allowNull true, harga INTEGER notNull, status ENUM('tersedia','terjual') defaultValue 'tersedia'.
3. src/models/index.js — gabungkan sequelize, Account, Hewan ke objek db; export { db, connectDB } dengan connectDB yang memanggil sequelize.authenticate() lalu sequelize.sync() dan mencatat log.

Berikan ketiga berkas utuh.
```
Yang diharapkan: Tiga berkas; relasi tidak diperlukan. Catatan penting untuk presentasi: soal menyebut tabel User dan Katalog, sedangkan Sequelize memetakan model Account -> tabel accounts dan model Hewan -> tabel hewans (otomatis plural). Jelaskan pemetaan ini bila ditanya.
Cek setelah tempel: Tabel accounts & hewans terbentuk otomatis saat server pertama jalan.

### Tahap B3 — Auth: validation, service, controller, middleware, routes

*Layer authentication (bcrypt + JWT).*
Prompt untuk Claude:
```text
Buat layer autentikasi backend TernakKU (Express + Sequelize).

1. src/validations/auth.validation.js — express-validator: username trim notEmpty min 3 tanpa spasi, email isEmail normalizeEmail, password min 8.
2. src/middlewares/validate.middleware.js — panggil validationResult, bila ada error balas 400 {success:false, errors: errors.array()}.
3. src/middlewares/auth.middleware.js — ambil header Authorization, wajib berawalan "Bearer "; tanpa token -> 401 {message:"Akses ditolak, token tidak ada"}; verifikasi jwt dengan process.env.JWT_SECRET; gagal -> 403 {message:"Token tidak valid atau kadaluarsa"}; sukses -> req.user = decoded lalu next().
4. src/services/auth.service.js — register(data): cek email/username sudah dipakai (dalam transaksi, lock), hash password dengan bcrypt 10, simpan, kembalikan user tanpa field password. login(email, password): cari user, bandingkan bcrypt, buat JWT {id, username} expiresIn '1d', kembalikan {token, user:{id, username}}.
5. src/controllers/auth.controller.js — register -> 201 {message:"Registrasi Berhasil", data}, login -> 200 {message:"Login Berhasil", ...result}; error -> 400/401 {message}.
6. src/routes/v1/auth.routes.js — POST /register (validasi + validate), POST /login.

Berikan keenam berkas utuh.
```
Yang diharapkan: Enam berkas; transaksi dipakai di register.
Cek setelah tempel: Register dengan password < 8 ditolak 400; login benar mengembalikan token.

### Tahap B4 — Hewan: validation, service, controller, routes

*CRUD katalog yang dilindungi JWT.*
Prompt untuk Claude:
```text
Buat layer katalog hewan backend TernakKU.

1. src/validations/hewan.validation.js — idParam (param id isInt min 1), createHewan (nama notEmpty max 100, jenis notEmpty max 50, harga isNumeric dan > 0, tanggal_lahir isDate dan tidak boleh melewati hari ini, status optional isIn ['tersedia','terjual']), updateHewan (semua optional + idParam).
2. src/services/hewan.service.js — create/getAll (order createdAt DESC)/getById/update/delete, memakai transaksi untuk create/update/delete, getById melempar Error('Hewan tidak ditemukan') bila tidak ada.
3. src/controllers/hewan.controller.js — getMany, getOne (404 bila gagal), create (201), update, remove; semua membalas {success, message, data}.
4. src/routes/v1/hewan.routes.js — router.use(authMiddleware) lalu GET /, GET /:id, POST /, PUT /:id, DELETE /:id dengan validasi + validate masing-masing.

Berikan keempat berkas utuh.
```
Yang diharapkan: Empat berkas; authMiddleware dipasang untuk seluruh route.
Cek setelah tempel: Tanpa token -> 401. Payload tidak valid -> 400 dengan errors[].

### Tahap B5 — src/index.js + src/routes/v1/index.js

*Merakit aplikasi + error handling terpusat.*
Prompt untuk Claude:
```text
Buat dua berkas perakit backend TernakKU.

1. src/routes/v1/index.js — gabungkan authRoutes pada /auth dan hewanRoutes pada /hewan.
2. src/index.js — Express app dengan:
   - express.json() dan express.urlencoded({extended:true})
   - GET /health yang menguji db.sequelize.authenticate() dan membalas 200 {status:'UP', database:'Connected'} atau 503 {status:'DOWN', error}
   - app.use('/api/v1', routes)
   - handler 404 untuk endpoint tak dikenal: {success:false, message:`Endpoint ${req.method} ${req.originalUrl} tidak ditemukan`}
   - error handler terpusat 4 argumen: petakan SequelizeValidationError dan SequelizeUniqueConstraintError ke 400 {success:false, message, errors}, SequelizeForeignKeyConstraintError ke 400, selain itu 500; selalu console.error
   - connectDB() lalu app.listen(process.env.PORT || 3000)
   - module.exports = app

Berikan kedua berkas utuh.
```
Yang diharapkan: Dua berkas; urutan middleware benar (routes sebelum 404, 404 sebelum error handler).
Cek setelah tempel: GET /health -> UP; endpoint salah -> 404 JSON; request invalid -> 400.

## 5. Prompt Perbaikan Saat Ada Error

*Kalau build gagal atau aplikasi berperilaku aneh, jangan minta Claude "perbaiki semuanya". Kirim error apa adanya dengan pola di bawah — hasilnya jauh lebih akurat.*

### Error kompilasi Kotlin
```text
Build saya gagal dengan error berikut:

<tempel teks error dari Build Output apa adanya, termasuk nama berkas dan nomor baris>

Ini isi berkas yang error:

<tempel isi berkas lengkap>

Perbaiki HANYA penyebab error tersebut. Berikan berkas itu secara utuh setelah diperbaiki, dan sebutkan dalam satu baris apa yang salah.
```

### Kode terpotong
```text
Kode yang kamu berikan terpotong di tengah. Lanjutkan dari baris terakhir yang tertulis, jangan mengulang dari awal, dan jangan menambahkan penjelasan.
```

### Semua import merah tapi build sukses
```text
Semua import di Android Studio merah (retrofit, navigation, lifecycle) tetapi ./gradlew assembleDebug BUILD SUCCESSFUL. Menurutmu penyebabnya apa dan langkah perbaikannya? Beri langkah berurutan, bukan kode.
```

### Aplikasi menampilkan pesan tidak dapat terhubung ke server
```text
Aplikasi menampilkan "Tidak dapat terhubung ke server. Pastikan backend sudah berjalan." padahal backend hidup di localhost:3000 dan /health mengembalikan UP.

Jelaskan kemungkinan penyebabnya untuk kasus emulator Android, lalu berikan perbaikan pada ApiClient yang bisa menangani kasus host 10.0.2.2 tidak terjangkau (fallback ke 127.0.0.1).
```

### Daftar ternak berputar terus
```text
Layar daftar ternak hanya menampilkan loading spinner terus-menerus, tidak pernah muncul data dan tidak ada pesan error. Backend sehat.

Ini isi HewanListViewModel saya:

<tempel isi berkas>

Temukan penyebabnya dan perbaiki. Berikan berkas utuh.
```

### Error 401 setelah login
```text
Setelah login berhasil, setiap request ke /api/v1/hewan dibalas 401 "Akses ditolak, token tidak ada".

Ini isi AuthInterceptor dan SessionManager saya:

<tempel kedua berkas>

Cari penyebabnya dan perbaiki. Berikan berkas utuh.
```

### Minta penjelasan untuk presentasi
```text
Saya harus mempresentasikan project ini dan dosen akan bertanya. Jelaskan secara ringkas:

1. Mengapa memakai MVVM dan apa peran ViewModel di aplikasi ini?
2. Bagaimana alur token JWT dari login sampai dipakai pada request CRUD?
3. Apa perbedaan authentication dan authorization pada project ini?
4. Mengapa token disimpan di SharedPreferences, dan apa risikonya?

Jawab singkat, maksimal 3 kalimat per poin, dalam bahasa Indonesia.
```

## 6. Checklist Verifikasi Akhir

Claude tidak bisa menjalankan aplikasi, jadi verifikasi ada di tanganmu. Jalankan berurutan.

| No | Yang diperiksa | Cara memeriksa |
| --- | --- | --- |
| 1 | Gradle sync sukses tanpa garis merah di seluruh berkas .kt | Android Studio → Build → Make Project |
| 2 | APK terpasang di emulator | Run ▶ (backend harus sudah jalan) |
| 3 | Layar login tampil dengan tema hijau | Buka aplikasi |
| 4 | Register akun baru berhasil | Isi username/email/password 8+ → Daftar → kembali ke login |
| 5 | Login berhasil masuk daftar | Masuk dengan akun tadi |
| 6 | Daftar ternak memuat data dari API | Ringkasan Tersedia/Terjual/Nilai Stok muncul |
| 7 | Tambah ternak berhasil | FAB Tambah → isi form → Simpan → data muncul |
| 8 | Ubah ternak berhasil | Klik kartu → ubah status jadi Terjual → badge berubah |
| 9 | Hapus ternak berhasil | Hapus → dialog konfirmasi → data hilang |
| 10 | Sesi bertahan | Tutup aplikasi lalu buka lagi → langsung daftar |
| 11 | Logout berfungsi | Keluar → kembali ke login |
| 12 | Error tertangani | Login password salah → muncul banner, tidak crash |

### 6.1 Bila ada yang gagal

- Kompilasi gagal → pakai prompt "Error kompilasi Kotlin" dengan teks error lengkap.
- Aplikasi crash saat dibuka → cek Logcat, cari baris FATAL EXCEPTION, tempel ke Claude.
- Data tidak muncul → pastikan backend jalan (curl /health), lalu cek Logcat untuk respons HTTP.
- Spinner terus → periksa state awal isLoading di ViewModel harus false.

## 7. Catatan Penting

Hal yang perlu kamu sadari saat memakai dokumen ini:

- Claude AI Chat tidak bisa menjalankan Gradle, emulator, atau npm. Semua eksekusi tetap kamu lakukan di Android Studio dan terminal.
- Kode dari chat harus disalin manual ke berkas. Pastikan nama paket dan nama berkas persis seperti yang tertulis, karena Kotlin sensitif terhadap keduanya.
- Jangan meminta Claude menulis lebih dari satu berkas besar sekaligus — hasilnya sering terpotong di tengah.
- Bila percakapan sudah sangat panjang dan Claude mulai lupa konteks, tempel ulang blok Konteks Tetap (bagian 2).
- Selalu baca kode yang dihasilkan. Saat presentasi, pertanyaan dosen menguji pemahamanmu, bukan kode itu sendiri.
- Jangan menempelkan password, token JWT asli, atau kredensial apa pun ke dalam chat AI.
*Transparansi penggunaan AI: dokumen ini disusun sebagai lampiran sesuai ketentuan UCP 2 butir B.4 (diperbolehkan memakai bantuan AI dengan syarat melampirkan prompting dalam bentuk dokumen Word). Seluruh kode hasil AI tetap harus ditinjau, dijalankan, dan diverifikasi sendiri sebelum dikumpulkan.*