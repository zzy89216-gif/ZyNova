# Home-screen layout in JSON for APK plugins (experimental)

> **Version note: available since the 28.7.10 beta (experimental).**
> Home-screen customization and Python support ship in the 28.7.10
> beta (prerelease); **stable 28.7.5 does
> not include them**, so current stable users will not find these entries.
>
> **Plugins are APKs only.** Users install an APK plugin and enable it
> with a warning + lock-screen verification; the workshop lists APKs
> only, never JSON or Python files. JSON is one way an APK plugin
> writes its home-screen layout: the layout JSON lives in the plugin
> project (`assets/home.json` or a code constant), the plugin declares
> the home capability, and the host requests the layout, validates it,
> and renders it. Pasting/importing JSON locally is a **developer
> preview only** — to share with others, build and sign an APK and
> submit it to the workshop (see
> [APK plugin development guide](plugin-development.md)). The other
> way is [embedded Python](custom-home-python.md).
>
> **Scope: home screen only.** Layout, sidebar position/order, launch
> button, top bar and background can change; **Download, Settings and
> other secondary pages cannot** — navigation only jumps to them.
>
> The Chinese edition is authoritative; this is the core English edition.

## Layout shape

```json
{
  "name": "My home",
  "background": "#10131A",
  "shell": {
    "sidebar": { "position": "bottom",
      "items": ["home", "instances", "download", "plugins", "settings"] },
    "launchButton": { "position": "bottom_right", "text": "▶ Launch" },
    "topBar": { "show": true, "title": "My launcher", "actions": ["settings"] }
  },
  "layout": [
    { "type": "title", "text": "Good evening" },
    { "type": "text", "text": "Last played {{recent_name}} · {{instance_count}} instances" },
    { "type": "button", "text": "Continue", "action": "launch_recent", "showWhen": "has_recent" },
    { "type": "recent", "count": 4 },
    { "type": "instances", "count": 6, "columns": 3 }
  ]
}
```

Top level: `name` (≤40 chars), `background` (`#RRGGBB`/`#AARRGGBB`),
`shell` (optional home shell), `layout` (required, non-empty component
array). Regular users just apply a built-in preset in
Settings → Plugins → Custom home screen; authors preview locally there
(paste/edit/import JSON, live preview, broken layouts keep the last
good layout or fall back to default with a plain-language error),
then ship the JSON inside their APK. Do not distribute JSON files for
users to import — that is not a supported distribution path.

## Shipping it in an APK

1. Put the JSON in `app/src/main/assets/home.json` (or build the string
   in code; the host only cares about the final JSON).
2. Declare `home_layout` in the Service meta-data
   `com.zynova.plugin.CAPABILITIES` (alias `home` is equivalent).
   Add `state` if you need the non-sensitive `ctx_json` attached to
   layout requests to generate the layout dynamically.
3. On `MSG_REQUEST_HOME_LAYOUT` (1007, with `request_id`), reply with
   `MSG_REGISTER_HOME_LAYOUT` (2009) carrying `layout_json`; you may
   also register proactively. The host validates before rendering and
   answers `MSG_ACTION_RESULT` (1005) with `ok` and a plain-language
   `message`. Button taps come back as `MSG_HOME_LAYOUT_BUTTON`
   (1008) with `button_id`. `MSG_CLEAR_HOME_LAYOUT` (2010), disabling
   or uninstalling revokes the layout.

```kotlin
ZyNovaPluginApi.MSG_REQUEST_HOME_LAYOUT -> {
    val layoutJson = assets.open("home.json")
        .bufferedReader(Charsets.UTF_8).use { it.readText() }
    send(ZyNovaPluginApi.MSG_REGISTER_HOME_LAYOUT, Bundle().apply {
        putString(ZyNovaPluginApi.KEY_LAYOUT_JSON, layoutJson)
        message.data?.getString(ZyNovaPluginApi.KEY_REQUEST_ID)?.let {
            putString(ZyNovaPluginApi.KEY_REQUEST_ID, it)
        }
    })
}
```

## Shell fields

`sidebar`: `position` = `left/right/top/bottom/hidden` (default
`right`), `width` 64–320dp (default 96, ignored for top/bottom),
`items` (≤12, reorderable; official entries `home`, `instances`,
`download`, `plugins`, `settings`, `favorites`, `multiplayer`,
`account` only jump to those official pages; custom buttons are
objects with `nav`/`text`/`action`/`id`/`instance`/`badge` ≤4 chars),
`labels`/`icons` booleans (default true).

`launchButton`: `position` =
`bottom_right/bottom_left/bottom_center/sidebar/home_only`
(default `sidebar`; `home_only` requires a launch action in the
layout or you get a warning), `text` ≤24 chars, `size` =
`small/medium/large`, `radius` 0–48, `color`, `action` =
`launch_recent/launch_instance` (omit to launch the selected
instance; `launch_instance` takes `instance`), `longPressItems`
(same format as sidebar items, first 8 used).

