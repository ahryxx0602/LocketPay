# LocketPay Frontend Implementation Plan — FE-SCR-01..18

## 1. Project Overview

This plan covers all 18 frontend feature IDs in the current LocketPay documentation. FE-SCR-01..08 and FE-SCR-12..18 are mobile React Native + TypeScript scope. FE-SCR-09..11 are Admin Web screens in the canonical screen catalog and must remain in the separate React + TypeScript `admin-web/` application; they are not mobile routes or mobile bundle features.

This plan is a dependency and delivery guide. It does not authorize changes to business behavior, API contracts, database rules, Figma, or feature scope. See [FIGMA.md](FIGMA.md) for the shared file reference and feature mapping register.

## 2. Current Repository Baseline

Baseline is based on the repository snapshot inspected for this plan. “Not present” means no source/configuration was found in this checkout; it is not a claim about work outside this repository.

## Shared architecture and UI rules

- Feature-first React Native TypeScript; shared HTTP client with `ApiResponse<T>` handling, cancellation, UUID v4 idempotency keys, and single-flight refresh. Persist access/refresh tokens only in Keychain/Keystore-backed secure storage.
- Keep platform capture/OCR/media adapters behind core interfaces. Camera/library/share intake is mobile-side; on-device OCR extracts text; server APIs still own upload authorization, OCR job orchestration, persistence, and confirmation. Keep Swift Share Extension and Kotlin share intent native where required.
- Follow `FE-DS-01..03`: Emerald `#10B981`, Indigo `#6366F1`, Slate `#64748B`, white/light and dark surfaces as documented, Red `#EF4444`, Amber `#F59E0B`; Inter/SF Pro; tabular VND (`55.000 ₫`); six categories `FOOD`, `GROCERY`, `BILLS`, `TRANSPORT`, `SHOPPING`, `OTHER`; five documented reactions. Exact Figma token values and mappings remain pending.
- Responsive/accessibility validation: use the logical-window classes and device matrix in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md), plus VoiceOver/TalkBack, contrast >= 4.5:1, targets >=44x44pt / 48x48dp, and 200% text scaling; support iOS 15+ and Android API 26+.
- Standard request UI states: initial loading, refresh/loading, empty, recoverable network/server error with retry, success/updated, and permission-denied where applicable. Keep copy and layout aligned to Figma after connector access.

## API and cross-feature dependencies

| Feature | Contract groups | Main dependencies |
>>>>>>> origin/main
|---|---|---|
| React Native mobile source | Not present in snapshot | No `mobile/` directory or app source to inspect; implementation has not been verified |
| Admin Web source | Not present in snapshot | No `admin-web/` project to inspect; FE-SCR-09..11 implementation is unverified |
| `package.json` / lockfile | Not present for frontend | Package manager, dependencies and scripts are unknown |
| Expo configuration / RN CLI setup | Not present | Runtime/build choice is unresolved; do not assume Expo Go compatibility |
| iOS / Android app projects | Not present | Native modules, extensions, permissions and build settings are unverified |
| Navigation and state management | Not present | No library or navigator has been confirmed |
| API client / authentication storage | Not present | No client implementation or Keychain/Keystore adapter has been verified |
| Theme, shared components, assets | Not present as app source | Design/component documents are handoff specifications, not proof of implementation |
| Camera, OCR, image processing/upload | Not present as app source | Native and on-device feasibility needs project setup and device validation |
| Push notifications | Not present as app source | FCM registration and lifecycle behavior are unverified |
| Automated frontend tests | Not present | No frontend test runner or commands could be confirmed |
| Backend/API documentation | Present | Keep contracts in `docs/04-api-and-events/` unchanged |
| Mobile feature specifications | Present for FE-SCR-01..08 and FE-SCR-12..18 | FE-SCR-09..11 have screen-catalog entries but no separate files in `docs/frontend/` |

## 3. Technology Stack

- Mobile: React Native + TypeScript, with native Swift iOS Share Extension and Kotlin Android `ACTION_SEND` integration where the documented requirements need native handoff.
- Admin Web: separate React + TypeScript application. Do not include Admin routes/components in the mobile app.
- Expo versus React Native CLI is not established by the repository. Phase 0 must inspect actual native needs and choose/document the runtime. Do not presume Expo Go supports Share Extension, OCR, push, secure storage, or other required native modules.
- Navigation, state/cache management, forms/schema validation, API transport, chart, icon, secure-storage, and test libraries are foundation decisions. Reuse an established project choice if found; otherwise record one approved choice before parallel feature work.
- API method, path, payload, response, error, auth and state semantics remain those documented in `docs/04-api-and-events/`; this plan does not add or alter contracts.

