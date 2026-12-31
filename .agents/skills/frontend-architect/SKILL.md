---
name: frontend-architect
description: >-
  LocketPay React Native + TypeScript mobile architecture, FE-SCR-01..08 and FE-SCR-12..18 implementation,
  Figma compliance, shared UI, navigation, i18n, API integration, iOS/Android native media,
  OCR, image metadata validation, and frontend documentation. Activate for any mobile UI,
  feature, state, navigation, native bridge, component, design-system, or frontend-doc task.
---

# LocketPay Frontend Architect Skill

Use this skill for LocketPay mobile React Native + TypeScript work. Treat the repository docs and approved Figma file as the source of truth. This skill does not authorize changing product behavior, Figma, API contracts, shared architecture, or dependencies.

## 1. Mandatory context reading

Before making a frontend change:

1. Read the applicable root and nested `AGENTS.md` files.
2. Read [`docs/frontend/README.md`](../../../docs/frontend/README.md), [`docs/frontend/FIGMA.md`](../../../docs/frontend/FIGMA.md), and [`docs/frontend/FE-IMPLEMENTATION-PLAN.md`](../../../docs/frontend/FE-IMPLEMENTATION-PLAN.md).
3. Read the assigned mobile feature spec in full: `docs/frontend/FE-SCR-01.md` … `FE-SCR-08.md` or `FE-SCR-12.md` … `FE-SCR-18.md`. FE-SCR-09..11 are Admin Web catalog entries, not React Native features; consult their canonical screen-catalog sections and approved Admin Web specifications.
4. Read [`DESIGN-SYSTEM.md`](../../../docs/frontend/DESIGN-SYSTEM.md), [`ARCHITECTURE.md`](../../../docs/frontend/ARCHITECTURE.md), [`NAVIGATION-FLOW.md`](../../../docs/frontend/NAVIGATION-FLOW.md), [`UI-CONSISTENCY-RULES.md`](../../../docs/frontend/UI-CONSISTENCY-RULES.md), and [`I18N-SPECIFICATION.md`](../../../docs/frontend/I18N-SPECIFICATION.md).
5. Read [`COMPONENT-INVENTORY.md`](../../../docs/frontend/COMPONENT-INVENTORY.md) when UI components are involved. Treat it as a responsibility registry, not proof that source components exist.
6. Read linked business requirements, API endpoint/convention docs, FSM transitions, frontend architecture/QA docs, and related event contracts.
7. Inspect the exact Figma frames/prototype edges and current source/components/dependencies before coding. Do not assume source described in docs exists or that another framework's patterns apply to React Native.

If a required Figma file, source path, dependency, component, API detail, route, or state is unavailable, say exactly what is missing and what decision is needed. Do not invent the replacement. Continue independent work that does not depend on the missing information.

## 2. Repository and scope rules

- Mobile target is React Native + TypeScript with feature-first modules and native Swift iOS Share Extension / Kotlin Android `ACTION_SEND` boundaries.
- Read Figma file/page locators from `docs/frontend/FIGMA.md`; verify actual nodes and flow edges before claiming design mapping. Never fabricate a frame or mark an uninspected node verified.
- `admin-web/` is a separate React web application. Do not import admin routes/components into the mobile app.
- Before editing, inspect `git status` and current source files. Do not overwrite another developer's changes. Stay inside the assigned feature scope; coordinate shared files first.
- Do not refactor unrelated code, migrate architecture, add dependencies, or modify package/lock files without explicit task authorization and frontend-lead approval.
- API contracts in `docs/04-api-and-events/` are immutable unless the user explicitly assigns a contract-change task. Never invent endpoints, request/response fields, error codes, or semantics.

### Toolchain and development workflow

- Inspect `package.json`, the lockfile, app configuration, native projects, and declared scripts before selecting commands or packages. Determine Expo versus React Native CLI from the actual project; this documentation does not mandate either runtime.
- Do not migrate a React Native CLI app to Expo or assume Expo Go compatibility. Check native module and extension requirements against Expo Go; if incompatible, follow the existing native build workflow or document the approved development-build requirement.
- Use the package manager and scripts declared by the project. Do not invent install, start, test, or build commands when the manifest is absent. For physical-device testing, use the PC LAN address for a backend running on the PC, never a device-local `localhost` address.
- Use functional React components, hooks, and React Native primitives. Follow the established styling, navigation, state, form, and test libraries after inspection; record a foundation decision instead of selecting competing libraries per feature when the project has no established choice.
- Report typecheck, lint, automated tests, native build, emulator, and physical-device checks separately. Claim only checks actually run.

## 3. Architecture and implementation rules

- Keep shared platform/network/storage/i18n/UI responsibilities in `mobile/src/core/`; keep screen state, validation and use cases in assigned `mobile/src/features/<feature>/` modules. Do not put business rules in shared UI components.
- Screens compose components and feature state. Shared components render typed props/callbacks. Hooks coordinate lifecycle and call feature services/repositories. Repositories use one shared HTTP client; no raw HTTP in screens.
- Keep API DTOs faithful to contract casing and types. Use separate view models for display formatting. Model documented enums explicitly; do not coerce unknown API values into valid business values.
- Keep server data authoritative. Show pending state for mutations, reconcile from API response, cancel/ignore stale reads, and do not infer that cancelling a client request cancels server work.
- Use typed, field-level validation from the feature spec. Do not add stricter business rules or undocumented input limits. Map API errors centrally and localize by documented error code; never show untrusted raw server text.
- Use secure Keychain/Keystore-backed storage for access/refresh tokens; never place secrets in AsyncStorage, route params, logs, analytics, or crash metadata.
- Serialize simultaneous `401`s into one `POST /api/v1/auth/refresh`; server has no grace window. Store rotated tokens securely, then replay pending requests.
- Create one UUID v4 `Idempotency-Key` per OCR/manual create action and retain it for retries of that same action and payload.
- Expense mutation `version` and delete `If-Match: "<version>"` follow the API contract. On `409 EXPENSE_VERSION_CONFLICT`, reload authoritative detail. Group A → Group B requires unshare to PRIVATE first.

