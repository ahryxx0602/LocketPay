# Mục Lục & Hướng Dẫn Cấu Trúc Tài Liệu Kỹ Thuật LocketPay (`docs/README.md`)

> **Nguồn Sự Thật Duy Nhất (Single Source of Truth — `ADR-08`):** Toàn bộ 8 phân hệ tài liệu Tiếng Việt trong thư mục `docs/` này là chuẩn thiết kế chính thức để team 6 người (**2 Java + 1 Python AI + 2 React Native/Native + 1 QA/DevOps**) triển khai code và nghiệm thu MVP.
> *(Lưu ý: Thư mục `docs/en/` là bản nháp cũ đã gắn nhãn `DEPRECATED`, tuyệt đối không dùng để code).*

---

## 1. Triết Lý Tổ Chức: Khung Tài Liệu Có Tọa Độ Cố Định

Thay vì viết tài liệu rời rạc dễ lệch nhau khi nhiều người cùng làm, `docs/` được vận hành như một **hệ tọa độ truy vết 2 chiều 100%**:
- Mỗi thành phần trong hệ thống đều mang một **Mã Định Danh Duy Nhất** (`GOAL-*`, `ACTOR-*`, `REQ-*`, `AC-*`, `AGG-*`, `EVT-*`, `TBL-*`, `REDIS-*`, `API-*`, `TRN-*`, `FE-*`).
- Mỗi mã có một tiêu đề neo chuẩn GitHub Flavored Markdown riêng biệt (ví dụ `### \`REQ-OCR-01\``, `#### \`API-OCR-02\``, `### \`TBL-EXPENSES\``) để nhảy trực tiếp tới đúng đoạn đặc tả qua `#anchor`.
- Mọi thay đổi ở bất kỳ tầng nào đều hội tụ tại **[Ma Trận Truy Vết Tổng Thể (`04.master-traceability-matrix.md`)](05-architecture-fsm/04.master-traceability-matrix.md)**.

```mermaid
flowchart LR
    B1["01. Business Requirements\n(GOAL-*, ACTOR-*, REQ-*, AC-*)"] --> B2["02. Domain Model\n(AGG-*, EVT-*, CQRS/Facade)"]
    B2 --> B3["03. Database & Redis\n(TBL-*, Index, REDIS-*)"]
    B2 --> B4["04. API & Events\n(API-*, Streams, Postman)"]
    B3 --> B5["05. Architecture & FSM\n(7 Modules, TRN-*, Matrix)"]
    B4 --> B5
    B4 --> B6["06. Mobile & Admin Web\n(FE-ARCH/DS/SCR/STATE/QA)"]
    B5 --> B6
    B5 --> B7["07. Operations & Quality\n(Testing, Security, Ops, Recovery)"]
```

---

## 2. Lộ Trình Đọc Nhanh Theo Vai Trò Trong Nhóm

