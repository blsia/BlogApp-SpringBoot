# BlogApp — Spring Boot (Day 1 – Day 2)

> **Catatan:** folder `frontend/` adalah template React + Vite + TypeScript yang dipakai sebagai media belajar dan uji coba API. Fokus utama repo ini adalah **backend Spring Boot** yang dibangun dari awal.

## Struktur Repository

```
BlogApp-SpringBoot/
├── pom.xml            # project Spring Boot (Maven) — di root agar IntelliJ auto-import
├── src/               # source backend (main + test)
├── mvnw, mvnw.cmd     # Maven wrapper (+ folder .mvn/)
├── frontend/          # template React + Vite (media belajar API)
├── docker-compose.yml # PostgreSQL + Adminer
└── README.md
```

## Ringkasan Day 1

Fokus membangun fondasi backend: setup project Spring Boot, model data blog (category, post, tag, user), koneksi ke PostgreSQL, repository JPA, service, mapper DTO, dan endpoint REST pertama (`GET /api/v1/categories`).

## Ringkasan Day 2

Melanjutkan fondasi ke arah API yang lengkap dan aman:

- **Struktur project** dirapikan: isi folder `backend/` dinaikkan ke **root** sejajar `README.md` agar IntelliJ otomatis mendeteksi proyek Maven (`pom.xml`, `src/`, `mvnw`, `.mvn/`).
- **CRUD kategori**: `POST` dan `DELETE /api/v1/categories/{id}`, lengkap dengan validasi input, cek duplikat nama, dan penolakan hapus kategori yang masih dipakai post.
- **Error handling terpusat**: `ErrorController` + `ApiErrorResponse` (status/konflik/validasi konsisten).
- **Spring Security + JWT**: dependency baru, `POST /api/v1/auth/login`, `BlogUserDetailsService`, `SecurityConfig`, dan generator token JWT HS256. *Filter validasi Bearer token masih rencana berikutnya.*

## Tech Stack

