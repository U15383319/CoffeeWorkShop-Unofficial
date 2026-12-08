# 历史移除与未完成内容盘点（Legacy / Removed Content）

本文档记录在 **Coffee Workshop: Rebrewed**（基于原版 Minecraft 1.12.2 **Coffee Workshop v1.2.8.1** 移植）的资源目录中发现的历史遗留素材，包含原作者早期移除或未完成的功能、器具、方块、饮品与甜点，供后续版本规划与取舍参考。

---

## 一、旧版手动咖啡萃取器具

原版早期曾包含多套手工萃取流程，后期引入咖啡机（`coffeemachine`）与冷萃壶（`coldbrew_pot`）后逐步移除。

| 内容 | 遗留资源位置 | 说明 |
| --- | --- | --- |
| **摩卡壶（Moka Pot）** | `models/item/moka_top.json`、`moka_bottom.json`、`moka_pot_unheated.json`、`moka_pot_heated.json` | 4 个完整 3D 模型（均使用原版方块贴图）。旧机制为组装上下座装填粉水、加热萃取后倒出黑咖啡并返还上下座；现体系中与低成本意式咖啡机定位重合。 |
| **土耳其咖啡壶（Turkish Coffee Pot）** | `models/item/turkey_coffee_pot.json`、`turkey_coffee_pot_unheated.json`、`turkey_coffee_pot_heated.json`、`models/block/coffee_turkey_plate.json`、`blockstates/coffee_turkey_plate.json` | **已于 `1.1.0` 恢复**（独立明火煮制路线：铜壶装粉+香料+糖+水，支持熔炉/烟熏炉/篝火煮制，倒出专属「土耳其咖啡」并返还空壶，支持摆盘）。 |
| **滴滤 / 手冲咖啡壶（Coffee Pot）** | `models/block/coffee_pot.json`、`coffee_pot_1~4.json`、`models/item/pot.json` | 5 阶段方块模型（空壶 → 放白色滤纸 → 加粉冲泡 → 浸湿滤纸）及手持壶模型。需要多步右键交互状态机，且如无独立单品咖啡线则与美式/冷萃定位重叠。 |

---

## 二、已移除或未完成的机器与咖啡馆家具

| 内容 | 遗留资源位置 | 说明 |
| --- | --- | --- |
| **汽水机与苏打饮品线（Soda Machine）** | `blockstates/soda_machine_{bottom,top}.json`、`models/block/soda_machine_{bottom,top}.json`、`textures/block/model/coffee/lemon_beverage.png`、`lang/zh_cn.json` 中 8 条 `soda_drink*` 词条 | 双格高机器模型及 8 种碳酸饮品词条（苏打水、可乐、樱桃可乐、柠檬/苹果/莓果/可可/香草苏打）。正式版已彻底砍掉汽水线，仅保留烘焙用小苏打（`soda`）。 |
| **咖啡馆吧台（Wooden / Stone Bar）** | `models/block/bar_wooden_{normal,inner}.json`、`models/block/bar_stone_{normal,inner}.json` | 木制与石制两种风格、各含直连与转角的 4 个方块模型，但原版下半部仅使用无任何细节的纯白混凝土（`white_concrete`），外观属未完成占位方块，暂不恢复。 |
| **留声机（Phonograph）** | `models/item/phonograph.json` | 基于唱片机与铁砧材质的复古留声机 3D 模型，推测早期计划用于播放模组自带的 3 张唱片。 |

---

## 三、已移除或废弃的饮品、烘焙食材与蛋糕

| 内容 | 遗留资源位置 | 说明 |
| --- | --- | --- |
| **胡萝卜装饰蛋糕（Carrot Cake）** | `blockstates/cake_carrot.json`、`models/block/cake_carrot_{uneaten,slice1..6}.json`、`textures/block/cake_carrot_*.png`、三语 `block.coffeework.cake_carrot` | **已于 `1.1.0` 恢复**（补齐 JAPPA 物品图标 `cake_carrot.png`、合成配方与掉落表，可放置并逐片食用）。 |
| **脏脏包（Dirty Pastry Bun）** | `textures/item/dirty_pastry_bun.png` | **已于 `1.1.0` 恢复**（补齐物品模型、由巧克力可颂+巧克力奶油+可可粉合成的配方与三语词条）。 |
| **节日可可与旧风味咖啡摆盘** | `blockstates/` & `models/block/` 中的 `cocoa_gingerbread_plate`、`cocoa_marshmallow_plate`、`coffee_cheese_plate`、`coffee_icecream_plate` 等，以及对应的 `textures/block/model/coffee/{cocoa_gingerbread,cocoa_marshmallow,coffee_cheese,coffee_icecream}.png` | **姜饼可可、棉花糖可可、芝士咖啡、冰淇淋咖啡已于 `1.1.0` 恢复**（完整补齐手持杯、摆盘方块、增益效果与 TAN 联动）；同批的 `coffee_american_plate`、`coffee_milk_plate`、`coffee_cream_plate`、`coffee_vanilla_plate`、`coffee_berry_plate`、`coffee_mint_plate`、`strong_cocoa_plate` 则已重命名并入现有美式/拿铁/香浓可可体系。 |
| **旧版基础黑咖啡** | `models/item/coffee.json`、`coffee_ice.json`、`coffee_plate.json`、`coffee_ice_plate.json`、`blockstates/coffee_plate.json` | 早期直饮黑咖啡模型，后由 `espresso` 与 `coffee_americano` 体系取代。 |
| **轻度烘焙咖啡线（Light Roast）** | `textures/item/coffee_{bean,powder}_light.png`、`models/item/coffee_{bean,powder}_light.json`、三语词条 | 贴图、模型与词条齐全，但无差异化饮品配方与用途。 |
| **Freddo 冰咖啡系列** | `lang/en_us.json` 与 `lang/ja_jp.json` 中的 `coffee_freddo_ice`、`coffee_freddo_caramel_ice`、`coffee_freddo_mocha_ice` | 仅残留英日词条，无模型、贴图与物品注册。 |
| **黄油桶 / 奶油桶** | 三语 `item.coffeework.bucket_butter`、`item.coffeework.bucket_cream` | 仅残留语言词条，正式版改为普通物品形态。 |

---

## 四、仅重命名或合并的遗留文件（功能仍在）

- `models/item/clay_oven.json` / `clay_oven_on.json`：现注册为 `oven_off` / `oven_on`。
- `models/item/coldbrew_pot_finished.json`：现由 `coldbrew_pot` 方块的多阶段状态表示。
- `models/item/crop_coffee.json`：早期平面作物模型，现为 3D 灌木 `coffee_tree`。
- `models/block/bag.json`：空袋子方块模型，物品 `bag` 仍保留。
