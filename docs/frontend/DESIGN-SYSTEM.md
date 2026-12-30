# LocketPay Frontend Design System

## Authority and change control

Use the approved LocketPay Figma library for exact component appearance, dimensions, layout, and variants. This document consolidates confirmed tokens from `docs/06-frontend-architecture/02.ui-ux-design-system-and-stitch.md` and adds implementation naming/accessibility rules. The Figma library was not accessible during this review; values not present in project docs are explicitly marked unresolved rather than guessed. No alternative visual style is authorized.

The product direction supplied for this work is minimalist: white surfaces, black/near-black text and icons, restrained accents, clear whitespace, and limited decoration. Preserve that direction through the existing Figma design; it does not authorize a new palette or a redesign. The exact token map remains Figma-controlled.

Changes to tokens or shared component appearance require frontend lead and design/product approval, followed by updating this document and relevant feature specs in the same change.

## Confirmed tokens

| Token | Value | Use documented by project |
|---|---|---|
| `color.primary` | `#10B981` | Emerald accent / confirmed expense positive action |
| `color.group` | `#6366F1` | GROUP visibility badge/accent |
| `color.private` | `#64748B` | PRIVATE visibility badge |
| `color.surface.light` | `#FFFFFF` | Light surface/background |
| `color.surface.dark` | `#0F172A` | Dark surface/background |
| `color.error` | `#EF4444` | OCR failure/error |
| `color.warning` | `#F59E0B` | OCR review required |

Neutral text, divider, disabled, overlay, focus, success, chart palette, semantic-on-color values, and dark-mode mappings beyond the surface are not specified in the source design-system document. Read exact values from Figma before defining them. Do not derive a new palette by tinting the values above.

## Typography

- Confirmed families: Inter / SF Pro. Exact family per platform, type scale, weights, line heights, and letter spacing must match Figma.
- VND amounts use tabular numerals and the documented representation, for example `55.000 ₫`.
- Category labels must map the fixed values `FOOD`, `GROCERY`, `BILLS`, `TRANSPORT`, `SHOPPING`, `OTHER` to translations; do not add categories.
- Respect Dynamic Type/font scaling and the documented 200% text scaling requirement. Text must wrap or reflow without clipping controls.

## Spacing, shape, elevation, and responsive rules

- Spacing scale, border radii, border widths, control heights, shadows/elevation, and breakpoints are **not specified in the accessible project documents**. Obtain them from Figma; do not invent numeric values or use a platform-default style that visibly changes the design.
- Preserve Figma layout hierarchy and whitespace. Use native safe-area insets and keyboard avoidance without changing the intended composition.
- Mobile layouts must adapt to supported iPhone/Android viewport sizes and 200% text scale. Reflow or scroll content when needed; do not hide required actions or truncate meaningful data.
- Use platform-specific accessibility behavior and native affordances only where they preserve the Figma design and documented flow.

## Component behavior rules

- Primary/secondary/destructive button appearances and states must match Figma. Use one shared Button implementation with semantic variants; do not create feature-specific visual copies.
- Inputs share label, value, hint, validation, disabled, and accessibility semantics. Field-specific validation remains in feature logic and API contracts.
- Cards, dialogs, sheets, tab bars, badges, charts, loading states, and empty/error presentations use shared primitives from [component inventory](COMPONENT-INVENTORY.md).
- Icons use one approved icon source and consistent stroke/fill treatment. The icon library and exact icon-to-action mapping are unresolved until Figma/source package review. Do not use emoji as substitute UI icons; the five feed reactions are the documented exception.
- Feedback must communicate pending, success, and error states without adding an unapproved motion or color treatment.

## Accessibility baseline

- VoiceOver/TalkBack labels, roles, values, hints, and focus order must explain controls and status.
- Minimum touch targets: 44x44 pt on iOS and 48x48 dp on Android.
- Contrast target: at least 4.5:1 for text per FE-QA-10; do not assume listed accent colors are valid for small text on every background.
- Support 200% text scaling, reduced-motion preferences where animation is used, and accessible chart summaries.

## Design verification checklist

Before merging UI work, compare the implemented screen with the exact Figma frame/variant at representative device sizes; verify token use, spacing, typography, icon, states, safe area, 200% text, contrast, and touch targets. If the Figma frame or required state is missing, stop and record it as unresolved.

## Tài chính cá nhân

Hiển thị mức thực tế và dự toán cạnh nhau, dùng tabular-nums, nhãn chữ và đơn vị VND. Với 0 hoặc thiếu dữ liệu phải có hai biểu diễn riêng. Xem [đặc tả Mobile](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-12).

## Ngân sách và báo cáo theo tháng

Hiển thị số tiền vượt bằng chữ và số, không chỉ dùng màu. Phân biệt rõ kế hoạch với dự báo. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
