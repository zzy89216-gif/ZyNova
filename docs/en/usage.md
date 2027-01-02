# Daily usage

## Interface

- The top bar is a **centered liquid-glass capsule**, left to right:
  **Home / AI / Multiplayer / Downloads / Music / Files / Settings**.
- The title stays in the top-left corner; a back button appears on sub-pages.
- While a task is running, a small ring appears at the right end of the capsule — tap it to open the task panel.
- Outside the music page, a compact "now playing" mini bar sits right below the top bar: song title on the left,
  play / pause and previous / next on the right; tap the bar to open the music page. It also shows while paused,
  and hides itself while nothing has been played yet or when there is no current track.
- Appearance options (theme, wallpaper, corner radius, glass, background blur and more) live under **Settings → Basics**; the top bar no longer has a separate **Personalization** entry.

## Downloading and installing the game

1. Top capsule → **Downloads**.
2. Choose **Game**, pick a Minecraft version, then a loader (Vanilla / Fabric / Quilt / Forge / NeoForge ...).
3. Tap install; progress shows in the thin top bar, tap it for the task panel (title / step / progress / speed / cancel).
4. When it finishes the instance shows up on the home screen.

> You can **run several downloads / installs at once**: start the next one without waiting for the previous,
> each with its own row in the task panel and its own progress, speed and cancel. Modpacks, mods, resource packs,
> shaders and worlds are all under the same **Downloads** entry, switch with the left categories.

## Instances

- To open the instance page: tap an instance entry in the **Versions** list.
- **Version settings** changes Java, memory, renderer, resolution and JVM arguments.
- **Mod management** enables, disables or deletes mods; with the default "Mod API lock" on, Fabric API is added by the Fabric flow and must not be installed twice by hand. Turn that lock off in Settings → Advanced settings to treat it as an ordinary mod.
- **Run log** lives on the version overview page; when something crashes, share the log from there first.

### Deleting an installed version

- Entry: **Version list** → the menu next to a version → **Delete** → confirm **Delete Version**.
- Deletion shows a **full-screen progress**: it first counts the files (count + size), then deletes them one by one,
  showing the percentage, file count, deleted / total size and the current file — so it no longer looks stuck.
  You can cancel at any time.
- Cancelling **restores the version when possible**: files that were not deleted yet are kept, and the final
  notice tells you how many files had already been deleted if the cancel came too late.
- Deletion covers everything under `./versions/<version-name>`; with version isolation on, that includes this
  version's worlds, resource packs and mods. **Back up anything you want to keep first.**

## Home

The home screen is **card-based** by default (switch between Blank / Card Home under Settings → Basics → Home). From top to bottom:

1. **Recently played**: worlds you played last, aggregated across instances, up to four of them. Tap one to launch it; the fifth card, **View all**, opens the **All worlds** list with search, sorting and filtering by instance / game version (All worlds also includes saved server entries, mixed with worlds by most recent play time by default) — see [Installing or importing worlds](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/install-world.md).
2. **News section**: below the recent worlds, your imported custom cards come first, then the built-in news cards (Minecraft news / Java version updates / Modrinth / CurseForge / Minecraft community), **on by default**. The switch and card management are under Settings → Basics → Home: add, remove, hide or reorder cards. When offline or when a request fails it uses the local cache and never blocks the rest of the home page — see [Custom home page](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/custom-home.md).

To add your own content: Settings → Basics → Home → Manage news cards, then use **Import from device** or **Import from link** to create a card. New cards always sit on top of the news section — see [Custom home page](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/custom-home.md).

## Export

- Instance page → Export → currently **Modrinth modpack format only**.
- You can choose whether to write Modrinth / CurseForge remote resources into the index; the launcher asks first.
- The resulting `.mrpack` can be imported by other common launchers.

## Favorites

- Tap ♥ on a search result card or project page to save it.
- The favorites page has "online favorites" (links) and "local archive" (copies stored in private app storage).
- The favorites quick-download button only appears when entered from version management (one tap installs into
  that instance, required dependencies included); other entries only show the unfavorite ♥ — tap a card to pick
  a version and instance.
- See `favorites.md`.

## Common entries

| I want to... | Go to |
|---|---|
| Change the renderer | Settings → Renderer |
| Manage control layouts | Settings → Control layouts |
| Change memory / Java | Instance → Version settings |
| See why it crashed | Crash screen → "Crash analysis — what to do" |
| Share a log | Crash screen top-right / Version overview → Run log |
| Configure AI | Settings → AI settings |
| High refresh rate / system game mode entry | Settings → Launcher → High refresh rate / System game mode & effects |
| Play with friends | **Multiplayer** in the top bar / in-game menu → **Multiplayer** (Terracotta / PCL / Hongshi / SakuraFrp) |
| Find a particular world | Home → "Recently played" → "View all" |
| Change home type / import cards | Settings → Basics → Home |
| Turn the home feed off / manage news cards | Settings → Basics → Home |

## Voice chat (Simple Voice Chat, experimental)

