# LocketPay — Quy Chuẩn Kiến Trúc, Tọa Độ Tài Liệu & Hướng Dẫn AI Agent (`AGENTS.md`)

Tài liệu này là **Hiến chương Kỹ thuật dùng chung** cho toàn bộ thành viên trong nhóm (**2 Java Spring Boot + 1 Python AI/Data + 2 React Native/Native + 1 QA/DevOps**) và được nạp tự động cho mọi AI Coding Assistant (Antigravity, Cursor, Claude Code, GitHub Copilot).

---

## 1. Kiến Trúc Hệ Thống & Phạm Vi 5 Thư Mục Mã Nguồn

- **`backend-core/` (Java 21 + Spring Boot 3 — Maven 7 Sub-modules):** `shared-kernel`, `context-identity`, `context-group`, `context-expense-ocr`, `context-feed-media`, `context-financial-planning`, và `locketpay-start` (Composition Root, Security, Flyway SQL, Cross-context ACL Facades).
- **`ai-service/` (Python 3.11+ — FastAPI + Pydantic + Pandas):** Runtime nội bộ `POST /internal/financial/analyze` cho phân tích tháng và `POST /internal/ocr/extract` (`expose: ["8000"]`, `1` Uvicorn worker, không mở port ra internet) xử lý Hybrid OCR 2 tầng; Offline `eval/` chạy trên máy dev/CI (hoặc VPS `>= 8GB RAM`) dưới Docker `profile: ["eval"]`.
- **`mobile/` (React Native + TypeScript + Swift Share Extension + Kotlin Share Intent):** Kiến trúc Feature-First (`src/core/`, `src/features/`), On-device ML Kit / Apple Vision, nén WebP `< 2MB`, lớp HTTP dùng chung có cơ chế serialize refresh token.
- **`admin-web/` (React + TypeScript Web Admin Portal):** Ứng dụng web độc lập với `mobile/`, dùng chung hợp đồng API và có thể chia sẻ kiểu dữ liệu TypeScript; build tĩnh chạy container Nginx nhẹ (`<= 64MB RAM`) hoặc qua `caddy`.
- **`deploy/` (VPS `>= 4GB RAM` + Docker Compose + Caddy):** Chạy `caddy`, `spring-core`, `python-ai`, `admin-web`, `postgres` (PG 16), `redis` (Redis 7 `appendonly yes` + `maxmemory-policy noeviction`).

---

## 2. Mười Hai Quy Tắc Kiến Trúc Bất Biến (`ADR-01` .. `ADR-12`)

Mọi PR, thiết kế và đoạn code sinh bởi AI **BẮT BUỘC** tuân thủ 12 quy tắc sau:

1. **`ADR-01` (Clean Hexagonal 4 Tầng + CQRS + Facade):**
   - Trong mỗi `context-*`: tầng `domain` thuần Java (**cấm import Spring, JPA, Hibernate, Jackson**).
   - Cấm khai báo `@ManyToOne` / `@OneToMany` JPA Entity xuyên qua 2 Bounded Contexts khác nhau (chỉ lưu raw `UUID`).
   - Truy vấn đọc tổng hợp (`GroupFeedQuery`, `AnalyticsQuery`) dùng **CQRS Read Model** chống N+1. Giao dịch ghi xuyên nhiều context (`leaveGroup`, `kickMember`, `deleteAccount`) điều phối qua Facade tại `locketpay-start/adapter/` để tránh circular dependency. Mọi bulk `UPDATE`/`DELETE` JPQL phải có `@Modifying(clearAutomatically = true, flushAutomatically = true)`.
