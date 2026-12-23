# BlogApp — Spring Boot Modular Monolith

Backend REST API blog berbasis **Spring Boot 4.2.1** dengan arsitektur **Modular Monolith** (package-by-feature). Repo ini juga berisi template frontend React + Vite di folder `frontend/` sebagai media uji coba API.

## Tech Stack

- Java 21, Spring Boot 4.2.1 (Web MVC, Data JPA, Validation, Security)
- PostgreSQL (Docker Compose) + H2 untuk test
- Lombok, MapStruct 1.6.3, JJWT 0.11.5
- Maven Wrapper (`./mvnw`), JUnit 5

## Fitur

- **Autentikasi & Security**
  - Login `POST /api/v1/auth/login` menghasilkan JWT HS256 (berlaku 24 jam).
  - `JwtAuthenticationFilter` memvalidasi Bearer token dan menyimpan `userId` di request.
  - Endpoint publik: `GET` categories, tags, posts, dan login. Endpoint lain wajib login.
  - Test user otomatis dibuat saat startup: `user@Test.com` / `password`.
- **Kategori** — list (dengan `postCount` hanya dari post `PUBLISHED`), create (validasi + cek duplikat case-insensitive), delete (ditolak jika masih dipakai post).
- **Tag** — list, create batch (tag yang sudah ada dipakai ulang), delete (ditolak jika masih dipakai post).
- **Post**
  - List post `PUBLISHED` dengan filter `categoryId` dan/atau `tagId`.
  - List draft milik user login.
  - Create, update, dan delete post (hanya author post yang boleh update/delete).
  - Hitung `readingTime` otomatis, validasi input, status `DRAFT` / `PUBLISHED`.
- **Error Handling Terpusat** — `ErrorController` + `ApiErrorResponse` (`status`, `message`, `errors`): `400` validasi/argument, `401` kredensial salah, `403` akses ditolak, `404` tidak ditemukan, `409` konflik, `500` error lain.
- **Relasi JPA** — `Category` 1-N `Post`, `User` 1-N `Post`, `Post` N-1 `Category`, `Post` N-1 `User`, `Post` N-N `Tag`; `createdAt`/`updatedAt` otomatis, ID UUID.

## Endpoint API

Base URL: `/api/v1`

| Method | Endpoint | Auth | Deskripsi |
|---|---|---|---|
| `POST` | `/auth/login` | Publik | Body `{ email, password }` → `{ token, expiresIn }` |
| `GET` | `/categories` | Publik | List kategori |
| `POST` | `/categories` | Bearer | Body `{ name }` → `201` |
| `DELETE` | `/categories/{id}` | Bearer | `204` |
| `GET` | `/tags` | Publik | List tag |
| `POST` | `/tags` | Bearer | Body `{ names: [...] }` → `201` |
| `DELETE` | `/tags/{id}` | Bearer | `204` |
| `GET` | `/posts?categoryId=&tagId=` | Publik | List post `PUBLISHED` |
| `GET` | `/posts/drafts` | Bearer | List draft milik user login |
| `POST` | `/posts` | Bearer | Buat post → `201` |
| `PUT` | `/posts/{id}` | Bearer (author) | Update post → `200` |
| `DELETE` | `/posts/{id}` | Bearer (author) | Hapus post → `204` |

Body create/update post:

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
├── common/                          # shared kernel lintas modul
│   ├── dto/
│   │   └── ApiErrorResponse.java
│   └── exception/
│       └── ErrorController.java
│
├── security/                        # modul autentikasi & user
│   ├── config/
│   │   ├── JwtAuthenticationFilter.java
│   │   └── SecurityConfig.java
│   ├── controller/
│   │   └── AuthController.java
│   ├── domain/
│   │   ├── dto/
│   │   │   ├── AuthorDto.java
│   │   │   ├── AuthResponse.java
│   │   │   └── LoginRequest.java
│   │   └── entity/
│   │       └── User.java
│   ├── repository/
│   │   └── UserRepository.java
│   ├── service/
│   │   ├── AuthenticationService.java
│   │   ├── UserService.java
│   │   └── impl/
│   │       ├── AuthenticationServiceImpl.java
│   │       └── UserServiceImpl.java
│   └── userdetails/
│       ├── BlogUserDetails.java
│       └── BlogUserDetailsService.java
│
├── category/                        # modul kategori
│   ├── controller/
│   │   └── CategoryController.java
│   ├── domain/
│   │   ├── dto/
│   │   │   ├── CategoryDto.java
│   │   │   └── CreateCategoryRequest.java
│   │   └── entity/
│   │       └── Category.java
│   ├── mapper/
│   │   └── CategoryMapper.java
│   ├── repository/
│   │   └── CategoryRepository.java
│   └── service/
│       ├── CategoryService.java
│       └── impl/
│           └── CategoryServiceImpl.java
│
├── post/                            # modul post/artikel
│   ├── controller/
│   │   └── PostController.java
│   ├── domain/
│   │   ├── dto/
│   │   │   ├── CreatePostRequestDto.java
│   │   │   └── PostDto.java
│   │   ├── entity/
│   │   │   └── Post.java
│   │   └── enums/
│   │       └── PostStatus.java
│   ├── mapper/
│   │   └── PostMapper.java
│   ├── repository/
│   │   └── PostRepository.java
│   └── service/
│       ├── PostService.java
│       └── impl/
│           └── PostServiceImpl.java
│
└── tag/                             # modul tag
    ├── controller/
    │   └── TagController.java
    ├── domain/
    │   ├── dto/
    │   │   ├── CreateTagsRequest.java
    │   │   └── TagDto.java
    │   └── entity/
    │       └── Tag.java
    ├── mapper/
    │   └── TagMapper.java
    ├── repository/
    │   └── TagRepository.java
    └── service/
        ├── TagService.java
        └── impl/
            └── TagServiceImpl.java
```

Prinsip modular: tiap fitur punya package sendiri (`controller`, `service`, `domain`, `repository`, `mapper`), komunikasi antar-modul lewat `Service` (bukan inject repository modul lain), dan implementasi service bersifat package-private.

## Cara Menjalankan

```bash
# 1. Jalankan PostgreSQL + Adminer (port 5432 & 8888)
docker compose up -d

# 2. Jalankan backend (atau lewat IDE)
./mvnw spring-boot:run

# 3. Jalankan test (pakai H2 in-memory)
./mvnw clean verify
```

Konfigurasi database ada di `src/main/resources/application.properties` (`postgres`/`postgres`, `jdbc:postgresql://localhost:5432/postgres`). Frontend opsional ada di `frontend/` (`npm install` lalu `npm run dev`, proxy `/api` → `http://localhost:8080`).

## Testing

`./mvnw clean verify` → `BUILD SUCCESS` (`BlogApplicationTests.contextLoads` lulus, jar terbentuk).
