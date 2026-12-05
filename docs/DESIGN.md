# Interface design notes

## Direction

The launcher follows a modern, calm, glass-inspired mobile UI direction requested as “iOS 27”. It is an original Android interface, not an Apple system component or a replica of proprietary assets.

## Visual tokens

| Token | Value | Use |
|---|---|---|
| Midnight | `#080D18` | Dark palette base |
| Deep blue | `#17243D` | Default gradient start |
| Ocean | `#147C83` | Ocean palette |
| Mint | `#8FD3B8` | Active setting state |
| Glass white | `#FFFFFF` at 14–24% | Cards and dock |
| Large radius | 22–30 dp | Widget cards and dock |
| App icon radius | 15–17 dp | App tiles |

## Home hierarchy

1. Safe-area top inset.
2. Date and greeting with settings shortcut.
3. Two glanceable widget-style cards.
4. Favorite app grid (first eight launchable apps in the current MVP).
5. Translucent dock with four quick apps and the app-library action.

## App library

- Four-column app grid.
- Search by localized app label.
- Apps are sorted using the current device locale.
- Android launcher activities are discovered through package visibility queries.
- The list refreshes when the launcher resumes.

## Settings

- Dark palette toggle.
- Compact app tile sizing.
- Three built-in gradient palettes.
- Appearance preferences persist in private app preferences.

## Interaction and accessibility

- App tiles have visible labels.
- Icon descriptions use the app label.
- Android Back closes the app library or settings view before leaving the launcher.
- Layout uses safe drawing insets so content avoids system bars.

## Platform boundary

The launcher does not request root, accessibility, notification-listener, overlay, or device-admin privileges. It cannot replace the secure Samsung lock screen or the One UI notification shade. These remain Android system surfaces.
