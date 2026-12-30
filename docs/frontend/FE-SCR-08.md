# FE-SCR-08: Profile and account lifecycle

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

Read/update the signed-in user's profile, manage Tier 2 consent, register the FCM device as specified, log out, and provide the documented two-step permanent account deletion UX.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: Profile and account lifecycle.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: profile/settings, display name update, Tier 2 consent, logout, account deletion. FCM token registration may be an app lifecycle behavior rather than visible screen; confirm design. The designated location for the app-wide language settings entry is unresolved until Figma inspection.

## 4. User flow

Cold start restores session and calls `GET /users/me` → profile shows current state → user edits displayName/consent; logout revokes session and clears local secrets; deletion requires two explicit confirmation steps then API request, token/device/local state cleanup and sign-in route.

## 5. UI requirements

Profile loading/error, edit/save validation, consent explanation/status, logout confirmation if shown, two-step destructive confirmation, pending/success/failure. Confirm exact copy and fields with Figma.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

displayName length 1–100; avatar URL is HTTPS allowlisted if supported in UI. The FE-SCR-08 consent setting edits the same `acceptTier2Consent` value exposed by the FE-SCR-01 consent modal; both use API-IAM-07 and must not maintain independent client states. Consent true/false maps to backend semantics; logout revokes refresh token/device. Account delete anonymizes/deactivates data and revokes sessions; client clears secure storage and all cached user data after success.

## 7. API requirements

API-IAM-06 GET me, 07 PATCH me, 08 PUT device, 05 logout, 09 DELETE me. Use API contract and its status/error semantics; do not assume response body for no-content operations. App-wide language preference is local and introduces no API change; its screen ownership is not specified here.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

Profile entry from authenticated app shell; logout/delete end session and return to FE-SCR-01. Other feature caches/queries must reset on account change.

## 9. Shared components

Profile header/fields, consent switch with explainer, save state, confirmation modal/stepper, destructive action styling, session cleanup utility.

## 10. Acceptance criteria

Cold start restores/validates profile; user changes persist only after API success; consent remains synchronized; FCM token lifecycle follows API spec; logout/delete clear tokens and private cached data; deletion cannot be triggered by one accidental tap; 204 deletion routes to sign-in.

## 11. Test scenarios

Scenario coverage: cold-start valid/expired session; profile fetch/update validation; consent enable/revoke; device token register/refresh/logout; logout offline/API failure; deletion cancel/confirm sequence; deletion success/no body; stale cached private data is cleared; session revoked elsewhere.

## 12. Dependencies and implementation order

Profile fetch and session cleanup primitives are foundation work (order 1); remaining screen/settings/logout/delete order 8. Depends on IAM API-IAM-05..09 and all feature cache invalidation. Exact destructive confirmation UX needs Figma.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.

## Liên kết tài chính cá nhân

Mở [Hồ sơ tài chính](FE-SCR-12.md). Consent tài chính độc lập OCR.
