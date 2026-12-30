# FE-SCR-01: Authentication and Tier 2 consent

> Status: implementation specification draft derived from repository contracts. Figma-specific details are pending access and must be reconciled before visual/flow sign-off. No API changes are proposed.

## 1. Feature overview

Entry authentication for the mobile app, account recovery/verification, and the optional consent setting for sending original receipt images to the backend's Tier 2 multimodal OCR path.

## 2. Figma references

- File: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1)
- Feature catalogue label: Authentication and Tier 2 consent.
- Frame/component/node IDs and prototype links: **not inspected — connector not connected**. The screen list below comes from project docs and is not a claim about Figma frame names. Map actual Figma frames, variants and flows before implementation sign-off.
- Contract and requirement anchors: see linked requirements and endpoints below.

## 3. Screen list

Documented scope: sign-in/register form, Google sign-in, email verification/resend, forgot/reset password, and Tier 2 consent presentation. Exact frame list is unverified.

## 4. User flow

Guest opens app → register/login or Google → handle email-verification gate where required → successful session enters authenticated app. Recovery: forgot password → email request → reset with one-time token. The documented FE-SCR-01 consent modal and FE-SCR-08 profile setting update the same `acceptTier2Consent` value. Whether the modal repeats after a prior decision is not specified and requires Figma/product confirmation.

## 5. UI requirements

Email/password form (password <=72 bytes per requirements); Google Sign-In; verification and recovery states; consent explanation that Tier 2 sends original image while Tier 1 sends cleaned/masked text. Show validation, disabled/submitting, service/network failure, verification required, success, and consent saved states. Do not imply Tier 2 always runs.

Follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md). Apply the existing accessibility and QA requirements; preserve exact Figma appearance after access.

## 6. Business logic

Unverified LOCAL accounts cannot receive JWT on register and receive `AUTH_EMAIL_NOT_VERIFIED` on login. Account suspended is blocked. Refresh rotates with no server grace window; client must single-flight refresh. The FE-SCR-01 consent modal and FE-SCR-08 persistent setting represent the same `acceptTier2Consent` state and both use API-IAM-07. Consent true records/retains timestamp; false clears it and cancels Tier 2 for queued jobs; Tier 1 remains available.

## 7. API requirements

Use API-IAM-01 register, 02 login, 03 Google, 04 refresh, 10 verify, 11 resend, 12 forgot, 13 reset; API-IAM-07 for consent if this feature owns that control. Exact schemas/errors: endpoint specification and Postman collection. No contract changes.

References: [API endpoint specification](../04-api-and-events/02.endpoints-specification.md), [API conventions](../04-api-and-events/01.api-conventions-and-errors.md), [event contracts](../04-api-and-events/03.event-message-contracts.md). The API contract is immutable for this work.

## 8. Navigation requirements

Guest auth stack → authenticated app entry on success; recovery/verify screens return to sign-in or continue only according to backend result and verified Figma flow. The persistent authenticated consent entry belongs to FE-SCR-08; exact auth-modal dismissal/return transition requires Figma confirmation.

## 9. Shared components

Form field, password visibility toggle, inline validation/error, primary/secondary actions, loading state, consent explainer/modal, toast/banner; names and appearance to map from Figma.

## 10. Acceptance criteria

Successful login/register/Google routes only after contract permits session; unverified local account shows verification path; forgot/reset/verify use documented APIs; concurrent 401s make one refresh request and replay pending requests; consent changes persist via API and are reflected by subsequent profile read; errors remain recoverable without leaking tokens.

## 11. Test scenarios

Documented scenarios: valid/invalid email and password boundaries; unverified login; suspended user; Google cancellation/failure; expired/used verification or reset token; rate-limited resend; two parallel 401s trigger one refresh; consent enable/disable and offline/API failure. Do not run tests as part of this documentation task.

## 12. Dependencies and implementation order

Order 1: app shell/API client/secure token store/single-flight refresh first. Depends on backend IAM endpoints and Google SDK configuration. Exact Figma screen inventory, copy, consent-modal repeat behavior, and account recovery navigation are blockers.

## Open questions / blockers

- Figma frame names, exact screen count, visual variants, component names, and prototype edge cases require connected-file inspection.
- Source code, dependency versions, existing navigation/state/network/components, and native project configuration are absent from this repository snapshot; implementation-level reuse and compatibility remain unknown.
- Resolve only against existing project/API docs or product/design confirmation. Do not fill gaps with new API fields, business rules, or invented UI states.

## Liên kết tài chính cá nhân

Xóa cache tài chính khi phiên kết thúc.
