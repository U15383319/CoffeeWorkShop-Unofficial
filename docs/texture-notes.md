# 开发记录：物品贴图变体差异与特殊造型说明

记录日期：2026-12-02。本文档用于记录 Coffee Workshop 移植版中同类型物品变体数量不对称的现状与原因，以及在 JAPPA 风格贴图升级过程中发现的特殊造型、命名例外、共用贴图和原版废案资源，供后续贴图维护与继续升级参考。

---

## 1. JAPPA 贴图升级进度概览

当前 [src/main/resources/assets/coffeework/textures/item](../src/main/resources/assets/coffeework/textures/item) 共 297 张物品贴图：

- **已升级（295 张，物品贴图全量收官）**：
  - `berry`（23 张）与 `lemon`（23 张）：来自手绘 JAPPA 成品包，其中 18 张含金属模具/铁碗贴图已无损重映射至贴近 MC 原版 1.14+ 铁器的微冷中性灰 `PAN_PAL`。
  - 其余口味、无后缀原味、同模板模具/铁碗及卡仕达酱（148 张，含 `custard.png`）+ 7 个空铁器容器（`iron_bowl`、`cake_model`、`cake_model_square`、`cake_model_plate`、`small_model`、`mixing_bowl`、`mooncake_model`）：由 [scripts/jappa_cake_upgrader.py](../scripts/jappa_cake_upgrader.py) 自动生成。
  - 月饼（2 张：`mooncake.png`、`mooncake_raw.png`）与舒芙蕾（4 张：`souffle*.png`，烤碗金属色调已对齐原版铁灰 `PAN_PAL`）：来自手绘 JAPPA 成品包。
  - 粉末类（9 张：`yeast`、`spices` 手绘 + `chocolate_chip`、`cocoa_powder`、`coffee_powder`、`coffee_powder_light`、`flour`、`ice_slag`、`soda` 由 [scripts/jappa_powder_upgrader.py](../scripts/jappa_powder_upgrader.py) 生成）。
  - 瓶装糖浆类（7 张：`syrup_brown`、`syrup_chocolate` 手绘 + `syrup_full`、`syrup_vanilla`、`syrup_fruit`、`syrup_mint`、`syrup_empty` 由 [scripts/jappa_syrup_upgrader.py](../scripts/jappa_syrup_upgrader.py) 生成）。
  - 板类与麻布（8 张：`plate_dough` 手绘 + `plate_dough_pastry`、`plate_dough_ginger`、`plate_ginger`、`plate_pastry_raw`、`plate_pastry`、`plate_iron`、`bag_cloth` 由 [scripts/jappa_dough_upgrader.py](../scripts/jappa_dough_upgrader.py) 生成）。
  - 植物与豆/种子类（10 张：`blueberry`、`blueberry_bush`、`coffee_tree`、`cocoa_bean`、`coffee_bean`、`coffee_bean_light`、`coffee_bean_raw`、`coffee_seeds`、`vanilla_seeds`、`vanilla`；其中 `seed_coffee.png` 已重命名为 `coffee_seeds.png`，`blueberry_bush` 与 `coffee_tree` 已加浓蓝莓/咖啡果点）。
  - 面包与烘焙点心类（25 张：`dough_bagel`/`bagel`、`dough_baguette`/`baguette`、`dough_bread_round`/`bread_round`、`dough_bread`、`dough_toast`（铁吐司模已对齐原版铁灰 `PAN_PAL`）/`toast`、`dough`、`dough_cookie`、`dough_ginger`、`dough_pastry`、`ginger_bread`、`ginger_bread_man_raw`/`ginger_bread_man`、`puff_raw`/`puff`、`hardtack_raw`/`hardtack`、`marshmallow`/`marshmallow_chocolate`/`marshmallow_roast`、`mille_feuille`、`coffee_instant_stick`）。
  - 三明治、零食与其余单品（29 张：7 张 `sandwich_*`、`tiramisu`、`brownie`、`gelatin`、4 张 `croissant*`、`cookie_black`/`cookie_black_raw`/`cookie_oreo`、`caramel`、`caramel_apple`、`cheese`、`chocolate_bar`、`d_bar`（已补齐立体棱边）、`dirty_pastry_bun`、`smore`，以及参考原版 JAPPA 贴图重绘的 `butter`、`milk_foam`、`record_blank`、`record_cw`、`coldbrew_bottle`）。