## 4. Architecture and Project Structure

The following is a responsibility map, not a verified file tree or installed package list:

```text
mobile/
  src/
    core/
      network/       # shared API client, envelope/error mapping, serialized refresh
      storage/       # secure session storage abstraction
      navigation/    # typed routes and shared auth/session guards
      i18n/          # vi/en resources, locale persistence and formatting
      ui/            # approved reusable components and design tokens
      media/         # image intake, validation, WebP processing and metadata gate
      ocr/           # on-device OCR and text-size boundary
    features/
      auth/ capture/ expense/ group_feed/ analytics/
      financial_profile/ goals/ financial_analysis/ budget/ ledger/
  ios/ShareExtension/
  android/app/src/main/

admin-web/           # separate React + TypeScript application; source absent in snapshot
```

Feature screens compose shared UI and feature state. Feature repositories use the shared API client. Native code owns OS-specific permissions and file handoff behind typed interfaces; the backend remains authoritative for access, business rules and persisted state. See [ARCHITECTURE.md](ARCHITECTURE.md), [NAVIGATION-FLOW.md](NAVIGATION-FLOW.md), and [COMPONENT-INVENTORY.md](COMPONENT-INVENTORY.md).

## 5. Design References

- Figma file name, key, URL and task-supplied page locators are recorded in [FIGMA.md](FIGMA.md). The page locators supplied are `0:1` Design System, `3:2` User Flows, and `3:3` Mobile Screens.
- Figma MCP/direct file access was unavailable during this review. No feature frame/node, component variant, prototype edge, screenshot, or Figma-variable binding is independently verified. Existing values in `DESIGN-SYSTEM.md` remain documented project tokens, not a claim that their Figma variable IDs/bindings were inspected. All 18 mapping rows therefore remain `Pending inspection`; Admin Web page placement is also pending.
- Existing project docs confirm primary `#10B981`, group `#6366F1`, private `#64748B`, light/dark surfaces `#FFFFFF` / `#0F172A`, error `#EF4444`, and warning `#F59E0B`. The task supplies additional semantic Figma variable names, type-style labels, spacing (`4, 8, 12, 16, 20, 24, 32`) and radii (`12, 16, 24`); exact Figma alias bindings, missing colors, type metrics and component mappings remain pending. Do not invent them. See [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) and [FIGMA.md](FIGMA.md).
- Task-supplied flow families and feature associations are listed in `FIGMA.md` as inspection hints only. They are not verified prototype transitions.
- Figma-to-feature mapping must remain identical in `FIGMA.md` and this plan. Update both from the same evidence after Figma inspection.

## 6. Implementation Principles

1. Preserve approved business requirements, feature IDs, API IDs/contracts, backend FSM, privacy boundaries and documented user behavior.
2. Follow source precedence for its relevant decisions: (1) approved functional requirements/business rules; (2) latest frontend feature specifications; (3) backend architecture, FSM and API contracts; (4) Figma designs/flows that have actually been verified; (5) older implementation plans. Figma controls visual composition and transitions but does not override business/API behavior. The `docs/en/` business and architecture documents are labeled deprecated; where they conflict with Vietnamese canonical docs, do not implement from deprecated values.
3. Inspect source and dependencies before reusing or creating components. `COMPONENT-INVENTORY.md` lists canonical responsibilities, not existing source components.
4. Use translation keys for every user-facing and accessibility string. Keep Vietnamese and English resource sets aligned.
5. Implement loading, empty, success, error, validation, permission, stale-data and conflict states documented for each feature. Do not invent UI states or navigation edges to fill missing Figma evidence.
6. Keep server-owned data authoritative. Follow documented idempotency, optimistic version, authorization and retry behavior. Client validation does not replace backend validation.
7. Respect accessibility requirements: VoiceOver/TalkBack; touch targets at least 44 pt iOS / 48 dp Android; text contrast at least 4.5:1; 200% text scaling; accessible focus and state announcements.
8. Keep Admin Web isolated from mobile. Shared types are allowed only where platform-neutral and explicitly approved; do not share UI or session caches by default.

## 7. Feature Inventory — FE-SCR-01 to FE-SCR-18

Names below are taken from current `docs/frontend/` specifications or, for FE-SCR-09..11, the canonical screen catalog. Main requirements are summaries; each linked source remains authoritative.

