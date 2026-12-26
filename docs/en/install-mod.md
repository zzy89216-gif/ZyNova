# Installing mods

1. Download → Mods, pick a platform and game version.
2. Search, open the project and install it to an instance.
3. Installing from a project page installs only the chosen file; required/optional dependencies are listed in the install dialog — open each one to install it. Only quick install from version management, favorites quick download and AI installs download required dependencies recursively. Check the task panel if a dependency is missing.
4. Tapping the same resource again never starts a duplicate; a notice says it is already downloading / installing.
   Progress and cancel live in the top task bar.

You can also drop `.jar` files into the instance `mods/` folder, but the launcher cannot verify dependencies that way.

Trust warning: mods run in the game process and share the launcher's trust domain — a malicious mod can read account tokens, AI API keys and other private app data, and the launcher cannot isolate it. Only install mods and modpacks from sources you trust; see [Data and privacy](data-and-privacy.md).

With "Mod API lock" on (default), required APIs such as the Fabric API do not appear in search results and cannot be installed manually. Turn it off in Settings → Advanced settings to treat them like ordinary mods and search, install, delete or disable them yourself.