2. **`ADR-02` (Thứ Tự Khóa Pessimistic Toàn Hệ Thống Chống Deadlock):**
   - Luôn khóa theo thứ tự bất biến: **`users (id ASC) -> groups (id ASC) -> expenses (id ASC) -> expense_reactions`**.
   - Trong `deleteAccount`, `leaveGroup`, `kickMember`: phải gom danh sách ID và khóa `ORDER BY id ASC FOR UPDATE` một lượt trước khi cập nhật.
   - Tại `API-FEED-02..03` (`react`): thực thi khóa 3 bước (unlocked read `group_id` $\to$ `groups FOR SHARE` + check membership $\to$ `expenses FOR SHARE` re-verify `group_id` & `GROUP` & `CONFIRMED` & `deleted_at IS NULL`) để chặn reaction mồ côi do `FOR NO KEY UPDATE` không chặn `FOR KEY SHARE` trong PostgreSQL.
3. **`ADR-03` (Idempotency, Transactional Outbox & Tách Biệt Retry OCR):**
   - Bắt buộc `Idempotency-Key` trên cả `POST /api/v1/expenses/ocr` lẫn `POST /api/v1/expenses/manual`. Kiểm tra `REDIS-IDEM` **trước** `HeadObject` S3 và **trước** khi trừ quota OCR. Trạng thái `PROCESSING` (`TTL 30s`) lưu `lock_token` và chỉ xóa trong `finally` bằng **Lua compare-and-delete**. Replay kể cả qua DB luôn trước kiểm tra trùng image_key. Chuyển DONE phải khớp token. Mã giữ quota tổng độc lập số lần chạy.
   - **Transactional Outbox (`TBL-OUTBOX-EVENTS`):** Mọi sự kiện bất đồng bộ (`EVT-01..14` đẩy Redis Streams, cập nhật `auth:tv:{user_id}`, gắn tag S3) phải được ghi vào `outbox_events` **trong cùng transaction PostgreSQL** với dữ liệu nghiệp vụ. Outbox Poller Worker dùng mô hình claim/lease 2 transaction ngắn (`status = 'PROCESSING'`, `worker_id`, `attempt_number` tăng mỗi claim, `lease_expires_at` còn hạn), không giữ DB row lock khi gọi Redis/S3, retry exponential backoff (trừ EVT-01 theo ADR-05) và DLQ (`FAILED` / `CANCELLED`). Tách biệt rõ Outbox Replay (lỗi hạ tầng gửi sự kiện) với OCR DLQ Redrive (`TBL-OCR-DLQ-MESSAGES` — job OCR thất bại sau retry). FCM ghi kết quả theo từng thiết bị. Dọn sự kiện theo purge_after, giữ EVT-12 qua hết tháng cảnh báo.
   - Trên `TBL-EXPENSES`, tách độc lập `manual_retry_count (0..2)` (dành riêng cho User) và `sweeper_retry_count (0..2)` (dành cho DB Sweeper `4 phút`), kèm `ocr_attempt_no` tăng đơn điệu và tăng `version = version + 1` ở mọi bước chuyển trạng thái.
4. **`ADR-04` (Local HMAC S3 Signing, Giới Hạn Thu Hồi 90s & Vòng Đời Tagging Ảnh S3):**
   - **Không cache S3 Presigned URL trên Redis.** Ký local HMAC bằng `S3Presigner` (`60s–90s`, `nosniff`) ngay sau khi DB xác thực quyền. **Giới hạn bảo mật chấp nhận ở MVP:** thành viên rời/bị kick lập tức không thể lấy URL mới, nhưng các URL đã cấp trước đó vẫn còn hiệu lực tối đa `90 giây` cho tới khi hết TTL.
   - Upload dùng **S3 Presigned POST Policy** (`image/webp`, `1..2097152` bytes, gắn tag `status=pending` — giữ S3 Lifecycle rule xóa sau `24h`). Outbox Worker phải kiểm tra DB `deleted_at IS NULL` trước khi gọi `PutObjectTagging(status=active)` (chống race khi user xóa ngay sau khi tạo). Khi xóa mềm giao dịch hoặc xóa tài khoản, đặt `s3_cleanup_status = 'PENDING'` (nếu có ảnh) và gắn tag `status=deleted` để phân biệt trực quan (**không** dùng S3 Lifecycle Expiration cho `status=deleted` và không dùng tuổi object/tag thay đồng hồ DB); việc xóa cứng sau `30 ngày` (`720 giờ`) kể từ `deleted_at` do **DB-Driven Scheduled Cleanup Worker** thực hiện bằng **IAM Cleanup Principal riêng biệt** (App Runtime Principal tuyệt đối không có `s3:DeleteObject`), kèm Job Reconciliation định kỳ đối chiếu DB và S3.