| ID | Feature name | Main requirements / deliverable | API/backend dependencies | Feature dependencies | Specification/status |
|---|---|---|---|---|---|
| FE-SCR-01 | Authentication and Tier 2 Consent | Email/password and Google auth; verification/recovery; one API-backed OCR consent state; secure session and serialized refresh | API-IAM-01..04, 07, 10..13 | Platform/session foundation; prerequisite for authenticated features | [Spec](FE-SCR-01.md) present; Figma pending |
| FE-SCR-02 | Capture Receipt / Food Image and Share Sheet | Camera/image/share intake; metadata gate; WebP and on-device OCR/image labeling; direct S3 upload and OCR submission | API-OCR-01..02; API-EXP-01 no-text manual branch | FE-SCR-01; native/media foundation; hands off to FE-SCR-03 | [Spec](FE-SCR-02.md) present; metadata contract and Figma pending |
| FE-SCR-03 | One-Tap OCR Review / Manual Expense | OCR status, bounded poll/FCM wakeup, edit/confirm, retry, manual expense | API-EXP-01,03,04; API-OCR-03..04 | FE-SCR-01, FE-SCR-02 | [Spec](FE-SCR-03.md) present; Figma pending |
| FE-SCR-04 | Personal Expense History | Owner history, cursor paging, confirmed edits, visibility changes, soft delete and version conflict recovery | API-EXP-02,04..07 | FE-SCR-01, FE-SCR-03; FE-SCR-06 for group choices | [Spec](FE-SCR-04.md) present; Figma pending |
| FE-SCR-05 | Group Feed | Authorized group feed, signed receipt URL from feed DTO, fixed reactions and FCM refresh | API-FEED-01..03 | FE-SCR-01, FE-SCR-04, FE-SCR-06, FE-SCR-08 FCM setup | [Spec](FE-SCR-05.md) present; Figma pending |
| FE-SCR-06 | Group Management and Invite Code | Group create/list/detail/join, invite rotate/copy, leave/kick, membership cache invalidation | API-GRP-01..07 | FE-SCR-01; prerequisite to group feed and group analytics | [Spec](FE-SCR-06.md) present; Figma pending |
| FE-SCR-07 | Expense Analytics | Personal/group monthly totals and six-category breakdown from API | API-EXP-08..09 | FE-SCR-01; FE-SCR-06 for group scope; expense data from FE-SCR-03/04 | [Spec](FE-SCR-07.md) present; chart/Figma pending |
| FE-SCR-08 | Profile and Account Deletion | Profile/consent, device registration, logout and account deletion with session/cache cleanup | API-IAM-05..09 and API-IAM-14 for avatar flow | FE-SCR-01; shared session reset and FCM platform service | [Spec](FE-SCR-08.md) present; Figma pending |
| FE-SCR-09 | Admin — Dashboard AI OCR & Chi Phí | Monthly OCR accuracy/fallback and pseudonymized token/cost metrics | API-ADM-05, 18 | Separate Admin Web auth/shell; independent of mobile navigation | Screen catalog only; no separate feature spec |
| FE-SCR-10 | Admin — Vận Hành Pipeline (`Outbox`, `OCR DLQ`, `Reconciliation`, `Kill-Switch`, `System Health`) | Outbox, OCR DLQ, S3 reconciliation, Tier 2 kill switch, system/notification health | API-ADM-01..04, 09..13, 15..17 | Separate Admin Web auth/shell and operational API services | Screen catalog only; no separate feature spec |
| FE-SCR-11 | Admin — Quản Lý User, Quota & Audit Log | User search/status, quota reset, audit filters/export | API-ADM-06..08, 14, 19 | Separate Admin Web auth/shell and audit/quota services | Screen catalog only; no separate feature spec |
| FE-SCR-12 | Hồ sơ tài chính và dòng thu | Owner financial profile, expected/actual income and fixed expenses; independent financial-AI consent | API-FIN-01..10, 25 | FE-SCR-01 session; base for goals and budgeting | [Spec](FE-SCR-12.md) present; Figma pending |
| FE-SCR-13 | Danh sách mục tiêu | List/filter goals; handle active-goal constraint and owner-only actions | API-FIN-11, 25 | FE-SCR-12; entry may originate from personal analytics | [Spec](FE-SCR-13.md) present; Figma pending |
| FE-SCR-14 | Tạo mục tiêu | Create a goal with target, initial amount, start/due date and documented period preview | API-FIN-12 | FE-SCR-13; FE-SCR-12 profile data as required by contract | [Spec](FE-SCR-14.md) present; Figma pending |
| FE-SCR-15 | Chi tiết và tiến độ | Goal details/progress, edit target, pause/resume/extend/cancel and delete confirmation | API-FIN-13..15, 18 | FE-SCR-13/14; opens FE-SCR-16/17/18 per documented routes | [Spec](FE-SCR-15.md) present; Figma pending |
| FE-SCR-16 | Phân tích chi tiêu | Async financial analysis, monthly comparison, explanation/fallback/expiry states and extension option | API-FIN-22..24 | FE-SCR-12, FE-SCR-15; expense/month data through documented APIs | [Spec](FE-SCR-16.md) present; Figma pending |
| FE-SCR-17 | Ngân sách tháng | Draft/edit/approve monthly category limits; compare actual spending and effective limits; version/conflict handling | API-FIN-19..21, 25; API-EXP-08 | FE-SCR-12, FE-SCR-15/16 and expense data | [Spec](FE-SCR-17.md) present; Figma pending |
| FE-SCR-18 | Sổ tích lũy | Owner ledger of actual contributions/withdrawals; authoritative balance and goal progress refresh | API-FIN-16..17 | FE-SCR-15; refresh FE-SCR-17 budget/progress after a ledger mutation | [Spec](FE-SCR-18.md) present; Figma pending |

