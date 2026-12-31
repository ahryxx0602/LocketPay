# Hướng Dẫn Khởi Động Môi Trường Dev — LocketPay (`DEVELOPMENT.md`)

Tài liệu này giúp cả **Frontend (Mobile & Admin Web)** và **Backend** kéo code về và chạy được hệ thống local nhanh nhất.

---

## 1. Yêu Cầu Cài Đặt Trước

- **Docker Desktop** (nếu dùng Windows: bật **WSL Integration** trong *Settings $\to$ Resources $\to$ WSL Integration*).
- **Java 21 (JDK 21)** + **Apache Maven 3.8+** *(bắt buộc cho `make be`; FE cũng cần để chạy Backend local khi test API)*.
- **GNU Make** (`make`) *(trên Ubuntu/WSL thường có sẵn; nếu chưa có: `sudo apt install make`)*.

---

## 2. Chạy Backend + Database + Redis + Mailpit Bằng 1 Lệnh

Tại thư mục gốc dự án (`LocketPay/`):

```bash
make be
```

Lệnh `make be` tự động thực hiện lần lượt:
1. Tạo file `.env` từ `deploy/.env.example` nếu bạn chưa có `.env` *(tuyệt đối không commit `.env`)*.
2. Khởi động Docker stack riêng cho LocketPay (`deploy/docker-compose.dev.yml`) gồm:
   - **PostgreSQL 16:** `localhost:5433` *(dùng `5433` để tránh đụng Postgres cài sẵn trên máy)*
   - **Redis 7:** `localhost:6379` *(`appendonly yes`, `maxmemory-policy noeviction`)*
   - **Mailpit (SMTP test):** SMTP `localhost:1025`, Web UI xem email xác minh tại **`http://localhost:8025`**
3. Chạy Spring Boot `locketpay-start` tại **`http://localhost:8080`** (tự chạy Flyway `V1` tạo bảng).

Kiểm tra nhanh Backend đã lên chưa:
```bash
curl http://localhost:8080/actuator/health
# Kỳ vọng: {"status":"UP","groups":["liveness","readiness"]}
```

Các lệnh hỗ trợ khác:
- `make up` / `make down`: Chỉ bật hoặc tắt Docker stack (dữ liệu DB/Redis vẫn được giữ trong volume).
- `make be-build`: Chỉ compile & build `backend-core/` (`-DskipTests`).
- `make ps`: Xem trạng thái container đang chạy.
- `make audit`: Chạy `audit_docs.py` và `pre_commit_secret_scan.sh` trước khi push code.

---

## 3. Hướng Dẫn Riêng Cho Team Frontend (`mobile/` & `admin-web/`)

### A. Kết nối tới Backend Local từ Mobile
- **iOS Simulator:** gọi `http://localhost:8080`
- **Android Emulator:** gọi **`http://10.0.2.2:8080`** *(hoặc chạy `adb reverse tcp:8080 tcp:8080` rồi gọi `http://localhost:8080`)*
- **Thiết bị thật (cùng Wi-Fi):** dùng IP LAN của máy chạy `make be` (hoặc `adb reverse` qua cáp USB cho Android).

### B. Cách Test Email Xác Minh / Quên Mật Khẩu Khi Chưa Có SMTP Thật
- Toàn bộ email gửi từ Backend ở local đều đi vào **Mailpit** (`http://localhost:8025`).
- Khi test `POST /api/v1/auth/register` hoặc `forgot-password`, mở `http://localhost:8025` trên trình duyệt để lấy link/token xác minh.

### C. Quy Chuẩn Khởi Tạo Code `mobile/` & `admin-web/`
- **Mobile (`mobile/`):** Đọc trước [docs/frontend/README.md](docs/frontend/README.md), [01.frontend-architecture-and-standards.md](docs/06-frontend-architecture/01.frontend-architecture-and-standards.md) và [locketpay-postman-collection.json](docs/locketpay-postman-collection.json).
  - Tách Feature-First (`mobile/src/core/` và `mobile/src/features/`).
  - Dùng chung HTTP client có cơ chế serialize `401 -> refresh token` (`API-IAM-04`), gắn `Idempotency-Key` (UUID v4) cho tạo chi tiêu, và gắn header `X-App-Version`.
- **Admin Web (`admin-web/`):** Tách rời hoàn toàn khỏi source/binary của `mobile/`, không import chung route UI.

---

## 4. Lưu Ý Khi Làm Việc Nhóm Với AWS S3 (Nếu Cần Test Upload)
- Cấu hình Dev (`ap-south-1`) đã có sẵn trong `deploy/.env.example`:
  - `AWS_S3_RECEIPTS_BUCKET=locketpay-receipts-dev-ahryxx-079776948677-ap-south-1-an`
  - `AWS_S3_AVATARS_BUCKET=locketpay-avatars-dev-ahryxx-079776948677-ap-south-1-an`
  - `AWS_AVATAR_PRESIGNED_GET_TTL_MINUTES=60`
- Nếu cần test upload thật lên S3 từ Backend local, liên hệ thành viên giữ quyền IAM Dev để lấy `AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY` của user `locketpay-local-dev` điền vào `.env` (không bao giờ commit lên Git).