- Java 21
- Spring Boot 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-security`)
- Spring Data JPA + Hibernate 7
- PostgreSQL 19 (lewat Docker Compose, + Adminer) & H2 (database in-memory untuk test)
- Lombok (entity & boilerplate)
- MapStruct 1.6.3 (mapping entity ↔ DTO)
- JJWT 0.11.5 (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) untuk JWT
- Maven wrapper (`./mvnw`)
- JUnit 5

## Yang Sudah Dibuat di Backend

### 1. Entity JPA (`Domain/Entity`)

| Entity | Tabel | Field utama | Relasi |
|---|---|---|---|
| `Category` | `categories` | `id` (UUID), `name` (unique) | `@OneToMany` ke `Post` |
| `Post` | `posts` | `id`, `title`, `content` (TEXT), `status`, `readingTime`, `createdAt`, `updatedAt` | `@ManyToOne` ke `User` & `Category`, `@ManyToMany` ke `Tag` |
| `Tag` | `tags` | `id`, `name` (unique) | `@ManyToMany` (mappedBy `tags`) ke `Post` |
| `User` | `users` | `id`, `email` (unique), `password`, `name`, `createdAt` | `@OneToMany` ke `Post` |

- ID menggunakan `@GeneratedValue(strategy = GenerationType.UUID)`.
- `createdAt` / `updatedAt` diisi otomatis via `@PrePersist` dan `@PreUpdate`.
- `PostStatus` adalah enum (`DRAFT`, `PUBLISHED`) dan disimpan sebagai string.

### 2. Repository (`repositories`)

Empat interface `JpaRepository` dengan tipe ID `UUID`:
- `CategoryRepository` — punya query khusus `findAllWithPostCount()`:
  ```java
  @Query("SELECT c FROM Category c LEFT JOIN FETCH c.posts")
  ```
  dipakai untuk mengambil kategori beserta postingannya sekaligus, plus `existsByNameIgnoreCase(String name)` untuk cek duplikat.
- `UserRepository` — `findByEmail(String email)` dipakai `BlogUserDetailsService` saat login.
- `PostRepository`, `TagRepository` — CRUD standar (siap dikembangkan).

### 3. Service (`Service` / `Service/impl`)

- `CategoryService`: `listCategories()`, `createCategory(Category)`, `deleteCategory(UUID)`.
- `CategoryServiceImpl`:
  - `listCategories()` memanggil `findAllWithPostCount()`;
  - `createCategory()` menolak nama yang sudah ada (case-insensitive) dengan `IllegalArgumentException`;
  - `deleteCategory()` (`@Transactional`) menolak hapus jika kategori masih punya post (`IllegalStateException`), atau id tidak ditemukan (`IllegalArgumentException`).
- `AuthenticationService` / `AuthenticationServiceImpl`: `authenticate(email, password)` via `AuthenticationManager`, dan `generateToken(UserDetails)` membuat JWT HS256 berumur 24 jam dengan kunci dari `jwt.secret`.

### 4. DTO & Mapper (`Domain/dtos`, `mappers`)

- `CategoryDto`: `id`, `name`, `postCount`.
- `CreateCategoryRequest`: `name` dengan `@NotBlank`, `@Size(min = 2, max = 50)`, `@Pattern(regexp = "^[\\w\\s-]+$")`.
- `LoginRequest` (`email`, `password`), `AuthResponse` (`token`, `expiresIn`), `ApiErrorResponse` (`status`, `message`, `errors`).
- `CategoryMapper` (MapStruct, `componentModel = "spring"`):
  - memetakan `Category` → `CategoryDto` dan `CreateCategoryRequest` → `Category`;
  - `calculatePostCount()` menghitung **hanya post dengan status `PUBLISHED`** (post `DRAFT` tidak dihitung);
  - mengembalikan `0` kalau `posts` bernilai `null`.

### 5. Controller / Endpoint (`Controller`)

| Method | Endpoint | Response |
|---|---|---|
| `GET` | `/api/v1/categories` | `200 OK` — array `CategoryDto` |
| `POST` | `/api/v1/categories` | `201 Created` — `CategoryDto` |
| `DELETE` | `/api/v1/categories/{id}` | `204 No Content` |
| `POST` | `/api/v1/auth/login` | `200 OK` — `AuthResponse` (`token`, `expiresIn`) |

Contoh response `GET`:
```json
[
  { "id": "e3eb0171-b195-483f-815c-64be32b4cbd0", "name": "Java", "postCount": 0 }
]
```

Contoh `POST /api/v1/auth/login`:
```json
{ "email": "user@example.com", "password": "password123" }
```
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9...", "expiresIn": 86400 }
```

### 6. Konfigurasi Database & Security

`src/main/resources/application.properties`:
- JDBC: `jdbc:postgresql://localhost:5432/postgres`
- user/password: `postgres` / `postgres`
- `spring.jpa.hibernate.ddl-auto=update`
- `jwt.secret=...` (minimal 32 byte untuk HS256)
- SQL ditampilkan & diformat (untuk belajar)
- `docker-compose.yml` menyediakan container PostgreSQL + Adminer (port `8888`)
- `src/test/resources/application.properties` memakai H2 in-memory (`create-drop`) agar test tidak menyentuh PostgreSQL

`SecurityConfig`:
- `SessionCreationPolicy.STATELESS`, CSRF dimatikan
- `GET /api/v1/posts/**`, `GET /api/v1/categories/**`, `GET /api/v1/tags/**`, dan `/api/v1/auth/**` → `permitAll()`
- selain itu → `authenticated()`
- `PasswordEncoder` delegating, `AuthenticationManager`, `BlogUserDetailsService` (`@Service`)

### 7. Testing

- `./mvnw clean verify` → `BUILD SUCCESS`, `BlogApplicationTests.contextLoads` lulus, jar terbentuk
- Endpoint diuji langsung ke `:8080` dan lewat proxy Vite `:5173`
- `POST /api/v1/auth/login` → `200` + JWT; `POST /api/v1/categories` tanpa token → `403`

