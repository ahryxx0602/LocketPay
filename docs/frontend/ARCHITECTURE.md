# LocketPay Mobile Frontend Architecture Standard

## Scope

This standard covers the React Native + TypeScript mobile app and its native iOS/Android integration. `admin-web/` is a separate React web application and is outside FE-SCR-01..08, FE-SCR-12..18. Do not assume source code or dependencies exist: the repository snapshot reviewed for this standard contains docs but no `mobile/` app source, manifests, or native projects.

## Required structure

Follow the project frontend skill:

```text
mobile/
  src/
    core/
      network/      # shared API transport, envelope/error mapping, refresh serialization
      storage/      # secure token storage abstraction
      media/        # image intake, validation and WebP processing boundary
      ocr/          # on-device OCR boundary and text byte limit
      navigation/   # typed route definitions and shared guards
      i18n/         # locale setup, resources and formatting
      ui/           # shared primitives from COMPONENT-INVENTORY.md
    features/
      auth/
      capture/
      expense/
      group_feed/
      analytics/
  ios/ShareExtension/       # Swift extension and app handoff
  android/app/src/main/     # Kotlin ACTION_SEND integration
```

Feature folders own feature screens, feature-specific state, validation, and API adapters. Shared code belongs in `core` only when it is genuinely reused and approved. Keep native code behind typed interfaces; do not spread platform checks across feature screens.

Exact filenames, Expo versus React Native CLI, state-management/navigation libraries, dependency versions, test tooling, and API client library are not established because app source/package manifests are absent. The frontend lead must choose and record those foundation decisions once before parallel feature implementation. Feature contributors must not independently select competing libraries. Do not claim Expo Go support until native module and extension requirements have been checked against the actual app configuration.

## Dependency direction and ownership

- Feature UI depends on feature application/state logic and typed domain models; feature logic uses shared network/storage/media/i18n abstractions.
- Shared `core` must not import feature implementations. Features must not call one another's internal modules; expose a typed route or shared contract when a cross-feature transition is required.
- Native modules own OS-specific acquisition/permissions/handoff. They return a typed result to React Native and do not perform business API orchestration.
- API transport types preserve exact API field casing and semantics. UI view models may format values but may not alter request/response contracts.

## State, API, and hook conventions

- Keep server-owned state (expenses, groups, feed, profile, analytics) sourced from the API. Do not silently treat a local optimistic change as confirmed server state; reflect pending state and reconcile from the API response.
- Keep ephemeral presentation state (open sheet, current input, local selector state) close to its feature/screen. Put state in a shared store only when multiple routes genuinely need it and the frontend lead approves the ownership.
- Use feature-owned repository/datasource functions over the shared HTTP client. Screens/components must not call raw HTTP directly. Repositories map API envelopes/errors without changing API contracts.
- Create reusable hooks for lifecycle-bound operations (pagination, cancellable reads, OCR polling, auth/session state) only where the same behavior needs a stable interface. Hooks must clean up listeners/timers and prevent stale responses from replacing current state.
- Do not choose a state/cache/query library independently per feature. The foundation owner selects and records one approach after inspecting the actual app manifest/source.

## Screens, forms, TypeScript models, and errors

- A screen composes shared UI and feature-owned components, starts feature actions, and renders state. It must not contain raw HTTP calls, native file plumbing, token logic, metadata parsing, or duplicated business rules.
- Shared components render props/callbacks and accessibility semantics; they do not own feature API requests. Hooks coordinate feature lifecycle/state and delegate to repositories or platform adapters.
- Feature services/use-cases coordinate domain operations (for example capture pipeline or group leave). Utilities are pure formatting/normalization helpers with no hidden API or navigation side effects.
- Keep transport DTOs aligned 1:1 with API docs. Add separate view models for display formatting only. Model finite API enums as explicit TypeScript unions; do not coerce unknown server values into a valid business state.
- Forms use controlled/typed values and a single source for field validation. Validate only documented rules client-side; backend remains authoritative. Do not select a form/schema library until the actual project manifest is inspected.
- Normalize API errors centrally by HTTP status + documented error code, then let feature UI map to translated messages/actions. Network, validation, auth, conflict and not-found conditions remain distinguishable. Never show untrusted raw server text.
- Avoid logging access/refresh tokens, auth/link tokens, FCM tokens, raw OCR text, metadata contents, receipt image data, invite codes, or private expense values. Debug logs should use safe operation IDs and non-sensitive status codes only; redact URLs that contain signed query values.

## Authentication, storage, media, and i18n ownership

- Auth/session service owns token restore, one-flight refresh, logout cleanup and auth gate. Feature screens never read or write tokens directly.
- Preferences storage owns non-sensitive settings (including explicit locale choice); secure storage owns session tokens. Never persist private expense data as an accidental side effect of navigation state.
- `core/media` owns source handles, permission/error mapping, dimensions/bytes and WebP output. `core/media/metadata` (or equivalent approved adapter) reads the leader-required metadata format once that schema is confirmed and compares canonical label values. It is separate from `core/ocr` text extraction and separate from image-labeling model suggestions.
- `core/ocr` owns supported on-device text extraction and UTF-8 byte-safe output. The documented no-text image-labeling model adapter suggests a category at confidence >=0.70; it does not validate metadata labels or create an expense.
- `core/i18n` owns locale detection, stored preference, resource loading, runtime language switch, and date/number/currency formatters. Feature modules own namespaced translation resources.

