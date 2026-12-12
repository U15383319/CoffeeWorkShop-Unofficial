# Coffee Workshop: Rebrewed

Coffee Workshop 的非官方 Forge 1.20.1 移植与 JAPPA 贴图重制版，为 Minecraft 添加精品咖啡、烘焙甜点、特色作物与咖啡馆食品加工机器。

原模组仓库：[0999312/CoffeeWorkshop](https://github.com/0999312/CoffeeWorkshop)（原作者 `langball`）；1.20.1 移植与重制：`Gvxwsur`。

许可证：[LGPL-3.0-or-later](LICENSE.txt)；原模组代码与资源的 MIT 许可见 [第三方声明](THIRD_PARTY_NOTICES.txt)。

## Forge 客户端测试

使用 JDK 17，在有图形界面的环境中运行以下命令。

```powershell
.\gradlew.bat runClient -PclientTest -PskipTechCompatRuntime -PskipRestoredCompatRuntime
```

测试会在 `build/forge-client-test` 下创建独立的超平坦世界，检查物品与方块模型，依次打开六种机器，验证槽位、加工进度、浓缩咖啡与苏打水产出、冷源同步和 JEI 配方填充。请勿操作测试窗口。成功后客户端会自动退出，日志中显示 `Forge client test passed`，界面截图保存在 `build/forge-client-test/screenshots`。

运行 `.\gradlew.bat runGameTestServer -PskipTechCompatRuntime -PskipRestoredCompatRuntime` 可验证机器配方、冷热源过滤、漏斗回收与满杯合成。

运行 `.\scripts\capture-gallery.ps1` 可重新拍摄并更新 `publish/gallery` 中的三张截图，每张上限为 2,000,000 字节。