## Perbaikan yang Dilakukan di Day 1

Beberapa kesalahan ketemu saat pertama kali menjalankan aplikasi dan sudah diperbaiki:

1. **Component scan** — kelas utama dipindah ke package `com.example.Blog` supaya Spring menemukan controller, service, dan repository (sebelumnya `Found 0 JPA repository interfaces` dan endpoint `404`).
2. **`@Entity` hilang** — ditambahkan ke `Post` dan `Tag`; asociasi `Category.posts` gagal di-init tanpa itu.
3. **Typo query JPQL** — `FROM c ... c.Posts` diperbaiki jadi `FROM Category c ... c.posts`.
4. **Typo nama field DTO** — `postCounts` diganti `postCount` agar cocok dengan mapper dan JSON yang diharapkan frontend.
5. **Frontend (template)** — beberapa error TypeScript dibersihkan supaya `npm run build` lolos (tipe `Level` di editor, signature `login(email, password)`, import/variabel yang tidak dipakai).

## Day 2 — Yang Ditambahkan

### 1. Struktur root & dependency baru
- Isi `backend/` (`pom.xml`, `src/`, `mvnw`, `mvnw.cmd`, `.mvn/`, `target/`) dinaikkan ke **root repo** sejajar `README.md` supaya IntelliJ mendeteksi Maven dan auto-import berjalan. Folder `backend/` dihapus.
- `pom.xml` ditambah: `spring-boot-starter-security` dan `io.jsonwebtoken` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson` `0.11.5`), serta `jwt.secret` di `application.properties` dan `src/test/resources/application.properties`.

### 2. Create & Delete kategori
- `CreateCategoryRequest` + `@Valid` + `CategoryMapper.toEntity()` + `CategoryService.createCategory()` → `POST /api/v1/categories` (`201`), cek duplikat via `existsByNameIgnoreCase` (`400`).
- `DELETE /api/v1/categories/{id}` → `204`; `400` kalau id tidak ada; `409` kalau kategori masih punya post.

### 3. Error handling terpusat
- `ErrorController` (`@ControllerAdvice`) dan `ApiErrorResponse` (`status`, `message`, `errors`):
  - `IllegalArgumentException` → `400`
  - `IllegalStateException` → `409`
  - exception lain → `500`

### 4. Spring Security + JWT (tahap awal)
- `SecurityConfig` (`SecurityFilterChain`, `PasswordEncoder`, `AuthenticationManager`, stateless, CSRF off).
- `BlogUserDetails`, `BlogUserDetailsService`, `UserRepository.findByEmail`.
- `AuthenticationService` / `AuthenticationServiceImpl`: `authenticate()` + `generateToken()` (JWT HS256, expiry 24 jam).
- `AuthController` → `POST /api/v1/auth/login` (`200`, `AuthResponse`).
- **Belum ada** `JwtAuthenticationFilter` yang memvalidasi `Authorization: Bearer <token>`, jadi token baru sebatas di-issue; endpoint selain `permitAll` masih menolak.

## Perbaikan yang Dilakukan di Day 2

Kesalahan yang muncul saat menjalankan lifecycle Maven (`clean test` / `clean verify`) dan pengujian endpoint:

1. **Typo return type** — `RensposeEntity` → `ResponseEntity`, dan `CategoryMapper.toDto()` → `categoryMapper.toDto()` (compile error).
2. **Query derivation Spring Data** — `existByNameIgnoreCase` → `existsByNameIgnoreCase` (`No property 'existByName' found`).
3. **Regex validasi** — `"^[//w//s-]+$"` → `"^[\\w\\s-]+$"`; sebelumnya nama wajar seperti `"Java"` selalu kena `400`.
4. **Delete kategori** — `void deleteCategory(UUID id);` di controller (bukan pemanggilan service), self-injection + recursive call + `return ResponseEntity` di method `void` pada service impl; diperbaiki dengan `@Transactional`, `findById().orElseThrow(...)`, cek `getPosts()`, lalu `categoryRepository.delete(category)`.
5. **`pom.xml` rusak** — blok `jjwt-jackson` salah tag penutup & kurang versi/scope, plus `spring-boot-starter-security` duplikat; diperbaiki (`Non-parseable POM`).
6. **Auth WIP** — kurang `;` / `)` / `}`, `@Value("${jwt.secret")` kurang `}`, `generateToken` mengembalikan `""`, kurang `@Service`, `@PostMapping("/login")`, `@ExceptionHandler` untuk `IllegalArgumentException`, parameter `@ExceptionHandler(IllegalStateException)` salah tipe, import Tomcat `Authentication` yang keliru, dan method sisa `UserRepository.Email(...)`.
7. **Test** — `src/test/resources/application.properties` ditambah `jwt.secret` agar `contextLoads` tidak gagal resolve placeholder; H2 dipakai supaya test tidak bergantung PostgreSQL.

Hasil akhir: `./mvnw clean verify` → `BUILD SUCCESS` (`BlogApplicationTests.contextLoads` lulus).

## Rencana Endpoint Berikutnya (belum dibuat)

- `JwtAuthenticationFilter` + whitelist/authorization agar token dari `/auth/login` dipakai untuk `POST`/`DELETE`
- `PUT /api/v1/categories/{id}`
- `GET/POST/PUT/DELETE /api/v1/posts` dan `/api/v1/posts/drafts`
- `GET/POST/DELETE /api/v1/tags`

## Cara Menjalankan

```bash
# 1. Nyalakan database (dari root repo)
docker compose up -d

