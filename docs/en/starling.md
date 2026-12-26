# Starling (third-party, built into the download page)

The Starling card at the top of the game-version download page, next to Minecraft 26.3 and other versions, is an entry to a third-party standalone app.

- **What it is**: Starling is a Rust rewrite of Minecraft Java Edition with native Vulkan rendering. It **plays Minecraft 26.3 only**. It is not a ZyNova renderer or plugin.
- **ZyNova only launches it**: tapping the card opens Starling's own launcher; everything else is its own separate set — account, worlds, mods (its own format), key bindings and touch controls are natively adapted and untouched by ZyNova, with no data shared with ZyNova's `.Minecraft`. First launch needs its own Microsoft sign-in (the account must own Java Edition) and about 2GB of game files.
- **Separate folder**: the embedded official package is extracted to the public folder `ZyNova/Starling/`, alongside `.Minecraft` and `logs`, with no conflicts.
- **Which package embeds it**: official Starling 0.9.3 (arm64-v8a, about 91MB) is embedded only in the **arm64-v8a package**; the universal package does not carry it and does not grow. In the universal package, tapping the card opens the official download page. First use installs through the system installer (allow ZyNova to install unknown apps); after that, every tap launches it directly.
- **Compliance**: based on [Starling](https://github.com/starling-client/starling) (PolyForm Shield 1.0.0 + Starling Additional Terms). The official package is embedded unmodified and not re-signed, and its logo is not used to pass it off as a ZyNova feature. ZyNova is completely free, with no ads and no paid unlocks.