## API and state rules

- Preserve every API method, path, request/response field, casing, envelope, header, error, auth rule, and semantic in `docs/04-api-and-events/`.
- Attach bearer auth as specified. Store access/refresh tokens only using Keychain/Keystore-backed secure storage, never AsyncStorage or unprotected preferences.
- Serialize concurrent `401` refreshes into exactly one `POST /api/v1/auth/refresh`, store rotated tokens, then replay pending requests; there is no server grace window.
- Use one UUID v4 `Idempotency-Key` per OCR/manual create action and retain it across retries of that same action.
- OCR capture flow: WebP, max edge 1600 px, under 2 MB; on-device OCR text <=16,384 UTF-8 bytes; API-OCR-01 presigned policy; direct S3 upload; API-OCR-02 create. Backend remains responsible for asynchronous OCR orchestration and authoritative state.
- Image metadata pre-validation: before branching into OCR/manual image flow or upload, read the leader-required label metadata and allow only canonical `food`, `bill`, or `receipt`. Treat metadata validation as a client UX gate, not a security boundary; backend must independently enforce the rule. Current API contracts do not define metadata format, transport, persistence, or rejection response, so do not add request fields or claim server enforcement is implemented until backend/product resolves that contract.
- OCR status observation: poll API-EXP-03 at 2s → 3s → 5s, total max 45s, and listen for OCR FCM wakeups; FCM is not the only completion mechanism.
- Send mutation `version` and `If-Match: "<version>"` for API-EXP-07 delete. Handle `409 EXPENSE_VERSION_CONFLICT` by refetching current detail. Share changes are PRIVATE ↔ GROUP; GROUP A → GROUP B requires unshare first.
- Cancel obsolete reads and avoid stale responses overwriting newer screen state. Client cancellation does not prove a POST was not processed; rely on idempotency for create operations.

## Naming and TypeScript conventions

- Components and types: PascalCase; hooks and functions: camelCase; constants: UPPER_SNAKE_CASE only for true constants; files follow one project-wide convention chosen at foundation setup.
- Screen components end in `Screen`; reusable UI names use the canonical inventory. Feature module names use the directory IDs in the structure above.
- Route params and API DTOs must be typed; avoid `any`, untyped navigation payloads, and duplicated API DTO definitions.
- Use explicit status/visibility/category unions derived from documented enums; do not create client-only business statuses.
- All user-facing text uses i18n keys; accessibility labels and errors are translated too.

## Native and quality gates

- iOS minimum 15; Android minimum API 26.
- iOS Share Extension: validate App Group handoff, cold/warm launch, large image behavior and RAM below 120 MB. Android supports documented `ACTION_SEND` image intake.
- Validate WebP and OCR limits, FCM lifecycle behavior, secure storage, accessibility and network recovery against FE-QA-01..05 and FE-QA-09..11.
- VoiceOver/TalkBack, 44x44pt/48x48dp targets, >=4.5:1 text contrast and 200% text scale apply across mobile screens.
- Do not add, upgrade, or replace dependencies without frontend lead approval because the project has no source manifest in this repository snapshot.

## Feature consistency review

Confirmed consistency: all feature specs preserve fixed API contracts, use the documented six categories/five reactions and share the common state/accessibility baseline. The following are unresolved and must not be silently decided:

1. Tier 2 consent appears in FE-SCR-01 and FE-SCR-08. The existing screen catalog specifies a consent modal on FE-SCR-01 and a persistent setting on FE-SCR-08. Treat these as two entry points to the same `acceptTier2Consent` value and API-IAM-07 behavior, not separate consent states. Exact presentation/timing must still be checked in Figma.
2. Feature specs describe conceptual screen groups, not verified frame counts. Exact screen/overlay inventory and transition destinations require Figma access.
3. The FE-SCR-05 -> expense detail destination and FE-SCR-02 -> post-submit destination are described as conditional in feature docs. Confirm actual prototype links.
4. Image metadata validation is required by the latest task/leader instruction, but no repository source defines metadata carrier/schema, producer, normalization, multiple-label handling, or backend transport/validation. FE-SCR-02 blocks implementation of the end-to-end validation contract until these are confirmed. Mobile must fail closed for missing/unreadable/invalid/unsupported label data until a product decision says otherwise.
5. The plan lists FE-SCR-06 before capture due to group dependencies. FE-SCR-02 can proceed independently after shared auth/platform foundation; this is sequencing, not a business-flow requirement.

## Tài chính cá nhân

Dùng bốn feature financial-profile, savings-goals, budgets và ai-insights. Không lưu snapshot tài chính vào AsyncStorage. Hủy request và xóa cache khi đổi phiên. Xem [đặc tả Mobile](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-12).

## Ngân sách và báo cáo theo tháng

Ghép dữ liệu theo tháng và chủ. Khi đổi tháng loại phản hồi cũ. Java quyết định trần hiệu lực. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
