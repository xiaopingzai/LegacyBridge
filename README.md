# LegacyBridge

让 Beta 1.7.3 到 1.16.5 的老版本 Minecraft 客户端，直接连进 1.18 以上的新服务端，并且看得见 y<0 的地下矿层和 y>255 的高空建筑。

- 在线主页：https://xiaopingzai.github.io/LegacyBridge/
- 下载：https://github.com/xiaopingzai/LegacyBridge/releases/latest

## 3.0.36 起：插件很小，Via 组件单独下载

插件本体只有 48 KB，不再内嵌 Via。第一次安装要放三个文件，之后插件会自己复制到位并拉起，不需要你手动启动任何程序：

```
plugins/
├─ LegacyBridge-3.0.36-Paper.jar        ← 按核心选同名的一个（Paper/Spigot/CraftBukkit/Purpur/Folia，内容相同）
└─ LegacyBridge/
   ├─ LegacyBridge-3.0.36-Proxy.jar      ← 翻译核心，8.0 MB
   └─ LegacyBridge-3.0.36-ViaProxy.jar   ← ViaProxy 组件，53.0 MB
```

- 不想一个个下：下载 Release 里的 `LegacyBridge-3.0.36-Full.zip`（完整包），解压放好即可。
- 从 3.0.35 升级：目录里已经有这两个组件，直接替换 `plugins/` 里的插件 jar 重启，不用重新下载。
- 本机需要有 Java 17 以上（翻译核心是单独的 Java 17 进程；服务端本身用 Java 8 也行，在 `config.yml` 的 `java-path` 指到 Java 17 即可）。
- 不需要另装 ViaVersion / ViaBackwards 插件；面板仍然只放行服务端主端口，组件只监听 `127.0.0.1`。
- 缺少组件时插件会停用，并在控制台写明缺哪个文件、放到哪里。

## 下载（国内镜像 / GitHub 代理）

GitHub 打不开或很慢时，用下面的豆包 CDN 直链，文件与 Release 完全一致（MD5 相同）：

- 插件本体（五个核心内容相同，按自己用的核心选一个）：
  - Paper：https://aka.doubaocdn.com/s/plFnEL8ILR
  - Spigot：https://aka.doubaocdn.com/s/xJsNn09dBR
  - CraftBukkit：https://aka.doubaocdn.com/s/SEHdVxIyZ8
  - Purpur：https://aka.doubaocdn.com/s/4qsgfGBHU4
  - Folia：https://aka.doubaocdn.com/s/1mWrJRI6eV
- 翻译核心 `LegacyBridge-3.0.36-Proxy.jar`（8.0 MB）：https://aka.doubaocdn.com/s/C12gn5iuiL
- ViaProxy 组件 `LegacyBridge-3.0.36-ViaProxy.jar`（53.0 MB）：https://aka.doubaocdn.com/s/0gkuWTwGxY
- 完整包 `LegacyBridge-3.0.36-Full.zip`（56.6 MB）：https://aka.doubaocdn.com/s/ifz5jIpPGG
- 源码 `LegacyBridge-3.0.36-source.zip`（59.0 MB）：https://aka.doubaocdn.com/s/rrlzDriNNA

**GitHub 加速代理**：如果豆包 CDN 或 GitHub 都慢，在任意 GitHub 下载链接前加上 `https://gh-proxy.com/` 即可（第三方节点，实测 53 MB 的 ViaProxy 约 8 秒下完，MD5 一致）。例如：

`https://gh-proxy.com/https://github.com/xiaopingzai/LegacyBridge/releases/download/v3.0.36/LegacyBridge-3.0.36-Paper.jar`

该节点可能随时失效；失效时到 https://www.moretools.app/zh-CN/github-proxy 换一个可用节点，同样把原 GitHub 链接粘进去。

## 它做什么

- 只装插件 + 两个组件，老客户端照旧连原来的服务器地址和端口。
- 服务端把 384 格高的世界分成 LOW、HIGH 两条 256 格的高度带，按玩家所在高度自动切换，老客户端的 y 坐标跟着平移。
- 支持 Paper、Spigot、CraftBukkit、Purpur、Folia。

## 安装

1. 按上面的目录结构放好三个文件。
2. 重启服务端。控制台出现 `接入方式：主端口 … 单端口分流` 就绪。
3. 老客户端直连原端口；服务器控制台输入 `/legacy` 可以看运行状态。

详细说明、实测截图和更新内容见主页：https://xiaopingzai.github.io/LegacyBridge/

## 实测情况

3.0.35 在 Paper 1.21.11 上用真实客户端跑过 1.7.10、1.8.9、1.9.4、1.10.2、1.11.2、1.12.2、1.13.2、1.14.4、1.15.2、1.16.5 共 10 个版本，均能进服并在两条高度带看到对应方块。3.0.36 精简包在 Paper 1.21.11 全新空目录复测：1.14.4、1.7.10、1.6.4 均可进服。其它服务端核心和 1.17 以上客户端未逐项回归。

## 目录

- `index.html`、`assets/`：项目主页（GitHub Pages）。
- `plugin8/`：插件本体源码（`src/main/java` 与 `plugin.yml`、`config.yml`）。
- `patches/`：ViaProxy 内的高度带补丁源码（1.17 / 1.18 协议）。
- `docs/`：协议覆盖表与更新说明。
- Release 里的 `source.zip` 是包含两个组件 jar 的完整源码包。

## 许可与致谢

本项目以 GPL-3.0 许可发布（随附的 ViaVersion / ViaBackwards / ViaProxy 组件同为 GPL-3.0）。主页设计方法参考 [unslop by @heydamir](https://github.com/heydamir/unslop)（CC-BY-4.0）；字体为 Noto Sans SC 与 JetBrains Mono（SIL OFL 1.1）。
