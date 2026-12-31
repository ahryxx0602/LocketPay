# LocketPay Mobile Frontend Implementation Plan

> Status: contract-grounded draft. The supplied Figma file is not readable in this session because the Figma connector is not connected. This plan does not claim to have inspected Figma frames, components, or prototype flows. Figma-specific references and visual details are explicitly pending verification. Do not treat this draft as final design sign-off.

## Scope and repository findings

- Target: React Native + TypeScript mobile app, feature-first under `mobile/src/core/` and `mobile/src/features/`; native iOS Share Extension (Swift) and Android `ACTION_SEND` support are part of the architecture.
- Repository currently contains documentation and skills only. No `mobile/`, `admin-web/`, package manifest, native project, or existing reusable source components/dependencies were found. Therefore reuse and migration estimates cannot be established from code.
- API methods, paths, payloads, envelopes, errors, headers, auth semantics, and state transitions are fixed by `docs/04-api-and-events/`; these specifications do not propose contract changes.
- Figma link: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame names, node IDs, design component names, screen variants, and exact prototype transitions are **not verified**. Each feature file reserves a Figma verification section.

## Source of truth

- `AGENTS.md`; `.agents/skills/frontend-architect/SKILL.md`; `.agents/skills/doc-framework-architect/SKILL.md`; `.agents/skills/implementation-reviewer/SKILL.md`.
- `docs/06-frontend-architecture/01..05`, `docs/04-api-and-events/01..03`, `docs/05-architecture-fsm/02` and `04`, and business requirements `docs/01-business-requirements/02..05`.
- Endpoint details must be taken from `docs/04-api-and-events/02.endpoints-specification.md`, not inferred from this plan.

## Shared architecture and UI rules

- Feature-first React Native TypeScript; shared HTTP client with `ApiResponse<T>` handling, cancellation, UUID v4 idempotency keys, and single-flight refresh. Persist access/refresh tokens only in Keychain/Keystore-backed secure storage.
- Keep platform capture/OCR/media adapters behind core interfaces. Camera/library/share intake is mobile-side; on-device OCR extracts text; server APIs still own upload authorization, OCR job orchestration, persistence, and confirmation. Keep Swift Share Extension and Kotlin share intent native where required.
- Follow `FE-DS-01..03`: Emerald `#10B981`, Indigo `#6366F1`, Slate `#64748B`, white/light and dark surfaces as documented, Red `#EF4444`, Amber `#F59E0B`; Inter/SF Pro; tabular VND (`55.000 ₫`); six categories `FOOD`, `GROCERY`, `BILLS`, `TRANSPORT`, `SHOPPING`, `OTHER`; five documented reactions. Exact Figma token values and mappings remain pending.
- Responsive/accessibility validation: use the logical-window classes and device matrix in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md), plus VoiceOver/TalkBack, contrast >= 4.5:1, targets >=44x44pt / 48x48dp, and 200% text scaling; support iOS 15+ and Android API 26+.
- Standard request UI states: initial loading, refresh/loading, empty, recoverable network/server error with retry, success/updated, and permission-denied where applicable. Keep copy and layout aligned to Figma after connector access.

## API and cross-feature dependencies

| Feature | Contract groups | Main dependencies |
|---|---|---|
| FE-SCR-01 | API-IAM-01..04, 10..13; API-IAM-07 for consent | Secure session/client, Google SDK, email verification/reset flows |
| FE-SCR-02 | API-OCR-01..02; API-EXP-01 for no-text manual image branch | FE-SCR-01 session; native camera, image picker, share extension/intent, metadata validator, media/OCR and on-device image-labeling adapters |
| FE-SCR-03 | API-OCR-03..04; API-EXP-01,03,04 | FE-SCR-02; session; polling/FCM; expense form validation |
| FE-SCR-04 | API-EXP-02,05..07 | Confirmed expense and group membership for visibility actions; shared expense model |
| FE-SCR-05 | API-FEED-01..03 | FE-SCR-06 membership and FE-SCR-04 shared confirmed expense; FCM refresh |
| FE-SCR-06 | API-GRP-01..07 | Auth/session, native clipboard/share capability as presented by verified design |
| FE-SCR-07 | API-EXP-08..09 | Session, expense data; group membership for group tab |
| FE-SCR-08 | API-IAM-05..09 | Session, profile cache, FCM device registration; account deletion invalidates other feature state |

## Recommended implementation order

1. **Platform foundation and FE-SCR-01**: app shell, secure session, API envelope/error handling, serialized refresh, navigation/auth gates. The account profile entry in FE-SCR-08 can use these primitives.
2. **FE-SCR-06**: group membership and management APIs, required before group sharing, feed, and group analytics.
3. **FE-SCR-02**: media pipeline and native intake. Start native POCs early because Share Extension memory, App Group/deep link, WebP, and OS support are high-risk gates.
4. **FE-SCR-03**: OCR lifecycle, detail/image retrieval, polling, retry, confirm and manual entry.
5. **FE-SCR-04**: personal history, edits, visibility and soft delete.
6. **FE-SCR-05**: feed pagination, reactions, FCM-driven refresh.
7. **FE-SCR-07**: personal/group monthly analytics.
8. **FE-SCR-08**: profile settings, logout and deletion UX; profile fetch and session cleanup primitives are implemented earlier with foundation.

