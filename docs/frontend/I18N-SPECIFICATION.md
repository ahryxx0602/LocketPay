# LocketPay Mobile Internationalization Specification

## Supported locales and resolution

- The first release supports exactly two UI languages: Vietnamese (`vi`) and English (`en`). The user-facing language labels are `Tiếng Việt` and `English` (VI/ENG); use the locale codes `vi` and `en` in code and resources.
- On first launch, use the operating-system preferred locale if it resolves to `vi` or `en`; otherwise use Vietnamese (`vi`) as the project default.
- Persist an explicit user-selected locale in non-sensitive local application preferences. On subsequent launches, explicit choice takes precedence over OS locale.
- Users can switch languages through the language settings entry in the application. The app's language preference must be reachable from the designated settings surface; exact placement and visual control must follow Figma (the current feature docs do not identify its frame/placement).
- Language changes apply immediately across all screens without app restart and must not reset navigation, form state, authentication, or feature data.
- Language preference is local presentation state and does not require an API or backend contract change. Cross-device sync is not specified.

## Translation key conventions

- Every user-visible string must be a translation key: titles, labels, buttons, validation, errors, loading/empty/success copy, accessibility labels/hints, notifications shown in-app, and confirmation text.
- Use lowercase dot-separated keys grouped by feature and purpose:

```text
common.action.save
common.state.loading
auth.login.title
auth.validation.emailRequired
expense.ocr.failed.title
group.invite.copied
analytics.empty.title
profile.delete.confirmation.title
accessibility.reaction.select
```

- Key names express stable meaning, not English copy or screen coordinates. Use camelCase within a segment; do not encode translated text in keys.
- Keep `vi` and `en` key sets structurally identical. CI/development validation should report missing keys. In production, use the English resource as a fallback for a missing non-English key, report the missing key to diagnostics without user data, and never display a raw key to end users. If the English key is also missing, render a neutral safe fallback rather than a key or blank interactive control and treat the missing translation as a release defect.
- Translation values belong in locale resource files; do not build sentences by concatenating translated fragments. Use interpolation/plural rules supported by the chosen i18n library.
- Map API error codes to local translation keys. Do not show raw server messages or invent new server error codes.

## Resource structure

Use one JSON resource per locale, split into feature namespaces at runtime or composed from namespace files at build time. The canonical logical structure is:

```text
mobile/src/core/i18n/
  index.ts
  resources/
    vi/
      common.json
      auth.json
      capture.json
      expense.json
      feed.json
      group.json
      analytics.json
      profile.json
    en/
      common.json
      auth.json
      capture.json
      expense.json
      feed.json
      group.json
      analytics.json
      profile.json
```

Actual library and file-loading implementation is a foundation decision because no package manifest exists. Do not add competing i18n libraries per feature.

## Date, number and currency formatting

- Use locale-aware formatting APIs for user-facing dates and general numbers. Do not manually concatenate locale separators.
- Expense/analytics month selection and API values remain `YYYY-MM`; business period interpretation remains `Asia/Ho_Chi_Minh`, independent of UI locale/device timezone.
- Format VND using the documented design-system presentation and tabular numerals (example: `55.000 ₫`). Do not introduce a currency conversion or alternate currency.
- Format user-visible dates using the selected UI locale while applying `Asia/Ho_Chi_Minh` when displaying timestamps whose business date must match backend expense periods. Confirm exact date patterns with Figma.
- Keep raw numeric values for sorting/math; formatted strings are presentation only.

## RTL, accessibility, and content

- Vietnamese and English are left-to-right. Do not add RTL-specific navigation behavior in this scope.
- Translated accessibility labels and chart summaries are required. Emoji reaction identities remain the fixed documented values; labels should be translated.
- Ensure text expansion at 200% and across English/Vietnamese does not clip values or hide actions. Avoid hardcoded text widths.
- Do not translate API enum values, route IDs, category codes, event names, or identifiers. Translate their presentation labels.

## Ownership and review

Frontend lead owns locale setup and resource conventions. Feature owners add keys only under their feature namespace and include both locales in the same change. Shared namespace changes require coordination. Review new copy against Figma and product wording; missing approved copy is an unresolved decision, not permission to improvise business messaging. A language settings control must be added only to its designated Figma-defined settings entry; do not invent another settings route.

## Tài chính cá nhân

Gợi ý khóa savings.balance (Đã để dành / Saved), savings.required (Cần để dành / Required savings), analysis.pending (Đang phân tích / Analyzing), budget.approve (Duyệt ngân sách / Approve budget). Thay locale không thay tháng Việt Nam hoặc đơn vị VND. Xem [đặc tả Mobile](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-12).

## Ngân sách và báo cáo theo tháng

Dùng nhãn “Đã duyệt”, “Tính lại”, “Đang áp dụng”, “Vượt”, “Chưa đủ dữ liệu” và “Nội dung đã hết hạn”. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
