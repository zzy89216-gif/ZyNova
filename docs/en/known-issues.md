# Known issues and limits

- **MobileGlues crashes on startup on Minecraft 26.3 and later**: this is an upstream renderer defect (a
  division by zero while initialising the renderer). Upstream MobileGlues 2.0.1.1 still does not fix it
  (the relevant upstream issue is still open); the ZyNova build carries a buffer-alignment
  fix patch, not yet verified on a real device, so the block stays for now. Manually picking MobileGlues for 26.3+ is blocked with an explanation; the default/automatic choice falls back to Ironized Zink automatically.
- The install button on resource download rows is not disabled per session yet: tapping it again gives a
  readable notice, never starts a duplicate and is no longer reported as an error; trust the top task bar
  for progress.
- Ironized Zink needs a working Vulkan driver; if it fails, lower its OpenGL version or use MobileGlues / GL4ES.
- LTW-Turbo and MobileGL are arm64-only and experimental.
- **PCL multiplayer / Hongshi multiplayer are experimental**: the protocol and UI are in place, but
  cross-client interoperability has not been verified on two real devices. Hongshi needs a direct network:
  if the system resolves the node domain to `198.18.x.x` (proxy / VPN fake-IP), the tunnel fails with
  `Connection reset`; turn off the proxy/VPN or switch networks and retry. Hongshi depends on the third-party
  `hongshi.site` relay, whose service and protocol may change at any time; please report failures with logs.
- Background blur still costs something on very low-end devices (capped at 24dp, 12dp on <=4-core devices).
- Export supports Modrinth only.
- **If a third-party auth server only supports `http://`, the password travels over plaintext HTTP**: this version
  still keeps the global cleartext policy (so such servers keep working); sign in on a trusted network or ask the
  server owner to enable HTTPS.
- **File sharing through the file manager has a broad FileProvider scope** (the whole shared storage): only share
  files you have checked yourself; this will be narrowed in a later version.
- **Extraction limits**: one extraction is capped at 20 GB cumulative (or half of free space, whichever is smaller)
  and 200,000 entries; oversized modpacks or malformed archives abort with an error.
- Uninstalling clears private app storage (runtimes, favourites archive, accounts, settings); game data under
  `/ZyNova` is kept.
- In mainland China, under-18 launching (self-reported age group from first launch) is limited to
  Friday / Saturday / Sunday and public holidays, 20:00-21:00, excluding makeup workday weekends;
  other regions have no such window (guardian consent per local law).
- Holiday data for the under-18 time window is updated per year. Once the system year passes the data year, open
  days are no longer distinguished: launching is allowed every day only within 20:00-21:00, with an expiry notice.
