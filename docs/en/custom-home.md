# Custom home page

The card home shows, from top to bottom, the four recently played worlds and the news section.
Switch the home type under **Settings → Basics → Home**:

| Type | What it shows |
|---|---|
| Blank | Nothing at all |
| Card Home | Default. The four recently played worlds, with your imported cards and the built-in news cards in the news section below |

## Importing your own cards

Entry: **Settings → Basics → Home → Manage news cards**. The page starts with two import options:

- **Import from device**: pick a Markdown file on your device; its content is read into the launcher, so
  deleting the original file afterwards changes nothing.
- **Import from link**: enter a URL and the launcher downloads its content and caches it. If the link cannot be
  read, no card is created and the failure is reported immediately.

A successful import creates a new card pinned to the top of the news section. You can keep importing:
newer cards always sit on top. Card content is written in Markdown — headings, lists, images, cards and buttons
are all supported.

Imported cards behave like the built-in news cards and can be reordered, hidden or removed:

- Hiding only hides a card for now; you can show it again later.
- Removing only takes the card off the home page; it moves to "Available cards" and can be added back.
- **Reset to default** only resets the built-in news cards; it never deletes imported cards.

Imported content is third-party content. The launcher does not vouch for it, so be careful with unknown files
and links.

## News cards

The card home shows a row of news cards below everything else (Minecraft news / Java version updates / Modrinth /
CurseForge / Minecraft community), **on by default**. The switch and card management are under
Settings → Basics → Home: add, remove, hide or drag cards into a new order, and **Reset to default** restores the
initial order. Each card shows up to three entries; tapping one opens the source page in your browser. The feed is
decorative and never affects launching or downloading.

## Offline and failed loads

- For the news feed, no network, a timeout or a changed source format only affects that one card; a cache is shown
  first when available, otherwise a failure notice appears.
- An imported link card falls back to its cached content when loading fails; with no cache it shows a failure
  notice and the card stays in place.
- The world section, launching and downloads are never affected — **the game still launches with no network at all**.

## Privacy

The feed comes from public endpoints. It needs no sign-in and never uses your Minecraft or third-party account data.
Imported local card content is stored only in the launcher's own settings and is never uploaded.

See also: [Daily usage](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/usage.md) ·
[Installing or importing worlds](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/install-world.md)
