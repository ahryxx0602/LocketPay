# FE-SCR-06 — Group Management and Invite Code

> Contract-grounded specification. Exact Figma screens/overlays are unavailable; do not assume a layout or invite-sharing action not present in the prototype.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name
`FE-SCR-06` — Quản Lý Nhóm & Mã Mời.

## 2. Feature overview
Create/list groups, inspect details/members/invite code, join by code, rotate invite as admin, leave, and kick a member as admin.

## 3. Business purpose
Support private small-group membership and invitation while ensuring membership changes immediately revoke access to group feed/analytics and unshare departing users' group expenses.

## 4. Scope
API-GRP-01..07 group create/list/detail/join/rotate/leave/kick; role-gated controls; invite copy; lifecycle result refresh and dependent data invalidation.

## 5. Out of scope
Search/discovery of groups, sending invite emails, comments/chat, more than five members/groups, and group feed/reactions (FE-SCR-05).

## 6. Preconditions
Authenticated active user. Group detail requires current membership; admin actions require `GROUP_ADMIN`. API authorization is authoritative.

## 7. Entry points
Authenticated app group surface; group deep link not specified. Create/join/details actions originate in group management. Feed selection may open FE-SCR-05 after group selection, subject to Figma.

## 8. User flow
List groups → create or join by invite code → open detail → copy visible invite code. Admin may rotate code/kick another member; any member/admin may leave. After leave/kick refresh membership and invalidate group feed/analytics. Create produces first admin/member and invite code; others join until max capacity.

## 9. Screen structure
Known content: group list, create, join-code entry, detail with members/invite code, rotate/kick/leave actions. Exact screen vs sheet/dialog breakdown, names, back edges, and invite code display format are unresolved pending Figma.

## 10. UI component breakdown
Shared `AppScreen`, `Button`, `TextField`, `ListRow`/`Card`, `Avatar`/`MemberRow`, `Dialog`/`BottomSheet`, `LoadingState`, `EmptyState`, `ErrorState`. Feature-owned group header, invite code panel, role/action menu and create/join forms.

## 11. Component behavior
Detail response is authoritative for members, role, invite code/expiry. Show admin actions only for `myRole=GROUP_ADMIN`, but rely on server too. Copy action writes exact current code to clipboard and gives translated feedback. Rotating code replaces displayed code/expiry after response. Confirm destructive leave/kick if Figma shows confirmation.

## 12. User interactions
Create -> API-GRP-01; join -> API-GRP-04; list/detail -> API-GRP-02/03; copy -> native clipboard; rotate -> API-GRP-05; leave -> API-GRP-06; kick target -> API-GRP-07. Cancel dialog performs no request. On success refresh group state; repeat actions only as server contract allows.

## 13. Input fields and validation rules
Create group body includes `name`; use only API-defined constraints (no max length found in endpoint contract). Join input trims and uppercases using Locale.ROOT before sending; code is CSPRNG 10-char uppercase alphanumeric excluding ambiguous `0/O/1/I/l`; server normalizes/validates and rate limits 10/15m. No client check can establish expiry or membership.

## 14. Business rules
User belongs to max 5 active groups; each group max 5 members; group starts with creator and supports small group 2–5. Invite valid 24 hours. Every member can view/copy code/members. Only admin rotates or kicks; self-kick forbidden. Leaving/kicking unshares that person's GROUP expenses and deletes reactions; if <=1 remains group soft-deletes; if admin leaves with >=2, server promotes by joined_at ASC then user_id ASC.

## 15. Data requirements
Group list id/name/myRole/memberCount. Detail adds inviteCode/inviteExpiresAt/members with userId/displayName/avatarUrl/role/joinedAt. Never persist invite code in logs/analytics. Client cache is invalidated on membership change.

## 16. API integration requirements
API-GRP-01 POST `/api/v1/groups`; 02 GET `/groups`; 03 GET `/groups/{groupId}`; 04 POST `/groups/join`; 05 POST `/{groupId}/invite/rotate`; 06 POST `/{groupId}/leave`; 07 DELETE `/{groupId}/members/{userId}`. Use exact schemas/errors; no invite endpoint or contract changes.

## 17. Loading state
Initial list/detail, create/join submit, rotate, leave and kick have scoped pending states. Disable duplicate mutation for same action. Preserve form input on retry where safe; after membership mutation invalidate stale detail/feed/analytics immediately.

## 18. Empty state
No groups -> Figma-defined group empty state. Do not invent join/create CTA placement; use only actions shown in Figma. Empty members is not expected for active group, but if returned show a data error/reload rather than fabricated state.

## 19. Success state
Create/join returns group data and refreshes list/detail; copy indicates copied code; rotate shows new code and expiry; leave routes to list; kick updates member list. Group soft deletion returns user to group list. Exact toast/route is Figma-dependent.

## 20. Error state
Map `USER_GROUP_LIMIT_EXCEEDED`, `GROUP_MEMBER_LIMIT_EXCEEDED`, `GROUP_INVITE_EXPIRED`, `ALREADY_GROUP_MEMBER`, `FORBIDDEN_GROUP_ADMIN_ONLY`, `CANNOT_KICK_SELF`, `NOT_GROUP_MEMBER`, and `RATE_LIMITED`. On membership denied clear protected group data. Retry network/5xx; do not locally fake a successful role/member change.

## 21. Permission requirements
No OS permission for group membership. Clipboard is OS/app service, no runtime permission normally required. Whether native share sheet is used to send codes is not documented; do not add it until Figma/product approval.

## 22. Navigation behavior
Pass groupId for detail/feed. Create/join success destination follows Figma. Leave/kick/soft-delete returns from invalid group routes and clears FE-SCR-05/07 group data. Back and confirmation sheet behavior remains unverified.

## 23. Internationalization requirements
Group labels, role names, invite expiry, errors and success states use vi/en keys. Invite code and identifiers remain unchanged. Avoid exposing raw API messages.

## 24. Accessibility requirements
Announce group/member counts and role; copy-code button has explicit label/result; admin action menus and confirmation dialogs have logical screen-reader order; touch targets, contrast and 200% text requirements apply.

## 25. Edge cases
Expired invite, invalid code, full group/user cap, already member, rotated code while details open, concurrent join/leave/kick, admin leaves and role transfer, group soft-deleted at <=1, self-kick, network lost after mutation, membership removed while feed/analytics route is active.

## 26. Acceptance criteria
UI role state derives from API; each endpoint matches contract; caps/expiry/server errors are surfaced; invite copy returns exact code; admin-only actions guarded client and server; leave/kick invalidates access and dependent cache; no stale private/group content remains.

## 27. Dependencies on other features
FE-SCR-01 auth; FE-SCR-04 group sharing choices; FE-SCR-05 feed; FE-SCR-07 group analytics. Recommended order 2 after session foundation.

## 28. Implementation notes
Use shared API client and group repository; do not replicate role rules only in UI. Clipboard/share integrations are platform adapters only if approved. Treat group closed/deleted response as authoritative.

## 29. Unresolved questions
Figma route hierarchy/empty states/action sheets/confirmation behavior; group name validation if endpoint docs lack it; whether invite is copy-only or OS-share; exact role/expiry visual treatment and success destinations.

