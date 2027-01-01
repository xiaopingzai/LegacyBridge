# ViaProxy 协议覆盖补丁（LegacyBridge 3.0.46）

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

## 3.0.46 新增的补丁类（修 1.17.1 – 1.21.1 官方客户端连 26.4.1 服务端）

- `com.viaversion.viaversion.protocol.shared_registration.def.base.ConfigurationRegistrations`
  配置阶段状态切换：CONFIGURATION_ACKNOWLEDGED → CONFIGURATION、FINISH_CONFIGURATION → PLAY
  两处都先判断服务端状态（`getServerState()`）再切换客户端状态。原版不判断，1.20.2 – 1.21.x
  客户端刚进配置阶段就被提前切到 PLAY，导致后续配置包按游戏阶段解析（keep_alive 多出字节、
  CHANGE_DIFFICULTY 越界）。写法取自 ViaVersion 上游提交 4fcd837（Check server state in config state switching）。
- `com.viaversion.viabackwards.protocol.v1_18to1_17_1.Protocol1_18To1_17_1`
  给 tagRewriter 补空的实体标签 `minecraft:freeze_immune_entity_types`（1.17.1 客户端进服必需，
  原版只在 ViaVersion 的 1.17.1→1.18 里补，实际走的是 ViaBackwards 这一步）。
- `com.viaversion.viaversion.protocols.v1_17_1to1_18.Protocol1_17_1To1_18`
  兜底：同样补 `minecraft:freeze_immune_entity_types` 实体空标签（不装 ViaBackwards 时生效）。
