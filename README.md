# BlogApp — Spring Boot Modular Monolith (Strict)

Backend REST API blog dengan arsitektur **Modular Monolith** berbasis package-by-feature: tiap modul hanya mengekspos kontrak di `api/`, sedangkan entity, repository, mapper, dan implementasi tersembunyi di `internal/`. Folder `frontend/` berisi template React + Vite untuk uji coba API.

## Tech Stack

Java 21 · Spring Boot 4.2.1 (Web MVC, Data JPA, Validation, Security) · PostgreSQL + H2 (test) · Lombok · MapStruct · JJWT · Maven Wrapper · JUnit 5

## Fitur

| Modul | Fitur |
|---|---|
| `user` | Identitas user (`User`), bootstrap test user `user@Test.com` / `password`, kontrak `UserLookup` (`UserView`, `AuthUserView`) |
| `security` | Login JWT HS256 (24 jam), `JwtAuthenticationFilter` Bearer token + `userId`, `SecurityConfig`, `BlogUserDetailsService` (mengonsumsi `UserLookup`) |
| `category` | List + `postCount` (post `PUBLISHED`), create (validasi & cek duplikat), delete (ditolak jika masih dipakai post) |
| `tag` | List + `postCount`, create batch (tag existing dipakai ulang), delete (ditolak jika masih dipakai post) |
| `post` | List published + filter `categoryId`/`tagId`, list draft milik user, create/update/delete (author-only), hitung `readingTime`, status `DRAFT`/`PUBLISHED` |
| `common` | Shared kernel: `PostUsagePort` (mencegah siklus category/tag ↔ post), `GlobalExceptionHandler`, custom exception, `ApiErrorResponse` |

**Batas modul:** modul `post` tidak mengimpor entity `User`/`Category`/`Tag`; ia menyimpan `UUID authorId`, `UUID categoryId`, dan `@ElementCollection Set<UUID> tagIds` (tabel `post_tags` tetap dipakai). Komunikasi antar-modul hanya lewat interface kontrak (`UserLookup`, `CategoryLookup`, `TagLookup`, `PostUsagePort`) dan DTO view. Aturan ini diverifikasi otomatis oleh `ModuleBoundaryTest`.

**Error response:** `{ "status": 400|401|403|404|409|500, "message": "...", "errors": null }` dari `GlobalExceptionHandler` (`MethodArgumentNotValidException`, `IllegalArgumentException`, `BadCredentialsException`, `ForbiddenActionException`/`AccessDeniedException`, `ResourceNotFoundException`, `ResourceConflictException`, fallback `500`).

## Endpoint API

Base URL: `/api/v1`

| Method | Endpoint | Auth | Deskripsi |
|---|---|---|---|
| `POST` | `/auth/login` | Publik | `{ email, password }` → `{ token, expiresIn }` |
| `GET` | `/categories` | Publik | List kategori |
| `POST` | `/categories` | Bearer | `{ name }` → `201` |
| `DELETE` | `/categories/{id}` | Bearer | `204` (`409` jika dipakai post) |
| `GET` | `/tags` | Publik | List tag |
| `POST` | `/tags` | Bearer | `{ names: [...] }` → `201` |
| `DELETE` | `/tags/{id}` | Bearer | `204` (`409` jika dipakai post) |
| `GET` | `/posts?categoryId=&tagId=` | Publik | List post `PUBLISHED` |
| `GET` | `/posts/drafts` | Bearer | List draft milik user login |
| `POST` | `/posts` | Bearer | Buat post → `201` |
| `PUT` | `/posts/{id}` | Bearer (author) | Update post → `200` |
| `DELETE` | `/posts/{id}` | Bearer (author) | Hapus post → `204` |

Body create/update post (`CreatePostRequest`):

```json
{
  "title": "Judul Post",
  "content": "Isi post minimal 10 karakter...",
  "categoryId": "uuid",
  "tagIds": ["uuid"],
  "status": "DRAFT"
}
```

## Struktur Source Backend

