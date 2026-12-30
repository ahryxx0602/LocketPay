# FE-SCR-05: Group feed

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

Display confirmed group-shared expenses in a Locket-style feed and support the documented five reaction choices.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: Group feed.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: group feed card with receipt image, amount, spender and reaction bar; group selection/switching may be provided by FE-SCR-06/navigation and needs Figma confirmation.

## 4. User flow

Select/open group → load feed with cursor → render eligible shared expenses → user adds/changes own reaction (PUT) or removes it (DELETE) → paginate with opaque cursor; FCM EXPENSE_SHARED refreshes first page.

## 5. UI requirements

Initial/loading/refresh, empty group feed, page append, image URL loading/error, feed error/retry, reaction pending/success/error, FCM refresh. Card contents are constrained to API allowlisted DTO; visual layout must follow verified Figma.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

Only authorized group members can read feed. Feed contains confirmed, GROUP-visible, non-deleted expense data. Reactions are one user's current choice among fixed five; unshare/member removal/deletion can remove reactions server-side. Do not synthesize PRIVATE details.

## 7. API requirements

API-FEED-01 GET group feed, including each item's `receiptImageUrl`; API-FEED-02 PUT reaction; API-FEED-03 DELETE own reaction. Use the feed URL returned by API-FEED-01 for feed cards; do not call API-EXP-04 for every card. API-EXP-04 is the separate owner expense-image endpoint.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

Group selection/detail → group feed; feed item opens only the detail surface present in verified Figma. Group management is FE-SCR-06; shared expense originates in FE-SCR-04.

## 9. Shared components

Feed expense card, receipt image, spender identity, VND amount, reaction bar (❤️ 🔥 💸 😮 👍), cursor list, skeleton/empty/error states.

## 10. Acceptance criteria

Only API-provided authorized feed data is displayed; `receiptImageUrl` is consumed from API-FEED-01; cursor is treated as opaque; reactions send correct upsert/remove operation and reflect server result; duplicate FCM refresh does not duplicate items; pagination and refresh preserve ordering; expired image URL and feed errors are handled recoverably.

## 11. Test scenarios

Scenario coverage: no shared items; multiple pages; image URL expiry; add/change/remove reaction; double-tap/network retry; removed membership/access; FCM duplicate/late; unshared/deleted expense disappears on refreshed feed.

## 12. Dependencies and implementation order

Order 6; depends on FE-SCR-06 membership and FE-SCR-04 sharing, API-FEED-01..03 and notification registration/lifecycle. Figma feed interaction details unresolved.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.


## Xử lý khi gián đoạn

Khi URL hết hạn hoặc tải ảnh trả 403, tải lại đúng trang API-FEED-01 bằng cursor đầu trang đã lưu (trang đầu bỏ cursor), kiểm tra membership lại, ghép theo ID và thử ảnh mới tối đa một lần. Cursor không còn dùng được thì tải lại trang đầu. Nếu mất quyền, xóa cache nhóm. Nếu item đã biến mất, bỏ ảnh. Không gọi API-EXP-04 thay cho thành viên.
