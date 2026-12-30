# FE-SCR-04: Personal expense history

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

List the user's personal expenses across PRIVATE and GROUP visibility and provide documented edit, visibility, and soft-delete actions.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: Personal expense history.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: personal expense history and edit/visibility/delete interactions. Determine if detail/edit are separate frames, search/filter/sort controls, and empty state layout from Figma.

## 4. User flow

Open history → cursor-paginated own expense list → open expense/action → edit confirmed expense, change PRIVATE/GROUP visibility (select group only if contract allows), or soft-delete with confirmation → refresh list/detail. GROUP A to GROUP B requires unshare to PRIVATE first.

## 5. UI requirements

List loading/refresh, empty, pagination end, recoverable error, expense rows/cards with visibility and OCR status, edit form for confirmed items, group selection for share, unshare/delete confirmation, success and stale conflict. Details need Figma confirmation.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

Only owner data is listed. Editing is for CONFIRMED expenses. Share requires CONFIRMED and current membership; never transition directly between groups. Delete is soft and valid for any OCR status; deleted expenses become PRIVATE and reactions are removed. Send version for mutations; delete sends If-Match version.

## 7. API requirements

API-EXP-02 list; API-EXP-05 update confirmed; API-EXP-06 visibility; API-EXP-07 soft delete. Exact query/body/response and error contracts remain in endpoint spec.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

History route from app navigation; row/action opens verified detail/edit surface; successful mutations return to list and refresh affected item. Sharing may lead to group feed context if that transition is present in Figma.

## 9. Shared components

Expense list item/card, status/visibility badges, amount/date/category formatting, cursor list, empty/error states, form, group picker, action sheet/dialog, conflict reload.

## 10. Acceptance criteria

Only own active expenses appear; pagination uses opaque cursor from API; edit/share/delete obey status and authorization; group switch follows unshare-first; stale conflict refreshes detail; empty and network states are actionable; no local mutation is treated as authoritative before response.

## 11. Test scenarios

Scenario coverage: empty/multi-page list; pull refresh; confirmed vs non-confirmed edit; PRIVATE→GROUP; GROUP→PRIVATE→another group; nonmember/group deleted errors; delete across OCR states; If-Match conflict; cancelled request; stale response ordering.

## 12. Dependencies and implementation order

Order 5 after group membership and OCR/manual expense foundation. Depends on FE-SCR-03 model, FE-SCR-06 group options for sharing, API-EXP-02/05/06/07. Figma list and detail structure unresolved.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.

## Liên kết tài chính cá nhân

Sau sửa hoặc xóa, làm mới tổng của các tháng bị ảnh hưởng.
