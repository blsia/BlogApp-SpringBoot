# BlogApp — Spring Boot (Day 1)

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

Hari ini fokus membangun fondasi backend: setup project Spring Boot, model data blog (category, post, tag, user), koneksi ke PostgreSQL, repository JPA, service, mapper DTO, dan endpoint REST pertama.

## Tech Stack

- Java 21
- Spring Boot 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- Spring Data JPA + Hibernate 7
- PostgreSQL 19 (lewat Docker Compose, + Adminer)
- Lombok (entity & boilerplate)
- MapStruct 1.6.3 (mapping entity → DTO)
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
  dipakai untuk mengambil kategori beserta postingannya sekaligus.
- `PostRepository`, `TagRepository`, `UserRepository` — CRUD standar (siap dikembangkan).

### 3. Service (`Service` / `Service/impl`)

- `CategoryService` berisi kontrak `listCategories()`.
- `CategoryServiceImpl` mengambil data dari `CategoryRepository.findAllWithPostCount()`.

### 4. DTO & Mapper (`Domain/dtos`, `mappers`)

- `CategoryDto`: `id`, `name`, `postCount`.
- `CategoryMapper` (MapStruct, `componentModel = "spring"`):
  - memetakan `Category` → `CategoryDto`;
  - `calculatePostCount()` menghitung **hanya post dengan status `PUBLISHED`** (post `DRAFT` tidak dihitung);
  - mengembalikan `0` kalau `posts` bernilai `null`.

### 5. Controller / Endpoint (`Controller`)

| Method | Endpoint | Response |
|---|---|---|
| `GET` | `/api/v1/categories` | `200 OK` — array `CategoryDto` |

Contoh response:
```json
[
  { "id": "e3eb0171-b195-483f-815c-64be32b4cbd0", "name": "Java", "postCount": 0 }
]
```

### 6. Konfigurasi Database

`src/main/resources/application.properties`:
- JDBC: `jdbc:postgresql://localhost:5432/postgres`
- user/password: `postgres` / `postgres`
- `spring.jpa.hibernate.ddl-auto=update`
- SQL ditampilkan & diformat (untuk belajar)
- `docker-compose.yml` menyediakan container PostgreSQL + Adminer (port `8888`)

### 7. Testing

- `./mvnw clean compile` → sukses
- `./mvnw test` → `BlogApplicationTests.contextLoads` sukses
- Endpoint diuji langsung ke `:8080` dan lewat proxy Vite `:5173` → `200`

## Perbaikan yang Dilakukan di Day 1

Beberapa kesalahan ketemu saat pertama kali menjalankan aplikasi dan sudah diperbaiki:

1. **Component scan** — kelas utama dipindah ke package `com.example.Blog` supaya Spring menemukan controller, service, dan repository (sebelumnya `Found 0 JPA repository interfaces` dan endpoint `404`).
2. **`@Entity` hilang** — ditambahkan ke `Post` dan `Tag`; asociasi `Category.posts` gagal di-init tanpa itu.
3. **Typo query JPQL** — `FROM c ... c.Posts` diperbaiki jadi `FROM Category c ... c.posts`.
4. **Typo nama field DTO** — `postCounts` diganti `postCount` agar cocok dengan mapper dan JSON yang diharapkan frontend.
5. **Frontend (template)** — beberapa error TypeScript dibersihkan supaya `npm run build` lolos (tipe `Level` di editor, signature `login(email, password)`, import/variabel yang tidak dipakai).

## Rencana Endpoint Berikutnya (belum dibuat)

- `POST/PUT/DELETE /api/v1/categories`
- `GET/POST/PUT/DELETE /api/v1/posts` dan `/api/v1/posts/drafts`
- `GET/POST/DELETE /api/v1/tags`
- `POST /api/v1/auth/login`

## Cara Menjalankan

```bash
# 1. Nyalakan database (dari root repo)
docker compose up -d

# 2. Jalankan backend (dari root repo, pom.xml sudah di root)
./mvnw spring-boot:run
# API: http://localhost:8080/api/v1/categories

# 3. (opsional) jalankan template frontend
cd frontend
npm install
npm run dev
# proxy /api → http://localhost:8080 sudah diset di vite.config.ts
```

## Struktur Source Backend

```
src/main/java/com/example/Blog/
├── BlogApplication.java
├── Controller/        CategoryController.java
├── Service/           CategoryService.java
│   └── impl/          CategoryServiceImpl.java
├── Domain/
│   ├── Entity/        Category, Post, Tag, User
│   ├── dtos/          CategoryDto
│   └── PostStatus.java
├── mappers/           CategoryMapper.java
└── repositories/      Category, Post, Tag, UserRepository
```
