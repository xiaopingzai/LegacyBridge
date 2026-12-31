# 翻译核心（LegacyBridge-Proxy）源码

这是 LegacyBridge 内置的翻译核心 `LegacyBridge-Proxy.jar` 的源码，基于 Beta2Release（MIT，上游说明见 `README-upstream.md`）修改而来：
在 b1.7.3 协议翻译的基础上增加了 1.6.4 客户端支持（`legacy164` 包）、中文出错提示（`ViaKickReason`）和出错诊断文件（`ViaErrorDump`）。

## 目录

- `src/main/java`：Java 源码（Java 17）。
- `src/main/resources`：`mappings.json`、`lang/`、`log4j2.xml`、`itemmap164.json` 等资源。
- `pom.xml`：上游的 Maven 构建描述（依赖较旧，LegacyBridge 的构建没有直接用 Maven）。

## 构建方式（LegacyBridge 实际用法）

1. 以 `LegacyBridge-Proxy.jar`（胖 jar，自带 netty / log4j / packetlib 等依赖）作为 classpath，用 JDK 17 编译 `src/main/java`：
   ```
   javac -encoding UTF-8 -cp "LegacyBridge-Proxy.jar:lombok.jar:mcprotocollib-fixed-1.12.2.jar:packetlib-1.3.jar:opennbt-1.1.jar:mcauthlib.jar" -d out $(find src/main/java -name "*.java")
   jar uf LegacyBridge-Proxy.jar -C out com
   ```
2. 替换进 `LegacyBridge-Proxy.jar` 后，把 jar 放到插件工程的 `build/components/LegacyBridge-Proxy.jar`，
   同时更新插件 `ProxyLauncher.MD5_PROXY` 为该 jar 的 MD5，再打包插件 jar（翻译核心会被打进插件根目录）。
