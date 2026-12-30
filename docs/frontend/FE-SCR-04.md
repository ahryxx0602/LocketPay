# FE-SCR-04 — Personal Expense History

> Contract-grounded specification. Figma frame inventory is unverified. Keep API contract unchanged.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name
`FE-SCR-04` — Lịch Sử Chi Tiêu Cá Nhân.

## 2. Feature overview
Show the signed-in owner's cursor-paginated expenses across PRIVATE and GROUP visibility and support documented confirmed-expense edits, visibility changes, and soft deletion.

## 3. Business purpose
Give the owner one authoritative personal history and control over corrections, sharing visibility, and deletion.

## 4. Scope
API-EXP-02 list; API-EXP-05 edit confirmed; API-EXP-06 change PRIVATE/GROUP; API-EXP-07 soft delete from any OCR state; optimistic conflict refresh; group picker sourced from membership.

## 5. Out of scope
Group feed/reactions (FE-SCR-05), OCR processing/retry (FE-SCR-03), analytics (FE-SCR-07), cross-user search, or hard deletion.

## 6. Preconditions
Authenticated active owner. For GROUP actions the user must be a current group member; current group choices load from FE-SCR-06/API-GRP-02. List reads only own undeleted expenses.

## 7. Entry points
Authenticated app navigation. Expense detail/edit entry destinations from capture/feed are unverified Figma paths. Do not add search/filter controls absent from Figma/API contract.

## 8. User flow
Open history → load API-EXP-02 page → paginate by opaque cursor → open item/action surface → edit confirmed expense, share/unshare, or soft-delete with approved confirmation → refresh item/list. To change Group A to B, unshare to PRIVATE first, then share to B.

## 9. Screen structure
Catalog identifies personal history. List, detail/edit, visibility picker, and confirmation may be frames, sheets, or inline states; exact Figma structure is unresolved. No Figma names/IDs verified.

## 10. UI component breakdown
Shared `PaginationList`, `Card`/`ListRow`, `VndAmount`, `CategoryLabel`, `StatusBadge`, `Button`, `Dialog`/`BottomSheet`, `EmptyState`, `ErrorState`, `LoadingState`. Feature-owned expense editor and group selector only if shown in Figma.

## 11. Component behavior
List uses API ordering/cursor and de-duplicates items. Edit fields reflect server detail. Visibility selection lists only current groups. Soft-delete dialog communicates irreversible user-visible outcome as in Figma; action is unavailable only if Figma/business contract says so (API allows every OCR state). All mutation UI reconciles from server response.

## 12. User interactions
Open list -> GET API-EXP-02. Load more -> pass exact opaque cursor and limit. Edit -> PATCH API-EXP-05 with latest `version`; share/unshare -> API-EXP-06 with version; delete -> DELETE API-EXP-07 with `If-Match: "<version>"`. On 409 reload detail; on cancel make no request. Repeat create is not in scope.

## 13. Input fields and validation rules
Edit fields follow API-EXP-05 schema: amount >0 and <=100,000,000,000; currency VND; category one of six; occurredAt required; merchant/note follow exact API nullable/length constraints. List cursor opaque, limit 1..50 (default 20); do not locally parse or synthesize cursor. Do not invent date/merchant limits.

## 14. Business rules
Default new expense is PRIVATE. Only CONFIRMED may be edited/shared; share requires membership. PRIVATE→GROUP valid; GROUP→PRIVATE valid; GROUP(A)→GROUP(B) forbidden until unshared. Delete soft-deletes from OCR_PENDING, OCR_REVIEW_REQUIRED, OCR_FAILED or CONFIRMED, resets visibility to PRIVATE and removes reactions. Every mutation uses optimistic version rules.

## 15. Data requirements
List DTO includes expense id, status, visibility/group, amount/currency/category/merchant/occurredAt/hasImage/version per API. `hasImage` is not a URL. Owner image requires API-EXP-04 signed URL; do not expose internal image key. Keep page cursor opaque.

## 16. API integration requirements
API-EXP-02 GET `/api/v1/expenses?cursor&limit`; API-EXP-05 PATCH `/{id}`; API-EXP-06 PATCH `/{id}/visibility`; API-EXP-07 DELETE `/{id}` with If-Match. API-EXP-04 only when owner detail needs an image URL. Match exact contract and error codes; never change API.

## 17. Loading state
Initial and refresh loading are distinct from load-more. Disable duplicate mutations. Cancel/ignore superseded reads on route change, refresh, or unmount; cancellation does not imply a mutation was not processed.

## 18. Empty state
No expenses -> Figma-defined empty history state and only approved action. Empty page after a cursor race should refresh/reconcile, not claim the owner has no expenses without first-page result.

## 19. Success state
After server success update item/list with response and show approved confirmation. Delete removes item from active list; unshare updates badge/group fields; edit displays returned values. Exact toast/return behavior is Figma-dependent.

## 20. Error state
Map 401 through shared refresh; 403 membership failure disables group action and refreshes membership; 404 item gone removes stale row; 409 version conflict reloads current detail and asks user to review before retry; network/5xx retains edits where safe. Raw API message is not shown.

## 21. Permission requirements
No OS permission for history. Backend authorization is authoritative. Private history/images are owner-only; never broaden client access for convenience.

## 22. Navigation behavior
History belongs in authenticated app shell; edit/detail route params use expense ID only. After mutation remain/return according to Figma. Sharing does not assume automatic navigation to feed. Feed-to-history/detail path is unresolved.

## 23. Internationalization requirements
All labels, statuses, confirmations, validation, empty/error/success text use `vi`/`en` keys. VND formatting and month/timezone follow shared i18n/design rules.

## 24. Accessibility requirements
Rows expose understandable amount/date/category/status; action menus and dialogs preserve focus; screen reader announces pagination/loading and mutation result; minimum touch targets, contrast and 200% scaling apply.

## 25. Edge cases
Empty list; cursor expiration/malformed response; duplicate/out-of-order page; image missing; deleted expense while open; group membership revoked; concurrent edit/share/delete; network loss after mutation reaches server; attempts to share unconfirmed or directly switch groups.

## 26. Acceptance criteria
Only owner's undeleted API results render; cursor pagination remains stable; no invented list filters; edit/share/delete obey status/membership/version rules; GROUP-A-to-B requires two server-confirmed transitions; 409 refreshes authoritative state; deleted/missing data is removed safely; vi/en states and accessibility work.

## 27. Dependencies on other features
FE-SCR-01 session; FE-SCR-03 creates/confirm expenses; FE-SCR-06 supplies group membership/choices; FE-SCR-05 consumes shared confirmed expenses. Recommended order 5.

## 28. Implementation notes
Use feature repository + shared client; map DTO to view model without mutating server fields. Keep unsaved form data separate from cached server data. Share/delete mutations must serialize or invalidate stale requests for same expense.

## 29. Unresolved questions
Exact list/detail/edit frames, filter/search if any, row tap destination, mutation confirmation and success placement, Figma states, exact API field length constraints if absent from endpoint sections, and sharing group selection presentation.

## Liên kết tài chính cá nhân

Sau sửa hoặc xóa, làm mới tổng của các tháng bị ảnh hưởng.
