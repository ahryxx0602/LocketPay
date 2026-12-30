# FE-SCR-02 — Capture Receipt / Food Image and Share Sheet

> Status: contract-grounded specification; Figma frames are not inspected because the connector is unavailable. Metadata allowlist requirement is from the latest leader task; metadata format/server contract remains unresolved. Do not implement an assumed metadata format or change API contracts.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name

`FE-SCR-02` — Chụp Bill / Món Ăn & Share Sheet.

## 2. Feature overview

Receive a camera/library/native-shared image, pre-validate its required label metadata, process it on device, then route receipt-like text to OCR or no-text food/object images to manual expense entry with an on-device category suggestion.

## 3. Business purpose

Allow low-friction capture from camera, photo picker, and banking-app Share Sheet while ensuring only supported image labels continue and preserving the existing OCR/manual distinction.

## 4. Scope

- Camera preview/capture, image selection and iOS Share Extension / Android `ACTION_SEND` image intake.
- Metadata allowlist pre-validation (`food`, `bill`, `receipt`) before OCR, upload, or manual-entry handoff.
- WebP processing (edge <=1600 px, size <2 MB), on-device text OCR (UTF-8 <=16,384 bytes), and documented image-labeling branch when OCR finds no text (confidence >=0.70 suggests a category).
- OCR branch: presigned upload, S3 POST, create OCR job. No-text branch: presigned upload and manual expense route with optional image and category suggestion.

## 5. Out of scope

- Server OCR execution, confirming an expense, editing expense fields, feed sharing, or analytics.
- Treating metadata label as the six-value expense `category`, or treating metadata validation as the on-device image-labeling model output.
- Defining new metadata fields, API endpoints, S3 metadata contract, or backend response codes.

## 6. Preconditions

- Authenticated and active user for API upload/create; network available for backend/S3 steps.
- Supported local image reference is readable by the native intake pipeline.
- App supports iOS 15+ and Android API 26+; native bridge POCs pass before release.
- Label metadata is readable and yields an allowed canonical value. Until metadata format/policy is approved, fail closed for missing or unreadable labels as a provisional safety behavior.

## 7. Entry points

- In-app camera/capture or photo selection (exact affordances depend on Figma).
- iOS Share Extension App Group/deep link `locketpay://share-receipt` and Android `ACTION_SEND` with `image/*`.
- Signed-out share behavior and queued-file retention are unresolved; never drop/share data silently.

## 8. User flow

1. User captures/selects/shares one image.
2. Native intake obtains a stable readable source reference.
3. Read label metadata from the approved carrier; normalize only under the approved schema; compare to `food | bill | receipt`.
4. If absent/empty/invalid/unreadable/unsupported, stop before upload and show a translated blocked-image reason. Multi-label handling is unresolved; do not choose a matching-label rule.
5. If allowed, run on-device text OCR. If receipt text exists, normalize image to WebP, request upload policy, upload to S3, submit OCR request, then open FE-SCR-03 with `expenseId`.
6. If no OCR text, run documented on-device image labeling. At confidence >=0.70, prefill a supported category suggestion; upload image and open FE-SCR-03 manual-entry path. User reviews/enters expense fields and saves via API-EXP-01. No OCR job is created in this branch.

## 9. Screen structure

Project catalog calls this `Chụp Bill / Món Ăn & Share Sheet`. Known states: camera/image intake, image processing, upload/submission, blocked/error feedback, and transition to review/manual entry. Exact frame names, preview/crop screen, overlays, and prototype edges are not available. Do not claim a Figma frame inventory until inspected.

## 10. UI component breakdown

Use the shared `AppScreen`, `Button`, `InlineNotice`/`ErrorState`, `LoadingState`, and `ReceiptImage` responsibilities in [COMPONENT-INVENTORY.md](COMPONENT-INVENTORY.md). Feature-owned UI: camera/share intake, image preview only if Figma contains it, permission explanation, metadata rejection notice, and processing status. Exact visual components/props come from Figma.

## 11. Component behavior

- Intake control invokes native source and reports cancel, permission denial, invalid result, or a stable image reference distinctly.
- Metadata validator is a media-domain service, not UI-only logic; returns pass/reject plus a non-sensitive reason code. Do not log raw metadata or image content.
- Image preview (if present) reflects the same source that passed validation; replacement selection reruns validation.
- Processing indicator is not dismissible in a way that loses a pending server operation; any cancel behavior must follow Figma and preserve idempotency semantics.

## 12. User interactions