FE-SCR-09..11 are Admin Web, notwithstanding their placement in the shared screen ID range. They must not be added to the React Native app. Their implementation specification gap is tracked in §15.

### Feature implementation summary

This cross-feature summary records documented screens/states, primary interactions, shared responsibilities, permission/platform needs and acceptance/test focus. Exact visual variants and state-to-frame mappings remain pending Figma inspection.

| ID | Documented screens / states | Main interactions and business constraints | Shared responsibilities / permissions | Acceptance and test focus |
|---|---|---|---|---|
| FE-SCR-01 | Auth/register/login, verification/resend, recovery/reset and consent; blank form, submitting, confirmation, failure | Auth submits; consent is one API-backed state shared with FE-SCR-08; unverified LOCAL registration does not establish a session | TextField, Button, InlineNotice, Dialog/Consent Sheet; secure storage; Google provider UX | Generic recovery responses, token persistence, single-flight refresh, validation and `vi`/`en` states |
| FE-SCR-02 | Camera/select/share intake, processing/upload, blocked metadata and recoverable errors | Capture/share → validate allowed metadata → WebP/OCR → OCR request or no-text manual route; do not upload rejected metadata | ReceiptImage, Button, Loading/Error; camera/photo access and iOS App Group / Android ACTION_SEND handoff | Allowed labels pass; invalid/missing behavior remains provisional; WebP <2 MB/max edge 1600, OCR <=16,384 UTF-8 bytes; iOS extension RAM <120 MB |
| FE-SCR-03 | OCR_PENDING, OCR_REVIEW_REQUIRED, OCR_FAILED, CONFIRMED and manual-entry states | Edit/confirm by version; retry only while eligible and <=2 user retries; manual create uses stable idempotency key | Expense Form, StatusBadge, VndAmount, ReceiptImage, Loading/Error; FCM is a wake-up hint | Poll backoff and 45s bound, foreground recovery, FCM loss, stale version, duplicate create and amount/category validation |
| FE-SCR-04 | History loading/list/empty/error, edit, visibility selection and delete confirmation | Cursor page, edit/share/unshare/delete; GROUP A→B must pass through PRIVATE; server response is authoritative | PaginationList, Expense Row, VndAmount, CategoryLabel, Dialog; no OS permission | Opaque cursor, owner-only list, membership loss, conflict refresh, delete and no invented filters |
| FE-SCR-05 | Group feed loading/append/empty/error, image unavailable and per-item reaction pending | Page feed; add/change/remove one of five reactions; refresh on FCM without navigation | Reaction Bar, Receipt Thumbnail, Avatar, PaginationList; FCM lifecycle | `receiptImageUrl` from feed API only; privacy, ordering, URL expiry, duplicate FCM and membership invalidation |
| FE-SCR-06 | Group list/empty, create, join, detail/member/invite, action confirmation/error | Create/join/copy/rotate/leave/kick within limits and role rules; invalidate dependent group data | Group Row, Member Row, Invite Panel, Dialog, TextField; clipboard service | Group/member caps, invite expiry/rate limit, role restriction, admin transfer, self-kick, leave/soft-delete and offline mutation behavior |
| FE-SCR-07 | Personal/group context, month selection, chart/summary, loading/empty/error | Select scope and `YYYY-MM`; use API totals and category breakdown, not device recomputation | Tabs, MonthSelector, VndAmount, CategoryLabel, chart/legend; group membership gate | Month/timezone, rapid stale reads, zero versus missing, group authorization, accessible chart summary |
| FE-SCR-08 | Profile, consent, device registration, logout, two-step deletion and errors | Edit profile/consent, register device, logout or delete; clear session and private caches | TextField, Avatar, Switch, Dialog; notification permission/platform token | Shared consent state, denied notifications, refresh/account-switch race, delete 204, local secret/cache cleanup |
| FE-SCR-09 | Admin monthly dashboard, OCR/fallback/cost metrics and empty/error states | Select month and inspect pseudonymized metrics only | Admin chart/table/status responsibilities; Admin auth/network boundary | Role/access checks, monthly values, cost/unknown data and no private expense details or PII |
| FE-SCR-10 | Outbox, OCR DLQ, reconciliation, kill-switch and system/notification health | Replay/cancel/redrive/dismiss/trigger/configure; reason and confirmations where catalog requires; server state authoritative | Admin table, status, confirmation dialog, reason form; privileged Admin auth | Eligibility/version conflicts, no false optimistic kill-switch state, redrive constraints, audit and failure recovery |
| FE-SCR-11 | User search/result, quota, status actions and audit filters/export | Search user, suspend/activate, reset quota, filter/export audit; reason and identity checks | Admin search/table/filter/dialog; privileged Admin auth | Search validation, role checks, quota reset confirmation, audit completeness, no private financial detail |
| FE-SCR-12 | Financial profile, income/fixed expense lists/forms, consent and loading/empty/error | Enter expected/actual income and fixed costs; financial-AI consent is distinct from OCR consent; pause/resume/delete documented resources | MoneyInput, TextField, Switch, Date Picker, ListRow, Dialog; authenticated owner | Null versus zero, profile limits, fixed-cost lifecycle, explicit consent/revocation and no new external calls after revoke |
| FE-SCR-13 | Goal list by state, active goal and empty/error | Open/create/detail; handle one ACTIVE goal rule and documented pause/delete actions | ListRow/Card, StatusBadge, GoalProgress, Empty/Error | Concurrent active-goal conflict, owner isolation, cancel/history behavior and delete impact/refresh |
| FE-SCR-14 | Goal creation, period preview, validation and submit/error | Enter target/initial amount/start/due date; preview documented period; do not POST an invalid/future placeholder state | MoneyInput, Date Picker, TextField, Button, Inline Error | Date/period rules, one active goal, initial request not replayed as a new intent, 201 navigation to detail |
| FE-SCR-15 | Goal detail/progress, paused/overdue/completed/history states | Edit target, pause/resume/extend/cancel/delete; open ledger, analysis or budget by documented ID | GoalProgress, BudgetBreakdown, StatusBadge, Button, Confirmation Dialog | Server-derived progress/reserved amounts, stale versions, replay handling and no false zero forecast |
| FE-SCR-16 | Analysis request/accepted/poll/result, insufficient-data/fallback/expired/error | Request/read/refresh analysis; do not auto-retry altered intent; expired content is removed from cache | AnalysisStatus, Month Picker, accessible comparison/chart, Loading/Error | 202→status/read flow, stale goal data, no-history/fallback distinction, content expiry and request idempotency |
| FE-SCR-17 | Budget draft, edited/manual, approved, stale/archived, over-limit and error | Load/edit draft; approve explicitly with version; reload and reconfirm after conflict | BudgetBreakdown, MoneyInput, Month Picker, StatusBadge, Dialog | Six categories, actual versus limit, effective cap, 409/422 handling, no auto-approval, null versus zero |
| FE-SCR-18 | Ledger list/empty, contribution/withdrawal form, pending/success/error | Record actual contribution/withdrawal, reject overdraw, refresh goal/budget/progress | MoneyInput, ListRow, VndAmount, Loading/Error | Idempotent retry, concurrency, no negative balance, current/open period rules and authoritative refresh |