5. **`ADR-05` (Bảo Mật Phiên, Xác Minh Email, Refresh Token & Thu Hồi Phiên Nhất Quán):**
   - Hỗ trợ xác minh Email (`email_verified_at`) và Quên/Đặt lại mật khẩu qua `TBL-AUTH-TOKENS` (SHA-256 `token_hash`, dùng 1 lần, vô hiệu hóa token cũ khi cấp mới). Gửi email qua `@Async` SMTP sau commit (**tuyệt đối không lưu `rawToken` plaintext vào DB/Outbox**). Tài khoản `LOCAL` chưa xác minh email (`email_verified_at IS NULL`) bị **chặn cứng** chưa cấp JWT ở `register` và trả `403 AUTH_EMAIL_NOT_VERIFIED` ở `login`.
   - Mọi API Auth (`login`, `google`, `refresh`, `verify-email`, `reset-password`) đều kiểm tra `users.status == 'ACTIVE'` (`403 AUTH_ACCOUNT_SUSPENDED`). `API-IAM-04` (`refresh`) khóa `users FOR UPDATE -> refresh_tokens FOR UPDATE`.
   - **Nguồn sự thật & Thu hồi phiên 2 lớp:** PostgreSQL (`users.status`, `users.token_version`) là SSOT. Khi thu hồi phiên (`EVT-01`), thực thi **synchronous post-commit invalidation** lên `REDIS-TOKEN-VERSION` (`auth:tv:{user_id}` bằng Lua monotonic guard `new_ver > cur_ver`) kết hợp Outbox `EVT-01` làm recovery nếu Redis lỗi (mục tiêu phục hồi cache trong 5 giây sau khi Redis ghi được và worker hoạt động bình thường). Nếu Redis unavailable/miss, `JwtFilter` fallback đọc trực tiếp PostgreSQL (fail-closed). Các endpoint nhạy cảm (`/api/v1/admin/**`, `DELETE/PATCH /users/me`, `logout`, `visibility`, `image-url`) luôn xác minh DB trực tiếp. EVT-01 dùng hàng ưu tiên riêng, poll tối đa 1 giây, thử lại mỗi giây khi lỗi, cảnh báo nếu quá 5 giây, không dùng backoff chung. Trong MVP, JwtFilter luôn xác nhận status, deleted_at và token_version tại PostgreSQL trước khi chấp nhận JWT, kể cả khi Redis trả HIT. Cache chỉ giúp từ chối nhanh. DB không xác minh được thì chặn. Thu hồi có hiệu lực từ commit, độc lập thời gian cache bắt kịp.
   - `admin-web/` và `/api/v1/admin/**` bảo vệ qua **Cloudflare Access / Tailscale VPN** kèm xác minh JWT `Cf-Access-Jwt-Assertion` tại origin (chặn bypass trực tiếp origin IP), bootstrap Admin đầu tiên qua secret runtime (cấm hardcode credential), bảo vệ không khóa/xóa `SYSTEM_ADMIN` cuối cùng, và ghi `TBL-ADMIN-AUDIT-LOGS` (append-only DB permissions) cho cả thao tác ghi lẫn đọc nhạy cảm.
   - Refresh Token xoay vòng bằng `SELECT ... FOR UPDATE` (**không có grace window server-side**, phối hợp cơ chế serialize các request refresh trong mobile client). Khi phát hiện reuse token `ROTATED`, thu hồi cả `family_id` và tăng `token_version` trong `@Transactional(noRollbackFor = TokenReuseDetectedException.class)`. Khi Google takeover tài khoản `LOCAL` chưa xác minh, vô hiệu hóa toàn bộ `auth_tokens`, `refresh_tokens` và `user_devices.is_active = FALSE`.
