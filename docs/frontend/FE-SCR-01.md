# FE-SCR-01 — Authentication and Tier 2 Consent

> Source of truth: IAM requirements and API contract. Figma frame details cannot be verified in this session because the Figma connector is unavailable. No API changes are proposed.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name
`FE-SCR-01` — Đăng nhập & Consent LLM.

## 2. Feature overview
Guest account registration, email/password and Google login, email verification/resend, password recovery/reset, token refresh entry behavior, and the documented Tier 2 consent modal.

## 3. Business purpose
Establish a verified, secure user session and explain/record optional consent for sending original receipt images to Tier 2 multimodal OCR. Tier 1 text-only and manual entry remain available without Tier 2 consent.

## 4. Scope
- Register/login with email/password; Google sign-in through the approved SDK.
- Verify email, resend verification, request/reset password.
- Show the consent modal specified in screen catalog and persist the one shared `acceptTier2Consent` state via API-IAM-07. FE-SCR-08 is the persistent settings entry to the same state.
- Secure token storage, serialized refresh, auth gating and session errors.

## 5. Out of scope
Profile editing, FCM device settings, account deletion (FE-SCR-08), group/expense business features, and any new identity endpoint/provider.

## 6. Preconditions
Guest routes do not require a session. Login/signup/recovery require network. Google SDK client IDs and redirect configuration must be supplied by the project owner. Secure Keychain/Keystore storage and shared HTTP client are foundation dependencies.

## 7. Entry points
Cold start without a valid session or after logout/session revocation; app login/register affordance; email verification/reset link through a native/web deep-link adapter. Exact frames and deep-link scheme for auth are unverified.

## 8. User flow
Guest → register/login or Google → local account registration shows verification-required state (registration does not issue JWT) → verify one-time email token → login. Login success stores tokens and enters authenticated app. Forgot password sends a generic response → reset via one-time token → user logs in again. Consent modal and FE-SCR-08 setting update the same profile value; exact display/repeat timing is unresolved.

## 9. Screen structure
Documented screen label is `Đăng nhập & Consent LLM`. It covers login/register, Google, verification/resend, forgot/reset, and consent modal. Whether these are separate frames, tabs, or in-place states is not known. Do not invent frame names or a route stack.

## 10. UI component breakdown
Shared `AppScreen`, `Button`, `TextField`, `InlineNotice`/`ErrorState`, `LoadingState`, and shared dialog/consent presentation per [COMPONENT-INVENTORY.md](COMPONENT-INVENTORY.md). Google control and auth-specific forms are feature-owned. Use approved Figma variants.

## 11. Component behavior
Fields are controlled and expose translated validation/accessibility text. Password visibility toggle changes display only. Submit controls prevent repeated requests while pending. Consent explains Tier 2 original-image processing; controls represent current API/profile state, not a separate local setting.

## 12. User interactions
Register -> API-IAM-01, success shows “check email” state; no token/session navigation. Login -> API-IAM-02; success persists token and routes authenticated. Google -> API-IAM-03 with SDK ID token/optional nonce; cancellation stays on auth. Verify -> API-IAM-10, valid token shows verified state; resend -> API-IAM-11 generic success. Forgot -> API-IAM-12 generic 200; reset -> API-IAM-13 then login. Consent change -> API-IAM-07 and update displayed state only on success; retry same explicit choice after failure.

## 13. Input fields and validation rules
Register: email, password, displayName as API-IAM-01 specifies; password UTF-8 length 8..72 bytes. Login: email/password; do not transform password. Reset: token and newPassword 8..72 UTF-8 bytes. Verify/reset tokens must come from documented link flow and never be logged. Email normalization is server lowercase; client may validate format but cannot claim uniqueness. Display name length follows API-IAM-07 1..100 only when edited. No other client-only constraints are established.

## 14. Business rules
Unverified LOCAL registration receives no JWT; login returns `403 AUTH_EMAIL_NOT_VERIFIED`. Suspended users are blocked. Resend rate limit is 3/15 minutes; forgot-password also 3/15 minutes and always returns generic 200. Verification token is one-use, 24h; password reset token one-use, 15m. Reset revokes prior sessions. Refresh token rotation has no grace window; parallel 401s must produce exactly one refresh request. Consent false clears Tier 2 permission for queued work; Tier 1 remains available.

