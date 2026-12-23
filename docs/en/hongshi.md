# Hongshi multiplayer (experimental)


> Chinese is the primary edition of this page; this English text is a translation. If they differ, the Chinese version wins.
Hongshi multiplayer is a **public relay tunnel**: the host registers the local
Minecraft LAN port with a Hongshi node and gets a `<node>:<public port>`
address; guests paste that address into "Multiplayer → Direct Connect" and
**need to install nothing**. The host tunnel is implemented in pure Kotlin
inside the launcher; no extra core binary is needed.

> ⚠️ **Experimental**: the tunnel follows the open-source protocol and has
> **not been verified on physical devices yet**. Do not treat it as proven
> working. Nodes and protocol are maintained by a third party and may change;
> please report failures.

## Entry

Top bar "Multiplayer" → switch the bottom mode to "Hongshi". It also works
in game: in-game menu → "Multiplayer" → "Hongshi"; closing returns to the game.

## Host

1. Enter a world first, press `Esc` → "Open to LAN" → "Start LAN World",
   and note the port (default 25565; use the actual port if changed);
2. Open "Multiplayer" → "Hongshi" and pick a node (the list loads
   automatically; tap refresh on failure);
3. Enter the local LAN port and tap "Start" to create the tunnel;
4. The public address `<node>:<port>` is shown; tap "Copy" and send it to
   your friends;
5. Tap "Stop" when done. The address changes every time; do not cache it.
   Guests disconnect when the host leaves the world or stops the tunnel.

## Guest

1. Ask the host for the public address (for example `cd.hongshi.site:34575`);
2. Title screen → "Multiplayer" → "Direct Connect", paste the address;
3. No ZyNova install and no switches needed.

**Game version and mods must match the host**, or you can connect but not enter.

## Notes

- Hongshi needs a **direct network**: if the node domain resolves to
  `198.18.x.x` through a proxy / VPN (fake-IP), the tunnel fails immediately
  and the page warns you first. Turn the proxy / VPN off or switch networks.
- The relay only forwards bytes and does not parse the game protocol. Do not
  post the address publicly; anyone with it can connect.
- Nodes are a third-party public service; bandwidth, player limits and
  availability depend on the node. Switch nodes or networks if unreachable.

## Troubleshooting

| Symptom | Fix |
|---|---|
| Node list fails / empty | Tap refresh; make sure the network is direct, turn off proxy / VPN |
| Node unreachable | Pick another node, or switch between Wi-Fi and mobile data |
| Fake-IP / 198.18.x.x warning | The current network goes through a proxy or VPN; turn it off and retry |
| Tunnel is up but friends cannot join | Check the local port matches the LAN port, the host is still in the world, and the address is copied correctly |
| Guests drop after joining | The host should not pause the game; do not stack accelerators; try another node |

See also [Terracotta multiplayer](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/terracotta.md),
[PCL multiplayer](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/pcl.md) and
[SakuraFrp](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/frp.md).
