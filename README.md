# Coffee Workshop: Rebrewed

Coffee Workshop: Rebrewed is an unofficial port of Coffee Workshop for Minecraft 1.21.1 on NeoForge, with textures redrawn in the JAPPA style. It adds specialty coffee, baked desserts, new crops, and machines for preparing café food and drinks.

`langball` created the original [Coffee Workshop](https://github.com/0999312/CoffeeWorkshop) mod. `Gvxwsur` ported it to Minecraft 1.20.1 and reworked the textures.

This project is licensed under [LGPL-3.0-or-later](LICENSE.txt). See [Third-party notices](THIRD_PARTY_NOTICES.txt) for the MIT license covering the original mod’s code and assets.

## Development setup

The `master` branch targets Minecraft 1.21.1, NeoForge 21.1.266, and JDK 21. The Forge version for Minecraft 1.20.1 is available on the `1.20.1-forge` branch.

- `./gradlew build` builds the mod JAR in `build/libs`.
- `./gradlew runGameTestServer` checks recipes for all six machines, fuel and coolant filtering, hopper collection, soda machine cooling, and recipes that require full drinks.
- `./gradlew runClient` launches the development client. Saves and configuration files are stored in `run-neoforge/client`.

Development runs load JEI and Jade by default. Add `-PskipCompatRuntime` to test without optional mods.

## Client tests and gallery screenshots

On Windows, run `./scripts/capture-gallery.ps1` from the repository root in a graphical desktop session. Add `-Offline` if the dependencies are already cached.

The script creates an isolated Creative mode world in `build/gallery-run`, checks item and block models, and opens all six machine screens. It verifies slot layouts, processing progress, and synchronization of the soda machine’s remaining cooling time. Screenshots of the machine screens are saved in `build/gallery-output/machines`.

Leave the game window untouched while the script runs. The client hides the HUD, captures three scenes, and exits automatically. The script checks the timestamps and sizes of the screenshots before replacing the three matching PNG files in `publish/gallery`. Each image is limited to 2,000,000 bytes.
