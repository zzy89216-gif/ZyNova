# Which APK to download

The website and intro pages link only the **universal package** — no choice to make. The Release assets also carry per-ABI packages with identical features and a smaller size; download one only if you know your architecture:

| File | Devices | Notes |
|---|---|---|
| `ZyNova-<version>.apk` | All Android devices | Universal, all ABIs (arm64-v8a / armeabi-v7a / x86 / x86_64); the only package the website and intro pages link |
| `ZyNova-<version>-arm64-v8a.apk` | arm64 devices | Per-ABI package, Release assets only |
| `ZyNova-<version>-armeabi-v7a.apk` | 32-bit ARM devices | Per-ABI package, Release assets only |
| `ZyNova-<version>-x86.apk` | x86 devices | Per-ABI package, Release assets only |
| `ZyNova-<version>-x86_64.apk` | x86_64 devices | Per-ABI package, Release assets only |

- The LTW-Turbo, Krypton Wrapper and MobileGL renderers ship arm64-only libraries and **still work in the universal build on arm64 phones**; other architectures simply do not see those three options.
- Each release has 6 assets: the 5 APKs above plus the obfuscation mapping `mapping.universal.zip` for de-obfuscating crash stacks. Regular users do not need it.
