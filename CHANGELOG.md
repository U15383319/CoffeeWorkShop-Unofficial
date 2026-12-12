# Coffee Workshop: Rebrewed

## 1.1.0+forge.1.20.1

**Minecraft 1.20.1 · Forge 47.3.0 or later in the 47.x series · Java 17**

### Drinks and desserts

- Brew Turkish coffee in a copper pot. Fill it with coffee powder, spices, sugar and water, heat it in a furnace, smoker or over a campfire, then pour a cup and reuse the pot.
- Serve gingerbread cocoa, marshmallow cocoa, cheese foam coffee and ice cream coffee. Each drink has its own effects and can be served on a plate.
- Slice a carrot cake at the table or coat a chocolate croissant with chocolate cream and cocoa powder to make a dirty chocolate bun.
- Use baking soda, glass cups and the same coolants as the ice cream machine to make sparkling water in the soda machine. Mix full glasses into flavored sodas, cola or iced nitro Americanos. Only full drinks can be plated.
- Instant coffee boxes now hold nine instant coffee sticks. Unpack a box and brew each stick with a cup and water.

### Machines

- Feed ingredients from above, supplies from the sides and collect products and empty containers below.
- Machine screens use a furnace-style layout with progress indicators. JEI shows machine recipes and supports ingredient transfer, while Jade displays processing progress and cold brew stages.

### Art and translations

- Refined cake, mousse and dough textures, corrected cake icons and fixed texture alignment on processing machines.
- Added soda machine and Turkish coffee pot entries to the English and Simplified Chinese Patchouli guides. The new items and blocks also have Japanese translations.

---

## [1.0.0+forge.1.20.1]

### Added
- **Full 1.20.1 Forge Port (based on v1.2.8.1)**:
  - All five GUI processing machines (**Thermal Grinder**, **Coffee Machine**, **Ice Cream Machine**, **Thermal Roller**, and **Clay Oven**) with hopper automation support, plus the 7-stage placeable **Cold Brew Pot**.
  - Complete café roster: 50+ beverages (multi-serving cups, plated drinks, cold brew, hot & iced cocoa, and seasonal specialties), 140+ baking ingredients, breads, sandwiches, and pastries, and 20+ placeable, sliceable cake blocks.
  - Crops & worldgen: naturally generating **Coffee Trees** and **Blueberry Bushes**, novice Farmer villager trades for coffee seeds, craftable **Vanilla Seeds** (8 growth stages), and **Sodium Bicarbonate Ore** generation.
  - Custom status effects (**Caffeine**, **Relax**, and **Golden Heart**) and music disc support.
  - Full **English (`en_us`)**, **Simplified Chinese (`zh_cn`)**, and **Japanese (`ja_jp`)** localization.
- **Modernized Ore Progression**:
  - Added **Raw Sodium Bicarbonate** (`raw_soda`) with vanilla-style Fortune and Silk Touch loot table behavior.
  - Added rare **Deepslate Sodium Bicarbonate Ore** (`deepslate_soda_ore`) using a trapezoid Overworld distribution (`Y = -16` to `80`, peaking at `Y = 32`).
- **JAPPA-Style Texture Overhaul**:
  - Redesigned item textures, placed cake block textures, vanilla crop growth stages, 3D coffee/blueberry bush foliage, ore blocks, and status effect icons to match Minecraft 1.14+ / 1.20.1 vanilla art direction.
  - Added a new mod logo emblem (`logo.png`).
- **Advancements**:
  - Built a 25-node **Coffee Workshop** advancement tree covering crops, processing machines, baking, cakes, and signature drinks, with proper toast/chat announcements and per-item progress tracking on collection goals.
- **Optional Mod Integrations**:
  - **JEI (Just Enough Items)**: Dedicated recipe tabs, clickable machine GUI progress arrows, and `+` recipe transfer support for all five GUI machines.
  - **Patchouli**: Bilingual (`en_us` / `zh_cn`) **Coffee Workshop Guide** (`coffeework:coffee_guide`) craftable with a Book and Coffee Seeds.
  - **Jade**: HUD tooltips for machine progress, crop growth, cold brew steeping, and block info.
  - **Create / Mekanism / Thermal Expansion / Immersive Engineering**: Optional crushing and pulverizing recipes (including Deepslate Sodium Bicarbonate Ore and Raw Sodium Bicarbonate).
  - **Tough As Nails**: Thirst and temperature support for hot and iced café drinks.
  - **Tea Story**: Optional tea-inspired café drink recipes.
  - **AppleSkin** & **Torcherino**: Food HUD and machine tick-acceleration compatibility.
