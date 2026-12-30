# LocketPay Mobile Navigation and Flow Standard

## Authority

The final navigation graph is the approved Figma prototype plus documented business rules. Figma was not accessible during this review, so the map below records only transitions documented or required by FE-SCR specs. It is not a claim that the app has a particular tab layout, stack nesting, or frame structure. Do not implement unverified links as final behavior.

## Route registry (feature-level IDs)

These IDs are stable documentation references. Concrete React Navigation route names and navigator nesting must be chosen once by the frontend lead and mapped to these IDs; do not let feature contributors invent parallel names.

| Route ID | Feature | Minimum route data supported by documented API flow | Auth |
|---|---|---|---|
| `FE-SCR-01` | Authentication / recovery / verification | Email may be passed if needed; verification/reset tokens are handled by the auth deep-link adapter, not navigator params. Never pass passwords or raw auth tokens in route params. | Guest |
| `FE-SCR-02` | Capture / incoming shared image | Native file handle or transient handoff reference; no image bytes in navigation state | Signed-in for API submit |
| `FE-SCR-03` | OCR review / manual expense | `expenseId` for existing OCR expense; no ID for a new manual form | Signed-in |
| `FE-SCR-04` | Personal expense history | Optional `expenseId` only if verified Figma opens a detail/edit surface | Signed-in |
| `FE-SCR-05` | Group feed | `groupId`; opaque `nextCursor` is feature state, not deep-link input | Signed-in group member |
| `FE-SCR-06` | Group list/detail/join/manage | Optional `groupId` for detail; invite code only through documented join entry and not analytics/deep-link logging | Signed-in |
| `FE-SCR-07` | Analytics | `scope`, `month` (`YYYY-MM`), and `groupId` only for group scope, subject to exact API parameter contract | Signed-in; member for group scope |
| `FE-SCR-08` | Profile/account lifecycle | No sensitive route params | Signed-in |

The table defines data boundaries, not a promise that every field is a navigator parameter. Keep sensitive values out of URLs, analytics, logs, and navigation history.

## Documented transition map

```text
App launch
  ├─ no valid session / refresh failure → FE-SCR-01
  └─ valid session → authenticated app entry (exact shell/tab layout: Figma decision)

FE-SCR-01 ── successful authentication ──> authenticated app entry
FE-SCR-01 ── verify / forgot / reset ──> auth subflow (exact screens and return path: Figma decision)
FE-SCR-02 ── metadata gate passed, OCR text found, OCR request accepted ──> FE-SCR-03 (expenseId)
FE-SCR-02 ── metadata gate passed, no OCR text, on-device image labeling confidence >=0.70 ──> FE-SCR-03 manual-entry path with category suggestion (per existing screen catalog)
FE-SCR-02 ── missing/invalid/unsupported metadata ──> remain in intake with blocked-image feedback; no upload (metadata failure policy is provisional fail-closed pending leader confirmation)
FE-SCR-03 ── manual create or OCR confirm ──> success destination (Figma decision)
FE-SCR-04 ── group visibility action ──> remains in history or group context (Figma decision)
FE-SCR-06 ── select group ──> FE-SCR-05 (groupId)
FE-SCR-05 ── feed item tap ──> no transition specified (Figma decision)
FE-SCR-07 ── select personal/group context ──> analytics content for selection
FE-SCR-08 ── logout or successful account deletion ──> FE-SCR-01; clear authenticated state
```

Arrows explicitly marked as decisions are not implementation requirements until verified.

## Shared navigation behavior

- Auth guard is centralized. Cold start reads secure session state and calls API-IAM-06 as documented; refresh failure clears authenticated state and routes to FE-SCR-01.
- No authenticated feature screen is reachable by guest route state. Backend authorization remains authoritative; route guards are not security boundaries.
- On logout/account deletion, clear tokens, user-specific in-memory state, caches, pending authenticated navigation, and sensitive route history before presenting FE-SCR-01.
- On membership loss, invalidate group detail/feed/group analytics state and prevent stale group routes from remaining usable.
- Native Share Sheet/Android ACTION_SEND is an external entry into FE-SCR-02. Preserve payload in a native-safe handoff and handle cold/warm app launch. Exact navigation when user is signed out is not defined by accessible docs and requires Figma/product decision.
- Back behavior, modal dismissal, tab persistence, deep-link scheme, and restoration after process death must match verified Figma/User Flow. Do not invent a navigation hierarchy.

## Navigation parameter rules

- Pass identifiers and documented primitive selections only. Load authoritative data from APIs after navigation.
- Do not pass API response objects, tokens, passwords, receipt image bytes, raw OCR text, or private expense content through route params.
- Validate route identifiers and membership before rendering protected detail. Treat cursor values as opaque transient feature state.
- Use typed route param definitions. Route changes that cross feature ownership require agreement from both feature owners and frontend lead.

## Unresolved navigation decisions

1. Figma connector is not connected: inspect actual routes, tabs, modal/sheet behavior, back paths, cold-start share route and all prototype edges.
2. Confirm the destination after successful manual expense/confirmation and after tapping a feed item.
3. Confirm whether authentication recovery and email verification are separate frames or in-screen states.
4. Confirm signed-out native share behavior and queued file handoff policy.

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

## Ngân sách và báo cáo theo tháng

Từ chi tiết mở báo cáo bằng analysisId, mở nháp bằng budgetId. Báo cáo hết hạn không tự gửi lệnh tạo. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
