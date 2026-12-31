# LocketPay Figma Reference and Frontend Mapping

## Authority and verification status

This file is the shared Figma reference for `docs/frontend/FE-IMPLEMENTATION-PLAN.md` and frontend feature work. Use Figma as the source of truth for exact UI composition and user-flow edges. Business behavior and API contracts remain owned by the approved requirements, FSM, and API documents.

The file and page identifiers below were supplied as verified in the project task. Figma MCP is not available in this workspace and direct file access failed, so this document does **not** claim an independent inspection. Page metadata may be used as a locator; no frame, component, variable value, screenshot, or prototype edge is marked verified until inspected through Figma MCP or an approved export.

## Figma file

| Field | Reference | Verification note |
|---|---|---|
| Name | LocketPay — Mobile Product Design | Supplied by project task |
| URL | [Open LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=gWYVlCtKYHaZ7CGv-0) | Supplied by project task; not opened successfully in this workspace |
| File key | `hJFmfZ6skNWTgQnUUIYusX` | Supplied by project task |

## Page inventory

| Page ID | Page name supplied by task | Expected content | Status |
|---|---|---|---|
| `0:1` | `00 — Design System` | Tokens, styles, shared components and variants | Page locator supplied; contents pending inspection |
| `3:2` | `01 — User Flows` | Prototype flow diagrams and transitions | Page locator supplied; flow edges pending inspection |
| `3:3` | `02 — Mobile Screens` | Mobile screen frames and visual states | Page locator supplied; frame inventory pending inspection |

FE-SCR-09..11 are identified by the project screen catalog as **Admin Web**. Do not assign them to the Mobile Screens page without Figma evidence; their Figma page/frame mapping is pending.

## Design tokens and accessibility references

The following names and values were supplied by the task or are already confirmed by the project design-system documentation. They have not been independently extracted from the Figma file in this workspace. Keep documented values; do not invent missing numeric or color values.

### Color token names

`canvas`, `ink`, `muted`, `surface`, `quiet`, `line`, `emerald`, `indigo`, `slate`, `amber`, `red`, `successBg`, `groupBg`, `privateBg`, `reviewBg`, `errorBg`.

Existing project documentation confirms these values under its current semantic names:

| Existing documented token | Value | Documented use | Relation to task-supplied variable name |
|---|---|---|---|
| `color.primary` | `#10B981` | Emerald positive/primary accent | Likely `emerald`; exact Figma variable binding pending |
| `color.group` | `#6366F1` | GROUP badge/accent | Likely `indigo`; exact binding pending |
| `color.private` | `#64748B` | PRIVATE badge | Likely `slate`; exact binding pending |
| `color.surface.light` | `#FFFFFF` | Light surface/background | `surface`/`canvas` binding pending |
| `color.surface.dark` | `#0F172A` | Dark surface/background | `surface` binding pending |
| `color.error` | `#EF4444` | OCR failure/error | Likely `red`; exact binding pending |
| `color.warning` | `#F59E0B` | OCR review required | Likely `amber`; exact binding pending |

These values are documented in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) and `docs/06-frontend-architecture/02.ui-ux-design-system-and-stitch.md`. The “likely” wording is not an approved alias mapping. Values for `ink`, `muted`, `quiet`, `line`, `successBg`, `groupBg`, `privateBg`, `reviewBg`, and `errorBg` are not specified. Extract actual variable names, values, and usage from Figma before adding mappings. Keep `DESIGN-SYSTEM.md` synchronized only after evidence is confirmed.

### Typography, spacing, and shape

| Area | Task-supplied reference | Pending inspection |
|---|---|---|
| Text styles | Title, Heading, Body, Label, Badge | Exact style names, sizes, weights, line heights and letter spacing |
| Font | Inter; SF Pro/system fallback | Platform mapping and actual Figma style bindings |
| VND | Tabular numerals | Exact text style and formatting appearance |
| Spacing | `4, 8, 12, 16, 20, 24, 32` | Which components/contexts use each step |
| Radius | `12, 16, 24` | Component-to-radius mapping |
| Touch targets | iOS minimum `44 pt`; Android minimum `48 dp` | Confirm all component variants meet this baseline |

Do not invent font size, line height, color value, shadow, control height, or component-specific mapping.

## Component inventory

Names below are the project-task inventory plus reusable responsibilities already documented in `COMPONENT-INVENTORY.md`. They are **candidate/component responsibilities**, not independently verified Figma component names. Confirm Figma component nodes, properties, variants, and states before claiming a visual mapping. Reuse a documented responsibility rather than creating a duplicate.

