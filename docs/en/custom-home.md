# Custom home page

Switch the home type under **Settings → Basics → Home → Home type**:

| Type | What it shows |
|---|---|
| Blank | Nothing at all |
| Card Home | Default. Recently played, instance cards, and the news feed below |
| Load from Local | A Markdown home file stored on your device |
| Load from URL | A link; the launcher downloads, caches and refreshes it periodically |

## Importing a home page

At the bottom of Settings → Basics → Home there are two import entries. Either one replaces the current custom home page:

- **From your device**: pick a Markdown file as the local home page. Its content is read into the launcher, so
  deleting the original file afterwards changes nothing.
- **From a link**: enter a URL as the web home page. The launcher downloads the content, caches it and
  refreshes it periodically.

Pages are written in Markdown; cards, images and buttons use the same syntax as the card home. Custom home pages
are third-party content: the launcher does not vouch for it, so be careful with pages from unknown sources.

## News cards

The card home shows a row of news cards below everything else (Minecraft news / Java version updates / Modrinth /
CurseForge / Minecraft community), **on by default**. The switch and card management are under
Settings → Basics → Home: add, remove, hide or drag cards into a new order, and **Reset to default** restores the
initial order. Each card shows up to three entries; tapping one opens the source page in your browser. The feed is
decorative and never affects launching or downloading.

## Offline and failed loads

- For the news feed, no network, a timeout or a changed source format only affects that one card; a cache is shown
  first when available, otherwise a failure notice appears.
- A web home page falls back to its cached content when loading fails; with no cache the page is empty.
- The world section, launching and downloads are never affected — **the game still launches with no network at all**.

## Privacy

The feed comes from public endpoints. It needs no sign-in and never uses your Minecraft or third-party account data.

See also: [Daily usage](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/usage.md) ·
[Installing or importing worlds](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/install-world.md)
