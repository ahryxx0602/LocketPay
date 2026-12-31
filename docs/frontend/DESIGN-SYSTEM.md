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

### Text hierarchy and unresolved token values

Use the exact Figma text styles (style name, font family, size, weight, line height, letter spacing) for display/title/section/body/label/caption/button/value/error. Existing project docs name Inter / SF Pro and tabular VND only; they do not supply numeric type scale or style mapping. Do not choose a numeric scale until it is extracted from the connected Figma library.

## Spacing, shape, elevation, and responsive rules

- Match spacing, radii, borders, control heights, and elevation to approved Figma tokens and component variants. The width classes below are implementation breakpoints, not additional Figma designs or permission to change the visual hierarchy.
- Use the current available window width in logical points (iOS) or density-independent pixels (Android), not physical screen pixels, device-resolution strings, or model-name checks. Recompute layout when the window changes, including rotation and supported split-screen/resizing.
- Preserve Figma hierarchy and whitespace. Use native safe-area insets and keyboard avoidance without hiding required actions or truncating meaningful data.

### Window classes

| Available logical width | Layout class | Required behavior |
|---|---|---|
| `< 360` | Compact | Keep a single column. Allow labels and values to wrap; allow vertical scrolling. Reduce only flexible whitespace when necessary; never shrink text or touch targets to make content fit. |
| `360–599` | Phone | Use the phone composition as the default. The supplied mobile frames are phone-sized; validate the 390-wide reference without treating it as the only supported width. |
| `>= 600` | Expanded | Center content instead of stretching forms and cards across the whole window. Use a maximum content width of 720 logical units and a maximum form/control width of 560. Keep the existing single-column flow unless a tablet-specific Figma design is approved. |

The class is based on available width, not device type: a phone in landscape can use the expanded layout when enough width is available. On narrow widths and at 200% text scaling, content may scroll vertically but must not require horizontal scrolling.

### Screen behavior

- Authentication, capture, OCR review/manual entry, profile, and other form surfaces remain single-column. On expanded windows, center the form and cap its width at 560 logical units.
- History, feed, group lists/details, and receipt previews retain their documented vertical order. On expanded windows, center the content and cap it at 720 logical units; do not invent a second pane, navigation rail, or new actions.
- Analytics retains all scope/month controls, categories, labels, and amounts. It may use the available content width up to the 720-unit cap, but must not hide data or rely on color alone.
- Images preserve aspect ratio and remain within their content container. Long text, VND values, and translated labels must wrap or scroll without overlapping controls.
- Respect safe areas, display cutouts, system bars, and the on-screen keyboard on both platforms. When the keyboard opens, focused fields and the current primary action must remain reachable by scrolling; do not assume a fixed device height.
- Support portrait and landscape where the operating system permits. Rotation or window resizing must not discard form drafts, selected month/scope, or an in-progress view state.
- Do not change bottom navigation into a rail, switch to a two-pane layout, or otherwise create a tablet-only interaction without design/product approval and an updated Figma reference.

### Device validation matrix

These are representative QA targets, not a device allowlist or a claim about sales ranking. Use the current generation available to the team when scheduling each release and record the exact model, OS version, display setting, text scale, and runtime logical window size.

| Coverage | Representative physical device |
|---|---|
| Compact/short iOS phone | iPhone SE (3rd generation), or an available compact iPhone |
| Mainstream iOS phone | iPhone 16/17 standard-size generation, or the current standard-size equivalent |
| Large-screen phone | iPhone Plus/Pro Max or Samsung Galaxy S Ultra current generation |
| Mainstream Android phone | Samsung Galaxy A5x 5G family (for example A55/A56), or the current equivalent |
| Mid-range Android phone | Xiaomi Redmi Note 13/14 5G family, or the current equivalent |
| iPadOS tablet | iPad (10th generation) or a current standard iPad |
| Android tablet | Samsung Galaxy Tab A9+ or a current equivalent |

In addition to physical devices, validate these logical window sizes in simulator/emulator or responsive tooling:

| Window | Required coverage |
|---|---|
| `320 × 568` | Compact/narrow phone |
| `390 × 854` | Default phone reference class (matches the supplied mobile frame) |
| `430 × 932` | Large phone |
| `768 × 1024` | Expanded/tablet portrait |
| `1024 × 768` | Expanded/tablet landscape |

Physical models may report different logical sizes because of OS version, display zoom, system insets, or window mode. The runtime window size determines the layout class; the model name does not.

### Responsive acceptance checks

- No unintended horizontal scrolling, clipped text, overlapping controls, or inaccessible actions at any target window.
- At 200% text scaling, text wraps/reflows and every required action remains reachable; controls retain the 44×44 pt iOS / 48×48 dp Android minimum touch target.
- Safe areas, keyboard appearance, rotation, and window resizing do not cover content or discard current input/state.
- Verify every theme supported by the app and platform-native system insets, plus empty, loading, error, and long-content states on narrow and expanded windows.
- Any layout that cannot satisfy these checks without changing the approved hierarchy is a design gap; request a Figma/product decision rather than adding an unapproved tablet layout.

## Component appearance coverage

| Element | Confirmed rule | Figma values/variants still required |
|---|---|---|
| Screen background/text/icons | Minimalist, white/neutral surfaces, black/dark foreground, restrained accents | Exact semantic neutral values, dark mode mapping and role mapping |
| Screen margins/spacing | Preserve Figma whitespace and hierarchy | Insets, spacing scale, section gaps, safe-area relationship |
| Borders/dividers | Use only where shown; gray/divider token not currently specified in FE-DS source | Color, width, style, inset |
| Radius/shadow/elevation | Soft consistent rounding; avoid unnecessary decoration | Radius tokens by component, shadow/elevation values and when used |
| Buttons | Shared semantic roles and Figma variants; see UI-CONSISTENCY-RULES | Heights, widths, padding, typography, radius, icon dimensions/gap and each state |
| Inputs | Shared label/value/hint/error/focus/disabled behavior | Height, border/fill, radius, text styles, focus/error/read-only visual tokens |
| Cards/lists | Reuse shared card/list responsibilities; avoid unnecessary nested cards | Padding, row height, divider, image ratio, selected/pressed states |
| Dialogs/sheets | Shared accessibility/focus/dismissal behavior | Width, radius, scrim, handle, action arrangement and motion |
| Navigation/header/tab bar | One shared pattern; app-level hierarchy is unverified | Placement, icons, label visibility, selected state, safe-area geometry |
| Icons | One approved family, consistent weight, dark/neutral foreground | Library, exact icon names, size/stroke/fill and interaction states |
| Charts | Additional colors allowed only as needed and harmonious | Chart type, palette/order, grid/labels/legend/empty layout |
| Loading/empty/error/success | All states supported, translated, accessible | Exact illustrations, copy, motion and placement |

This table is a completeness checklist, not a token proposal. Unspecified cells remain blocked on Figma or explicit design approval.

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