- **无需升级 / 已达标（2 张）**：`cocoa_batter.png`（可可膏）、`raw_soda.png`（粗碳酸氢钠，移植新增，已为原版 1.17+ 粗矿风格）。
- **尚未升级（0 张）**：`textures/item/` 全部 297 张物品贴图均已完成升级或已达标。
- **其他目录已升级**：
  - 状态效果图标 [textures/mob_effect/](../src/main/resources/assets/coffeework/textures/mob_effect)（3 / 3 张已全部升级：`golden_heart.png`、`relax.png`、`caffeine.png`）。
  - 灌木 3D 叶片 [textures/block/model/](../src/main/resources/assets/coffeework/textures/block/model)（6 张：`leaves_blueberry1~3.png`、`leaves_coffee1~3.png`，参考原版 1.17+ 杜鹃树叶 `azalea_leaves` 无缝重绘）。
  - 香草农作物生长阶段 [textures/block/](../src/main/resources/assets/coffeework/textures/block)（8 张：`vanilla_stage_1~8.png`，参考原版 1.14+ 小麦 `wheat_stage0~7` 生长节奏与透气枝叶风格重绘）。
  - 放置型蛋糕方块 [textures/block/](../src/main/resources/assets/coffeework/textures/block)（92 / 92 张已全部升级：9 种海绵蛋糕 + 6 种淋面装饰蛋糕 + 4 种慕斯蛋糕 + `cake_cheese` / `cake_redvelvet` / `cake_schwarzwald` / `tiramisu`，由 [scripts/jappa_cake_block_upgrader.py](../scripts/jappa_cake_block_upgrader.py) 基于原版 1.20.1 `cake_*.png` 结构与各口味 JAPPA 色板生成）。

---

## 2. 同类型物品变体不对称明细（继承自 1.12.2 原版）

以下变体数量不一致均源于 1.12.2 原模组自身的设计与分阶段迭代（半成品通过统一模板批量注册，成品甜点按现实菜品逐个手工设计），并非移植遗漏。

### 2.1 蛋糕类 9 种核心口味矩阵

9 种核心口味在**铁碗蛋糕糊、海绵蛋糕（生/模具/成品/切片）、平板蛋糕坯（生/模具/成品）、蛋糕卷、枕头蛋糕（生/模具/成品）、玛芬（生/成品）**流水线上全员齐全（9/9），但在**成品装饰蛋糕**与**慕斯蛋糕**上存在差异：

| 口味 | 基础流水线（面糊/海绵/蛋糕卷/枕头/玛芬） | 成品装饰蛋糕 | 成品蛋糕切片 | 慕斯蛋糕（生/模具/方块） |
| :--- | :---: | :---: | :---: | :---: |
| 原味（无后缀） | 全齐 | 原版 `minecraft:cake` | `cake_slices` | 无 |
| 巧克力（`chocolate`） | 全齐 | `cake_schwarzwald`（黑森林） | `cake_schwarzwald_slices` | `mousse_chocolate` |
| 咖啡（`coffee`） | 全齐 | `cake_coffee`（拿铁） | `cake_coffee_slices` | `mousse_coffee` |
| **胡萝卜（`carrot`）** | **全齐** | **无独立蛋糕（合并至 `cake_harvest`）** | **无** | 无 |
| 南瓜（`pumpkin`） | 全齐 | `cake_harvest`（丰收蛋糕） | `cake_harvest_slices` | 无 |
| 红丝绒（`redvelvet`） | 全齐 | `cake_redvelvet` | `cake_redvelvet_slices` | 无 |
| 柠檬（`lemon`） | 全齐 | `cake_lemon`（夏日） | `cake_lemon_slices` | `mousse_lemon` |
| 抹茶（`tea`） | 全齐 | `cake_tea` | `cake_tea_slices` | 无 |
| 莓果（`berry`） | 全齐 | `cake_berry` | `cake_berry_slices` | `mousse_berry` |

- **胡萝卜蛋糕合并说明**：原模组在配方中把**南瓜海绵蛋糕**与**胡萝卜海绵蛋糕**都用于合成同一个**丰收蛋糕（`cake_harvest`）**；资源包里虽残留了未注册的 `cake_carrot` 方块贴图与方块模型，但从未绘制 2D 物品贴图与切片贴图。

### 2.2 其他甜点与饮品的不对称变体

- **特殊蛋糕**：
  - **慕斯蛋糕（`mousse_*`）**：仅莓果、巧克力、咖啡、柠檬 4 种，均无切片变体。
  - **提拉米苏（`tiramisu`）**：有待冷藏、模具、方块形态，无切片变体。
  - **布朗尼（`brownie`）**：有生、模具、成品物品形态，无方块形态与切片变体。
  - **芝士蛋糕（`cake_cheese`）**：有生、模具、方块、切片及 `iron_bowl_cheese`，无海绵/蛋糕卷/枕头/玛芬系列。