| Component or responsibility | Feature use documented in project | Figma status |
|---|---|---|
| Button | All features; semantic actions | Pending node/variant inspection |
| Text Input / TextField | Auth, capture, expense, groups, financial forms | Pending |
| Badge / StatusBadge | Expense, visibility, goal/budget states | Pending |
| Expense Row / ListRow | Expense history and lists | Pending |
| Receipt Thumbnail / ReceiptImage | Capture, OCR review, expense history, feed | Pending |
| Expense Form | OCR confirmation and manual expense | Pending |
| Group Row / Member Row | Group management and feed identity | Pending |
| Invite Panel | Group management | Pending |
| Admin Menu | Admin operations | Pending; Admin Web scope |
| Top Bar / AppHeader | Where the frame specifies a header | Pending |
| Bottom Navigation / TabBar | App navigation only if shown | Pending |
| Reaction Bar | Group feed, fixed documented reactions | Pending |
| Empty State / Inline Error / Skeleton | Data and request states | Pending |
| Toast | Mutation/result feedback where specified | Pending |
| Alert / Confirmation Dialog | Auth, expense, group, profile and financial confirmations | Pending |
| Consent Sheet | OCR Tier 2 consent; distinct from financial AI consent | Pending |
| Date Picker / Month Picker / MonthSelector | Expense/analytics/financial periods | Pending |
| Action Sheet | Contextual actions where specified | Pending |
| Switch | Consent and documented settings | Pending |
| Category Chip / CategoryLabel | Six expense categories and budget categories | Pending |
| Avatar / VndAmount / PaginationList | Shared responsibilities documented in component inventory | Pending |
| GoalProgress / BudgetBreakdown | FE-SCR-15..17 reusable financial presentation | Pending |
| MoneyInput / AnalysisStatus | Financial profile, goal, analysis and budget flows | Pending |

`COMPONENT-INVENTORY.md` governs reusable ownership. This table does not confirm that any component already exists in source; the repository snapshot has no mobile or Admin Web source project.

## User-flow inventory

The flow labels below were supplied by the task. Treat them as flow families to inspect on page `3:2`, not as verified prototype names or complete edge maps.

| Flow label supplied by task | Feature coverage indicated by requirements | Flow-edge status |
|---|---|---|
| Session authentication | FE-SCR-01; authenticated entry used by FE-SCR-02..08 and FE-SCR-12..18 | Pending prototype inspection |
| Receipt → Expense | FE-SCR-02 → FE-SCR-03, then FE-SCR-04/05 as allowed by documented behavior | Pending |
| Sharing and revocation | FE-SCR-04, FE-SCR-05, FE-SCR-06, FE-SCR-08 | Pending |
| Groups and statistics | FE-SCR-06 → FE-SCR-05; group context in FE-SCR-07 | Pending |
| Session termination | FE-SCR-08 logout/account deletion → FE-SCR-01 | Pending |
| Technical handoff and accessibility | Cross-feature/native entry, loading/error/empty/success states and accessibility | Pending |
| Financial planning and savings | FE-SCR-12..18; derived from the current financial specifications, not a task-verified Figma flow label | Pending |
| Admin operations | FE-SCR-09..11; Admin Web surface in screen catalog | Pending; page assignment unknown |

The feature-to-flow associations are traceability hints from requirements/specifications. They do not assert Figma navigation links. When a feature has multiple screens, overlays, variants, or states, record each actual frame/node and prototype edge after inspection; a single representative frame is not sufficient.

## FE-SCR-01..18 mapping register

Mapping status is `Pending inspection` unless backed by an inspected Figma node or approved export. Feature names come from current frontend specs; FE-SCR-09..11 have screen-catalog entries only and no separate `docs/frontend/FE-SCR-09.md` through `FE-SCR-11.md` specifications.