## 8. Feature Dependencies

### Mobile dependency graph

```text
Platform decisions + shared UI/API/i18n/accessibility foundation
  └─ FE-SCR-01 auth/session
      ├─ FE-SCR-08 profile/session termination and FCM device setup
      ├─ FE-SCR-06 groups/membership
      │   ├─ FE-SCR-04 group visibility choices
      │   ├─ FE-SCR-05 group feed/reactions
      │   └─ FE-SCR-07 group analytics
      ├─ FE-SCR-02 capture/share -> FE-SCR-03 OCR review/manual expense
      │   └─ FE-SCR-04 personal history/edit/delete
      │       ├─ FE-SCR-05 consumes explicitly shared confirmed expenses
      │       └─ FE-SCR-07 personal analytics
      └─ FE-SCR-12 financial profile/income
          └─ FE-SCR-13 goals -> FE-SCR-14 create -> FE-SCR-15 detail/progress
              ├─ FE-SCR-18 ledger
              ├─ FE-SCR-16 financial analysis
              └─ FE-SCR-17 monthly budget (also depends on expense actuals)
```

FE-SCR-09..11 form an independent Admin Web track behind its own app/auth shell and documented Admin API authorization. They do not depend on mobile routes or mobile session storage. Confirm exact cross-feature transitions in Figma; this graph expresses documented data/feature dependencies, not an approved visual navigation graph.

