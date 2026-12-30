# FE-SCR-03 — One-Tap OCR Review / Manual Expense

> Screen scope from project requirements. Exact Figma frames and visual states remain unverified; no API contract changes.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name
`FE-SCR-03` — Xác nhận OCR 1 Chạm / Nhập Tay.

## 2. Feature overview
Observe OCR jobs, show receipt and extracted fields, allow user correction/confirmation, retry eligible failures, and create manual expense (cash or optional food/object image) without OCR.

## 3. Business purpose
Put the user in control of OCR results and support an expense even when OCR fails or the image has no receipt text.

## 4. Scope
API-EXP-03 detail/poll, API-EXP-04 owner image URL, API-OCR-03 confirmation, API-OCR-04 manual retry, API-EXP-01 manual create; form validation; FCM wake-up plus bounded polling; on-device image-labeling category suggestion from FE-SCR-02 manual image branch.

## 5. Out of scope
OCR model execution, server sweeper retry control, direct expense sharing/feed, group management, and changing the six allowed category codes.

## 6. Preconditions
Signed-in owner; expense ID for OCR review; for manual create no expense ID required. If displaying an image, owner must have image and API-EXP-04 must authorize it. FE-SCR-02 metadata gate already passed for images entering from capture; do not pretend that replaces backend validation.

## 7. Entry points
FE-SCR-02 accepted OCR job (with `expenseId`) or no-text manual-entry handoff; a direct route/deep link is not documented. History may link into detail only if Figma confirms.

## 8. User flow
OCR: accepted job → load detail/image → listen for OCR FCM and poll at 2s, 3s, 5s schedule up to 45s → `OCR_REVIEW_REQUIRED`: edit permitted fields → confirm with current `version` → `CONFIRMED`. `OCR_FAILED`: show remaining user retries; user retries up to 2 times or manually enters/confirm. Manual: show form, optionally image and category suggestion → validate → API-EXP-01 → confirmed expense.

## 9. Screen structure
Documented scope includes OCR pending/result/review/failure and manual entry. Project screen catalog calls this one feature, not a verified frame count. Exact tabs, forms, image placement, and transitions are unresolved pending Figma.

## 10. UI component breakdown
Shared `AppScreen`, `Button`, `TextField`, `StatusBadge`, `VndAmount`, `CategoryLabel`, `ReceiptImage`, `Dialog` and common state components. Feature-owned `ExpenseEditor`, OCR result form, manual form, retry action, polling controller. Reuse six category controls; no new category.

## 11. Component behavior
OCR fields initialize from API data and remain editable only in allowed state. Image URL is temporary and can expire; reload through API-EXP-04 when needed. Polling listener/timer stops on terminal status/unmount and resumes/refetches on foreground. Form does not mark saved until API response. Conflict handling reloads authoritative expense.

## 12. User interactions
Review/correct -> API-OCR-03 with `version`; success enters confirmed state. Retry -> API-OCR-04 only if status `OCR_FAILED` and `manualRetryCount < 2`; update pending state from response. Manual save -> API-EXP-01 once per action with stable Idempotency-Key; retry same payload with same key. Cancel/back behavior follows Figma; no create request occurs before explicit save/confirm.

## 13. Input fields and validation rules
Manual/confirmation fields follow endpoint schema: `amount` positive and <=100,000,000,000; `currency` exactly VND; category one of six values; `occurredAt` required; merchant/note follow API nullable/length rules. Exact max lengths for merchant/note must be taken from endpoint doc, not UI guess. OCR text is not user-editable unless Figma/API explicitly provides a field. Image is optional only for manual route.

## 14. Business rules
AI result never auto-confirms. OCR states are `OCR_PENDING`, `OCR_REVIEW_REQUIRED`, `OCR_FAILED`, `CONFIRMED`; user retry count max 2, separate from sweeper retries. Confirm/edit uses optimistic `version`. Manual expense creates `CONFIRMED`, `PRIVATE`, `imageKey` optional, no raw OCR JSON and no OCR quota. New expense is never auto-shared.

## 15. Data requirements
OCR expense detail, version, OCR status, `manualRetryCount`, allowed expense values, and optional signed image URL. FCM contains generic data only; fetch authoritative detail via API. Keep cursors/timers/listeners transient. Do not log OCR text, receipt images or private financial data.

