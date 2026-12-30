# FE-SCR-02: Receipt capture and Share Sheet

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

Receive receipt image from camera, image selection, or native platform sharing; preprocess locally, run on-device OCR, upload the image using an authorized presigned POST, then create the OCR expense request.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: Receipt capture and Share Sheet.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: camera preview/intake, image selection or external share entry, and processing/upload progress. Confirm whether preview/crop/permission screens exist in Figma.

## 4. User flow

Authenticated user opens capture or shares image from another app → receive file via iOS Share Extension/Android ACTION_SEND → validate supported type → normalize/compress to WebP <=1600 px and <2 MB → on-device OCR text capped to 16,384 UTF-8 bytes → request presigned POST → upload directly to S3 → submit OCR expense with stable Idempotency-Key → hand off expense id to review (FE-SCR-03).

## 5. UI requirements

Capture/select affordance, preview where present in Figma, processing progress, upload/submit progress, retry/cancel affordances only where verified; permission denied, unsupported/oversized image, compression/OCR failure, network/upload failure, and accepted/success states. Preserve original design after Figma access.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

Client-side OCR is text extraction and does not replace backend OCR orchestration. API-OCR-01 authorizes upload; upload goes directly to S3; API-OCR-02 creates asynchronous job and returns 202. Keep one Idempotency-Key across retries of the same create action. Never claim upload success before S3 and submit steps complete.

## 7. API requirements

API-OCR-01 `POST /api/v1/media/presigned-upload`; direct S3 Presigned POST per returned policy; API-OCR-02 `POST /api/v1/expenses/ocr` with Idempotency-Key. Contract fields/policy form details are defined in endpoint spec; do not invent.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

Capture entry from authenticated app and external OS share handoff → processing → FE-SCR-03 for accepted expense. Cancellation/error returns to the relevant verified prior surface.

## 9. Shared components

Camera/share intake adapter, permission prompt, image preview (if in Figma), progress indicator, inline error/retry, image processing service, native handoff bridge; reusable upload state UI.

## 10. Acceptance criteria

Supported source routes reach same processing flow; output is WebP, <=1600 px edge and <2 MB; extracted text <=16,384 UTF-8 bytes; API upload contract is used unchanged; retries reuse Idempotency-Key; accepted OCR request passes expense id to review; lifecycle interruption does not silently duplicate expense.

## 11. Test scenarios

Scenario coverage: camera and picker success/denial; iOS cold/warm share, App Group file handoff and <120 MB extension RAM; Android ACTION_SEND; huge/unsupported/corrupt image; WebP dimensions/bytes; non-ASCII OCR byte truncation; S3/API network interruptions and idempotent retry; app background/foreground. Validate on real devices.

## 12. Dependencies and implementation order

Order 3 after session primitives; high-risk native POCs should start at project kickoff. Requires iOS Swift Share Extension/App Group/deep link, Android Kotlin ACTION_SEND, platform OCR and WebP capability, API-OCR-01/02, and FE-SCR-03.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.


## Xử lý khi gián đoạn

Gửi nguyên form ký và file WebP. Khi rớt mạng sau bước tạo, dùng lại khóa và nội dung, không tự upload lại hoặc đổi key. Backend chốt phiên bản độc lập.

OCR và nhập tay có khóa tạo khác nhau. Khi OCR cần ảnh, backend xác minh quyền lại sau lượt văn bản, ứng dụng tiếp tục theo dõi cùng expenseId, không gửi thêm lệnh tạo.
