# Coffee Workshop: Rebrewed

Coffee Workshop 的非官方 NeoForge 1.21.1 移植与 JAPPA 贴图重制版，为 Minecraft 添加精品咖啡、烘焙甜点、特色作物与咖啡馆食品加工机器。

原模组仓库：[0999312/CoffeeWorkshop](https://github.com/0999312/CoffeeWorkshop)（原作者 `langball`）；1.20.1 移植与重制：`Gvxwsur`。

许可证：[LGPL-3.0-or-later](LICENSE.txt)；原模组代码与资源的 MIT 许可见 [第三方声明](THIRD_PARTY_NOTICES.txt)。

## 开发环境

主分支使用 Minecraft 1.21.1、NeoForge 21.1.266 和 JDK 21。旧版保留在 `1.20.1-forge` 分支。

- `./gradlew build` 将模组打包到 `build/libs`。
- `./gradlew runGameTestServer` 验证五种机器的配方加载和咖啡机加工。
- `./gradlew runClient` 启动开发客户端，存档和配置位于 `run-neoforge/client`。

开发运行默认加载 JEI 和 Jade。加上 `-PskipCompatRuntime` 可测试无可选模组的环境。
