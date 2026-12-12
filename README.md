# Coffee Workshop: Rebrewed

Coffee Workshop: Rebrewed is an unofficial port of Coffee Workshop for Minecraft 1.20.1 on Forge, with textures redrawn in the JAPPA style. It adds specialty coffee, baked desserts, new crops, and machines for preparing café food and drinks.

`langball` created the original [Coffee Workshop](https://github.com/0999312/CoffeeWorkshop) mod. `Gvxwsur` ported it to Minecraft 1.20.1 and reworked the textures.

This project is licensed under [LGPL-3.0-or-later](LICENSE.txt). See [Third-party notices](THIRD_PARTY_NOTICES.txt) for the MIT license covering the original mod’s code and assets.

## Forge client tests

With JDK 17 installed, run the following command in a graphical desktop session.

```powershell
.\gradlew.bat runClient -PclientTest -PskipTechCompatRuntime -PskipRestoredCompatRuntime
```

The test creates an isolated superflat world in `build/forge-client-test`, checks item and block models, and opens all six machine screens. It verifies slot layouts, processing progress, espresso and soda water production, coolant synchronization, and JEI recipe transfers.

Leave the game window untouched during the test. On success, the client logs `Forge client test passed` and exits automatically. Screenshots are saved in `build/forge-client-test/screenshots`.

Run `.\gradlew.bat runGameTestServer -PskipTechCompatRuntime -PskipRestoredCompatRuntime` to check machine recipes, fuel and coolant filtering, hopper collection, and recipes that require full drinks.

Run `.\scripts\capture-gallery.ps1` to capture and replace the three screenshots in `publish/gallery`. Each image is limited to 2,000,000 bytes.
