# Frontend Documentation Index

This directory is the implementation handoff and shared frontend standard for LocketPay mobile (React Native + TypeScript). Backend/API contracts remain authoritative in `docs/04-api-and-events/`. Existing product rules and frontend architecture in `docs/` remain authoritative where this directory links them.

## Project overview

Mobile stack: React Native + TypeScript, feature-first `mobile/src/core/` and `mobile/src/features/`, native Swift iOS Share Extension, Kotlin Android `ACTION_SEND`, on-device OCR/image labeling, WebP processing, and the fixed backend API. Expo versus React Native CLI is not established; inspect the real app manifest, native requirements, and scripts before selecting a workflow. `admin-web/` is a separate React/TypeScript app and is outside FE-SCR-01..08. In the repository snapshot reviewed, frontend source/manifests are absent; this directory does not assert which implementation libraries/components are already installed.

## Documentation structure

| Document | Purpose |
|---|---|
| `FE-IMPLEMENTATION-PLAN.md` | Feature dependencies and implementation order |
| `FE-SCR-01.md` … `FE-SCR-08.md` | Feature contract and acceptance specification |
| `DESIGN-SYSTEM.md` | Tokens, typography, responsive layout classes, representative device matrix, component appearance and unresolved Figma values |
| `ARCHITECTURE.md` | Module responsibilities and API/state/native boundaries |
| `NAVIGATION-FLOW.md` | Route IDs, parameters, documented flows and pending Figma edges |
| `COMPONENT-INVENTORY.md` | One reusable component responsibility registry |
| `I18N-SPECIFICATION.md` | Vietnamese/English resource and formatting rules |
| `UI-CONSISTENCY-RULES.md` | Cross-feature button/input/layout/state consistency |

## Feature specification index

| ID | Feature |
|---|---|
| [FE-SCR-01](FE-SCR-01.md) | Authentication and Tier 2 consent |
| [FE-SCR-02](FE-SCR-02.md) | Receipt/food image capture, Share Sheet and metadata gate |
| [FE-SCR-03](FE-SCR-03.md) | OCR review, retry and manual expense |
| [FE-SCR-04](FE-SCR-04.md) | Personal expense history |
| [FE-SCR-05](FE-SCR-05.md) | Group feed and reactions |
| [FE-SCR-06](FE-SCR-06.md) | Group management and invite code |
| [FE-SCR-07](FE-SCR-07.md) | Personal/group analytics |
| [FE-SCR-08](FE-SCR-08.md) | Profile, device, consent, logout and deletion |

## Development workflow

1. Read the required docs and inspect the assigned feature's linked business/API/FSM requirements.
2. Check the actual source tree and relevant existing components before proposing implementation; no component/dependency is assumed from docs alone.
3. Inspect the exact Figma frame and User Flow. If access or a frame/state is missing, pause that decision and request clarification.
4. Work only within assigned feature files. Coordinate shared components, architecture, tokens, navigation and translation resources with the frontend lead.
5. Implement the complete documented state/validation/permission/accessibility behavior without changing backend contracts or unrelated code.
6. Run applicable typecheck/lint/tests and platform checks for the implementation task; update docs only when an approved decision changes.
7. In PR, list spec/Figma references, tests run, shared files changed, and any unresolved items. Use the team's agreed branch/PR process; branch naming and review automation are not defined in this repository documentation.

## Read before coding

Every developer or Codex agent must read these documents in order before changing frontend code:

1. [AGENTS.md](../../AGENTS.md) and [frontend-architect skill](../../.agents/skills/frontend-architect/SKILL.md).
2. [This index](README.md), [design system](DESIGN-SYSTEM.md), [architecture](ARCHITECTURE.md), [navigation flow](NAVIGATION-FLOW.md), [component inventory](COMPONENT-INVENTORY.md), [i18n specification](I18N-SPECIFICATION.md), and [UI consistency rules](UI-CONSISTENCY-RULES.md).
3. The assigned feature spec: [implementation plan](FE-IMPLEMENTATION-PLAN.md) and the relevant [FE-SCR-01](FE-SCR-01.md), [FE-SCR-02](FE-SCR-02.md), [FE-SCR-03](FE-SCR-03.md), [FE-SCR-04](FE-SCR-04.md), [FE-SCR-05](FE-SCR-05.md), [FE-SCR-06](FE-SCR-06.md), [FE-SCR-07](FE-SCR-07.md), or [FE-SCR-08](FE-SCR-08.md).
4. Relevant business, FSM, API, and QA source documents linked from that spec.

## Single-source-of-truth order

When references disagree, do not silently choose. Follow this precedence for their respective concerns:

1. Business behavior and API contract: `docs/01-business-requirements/`, `docs/04-api-and-events/`, and `docs/05-architecture-fsm/`.
2. Approved Figma UI and prototype flows for exact visual composition and user-visible transitions.
3. Shared frontend rules in this directory for implementation structure and consistency.
4. Feature specifications for feature-specific requirements and acceptance criteria.