6. **`ADR-06` (Bảo Vệ PII, Consent Tier 2 Multimodal & Dữ Liệu Eval Giả Danh):**
   - View `v_ocr_eval_sanitized` chỉ xuất **dữ liệu đã giảm thiểu và giả danh hóa (pseudonymized & minimized)** gồm metrics số/enum/diff và `occurred_month` (`YYYY-MM`, không xuất ngày cụ thể, `raw_ocr_text`, `merchant`, `note`, `user_id`, `image_key` hay raw JSON), retention tối đa `180 ngày`. **Privacy Boundary:** `ACTOR-SYSTEM-ADMIN` tuyệt đối không được xem ảnh hóa đơn hay chi tiết giao dịch `PRIVATE` của người dùng.
   - Consent ảnh độc lập quyền AI tài chính. Spring gọi API-INT-01 lần đầu với stage=TEXT và allow_tier2=false, không gửi key ảnh và không giữ quota Tầng 2. Python chỉ xử lý chữ đã mask và trả DONE hoặc NEEDS_TIER_2, không tự chuyển tầng. Chỉ sau NEEDS_TIER_2, Spring kiểm tra DB, giữ một slot Tầng 2 riêng rồi đọc lại tài khoản ACTIVE chưa xóa, consent, Kill-Switch DB, chủ ảnh, trạng thái OCR_PENDING chưa xóa, attempt và VersionId ngay trước khi gửi lệnh IMAGE. Không dùng cache bật để cấp quyền. Thiếu dữ kiện hoặc không giữ được quota thì không gửi IMAGE. Tận dụng gợi ý chữ hợp lệ để người dùng kiểm tra, nếu không có thì chuyển OCR_FAILED và cho nhập tay. Việc bị từ chối consent không phải lỗi hạ tầng. Không giữ khóa DB qua HTTP. Quyết định cấp quyền cuối là lần đọc DB ngay trước khi Spring phát lệnh IMAGE. Rút quyền hoặc tắt trước quyết định này chặn lượt gửi. Không thể thu hồi lệnh đã cấp đang truyền hoặc đang xử lý. Không xếp hàng IMAGE riêng, không tự retry HTTP. Mỗi lần thử lại phải kiểm tra mới. Hoàn đúng slot nếu hủy trước gửi, timeout hay 5xx theo quy tắc quota.
   - **Kill-Switch Tầng 2 Fail-Safe & AI Cost Telemetry:** `TBL-SYSTEM-CONFIGS` (`system_configs`) trong PostgreSQL là SSOT cho cấu hình Kill-Switch (kèm `version` & audit trail); Redis `sys:cfg:tier2_enabled` chỉ là cache TTL ngắn. Không dùng cache để cho phép gửi ảnh. Đọc DB tại thời điểm cấp quyền. Khi thiếu dòng DB hoặc lỗi đọc cấu hình, hệ thống mặc định **fail-closed (`allow_tier2 = false`)** trong khi Tầng 1 text-only vẫn chạy. Ghi nhận token usage & chi phí ước tính vào `TBL-OCR-USAGE-LOGS` (không lưu raw prompt/PII).
7. **`ADR-07` (Truy Vấn SARGable `Asia/Ho_Chi_Minh` & Hợp Đồng JSON):**
   - Mọi cột thời gian lưu `TIMESTAMPTZ` (UTC). Thống kê tháng tính biên nửa mở `[startUtc, endUtc)` tại Java theo `ZoneId.of("Asia/Ho_Chi_Minh")`; **cấm bọc `AT TIME ZONE` quanh cột `occurred_at` trong mệnh đề `WHERE`**.
   - REST API public (`/api/v1/**`) dùng `camelCase` theo `ApiResponse<T>`; API nội bộ Spring $\leftrightarrow$ FastAPI (`/internal/ocr/extract`, `/internal/financial/analyze`) thống nhất `snake_case` + xác thực `X-Internal-Secret` bằng `hmac.compare_digest`.