# 2. (opsional) cek build & test
./mvnw clean verify

# 3. Jalankan backend (dari root repo, pom.xml sudah di root)
./mvnw spring-boot:run
# API: http://localhost:8080/api/v1/categories
# Login: POST http://localhost:8080/api/v1/auth/login

# 4. (opsional) jalankan template frontend
cd frontend
npm install
npm run dev
# proxy /api → http://localhost:8080 sudah diset di vite.config.ts
```

## Struktur Source Backend

```
src/main/java/com/example/Blog/
├── BlogApplication.java
│
├── common/                          # shared kernel lintas modul
│   ├── dto/                         ApiErrorResponse.java
│   └── exception/                   ErrorController.java
│
├── security/                        # modul keamanan & autentikasi
│   ├── config/                      SecurityConfig.java, JwtAuthenticationFilter.java
│   ├── controller/                  AuthController.java
│   ├── domain/
│   │   ├── dto/                     LoginRequest.java, AuthResponse.java
│   │   └── entity/                  User.java
│   ├── repository/                  UserRepository.java
│   ├── service/                     AuthenticationService.java
│   │   └── impl/                    AuthenticationServiceImpl.java
│   └── userdetails/                 BlogUserDetails.java, BlogUserDetailsService.java
│
├── category/                        # modul manajemen kategori
│   ├── controller/                  CategoryController.java
│   ├── domain/
│   │   ├── dto/                     CategoryDto.java, CreateCategoryRequest.java
│   │   └── entity/                  Category.java
│   ├── mapper/                      CategoryMapper.java
│   ├── repository/                  CategoryRepository.java
│   └── service/                     CategoryService.java
│       └── impl/                    CategoryServiceImpl.java
│
├── post/                            # modul manajemen post/artikel
│   ├── domain/
│   │   ├── entity/                  Post.java
│   │   └── enums/                   PostStatus.java
│   └── repository/                  PostRepository.java
│
└── tag/                             # modul manajemen tag
    ├── controller/                  TagController.java
    ├── domain/
    │   ├── dto/                     TagResponse.java
    │   └── entity/                  Tag.java
    ├── mapper/                      TagMapper.java
    ├── repository/                  TagRepository.java
    └── service/                     TagService.java
        └── impl/                    TagServiceImpl.java
```
