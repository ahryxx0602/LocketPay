---
name: doc-framework-architect
description: >-
  LocketPay Documentation-as-a-Framework Architect & Traceability Auditor.
  Activate whenever adding or modifying business requirements (GOAL-*, ACTOR-*, REQ-*, AC-*),
  domain models (AGG-*, EVT-*), PostgreSQL tables/views (TBL-*, V-OCR-EVAL-SANITIZED),
  Redis structures (REDIS-*), REST/internal APIs (API-*), FSM transitions (TRN-*),
  or React Native mobile / React Web screens and flows (FE-*), to place specs at exact coordinates and synchronize
  the Master Traceability Matrix and Postman Collection.
---

# Kiến Trúc Sư Khung Tài Liệu & Truy Vết — LocketPay (`doc-framework-architect`)

## 1. Mục Đích
Duy trì thư mục `docs/` của dự án **LocketPay** như một **Khung tài liệu có tọa độ cố định (Coordinate-Addressed Documentation Framework)**, đảm bảo truy vết 2 chiều 100%, không có `#anchor` gãy và không có mã định danh mồ côi khi 6 thành viên cùng làm việc.

## 2. Bảng Định Tuyến Tọa Độ Tài Liệu LocketPay

Tuyệt đối không tạo file Markdown rời rạc ngoài bảng định tuyến dưới đây (xem tổng quan tại [`docs/README.md`](../../../docs/README.md)):

| Loại Thông Tin | Tiền Tố Mã ID | Đường Dẫn File Chuẩn Trong `docs/` | Quy Tắc Heading Neo (`#anchor`) | File Bắt Buộc Đồng Bộ Cùng |
| :--- | :---: | :--- | :--- | :--- |
| Mục tiêu, Non-Scope & RBAC | `GOAL-xx`, `ACTOR-*` | `docs/01-business-requirements/01.overview-and-scope.md` | Mục `## 1` (`GOAL-*`) & `## 3` (`ACTOR-*`) | `04.master-traceability-matrix.md` |
| Định danh, Phiên & Thiết bị | `REQ-IAM-xx`, `AC-IAM-xx` | `docs/01-business-requirements/02.identity-and-access.md` | `### \`REQ-IAM-xx\`` | `04.master-traceability-matrix.md` |
| Nhóm Cặp đôi/Gia đình | `REQ-GRP-xx`, `AC-GRP-xx` | `docs/01-business-requirements/03.group-and-privacy.md` | `### \`REQ-GRP-xx\`` | `04.master-traceability-matrix.md` |
| Upload S3, AI OCR & Chi tiêu | `REQ-OCR-xx`, `REQ-EXP-xx` | `docs/01-business-requirements/04.ocr-and-expenses.md` | `### \`REQ-OCR-xx\``, `### \`REQ-EXP-xx\`` | `04.master-traceability-matrix.md` |
| Group Feed, Reaction & FCM | `REQ-FEED-xx`, `AC-FEED-xx` | `docs/01-business-requirements/05.feed-and-notifications.md` | `### \`REQ-FEED-xx\`` | `04.master-traceability-matrix.md` |
| Aggregate Root & Output Port | `AGG-*` | `docs/02-domain-model/03.aggregate-roots.md` | `### \`AGG-*\`` | `01.ubiquitous-language.md`, `04.master-traceability-matrix.md` |
| Sự kiện Miền (`AFTER_COMMIT`) | `EVT-xx` | `docs/02-domain-model/04.domain-events.md` | Bảng mục `## 1` + `### \`EVT-xx\`` | `03.event-message-contracts.md`, `04.master-traceability-matrix.md` |
| Bảng & View PostgreSQL 16 | `TBL-*`, `V-OCR-EVAL-SANITIZED` | `docs/03-database-design/01.schema-and-erd.md` | Mermaid `erDiagram` + `### \`TBL-*\`` | `02.indexing-strategy.md`, Flyway `V1`/`V2`, `04.master-traceability-matrix.md` |
| Cấu trúc Cache/Quota/Stream Redis | `REDIS-*` | `docs/03-database-design/03.redis-data-structures.md` | `### \`REDIS-*\`` | `03.event-message-contracts.md`, `04.master-traceability-matrix.md` |
| Đặc tả REST & Internal API | `API-*-xx` | `docs/04-api-and-events/02.endpoints-specification.md` | Bảng tổng hợp `## 1` + `#### \`API-*-xx\`` | `01.api-conventions-and-errors.md`, `docs/locketpay-postman-collection.json`, `04.master-traceability-matrix.md` |
| Bước chuyển Máy trạng thái | `TRN-xx` | `docs/05-architecture-fsm/02.expense-and-group-state-machine.md` | `stateDiagram-v2` + `### \`TRN-xx\`` | `04.master-traceability-matrix.md` |
| Kiến trúc, Design, Screen, State & QA Mobile | `FE-ARCH-xx`, `FE-DS-xx`, `FE-SCR-xx`, `FE-STATE-xx`, `FE-QA-xx` | `docs/06-frontend-architecture/01..05.md` | `### \`FE-*-xx\`` | `04.master-traceability-matrix.md` |
| Frontend implementation handoff / team standards | Existing `FE-SCR-01..08` references only; **no new traceability IDs** | `docs/frontend/README.md`, `FE-IMPLEMENTATION-PLAN.md`, `FE-SCR-01..08.md`, `DESIGN-SYSTEM.md`, `ARCHITECTURE.md`, `NAVIGATION-FLOW.md`, `COMPONENT-INVENTORY.md`, `I18N-SPECIFICATION.md`, `UI-CONSISTENCY-RULES.md` | Ordinary descriptive headings; each feature links to canonical business/API/FSM and `docs/06-frontend-architecture/` anchors | Keep canonical requirements in `docs/01-business-requirements/`, `docs/04-api-and-events/`, `docs/06-frontend-architecture/`, and `04.master-traceability-matrix.md` synchronized when behavior/IDs change |