| Feature ID | Feature name from current project docs | Figma page locator | Figma frame/node(s) | Related flow family | Related specification | Mapping status |
|---|---|---|---|---|---|---|
| `FE-SCR-01` | Authentication and Tier 2 Consent | `3:3` locator supplied; page membership pending | Pending inspection | Session authentication; session termination | [FE-SCR-01](FE-SCR-01.md) | Pending inspection |
| `FE-SCR-02` | Capture Receipt / Food Image and Share Sheet | `3:3` locator supplied; page membership pending | Pending inspection | Receipt → Expense; technical handoff | [FE-SCR-02](FE-SCR-02.md) | Pending inspection |
| `FE-SCR-03` | One-Tap OCR Review / Manual Expense | `3:3` locator supplied; page membership pending | Pending inspection | Receipt → Expense | [FE-SCR-03](FE-SCR-03.md) | Pending inspection |
| `FE-SCR-04` | Personal Expense History | `3:3` locator supplied; page membership pending | Pending inspection | Sharing and revocation | [FE-SCR-04](FE-SCR-04.md) | Pending inspection |
| `FE-SCR-05` | Group Feed | `3:3` locator supplied; page membership pending | Pending inspection | Sharing and revocation; groups and statistics | [FE-SCR-05](FE-SCR-05.md) | Pending inspection |
| `FE-SCR-06` | Group Management and Invite Code | `3:3` locator supplied; page membership pending | Pending inspection | Groups and statistics; sharing and revocation | [FE-SCR-06](FE-SCR-06.md) | Pending inspection |
| `FE-SCR-07` | Expense Analytics | `3:3` locator supplied; page membership pending | Pending inspection | Groups and statistics | [FE-SCR-07](FE-SCR-07.md) | Pending inspection |
| `FE-SCR-08` | Profile and Account Deletion | `3:3` locator supplied; page membership pending | Pending inspection | Session termination; session authentication | [FE-SCR-08](FE-SCR-08.md) | Pending inspection |
| `FE-SCR-09` | Admin — Dashboard AI OCR & Chi Phí | Admin Web page assignment pending | Pending inspection | Admin operations | [Screen catalog](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-09); separate feature spec absent | Pending inspection |
| `FE-SCR-10` | Admin — Vận Hành Pipeline (`Outbox`, `OCR DLQ`, `Reconciliation`, `Kill-Switch`, `System Health`) | Admin Web page assignment pending | Pending inspection | Admin operations | [Screen catalog](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-10); separate feature spec absent | Pending inspection |
| `FE-SCR-11` | Admin — Quản Lý User, Quota & Audit Log | Admin Web page assignment pending | Pending inspection | Admin operations | [Screen catalog](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-11); separate feature spec absent | Pending inspection |
| `FE-SCR-12` | Hồ sơ tài chính và dòng thu | `3:3` locator supplied; page membership pending | Pending inspection | Financial planning and savings | [FE-SCR-12](FE-SCR-12.md) | Pending inspection |
| `FE-SCR-13` | Danh sách mục tiêu | `3:3` locator supplied; page membership pending | Pending inspection | Financial planning and savings | [FE-SCR-13](FE-SCR-13.md) | Pending inspection |
| `FE-SCR-14` | Tạo mục tiêu | `3:3` locator supplied; page membership pending | Pending inspection | Financial planning and savings | [FE-SCR-14](FE-SCR-14.md) | Pending inspection |
| `FE-SCR-15` | Chi tiết và tiến độ | `3:3` locator supplied; page membership pending | Pending inspection | Financial planning and savings | [FE-SCR-15](FE-SCR-15.md) | Pending inspection |
| `FE-SCR-16` | Phân tích chi tiêu | `3:3` locator supplied; page membership pending | Pending inspection | Financial planning and savings | [FE-SCR-16](FE-SCR-16.md) | Pending inspection |
| `FE-SCR-17` | Ngân sách tháng | `3:3` locator supplied; page membership pending | Pending inspection | Financial planning and savings | [FE-SCR-17](FE-SCR-17.md) | Pending inspection |
| `FE-SCR-18` | Sổ tích lũy | `3:3` locator supplied; page membership pending | Pending inspection | Financial planning and savings | [FE-SCR-18](FE-SCR-18.md) | Pending inspection |

The page locator is not a frame mapping. Do not change any row to `Verified` based only on a matching feature name, this table, or the supplied page ID.

## Figma MCP inspection workflow

1. Read the file URL/key and page locator in this document.
2. Use Figma MCP `get_metadata` to enumerate actual pages, frames, components, and node IDs.
3. Confirm the actual page and frame before mapping a feature; record all relevant frames and important UI states, not just one representative.
4. Use `get_design_context` for each relevant node and `get_screenshot` to compare the actual composition and variants.
5. Use `get_variable_defs` to read token names and exact values. Record the source variable/style IDs where available.
6. Use `download_assets` only for assets needed by implementation; preserve asset provenance and do not recreate branded graphics from screenshots.
7. Compare the observed design and prototype flow against the current feature specification, requirements, API contracts, and this register. Record disagreements without changing business rules or API behavior.
8. Update the mapping status only with the node/evidence inspected. If Figma MCP is unavailable, leave the mapping pending and report the limitation; never claim inspection that did not occur.

Use read-only Figma operations for this task. Do not modify the Figma file.