Parallel work: native POCs can run alongside session work; FE-SCR-06 UI can proceed once API contract models/navigation are agreed, while media platform validation proceeds independently. Do not start dependent group visibility/feed integration until membership behavior is implemented.

## Blockers and decisions before implementation sign-off

1. **Figma unavailable**: connect the Figma integration and inspect all pages, component variants, frames, annotations, prototype links, and responsive/accessibility states. Populate each feature's Figma references and confirm exact screen inventory. This is the main blocker to preserving the completed design and flow.
2. **No source code**: repository has no app project/manifests, so dependencies, existing component reuse, navigation/state/data libraries, build configuration, and native bridge compatibility cannot be assessed.
3. **Native POC gates**: iOS Share Extension App Group/file handoff/cold-warm launch and <120 MB RAM; Android `ACTION_SEND`; WebP output `<2 MB`, max edge 1600 px; supported formats and OCR output <=16,384 UTF-8 bytes; FCM silent delivery across lifecycle/network interruptions. Validate against documented acceptance criteria before committing architecture.
4. **Image metadata validation contract**: latest leader task requires allow labels `food`, `bill`, `receipt`; metadata carrier/schema, normalization, multiple-label rule, compression provenance, server transport/validation and error mapping are absent from repository/API docs. FE-SCR-02 records a provisional client fail-closed gate. Backend independently validating this gate cannot be implemented safely without an approved existing-contract mapping or an approved API contract change; neither is made here.
5. **API detail verification**: endpoint contracts exist in docs, but implementation must verify each required request/response/error case against endpoint docs and Postman collection. No endpoint or response field is added here. Confirm missing user-visible copy or UI behavior with product/design rather than inferring.
6. **Potentially platform-sensitive requirements**: Google Sign-In, native share extensions/intents, secure storage, push notifications, image compression/OCR require native configuration and device validation. The repo has no source to establish compatibility today.

## Feature summary

| ID | Feature | Critical deliverable |
|---|---|---|
| FE-SCR-01 | Authentication and Tier 2 consent | Secure session and guest/auth flows |
| FE-SCR-02 | Capture and share receipt | Native intake, local OCR, WebP, S3 upload and OCR submission |
| FE-SCR-03 | OCR review and manual expense | Poll/retry/confirm and manual create |
| FE-SCR-04 | Personal expense history | List, edit, visibility and soft delete |
| FE-SCR-05 | Group feed | Feed pagination and reactions |
| FE-SCR-06 | Group management and invites | Group lifecycle, invite code and membership actions |
| FE-SCR-07 | Expense analytics | Monthly personal/group summaries |
| FE-SCR-08 | Profile and account lifecycle | Profile, consent, logout, deletion |

## Luồng tài chính cá nhân trên Mobile

Giữ nguyên các mã 09–11 cho Admin Web. Thực hiện hồ sơ và sổ trước, sau đó nối ngân sách, báo cáo và cảnh báo. Mọi màn hình yêu cầu phiên chủ sở hữu.

| Màn hình | Phạm vi | Điều hướng |
|---|---|---|
| [FE-SCR-12](FE-SCR-12.md) | Hồ sơ tài chính và dòng thu | Từ hồ sơ hoặc bước thiết lập, quay lại mục tiêu. |
| [FE-SCR-13](FE-SCR-13.md) | Danh sách mục tiêu | Từ thống kê cá nhân, mở tạo mới hoặc chi tiết. |
| [FE-SCR-14](FE-SCR-14.md) | Tạo mục tiêu | Từ danh sách, mở chi tiết sau 201. |
| [FE-SCR-15](FE-SCR-15.md) | Chi tiết và tiến độ | Từ danh sách bằng goalId, mở sổ, báo cáo hoặc ngân sách. |
| [FE-SCR-16](FE-SCR-16.md) | Phân tích chi tiêu | Từ chi tiết bằng goalId hoặc analysisId, mở ngân sách nháp. |
| [FE-SCR-17](FE-SCR-17.md) | Ngân sách tháng | Từ báo cáo hoặc chi tiết bằng budgetId, trở về chi tiết sau duyệt. |
| [FE-SCR-18](FE-SCR-18.md) | Sổ tích lũy | Từ chi tiết bằng goalId, làm mới tiến độ khi trở lại. |

## Phạm vi Admin Web

Giữ FE-SCR-09..11 trong admin-web. Bổ sung chỉ số tháng, cấu hình và reset quota AI tài chính theo [màn hình quản trị](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-09). Không chia sẻ cache phiên hoặc dữ liệu cá nhân với mobile.

## Ngân sách và báo cáo theo tháng

Kiểm thử đổi mục tiêu, gửi vượt, xung đột phiên bản, hết hạn và mất mạng sau khi gộp yêu cầu. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
