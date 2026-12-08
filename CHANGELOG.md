# Changelog

All notable changes to **Coffee Workshop: Rebrewed** (`coffeework`) are documented in this file.

This project is an unofficial Minecraft Forge 1.20.1 port and visual remaster based on **Coffee Workshop v1.2.8.1** (Minecraft 1.12.2) by **langball**.

---

## [1.1.0+forge.1.20.1]

### Added
- **Turkish Coffee Brewing Line** (standalone open-heat route separate from the Coffee Machine):
  - Restored **Turkish Coffee Pot** (`turkey_coffee_pot`, craftable from copper ingots and sticks), unheated filled pot (`turkey_coffee_pot_unheated`, filled with coffee powder, spices, sugar, and water), and brewed pot (`turkey_coffee_pot_heated`, cookable in furnaces, smokers, or over campfires).
  - Restored **Turkish Coffee** (`coffee_turkey`) and its placeable plated block (`coffee_turkey_plate`), returning the empty pot upon pouring and granting bold Speed II, Haste II, Caffeine II, Relax II, and brief Fire Resistance.
- **Restored Specialty Drinks & Desserts**:
  - Restored **Gingerbread Cocoa** (`cocoa_gingerbread`), **Marshmallow Cocoa** (`cocoa_marshmallow`), **Cheese Foam Coffee** (`coffee_cheese`), and **Ice Cream Coffee** (`coffee_icecream`), each with handheld cup models, placeable plated blocks, distinctive drink buffs, and Tough As Nails hydration/temperature support.
  - Restored placeable **Carrot Cake** (`cake_carrot`) with a new JAPPA-style item icon and frosting recipe.
  - Restored **Dirty Chocolate Bun** (`dirty_pastry_bun`) crafted from a Chocolate Croissant, Chocolate Cream, and Cocoa Powder.
- **Café Bar Counters**:
  - Restored **Wooden Café Bar Counter** (`bar_wooden`) and **Stone Café Bar Counter** (`bar_stone`) with automatic straight, outer-corner, and inner-corner connections and full countertop support for machines, cakes, and plated drinks.
- **Guidebook & Localization**:
  - Added a **Turkish Coffee Pot** entry and **Café Bar Counters** spotlight page to the bilingual Patchouli guidebook (`en_us` / `zh_cn`), plus full `en_us`, `zh_cn`, and `ja_jp` translations for all restored items and blocks.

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
