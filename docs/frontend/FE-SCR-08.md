# FE-SCR-08 — Profile and Account Deletion

> Contract-grounded specification. Exact profile Figma frames are not accessible. The app-wide language switch is required by shared i18n spec, but its route owner/location is not assigned here without Figma confirmation.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name
`FE-SCR-08` — Hồ Sơ & Xóa Tài Khoản.

## 2. Feature overview
Load/update owner profile and Tier 2 consent, register FCM device, log out, and permanently delete the user's account through documented API.

## 3. Business purpose
Give users control of profile, optional original-image OCR consent, session/device lifecycle, and in-app account deletion.

## 4. Scope
API-IAM-05 logout; 06 profile read; 07 profile/consent patch; 08 device registration; 09 account delete with two-step confirmation UX as current screen catalog says. FE-SCR-01 consent modal and this profile setting are the same API-backed consent state.

## 5. Out of scope
Editing credentials, changing auth provider, admin operations, data export, restoring deleted account, or syncing locale preference to backend.

## 6. Preconditions
Signed-in owner for profile/device/logout/delete. Profile is refreshed on cold start via API-IAM-06. Do not expose SYSTEM_ADMIN self-delete through user flow; API rejects it.

## 7. Entry points
Authenticated profile/settings entry per screen catalog. Language setting owner is unresolved and must be assigned from Figma; do not place it here solely by assumption.

## 8. User flow
Cold start validates/restores session and loads profile. User edits displayName/avatar/consent → save via API-IAM-07. FCM token available → register via API-IAM-08 per platform lifecycle. Logout -> API-IAM-05 -> clear local session/cache -> FE-SCR-01. Account delete -> two explicit confirmations per catalog -> API-IAM-09 -> clear tokens/devices/cache -> FE-SCR-01.

## 9. Screen structure
Profile/settings, consent, logout, two-step delete confirmation. Exact frames, fields, modal structure and language setting location are Figma-dependent and unverified.

## 10. UI component breakdown
Shared `AppScreen`, `TextField`, `Button`, `Dialog`/`BottomSheet`, `LoadingState`, `ErrorState`; feature-owned profile header/form, consent control/explainer and deletion confirmation. Reuse common form/error semantics.

## 11. Component behavior
Display current server profile; preserve unsaved edits on recoverable failure. Consent switch reflects server state; update only after API success or show pending state. Destructive action requires the documented two explicit confirmations. Clear sensitive caches after successful logout/delete.

## 12. User interactions
Open profile -> API-IAM-06. Save profile/consent -> API-IAM-07. Register/refresh FCM token -> API-IAM-08. Logout -> API-IAM-05 with refreshToken and optional fcmToken. Delete -> confirmation steps then API-IAM-09; cancel at either step makes no request. A 204 empty response is success.

## 13. Input fields and validation rules
`displayName` 1..100 characters; `avatarUrl` must satisfy HTTPS allowlist if editable. `acceptTier2Consent` boolean. FCM `platform` exactly IOS or ANDROID; token comes from FCM SDK, not free-form user input. No additional client validation beyond schema and user-friendly checks.

## 14. Business rules
Consent true sets/retains timestamp; false clears it and immediately disables Tier 2 for queued work; Tier 1 masked text remains available. Logout revokes current refresh token and deactivates supplied device token. Delete anonymizes account, leaves groups/unshares expenses, deletes reactions, revokes tokens/devices, increments token version and returns 204. SYSTEM_ADMIN delete is forbidden.

## 15. Data requirements
Profile response fields include id/email/displayName/avatarUrl/authProvider/systemRole/status/emailVerifiedAt/tier2MultimodalConsentAt per IAM API. Store locale preference locally per shared i18n rules only; never add it to profile API payload. FCM raw token is sensitive and must not be logged.

## 16. API integration requirements
API-IAM-06 GET `/api/v1/users/me`; 07 PATCH `/api/v1/users/me`; 08 PUT `/api/v1/users/me/devices`; 05 POST `/api/v1/auth/logout`; 09 DELETE `/api/v1/users/me`. Use exact contracts; API-IAM-09 returns 204 no body. No API change for app locale.

## 17. Loading state
Profile initial load, save, device registration where surfaced, logout and delete have pending feedback. Prevent duplicate submits. Do not erase account state before logout/delete server outcome unless session has become invalid; on successful destructive operation, clear all local authenticated state.

## 18. Empty state
Profile is not a collection. Missing optional avatar renders Figma-defined fallback; missing profile response is an error/re-auth state, not an empty profile.

## 19. Success state
Profile reflects API-IAM-07 returned user. Logout clears session and enters FE-SCR-01. Delete 204 clears sensitive local state and enters FE-SCR-01. Consent reflects response; exact toast/close behavior is Figma-dependent.

## 20. Error state
Map auth/session, validation, suspended, network and server errors. Delete `CANNOT_DELETE_SYSTEM_ADMIN` blocks with translated message. If logout network fails, follow API/session policy and do not claim server revocation. A 204 delete has no body to parse. Protect profile cache from stale account state.

## 21. Permission requirements
FCM token registration depends on OS notification permission and platform token availability; exact permission timing is not specified. Do not block profile editing/deletion if notifications are denied. No other OS permissions.

## 22. Navigation behavior
Profile route is authenticated. Logout and successful delete reset navigation to guest FE-SCR-01 and remove private route history. Consent modal is also present in FE-SCR-01 but must bind to this same state. Language setting navigation remains unassigned pending Figma.

## 23. Internationalization requirements
All profile labels, consent explanations, destructive confirmation, errors and accessibility text use vi/en translation keys. Locale preference is app-local and must not be included in API-IAM-07.

## 24. Accessibility requirements
Explain consent impact in accessible text; destructive confirmations identify consequence and provide separate cancel/confirm controls; secure screen reader focus; meet touch, contrast and 200% text scaling rules.

## 25. Edge cases
Expired session on cold start; token refresh race; API profile unavailable; avatar URL rejected; FCM token rotates or transfers between accounts; notification denied; logout response lost; account deletion response 204; deletion races with group/feed operations; stale cache after account switch.

## 26. Acceptance criteria
Profile data matches API; edits validate and persist only on response; one consent state across FE-SCR-01/08; device registration uses platform enum; logout/delete clear local secrets and private state; delete requires two confirmations and handles empty 204; locale does not alter API contract.

## 27. Dependencies on other features
FE-SCR-01 session/auth; all feature caches/navigation for reset; FCM platform service. Persistent profile/settings implementation recommended order 8, while profile fetch/session primitives are foundation work.

## 28. Implementation notes
Use secure storage for tokens and local preference storage for locale. Clear app caches using centralized session reset. Never retain invite/expense/private data after user logout/deletion. Keep delete confirmation distinct from ordinary logout.

## 29. Unresolved questions
Figma frame names, exact two-step delete copy/actions, permission request timing, language-setting route owner, consent modal repeat timing, profile avatar editing availability, and current FCM SDK configuration. No mobile source/package manifest exists for dependency review.

## Liên kết tài chính cá nhân

Mở [Hồ sơ tài chính](FE-SCR-12.md). Consent tài chính độc lập OCR.
