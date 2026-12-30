# LocketPay — Tài Liệu Tổng Quan Dự Án

**Ngôn ngữ:** Tiếng Việt | [English](README.en.md)

**Tiết kiệm cá nhân.** Đặt số tiền và kỳ hạn, ghi nhận khoản để dành, so sánh chi tiêu ba tháng gần nhất và duyệt ngân sách do hệ thống đề xuất. Tính toán cơ bản hoạt động cả khi tắt AI. Thiết kế mở rộng gồm 7 module Java, 27 bảng và 81 thao tác HTTP công khai.

> **Tóm tắt:** Ứng dụng quản lý chi tiêu cá nhân & nhóm nhỏ (Cặp đôi / Gia đình) kết hợp **AI OCR** (đọc hóa đơn, biên lai chuyển khoản) và **trải nghiệm chia sẻ ảnh bill kiểu Locket**. Tài liệu này trình bày đầy đủ bài toán, luồng hoạt động, phạm vi MVP và kiến trúc hệ thống.

---

## Mục lục
- [1. Bài toán & Giá trị cốt lõi](#1-bài-toán--giá-trị-cốt-lõi)
- [2. Trải nghiệm người dùng & Luồng hoạt động](#2-trải-nghiệm-người-dùng--luồng-hoạt-động)
  - [2.1. Sơ đồ luồng chính](#21-sơ-đồ-luồng-chính)
  - [2.2. Chi tiết các bước xử lý](#22-chi-tiết-các-bước-xử-lý)
- [3. Phạm vi MVP & Quy tắc Quyền riêng tư](#3-phạm-vi-mvp--quy-tắc-quyền-riêng-tư)
  - [3.1. Bảng phân tách MVP vs Phase 2](#31-bảng-phân-tách-mvp-vs-phase-2)
  - [3.2. Mô hình Quyền riêng tư cho Cặp đôi & Gia đình](#32-mô-hình-quyền-riêng-tư-cho-cặp-đôi--gia-đình)
- [4. Kiến trúc hệ thống & Công nghệ sử dụng](#4-kiến-trúc-hệ-thống--công-nghệ-sử-dụng)
  - [4.1. Sơ đồ kiến trúc tổng thể](#41-sơ-đồ-kiến-trúc-tổng-thể)
  - [4.2. Bảng tổng hợp Tech Stack](#42-bảng-tổng-hợp-tech-stack)
  - [4.3. Các quyết định kỹ thuật trọng tâm](#43-các-quyết-định-kỹ-thuật-trọng-tâm)
- [5. Tài liệu kỹ thuật (`docs/`)](#5-tài-liệu-kỹ-thuật-docs)

---

## 1. Bài toán & Giá trị cốt lõi

### Vấn đề thực tế
1. **Ghi chép chi tiêu truyền thống quá nhiều ma sát:** Người dùng thường bỏ app quản lý chi tiêu sau 1–2 tuần vì phải tự nhập tay quá nhiều trường (số tiền, danh mục, tên quán, ngày giờ).
2. **Cặp đôi & Gia đình thiếu kênh cập nhật chi tiêu chung gọn nhẹ:** Khi mua sắm hay chuyển khoản, mọi người hay chụp màn hình gửi qua Zalo/Messenger — dẫn đến trôi tin nhắn, khó tổng hợp cuối tháng và dễ lẫn lộn với các đoạn chat công việc/bạn bè.

### Giá trị khác biệt của LocketPay
- **Ghi nhận trong 3 giây:** Chụp ảnh hóa đơn giấy hoặc bấm *Chia sẻ (Share)* trực tiếp từ app ngân hàng vào LocketPay $\to$ **AI tự động bóc tách** ra dữ liệu có cấu trúc (JSON) $\to$ Xác nhận chỉ với 1–2 chạm.
- **Riêng tư làm mặc định, chia sẻ linh hoạt:** Mọi giao dịch mới mặc định là **Riêng tư (`PRIVATE`)**. Chỉ khi người dùng chủ động gạt chia sẻ vào nhóm (*Vợ chồng*, *Gia đình*), ảnh bill mới xuất hiện trên Feed chung kèm thông báo đẩy và tương tác cảm xúc (reaction).

---

## 2. Trải nghiệm người dùng & Luồng hoạt động

### 2.1. Sơ đồ luồng chính

```mermaid
flowchart LR
    A["1. Đăng nhập\n(Email / Google)"] --> B["2. Chụp Bill hoặc\nShare từ App Ngân hàng"]
    B --> C["3. Đọc chữ trên máy\n(On-device OCR)"]
    C --> D["4. Python + LLM\nLàm sạch & Chuẩn hóa JSON"]
    D --> E["5. User Xác nhận / Sửa\n(1-2 chạm)"]
    E --> F{"Chế độ hiển thị?"}
    F -- "Mặc định: Riêng tư" --> G["Chỉ mình bạn xem\n& Thống kê cá nhân"]
    F -- "Chia sẻ Nhóm" --> H["Hiện lên Feed Nhóm\n+ FCM Push + Reaction"]
```

### 2.2. Chi tiết các bước xử lý
1. **Đăng nhập nhanh:** Hỗ trợ đăng ký/đăng nhập bằng **Email & Mật khẩu** hoặc **OAuth 2.0 Google Sign-In**, quản lý phiên bằng JWT Access Token & Refresh Token.
2. **Thu thập ảnh không ma sát:**
   - Mở camera trong app để chụp hóa đơn giấy.
   - Hoặc từ app ngân hàng (sau khi chuyển khoản thành công), chọn *Chia sẻ ảnh* thẳng sang **LocketPay** thông qua **Native Share Sheet** (iOS Share Extension / Android Share Intent).
3. **Lưu trữ ảnh an toàn trên S3:**
   - Ảnh được nén trên máy (`< 2MB`) và upload trực tiếp lên AWS S3 qua Presigned URL ngắn hạn. Chỉ chủ sở hữu (`PRIVATE`) hoặc thành viên trong nhóm (`GROUP`) mới được cấp quyền xem.
4. **AI OCR & Xác nhận 1 chạm:**
   - Hệ thống xử lý bất đồng bộ (chống trùng lặp bằng `Idempotency-Key`), bóc tách ra các trường: `amount`, `currency`, `merchant`, `category`, `occurred_at`, `note`.
   - Người dùng kiểm tra nhanh, sửa nếu cần và bấm **Xác nhận**.
5. **Feed Nhóm, Reaction & Thống kê:**
   - Các giao dịch được chia sẻ xuất hiện trên **Feed nhóm trong app** kèm thông báo đẩy (FCM), thành viên khác có thể thả emoji reaction (`❤️`, `🔥`, `💸`, `😮`, `👍`).
   - Màn hình Thống kê tổng hợp chi tiêu theo tháng và theo danh mục cho **Cá nhân** (gồm cả `PRIVATE` + `GROUP`) và cho **từng Nhóm** (chỉ tính `GROUP`).

---

## 3. Phạm vi MVP & Quy tắc Quyền riêng tư

### 3.1. Bảng phân tách MVP vs Phase 2

Mốc tuần 4 dành cho luồng lõi. Ước tính 6–8 tuần cho toàn bộ MVP, bao gồm tiết kiệm, AI và kiểm thử. Xem [phân công và điều kiện nghiệm thu](docs/07-operations-and-quality/03.deployment-and-operations.md#delivery-plan).

| Phân hệ | Phạm vi MVP | Phase 2 (Mở rộng sau MVP) |
| :--- | :--- | :--- |
| **Tài khoản & Thiết bị** | Đăng ký/Đăng nhập Email + **OAuth Google**, quản lý hồ sơ, đăng ký FCM token theo thiết bị. | Đăng nhập Apple, xác thực sinh trắc học nâng cao. |
| **Nhập liệu & AI OCR** | Camera + **Native Share Sheet**, Hybrid AI OCR trả JSON + màn hình xác nhận/sửa nhanh. | Nhập liệu giọng nói, tự động đọc thông báo biến động số dư (Android). |
| **Bảo mật ảnh** | Upload qua Presigned POST Policy khóa loại ảnh & dung lượng `< 2MB`, kiểm soát truy cập theo `PRIVATE`/`GROUP`. | Che dữ liệu nhạy cảm tự động (Redaction / Blur STK, QR). |
| **Nhóm & Tương tác** | Nhóm nhỏ 2–5 người (Cặp đôi / Gia đình), **Feed chia sẻ bill trong app** + Emoji Reaction + FCM Push. | **Home Screen Widget (`WidgetKit` iOS / `Glance` Android)**, bình luận (comment) dưới mỗi bill. |
| **Quyền riêng tư** | 2 cấp độ: **`PRIVATE`** (mặc định) và **`GROUP`** (hỗ trợ tham gia tối đa 5 nhóm nhỏ). | Chọn đích danh từng thành viên (`SELECTED_MEMBERS`), luật tự động chia sẻ theo danh mục. |
| **Thống kê tài chính** | Tổng chi tiêu cá nhân & tổng chi tiêu nhóm theo tháng/danh mục. | Chia tiền tự động (Split bill), tính công nợ, cảnh báo vượt ngân sách bằng AI. |

### 3.2. Mô hình Quyền riêng tư cho Cặp đôi & Gia đình
- **Mặc định an toàn (`PRIVATE`):** Mọi giao dịch mới tạo không bao giờ tự động đẩy lên nhóm, tránh lộ chi tiêu cá nhân nếu chụp nhầm.
- **Tách luồng bằng nhiều nhóm nhỏ:** Một người dùng có thể tham gia đồng thời nhóm *Vợ chồng* và nhóm *Gia đình*. Chỉ giao dịch gán vào nhóm nào mới hiện trên Feed và Thống kê của nhóm đó.
- **Thu hồi quyền & Vòng đời nhóm:** Khi thành viên rời nhóm, người đó lập tức mất quyền xem Feed/Thống kê nhóm, không thể lấy URL ảnh mới (URL S3 đã cấp trước đó còn hiệu lực tối đa `90 giây` theo `ADR-04`) và giao dịch của họ tự động chuyển về `PRIVATE`. Nếu nhóm 2 người còn 1 người thì tự động **đóng mềm nhóm**; nếu nhóm 3–5 người mà trưởng nhóm rời thì tự động **chuyển quyền Admin** cho thành viên vào sớm nhất.

---

## 4. Kiến trúc hệ thống & Công nghệ sử dụng

### 4.1. Sơ đồ kiến trúc tổng thể

Toàn bộ hệ thống backend và dữ liệu được đóng gói bằng **Docker Compose** chạy trên **1 VPS** để tối ưu chi phí vận hành và tốc độ triển khai:

```mermaid
flowchart TB
    Mobile["Mobile App (React Native + TypeScript)\n+ Native Share Sheet & ML Kit/Vision"]
    AdminWeb["Admin Web Portal (React + TypeScript)\nZero-Trust (CF Access / Tailscale VPN)"]
    Caddy["Caddy Reverse Proxy\nAuto-TLS + Chặn /internal/*"]
    Spring["Core Backend (Java Spring Boot)\nModular Monolith: Auth, Group, Expense, S3, FCM, Admin"]
    Python["AI & Data Service (Python)\nFastAPI (Clean + LLM) & Pandas (Eval/Dataset)"]
    DB[("PostgreSQL 16\n16 Bảng + JSONB + Audit")]
    Redis[("Redis 7 (noeviction)\nCache + Streams + Quota")]
    S3[("AWS S3\nreceipts/ + Tombstone Ledger")]

    Mobile <-- "REST API / Presigned URL" --> Caddy
    AdminWeb <-- "HTTPS + Cf-Access-Jwt" --> Caddy
    Caddy --> Spring
    Mobile -. "Upload / Tải ảnh trực tiếp" .-> S3
    Spring <--> DB
    Spring <--> Redis
    Spring -- "HTTP nội bộ (Worker -> FastAPI)" --> Python
    Python -. "Offline Pandas Eval only (profile: eval)" .-> DB
```

### 4.2. Bảng tổng hợp Tech Stack

| Thành phần | Công nghệ | Vai trò chính trong hệ thống |
| :--- | :--- | :--- |
| **Mobile App** | **React Native + TypeScript** | Giao diện đa nền tảng (iOS/Android), Camera, màn hình xác nhận OCR, Feed nhóm, Thống kê. |
| **Native Extensions** | **Swift (Share Extension)** & **Kotlin (Share Intent)** | Tiếp nhận ảnh biên lai chia sẻ trực tiếp từ app ngân hàng vào LocketPay. |
| **Core Backend** | **Java 21 + Spring Boot 3 (Maven Multi-Module theo Bounded Context)** | Tổ chức theo `shared-kernel` + 5 `context-*` (`identity`, `group`, `expense-ocr`, `feed-media`, `financial-planning`) + `locketpay-start`, áp dụng Clean Hexagonal 4 tầng bên trong mỗi context. |
| **AI & Data Service** | **Python (FastAPI + Pydantic + Pandas)** | **Runtime:** Làm sạch text OCR, gọi LLM, validate JSON Schema. **Offline:** Dùng **Pandas** đọc metrics ẩn danh đánh giá độ chính xác OCR theo ngân hàng. |
| **Database** | **PostgreSQL 16** | Lưu 27 bảng nghiệp vụ/vận hành (bao gồm Outbox, OCR DLQ, Recon Jobs, Audit Logs, Deletion Tombstones) và `JSONB` cho AI. |
| **Cache & Queue** | **Redis 7** (`noeviction`) | Lưu `Idempotency-Key`, `token_version` (2-layer sync + Outbox), Rate Limit, Quota OCR `30/10` và Redis Streams. |
| **Object Storage** | **AWS S3** | Lưu ảnh hóa đơn `receipts/{user_id}/{uuid}.webp` (Presigned URL ký local HMAC `60–90s`) & External Tombstone Ledger độc lập. |
| **Push Notification** | **Firebase Cloud Messaging (FCM)** | Gửi thông báo đẩy bảo mật (không chứa `amount`/`merchant`/URL ảnh) kèm theo dõi trạng thái gửi. |
| **Admin Web Portal** | **React + TypeScript (`admin-web/`)** | Ứng dụng web tách biệt `mobile/`, bảo vệ bằng Zero-Trust (Cloudflare Access / Tailscale): Outbox/OCR DLQ, S3 Recon, Kill-Switch fail-closed, AI Cost & Eval, User Moderation, Audit Logs & System Health. |
| **Hạ tầng** | **VPS + Docker Compose** | Chạy toàn bộ Spring Boot, Python FastAPI, Admin Web, PostgreSQL, Redis và Reverse Proxy (Caddy). |

### 4.3. Các quyết định kỹ thuật trọng tâm

1. **Tại sao dùng Hybrid AI OCR 2 tầng thay vì gửi thẳng ảnh lên LLM?**
   - *Tầng 1 (Chi phí cực thấp):* Điện thoại dùng ML Kit / Apple Vision bóc text thô miễn phí $\to$ Python FastAPI làm sạch nhiễu, mask regex STK/SĐT cơ bản, chuẩn hóa tiền tệ VNĐ (`50k`, `50.000đ`) và ngày giờ $\to$ gọi LLM siêu nhẹ (`Gemini Flash-Lite` / `GPT-4o-mini`) để trả JSON. Cách này **ước tính mục tiêu giảm 70–90% chi phí token** *(cần benchmark thực tế trong Phase 4 so với phương án gửi ảnh trực tiếp lên Multimodal LLM)*.
   - *Tầng 2 (Fallback):* Chỉ khi text quá thiếu hoặc hóa đơn mờ/nhiều cột phức tạp, **người dùng đã bật `tier2_multimodal_consent_at`** và **Kill-Switch (`TBL-SYSTEM-CONFIGS`, fail-closed)** đang mở mới gửi ảnh đã nén lên Multimodal LLM. Spring đọc lại quyền và cấu hình sau kết quả văn bản, trước lệnh ảnh riêng.
2. **Tại sao dùng Presigned URL ký local HMAC với AWS S3?**
   - Mobile upload và tải ảnh trực tiếp với S3 qua **Presigned URL** ngắn hạn (`60s–90s`, không cache URL trên Redis để tránh lộ sau khi rời nhóm) nhằm giảm tải băng thông cho server backend.
3. **Tại sao lưu song song `raw_ocr_json` và `user_corrected_json` trong PostgreSQL?**
   - Mỗi lần người dùng sửa số tiền hoặc danh mục do AI nhận diện nhầm, hệ thống có ngay dữ liệu gán nhãn thực tế (*human-in-the-loop*).
   - Đội AI/Data dùng **Pandas** đọc View đã giảm thiểu và giả danh hóa `V_OCR_EVAL_SANITIZED` (chỉ chứa metrics số/enum/diff & `occurred_month`, retention `180 ngày`, không lộ PII) để đo tỷ lệ chính xác theo ngân hàng và tối ưu prompt Tầng 1 *(việc xuất text phục vụ fine-tuning được dời sang Phase 2 kèm cơ chế opt-in/masking riêng)*.

---

## 5. Tài liệu kỹ thuật (`docs/`)
> **Bắt đầu tại đây:** Xem **[Mục lục & Hướng dẫn Cấu trúc Tài liệu (`docs/README.md`)](docs/README.md)** và **[Hiến chương Kỹ thuật Nhóm (`AGENTS.md`)](AGENTS.md)** để nắm bản đồ định tuyến tọa độ và lộ trình đọc theo từng vai trò.

- **Yêu cầu nghiệp vụ (`01-business-requirements/`):** [Tổng quan & RBAC](docs/01-business-requirements/01.overview-and-scope.md) | [Định danh & Thiết bị](docs/01-business-requirements/02.identity-and-access.md) | [Nhóm & Quyền riêng tư](docs/01-business-requirements/03.group-and-privacy.md) | [AI OCR & Chi tiêu](docs/01-business-requirements/04.ocr-and-expenses.md) | [Feed Nhóm & FCM](docs/01-business-requirements/05.feed-and-notifications.md) | [Quản trị Hệ thống](docs/01-business-requirements/06.admin-operations.md)
- **Mô hình miền (`02-domain-model/`):** [Thuật ngữ miền](docs/02-domain-model/01.ubiquitous-language.md) | [Bounded Contexts](docs/02-domain-model/02.bounded-contexts.md) | [Aggregate Roots](docs/02-domain-model/03.aggregate-roots.md) | [Domain Events](docs/02-domain-model/04.domain-events.md)
- **Cơ sở dữ liệu (`03-database-design/`):** [PostgreSQL & ERD](docs/03-database-design/01.schema-and-erd.md) | [Chiến lược Index](docs/03-database-design/02.indexing-strategy.md) | [Cấu trúc Redis](docs/03-database-design/03.redis-data-structures.md)
- **API & Sự kiện (`04-api-and-events/`):** [Quy ước & Mã lỗi](docs/04-api-and-events/01.api-conventions-and-errors.md) | [Đặc tả REST API](docs/04-api-and-events/02.endpoints-specification.md) | [Hợp đồng Events & Streams](docs/04-api-and-events/03.event-message-contracts.md) | [Postman Collection JSON](docs/locketpay-postman-collection.json)
- **Kiến trúc, FSM & Truy vết (`05-architecture-fsm/`):** [Kiến trúc Backend](docs/05-architecture-fsm/01.backend-architecture-and-fsm.md) | [Máy Trạng Thái](docs/05-architecture-fsm/02.expense-and-group-state-machine.md) | [Ma trận Truy vết Tổng thể](docs/05-architecture-fsm/04.master-traceability-matrix.md)
- **Frontend Mobile & Admin Web (`06-frontend-architecture/`):** [Kiến trúc React Native và React Web](docs/06-frontend-architecture/01.frontend-architecture-and-standards.md) | [Design System](docs/06-frontend-architecture/02.ui-ux-design-system-and-stitch.md) | [Màn hình MVP & Admin](docs/06-frontend-architecture/03.portals-and-screen-specifications.md) | [State & Data Flow](docs/06-frontend-architecture/04.state-management-and-data-flow.md) | [QA Checklist](docs/06-frontend-architecture/05.frontend-verification-and-qa-checklist.md)
- **Kiểm thử, Bảo mật, Vận hành & Chỉ số (`07-operations-and-quality/`):** [Testing Strategy](docs/07-operations-and-quality/01.testing-strategy.md) | [Security & Privacy](docs/07-operations-and-quality/02.security-and-privacy.md) | [Deployment & Ops](docs/07-operations-and-quality/03.deployment-and-operations.md) | [Error Recovery](docs/07-operations-and-quality/04.error-recovery.md) | [Success Metrics](docs/07-operations-and-quality/05.success-metrics.md)
- **Kế hoạch cá nhân** — [Mục tiêu, sổ tích lũy và phân tích tháng](docs/01-business-requirements/07.financial-planning-and-savings.md).
