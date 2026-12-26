# ViaProxy 内嵌 ViaBackwards 的负层补丁（LegacyBridge 2.9.4）

两个类的修改版源码，编译后替换 `ViaProxy.jar` 里的同名 class：

```
javac --release 17 -nowarn -cp ViaProxy.jar -d out \
  BlockItemPacketRewriter1_18.java BlockItemPacketRewriter1_17.java
cd out && jar uf ../../ViaProxy.jar com/viaversion/viabackwards/protocol/
```

改动点：
1. `v1_18to1_17_1/.../BlockItemPacketRewriter1_18`：区块处理读满 24 段，取前 16 段（世界 -64…191）写 16 段。
2. `v1_17to1_16_4/.../BlockItemPacketRewriter1_17`：`startFromSection` 固定 0，不再把 y<0 的 4 段裁掉。