If two sources at the same level conflict, stop the affected implementation and record a decision request. Do not change API contracts, business behavior, Figma, or shared standards to make a feature easier to implement.

## Current Figma verification status

The linked Figma file has not been inspected in this workspace because the Figma connector is not connected. No frame names, node IDs, component variants, layouts, or prototype transitions in the feature specs are verified Figma facts. The repository has `docs/design/FIGMA_AI_PROMPT.md`, which is a prompt document, not an exported Figma design or a substitute for the linked Figma source. Use the supplied design as the visual and flow source of truth once access is available; reconcile these standards with actual tokens and flow before treating this handoff as design-approved.

## Multi-developer rules

- Work only in the assigned feature scope. Coordinate cross-feature changes before editing shared files.
- Reuse the shared components and tokens in [component inventory](COMPONENT-INVENTORY.md) and [design system](DESIGN-SYSTEM.md). Do not create a parallel button, input, modal, navigation shell, API client, or token set.
- Follow [UI consistency rules](UI-CONSISTENCY-RULES.md) for button roles, cross-screen consistency, and review.
- Receipt intake must apply the FE-SCR-02 image metadata allowlist gate before upload, while preserving the separate documented on-device image-labeling/category suggestion flow. Backend validation remains independently required; do not change API contracts to convey metadata without an approved contract update.
- Do not independently modify shared architecture, route contracts, design tokens, translations, or shared components. Propose the change and get frontend lead approval first.
- Do not change Figma layouts, component variants, or User Flows without design/product approval.
- Do not invent missing UI requirements, route transitions, API fields, business rules, or response shapes. Report the gap and wait for a decision where it affects behavior.
- Keep API contracts unchanged. Map client types to the exact public API contract; do not rename server fields at the transport boundary.
- All user-facing copy must use translation keys. No literal user-facing strings in feature components.
- Use the naming, folder, state, error, accessibility, and verification rules in [architecture](ARCHITECTURE.md). Document test scenarios in specs; implementation verification follows project QA requirements.
- A feature is ready for review only when its acceptance criteria and relevant QA/accessibility cases are covered, shared files are unchanged or approved, and any unresolved decisions are clearly listed.

## Feature ownership and order

The feature-to-feature implementation sequence is in [FE-IMPLEMENTATION-PLAN.md](FE-IMPLEMENTATION-PLAN.md). The sequence is a dependency guide, not permission to change another feature's scope. Shared foundation is coordinated by the frontend lead.

## Unresolved decisions

See the decision register in [navigation flow](NAVIGATION-FLOW.md), [component inventory](COMPONENT-INVENTORY.md), and [UI consistency rules](UI-CONSISTENCY-RULES.md), and the cross-feature review in [architecture](ARCHITECTURE.md). Current high-impact items include Figma access, exact navigation edges, visual tokens not listed in project docs, app-wide language-setting placement, and implementing the FE-SCR-01 consent modal and FE-SCR-08 persistent setting as one API-backed consent state.

## Luồng tài chính cá nhân trên Mobile

Giữ nguyên các mã 09–11 cho Admin Web. Thực hiện hồ sơ và sổ trước, sau đó nối ngân sách, báo cáo và cảnh báo. Mọi màn hình yêu cầu phiên chủ sở hữu.

| Màn hình | Phạm vi | Điều hướng |
|---|---|---|
| [FE-SCR-12](FE-SCR-12.md) | Hồ sơ tài chính và dòng thu | Từ hồ sơ hoặc bước thiết lập, quay lại mục tiêu. |
| [FE-SCR-13](FE-SCR-13.md) | Danh sách mục tiêu | Từ thống kê cá nhân, mở tạo mới hoặc chi tiết. |
| [FE-SCR-14](FE-SCR-14.md) | Tạo mục tiêu | Từ danh sách, mở chi tiết sau 201. |
| [FE-SCR-15](FE-SCR-15.md) | Chi tiết và tiến độ | Từ danh sách bằng goalId, mở sổ, báo cáo hoặc ngân sách. |
| [FE-SCR-16](FE-SCR-16.md) | Phân tích chi tiêu | Từ chi tiết bằng goalId hoặc analysisId, mở ngân sách nháp. |
| [FE-SCR-17](FE-SCR-17.md) | Ngân sách tháng | Từ báo cáo hoặc chi tiết bằng budgetId, trở về chi tiết sau duyệt. |
| [FE-SCR-18](FE-SCR-18.md) | Sổ tích lũy | Từ chi tiết bằng goalId, làm mới tiến độ khi trở lại. |

## Phạm vi Admin Web

Giữ FE-SCR-09..11 trong admin-web. Bổ sung chỉ số tháng, cấu hình và reset quota AI tài chính theo [màn hình quản trị](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-09). Không chia sẻ cache phiên hoặc dữ liệu cá nhân với mobile.

## Ngân sách và báo cáo theo tháng

Chỉ API-EXP-08 cung cấp thực chi theo danh mục cho màn hình ngân sách. Dùng API-FIN-25 cho trần tháng. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