### Dependency notes

- FE-SCR-01 provides the authenticated session/API foundation; FE-SCR-08 owns profile lifecycle, device registration and termination behavior.
- FE-SCR-02 and FE-SCR-03 are an end-to-end capture/expense flow. FE-SCR-04 consumes created expenses; FE-SCR-05 only exposes explicitly shared, confirmed group items.
- FE-SCR-06 is required for FE-SCR-04 group selection, FE-SCR-05 feed access and FE-SCR-07 group analytics. Membership loss invalidates dependent data.
- FE-SCR-12 is the financial profile/income/fixed-expense foundation. FE-SCR-13/14/15 establish goal lifecycle, FE-SCR-18 records actual ledger entries, FE-SCR-16 supplies financial analysis, and FE-SCR-17 manages monthly budgets alongside actual expense data.
- The financial route families in feature docs are not confirmed Figma edges. Do not make `goalId`, `analysisId`, or `budgetId` route semantics more permissive than their current specs.

## 9. Implementation Roadmap

The roadmap includes every feature and orders work by shared foundation and documented dependencies, not by feature ID alone. Phases may run in parallel only where the stated dependency is satisfied.

| Phase | Objective and feature IDs | Main tasks / deliverables | Exit criteria |
|---|---|---|---|
| 0 — Project foundation | Shared platform foundation; no feature marked done | Create/confirm React Native project, runtime choice, scripts, native targets, environment/API setup, navigation/state/i18n/testing decisions; separately establish Admin Web project decisions; inspect Figma | Repository setup and owners/decisions recorded; native requirements and Expo Go/development-build/CLI path assessed |
| 1 — Design and shared UI | Foundation for FE-SCR-01..08 and FE-SCR-12..18 | Verify tokens/components/flows in Figma; implement approved shared layout, controls, states, i18n, accessibility and API client | `FIGMA.md` mappings supported by evidence; shared contracts and test/toolchain decision approved |
| 2 — Identity and session | FE-SCR-01, FE-SCR-08 | Auth, verification/recovery, secure storage, serialized refresh, guards; profile/consent, logout/delete cleanup and FCM/device setup | Auth/API behavior, shared consent state, session cleanup, error states and tests pass |
| 3 — Groups | FE-SCR-06 | Group membership CRUD, invite lifecycle, role actions and dependent cache invalidation | API/authorization, capacity/expiry/role transitions and group access cases pass |
| 4 — Receipt and expense core | FE-SCR-02, FE-SCR-03, FE-SCR-04 | Native intake and media POCs; OCR/manual flows; expense history/edit/visibility/delete | Share handoff, WebP/OCR limits, metadata decision, idempotency, polling, version conflict and history cases pass |
| 5 — Collaboration and analytics | FE-SCR-05, FE-SCR-07 | Group feed, reaction lifecycle, FCM refresh; personal/group reports | Feed privacy, membership invalidation, pagination/reaction and monthly analytics tests pass |
| 6 — Financial profile and goal lifecycle | FE-SCR-12, FE-SCR-13, FE-SCR-14, FE-SCR-15 | Profile/income/fixed costs; goal listing/creation/detail/progress and status actions | Ownership, period rules, limits, version behavior and state cases pass |
| 7 — Ledger, analysis, budget and Admin Web | FE-SCR-16, FE-SCR-17, FE-SCR-18; parallel Admin Web FE-SCR-09..11 | Ledger and goal refresh; async financial analysis; draft/approve budgets; separately implement Admin screens after missing spec/Figma review | Financial approval/ledger/expiry cases pass; Admin specs, access control and isolated web release checks pass |
| 8 — Stabilization and release | FE-SCR-01..18 | Cross-feature regressions, native/device matrix, API failure cases, accessibility, translation parity, build/release readiness | All in-scope acceptance criteria have evidence; unresolved decisions are approved or explicitly release-blocking |

The phase table is a recommended sequence, not a claim that any feature has been implemented. FE-SCR-09..11 cannot start implementation sign-off until their separate Admin Web requirements and Figma references are sufficiently specified.

## 10. Figma-to-Frontend Mapping

`FIGMA.md` is the single mapping register. It contains all 18 feature IDs, feature names, page locator status, frame/node status, flow families, spec references and mapping state. Do not maintain a second, conflicting table here.

Current mapping facts:

- Figma file key and three page locators are supplied in the task.
- No live Figma node has been inspected; all feature frame/node mappings are `Pending inspection`.
- FE-SCR-09..11 are Admin Web in the screen catalog; their page assignment is unknown.
- Each feature can include multiple screens, overlays, visual variants and states. Add each actual node and state during inspection; do not use one guessed representative frame.

