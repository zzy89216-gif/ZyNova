# Installing from favorites

## One-tap download into the current instance

When you reach the resource pages from "Version settings → Resources → Download resources", the favorites page carries that instance's context:

- A download button appears at the right of each card; one tap downloads and installs the resource into that instance.
- Required dependencies (for example a mod's required libraries) are downloaded and installed together, so you do not have to hunt them down.
- If a required dependency really cannot be found, the app says exactly what is missing instead of pretending the install succeeded.

Entered from Home, the download center or other entries there is no instance context, so **no single-item quick-download button is shown**; tap a card to pick a version and instance. For quick download, come in through the target instance's "Version settings → Resources".

## Install several at once; favorites without a version for this instance are hidden

- Online favorites can be checked several at a time (or all at once) and installed together into the current instance with "Install selected"; required dependencies are still filled in automatically.
- The page checks favorites against the current instance's Minecraft version and loader: a favorite confirmed to have no version for this instance is simply not shown (not greyed out), the page says how many are hidden, and switching instance brings them back. When the check cannot be completed (for example offline), favorites stay visible.
- Local archive entries can also be checked and installed together; entries confirmed not to match the target instance are skipped and reported in the result, while the entries themselves are never hidden — delete, export and details stay available.

## Local archive

- With an instance context, "Install" copies straight into that instance (also filling in recognizable dependencies) without asking for an instance.
- Without a context, the instance list is still shown.
- Files that cannot be identified online are copied directly and dependencies must be added manually.
- A version pre-check runs before installing: when the file's tagged Minecraft version clearly disagrees with the target
  instance you are asked first (you can still install anyway); incomplete platform metadata falls back to a direct copy
  with a "check dependencies manually" note instead of an unknown error.
