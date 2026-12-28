# AI Agent

## What it is

Not a chat box: it is an agent that calls launcher tools directly —
installing the game itself / modpacks / resources, editing instance settings, reading and writing `options.txt`, querying favorites, launching the game and more.

## Configuration

1. Settings → AI settings.
2. Enter a DeepSeek API key (the default provider; the base URL can be changed).
3. Tap "Fetch model list" and pick a model.
4. Choose a permission mode:
   - **Full control** (default): tools run directly, no step-by-step prompts;
   - **Confirm operations**: asks before every write.

## Message rendering

- Assistant replies render **Markdown**: headings, lists, tables, code blocks, quotes and links all display properly;
- Code blocks get their own block and scroll horizontally, so long commands do not stretch the page;
- User messages are right-aligned and adapt their width (up to ~82% of the screen), never a card across the full width;
- During streaming the body keeps updating without re-parse jank while scrolling;
- Since the 28.9.1 beta: model reasoning is shown collapsed to one line by default, tap to expand (selectable); a spinner shows while thinking. Stable does not show it yet.

## What it can do

- Install games / modpacks / mods / resource packs / shaders / worlds;
- Change an instance's renderer, Java, memory, JVM arguments and so on;
- Read instance config and `options.txt`;
- Query favorites and remove them;
- Check the current song and play / pause / switch tracks / start a track by title;
- Launch the game and read logs (within tool limits).

## Safety boundaries

- Permission mode, loop detection, a cap of 40 tool-call rounds per task, the stop button and the write audit log are always kept.
- File tools can only reach the game directory and launcher data directories; deleting a game-directory file moves it
  into `.recycle_bin` first (restorable), while Download / gallery cleanup goes through the public-storage tools and
  must be confirmed first.
- Audit records are redacted (API keys, passwords and similar fields) before they are written or exported.
- Do not let it run instructions from unknown sources; never paste your API key into the chat.
- Double-check the target it reported before it overwrites something.
