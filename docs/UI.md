# UI rules

These rules cover the flat themes (Carbon and the retro themes), where `Ahu.carbon` is true. The Material themes keep their Material defaults. The app is used by touch, often in a car, so the sizes below are larger than in a desktop application.

## Principles

- Flat surfaces, square corners, no cards or shadows. Background layers, spacing and 1 px lines give the structure.
- The accent colour marks the main action and the active item. Never signal a state by colour alone.
- Information comes before decoration. A list row shows title, artist and duration; technical details belong in the player tabs.
- Reuse a component from `ui/ahu` before building a new one.

## Sizes

| Element | Value | Source |
| --- | --- | --- |
| Touch target | 56 dp, 64 or 72 dp by setting | `Ahu.MIN_TOUCH_DP` |
| List row | 48, 56 or 64 dp by list density | `Ahu.listRowDp` |
| Pane header | 64 dp | `AhuSpacing.Header` |
| Icon button in a pane header | 48 dp | the Material minimum, below the touch setting |
| Spacing | 2, 4, 8, 12, 16, 24, 32 dp | `AhuSpacing` |
| Line | 1 dp, `outlineVariant` | `ahuRowDivider()` |

## Type

IBM Plex Sans is the default typeface. Take styles from `MaterialTheme.typography`.

| Level | Style |
| --- | --- |
| Pane title, such as the queue name | 20 sp |
| Section heading | `titleMedium`, through `ahuHeading()` |
| Row title | 15 sp, through `ahuRowTitleStyle()` |

A section heading is never larger than the title of its pane.

## Headers, lines and separators

- Header buttons have no box. A box appears only while a toggle is on: use `ahuHeaderButtonColors()` and `ahuHeaderToggleColors()`.
- A line under a row or heading runs the full width of its column. Inset the content, not the line.
- Join the details of one item with a middle dot: `Artist · 3:45`.

## Wide screens

Content, queue and player sit side by side. The width profiles (Display › Layout) change their shares. If a profile would leave one of the two right panes narrower than five touch targets, queue and player share the width equally. A queue row of 520 dp or more becomes a table with artist and time columns. Player tabs that do not fit scroll sideways.

## Controls

- The default player seek bar is the stock Material 3 `Slider`; pass colours only.
- Icons come from `MetrolistIcons` (IBM Carbon). Every icon button has a content description.
- Text comes from the shared string catalogue, see [strings.md](strings.md). Colours come from `MaterialTheme.colorScheme`, so that user-edited theme colours apply.