`topBar`: `show` (default false), `title` ≤40 chars, `actions`
(same format as items). Background: `shell.background` color
(overrides top-level), `shell.backgroundImage` (https only),
`shell.backgroundDim` 0–100, `shell.backgroundBlur` 0–50.

Guardrails always apply: the Settings entry can never be fully hidden
(the host keeps one and tells you), broken layouts are rejected whole
keeping the last good layout or the default, three consecutive bad
layouts fuse further updates until re-enable, and long-press on empty
home space / disabling the plugin restores the official home.

## Components

Common properties (out-of-range values are errors): `text` ≤500
chars, `count` 1–24, `columns` 1–6, `gap`/`padding` 0–64,
`radius` 0–48, `textSize` 10–48, `color`/`background` hex only,
`align` = `start/center/end`, `children` ≤50, `action`, `instance`,
`id` (`[A-Za-z0-9_-]{1,64}`), `showWhen`, `animate` = `fade/slide`.

| type | Purpose |
|---|---|
| `title` / `text` | Heading / body text |
| `clock` | Clock + date (`text` overrides the date line) |
| `button` | Button with `action`/`instance`/`id` |
| `row` / `column` / `grid` | Containers, `children` required |
| `card` | Card container, `text` is the card title |
| `tabs` | In-home tabs; each child is a page, its `text` the tab title |
| `recent` / `instances` / `favorites` | Host data lists (`count`, `columns`); non-sensitive data only |
| `search` | Search entry; opens the official Download page |
| `image` | `src` required, https only |
| `canvas` | `draw` command array, `height` 24–600 (see below) |
| `skin_preview` | Current account skin 3D model: `height` 24–600 (default 300), `animation` `none/idle/walk/run/fly/wave/crouch/hit`, `rotate`, `cape`, `background`, `radius`; max 2 per page |
| `progress` | `value` 0–100, omit for indeterminate; download state is not live in v1, do not fake progress |
| `spacer` / `divider` | Space (`padding` as height) / rule |

Canvas coordinates are 0–100 percentages, ≤200 commands:
`shape` = `rect/circle/line/path/text/image`; `line`/`path` take
`points` (≥2 pairs), `text` takes `text`/`textSize` 8–72,
`image` takes https `src`.

`skin_preview` is rendered by the host (built-in skinview3d) from the
currently selected account's skin and cape. Plugins only declare style
(`height`/`animation`/`rotate`/`cape`); they cannot pass or receive skin
files, account ids or tokens (`src`/`children` are rejected). With no
account or no skin file it falls back to the default Steve model.
Example: `{ "type": "skin_preview", "height": 320, "animation": "idle", "rotate": true }`.

## Actions, variables, conditions

Actions are a host whitelist: `launch_recent`, `launch_instance`
(requires `instance`), `open_instances`, `open_download`,
`open_settings`, `open_plugin_page` (opens Settings → Plugins),
`refresh` (also re-requests plugin layouts), `plugin_callback`
(with `id`, delivered as 1008). A button with `id` and no `action`
is treated as `plugin_callback`.

Text variables: `{{version}}`, `{{instance_count}}`,
`{{recent_name}}`. `showWhen`: `always` (default), `has_recent`,
`has_instances`, `has_favorites`.

## Templates

Built-in presets (one tap in Settings, source visible via
paste/edit preview): Minimal launch page, Game library,
Left sidebar classic, Right sidebar, Bottom navigation,
Minimal no-sidebar. The Chinese edition prints three full templates;
the bottom-navigation one is the example at the top of this page.

## Limits and troubleshooting

256KB JSON, 200 components, depth 8, 50 children per container,
12 nav items, text ≤500 chars, hex colors only, https images only.
Unknown component/action/nav/showWhen values error with the allowed
list and the field path (e.g. `layout[2].type`); unknown extra fields
are ignored, so a typo'd field name fails silently — check spelling
against this page. Common errors: malformed JSON (missing comma,
trailing comma, curly quotes), missing `layout`, containers without
`children`, `launch_instance` without `instance`, non-https image,
Settings entry auto-kept (guardrail, not an error — put `settings`
in top-bar actions to place it yourself). If your layout does not
apply, check the 2009 result `ok`/`message`, the `home_layout`
capability, whether another plugin registered later, and the
three-strike fuse.

The official card home (recent worlds + news cards) and plugin home
cards still work: plugin cards render below a custom layout, theme
overrides combine with it.

Related: [Embedded Python](custom-home-python.md) ·
[APK plugin development guide](plugin-development.md) ·
[Plugins (experimental)](plugin.md)
