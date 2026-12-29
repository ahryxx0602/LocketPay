# FE-SCR-06: Group management and invites

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

Create/list groups, join with invite code, inspect members/invite code, rotate invitation as group admin, leave, and remove a member as admin.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: Group management and invites.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: group list/create, group detail/members/invite code, join by code, admin rotate/kick, member leave. Confirm whether these are screens, sheets, or dialogs from Figma.

## 4. User flow

Authenticated user opens group area → list/create group or enter invite code to join → open group detail → copy/share invite code; GROUP_ADMIN may rotate invite or kick member; member/admin may leave. After leave/kick membership and shared expense visibility change per backend rules.

## 5. UI requirements

List loading/empty/error; create/join form validation; detail/member list; invite code visible to authorized member; copied feedback; admin-only controls; leave/kick confirmation and result; full group/member/invite expiry/capacity errors. Exact dialog behavior is Figma-dependent.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

User maximum 5 active groups; group has 2–5 members; invite code expires in 24 hours. All members can copy code. Only GROUP_ADMIN can rotate or kick and cannot kick self. Leaving/kicking revokes access and unshares that user's group expenses; if <=1 member remains group is soft-deleted; admin succession follows backend rules.

## 7. API requirements

API-GRP-01 create, 02 list, 03 detail, 04 join, 05 rotate invite, 06 leave, 07 kick. Use only documented payloads/errors; no invitation API beyond these contracts.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

Group list → group detail/feed; create/join flows return to group list/detail per verified Figma. Feed FE-SCR-05 and group analytics FE-SCR-07 depend on membership.

## 9. Shared components

Group row/card, member list/avatar, invite code panel/copy affordance, role badge, create/join form, admin action menu, confirmation dialog, capacity/expiry error.

## 10. Acceptance criteria

List/detail respect membership; create/join surfaces server constraint failures; invite copy works for members; rotate/kick controls are admin-only; leave/kick results refresh group and invalidate dependent feed/analytics state; no stale group data remains accessible after membership ends.

## 11. Test scenarios

Scenario coverage: 5-group cap; 5-member cap; expired/reused invite; duplicate membership; copy code; non-admin rotate/kick denied; self-kick blocked; admin and member leave; group closes at <=1; removed user's shared expenses disappear from feed.

## 12. Dependencies and implementation order

Order 2 after auth; required by FE-SCR-04 sharing, FE-SCR-05 feed, FE-SCR-07 group analytics. Native clipboard/share implementation only if supported by Figma flow and OS integration.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.

