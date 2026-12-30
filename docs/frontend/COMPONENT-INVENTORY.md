# LocketPay Shared Component Inventory

## Purpose and ownership

This registry prevents duplicate UI implementations across FE-SCR-01..08, FE-SCR-12..18. Reuse an existing approved component. Add or change a shared component only through frontend lead review; update this inventory and map the component to verified Figma components before adoption.

No source component library or dependency manifest exists in the reviewed repository snapshot. The entries below are canonical responsibilities, not claims that an implementation already exists. Exact Figma component names, variants and visual values remain unverified until connector access.

Accordingly, **existing reusable components cannot be confirmed**. The “shared primitives” below are components to implement once during the approved frontend foundation and reuse, not an inventory of components already present in source.

**Status for every listed component:** source existence is unverified because `mobile/` source is absent from this repository snapshot. Treat a responsibility as “create once if no equivalent exists” only after checking the actual app source; do not create a duplicate if the connected implementation already has an equivalent. Exact Figma names/variants are also pending.

## Shared primitives

| Canonical responsibility | Reused by | Expected props / behavior |
|---|---|---|
| `AppScreen` / safe-area layout | All | `children`, optional title/header/scroll mode; common safe-area, background, keyboard and scroll behavior; no feature business logic |
| `AppHeader` | Screens with documented Figma header | Title, optional back/action slots and accessibility labels; do not impose on frames without a header |
| `Button` | All | `label`, semantic `variant`, `onPress`, optional `disabled`, `loading`, `leadingIcon`, `trailingIcon`, accessibility label; prevents repeated activation while loading |
| `TextField` | Auth, expense, group, profile | `label`, controlled `value`/`onChangeText`, optional hint/error, input type, secure-entry, disabled; translated copy and accessible error relationship |
| `InlineNotice` / `ErrorState` | All | Semantic status, translated title/body, optional retry callback; do not expose raw server messages |
| `LoadingState` / `Skeleton` | Data screens | Busy state and optional accessible label; visual skeleton shape from Figma |
| `EmptyState` | History, feed, groups, analytics | Translated title/body and optional approved action; no invented CTA |
| `Card` / `ListRow` | Expense, feed, groups, profile | Content, optional press handler and accessibility role; layout/density supplied by Figma |
| `StatusBadge` | Expense, feed | Documented status/visibility value and translated label; map only supported enums |
| `Dialog` / `BottomSheet` | Group, expense, profile, auth | `visible`, title/body/content, actions, dismiss handler and accessibility focus; shared dismissal/safe-area behavior, presentation from Figma |
| `Tabs` / `SegmentedControl` | Analytics and any verified tab surface | Typed selected value, options, change callback and accessibility semantics; do not infer app-level tab layout |
| `VndAmount` | Expense, feed, analytics | Numeric amount and currency contract value; display tabular VND using documented `55.000 ₫` representation |
| `CategoryLabel` | Expense, analytics | One of six documented category codes; translated label |
| `MonthSelector` | Analytics | Controlled month (`YYYY-MM`), change callback and localized label; timezone semantics remain Asia/Ho_Chi_Minh |
| `Avatar` / `MemberRow` | Groups, profile, feed | Only API-allowed identity fields, optional role, accessible identity description |
| `ReactionBar` | Feed | Fixed five reaction values, current user's reaction, counts and typed add/change/remove callbacks; server result remains authoritative |
| `ReceiptImage` | Capture, OCR review, feed | Local image reference or documented URL, alt/accessibility description and loading/error/expiry callbacks; never fetch a feed image through the wrong API |
| `PaginationList` | Expense history, group feed | Items, opaque cursor state, `hasMore`, refresh/load-more callbacks; deduplicates records and exposes busy/error states |
| `AppNavigation` / auth guard | All routes | Typed route registry, auth state, reset/invalidation actions; exact navigator and visible hierarchy must map to Figma |
| `TabBar` / `NavigationBar` | Only if shown in Figma | Typed active destination and navigation callbacks; one app-wide implementation, not independent feature tabs |
| `SearchField` | No current FE-SCR API supports search | Do not create until Figma and API/business requirements establish a search interaction |

Names above are semantic canonical names. Final file exports can use project naming convention but must map one-to-one to this registry; a feature must not create a second component for the same responsibility.

## Feature-owned components (not automatically global)

- Authentication: Google sign-in control, password visibility control, verification/recovery form, Tier 2 consent explanation. The FE-SCR-01 consent modal and FE-SCR-08 profile setting bind to one `acceptTier2Consent` value and API-IAM-07 behavior; do not create two independent consent states.
- Capture: camera/image intake controls and native share handoff UI.
- Capture services (not visual components): metadata validator for `food|bill|receipt` allowlist; separate on-device image-labeling adapter (`>=0.70` category suggestion). Source status unknown; format/transport for metadata unresolved.
- OCR/expense: OCR review editor, manual expense form, retry control, image preview.
- History: visibility selector and expense edit form.
- Groups: invite code panel, member/admin action menu, create/join forms.
- Analytics: chart renderer and chart legend (chart type and palette must come from Figma/API requirements).
- Profile: profile editor and account deletion confirmation sequence.

Promote a feature component to shared only after a second concrete use exists and its behavior/visual contract is identical. Shared placement is an architecture decision, not a convenience.

## Duplication review and unresolved items

- All eight specs independently list buttons/forms/dialogs/loading/empty/error/status components. Normalize them to the shared primitives above during implementation; feature specs do not authorize separate visual implementations.
- The current docs do not define icon library or icon-to-action map. Keep icon provider unresolved until Figma and package inventory can be inspected.
- FE-SCR-05 uses `receiptImageUrl` returned by API-FEED-01 for feed cards. Do not call API-EXP-04 for each feed item; that endpoint serves the owner's expense image flow. Handle the feed URL's documented short lifetime as feed item image state.
- Figma exact component names, variants, dimensions, and responsive behavior require connection and inspection.

## Tài chính cá nhân

Tái sử dụng trường nhập tiền, chọn ngày, thanh tiến độ, danh sách danh mục và trạng thái tải trước khi tạo component mới. Chia sẻ GoalProgress và BudgetBreakdown giữa chi tiết và tổng quan. Xem [đặc tả Mobile](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-12).

## Ngân sách và báo cáo theo tháng

Dùng chung khối ba trần, bảng sáu danh mục, bảng so sánh ba tháng và trạng thái hết hạn. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
