# ViaProxy 协议覆盖补丁（LegacyBridge 3.0.43）

`LegacyBridge-ViaPatch.jar` 会在启动 ViaProxy 前释放到 `plugins/LegacyBridge/viaproxy/jars/`，
ViaProxy 启动时会自动把它加到类路径最前面（日志：`Loaded overriding jar LegacyBridge-ViaPatch.jar`），
用来修掉 ViaProxy 内置 ViaBackwards 的两个类型不匹配问题：

- `com.viaversion.viabackwards.protocol.v1_18to1_17_1.rewriter.YShift118`
- `com.viaversion.viabackwards.protocol.v1_17to1_16_4.rewriter.BlockItemPacketRewriter1_17`

两处都在处理玩家动作（PLAYER_ACTION）包时，把朝向字段按 `Types.BYTE` 读写，
而后续协议（1.19→1.18.2）要求的是 `Types.UNSIGNED_BYTE`，于是丢物品 / 挖方块等操作
会抛出 `Unable to read type Unsigned Byte, found ByteType`，导致老客户端被踢出
（屏幕显示 `An unhandled error occurred in your connection… InformativeException`）。
补丁把这两处改成 `Types.UNSIGNED_BYTE`。

构建：

```
javac --release 17 -nowarn -cp ViaProxy.jar -d out \
  $(find src -name '*.java')
cd out && jar cf ../../LegacyBridge-ViaPatch.jar .
```
