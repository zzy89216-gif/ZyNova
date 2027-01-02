# Server Radar (not in a release yet)

> This feature is merged into the development mainline but **not yet in a
> release** (the current release is still 28.9.9).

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
