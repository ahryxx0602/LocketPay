---
name: implementation-reviewer
description: >-
  LocketPay Independent White-Box Code, Architecture & Security Reviewer
  (Java 21 Spring Boot Hexagonal, PostgreSQL 16, Redis 7, Python FastAPI, React Native, React Web).
  Activate when reviewing PRs, git diffs, or completed phase tasks against docs/,
  AGENTS.md (ADR-01..08), concurrency lock ordering, and secret-leakage prevention.
---

# Chuyên Gia Kiểm Toán Mã Nguồn & Bảo Mật — LocketPay (`implementation-reviewer`)

## 1. Mục Đích
Thực hiện kiểm toán hộp trắng (White-Box Code Audit, **STRICT READ-ONLY** đối với code sản phẩm) đối chiếu `git diff` thực tế với đặc tả trong [`docs/`](../../../docs/README.md) và 8 quy tắc bất biến trong [`AGENTS.md`](../../../AGENTS.md).

## 2. Checklist Kiểm Toán Bắt Buộc Trên 4 Tầng Hệ Thống

### A. Backend Java Spring Boot (`backend-core/`) & PostgreSQL/Redis
1. **Ranh giới Modular Monolith & Hexagonal (`ADR-01`):**
   - Tầng `*-domain` có import nhầm Spring, JPA, Hibernate, Jackson không?
   - Có `@ManyToOne` / `@OneToMany` Entity xuyên qua 2 `context-*` khác nhau không? (Bắt buộc chỉ lưu raw `UUID`).
   - Bulk `UPDATE`/`DELETE` JPQL đã gắn `@Modifying(clearAutomatically = true, flushAutomatically = true)` chưa?
   - Tác vụ đẩy Redis Streams / gắn tag S3 / cập nhật `auth:tv:` đã nằm trong `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` chưa?
2. **Thứ tự Khóa & Chống Race Condition (`ADR-02`, `ADR-03`):**
   - Mọi giao dịch ghi nhiều bảng có khóa đúng thứ tự `users (id ASC) -> groups (id ASC) -> expenses (id ASC) -> expense_reactions` không?
   - `deleteAccount` / `leaveGroup` / `kickMember` đã gom ID và khóa `ORDER BY id ASC FOR UPDATE` một lượt chưa?
   - `API-FEED-02..03` (`react`) đã thực hiện đủ khóa 3 bước (`unlocked read group_id -> groups FOR SHARE -> expenses FOR SHARE`) chưa?
   - `REDIS-IDEM` có kiểm tra **trước** `HeadObject` S3 & Quota và xóa `PROCESSING` trong `finally` bằng **Lua compare-and-delete `lock_token`** chưa?
   - `API-IAM-04` khi bắt `ROTATED` token có dùng `noRollbackFor = TokenReuseDetectedException.class` (hoặc `REQUIRES_NEW`) để không bị rollback lệnh thu hồi `family_id` không? Google takeover có tắt `user_devices.is_active = FALSE` không?
3. **S3, Timezone & Query Performance (`ADR-04`, `ADR-07`):**
   - Có cache nhầm S3 URL lên Redis không? Đã gọi `PutObjectTagging(status=active)` sau `API-OCR-02` và `status=deleted` khi xóa mềm chưa?
   - Truy vấn thống kê `Asia/Ho_Chi_Minh` có tính biên `[startUtc, endUtc)` ở Java không, hay bọc `AT TIME ZONE` quanh `occurred_at` làm hỏng Index?

### B. Python AI Service (`ai-service/`)
- Đã dùng `hmac.compare_digest` kiểm tra `X-Internal-Secret` và thống nhất `snake_case` cho `/internal/ocr/extract` chưa?
- Container `python-ai` trong `docker-compose.yml` chỉ dùng `expose: ["8000"]` (không mở `ports:` ra host) và tách Pandas eval sang `profile: ["eval"]` chưa?
- Trước khi gọi S3 `GetObject` Tầng 2: đã validate regex `image_key`, kiểm tra magic bytes `RIFF....WEBP` và đặt `PIL.Image.MAX_IMAGE_PIXELS` chưa?

### C. React Native Mobile & Native (`mobile/`)
- HTTP client có serialize các request refresh để chỉ gọi refresh một lần khi nhiều request cùng gặp `401` không?
- Token có nằm trong Keychain / Keystore secure storage, giữ cố định `Idempotency-Key` khi retry, và polling `45s` cho `FE-SCR-03` không?
- Native Share Sheet, WebP, on-device OCR, FCM, OS minimum và accessibility có đạt `FE-QA-01`, `FE-QA-09`, `FE-QA-10`, `FE-QA-11` không?
- Feature scope có khớp `docs/frontend/FE-SCR-01..08.md`, Figma và shared `DESIGN-SYSTEM.md`, `ARCHITECTURE.md`, `NAVIGATION-FLOW.md`, `COMPONENT-INVENTORY.md`, `I18N-SPECIFICATION.md`, `UI-CONSISTENCY-RULES.md` không? Có component/style/navigation duplication hoặc hardcoded UI text không?
- FE-SCR-02 có gate image metadata `food | bill | receipt` trước upload và giữ gate riêng với no-text image-labeling category suggestion `>= 0.70` không? Không được tự giả định metadata format/API transport hoặc coi client validation là server security.
- Có state/error/validation/test coverage theo assigned feature spec, 2 locale, touch target, contrast và 200% text scale không?

### D. React Web Admin (`admin-web/`)
- Web admin có entrypoint/build độc lập với mobile, route guard theo role, API authorization và Zero-Trust origin protection không?
- Có giữ privacy boundary, reason/confirm cho hành động nhạy cảm, session timeout và keyboard/accessibility checks theo `FE-QA-06..08` không?

### E. Quét Bảo Mật & Độ Khớp Tài Liệu
Chạy 2 script kiểm chứng:
```bash
bash .agents/skills/implementation-reviewer/scripts/pre_commit_secret_scan.sh
python3 .agents/skills/doc-framework-architect/scripts/audit_docs.py
```

## 3. Định Dạng Báo Cáo Lỗi (`FND-001`, ...)
Mỗi lỗi phát hiện phải trích dẫn chính xác `file:line`, mức độ (`CRITICAL` | `HIGH` | `MEDIUM` | `LOW`), phân loại (`SPEC_MISMATCH` | `ARCH_DDD_VIOLATION` | `CONCURRENCY_BUG` | `SECURITY_SECRET` | `TEST_GAP`), bằng chứng dòng code và hướng dẫn sửa cụ thể bằng **Tiếng Việt**.
