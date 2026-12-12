# Coffee Workshop: Rebrewed

Coffee Workshop 的非官方 NeoForge 1.21.1 移植与 JAPPA 贴图重制版，为 Minecraft 添加精品咖啡、烘焙甜点、特色作物与咖啡馆食品加工机器。

原模组仓库：[0999312/CoffeeWorkshop](https://github.com/0999312/CoffeeWorkshop)（原作者 `langball`）；1.20.1 移植与重制：`Gvxwsur`。

许可证：[LGPL-3.0-or-later](LICENSE.txt)；原模组代码与资源的 MIT 许可见 [第三方声明](THIRD_PARTY_NOTICES.txt)。

## 开发环境

主分支使用 Minecraft 1.21.1、NeoForge 21.1.266 和 JDK 21。旧版保留在 `1.20.1-forge` 分支。

- `./gradlew build` 将模组打包到 `build/libs`。
- `./gradlew runGameTestServer` 验证六种机器的配方、燃料和冷源过滤、漏斗回收、汽水机制冷与满杯合成。
- `./gradlew runClient` 启动开发客户端，存档和配置位于 `run-neoforge/client`。

开发运行默认加载 JEI 和 Jade。加上 `-PskipCompatRuntime` 可测试无可选模组的环境。

## 客户端测试与展示截图

在有图形环境的 Windows 电脑上，从仓库根目录运行 `./scripts/capture-gallery.ps1`。依赖已缓存时可加 `-Offline`。

脚本在 `build/gallery-run` 下新建独立的创造模式世界，检查物品和方块模型，依次打开六种机器，验证槽位、加工进度与汽水机剩余冷量同步。各界面截图保存在 `build/gallery-output/machines`。运行时请勿操作游戏窗口。客户端会隐藏 HUD、拍摄三个场景并自动退出。脚本检查截图时间和大小后，覆盖 `publish/gallery` 下的三张同名 PNG，每张上限为 2,000,000 字节。