## 15. Data requirements
Auth response may contain accessToken, refreshToken, user profile/role/status and verification/consent timestamps per contract. Persist tokens only in secure storage. Do not place tokens/passwords in route params, logs, analytics, crash metadata, or ordinary preferences. Profile/current consent comes from API-IAM-06/API-IAM-07.

## 16. API integration requirements
API-IAM-01 register; 02 login; 03 Google; 04 refresh; 07 profile/consent; 10 verify; 11 resend; 12 forgot; 13 reset. Use exact paths, payloads, envelope and errors from [API specification](../04-api-and-events/02.endpoints-specification.md). Map error codes such as `AUTH_INVALID_CREDENTIALS`, `AUTH_EMAIL_NOT_VERIFIED`, `AUTH_ACCOUNT_SUSPENDED`, `AUTH_RATE_LIMITED`, `AUTH_ACTION_TOKEN_INVALID`, and `AUTH_TOKEN_REUSE_DETECTED`; no new endpoint/field.

## 17. Loading state
Each submit has scoped pending state; disable duplicate submit and keep entered non-secret fields. Refresh is shared single-flight. Never show a successful auth state until valid success response and secure token persistence both complete.

## 18. Empty state
Empty form is the initial form state, not a data-list state. Do not add a separate empty-state illustration/action unless Figma shows it.

## 19. Success state
Registration/resend/forgot show contract-safe confirmation without disclosing account existence. Verified email confirmation is distinct from authenticated session. Login/Google success enters authenticated app. Reset success directs the user to sign in. Consent success reflects the response/profile.

## 20. Error state
Translate documented errors. Invalid credentials do not reveal which credential is wrong. Rate limit includes a translated wait instruction only if retry timing is known from API response; otherwise avoid invented countdown. Network/5xx permits retry. Suspended/unverified/token-invalid errors route to documented recovery choices. Refresh reuse/expiry clears session and returns to guest auth.

## 21. Permission requirements
No OS permission is required for email/password auth. Google SDK may invoke platform account UX; exact SDK consent prompts are provider-controlled. No notification permission in this feature.

## 22. Navigation behavior
Guest auth routes are gated from authenticated content. Successful auth resets to authenticated entry. Verification/recovery return edges and auth deep-link handling must follow Figma; tokens are consumed by auth adapter, not ordinary navigator params. Logout/deletion return to this feature after clearing private state.

## 23. Internationalization requirements
All copy and accessibility strings use `vi`/`en` keys. Keep translation resources synchronized. Do not translate technical API codes in transport; map them to localized messages. See [I18N-SPECIFICATION.md](I18N-SPECIFICATION.md).

## 24. Accessibility requirements
VoiceOver/TalkBack labels/roles, focus order through validation, 44x44pt/48x48dp targets, >=4.5:1 text contrast, and 200% scaling. Associate field errors with their fields; announce async submit outcomes.

## 25. Edge cases
Email already exists; invalid password byte length including multibyte characters; verification/reset expired, used, or malformed; rate limiting; Google cancellation/invalid token; account takeover/suspended state; multiple parallel 401s; secure-store write failure; refresh token reused; network loss before/after server accepted request.

## 26. Acceptance criteria
API behaviors and statuses above are represented; no session is created from unverified local registration; successful login token pair is stored securely; 5 concurrent expired-token requests produce one refresh call and replay; invalid refresh clears session; consent writes one API-backed state; recovery responses do not enumerate accounts; all states have vi/en copy.

## 27. Dependencies on other features
Foundation network/session/storage/navigation; FE-SCR-08 shares profile consent and logout/account lifecycle; all authenticated features depend on its guard and refresh behavior.

## 28. Implementation notes
Use a repository/datasource over shared HTTP client; keep token serialization centralized. Auth deep links must avoid exposing token values to logs/navigation history. Do not implement app-role authorization solely as a client check.

## 29. Unresolved questions
Figma frames/route edges, consent modal repeat timing and dismissal behavior, auth deep-link scheme/provider configuration, exact password field UX, and exact Figma styles remain unverified. Repository has no mobile source/package manifest to identify current libraries.

## Liên kết tài chính cá nhân

Xóa cache tài chính khi phiên kết thúc.
