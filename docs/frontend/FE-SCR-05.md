# FE-SCR-05 — Group Feed

> Contract-grounded specification. Figma frame names and swipe/navigation details remain unverified. API contract is unchanged.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name
`FE-SCR-05` — Group Feed Kiểu Locket.

## 2. Feature overview
Display group-shared confirmed expenses with receipt image URL when available, amount, spender, category and the five supported reactions.

## 3. Business purpose
Let authorized group members see explicitly shared expense activity and react without exposing private/internal OCR data.

## 4. Scope
API-FEED-01 cursor feed; API-FEED-02 upsert/change reaction; API-FEED-03 remove own reaction; FCM-driven first-page refresh; signed image URL supplied as `receiptImageUrl` in feed DTO.

## 5. Out of scope
Private expenses, comments, new reaction types, image URL signing on client, expense editing, group management, and notification content containing financial data.

## 6. Preconditions
Signed-in current group member/admin; valid `groupId`. API membership check is authoritative. Image URL may be null for manual expense without image and expires after about 90 seconds.

## 7. Entry points
Group selection/detail route via FE-SCR-06. Figma prototype may define another path; none is verified. FCM `EXPENSE_SHARED` may refresh current feed, not navigate automatically unless Figma specifies.

## 8. User flow
Select group → load first feed page → render authorized API DTO → paginate using opaque `nextCursor` → tap one of five reactions to add/change or tap selected reaction to remove → update from API response → FCM event refreshes first page. Membership failure invalidates group feed state.

## 9. Screen structure
Documented feed card includes image where present, amount, spender, five reactions. Swipe direction, card size, header, group switch, empty/overlay screens and item tap destination are not Figma-verified.

## 10. UI component breakdown
Shared `PaginationList`, `Card`, `ReceiptImage`, `Avatar`, `VndAmount`, `CategoryLabel`, `ReactionBar`, `LoadingState`, `EmptyState`, `ErrorState`. No private expense detail component in this feed unless Figma and API expose a permitted route.

## 11. Component behavior
Use `receiptImageUrl` returned from API-FEED-01; do not call API-EXP-04 per feed item. Null URL renders no-image treatment from Figma. URL expiry/error is handled at item level; refresh feed to obtain new signed URLs. Reaction counts/current reaction are API state; do not invent totals.

## 12. User interactions
Load page -> GET API-FEED-01 with groupId/cursor/limit. Choose one of ❤️ 🔥 💸 😮 👍 -> PUT API-FEED-02 `{emoji}`. Choose current reaction to remove -> DELETE API-FEED-03. Pending action disables duplicate taps for same item; success reconciles with returned `myReaction`; failure restores server value.

## 13. Input fields and validation rules
Route groupId must be valid ID and membership confirmed by API. Cursor is opaque Base64URL; limit is 1..50/default 20. Reaction must exactly match the five allowlisted values; no free text or custom emoji.

## 14. Business rules
Only `GROUP`, `CONFIRMED`, non-deleted items of current group are returned. Reaction only applies to accessible eligible item; one current reaction per user/expense. Unshare/delete/member removal may remove reactions. FCM payload must not contain amount, merchant or image URL.

## 15. Data requirements
Use API-FEED-01 allowlist DTO: item id, owner id/displayName/avatarUrl, amount/currency/category/merchant/note/timestamps, receiptImageUrl, reactionCounts, myReaction, cursor/hasMore. Never read or synthesize imageKey/raw OCR/corrected JSON.

## 16. API integration requirements
API-FEED-01 GET `/api/v1/groups/{groupId}/feed?cursor&limit`; API-FEED-02 PUT `/api/v1/expenses/{id}/reactions`; API-FEED-03 DELETE same reaction resource. Exact schema/error contract in API docs. API-FEED-01 signs `receiptImageUrl` for items with images; null otherwise. Do not call API-EXP-04 for feed cards.

## 17. Loading state
Initial page, page append, pull refresh and per-item reaction pending are separate. Preserve already loaded pages while appending. Deduplicate by expense ID and maintain API order `(sharedAt DESC, id DESC)`.

## 18. Empty state
`items=[]` with no more page -> Figma-defined no-shared-expenses state. Do not suggest creating a group unless Figma flow includes that action. `receiptImageUrl=null` is not an empty feed.

## 19. Success state
Reaction API response updates item state. New FCM shared event triggers first-page refresh and merge without duplicates. No separate optimistic success is shown before API response unless approved Figma interaction specifies an optimistic visual that can revert.

## 20. Error state
403 `NOT_GROUP_MEMBER` clears feed and routes back to group selection/detail decision; 404 item removed/unshared drops stale reaction/item on refresh; invalid emoji is a client defect; network failure retains feed and offers retry; expired image URL refreshes API-FEED-01. Map errors, do not show raw messages.

## 21. Permission requirements
No screen-level OS permission. FCM registration/notification permission lifecycle is owned by auth/profile platform setup. Feed continues to work via foreground refresh/poll/re-entry if silent FCM is delayed or denied.

## 22. Navigation behavior
Enter with groupId from FE-SCR-06. No confirmed feed-item tap destination; do not invent one. Back returns through Figma-defined group flow. FCM refreshes data and does not deep-link into a different group.

## 23. Internationalization requirements
Translate headings, empty/error feedback, action accessibility labels, reaction names and dates in vi/en. Keep reaction wire values unchanged. Use VND tabular amount format.

## 24. Accessibility requirements
Each feed card has coherent accessible grouping and owner/amount/date/category description; reaction controls expose selected state/count and action label. Maintain reading order, 44x44pt/48x48dp, >=4.5:1, 200% text scale; chart/list scroll is screen-reader usable.

## 25. Edge cases
Manual expense without image; expired signed URL; cursor empty/repeated/malformed; duplicate FCM event; FCM while app backgrounded; member kicked/leave; item unshared/deleted during reaction; 409/404 from concurrent mutation; reaction tap/network timeout.

## 26. Acceptance criteria
Only API-allowed group data is shown; URL comes from feed DTO; null image is supported; cursor is opaque and pagination order stable; reaction operations match user action and API result; FCM refresh does not duplicate cards; removed membership invalidates data; no private/internal fields are displayed.

## 27. Dependencies on other features
FE-SCR-06 group membership/selection, FE-SCR-04 visibility changes, FE-SCR-01 session and FE-SCR-08 device registration/FCM lifecycle. Recommended order 6.

## 28. Implementation notes
Treat FCM as a wake-up signal. Keep cursor and page cache feature-owned. Avoid retaining signed URLs past expiry; refresh through API-FEED-01. Never retrieve media through the owner-only API unless the screen is specifically an owner expense detail.

## 29. Unresolved questions
Figma swipe/scroll model, card/empty/error variants, feed item tap behavior, exact FCM event name/data and refresh timing, and pagination UI. No code source exists to inspect current list/reaction component.


## Xử lý khi gián đoạn

Khi URL hết hạn hoặc tải ảnh trả 403, tải lại đúng trang API-FEED-01 bằng cursor đầu trang đã lưu (trang đầu bỏ cursor), kiểm tra membership lại, ghép theo ID và thử ảnh mới tối đa một lần. Cursor không còn dùng được thì tải lại trang đầu. Nếu mất quyền, xóa cache nhóm. Nếu item đã biến mất, bỏ ảnh. Không gọi API-EXP-04 thay cho thành viên.
