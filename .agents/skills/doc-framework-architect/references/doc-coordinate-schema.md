# Khuôn Mẫu Khối Tài Liệu Chuẩn LocketPay (`doc-coordinate-schema.md`)

Toàn bộ tài liệu trong `docs/` viết 100% bằng **Tiếng Việt** chuyên ngành theo đúng khuôn mẫu dưới đây.

## 1. Khối Yêu Cầu Nghiệp Vụ (`docs/01-business-requirements/02..05.md`)

```markdown
### `REQ-<DOMAIN>-<NN>`
- **Tên yêu cầu:** <Tiêu đề ngắn gọn, rõ nghĩa>
- **Đối tượng sử dụng (RBAC):** `<ACTOR-GUEST | ACTOR-OWNER | ACTOR-MEMBER | ACTOR-GROUP-ADMIN | ACTOR-SYSTEM>`
- **Mục tiêu:** <1-2 câu mô tả giá trị nghiệp vụ cốt lõi>
- **Quy tắc nghiệp vụ & Ràng buộc bất biến (Invariants):**
  - <Quy tắc 1 + thứ tự khóa `users -> groups -> expenses` nếu có>
  - <Mã lỗi chuẩn khi vi phạm, khớp `01.api-conventions-and-errors.md`>
- **Tiêu chí nghiệm thu (`AC-<DOMAIN>-<NN>`):**
  - <Kịch bản kiểm chứng đo lường được kèm HTTP status>
- **Liên kết kỹ thuật (Traceability Links):**
  - Domain: [`AGG-<NAME>`](../02-domain-model/03.aggregate-roots.md#agg-<name>)
  - Database / Redis: [`TBL-<NAME>`](../03-database-design/01.schema-and-erd.md#tbl-<name>), [`REDIS-<NAME>`](../03-database-design/03.redis-data-structures.md#redis-<name>)
  - API: [`API-<GRP>-01`](../04-api-and-events/02.endpoints-specification.md#api-<grp>-01)
  - FSM: [`TRN-<NN>`](../05-architecture-fsm/02.expense-and-group-state-machine.md#trn-<nn>)
```

## 2. Khối Đặc Tả REST API Endpoint (`docs/04-api-and-events/02.endpoints-specification.md`)

Cập nhật đồng thời tại **2 vị trí** trong `02.endpoints-specification.md` (và đồng bộ sang `docs/locketpay-postman-collection.json`):

1. Dòng tóm tắt tại `## 1. Bảng Tổng Hợp Endpoints & Phân Quyền Truy Cập`:
   ```markdown
   | [`API-<GRP>-<NN>`](#api-<grp>-<nn>) | `<METHOD> /api/v1/...` | `<permitAll | isAuthenticated()> (<ACTOR-*>)` | <Mô tả ngắn> |
   ```
2. Khối chi tiết (giữ tiêu đề thuần mã ID `#### \`API-<GRP>-<NN>\``):
   ```markdown
   #### `API-<GRP>-<NN>`
   - **Chức năng:** <Tên chức năng API>
   - **Liên kết Yêu cầu:** [`REQ-<DOMAIN>-<NN>`](../01-business-requirements/<file>.md#req-<domain>-<nn>)
   - **Quyền hạn (Authority):** `<permitAll | isAuthenticated()> (<ACTOR-*>)`
   - **Path:** `<HTTP_METHOD> /api/v1/<resource>`
   - **Request Headers / Params / Body:**
     ```json
     { "field": "value" }
     ```
   - **Xử lý hệ thống & Ràng buộc (Invariants):** <Luồng xử lý, lock, idempotency, mã lỗi `400/401/403/404/409/422/429`>
   - **Response Success (`200 OK` / `201 CREATED` / `202 ACCEPTED` / `204 NO CONTENT`):**
     ```json
     { "success": true, "message": "Thành công", "data": {} }
     ```
   ```

## 3. Dòng Ma Trận Truy Vết (`docs/05-architecture-fsm/04.master-traceability-matrix.md`)

```markdown
| `GOAL-xx` $\to$ [`REQ-<DOM>-<NN>`](../01-business-requirements/<file>.md#req-<dom>-<nn>) (`AC-<DOM>-<NN>`) | **<ACTOR-*>** | [`AGG-<NAME>`](../02-domain-model/03.aggregate-roots.md#agg-<name>) | [`TBL-<NAME>`](../03-database-design/01.schema-and-erd.md#tbl-<name>) | [`API-<GRP>-<NN>`](../04-api-and-events/02.endpoints-specification.md#api-<grp>-<nn>) | [`TRN-<NN>`](02.expense-and-group-state-machine.md#trn-<nn>) | [`FE-SCR-<NN>`](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-<nn>) |
```
