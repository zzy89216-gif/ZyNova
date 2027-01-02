# ZyNova UI Rules

Set by zhou on 2026-12-31. Read this and AGENTS.md before changing UI. These are design rules; some items are not landed yet (e.g. top-bar shape, renaming About & Plugins) — see usage.md for the current UI.

## Goal
Look like the ZL2 author made it: simple, refined. Features and business logic unchanged; background image and effects untouched.

## Standards
- One primary action per page. Spacing only 4/8/12/16/24, strictly aligned.
- At most 3-4 type sizes/weights, follow ZL2, no bold everywhere; colors and sizes from theme, never hardcoded.
- Neutral colors plus one accent from the existing theme.
- Prefer whitespace over cards, borders, dividers. Home page: no nested boxes, version name must fit.
- One icon set, consistent size and corner radius (cards 12, small elements 8).
- Keep existing animations, short and light. No gradients, glow, glassmorphism, decorative art.
- Simple must not hide features; common flows keep the same number of steps.

## Specifics
1. Setting descriptions: 1-2 lines, what it is plus necessary risk; long text goes into tap-to-view details. Safety/experimental warnings must not be deleted.
2. Current selection uses the ZL2 chip component.
3. Unavailable options use ZL2 disabled styling, greyed and not clickable, one-line reason.
4. Top bar in ZL2 style: title left, icons right, no big center capsule; new entries stay.
5. Sidebar duplicates: propose first, change after approval (decided A: one plugin entry, About & Plugins renamed About).
6. Plugin page: oversized buttons and long dev text trimmed, text into details.
7. AI, Music, Plugin pages follow ZL2 pages of the same kind.
8. One plain sentence per description; options in dropdowns with default marked; one name per thing app-wide; strings in resources, zh/en in sync, system font, no serif.

## Process and acceptance
Inventory first, sample page (renderer settings) with before/after, then page by page, one commit per page. Check landscape, small screen, light/dark, long text, loading, empty, error, gamepad, disabled states. Compare each page with the ZL2 equivalent item by item (spacing, radius, type, weight, color, components, text length); list at least 5 remaining differences with files, or say honestly if none; prefer deleting over adding decoration. No screen seen = unverified; never claim perfect.

## Safety (do not break features)
Changing UI must not break features, especially must not make the app fail to open.
- Before starting, confirm the current build compiles and opens; work on a branch; record pre-existing issues first.
- List every button, switch and entry per page, especially ZyNova additions (AI, Music, Plugin, Workshop, Favorites); verify each still exists and works after the change.
- UI only: do not change storage keys, data formats, navigation arguments or launch logic; ask zhou first if unavoidable.
- Search for usages before deleting code.
- One page at a time: compile, install, open, check against the feature list, then move on.
- Test a release build too, to catch obfuscation crashes.
- Read logs for errors; never hide them with empty try-catch.
- Not tapped through on a phone = unverified; give zhou a manual checklist.

## Rules
Existing Compose, Material 3 and ZL2 components only; no new dependencies, no invented functions. Launch core, renderer and JNI untouched. Ask before removing entries or changing navigation. Keep copyright/license notices, GPL-3.0.
