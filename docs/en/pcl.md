# PCL multiplayer (experimental)


> Chinese is the primary edition of this page; this English text is a translation. If they differ, the Chinese version wins.
PCL multiplayer shares the same EasyTier + Scaffolding core as
[Terracotta multiplayer](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/terracotta.md).
The difference is the node source and room-code target: PCL mode uses the
PCL-CE public EasyTier nodes and supports PCL-CE 3.0 Scaffolding room codes
`U/XXXX-XXXX-XXXX-XXXX`, so it should interoperate with PCL-CE 3.0 clients
using Scaffolding rooms.

> ⚠️ **Experimental**: the protocol follows the public implementation, but
> cross-client play has **not been verified on physical devices yet**.
> Do not treat it as proven working. Please report failures with logs.

## Entry

Top bar "Multiplayer" → switch the bottom mode to "PCL". The launcher PCL
page has the tutorial on the left and, on the right, the title/intro, the
**Enable multiplayer switch** (shared with the in-game page, same notice
flow — you can turn it on here first) and host/guest entry steps. Host /
guest actions themselves only work **in game**: in-game menu →
"Multiplayer" → "PCL". Closing the in-game page returns to the game.

## Before you start (host and guest)

Same as Terracotta:

1. Open the "Multiplayer" page (right side of the launcher PCL page, or the in-game page), turn on **Enable multiplayer** and confirm the notice; if it is off in game, the enable card is shown there first — finish the notice/permission flow in place, no need to quit and relaunch;
2. Allow notifications so the background service is less likely to be killed;
3. Turning the switch on **before launching the game** is the smoothest order; enabling it in game also works — finish the flow on the in-game page, then pick Host/Guest;
4. The first Host / Guest tap requests **VPN permission** (EasyTier virtual
   network card); you must allow it.

## Host

1. Enter a single-player world, press `Esc` → "Open to LAN" → "Start LAN World".
   Without this step hosting stays stuck scanning;
2. In-game floating menu → "Menu" → "Multiplayer" → bottom "PCL" → "I want to host";
3. Wait for scanning and room startup; the room code
   `U/XXXX-XXXX-XXXX-XXXX` is shown and copied automatically;
4. Send the code to your friend. Leaving the world or tapping "Exit" closes
   the room and the code expires immediately.

## Guest

1. Launch the game to the title screen, in-game menu → "Multiplayer" → "PCL"
   → "I want to join";
2. Paste the host's room code (spaces, hyphens and the `U/` prefix are
   normalized automatically; the detected type is shown under the field);
3. Wait for "Joining room" to finish; "Joined room" means success;
4. Back to the title screen → "Multiplayer" → refresh and double-click the
   lobby entry; if it is missing, use "Copy backup address" with
   "Direct Connect" (the backup address does not support offline accounts).

**Game version and mods must match the host**, or you can connect but not enter.

## PCL vs Terracotta

| | Terracotta | PCL |
|---|---|---|
| Core | EasyTier + Scaffolding | Same (shared) |
| Nodes | Terracotta / HMCL node list | PCL-CE public EasyTier nodes (falls back to built-in public nodes) |
| Room code | `U/XXXX-XXXX-XXXX-XXXX` | Same (Scaffolding format) |
| Interop target | ZyNova on both sides and Scaffolding clients | PCL-CE 3.0 Scaffolding rooms |
| Status | In regular use | Experimental, not verified on physical devices |

## Troubleshooting

| Symptom | Fix |
|---|---|
| Hosting stuck scanning | Make sure the world is open to LAN first |
| "Invalid invite code" | The code itself is invalid or the host room is closed; ask for a new code |
| Cannot connect with PCL-CE | Confirm the other side uses a Scaffolding room (3.0); old PCL lobby codes do not interoperate. Still failing: send logs |
| Joined but no lobby in the list | Use "Copy backup address" with "Direct Connect"; check versions and mods match |
| Drops / lag | Try another network, do not stack accelerators; the host should not pause the game |

Logs: "View logs" on the Multiplayer page; attach the core log when reporting
(it contains network addresses).

See also [Terracotta multiplayer](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/terracotta.md),
[Hongshi multiplayer](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/hongshi.md) and
[SakuraFrp](https://github.com/zzy89216-gif/ZyNova/blob/main/docs/en/frp.md).