| Interaction | Required data/validation | Success | Failure/repeat |
|---|---|---|---|
| Capture/select/share image | readable image reference; metadata gate | continue processing | cancel returns to prior surface; invalid metadata blocks before upload |
| Retry local processing/upload | same selected source; fresh policy only when prior one expired/failed | continue same branch | create request retry reuses its Idempotency-Key |
| Continue OCR branch | `imageKey`, text <=16,384 UTF-8 bytes | API-OCR-02 accepted -> FE-SCR-03 | map API error; do not claim created |
| Continue no-text branch | image key and category suggestion if available | FE-SCR-03 manual entry | low confidence does not fabricate category; exact fallback UI is Figma/product decision |

## 13. Input fields and validation rules

- File kind/dimensions/size: normalize to WebP, longest edge <=1600 px, output <2 MB; presigned contract accepts `image/webp`, 1..2,097,152 bytes.
- Metadata label allowlist: exact canonical values `food`, `bill`, `receipt`. Provisional string normalization is trim + locale-independent lowercase before comparison; synonyms/translations are not accepted. This normalization needs leader confirmation against actual metadata schema.
- Missing metadata, missing label, empty string, unreadable/invalid metadata, and unsupported label: fail closed and block upload pending confirmation of exact copy/recovery behavior.
- Multiple labels: unresolved. Do not infer whether any/all labels must be allowed.
- OCR raw text: truncate safely by UTF-8 byte boundary to <=16,384 bytes without producing invalid UTF-8. OCR branch must not send an oversized body.
- On-device image labeling threshold `>=0.70` is for category suggestion only, not the metadata allowlist. Category is one of the six FE-DS-03 categories; exact label-to-category mapping is not defined.

## 14. Business rules

- Metadata gate is before OCR branching, upload policy request, S3 upload, and expense creation.
- On-device metadata validation is pre-validation only. Backend must independently validate the label before accepting/processing an image. Current API docs do not specify how metadata reaches backend; no client-only security claim is allowed.
- Existing OCR branch and manual image branch remain distinct. No-text labeling suggests category; it does not auto-confirm or create an expense by itself.
- OCR image upload uses one `Idempotency-Key` per create action and retains it over retries of that same payload.
- The API creates new expenses as `PRIVATE`; this screen must not share them.

## 15. Data requirements

- Local: source URI/handle, MIME/type, dimensions, byte count, metadata extraction result, processing branch, OCR text (bounded), and upload progress. Avoid logging raw OCR/metadata/PII.
- API-OCR-01 returns `uploadUrl`, `fields`, `imageKey`, `expiresAt`; use exact response. The S3 form fields are opaque contract values.
- OCR response supplies `expenseId`, `ocrStatus`, `version`. Manual branch needs `imageKey` and user-entered expense fields in FE-SCR-03.
- Metadata value persistence/storage and binding to backend request are unspecified and must not be invented.

## 16. API integration requirements

- OCR path: API-OCR-01 `POST /api/v1/media/presigned-upload` body `{contentType:"image/webp",contentLength}`; direct S3 Presigned POST; API-OCR-02 `POST /api/v1/expenses/ocr` with `Idempotency-Key`, `{imageKey,rawOcrText}`.
- No-text manual image path: API-OCR-01, direct S3 POST, then API-EXP-01 `POST /api/v1/expenses/manual` with `Idempotency-Key` and documented manual body including optional `imageKey`.
- Do not add metadata to either request. Backend metadata transport/validation requires an approved contract decision before production implementation.
- Policy expires after 5 minutes; request a new policy after expiry. API-OCR-02 responds 202 for new work; replay behavior can be 200. API-EXP-01 responds 201.

## 17. Loading state

Represent source acquisition, metadata read, image processing, policy request, S3 upload, and create request as distinguishable progress steps if Figma supports that. Disable repeated submit while a request is in flight. A local metadata failure is terminal for that selected source, not an endless spinner.

## 18. Empty state

No image selected: show the Figma-defined initial capture/select affordance. Do not show expense-history empty state here. Exact copy and available actions need Figma confirmation.

## 19. Success state

OCR create accepted -> pass returned `expenseId` and open FE-SCR-03. Manual image branch -> open manual entry with image reference and optional category suggestion. Display “uploaded” only after S3 succeeds and “accepted” only after the API response.

## 20. Error state