## 11. API and Backend Integration

Use only the contract groups in §7 and the linked feature/API docs. Full method, path, parameters, payload, response, errors, auth, rate limits and state semantics must be copied from the relevant sections of `docs/04-api-and-events/02.endpoints-specification.md`, not inferred from this plan.

- API client owns common transport, auth attachment, cancellation and documented envelope/error mapping. Feature repositories map API DTOs without renaming transport fields.
- Mobile uses secure Keychain/Keystore-backed token storage and the documented single-flight refresh behavior. Admin Web authorization and network boundary remain separate.
- OCR, finance analysis, reconciliation and other asynchronous work must follow each API/FSM's documented polling, retry, idempotency, consent and stale-state rules. Do not invent a client state transition or treat a push as authoritative data.
- Financial data and OCR/private expense data must not be leaked in analytics, FCM, logs, routes, Admin views or caches beyond the documented allowlist.
- FE-SCR-02 metadata allowlist is documented as a client gate (`food`, `bill`, `receipt`), but metadata carrier/schema, backend transport/validation and rejection mapping are not defined in the API docs. Preserve that as a blocker; do not add an API field or claim server enforcement.

## 12. Testing Strategy

Testing commands cannot be stated until a frontend manifest and test tooling exist. Once setup is established, each feature uses the repository's declared commands and includes:

- Unit tests for pure validation/formatting and documented business-independent client logic.
- Component tests for interactions, translated labels, accessibility roles and loading/empty/error/success states.
- Repository/API integration tests against contract-defined requests, responses and error codes; no fabricated endpoints or mock replacement when a usable API is available.
- Navigation/session tests for documented route parameters, auth gates, logout, deletion and membership invalidation.
- Native iOS/Android tests for permissions, App Group/share handoff, `ACTION_SEND`, OCR/media, secure storage and push lifecycle when relevant.
- End-to-end tests for each feature's main flow plus edge cases and cross-feature dependencies. Use financial acceptance scenarios and `FE-QA-12` for FE-SCR-12..18; use existing frontend QA IDs for FE-SCR-01..08 and FE-SCR-09..11 as applicable.
- Validate locale `vi` and `en`, 200% text scale, touch targets, contrast, VoiceOver/TalkBack and representative viewport/device sizes.

Report typecheck, lint, unit/component, integration, native build, emulator and physical-device runs separately. Static checks are not emulator/device evidence.

## 13. Accessibility Requirements

- VoiceOver/TalkBack labels, roles, values, hints, logical focus order and async status announcements.
- Minimum hit area 44 pt iOS and 48 dp Android.
- Text contrast at least 4.5:1 per current QA requirements.
- 200% text scaling without clipped required data/actions; keyboard and safe-area handling must preserve intended layout.
- Charts, financial comparisons, status, forecast/fallback, missing-versus-zero data and budget alerts must have accessible non-color summaries.
- Respect reduced-motion settings if animation is used. Exact visual/accessibility variants still require Figma inspection.

## 14. Definition of Done

A feature may be marked complete only when:

1. Its current spec and approved business/API/FSM requirements are implemented without contract or behavior drift.
2. Figma frame/node and all material states/variants have been inspected and mapped, or a documented product/design exception is approved.
3. It uses approved shared components/tokens, respects assigned app boundary, and introduces no unapproved shared architecture/library.
4. API data, auth, validation, error, retry, idempotency/version and cache behavior match the documented contract.
5. Loading, empty, success, error, validation, permission and conflict states required by the feature are handled.
6. All user-facing and accessibility copy is localized in Vietnamese and English.
7. Accessibility and platform requirements are checked on supported targets.
8. Declared typecheck, lint and relevant automated tests pass; native/emulator/device claims have corresponding evidence.
9. Relevant acceptance criteria and cross-feature regression checks pass; docs and implementation agree.
10. Unresolved decisions/blockers are listed; no implementation is marked complete merely because a screen renders.

## 15. Risks and Pending Decisions

