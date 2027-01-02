# Updating the launcher

- In-app updates compare `versionCode`; replacing an APK with the same version code will not prompt users. The current stable release has versionCode 2905000.
- Older builds (28.9.9 / 28.9.14 and earlier) may not prompt for this update in-app; download the universal APK from the website or the Release and install it over the old one manually — settings, accounts and version configs are kept.
- Overwriting keeps instances, accounts and settings.
- Upgrading from an older build runs a one-time **full-screen migration** into `/ZyNova/.Minecraft`
  when game data is still in private storage; you tap Next when it finishes.
- Back up important worlds before a major update (no need to uninstall; just install over the top).
