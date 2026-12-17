# Dropwizard REST API Template (Java 21)

Template REST API chuẩn production xây dựng trên **Java 21 LTS**, **Dropwizard 4.0.17**, **Jakarta REST (JAX-RS 3)** và **OpenAPI 3 (`dropwizard-swagger` 4.0.5-1)** theo kiến trúc **Package-by-Feature**.

## Stack & Phiên bản chính

| Thành phần | Phiên bản | Vai trò |
| --- | --- | --- |
| Java LTS | `21` (`.java-version`) | Runtime & `record` DTO/Model |
| Dropwizard | `4.0.17` | Core server, Jetty 11, Jersey 3, Hibernate Validator |
| Dropwizard Swagger | `4.0.5-1` | OpenAPI 3 (`/docs-json`, `/openapi.json`) & Swagger UI (`/docs`) |
| `dotenv-java` | `3.3.0` | Nạp và kiểm tra biến môi trường `.env` fail-fast |
| JUnit Jupiter | `5.11.4` | Unit & Resource integration tests |
| Spotless + Checkstyle | `3.12.0` / `3.6.0` (`14.5.0`) | Chuẩn hóa Google Java Format & kiểm tra lint |
| Maven Wrapper | `3.10.2` (`./mvnw` / `mvnw.cmd`) | Đóng gói fat JAR với `maven-shade-plugin` `3.6.0` |
| Husky + lint-staged + Commitlint | `9.1.7` / `17.7.0` / `21.3.0` | Git hooks & Conventional Commits |

## Quick Start

1. Cài đặt **Node.js** và **JDK 21** (script `scripts/run.mjs` tự dò JDK 21 nếu `JAVA_HOME` mặc định thấp hơn).
2. Sao chép file môi trường nếu chưa có:
   ```bash
   cp .env.example .env
   ```
3. Cài đặt dev dependencies (Husky, lint-staged, Commitlint):
   ```bash
   npm install
   ```
4. Khởi chạy server ở chế độ phát triển (mặc định cổng `3000`):
   ```bash
   npm run dev
   ```
5. Truy cập các endpoint mặc định:
   - **Health Check**: `http://localhost:3000/api/health`
   - **Swagger UI**: `http://localhost:3000/docs`
   - **OpenAPI 3 JSON**: `http://localhost:3000/docs-json`
   - **Example CRUD**: `http://localhost:3000/api/examples`

> **Lưu ý trên Windows PowerShell**: Nếu Execution Policy chặn `npm`, hãy chạy `npm.cmd install` / `npm.cmd run dev`.

## Bảng biến môi trường (`.env`)

| Biến | Mặc định | Mô tả |
| --- | --- | --- |
| `APP_ENV` | `development` | Môi trường chạy (`development`, `test`, `staging`, `production`) |
| `PORT` | `3000` | Cổng HTTP ứng dụng bind trên `0.0.0.0` |
| `APP_URL` | `http://localhost:3000` | URL gốc của dịch vụ (phải bắt đầu bằng `http://` hoặc `https://`) |
| `API_PREFIX` | `/api` | Tiền tố đường dẫn API |
| `SWAGGER_PATH` | `/docs` | Đường dẫn Swagger UI |
| `CORS_ORIGIN` | `*` | Origin được phép cho Jetty `CrossOriginFilter` |

## Cấu trúc thư mục & Phân tầng

```text
dropwizard_template/
├── config.yml                         # Cấu hình Dropwizard, JSON logging & Swagger
├── pom.xml                            # Maven build, Java 21, Spotless, Checkstyle, Shade
├── scripts/run.mjs                    # Helper đa nền tảng nạp .env & tự nhận diện JDK 21
└── src/main/java/com/template/
    ├── AppApplication.java            # Entrypoint mỏng: nối config, filters & modules
    ├── AppConfiguration.java          # Ánh xạ cấu hình Dropwizard & Swagger
    ├── config/
    │   └── EnvConfig.java             # Nạp .env fail-fast khi khởi động
    ├── common/
    │   ├── ApiResponse.java           # Java record chuẩn { success, data, message, timestamp }
    │   ├── ApiException.java          # Ngoại lệ nghiệp vụ mang HTTP status
    │   ├── GlobalExceptionMapper.java # Xử lý lỗi tập trung & validation mappers
    │   ├── RequestIdFilter.java       # Gắn & truyền X-Request-ID + MDC requestId
    │   ├── SecurityHeadersFilter.java # Bảo mật HTTP headers (nosniff, DENY, CSP, HSTS)
    │   ├── RateLimitFilter.java       # Giới hạn tần suất request theo IP trong bộ nhớ
    │   ├── SwaggerConfig.java         # OpenAPI 3 + SecurityScheme BearerAuth + CORS
    │   └── SwaggerDocsResource.java   # Phục vụ Swagger UI (/docs) & JSON (/docs-json)
    └── modules/
        ├── health/
        │   └── HealthResource.java    # GET /api/health
        └── example/
            ├── dto/                   # Java record DTO kèm Jakarta Validation (@Valid)
            ├── models/                # Domain record models
            ├── services/              # Logic nghiệp vụ tách biệt khỏi HTTP layer
            └── resources/             # REST Resource với đầy đủ OpenAPI 3 annotations
```

## NPM Scripts

| Lệnh | Tác dụng |
| --- | --- |
| `npm run dev` | Build nhanh (bỏ qua test) và khởi chạy server Dropwizard |
| `npm run build` | Chạy `clean package` (JUnit 5 tests, Checkstyle, Shade JAR) |
| `npm run start` | Chạy fat JAR đã build trong `target/` |
| `npm run type-check` | Biên dịch mã nguồn chính và test (`mvnw test-compile`) |
| `npm run lint` | Kiểm tra Checkstyle và Spotless formatting |
| `npm run format` | Tự động định dạng mã Java theo Google Java Format |

## Quy ước Git Commit

Dự án sử dụng **Conventional Commits** được kiểm tra tự động bởi `@commitlint/cli` qua `.husky/commit-msg`:

- `feat(example): add pagination to list endpoint`
- `fix(rate-limit): handle forwarded IP header`
- `chore(deps): update dropwizard version`
- `docs(readme): clarify environment setup`
