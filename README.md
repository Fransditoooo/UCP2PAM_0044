# TernakKU — RESTful Backend API

REST API **Node.js/Express + Sequelize + MySQL** untuk aplikasi TernakKU.
Seluruh endpoint katalog hewan dilindungi **JSON Web Token (JWT)**.

> Branch `backend` berisi source code backend.
> Source code aplikasi Android ada di branch **`main`**.

---

## 1. Menjalankan

### Prasyarat
- Node.js 18+
- MySQL (XAMPP / Laragon / MySQL Server)

### Langkah

```bash
# 1. install dependency
npm install

# 2. siapkan environment
cp .env.example .env      # Windows: copy .env.example .env

# 3. nyalakan MySQL (contoh XAMPP)
#    C:\xampp\mysql_start.bat

# 4. buat database (sekali saja)
#    C:\xampp\mysql\bin\mysql.exe -u root -e "CREATE DATABASE IF NOT EXISTS ternak"

# 5. jalankan
npm start        # atau: npm run dev  (nodemon)
```

Tabel `accounts` dan `hewans` dibuat otomatis oleh `sequelize.sync()` saat server
pertama kali terhubung ke database.

Cek server:

```bash
curl http://localhost:3000/health
# {"status":"UP","message":"Server and Database are running smoothly","database":"Connected"}
```

### Environment (`.env`)

| Key | Contoh | Keterangan |
| --- | --- | --- |
| `PORT` | `3000` | Port API |
| `DB_NAME` | `ternak` | Nama database |
| `DB_USER` | `root` | User MySQL |
| `DB_PASSWORD` | *(kosong)* | Password MySQL |
| `DB_HOST` | `127.0.0.1` | **Jangan `localhost`** — di Windows bisa resolve ke IPv6 `::1` sedangkan MySQL hanya IPv4 → `ETIMEDOUT` |
| `DB_PORT` | `3306` | Port MySQL |
| `JWT_SECRET` | *(string acak)* | Kunci tanda tangan JWT |

---

## 2. Struktur database (model Sequelize)

Dua tabel utama sesuai ketentuan UCP 2:

**`accounts` (tabel User — credentials pengguna)** — `src/models/Account.model.js`

| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | UUID (PK) | `UUIDV4` |
| `username` | STRING | unik, wajib |
| `email` | STRING | unik, wajib |
| `password` | STRING | hash bcrypt, wajib |
| `createdAt` / `updatedAt` | DATETIME | otomatis |

**`hewans` (tabel Katalog — data katalog hewan)** — `src/models/Hewan.model.js`

| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| `id` | INTEGER (PK) | auto increment |
| `nama` | STRING | wajib |
| `jenis` | STRING | wajib |
| `tanggal_lahir` | DATEONLY | opsional |
| `harga` | INTEGER | wajib |
| `status` | ENUM | `tersedia` / `terjual`, default `tersedia` |
| `createdAt` / `updatedAt` | DATETIME | otomatis |

---

## 3. Endpoint

Base URL: `http://localhost:3000/api/v1`

| Method | Endpoint | Auth | Body |
| --- | --- | --- | --- |
| GET | `/health` | – | – |
| POST | `/auth/register` | – | `username` (min 3, tanpa spasi), `email`, `password` (min 8) |
| POST | `/auth/login` | – | `email`, `password` → `{ token, user }` |
| GET | `/hewan` | Bearer | – |
| GET | `/hewan/:id` | Bearer | – |
| POST | `/hewan` | Bearer | `nama`, `jenis`, `tanggal_lahir` (YYYY-MM-DD), `harga` (> 0), `status` |
| PUT | `/hewan/:id` | Bearer | sama seperti POST (semua opsional) |
| DELETE | `/hewan/:id` | Bearer | – |

### Contoh

```bash
# register
curl -X POST http://localhost:3000/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"peternak01","email":"peternak01@mail.com","password":"password123"}'

# login → simpan token
TOKEN=$(curl -s -X POST http://localhost:3000/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"peternak01@mail.com","password":"password123"}' | jq -r .token)

# CRUD hewan (wajib Bearer token)
curl http://localhost:3000/api/v1/hewan -H "Authorization: Bearer $TOKEN"
curl -X POST http://localhost:3000/api/v1/hewan -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nama":"Sapi Limousin A","jenis":"Sapi","tanggal_lahir":"2024-12-15","harga":18500000}'
```

Tanpa token:

```json
{ "message": "Akses ditolak, token tidak ada" }   // 401
```

---

## 4. Penanganan error

| Status | Kondisi | Bentuk respons |
| --- | --- | --- |
| 400 | Validasi `express-validator` gagal | `{ "success": false, "errors": [{ "msg": "...", "path": "..." }] }` |
| 400 | Register email/username sudah dipakai | `{ "message": "Email sudah digunakan" }` |
| 401 | Login gagal | `{ "message": "Password salah" }` |
| 401 | Tanpa token | `{ "message": "Akses ditolak, token tidak ada" }` |
| 403 | Token tidak valid/kadaluarsa | `{ "message": "Token tidak valid atau kadaluarsa" }` |
| 404 | Endpoint tidak ada | `{ "success": false, "message": "Endpoint ... tidak ditemukan" }` |
| 500 | Error tak terduga | `{ "success": false, "message": "..." }` |

Semua error dari controller maupun Sequelize ditangani **error handler terpusat** di `src/index.js`.

---

## 5. Struktur folder

```
src/
├── index.js                 # Express app, /health, 404 & error handler
├── config/database.js       # Koneksi Sequelize (MySQL)
├── models/                  # Account (User), Hewan (Katalog)
├── routes/v1/               # auth.routes.js, hewan.routes.js
├── controllers/             # auth.controller.js, hewan.controller.js
├── services/                # auth.service.js, hewan.service.js
├── validations/             # express-validator (auth, hewan)
└── middlewares/             # auth.middleware.js (JWT), validate.middleware.js
```

Pola: **route → validation → middleware → controller → service → model**.