## 3. Quy Trình Thực Thi Bắt Buộc

1. **Đọc Khuôn Mẫu Khối Chuẩn:** Xem [`references/doc-coordinate-schema.md`](./references/doc-coordinate-schema.md) trước khi viết/sửa bất kỳ khối `REQ-*`, `API-*` hoặc dòng Ma trận nào.
2. **Quy tắc Heading GFM Thuần Mã ID (`LSN-05`):**
   - **ĐÚNG:** `### \`REQ-OCR-01\`` rồi xuống dòng ghi `- **Tên yêu cầu:** ...` (sinh đúng slug `#req-ocr-01`).
   - **SAI:** `### \`REQ-OCR-01\`: Tiếp nhận ảnh...` (sinh slug dài có dấu Tiếng Việt làm đứt toàn bộ link `#req-ocr-01`).
   - Không viết gộp khoảng link kiểu `[API-IAM-01..05](...)`; phải tách từng link riêng `[API-IAM-01](...#api-iam-01), [API-IAM-02](...#api-iam-02)`.
3. **Đồng Bộ Ngay Trong Cùng Một Lượt:**
   - Cập nhật `docs/05-architecture-fsm/04.master-traceability-matrix.md`.
   - Nếu thêm/sửa REST API public: cập nhật `docs/locketpay-postman-collection.json` (chỉ dùng mật khẩu mẫu `sample_dev_password`, cấm `Word@123`).
   - `docs/frontend/` là tài liệu implementation/detail handoff cho các feature `FE-SCR-01..08`, không phải nơi tạo ID nghiệp vụ/API/FSM hoặc thay thế các anchor canonical. Nếu phát hiện hoặc duyệt thay đổi business/UI/API/FSM, cập nhật tài liệu tọa độ canonical và traceability matrix ngay; chỉ sửa handoff để phản chiếu quyết định đã được duyệt.
4. **Chạy Script Kiểm Chứng Tự Động (Bắt Buộc Exit Code `0`):**
   ```bash
   python3 .agents/skills/doc-framework-architect/scripts/audit_docs.py
   ```
   Chỉ hoàn tất khi script báo `Broken file paths: 0`, `Broken pure-GFM #anchors: 0`, và `Missing in 04.master-traceability-matrix.md: 0`.