- With voice mods such as Simple Voice Chat, the launcher asks for microphone (record audio) permission before the game starts; the mod can only capture audio after it is granted.
- If the prompt did not appear or you denied it before: open "Version settings → Check microphone" once to grant it, or enable microphone permission for ZyNova in system settings.
- Voice chat playback / capture uses OpenAL, preferring Oboe (AAudio) and falling back to OpenSL.
- Simple Voice Chat does not officially support Android: its bundled desktop native libraries cannot load here (errors such as `libm.so.6`), and ZyNova cannot redistribute or adapt those libraries. Instead ZyNova builds its own Android arm64 native libraries from upstream open-source code (libopus / RNNoise / SpeexDSP, BSD licensed; the JNI bridge is original ZyNova code): before launch they are swapped into the mod jar (the original jar is backed up as `.zynova-original`) and `use_natives=true` enables noise suppression, automatic gain control and MP3 voice recording (LAME encoding, minimp3 decoding). If the swap fails or the device is not arm64, ZyNova falls back to `use_natives=false` (pure-Java Opus) instead of crashing. Real-device calls are not verified yet; this is experimental.
- Microphone and speaker support also needs the third-party **Android Audio Shim** (Modrinth, MIT, arm64 only, Android 8.0+): download it from <https://modrinth.com/mod/android-audio-shim>, put the jar into the instance's `mods` folder, then select the new microphone source in the Simple Voice Chat settings in game. It does not appear in the in-game mod list; that is expected. ZyNova does not bundle the shim. If an instance has Simple Voice Chat but no shim, tapping launch first shows a guide dialog: open Modrinth to download it, or launch anyway (voice chat may stay silent).
- This adaptation is **experimental and has not been fully verified on a real device yet**: actual mod loading, shim microphone / speaker behaviour and in-call quality after selecting the microphone source have no real-device conclusion yet. If you hit problems, please open an issue in the repository with logs attached.
- The self-built natives' source, rebuild script and per-library licence texts live in `modules/ZyNovaSimpleVoiceChat/` in the repository: libopus / RNNoise / SpeexDSP are BSD licensed, MP3 encoding (LAME) is LGPL, decoding (minimp3) is CC0, and the JNI bridge is original ZyNova code (GPL-3.0 + Section 7 terms). Simple Voice Chat itself has no licence file (all rights reserved); ZyNova copies none of its code or native libraries and is only interface-compatible.

## Back key and ESC in game

- **The back key only toggles the launcher menu**: inside the game it opens the launcher's control menu
  (mouse / gamepad / gestures / gyroscope, logs, exit) and never jumps around inside the game;
- **To reach Minecraft's own pause menu**: open the launcher menu → tap "Send ESC (game pause menu)";
- The menu also has "Back to the launcher", which **does not stop the game** — use the **Return to game** button next to the
  **Home** capsule item in the launcher top bar to come back to the same session (it is visible on every page);
- The menu's **Multiplayer** entry **opens the full-screen multiplayer page inside the game** (switch between Terracotta /
  PCL / Hongshi / SakuraFrp at the bottom; PCL and Hongshi are experimental); closing it or pressing Back returns to the
  game in one step, and the game never quits;
- While the game is still running in the background, tapping **Launch game** on the launcher home screen also returns
  to the running session instead of starting a new one;
- Changing controls, checking logs or switching input methods all happen in this menu — no need to quit the game.

## High refresh rate and system game mode

- **High refresh rate**: Settings → Launcher → High refresh rate, on by default. The launcher asks the system for the
  highest refresh rate supported at the current resolution (such as 90 / 120 / 144Hz); whether it takes effect still
  depends on system power saving and OEM refresh-rate policies.
- **System game mode**: Settings → Launcher → System game mode & effects opens the game space / game assistant for
  the current phone (vivo / iQOO Game Cube, Xiaomi Game Turbo, OPPO / OnePlus / realme Game Space, Huawei / Honor
  Game Assistant, Samsung Game Booster, RedMagic / nubia Game Space, ASUS ROG Armoury Crate). After adding ZyNova
  to the game list, enable performance mode, super resolution, frame interpolation and frame stabilization in the
  system; these visual switches are controlled by the system, and what is available depends on the phone and OS.

## Server radar (not in a release yet)

> This feature is merged into the development mainline but **not yet in a
> release**, so not seeing it in the release build is expected.

Version settings → Server list is the server radar: the list holds the
servers saved (favorited) for this instance, opening the page pings them
all in batch, and each row shows latency, online players and server
version. The play button joins through the existing quick-play path.

- **Batch refresh**: the refresh button pings the whole list at once
  (at most 8 at a time); a single server timing out after 6 seconds is
  marked unreachable on its own and never blocks the rest.
- **Sorting**: the sort button orders by latency (lowest first), online
  players (most first), recently joined (joined from the launcher), or
  name. Unreachable servers always go last, and the list re-sorts as
  ping results arrive.
- Recently-joined only records servers joined from the launcher; joining
  manually inside the game is not visible to the launcher.

## Low-spec one-tap mode (not in a release yet)

> This feature is merged into the development mainline but has **not shipped in a stable release yet**; not seeing it in the stable build is expected.

Settings → Game settings → "Low-spec one-tap mode" lightens the load on weaker phones with one switch:

- **When on**: launcher animations and festival effects off, background blur cleared,
  game resolution lowered to 50%, global renderer switched to GL4ES, and Java memory
  capped at 2048MB (kept lower if already lower). The picture gets softer and animations
  disappear, but it runs smoother and uses less power.
- **When off**: your previous settings are restored without destroying your configuration;
  anything you changed while it was on (for example raising resolution back to 75%)
  is kept, not overwritten.
- Global settings only: per-instance renderer / memory / resolution are not affected.