Distinct translated states for permission denial, source unavailable/unsupported, metadata rejection, image processing failure, policy failure/rate limit, S3 failure/expired policy, API network/server failure, and idempotency conflict. Retry only the failed stage when safe; preserve the original idempotency key for a retry of the same create payload. Error codes/copy must map to the API error catalog; raw server text is not shown.

## 21. Permission requirements

Request camera/photo access only when the user invokes the corresponding feature and follow OS limited/denied states. Share Extension/Android share intent receives OS-provided content; do not ask unrelated permissions. Exact permission prompt timing and copy are Figma/platform decisions. Notification permission is not needed to capture.

## 22. Navigation behavior

External native share and in-app capture enter this flow. A passed metadata gate plus accepted OCR job routes to FE-SCR-03. No-text images route to FE-SCR-03 manual-entry state. Failed validation remains in intake. Back/cancel, signed-out share, and process-death restoration are unresolved until Figma/native flow is inspected.

## 23. Internationalization requirements

All labels, permission explanations, progress, metadata rejection messages, and errors use `I18N-SPECIFICATION.md` keys in `vi` and `en`. Metadata values themselves remain canonical technical values and are not translated before allowlist comparison.

## 24. Accessibility requirements

VoiceOver/TalkBack names for capture, picker, preview, progress, and error; 44x44pt/48x48dp touch targets; >=4.5:1 text contrast; 200% text scaling; progress announced without repeatedly interrupting the user. Preserve keyboard/screen-reader focus after an error.

## 25. Edge cases

- iOS Share Extension cold/warm launch, App Group read failure, large image and RAM <120 MB; Android ACTION_SEND and URI permission lifetime.
- Metadata absent, empty, malformed, unreadable, unsupported, multiple labels, or changed/removed while processing; do not continue on an unvalidated replacement source. Revalidate if source identity/content changes. Whether WebP conversion strips metadata and how to retain validated provenance is a technical decision.
- No text, OCR text only whitespace, OCR text >16,384 UTF-8 bytes, image labeling <0.70, expired S3 policy, app background/termination, duplicate/retried POST, intermittent connectivity, S3 success but API create failure.

## 26. Acceptance criteria

- Only allowed metadata labels pass the client gate; rejection occurs before any upload/API expense create.
- Validation is bound to the exact source image that is subsequently processed; replacement or detected mutation is revalidated.
- Output meets WebP/dimension/size and OCR byte limits; accepted OCR and manual branches call only their documented APIs and preserve idempotency on retry.
- On-device image-labeling confidence >=0.70 only suggests one of six categories in the no-text path; it does not substitute for metadata gate or user confirmation.
- Backend independently enforces metadata validation once approved transport is defined; client gate is never represented as sufficient security.
- iOS extension stays below 120 MB in the prescribed POC and native source handoff works cold/warm.

## 27. Dependencies on other features

Requires FE-SCR-01 session/API foundation and native media adapters. OCR success hands to FE-SCR-03; no-text path hands to FE-SCR-03 manual entry. Does not depend on group management.

## 28. Implementation notes

Keep native file handling, metadata adapter, WebP processor, on-device OCR, image labeling, upload, and expense creation as separate typed responsibilities. Validate original metadata before transforms; do not assume metadata survives WebP conversion. Bind the validation decision to source identity without retaining raw metadata longer than needed. Use cancellation for reads/processes; use idempotency for server creates. Keep metadata transport out until approved API specification is available.

## 29. Unresolved questions

1. What exact metadata format/carrier/key and producer are authoritative? Is it present in the original image, share payload, or app-generated sidecar?
2. Is label comparison trim/case-insensitive; are aliases allowed? How should multiple labels be evaluated?
3. What exact user-facing remediation applies to missing/invalid metadata, and is fail-closed behavior confirmed by the leader?
4. How does backend independently obtain/validate this metadata without changing existing API contract? Which existing API error represents rejection?
5. How does metadata remain bound through WebP compression and native Share Extension transfer?
6. What Figma frames, visual states, and exact transitions apply? Connector is not connected.
7. Does no-text low-confidence image labeling allow manual entry without a suggested category? Existing docs do not specify fallback presentation.


## Xử lý khi gián đoạn

Gửi nguyên form ký và file WebP. Khi rớt mạng sau bước tạo, dùng lại khóa và nội dung, không tự upload lại hoặc đổi key. Backend chốt phiên bản độc lập.

OCR và nhập tay có khóa tạo khác nhau. Khi OCR cần ảnh, backend xác minh quyền lại sau lượt văn bản, ứng dụng tiếp tục theo dõi cùng expenseId, không gửi thêm lệnh tạo.
