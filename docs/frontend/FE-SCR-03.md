# FE-SCR-03: OCR review and manual expense

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

Review asynchronous OCR outcomes, display the receipt, allow user correction/confirmation, retry eligible failures, and create a manual expense without an image.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: OCR review and manual expense.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: OCR processing/result/review, failure/retry/manual correction, receipt image display, and manual expense entry. Confirm exact frames and whether processing is a distinct frame or an in-screen state.

## 4. User flow

From FE-SCR-02 accepted job → get expense detail and image URL → poll every 2s, 3s, then 5s up to 45s while also accepting silent FCM wakeups → OCR_REVIEW_REQUIRED: edit/confirm → CONFIRMED; OCR_FAILED: retry if manualRetryCount < 2, or complete manual fields and confirm; manual entry creates CONFIRMED directly.

## 5. UI requirements

Loading/polling, review result, image loading/error, failed OCR with remaining retry eligibility, manual form, validation, saving, success, conflict, and network retry. Fields/categories/copy must be checked against actual Figma and API schema.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

OCR never auto-confirms. AI result enters OCR_REVIEW_REQUIRED. User confirm/edit sends current version. Manual create has image_key/raw OCR null and is PRIVATE. User manual retry max 2, separate from server sweeper retries. FCM complements polling and is not sole completion mechanism.

## 7. API requirements

API-EXP-03 GET detail/poll; API-EXP-04 GET temporary image URL; API-OCR-03 confirm; API-OCR-04 retry; API-EXP-01 manual create with Idempotency-Key. Exact fields, errors and enums from endpoint docs only.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

FE-SCR-02 → review/result; failure may switch to manual flow; successful confirm/manual create → documented next authenticated destination (likely history/feed entry; destination must be checked in Figma).

## 9. Shared components

Expense editor/form, category selector (six fixed categories), VND amount/date inputs per contract, image viewer, OCR status badge, retry control, polling controller, validation, conflict reload prompt.

## 10. Acceptance criteria

Poll and FCM converge on current expense state; polling stops at terminal state or 45s and can resume when app returns; confirm sends version; stale version reloads detail; retry only appears while under limit and status failed; manual creates once through idempotency; no OCR result is confirmed without user action.

## 11. Test scenarios

Scenario coverage: delayed OCR Tier 1/Tier 2; FCM missed/duplicated; background/network interruption; 45s timeout; OCR_FAILED at retry counts 0/1/2; manual validation and duplicate network retry; image URL expiry; stale version 409; successful confirm/edit/manual create.

## 12. Dependencies and implementation order

Order 4; depends on FE-SCR-02, API-OCR-03/04 and API-EXP-01/03/04, session and native OCR/media. Figma field labels/layout and terminal destinations are unresolved.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.

## Liên kết tài chính cá nhân

Chỉ hóa đơn đã xác nhận mới được tính vào ngân sách.

## Xử lý khi gián đoạn

Sau 45 giây chỉ ngừng polling, vẫn hiển thị “Đang xử lý”, cho rời màn hình. Khi quay lại hoặc nhận push, tải lại API-EXP-03. Chỉ cho retry khi backend trả OCR_FAILED và còn lượt. Không tự chuyển trạng thái hoặc tạo lại hóa đơn.

OCR và nhập tay có khóa tạo khác nhau. Khi OCR cần ảnh, backend xác minh quyền lại sau lượt văn bản, ứng dụng tiếp tục theo dõi cùng expenseId, không gửi thêm lệnh tạo.