## 4. UI and Figma compliance

- Figma is the visual and prototype-flow source of truth. Match frame layout, hierarchy, color, typography, spacing, dimensions, variants, icons, states and interactions exactly.
- Apply `DESIGN-SYSTEM.md`, `UI-CONSISTENCY-RULES.md`, and `COMPONENT-INVENTORY.md`. Reuse an equivalent existing shared component. Create one shared responsibility only if source inspection confirms none exists and the frontend lead approves it.
- Preserve intentional Figma differences and document their frame/variant. Do not force identical dimensions where context differs in Figma, and do not create an unreferenced alternative visual style.
- Use translation keys for every user-visible string including accessibility labels, hints, validation, loading, empty, success and error copy.
- Implement every specified state and interaction. Do not omit loading/empty/error/success states or create extra actions/states not supported by requirements or Figma.
- If Figma access or a state is missing/conflicting, do not approximate. Record the frame/edge and ask for the design decision before implementing dependent UI.

## 5. Image intake, metadata, OCR and upload

- On-device OCR extracts text; backend APIs remain responsible for authorization, upload contract, OCR job orchestration and authoritative expense state.
- Validate processed image as WebP, longest edge <=1600 px and size <2 MB. Keep `rawOcrText` <=16,384 UTF-8 bytes without invalid byte truncation.
- FE-SCR-02 must pre-validate image label metadata against exactly `food`, `bill`, `receipt` before OCR branching, upload, or expense creation. Do not assume EXIF, XMP, custom keys, or a metadata sidecar; the actual metadata schema is unresolved until confirmed.
- Keep metadata allowlist validation distinct from the existing no-text on-device image-labeling branch (`confidence >=0.70` suggests one of six expense categories). A model suggestion is not metadata validation and does not auto-confirm an expense.
- Treat client metadata validation as pre-validation only. Backend must independently validate; current API docs do not say how metadata is conveyed or what error is returned. Do not add API fields or claim server enforcement exists. Fail closed for missing/unreadable/invalid/unsupported metadata pending leader confirmation; multiple-label and normalization policy are unresolved.
- Preserve native source provenance through compression; revalidate if source changes. Do not assume WebP conversion preserves metadata.
- Validate iOS App Group/cold-warm handoff and Share Extension RAM <120 MB, Android `ACTION_SEND`, and WebP/OCR behavior on supported devices. Supported OS minimums: iOS 15 and Android API 26.

## 6. Auth, OCR polling, and lifecycle

- FE-SCR-03 uses API-EXP-03 polling backoff 2s → 3s → 5s for max 45s and listens for silent FCM OCR wakeups. FCM is not the sole completion path. Stop timers/listeners on unmount and resume/refetch on foreground.
- Treat FCM payload as a generic wake-up; never expect amount, merchant, receipt URL or other financial PII in push data.
- Revoke/reset session and clear private feature caches after logout, account deletion, auth failure, or membership loss. Backend authorization is authoritative; route guards are not security boundaries.

## 7. I18N and accessibility

- Support exactly `vi` and `en`; use shared locale detection, persistence, runtime switching and formatting rules. Keep both resource sets synchronized. Do not add application literals.
- VND display follows shared format (tabular digits, `55.000 ₫`); analytics month/API semantics use `Asia/Ho_Chi_Minh`.
- Support VoiceOver/TalkBack, >=4.5:1 normal text contrast, minimum 44x44pt iOS / 48x48dp Android touch targets, and 200% text scaling. Respect screen reader focus and announce async state changes.

## 8. Multi-developer collaboration

- Every task has an explicit feature/file scope. Do not modify another feature's files or shared files without coordination.
- Shared components, navigation, tokens, i18n resources, API transport and architecture are frontend-lead-owned. Propose changes with impact and references before editing.
- Report feature dependencies and cross-feature conflicts before implementation. Never overwrite concurrent work or resolve conflicting specs silently.
- Keep docs and implementation synchronized only for approved decisions. Business/API/FSM changes update canonical docs and traceability as required by `doc-framework-architect`; `docs/frontend/` is detailed handoff, not a new ID registry.
- Use the repository's agreed Git branch/PR process; do not invent branch policy if it is not documented.

## 9. Completion checklist for implementation tasks

Before reporting a coding task complete:

- Requirements and scope are implemented against the feature spec and exact Figma references.
- Navigation and back/overlay behavior match documented User Flow.
- Existing shared components are reused; approved new shared components are registered in inventory.
- Design tokens, button/input/layout consistency, and intentional variants are correct.
- All user-facing strings and accessibility copy exist in Vietnamese and English.
- Loading, empty, success, error, validation, permission and listed edge states are covered.
- Metadata validation (when applicable) and image/OCR limits follow the approved source schema; backend validation is not substituted by client validation.
- TypeScript checks and relevant tests pass; native/device checks run when the changed capability requires them. Do not claim a check passed unless it was run.
- No unrelated files, API contracts, backend behavior, or dependencies changed.
- Documentation is synchronized for approved implementation decisions; unresolved items are listed with required owner/decision.
