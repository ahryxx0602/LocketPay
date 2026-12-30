# FE-SCR-07 — Expense Analytics

> Contract-grounded specification. Figma chart and navigation details are unavailable. Do not invent chart types, aggregation, or API fields.

Figma source: [LocketPay Mobile Product Design](https://www.figma.com/design/hJFmfZ6skNWTgQnUUIYusX/LocketPay-%E2%80%94-Mobile-Product-Design?node-id=3-3&t=jDLDWQTSXT2g9Vho-1). Frame/node IDs and prototype edges for this feature remain unverified.

Implementation must follow [DESIGN-SYSTEM](DESIGN-SYSTEM.md), [ARCHITECTURE](ARCHITECTURE.md), [NAVIGATION-FLOW](NAVIGATION-FLOW.md), [COMPONENT-INVENTORY](COMPONENT-INVENTORY.md), [I18N-SPECIFICATION](I18N-SPECIFICATION.md), and [UI-CONSISTENCY-RULES](UI-CONSISTENCY-RULES.md).

## 1. Feature ID and name
`FE-SCR-07` — Thống Kê Chi Tiêu.

## 2. Feature overview
Show monthly personal or group expense totals with category breakdown for the six documented categories.

## 3. Business purpose
Help owners and group members review confirmed spending in a defined month without recomputing authoritative totals on device.

## 4. Scope
Personal API-EXP-08 and group API-EXP-09; context selection Personal/Group; `YYYY-MM` selection; chart/summary from response; loading/empty/error behavior.

## 5. Out of scope
Budgeting, forecasts, debt/split calculations, export, custom date ranges, modifying expenses, or showing admin OCR usage/cost data.

## 6. Preconditions
Signed-in owner; group context requires current membership. Initial month default is not specified in source docs/Figma and must be confirmed. API month always uses `Asia/Ho_Chi_Minh` boundaries.

## 7. Entry points
Authenticated app analytics entry; exact tab/bar position is not available. Group context must be selected through a documented member group route/control, not guessed.

## 8. User flow
Open analytics → choose Personal or Group → select month → call matching endpoint → render server totals/category breakdown → change selection/month and refetch. Group membership denial clears group report and returns to valid group context.

## 9. Screen structure
Catalog specifies personal/group tabs, month `YYYY-MM`, category chart. Chart type, legend placement, group selector, drill-down, and empty frame are not verified from Figma.

## 10. UI component breakdown
Shared `Tabs`/`SegmentedControl`, `MonthSelector`, `VndAmount`, `CategoryLabel`, chart container/legend (visuals from Figma), `LoadingState`, `EmptyState`, `ErrorState`. Chart library is not selected because source manifest is absent.

## 11. Component behavior
Selection state controls which endpoint is called. Chart uses API totals as source of truth, labels categories via i18n, and exposes an accessible summary. Chart must not conceal zero/missing categories or misrepresent currency.

## 12. User interactions
Select Personal -> GET API-EXP-08; select Group -> GET API-EXP-09 with groupId; select month -> validate `YYYY-MM` then refetch. Rapid changes cancel/ignore stale reads. Retry repeats same read with same parameters; no mutation actions.

## 13. Input fields and validation rules
Month must match `^\d{4}-(0[1-9]|1[0-2])$`; invalid input is prevented or translated to `INVALID_MONTH_FORMAT` state. `groupId` must be a current membership group. Category codes exactly FOOD/GROCERY/BILLS/TRANSPORT/SHOPPING/OTHER.

## 14. Business rules
Only CONFIRMED and undeleted expenses count. Personal stats include owner's PRIVATE and GROUP expenses. Group stats include only GROUP expenses for that group and require membership. Month period is `Asia/Ho_Chi_Minh`, converted by backend to `[startUtc,endUtc)`.

## 15. Data requirements
Response includes month, currency VND, totalAmount and byCategory entries `{category,amount,count}` per API. Preserve numeric values; locale-format only for display. Missing category entries must not be treated as an API-defined zero unless contract says so.

## 16. API integration requirements
API-EXP-08 GET `/api/v1/analytics/personal?month=YYYY-MM`; API-EXP-09 GET `/api/v1/analytics/groups/{groupId}?month=YYYY-MM`. Do not add client-derived query fields or alternate aggregation.

## 17. Loading state
Initial and selection/month refresh show busy state; keep current selection clear. Cancel/ignore stale requests so slower old month cannot overwrite newer result.

## 18. Empty state
If valid response has totalAmount zero or empty byCategory, render a no-spending state consistent with Figma. Exact zero/omitted semantics need API/Figma confirmation; don't infer zero from missing response.

## 19. Success state
Render total and category data from response for selected month/scope. No success toast required unless Figma shows it. Switching scope/month shows data matching selection only.

## 20. Error state
Translate `INVALID_MONTH_FORMAT`, `NOT_GROUP_MEMBER`, auth, network and server errors. Group membership failure invalidates group state; network retry uses current selection; no stale prior chart presented as current data.

## 21. Permission requirements
No OS permission. API group membership is authoritative; do not expose group analytics to non-members.

## 22. Navigation behavior
Context/month changes remain in analytics route. Any chart tap/drill-down destination is not documented; do not add it without Figma flow. Group loss returns to supported personal/group selection state.

## 23. Internationalization requirements
Use vi/en for labels, category names, month labels, errors and accessibility summaries. Format VND using shared rules; preserve `YYYY-MM` in API regardless locale.

## 24. Accessibility requirements
Chart has text summary and data values accessible without relying on color alone. Maintain 44x44pt/48x48dp controls, >=4.5:1, VoiceOver/TalkBack and 200% text scaling.

## 25. Edge cases
Month boundary and timezone, invalid month, no categories, partial categories, zero total, large VND values, rapid month/scope changes, stale response, group membership revoked, API timeout and chart layout at large font.

## 26. Acceptance criteria
Correct API and parameters are used; month boundaries follow documented timezone; only server totals render; stale responses do not overwrite; personal/group inclusion rules are honored; chart conveys all returned categories accessibly; vi/en and errors covered.

## 27. Dependencies on other features
FE-SCR-01 session, FE-SCR-06 membership for group scope, FE-SCR-03/04 expense data. Recommended order 7.

## 28. Implementation notes
Separate chart rendering from data loading and formatting. Do not select/install a chart library until actual source dependencies and Figma requirements are inspected. Avoid computing authoritative totals from history pages.

## 29. Unresolved questions
Default month; chart type/palette/legend and responsive layout; group selector behavior; tap/drill-down; API semantics for empty/omitted categories; Figma frames/components unavailable.

## Liên kết tài chính cá nhân

Từ thống kê cá nhân mở [Mục tiêu](FE-SCR-13.md). Không đặt điều hướng này trong thống kê nhóm.
