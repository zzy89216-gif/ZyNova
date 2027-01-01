# Discord Rich Presence (Experimental)

ZyNova is a Minecraft: Java Edition launcher for Android. On the main and other screens it shows **“正在 ZyNova Launcher 发呆”** (idling in ZyNova Launcher); while playing it switches to **“Playing ZyNova Launcher”** with the current Minecraft version and elapsed time, back to idle after exiting the game, and cleared when the app closes. The presence has two buttons linking to the [website](https://zzy89216-gif.github.io/ZyNova/) and the [GitHub repository](https://github.com/zzy89216-gif/ZyNova), and no other links.

## How to enable

- Settings → Launcher settings → “Discord Rich Presence (Experimental)”, on by default, can be turned off anytime.
- The Discord app must be installed and signed in on the phone; without it, presence is skipped automatically and game launch is unaffected.
- “Show server address in presence” is off by default. Only when you turn it on is the server address configured for the current version shown.

## How it works and privacy

- Uses the official Discord Social SDK unauthenticated Rich Presence on Android: no Discord token is collected and no account linking is required; the Discord app on the phone displays the presence.
- Shown data is limited to the game name, Minecraft version, elapsed time, and — only if you opt in — the server address.
- This feature is experimental and may stop working if Discord policy or the SDK changes; failure only means no presence is shown.

## Discord application info

- Application name: ZyNova Launcher
- Description: ZyNova is a Minecraft: Java Edition launcher for Android. While playing with ZyNova, Discord presence shows “Playing ZyNova Launcher” with the Minecraft version and elapsed time, with buttons to the website and GitHub. Experimental; requires the Discord app installed and signed in. Server address is hidden by default and only shown if the user opts in.
- Tags: `minecraft`, `launcher`, `android`, `java`, `zynova`
- Large image: the website icon image URL (https://zzy89216-gif.github.io/ZyNova/icon.png) is passed directly; no portal Art Assets upload needed, the icon shows out of the box
- Buttons: not seeing buttons on your own profile is a Discord rule; other people viewing your status see the Website and GitHub buttons and can tap them

## Building from source

The Discord Social SDK itself is governed by Discord's terms and is not distributed with the source. Official builds inject the SDK in CI; self-built builds omit it by default, the feature turns itself off, and the build proceeds normally. Maintainer injection: repository secrets `DISCORD_SDK_URL` (private download URL) and `DISCORD_SDK_SHA256` (checksum), or locally place `discord_partner_sdk.aar` in `modules/ZalithLauncher/libs/` (gitignored, never commit it).
