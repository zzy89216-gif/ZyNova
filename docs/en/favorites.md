# Favorites and local archive

## Two different things

| | Online favorites | Local archive |
|---|---|---|
| Stores | Project ID + cached metadata | File copies (SHA-256 dedupe) |
| Location | MMKV | Private storage `files/favorites/` |
| Offline | Cache only, cannot install | Usable |
| Deleting | Removes the favorite record only | Removes the copy only, online favorite stays |

## How to favorite

- The ♥ on the right of a search result card;
- The ♥ in the top-right corner of a project page;
- Tap again to unfavorite.

## Local archive

- Entry: Favorites page → "Local archive" → import.
- Pick files through the system picker; they are copied into private storage and the originals stay untouched.
- Recognized types: worlds, modpacks, resource packs, datapacks, shaders, mods.
- Deleting an archive item removes the copy only; uninstalling the app clears the whole private directory.

## Installing

- Online favorites: project page → install to instance installs only the chosen file, dependencies are listed in the dialog to open and install manually; favorites quick download (entered from version management) brings required dependencies automatically.
- Local archive: install to instance; files that cannot be identified online are copied as-is, so add dependencies manually.
- **Tapping a card opens the add-on detail page**, where you pick the version and instance to install.
- **The quick-download button only appears when entered from version management** (the target instance is clear; one tap installs into it, required dependencies included). From Home, the download center and other entries it is hidden and the page is for browsing.

## Card appearance

Favorites use a **simplified card**: icon on the left, title plus author / type in the middle, and an unfavorite ♥ on the right; the quick-download button only appears when entered from version management. No description, no download counts — it is obvious what to tap.

The "Online favorites / Local archive" switcher at the top and the refresh button in the top-right corner are now
styled like the rest of the app (glass / pill), so they match the cards instead of a jarring black bar.