```text
src/main/java/com/example/Blog/
├── BlogApplication.java
│
├── common/
│   ├── api/                       PostUsagePort.java
│   ├── dto/                       ApiErrorResponse.java
│   └── exception/                 GlobalExceptionHandler.java, ResourceNotFoundException.java,
│                                  ResourceConflictException.java, ForbiddenActionException.java
│
├── user/
│   ├── api/                       UserLookup.java
│   │   └── dto/                   UserView.java, AuthUserView.java
│   └── internal/
│       ├── config/                SampleUserBootstrap.java
│       ├── domain/entity/         User.java
│       ├── repository/            UserRepository.java
│       └── service/               UserLookupImpl.java
│
├── security/
│   ├── api/dto/                   LoginRequest.java, AuthResponse.java
│   └── internal/
│       ├── config/                JwtAuthenticationFilter.java, SecurityConfig.java
│       ├── controller/            AuthController.java
│       ├── service/               AuthenticationService.java, impl/AuthenticationServiceImpl.java
│       └── userdetails/           BlogUserDetails.java, BlogUserDetailsService.java
│
├── category/
│   ├── api/                       CategoryLookup.java
│   │   └── dto/                   CategoryView.java
│   └── internal/
│       ├── controller/            CategoryController.java
│       ├── dto/                   CreateCategoryRequest.java, CategoryResponse.java
│       ├── domain/entity/         Category.java
│       ├── mapper/                CategoryMapper.java
│       ├── repository/            CategoryRepository.java
│       └── service/               CategoryService.java, impl/CategoryServiceImpl.java,
│                                  impl/CategoryLookupImpl.java
│
├── tag/
│   ├── api/                       TagLookup.java
│   │   └── dto/                   TagView.java
│   └── internal/
│       ├── controller/            TagController.java
│       ├── dto/                   CreateTagRequest.java, TagResponse.java
│       ├── domain/entity/         Tag.java
│       ├── mapper/                TagMapper.java
│       ├── repository/            TagRepository.java
│       └── service/               TagService.java, impl/TagServiceImpl.java, impl/TagLookupImpl.java
│
└── post/
    ├── api/
    │   ├── dto/                   CreatePostRequest.java, PostResponse.java
    │   └── enums/                 PostStatus.java
    └── internal/
        ├── controller/            PostController.java
        ├── domain/entity/         Post.java
        ├── mapper/                PostMapper.java
        ├── repository/            PostRepository.java
        └── service/               PostService.java, impl/PostServiceImpl.java,
                                   impl/PostUsageAdapter.java
```

## Cara Menjalankan & Test

### Docker (semua service)

```bash
docker compose up -d --build   # build app + PostgreSQL :5432, Adminer :8888, API :8080
docker compose logs -f app     # lihat log aplikasi
docker compose down            # matikan stack
```

`Dockerfile` memakai multi-stage: build dengan `maven:3.10.2-eclipse-temurin-21` (`mvn -B -ntp -DskipTests clean package`), runtime dengan `eclipse-temurin:21-jre` berjalan sebagai user non-root pada port `8080`. Service `app` di `docker-compose.yml` meng-override koneksi DB ke `jdbc:postgresql://db:5432/postgres` dan `JWT_SECRET` (bisa diisi lewat environment variable `JWT_SECRET`). API: `http://localhost:8080/api/v1`, Adminer: `http://localhost:8888`.

Build image saja tanpa compose:

```bash
docker build -t blog-application:latest .
```

### Lokal (app di host, DB di Docker)

```bash
docker compose up -d db adminer  # PostgreSQL :5432, Adminer :8888
./mvnw spring-boot:run           # API http://localhost:8080/api/v1
./mvnw clean verify              # BUILD SUCCESS (contextLoads + ModuleBoundaryTest)
```

Konfigurasi ada di `src/main/resources/application.properties` (`postgres`/`postgres`, `jdbc:postgresql://localhost:5432/postgres`); test memakai H2 in-memory. Frontend opsional: `cd frontend && npm install && npm run dev`.