| ID | Risk / gap | Needed decision or evidence | Affected scope |
|---|---|---|---|
| D-01 | Figma MCP/direct file access unavailable | Inspect pages, nodes, variables, assets, variants and prototype edges; verify supplied locators | All 18; highest priority before UI sign-off |
| D-02 | No mobile/Admin source, manifest or frontend test setup in snapshot | Confirm actual project checkout and record runtime, package manager, native build, libraries and scripts | All frontend features |
| D-03 | FE-SCR-09..11 have only screen-catalog entries, no standalone frontend specs | Produce/approve Admin Web implementation specifications and verify Figma/flow coverage | FE-SCR-09..11 |
| D-04 | Exact Figma component mapping and token values are not inspected | Extract variables/styles and map the task-supplied component inventory to actual nodes | Design system and all screens |
| D-05 | Admin screen designs may not be in the supplied Mobile Screens page | Identify Admin Web Figma file/page and approved flow | FE-SCR-09..11 |
| D-06 | FE-SCR-02 metadata carrier/backend enforcement are absent from API docs | Product/backend confirm source schema and existing-contract enforcement path; API changes require a separate approval/task | FE-SCR-02, metadata end-to-end |
| D-07 | `docs/en/` functional and architecture pages are marked deprecated and contain legacy differences | Use Vietnamese canonical business/API/FSM docs; reconcile only through approved documentation change | All features, especially auth/OCR |
| D-08 | Financial flows are specified in requirements/specs but not verified in Figma | Inspect flows for goal, ledger, analysis, budget and expiry states; confirm destinations and overlays | FE-SCR-12..18 |
| D-09 | Figma flow families supplied by task do not enumerate financial/admin flows | Confirm whether those areas exist in the file and record their real flow names/nodes | FE-SCR-09..18 |

Do not silently resolve these decisions by adding routes, API fields, business rules or frame IDs.

## 16. Progress Tracking

Initial statuses below reflect only this repository snapshot and documentation evidence. `Not verifiable` is used for code because no frontend source exists; it does not assert that no work exists outside this checkout.

| Feature | Design mapping | Specification | Implementation | API integration | Testing | Overall |
|---|---|---|---|---|---|---|
| FE-SCR-01 | Pending inspection | Present | Not verifiable | Contract documented | Scenarios documented; execution not verifiable | Blocked on source/Figma |
| FE-SCR-02 | Pending inspection | Present | Not verifiable | Contract documented; metadata contract unresolved | Scenarios documented; execution not verifiable | Blocked on source/Figma/metadata |
| FE-SCR-03 | Pending inspection | Present | Not verifiable | Contract documented | Scenarios documented; execution not verifiable | Blocked on source/Figma |
| FE-SCR-04 | Pending inspection | Present | Not verifiable | Contract documented | Scenarios documented; execution not verifiable | Blocked on source/Figma |
| FE-SCR-05 | Pending inspection | Present | Not verifiable | Contract documented | Scenarios documented; execution not verifiable | Blocked on source/Figma |
| FE-SCR-06 | Pending inspection | Present | Not verifiable | Contract documented | Scenarios documented; execution not verifiable | Blocked on source/Figma |
| FE-SCR-07 | Pending inspection | Present | Not verifiable | Contract documented | Scenarios documented; execution not verifiable | Blocked on source/Figma |
| FE-SCR-08 | Pending inspection | Present | Not verifiable | Contract documented | Scenarios documented; execution not verifiable | Blocked on source/Figma |
| FE-SCR-09 | Pending; Admin page unknown | Screen catalog only | Not verifiable | Contract documented | Existing Admin QA refs; execution not verifiable | Spec/source/Figma gap |
| FE-SCR-10 | Pending; Admin page unknown | Screen catalog only | Not verifiable | Contract documented | Existing Admin QA refs; execution not verifiable | Spec/source/Figma gap |
| FE-SCR-11 | Pending; Admin page unknown | Screen catalog only | Not verifiable | Contract documented | Existing Admin QA refs; execution not verifiable | Spec/source/Figma gap |
| FE-SCR-12 | Pending inspection | Present | Not verifiable | Contract documented | Financial scenarios and FE-QA-12; execution not verifiable | Blocked on source/Figma |
| FE-SCR-13 | Pending inspection | Present | Not verifiable | Contract documented | Financial scenarios and FE-QA-12; execution not verifiable | Blocked on source/Figma |
| FE-SCR-14 | Pending inspection | Present | Not verifiable | Contract documented | Financial scenarios and FE-QA-12; execution not verifiable | Blocked on source/Figma |
| FE-SCR-15 | Pending inspection | Present | Not verifiable | Contract documented | Financial scenarios and FE-QA-12; execution not verifiable | Blocked on source/Figma |
| FE-SCR-16 | Pending inspection | Present | Not verifiable | Contract documented | Financial scenarios and FE-QA-12; execution not verifiable | Blocked on source/Figma |
| FE-SCR-17 | Pending inspection | Present | Not verifiable | Contract documented | Financial scenarios and FE-QA-12; execution not verifiable | Blocked on source/Figma |
| FE-SCR-18 | Pending inspection | Present | Not verifiable | Contract documented | Financial scenarios and FE-QA-12; execution not verifiable | Blocked on source/Figma |
