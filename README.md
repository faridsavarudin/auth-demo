# auth-demo

Sistem registrasi & login sederhana berbasis **Spring Boot 3.3** dan **Java 17**.
Akun disimpan **di memori** (hilang saat aplikasi berhenti). Password diamankan
menggunakan **BCrypt** — tidak pernah disimpan sebagai teks biasa.

## Apa isinya

- Registrasi akun dengan email + password.
- Login dengan verifikasi email + password yang aman.
- Validasi format email dan panjang password.
- Tolak email duplikat saat registrasi.
- Password di-hash pakai `BCryptPasswordEncoder`.
- REST endpoint, controller dan service terpisah.
- Arsitektur berorientasi SOLID + clean architecture (dependensi mengarah ke dalam).

## Alur

### Registrasi (`POST /register`)

1. Terima `email` + `password` (JSON atau form-urlencoded).
2. Validasi: email format valid (`@Email`), tidak kosong, password minimal 8 karakter.
   - Gagal → `400 Bad Request`.
3. Normalisasi email (trim + lowercase).
4. Cek duplikat.
   - Sudah ada → `409 Conflict`.
5. Hash password dengan BCrypt.
6. Simpan akun ke memori.
7. Balas `User registered successfully.` (200).

### Login (`POST /login`)

1. Terima `email` + `password`.
2. Normalisasi email.
3. Cari akun + cocokkan password dengan `PasswordEncoder.matches()`.
   - Tidak ketemu / password salah → `401 Unauthorized` (pesan seragam, tidak bocorkan mana yang salah).
4. Balas `Login successful` (200).

## Cara menjalankan

Prasyarat: **JDK 17** + **Maven**.

```bash
# arahkan ke JDK 17 (contoh path di macOS)
export JAVA_HOME="/Users/farid/Library/Java/JavaVirtualMachines/jbr-17.0.14/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

# masuk ke folder proyek
cd auth-demo

# jalankan (default port 8080)
mvn spring-boot:run

# atau pakai port lain (8080 bisa dipakai nginx/proses lain)
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8090
```

Aplikasi siap di `http://localhost:8080` (atau port yang dipilih).

## Cara mengetest

Jalankan semua test (unit + integrasi):

```bash
mvn test
```

Hasil: 15 test — `AuthControllerTest` (integrasi MockMvc), `AccountServiceImplTest` (unit Mockito), `InMemoryAccountRepositoryTest` (unit).

Test manual pakai curl setelah aplikasi berjalan:

```bash
# registrasi
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "email=test@example.com&password=mypassword"

# login
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"mypassword"}'
```

## Endpoint

| Method | Path      | Content-Type yang didukung         | Sukses (200)                    | Gagal |
|--------|-----------|------------------------------------|---------------------------------|-------|
| POST   | /register | `application/json`, `application/x-www-form-urlencoded` | `User registered successfully.` | 409 email duplikat · 400 format salah |
| POST   | /login    | `application/json`, `application/x-www-form-urlencoded` | `Login successful`              | 401 email/password salah |

## Contoh request & response

### Registrasi sukses

Request (JSON):

```http
POST /register HTTP/1.1
Content-Type: application/json

{"email":"test@example.com","password":"mypassword"}
```

Response:

```
HTTP/1.1 200 OK

User registered successfully.
```

Request (form-urlencoded):

```http
POST /register HTTP/1.1
Content-Type: application/x-www-form-urlencoded

email=test@example.com&password=mypassword
```

Response:

```
HTTP/1.1 200 OK

User registered successfully.
```

### Registrasi email duplikat

Request:

```json
{"email":"test@example.com","password":"mypassword"}
```

Response:

```
HTTP/1.1 409 Conflict

Email already registered.
```

### Registrasi email tidak valid

Request:

```json
{"email":"not-an-email","password":"mypassword"}
```

Response:

```
HTTP/1.1 400 Bad Request

Validation failed.
```

### Registrasi password terlalu pendek

Request:

```json
{"email":"test@example.com","password":"short"}
```

Response:

```
HTTP/1.1 400 Bad Request

Validation failed.
```

### Login sukses

Request:

```json
{"email":"test@example.com","password":"mypassword"}
```

Response:

```
HTTP/1.1 200 OK

Login successful
```

### Login password salah / email tidak terdaftar

Request:

```json
{"email":"test@example.com","password":"wrongpass"}
```

Response:

```
HTTP/1.1 401 Unauthorized

Invalid email or password.
```

## Aturan

- Email dinormalisasi lowercase + trim; duplikat ditolak.
- Format email divalidasi (`@Email`), password minimal 8 karakter.
- Password tidak pernah disimpan teks biasa — di-hash pakai `BCryptPasswordEncoder`.
- Login verifikasi via `PasswordEncoder.matches()` (perbandingan aman).
- Pesan error login disamakan (`Invalid email or password.`) supaya tidak membocorkan mana yang salah.

## Struktur (clean architecture, dependency ke dalam)

```
src/main/java/com/amprok/auth/
  AuthApplication.java             # main + bean PasswordEncoder (BCrypt)
  controller/
    AuthController.java            # REST, hanya tahu interface AccountService
    GlobalExceptionHandler.java    # 409/401/400
  service/
    AccountService.java            # port (interface) use-case
    AccountServiceImpl.java        # implementasi use-case
  repository/
    AccountRepository.java         # port (interface) penyimpanan
    InMemoryAccountRepository.java # implementasi in-memory
  model/Account.java               # entitas domain
  dto/CredentialsRequest.java      # DTO + validasi
  exception/                       # DuplicateEmail, InvalidCredentials

src/test/java/com/amprok/auth/
  AuthControllerTest.java               # integrasi MockMvc
  service/AccountServiceImplTest.java   # unit (Mockito)
  repository/InMemoryAccountRepositoryTest.java # unit
```

## SOLID

- **S** — controller (HTTP), service (use-case), repository (persistensi) terpisah.
- **O** — interface `AccountService`/`AccountRepository` terbuka untuk implementasi baru tanpa ubah pemanggil.
- **L** — `AccountServiceImpl`/`InMemoryAccountRepository` pengganti drop-in dari interface.
- **I** — interface kecil, satu tanggung jawab.
- **D** — controller → `AccountService` (interface), service → `AccountRepository` (interface), `PasswordEncoder` (interface Spring). Semua disuntik via constructor.
