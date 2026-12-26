# LegacyBridge

让 Beta 1.7.3 到 1.16.5 的老版本 Minecraft 客户端，直接连进 1.18 以上的新服务端，并且看得见 y<0 的地下矿层和 y>255 的高空建筑。

- 在线主页：https://xiaopingzai.github.io/LegacyBridge/
- 下载：https://github.com/xiaopingzai/LegacyBridge/releases/tag/v3.0.35

## 它做什么

- 只装一个插件 jar，放进服务端的 `plugins/`，重启即可。
- 不需要再单独开翻译代理，也不需要多开端口，老客户端照旧连原来的服务器地址和端口。
- 服务端把 384 格高的世界分成 LOW、HIGH 两条 256 格的高度带，按玩家所在高度自动切换，老客户端的 y 坐标跟着平移。
- 支持 Paper、Spigot、CraftBukkit、Purpur、Folia（5 个 jar 内容完全一致，按自己的核心挑同名的一个即可）。

## 安装前确认

- 本机有 Java 17 以上（翻译核心是单独的 Java 17 进程；服务端本身用 Java 8 也行，在 `config.yml` 的 `java-path` 指到 Java 17 即可）。
- **不需要**另外安装 ViaVersion / ViaBackwards 插件，也**不需要**单独运行 ViaProxy：它们和翻译核心都已经内嵌在这个 jar 里，首次启动自动释放到 `plugins/LegacyBridge/proxy/` 与 `plugins/LegacyBridge/viaproxy/` 并拉起。
- 面板仍然只放行服务端主端口，翻译相关进程只监听 `127.0.0.1`。

## 安装

1. 从 Release 下载 3.0.35 对应的 jar，放进 `plugins/`。
2. 重启服务端。控制台出现 `Enabling LegacyBridge` 就绪。
3. 老客户端直连原端口；服务器控制台输入 `/legacy` 可以看运行状态。

详细说明、实测截图和每个版本的更新内容见主页：https://xiaopingzai.github.io/LegacyBridge/

## 实测情况

在 Paper 1.21.11 上用真实客户端跑过 1.7.10、1.8.9、1.9.4、1.10.2、1.11.2、1.12.2、1.13.2、1.14.4、1.15.2、1.16.5 共 10 个版本，均能进服并在两条高度带看到对应方块。其它服务端核心和 1.17 以上客户端未逐项回归，欢迎自行测试反馈。

## 目录

- `index.html`、`assets/`：项目主页（GitHub Pages）。
- `plugin8/`：插件本体源码（`src/main/java` 与 `plugin.yml`、`config.yml`）。
- `patches/`：内嵌 ViaProxy 的高度带补丁源码（1.17 / 1.18 协议）。
- `docs/`：协议覆盖表与 3.0.35 更新说明。
- Release 里的 `source.zip` 是包含内嵌依赖（ViaProxy 等）的完整打包源码。

## 许可与致谢

本项目以 GPL-3.0 许可发布（内嵌的 ViaVersion / ViaBackwards / ViaProxy 同为 GPL-3.0）。主页设计方法参考 [unslop by @heydamir](https://github.com/heydamir/unslop)（CC-BY-4.0）；字体为 Noto Sans SC 与 JetBrains Mono（SIL OFL 1.1）。