- **奶油 / 冰淇淋 / 饼干冰淇淋 / 派**：
  - `cream_*`、`icecream_*`、`cookie_icecream_*` 均为 **7 种口味**（原味/牛奶或香草、巧克力、咖啡、苹果、莓果、西瓜、柠檬）。
  - `pie_*` 为 **9 种口味**，在以上 7 种基础上额外包含后期/联动食材对应的 **抹茶（`pie_tea`）** 与 **焦糖（`pie_caramel`）**。
- **舒芙蕾（`souffle*`）**：仅原味与巧克力 2 种（各含生/熟）。
- **饮品冷热差异**：氮气美式（及果味氮气美式）仅有冰饮无热饮；速溶咖啡与意式浓缩仅有热饮无冰饮。

---

## 3. 同类型物品贴图的特殊造型与脚本适配差异

在对 23 套甜点模板做 JAPPA 批量升级时，以下贴图不能按“普通口味换色”直接处理，后续如果重构模板或重新手绘需要特别留意：

### 3.1 轮廓完全不同（不可套用通用模板）

| 贴图文件 | 所属类别 | 差异说明 | 当前处理方式 |
| :--- | :--- | :--- | :--- |
| `tiramisu.png` | 成品蛋糕 | **独特的方形多层棋盘格手指饼干造型**，既不同于圆形蛋糕模板（`alpha_diff = 42`），也不同于普通枕头蛋糕；盲套模板会丢失提拉米苏的标志性侧面层次。 | 已跳过蛋糕模板脚本，并**单独完成手绘 JAPPA 升级**。 |
| `brownie.png` | 成品蛋糕/点心 | 切成块状的布朗尼单品造型，与圆形蛋糕及枕头蛋糕模板无关。 | 已跳过蛋糕模板脚本，并**单独完成手绘 JAPPA 升级**。 |

### 3.2 同轮廓但色彩/结构存在特殊差异（脚本已做特判）

以下贴图虽然外观轮廓与通用模板一致，但在颜色分布或双色分层上存在例外，[scripts/jappa_cake_upgrader.py](../scripts/jappa_cake_upgrader.py) 中已针对性修正：

| 贴图文件 | 特殊差异 | 脚本适配要点 |
| :--- | :--- | :--- |
| `cream_chocolate.png`、`cream_coffee.png` | 属于深棕色奶油，而浅色果味奶油逻辑会将明度拉高至 `v=0.90` 并降低饱和度，导致巧克力/咖啡奶油被洗成浅粉肉色。 | 当采样主色明度 `v < 0.65` 时直接基于深色主色生成 JAPPA 色阶，保留深棕质感。 |
| `muffin_redvelvet.png` | **上下双色造型**：顶部为白色奶油糖霜帽，下半圈露出鲜红的红丝绒蛋糕体（其他玛芬均为单色蘑菇顶）。 | 当顶面与下半圈色差大于阈值时切换双色模板，分别渲染白糖霜顶与红丝绒下身。 |
| `cake_redvelvet.png`、`cake_slices.png` | 白色糖霜顶面带有高饱和度红点（红丝绒碎屑 / 原版蛋糕草莓点缀），且点位与 `cake_berry` 不完全重合。 | 扫描整个顶面区域并按饱和度过滤（排除灰色描边像素），准确提取并保留红色点缀。 |
| `cake_schwarzwald_slices.png`、`cake_coffee_slices.png`、`cake_harvest_slices.png`、`cake_cheese_slices.png` | 顶面非白色，且原图切面不含白/淡紫色奶油夹心层。 | 顶面明度 `v <= 0.78` 时不再硬编码淡紫白夹心，改用蛋糕体同色系浅层高光过渡。 |
| `brownie_raw.png`、`brownie_model.png` | 方形模具内的面糊与成品高度比普通 `jiggy_cake_*` 低 1–2 行（`brownie_raw` 棕色面糊位于 `y=8..9`，`brownie_model` 位于 `y=6..8`）；默认采样会采到灰铁盘内壁导致变灰。 | 使用专用的 `upgrade_brownie_raw` / `upgrade_brownie_model` 下移采样区间。 |
| `tiramisu_model.png` | 原图在深棕顶层下方有一条 1px 浅黄色海绵底，当前 `upgrade_model` 仅生成单色顶层（已保持深棕可可色，与 `tiramisu_raw.png` 一致）。 | 如需更忠实还原原图，后续可为 `tiramisu_model.png` 单独保留底部浅黄夹层。 |
| `flour.png`、`ice_slag.png`、`soda.png` | 同属浅色粉末堆，但原版分别呈纯白（面粉）、青冰蓝（冰渣）和微冷蓝灰（小苏打）；若按通用无彩色规则一律偏蓝会互相撞色。 | [scripts/jappa_powder_upgrader.py](../scripts/jappa_powder_upgrader.py) 对纯白改用柔和中性灰阴影，对 `165°–230°` 淡冷色粉末保留原色相与高明度。 |
| `syrup_empty.png` | 空玻璃糖浆瓶内部无液体，不能直接采样液体颜色。 | [scripts/jappa_syrup_upgrader.py](../scripts/jappa_syrup_upgrader.py) 自动识别空瓶并沿用同款玻璃/木塞色板生成中空瓶身（保留原反光点）。 |
| `plate_pastry_raw.png`、`plate_pastry.png` | 与大张的 `plate_dough_pastry` 轮廓不同（`alpha_diff = 50`），原版为裁切后的小号斜角长方形酥皮片。 | [scripts/jappa_dough_upgrader.py](../scripts/jappa_dough_upgrader.py) 自动识别小酥皮片轮廓并切换 `PASTRY_SHEET_TEMPLATE`，避免与 `plate_dough_pastry` 撞图。 |
| `plate_iron.png` | 虽与 `plate_dough` 共用同轮廓，但材质为硬质铁板而非柔软面皮。 | [scripts/jappa_dough_upgrader.py](../scripts/jappa_dough_upgrader.py) 单独采用 `PAN_PAL` 原版微冷铁灰 + 硬折边轮廓 + 斜向镜面高光带，与铁碗/铁模具质感统一。 |

