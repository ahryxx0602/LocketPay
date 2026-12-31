# LocketPay UI Consistency Rules

## Authority

The approved Figma design is authoritative for exact layouts, component variants, button dimensions, spacing, typography, icon choices, and intentional feature-specific variations. This workspace did not have access to the Figma file during review. Follow confirmed values in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md); treat missing values below as blocked on Figma inspection, not as permission to guess.

## Button roles and usage

Every action must use the shared `Button` responsibility in [COMPONENT-INVENTORY.md](COMPONENT-INVENTORY.md). Do not create overlapping button components or local styles for the same semantic role.

| Variant | Use | Consistency rule |
|---|---|---|
| Primary | One main action for the current surface, such as submit/continue/confirm where defined by Figma | Use the approved primary Figma variant. Keep placement and emphasis consistent for the same action role. |
| Secondary | Supporting action beside/below the primary action | Must read as lower emphasis and use the approved Figma secondary variant. |
| Tertiary / text | Low-emphasis navigation or optional action | Use only where the design calls for a low-emphasis action; do not promote it to a filled primary control. |
| Destructive | Irreversible or data-removing action | Use the approved destructive variant and the documented confirmation flow; do not use destructive styling for ordinary cancel/back. |

Button props/behavior should be semantic and shared: label/accessibility label, variant, disabled, loading, optional leading/trailing icon, and action handler. Loading must prevent duplicate activation and announce progress. Disabled, pressed, focused, and loading states must remain legible and match Figma/platform accessibility behavior.

### Dimensions and placement

Standard height, min/max width, horizontal/vertical padding, radius, icon size, font size/weight, button gap, and edge alignment are **not present in accessible project docs**. Extract these from Figma and enter the values in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) before pixel-level implementation. Do not use arbitrary values, scale a button per feature, or compensate for a missing Figma state with a new variant.

- Buttons with the same semantic role use the same Figma variant and dimensions across all eight features.
- Save/submit/confirm/cancel actions keep consistent order, alignment, and placement wherever their Figma layouts establish the same pattern.
- Intentional Figma differences are allowed only when documented with the relevant frame/component and reason. Do not normalize away a deliberate variant.
- Primary and secondary actions must not compete visually. Avoid duplicating an action in multiple locations unless the Figma flow shows it.
- Respect safe areas, keyboard visibility, 44x44pt / 48x48dp touch targets, and 200% text scaling without shrinking controls below accessibility limits.

## Cross-feature rules

1. Use the design tokens and shared components in this directory. Feature styles may arrange shared components but must not redefine their visual contract.
2. Same semantic action, input, status, card, dialog, loading, empty, and error pattern must look and behave consistently across FE-SCR-01..08, FE-SCR-12..18.
3. All user-facing labels, helper/error text, accessibility copy, and state messages use i18n keys from `I18N-SPECIFICATION.md`.
4. Icon provider and icon-to-action map must be approved after Figma/package inspection. Do not mix icon families or substitute emoji for icons; the five documented feed reactions are the exception.
5. Preserve Figma's hierarchy and flow. Do not add cards, actions, navigation, colors, or states that are not required by Figma or the documented business/API behavior.
6. API errors are mapped to translated user-facing states. Do not expose raw server messages or display a success state before server confirmation where the contract requires a response.
7. Any requested variation must cite its Figma frame/variant and explain why it differs. If no design reference or requirement exists, report the gap for approval.

## Inputs, layout, and state consistency

- Text inputs with the same semantic role use one shared `TextField` contract. Keep height, horizontal/vertical padding, border/fill, corner radius, font style, label/placeholder treatment, and error spacing aligned with the corresponding Figma variant. Focused, error, disabled, and read-only states must be implemented consistently. Values are not assigned until Figma is accessible.
- Search inputs are not currently required by the documented API/feature set. Do not add a search field or invent search behavior merely because the inventory lists it as a possible pattern.
- Screen margins, section spacing, header structure, card padding, list row alignment, modal action order, and navigation safe-area placement must match Figma. Shared layout contexts use the same tokens; intentional Figma variants remain documented.
- Apply the logical-window classes and screen-specific responsive behavior in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) consistently across features. Do not branch on device model or add tablet-only navigation/layout without approved design.
- Cards, dialogs, bottom sheets, tabs, status badges, loading, empty, error, and success states use the shared contracts. Do not add feature-local colors, radii, shadows, or bespoke loading/error treatments for the same role.
- A component can vary in dimensions when its context differs in Figma; same role in the same context must remain consistent. Record the Figma reference for every intentional contextual difference.

## Review checklist

- Correct shared component and semantic variant used; no duplicate component introduced.
- Button hierarchy, dimensions, spacing, and placement match the referenced Figma frame.
- Default, disabled, loading, pressed, focused, and error/success feedback match approved design and accessibility needs.
- Inputs, dialogs, cards, navigation, and state treatments reuse their shared responsibilities.
- Compact phone, standard phone, and expanded/tablet layouts pass the responsive acceptance checks in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md), including keyboard, rotation/resizing, and 200% text scaling.
- Both locales, long text, screen reader labels, touch targets, contrast, and 200% text scale are checked.
- No unapproved UI/flow changes or fabricated requirements are included.

## Unresolved values

The Figma file is not connected in this workspace, so exact button dimensions/variants, spacing, radius, component names, and intentional visual exceptions remain unverified. The source snapshot also has no application components to inspect. These values must be reviewed and recorded before developers claim pixel-level consistency.

## Tài chính cá nhân

Không hiển thị báo cáo của người khác, số tiền trong push hoặc biến nháp thành kế hoạch đã duyệt. Dùng thông báo rõ ràng khi dự báo thiếu dữ liệu. Xem [đặc tả Mobile](../06-frontend-architecture/03.portals-and-screen-specifications.md#fe-scr-12).

## Ngân sách và báo cáo theo tháng

Không tự thay null bằng 0. Cảnh báo và tổng còn dùng đều lấy cùng trần hiệu lực. Xem [báo cáo](FE-SCR-16.md) và [ngân sách](FE-SCR-17.md).