## 16. API integration requirements
API-EXP-03 `GET /api/v1/expenses/{id}`; API-EXP-04 `GET .../{id}/image-url`; API-OCR-03 `POST .../{id}/confirm`; API-OCR-04 `POST .../{id}/retry`; API-EXP-01 `POST /api/v1/expenses/manual` with Idempotency-Key. Exact bodies/errors in endpoint spec; send `version` on confirm/edit and do not invent fields.

## 17. Loading state
Initial detail/image loading, OCR pending progress, polling refresh, retry submit and save each show accessible busy state. Poll interval is 2s→3s→5s, total max 45s. Stop on terminal status; timeout leaves a truthful pending/waiting state and allows later refresh, not a fabricated failure.

## 18. Empty state
Manual form is intentionally blank/defaulted only where API/Figma specify. OCR detail missing/deleted returns not-found state, not a generic empty list. No OCR result state remains pending per status.

## 19. Success state
OCR review confirmation/manual save reflects API returned expense state. If response is 201 for manual create, mark confirmed. Navigation destination after success is not stated in accessible Figma; do not assume feed/history.

## 20. Error state
Map `409 EXPENSE_VERSION_CONFLICT` to reload current detail and require user review; OCR retry limit disables retry and offers documented manual route; `404 EXPENSE_IMAGE_NOT_FOUND` hides image and retains expense editing; network/5xx allows safe retry; auth expiry uses shared refresh/guest route. Translate error codes; never show raw server text.

## 21. Permission requirements
No new OS permission beyond FE-SCR-02 camera/photo intake. Notification permission is handled by shared FCM setup; polling remains sufficient fallback. No special permission to review expense.

## 22. Navigation behavior
FE-SCR-02 passes `expenseId` for OCR or opens manual entry with optional image/category suggestion. Success, cancel, retry exhaustion, and back destinations must match Figma; no implicit screen-to-feed transition.

## 23. Internationalization requirements
All form labels, status names, retry counts, errors, empty/loading/success feedback and accessibility text use vi/en keys. Categories map fixed codes to locale resources.

## 24. Accessibility requirements
Label OCR statuses and amount/date/category values; announce status changes without announcing every poll. Preserve focus after validation/conflict. Meet 44x44pt/48x48dp, >=4.5:1 and 200% text requirements; image has meaningful accessible description or is marked decorative by approved design.

## 25. Edge cases
FCM missing/duplicated/out of order; app background/network loss; 45s deadline; OCR transitions while screen inactive; retry count 0/1/2; expired presigned image URL; image missing/manual image null; stale version; API create accepted but response lost; malformed/overlong Unicode values; invalid date/category/amount; metadata image validation already handled at FE-SCR-02.

## 26. Acceptance criteria
No OCR auto-confirm; state display comes from API; bounded poll and FCM recover without duplicate updates; retry never exceeds 2 user attempts; validation matches API; create action uses stable idempotency key; conflict reloads authoritative record; manual no-text flow accepts optional image and suggestion without automatically setting unsupported category; all states translated/accessibility compliant.

## 27. Dependencies on other features
FE-SCR-02 capture/media/OCR; FE-SCR-01 authenticated API session. FE-SCR-04 history may consume resulting confirmed expense, but post-success navigation awaits Figma.

## 28. Implementation notes
Keep polling as a lifecycle-aware hook/service, not a screen interval without cleanup. FCM payload is a wake-up hint only. Preserve idempotency key through uncertain network outcomes. Reuse the metadata validation result from FE-SCR-02 only as client UX context; backend still validates independently when that contract is defined.

## 29. Unresolved questions
Exact screen/frame/field structure; manual form required/optional merchant/note semantics and max lengths; low-confidence category fallback; success/back navigation; exact FCM event payload/foreground behavior; Figma missing states. Confirm schema details in the API document before UI implementation.

## Liên kết tài chính cá nhân

Chỉ hóa đơn đã xác nhận mới được tính vào ngân sách.

## Xử lý khi gián đoạn

Sau 45 giây chỉ ngừng polling, vẫn hiển thị “Đang xử lý”, cho rời màn hình. Khi quay lại hoặc nhận push, tải lại API-EXP-03. Chỉ cho retry khi backend trả OCR_FAILED và còn lượt. Không tự chuyển trạng thái hoặc tạo lại hóa đơn.

OCR và nhập tay có khóa tạo khác nhau. Khi OCR cần ảnh, backend xác minh quyền lại sau lượt văn bản, ứng dụng tiếp tục theo dõi cùng expenseId, không gửi thêm lệnh tạo.
