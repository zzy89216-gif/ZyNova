# Custom home page

The home screen has two "custom" features:

- the **news feed** (labelled **Custom home feed** in Settings): preset cards at the bottom of the
  card home showing Minecraft news, version updates and community activity. It is **on by default**,
  so there is content without any setup.
- **Custom pages**, one of the home types: standalone Markdown pages. You can keep several and
  choose which one the home screen shows.

The news feed only appears on the **card home**. Switch the home type under
Settings → Basics → Home → Home type (Blank / Card Home / Load from Local / Load from URL / Custom pages).
The feed is decorative and never affects launching or downloading.

## Preset cards

| Card | Content |
|---|---|
| Minecraft news | News and version announcements from Mojang |
| Java version updates | Release notes for the Java edition |
| Modrinth trending | Popular / new content on Modrinth |
| CurseForge picks | Curated content from CurseForge |
| Minecraft community | Official and community events |

Each card shows up to three entries; tapping one opens the source page in your browser.

## Home page manager

The card home has a **Home page manager** entry at the top, and the same entry is under
Settings → Basics. It opens a standalone full-screen page with two sections:

- **News cards**: add, remove, hide with the switch and drag the handle on the left to reorder;
  **Reset to default** restores the initial order with everything visible. A removed card moves to
  "Available cards" and can be added back later.
- **Custom home pages**: create, rename, delete, set as current and edit content. The list marks the
  **Current** page and shows its type (Markdown page / Web link) and character count.

## Custom pages (Markdown)

- There are three ways to create a page: **import from a file** (a Markdown file is read into the page;
  deleting the original file afterwards changes nothing), **import from a link** (the address is saved and
  its content is downloaded and cached), or **start blank** (you can copy the sample document as a starting point).
- Pages are written in Markdown; cards, images and buttons use the same syntax as the card home.
  A local page can be edited directly in the manager; a web page's link can be changed.
- You can keep several pages and the home screen always shows the **current** one; the current page can
  also be switched under Settings → Basics. Deleting the current page hands "current" to the first
  remaining page.
- The legacy local home file and URL home configuration are **migrated automatically** into one page
  named **Default home page**, with the content kept. The old "Load from Local" and "Load from URL"
  types still exist and keep working the old way.

## Offline and failed loads

- For the news feed, no network, a timeout or a changed source format only affects that one card;
  a cache is shown first when available, otherwise a failure notice or an empty state appears.
- A web custom page falls back to its cached content when loading fails; with no cache the page is empty.
- The world section, launching and downloads are never affected — **the game still launches with no
  network at all**.

## Privacy

The feed comes from public endpoints. It needs no sign-in and never uses your Minecraft or third-party
account data. Custom pages are third-party content: the launcher does not vouch for it, so be careful
with pages from unknown sources.

See also: [Daily usage](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/usage.md) ·
[Installing or importing worlds](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/install-world.md)
