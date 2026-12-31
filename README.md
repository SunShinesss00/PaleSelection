# PaleSelection

A Paper plugin that draws a red particle outline around each OP player's current WorldEdit selection.

## Requirements

- Paper 26.3
- Java 25
- WorldEdit 7.4.6

## Features

- Red dust particles outline the selection's bounding cuboid.
- Particles are sent only to the player who owns that WorldEdit selection.
- The outline refreshes automatically while the selection changes.
- Non-OP players are blocked from WorldEdit commands and from using the default wooden-axe wand.
- No WorldEdit files are modified.

## Build

Run:

```bash
gradle clean build
```

The plugin JAR is created in `build/libs/`.

GitHub Actions also builds the plugin on every push to `main`. Download the JAR from the workflow run's Artifacts section.

## Install

1. Make sure WorldEdit is installed on the Paper server.
2. Put `PaleSelection-1.0.0.jar` into the server's `plugins` folder.
3. Restart the server.

**Note:** the wand protection covers WorldEdit's default wooden-axe wand. If your WorldEdit configuration uses another wand item, update the item check in `PaleSelection.java` before building.