| Vai Trò Trong Team | Thứ Tự Tài Liệu Cần Đọc Trước Khi Code |
| :--- | :--- |
| **Java Spring Boot Dev (2 người)** | 1. [`/AGENTS.md`](../AGENTS.md) (`ADR-01..12`) $\to$ 2. [`01.backend-architecture-and-fsm.md`](05-architecture-fsm/01.backend-architecture-and-fsm.md) $\to$ 3. [`02.bounded-contexts.md`](02-domain-model/02.bounded-contexts.md) & [`03.aggregate-roots.md`](02-domain-model/03.aggregate-roots.md) $\to$ 4. [`01.schema-and-erd.md`](03-database-design/01.schema-and-erd.md) & [`03.redis-data-structures.md`](03-database-design/03.redis-data-structures.md) $\to$ 5. [`02.endpoints-specification.md`](04-api-and-events/02.endpoints-specification.md) |
| **Python AI / Data Dev (1 người)** | 1. [`04.ocr-and-expenses.md`](01-business-requirements/04.ocr-and-expenses.md) (`REQ-OCR-02..03`) $\to$ 2. [`03.event-message-contracts.md`](04-api-and-events/03.event-message-contracts.md) & [`API-INT-01`](04-api-and-events/02.endpoints-specification.md#api-int-01) $\to$ 3. [`V-OCR-EVAL-SANITIZED`](03-database-design/01.schema-and-erd.md#v-ocr-eval-sanitized) |
| **React Native, React Web & Native Dev (2 người)** | 1. Trọn bộ [`06-frontend-architecture/01..05`](06-frontend-architecture/01.frontend-architecture-and-standards.md) (`mobile/` & `admin-web/` tách biệt) $\to$ 2. [`01.api-conventions-and-errors.md`](04-api-and-events/01.api-conventions-and-errors.md) & [`02.endpoints-specification.md`](04-api-and-events/02.endpoints-specification.md) $\to$ 3. [`locketpay-postman-collection.json`](locketpay-postman-collection.json) |
| **QA & DevOps (1 người)** | 1. [`04.master-traceability-matrix.md`](05-architecture-fsm/04.master-traceability-matrix.md) $\to$ 2. Các tiêu chí `AC-*` trong `01-business-requirements/02..06` $\to$ 3. [`05.frontend-verification-and-qa-checklist.md`](06-frontend-architecture/05.frontend-verification-and-qa-checklist.md) (`FE-QA-01..11`) $\to$ 4. Trọn bộ [`07-operations-and-quality/`](07-operations-and-quality/01.testing-strategy.md) |

> **Bổ sung Frontend implementation handoff:** Mobile developer và Codex phải đọc [docs/frontend/README.md](frontend/README.md), [FE-IMPLEMENTATION-PLAN.md](frontend/FE-IMPLEMENTATION-PLAN.md), đặc tả `FE-SCR-01..08` và các shared standards trong `docs/frontend/`. Đây là tài liệu triển khai chi tiết bổ sung; các yêu cầu/ID canonical vẫn truy về `docs/01-business-requirements/`, `docs/06-frontend-architecture/`, API/FSM và `docs/05-architecture-fsm/04.master-traceability-matrix.md`. Không tạo ID nghiệp vụ/API/FSM mới chỉ trong handoff này.

---

## 3. Bản Đồ Tọa Độ & Mục Lục Chi Tiết 7 Phân Hệ (`docs/`)

### Phân hệ 01 — Yêu Cầu Nghiệp Vụ & Phân Quyền (`01-business-requirements/`)
| File | Tiền Tố Mã | Nội Dung Cốt Lõi |
| :--- | :---: | :--- |
| [`00.index.md`](01-business-requirements/00.index.md) | — | Trang chỉ mục nhanh của phân hệ yêu cầu nghiệp vụ. |
| [`01.overview-and-scope.md`](01-business-requirements/01.overview-and-scope.md) | `GOAL-01..08`<br>`ACTOR-*` | 8 mục tiêu MVP, 7 hạng mục Non-Scope (dời sang Phase 2) và Ma trận phân quyền RBAC 6 Actor. |
| [`02.identity-and-access.md`](01-business-requirements/02.identity-and-access.md) | `REQ-IAM-01..03`<br>`AC-IAM-01..03` | Đăng ký/Đăng nhập Email & Google OAuth, Xác minh Email & Quên mật khẩu, Refresh Token, Consent Tier 2, FCM Device, Xóa tài khoản Apple 5.1.1(v). |
| [`03.group-and-privacy.md`](01-business-requirements/03.group-and-privacy.md) | `REQ-GRP-01..02`<br>`AC-GRP-01..02` | Tạo/tham gia tối đa 5 nhóm (2–5 người/nhóm), mã mời CSPRNG 24h, rời nhóm, kick, chuyển quyền `GROUP_ADMIN`, đóng mềm nhóm. |
| [`04.ocr-and-expenses.md`](01-business-requirements/04.ocr-and-expenses.md) | `REQ-OCR-01..03`<br>`REQ-EXP-01..02` | Upload S3 Presigned POST, `Idempotency-Key`, Hybrid OCR 2 tầng, nhập tay tiền mặt, tách retry User/Sweeper, `PRIVATE <-> GROUP`, thống kê `UTC+7`. |
| [`05.feed-and-notifications.md`](01-business-requirements/05.feed-and-notifications.md) | `REQ-FEED-01..02`<br>`AC-FEED-01..02` | In-App Locket Group Feed (Cursor microseconds, Allowlist DTO, local HMAC S3 URL), thả/gỡ 5 Emoji Reaction, đẩy thông báo FCM bảo mật. |
| [`06.admin-operations.md`](01-business-requirements/06.admin-operations.md) | `REQ-ADM-01..04`<br>`AC-ADM-01..04` | Quản trị hệ thống: Outbox/DLQ replay, S3 Reconciliation, Kill-Switch Tầng 2, AI Eval Dashboard, Khóa user & Reset Quota OCR. |
| [07.financial-planning-and-savings.md](01-business-requirements/07.financial-planning-and-savings.md) | `REQ-FIN-01..07`, `AC-FIN-01..07` | Hồ sơ, thu chi, mục tiêu, sổ, ngân sách, phân tích và cảnh báo. |

### Phân hệ 02 — Mô Hình Miền & Bounded Contexts (`02-domain-model/`)
| File | Tiền Tố Mã | Nội Dung Cốt Lõi |
| :--- | :---: | :--- |
| [`01.ubiquitous-language.md`](02-domain-model/01.ubiquitous-language.md) | — | Từ điển thuật ngữ chuẩn dùng chung trong code, DB, API và trao đổi nhóm. |
| [`02.bounded-contexts.md`](02-domain-model/02.bounded-contexts.md) | — | Quy tắc cô lập 5 `context-*`, CQRS Read Model (`GroupFeedQuery`, `AnalyticsQuery`), Use-Case Facade tại `locketpay-start` chống circular dependency. |
| [`03.aggregate-roots.md`](02-domain-model/03.aggregate-roots.md) | `AGG-*` | Bất biến miền (Invariants) và Output Ports của `AGG-USER`, `AGG-GROUP`, `AGG-EXPENSE`, `AGG-GROUP-FEED` và các aggregate tài chính. |
| [`04.domain-events.md`](02-domain-model/04.domain-events.md) | `EVT-01..14` | 14 sự kiện miền ghi vào **Transactional Outbox (`TBL-OUTBOX-EVENTS`)** trong cùng transaction PostgreSQL. |

### Phân hệ 03 — Thiết Kế Cơ Sở Dữ Liệu PostgreSQL & Redis (`03-database-design/`)
| File | Tiền Tố Mã | Nội Dung Cốt Lõi |
| :--- | :---: | :--- |
| [`01.schema-and-erd.md`](03-database-design/01.schema-and-erd.md) | `TBL-*`<br>`V-OCR-EVAL-SANITIZED` | Sơ đồ ERD Mermaid, đặc tả 27 bảng PostgreSQL 16 (bao gồm `TBL-SYSTEM-CONFIGS`, `TBL-OCR-DLQ-MESSAGES`, `TBL-RECONCILIATION-JOBS`, `TBL-OCR-USAGE-LOGS`, `TBL-NOTIFICATION-LOGS`, `TBL-DELETION-TOMBSTONES`), thứ tự khóa và View giả danh cho Pandas. |
| [`02.indexing-strategy.md`](03-database-design/02.indexing-strategy.md) | — | 10 Partial/Covering Indexes trọng yếu, quy tắc viết SQL SARGable cho múi giờ `Asia/Ho_Chi_Minh` và tuple cursor pagination. |
| [`03.redis-data-structures.md`](03-database-design/03.redis-data-structures.md) | `REDIS-*` | Đặc tả key pattern, Lua script, TTL và cấu hình `noeviction` cho `REDIS-IDEM`, `REDIS-QUOTA-OCR`, `REDIS-RATE-LIMIT`, `REDIS-TOKEN-VERSION`, Streams. |

### Phân hệ 04 — Hợp Đồng REST API, Sự Kiện & Postman (`04-api-and-events/`)
| File | Tiền Tố Mã | Nội Dung Cốt Lõi |
| :--- | :---: | :--- |
| [`01.api-conventions-and-errors.md`](04-api-and-events/01.api-conventions-and-errors.md) | — | Envelope JSON `ApiResponse<T>`, công thức `request_hash` (`OCR` & `MANUAL`), Optimistic Lock `version` / `If-Match`, và Bảng mã lỗi chuẩn. |
| [`02.endpoints-specification.md`](04-api-and-events/02.endpoints-specification.md) | `API-IAM-01..13`<br>`API-GRP-01..07`<br>`API-OCR-01..04`<br>`API-EXP-01..09`<br>`API-FEED-01..03`<br>`API-ADM-01..19`<br>`API-FIN-01..25`<br>`API-INT-01..02` | Đặc tả chi tiết toàn bộ **81 thao tác REST công khai + 2 API nội bộ FastAPI** (Authority, Path, Request, Invariants, Response JSON mẫu). |
| [`03.event-message-contracts.md`](04-api-and-events/03.event-message-contracts.md) | — | Schema payload Outbox & Redis Streams (`stream:ocr:jobs`, `stream:fcm:events`, `stream:financial:jobs`), `/internal/financial/analyze` và `/internal/ocr/extract` (`snake_case`). |
| [`locketpay-postman-collection.json`](locketpay-postman-collection.json) | — | File Postman Collection v2.1 import dùng ngay để test toàn bộ 81 thao tác HTTP công khai. |

### Phân hệ 05 — Kiến Trúc Tổng Thể, Máy Trạng Thái & Ma Trận Truy Vết (`05-architecture-fsm/`)
| File | Tiền Tố Mã | Nội Dung Cốt Lõi |
| :--- | :---: | :--- |
| [`01.backend-architecture-and-fsm.md`](05-architecture-fsm/01.backend-architecture-and-fsm.md) | — | Cây thư mục chuẩn của cả 5 mảng (`backend-core/`, `ai-service/`, `mobile/`, `admin-web/`, `deploy/`) và Sequence Diagram luồng OCR bất đồng bộ. |
| [`02.expense-and-group-state-machine.md`](05-architecture-fsm/02.expense-and-group-state-machine.md) | `TRN-00..20` | Sơ đồ `stateDiagram-v2` và đặc tả Pre/Post-conditions cho 21 nhóm chuyển trạng thái của `Expense`, `Visibility`, `Group` và kế hoạch tài chính. |
| [`04.master-traceability-matrix.md`](05-architecture-fsm/04.master-traceability-matrix.md) | Mọi mã nghiệp vụ và kỹ thuật | **Trái tim của bộ tài liệu:** Ma trận ánh xạ 2 chiều không đứt gãy từ `GOAL/REQ/AC` tới `ACTOR`, `AGG/EVT`, `TBL/REDIS`, `API`, `TRN` và `FE`. |

### Phân hệ 06 — Kiến Trúc Giao Diện React Native Mobile, React Web & Native (`06-frontend-architecture/`)
| File | Tiền Tố Mã | Nội Dung Cốt Lõi |
| :--- | :---: | :--- |
| [`01.frontend-architecture-and-standards.md`](06-frontend-architecture/01.frontend-architecture-and-standards.md) | `FE-ARCH-01..04` | Tổ chức Feature-First React Native, cầu nối iOS Swift Share Extension (App Group) / Android Share Intent, Keychain/Keystore secure storage, POC nén WebP. |
| [`02.ui-ux-design-system-and-stitch.md`](06-frontend-architecture/02.ui-ux-design-system-and-stitch.md) | `FE-DS-01..03` | Bảng màu Emerald/Indigo/Slate, Typography `tabular-nums` cho tiền tệ VNĐ, 6 Category và 5 Emoji Reaction chuẩn. |
| [`03.portals-and-screen-specifications.md`](06-frontend-architecture/03.portals-and-screen-specifications.md) | `FE-SCR-01..18` | Đặc tả 15 màn hình Mobile (`FE-SCR-01..08`, `FE-SCR-12..18`) + 3 màn hình Admin Web (`FE-SCR-09..11`). |
| [`04.state-management-and-data-flow.md`](06-frontend-architecture/04.state-management-and-data-flow.md) | `FE-STATE-01..05` | Serialize refresh request, giữ `Idempotency-Key` khi retry mạng, polling backoff `45s` + silent FCM wakeup, `If-Match` Optimistic Lock. |
| [`05.frontend-verification-and-qa-checklist.md`](06-frontend-architecture/05.frontend-verification-and-qa-checklist.md) | `FE-QA-01..12` | Các kịch bản nghiệm thu bắt buộc trên thiết bị thật iOS/Android trước khi phát hành. |

### Phân hệ 07 — Kiểm Thử, Bảo Mật, Vận Hành & Chỉ Số (`07-operations-and-quality/`)
| File | Tiền Tố / Phạm Vi | Nội Dung Cốt Lõi |
| :--- | :---: | :--- |
| [`01.testing-strategy.md`](07-operations-and-quality/01.testing-strategy.md) | `Testing` | Test pyramid & 9 nhóm test backend bắt buộc (Auth, Authz, Concurrency, Idempotency, OCR, S3, Redis, FCM, DB). |
| [`02.security-and-privacy.md`](07-operations-and-quality/02.security-and-privacy.md) | `Security` | Threat model, giới hạn bảo mật `90s` S3 URL được chấp nhận ở MVP, Consent Tầng 2 & dữ liệu Eval giả danh. |
| [`03.deployment-and-operations.md`](07-operations-and-quality/03.deployment-and-operations.md) | `Ops` | Docker Compose, network, healthcheck, secrets, backup/restore PostgreSQL, Redis persistence, monitoring & rollback. |
| [`04.error-recovery.md`](07-operations-and-quality/04.error-recovery.md) | `Recovery` | Transactional Outbox (`TBL-OUTBOX-EVENTS`), retry/DLQ, S3-DB Reconciliation Job & Disaster Recovery. |
| [`05.success-metrics.md`](07-operations-and-quality/05.success-metrics.md) | `Metrics` | 8 chỉ số nghiệm thu sản phẩm (Accuracy, Latency p95, Correction Rate, Delivery Rate) & benchmark chi phí token. |


### Phân hệ 08 — Dữ Liệu, Huấn Luyện & Vận Hành AI/ML (`08-ai-ml/`)
| File | Phạm vi | Nội dung cốt lõi |
| :--- | :---: | :--- |
| [`README.md`](08-ai-ml/README.md) | Chỉ mục | Phạm vi tài liệu AI/ML và thứ tự triển khai theo pipeline OCR hiện tại. |
| [`01.dataset-sources.md`](08-ai-ml/01.dataset-sources.md) | Nguồn dữ liệu | Dataset công khai, giới hạn giấy phép và kế hoạch thu thập ảnh hóa đơn/biên lai riêng. |
| [`02.data-governance.md`](08-ai-ml/02.data-governance.md) | PII & consent | Provenance, phân loại dữ liệu, đồng ý huấn luyện, giảm thiểu PII, retention và xóa dữ liệu. |
| [`03.training-workflow.md`](08-ai-ml/03.training-workflow.md) | OCR/KIE | Chuẩn hóa nhãn, chia tập, baseline, huấn luyện/tinh chỉnh và quản lý phiên bản dataset/model. |
| [`04.evaluation-and-release.md`](08-ai-ml/04.evaluation-and-release.md) | Đánh giá & phát hành | Metrics, kiểm thử hồi quy, benchmark, rollout/rollback và tích hợp với OCR hai tầng hiện tại. |
| [`05.public-references.md`](08-ai-ml/05.public-references.md) | Nghiên cứu công khai | Paper, benchmark và pipeline OCR/KIE gần với bài toán hóa đơn tiếng Việt của LocketPay. |
| [`06.expense-image-ml-design.md`](08-ai-ml/06.expense-image-ml-design.md) | Phân loại ảnh chi tiêu | Hóa đơn/biên lai OCR và ảnh món ăn/đồ vật nhập tay; đề xuất schema, dataset và phạm vi ML. |


---

## 4. Quy Tắc Khi Thành Viên Cần Sửa Hoặc Thêm Mới Tài Liệu

1. **Đặt đúng tọa độ file:** Tra bảng ở Mục 3 để thêm vào đúng file; tuyệt đối không tạo file Markdown lẻ không đánh số thứ tự `01.`, `02.`.
2. **Giữ tiêu đề GFM thuần Mã ID:** Tiêu đề mục đặc tả chỉ chứa mã định danh trong cặp backticks (ví dụ `### \`REQ-OCR-01\``, `#### \`API-OCR-02\``) và đưa tên mô tả xuống dòng `- **Tên yêu cầu / Chức năng:** ...` ngay bên dưới để không làm hỏng `#anchor`.
3. **Đồng bộ Ma trận & Postman:** Mỗi khi thêm/sửa `REQ-*` hoặc `API-*`, bắt buộc cập nhật ngay [`04.master-traceability-matrix.md`](05-architecture-fsm/04.master-traceability-matrix.md) và [`locketpay-postman-collection.json`](locketpay-postman-collection.json).
4. **Chạy lệnh kiểm định tự động trước khi commit (bắt buộc báo `PASS 100%`):**
   ```bash
   python3 .agents/skills/doc-framework-architect/scripts/audit_docs.py
   bash .agents/skills/implementation-reviewer/scripts/pre_commit_secret_scan.sh
   ```

## Kiểm tra trước khi triển khai

Đối chiếu [31 điều kiện](05-architecture-fsm/04.master-traceability-matrix.md#review-checklist), [quy tắc theo kỳ](01-business-requirements/07.financial-planning-and-savings.md#period-calculation), [hợp đồng](07-operations-and-quality/01.testing-strategy.md#contract-checks) và [kế hoạch triển khai](07-operations-and-quality/03.deployment-and-operations.md#delivery-plan).

## Đồng bộ trước triển khai

Xem [20 điều kiện nghiệm thu](05-architecture-fsm/04.master-traceability-matrix.md#final-review), [hợp đồng ngoại lệ](04-api-and-events/02.endpoints-specification.md#financial-examples) và [ánh xạ yêu cầu phân tích](03-database-design/01.schema-and-erd.md#tbl-financial-analysis-requests). Giữ 81 thao tác công khai và 2 đường dẫn nội bộ. OCR dùng hai lượt trên cùng đường dẫn.