### 3.3 命名不规则但共享同一套模板

以下贴图不符合 `<prefix>_<flavor>_<suffix>.png` 的标准命名，已在脚本 `--batch` 模式的 `SPECIAL_TARGETS` 中显式映射：

- **无口味后缀原味系列（15 张）**：`cake_roll.png`、`cake_slices.png`、`jiggy_cake.png`、`jiggy_cake_model.png`、`jiggy_cake_raw.png`、`cake_sponge.png`、`cake_sponge_base.png`、`cake_sponge_model.png`、`cake_sponge_raw.png`、`cake_sponge_plate_model.png`、`cake_sponge_plate_raw.png`、`cake_sponge_slices.png`、`muffin.png`、`muffin_raw.png`、`iron_bowl_batter.png`。
- **缩写/独立命名同模板项（9 张）**：
  - `iron_bowl_batter_red.png`（红丝绒面糊铁碗，使用 `red` 而非 `redvelvet`）
  - `iron_bowl_cheese.png`、`iron_bowl_egg.png`（与 `iron_bowl_batter` 同轮廓）
  - `cake_cheese_raw.png`、`cake_cheese_model.png`（与 `cake_sponge_*_raw/model` 同轮廓）
  - `brownie_raw.png`、`brownie_model.png`、`tiramisu_raw.png`、`tiramisu_model.png`（与 `jiggy_cake_*_raw/model` 方形烤盘同轮廓）
- **物品注册名与贴图文件名不同的项**（查找贴图时注意区分）：
  - `field_ration_d` → `textures/item/d_bar.png`
  - `milk_form` → `textures/item/milk_foam.png`

---

## 4. 多物品共用同一张贴图（修改单张会影响多个物品）

| 贴图文件 | 共用该贴图的注册物品 | 备注 |
| :--- | :--- | :--- |
| `textures/item/mooncake.png` | `mooncake`、`mooncake_egg`、`mooncake_fruit`、`mooncake_ham` | 已升级为 JAPPA `16×16 RGBA` |
| `textures/item/mooncake_raw.png` | `mooncake_raw`、`mooncake_egg_raw`、`mooncake_fruit_raw`、`mooncake_ham_raw` | 已升级为 JAPPA `16×16 RGBA` |
| `textures/item/record_cw.png` | `records_kusa_noshi_to_ne`、`records_lazy_lady_kaguya`、`records_the_grimoire_of_marisa` | 3 张唱片共用同一贴图 |
| `textures/block/model/bag_*.png` | 7 组 `bag_*` 与 `double_bag_*` 方块物品 | 单袋与双袋共用同一套贴图，通过模型区分 |

---

## 5. 原版残留的未引用贴图与废案资源

以下资源继承自 1.12.2 原模组，但未对应任何已注册物品或方块，批量处理贴图时无需为它们强行补全配套物品：

- **未实装的胡萝卜蛋糕方块资源**：`blockstates/cake_carrot.json`、`models/block/cake_carrot_*.json`、`textures/block/cake_carrot_{bottom,inner,side,top}.png`。
- **未注册的物品贴图**：`textures/item/dirty_pastry_bun.png`、`textures/item/coffee_bean_light.png`、`textures/item/coffee_powder_light.png`。
- **其他未引用方块/饮品模型贴图**：`textures/block/model/coffee/lemon_beverage.png`、若干未被引用的 `textures/block/model/coffee/texture*.png`、`textures/block/model/texture{6,7,23}.png`，以及未注册的 `soda_machine_*`、`moka_*`、`turkey_coffee_pot_*`、`phonograph` 模型。