8. **`ADR-08` (SSOT Tài Liệu Tiếng Việt & Chống Lộ Secret):**
   - `docs/` (Tiếng Việt) là nguồn sự thật duy nhất (xem bản đồ đầy đủ tại **[`docs/README.md`](docs/README.md)** và **[`04.master-traceability-matrix.md`](docs/05-architecture-fsm/04.master-traceability-matrix.md)**).
   - Cấm commit `.env`, private keys, bcrypt hash thật, hoặc mật khẩu mẫu dạng `Word@123`; chỉ dùng `sample_dev_password` trong tài liệu/test. Không commit các thư mục nội bộ `plans/`, `reviews/`, `reports/`.

9. **`ADR-09` (Tính toán tài chính):** Java tính VND nguyên, kỳ theo giờ Việt Nam, tách dự toán và thực tế. Đọc chi tiêu theo chủ sở hữu qua port, không đếm trùng khoản GROUP hoặc chi cố định. Chốt mốc đầu kỳ độc lập ngân sách, sinh nháp nội bộ không cần AI. Tính số đã dành trên toàn tài khoản, nghĩa vụ theo mục tiêu, theo dõi bằng min(trần đã duyệt, trần tính lại). Khóa yêu cầu phân tích độc lập với job.
10. **`ADR-10` (Riêng tư):** Xác minh quyền đồng ý AI tài chính độc lập OCR, cấu hình và quota trước khi gọi ngoài. Khi thiếu điều kiện vẫn tính nội bộ. Cấm lộ số liệu cá nhân cho nhóm, Admin, FCM và log.
11. **`ADR-11` (Sổ tích lũy):** Giữ thứ tự ADR-02, khóa users trước các bảng tài chính, sau chuỗi khóa hiện hữu khóa mục tiêu, kỳ rồi ngân sách theo ID tăng dần. Chống trùng, cấm âm số dư và ghi Outbox cùng transaction.
12. **`ADR-12` (Duyệt kế hoạch):** AI chỉ đề xuất. Kiểm tra phiên bản, số tiền và quyền sở hữu trước khi chủ tài khoản duyệt. Xem [nghiệp vụ tài chính](docs/01-business-requirements/07.financial-planning-and-savings.md).

---

## 3. Kỹ Năng AI Dùng Chung Trong Repo (`.agents/skills/`)

Repo đã tích hợp sẵn 3 Workspace Skills chuyên biệt cho LocketPay tại `.agents/skills/`:
1. **`doc-framework-architect`** (`.agents/skills/doc-framework-architect/SKILL.md`): Định vị tọa độ `docs/`, đồng bộ Ma trận Truy vết & Postman Collection khi thêm/sửa yêu cầu hoặc API.
2. **`frontend-architect`** (`.agents/skills/frontend-architect/SKILL.md`): Quy chuẩn kiến trúc Mobile React Native, lớp HTTP/refresh token, iOS/Android Native Share Sheet, React Web Admin và Design Tokens `FE-DS-*`.
3. **`implementation-reviewer`** (`.agents/skills/implementation-reviewer/SKILL.md`): Kiểm toán hộp trắng PR/code của Backend Java, Python FastAPI, React Native mobile và React web đối chiếu với `docs/` và `ADR-01..12`.

---

## 4. Lệnh Kiểm Chứng Bắt Buộc Trước Khi Tạo Pull Request / Push

```bash
# 1. Kiểm tra 100% đường dẫn, GFM #anchor, mã ID truy vết & Postman JSON (nếu có sửa docs/)
python3 .agents/skills/doc-framework-architect/scripts/audit_docs.py

# 2. Quét bảo mật chống lộ secret, bcrypt hash & kiểm tra .gitignore
bash .agents/skills/implementation-reviewer/scripts/pre_commit_secret_scan.sh
```
