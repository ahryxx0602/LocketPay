# FE-SCR-07: Expense analytics

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

Show monthly expense summaries for personal and group contexts, categorized by the fixed six expense categories.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: Expense analytics.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: personal/group tabs, month selection (`YYYY-MM`), category charts. Determine empty/partial-data states, chart frames and group selection from Figma.

## 4. User flow

Open analytics → choose Personal or Group → select month → for group, select eligible group if the design provides that control → request monthly summary → render categories/totals → change month/context and reload.

## 5. UI requirements

Loading, no spending, populated chart, category labels/legend, month control, group context, error/retry. Chart type/colors/order and labels require Figma inspection; use documented category values and VND typography.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

Monthly bounds use Asia/Ho_Chi_Minh semantics encoded by backend; client sends documented `YYYY-MM`. Personal stats and group stats use separate contracts; group analytics include only GROUP-visible expenses. Do not calculate authoritative totals differently in the client.

## 7. API requirements

API-EXP-08 GET personal analytics; API-EXP-09 GET analytics for group. Parameters/response fields must match endpoint spec exactly.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

Analytics entry in authenticated app; personal/group tabs switch context; group view requires FE-SCR-06 membership. Cross-navigation to expense detail only if actual Figma flow defines it.

## 9. Shared components

Month selector, personal/group tabs, chart container, category legend, VND metric, empty/error state. Choose chart library only after source and Figma review.

## 10. Acceptance criteria

Correct API called for selected scope/month; selected month and timezone contract are preserved; all six categories are represented according to API response; empty data is clearly handled; stale prior month response cannot overwrite current selection.

## 11. Test scenarios

Scenario coverage: month boundary/timezone; empty and partial categories; rapid month changes/request cancellation; group membership loss; API error; large values/formatting; accessibility labels for chart values and 200% text scaling.

## 12. Dependencies and implementation order

Order 7 after auth, groups and expense data/API readiness. Chart implementation and exact interaction remain Figma/source dependency.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.

## Liên kết tài chính cá nhân

Từ thống kê cá nhân mở [Mục tiêu](FE-SCR-13.md). Không đặt điều hướng này trong thống kê nhóm.
