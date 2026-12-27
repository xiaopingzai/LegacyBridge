# LegacyBridge

让 Beta 1.7.3 到 1.16.5 的老版本 Minecraft 客户端，直接连进 Minecraft 1.8.8 – 26.4 的服务端，并且看得见 y<0 的地下矿层和 y>255 的高空建筑。

- 在线主页：https://xiaopingzai.github.io/LegacyBridge/
- 下载：https://github.com/xiaopingzai/LegacyBridge/releases/latest

## 3.0.41：升级自动换新翻译核心，出错提示看得懂，代理内存自动放大

3.0.41 相对 3.0.40 的改动：

- 升级自动替换旧翻译核心：以前插件升级后，`plugins/LegacyBridge/proxy/` 里上一版的 `LegacyBridge-Proxy.jar` 会继续被使用，新插件里的修复不生效；现在每次启动都会用插件内置的新核心覆盖它（日志里显示「已更新内置组件 LegacyBridge-Proxy.jar」）。
- 翻译出错时给玩家看得懂的提示：老客户端遇到服务端翻译出错被断开时，屏幕上以前只有一长串英文（`An unhandled error occurred … Please report the full error …`），现在显示「服务端协议翻译出错，连接已断开」，并直接写出出错环节与底层异常；完整原因和堆栈仍写在服务端 `plugins/LegacyBridge/proxy/proxy.log`（`后端断开` 那一行）和 `viaproxy.log`（`Caught unhandled netty exception`）。
- 代理内存自动放大：ViaProxy 从固定 384 MB 改为按电脑物理内存的 1/8（384 MB–1024 MB），翻译核心从固定 256 MB 改为 1/16（256 MB–512 MB），大世界或多人时不那么容易卡顿。

## 翻译核心内置，只下载 ViaProxy 一个组件

翻译核心（`LegacyBridge-Proxy.jar`，8 MB）重新打进插件 jar，启动时直接释放，不用联网下载。只有 53 MB 的 ViaProxy 组件不内置：

```
plugins/
├─ LegacyBridge-3.0.41-Paper.jar        ← 按核心选同名的一个（Paper/Spigot/CraftBukkit/Purpur/Folia，内容相同，约 7.2 MB）
└─ LegacyBridge/                        ← 首次启动自动生成
   ├─ LegacyBridge-3.0.41-ViaProxy.jar   ← 自动下载（ViaProxy 组件，53.0 MB）
   ├─ proxy/                            ← 内置翻译核心自动释放到这里
   └─ viaproxy/                         ← ViaProxy 自动复制到位
```

- 只需要把插件 jar 放进 `plugins/`。缺 ViaProxy 时插件会自己下载：自定义地址（若有）→ 豆包 CDN 镜像 → GitHub 加速代理 `gh-proxy.com` → GitHub 原站；豆包 CDN 打不开或卡住（连接 8 秒、30 秒无新数据）会自动切到 `gh-proxy.com`（新发布文件代理偶尔先回 404，会隔 2 秒重试一次），校验 MD5 后存到 `plugins/LegacyBridge/` 并拉起。
- 离线环境想手动放：下 `LegacyBridge-3.0.41-ViaProxy.jar` 放进 `plugins/LegacyBridge/` 即可；已有的旧版本 ViaProxy 组件（文件名以 `-ViaProxy.jar` 结尾）直接复用。
- 从 3.0.35 – 3.0.39 升级：直接替换插件 jar 重启，已有组件照常复用。
- `config.yml` 的 `auto-download-components: true` 可关闭自动下载，`component-download-urls: []` 可指定自己的镜像地址。
- 本机需要有 Java 17 以上（翻译核心是单独的 Java 17 进程；服务端本身用 Java 8 也行，在 `config.yml` 的 `java-path` 指到 Java 17 即可）。
- 不需要另装 ViaVersion / ViaBackwards 插件；面板仍然只放行服务端主端口，组件只监听 `127.0.0.1`。

## 下载（国内镜像 / GitHub 代理）

GitHub 打不开或很慢时，用下面的豆包 CDN 直链，文件与 Release 完全一致（MD5 相同）：

- 插件本体（五个核心内容相同，按自己用的核心选一个）：
  - Paper：https://aka.doubaocdn.com/s/aSATAP5wC1
  - Spigot：https://aka.doubaocdn.com/s/5S5nW9c8MW
  - CraftBukkit：https://aka.doubaocdn.com/s/c7eDHHInVt
  - Purpur：https://aka.doubaocdn.com/s/bRM9gUNwGa
  - Folia：https://aka.doubaocdn.com/s/V1vuMyFqn8
- ViaProxy 组件 `LegacyBridge-3.0.41-ViaProxy.jar`（53.0 MB，唯一需要下载的组件）：https://aka.doubaocdn.com/s/MQec2IAFO0
- 完整包 `LegacyBridge-3.0.41-Full.zip`（56.6 MB）：https://aka.doubaocdn.com/s/DKUZ7ufJvD
- 源码 `LegacyBridge-3.0.41-source.zip`（59.0 MB）：https://aka.doubaocdn.com/s/wj5coayewd

**GitHub 加速代理**：如果豆包 CDN 或 GitHub 都慢，在任意 GitHub 下载链接前加上 `https://gh-proxy.com/` 即可（第三方节点，实测 53 MB 的 ViaProxy 约 8 秒下完，MD5 一致）。例如：

`https://gh-proxy.com/https://github.com/xiaopingzai/LegacyBridge/releases/download/v3.0.41/LegacyBridge-3.0.41-Paper.jar`

该节点可能随时失效；失效时到 https://www.moretools.app/zh-CN/github-proxy 换一个可用节点，同样把原 GitHub 链接粘进去。

## 它做什么

- 只装插件 jar，老客户端照旧连原来的服务器地址和端口（翻译组件缺失时自动下载）。
- 服务端把 384 格高的世界分成 LOW、HIGH 两条 256 格的高度带，按玩家所在高度自动切换，老客户端的 y 坐标跟着平移。
- 支持 Paper、Spigot、CraftBukkit、Purpur、Folia 五个核心，同一个 jar 通吃 Minecraft 服务端 1.8.8 – 26.4（含 1.21.11、26.4），已逐版实测 43 个服务端版本。

## 安装

1. 把插件 jar 放进 `plugins/`。
2. 重启服务端（全新安装首次会自动下载组件，约 1 分钟）。控制台出现 `接入方式：主端口 … 单端口分流` 就绪。
3. 老客户端直连原端口；服务器控制台输入 `/legacy` 可以看运行状态。

详细说明、实测截图和更新内容见主页：https://xiaopingzai.github.io/LegacyBridge/

## 实测情况

3.0.35 在 Paper 1.21.11 上用真实客户端跑过 1.7.10、1.8.9、1.9.4、1.10.2、1.11.2、1.12.2、1.13.2、1.14.4、1.15.2、1.16.5 共 10 个版本，均能进服并在两条高度带看到对应方块。3.0.36 精简包在 Paper 1.21.11 全新空目录复测：1.14.4、1.7.10、1.6.4 均可进服；3.0.37 复测 1.7.10、1.6.4 进服成功；3.0.38 在 Paper 1.21.11 全新目录只放插件 jar：组件自动从豆包 CDN 镜像下载并通过 MD5 校验、自动载入，1.6.4 进服成功；3.0.40 把豆包 CDN 镜像屏蔽后复测：自动切到 GitHub 代理 gh-proxy.com 下载两个组件并通过 MD5 校验、拉起就绪，1.6.4 进服成功；3.0.41 在 Paper 26.4 复测：旧版翻译核心被插件内置新版自动覆盖（日志「已更新内置组件 LegacyBridge-Proxy.jar」），1.6.4 客户端正常进服。其它服务端核心和 1.17 以上客户端未逐项回归。

## 目录

- `index.html`、`assets/`：项目主页（GitHub Pages）。
- `plugin8/`：插件本体源码（`src/main/java` 与 `plugin.yml`、`config.yml`）。
- `patches/`：ViaProxy 内的高度带补丁源码（1.17 / 1.18 协议）。
- `docs/`：协议覆盖表与更新说明。
- Release 里的 `source.zip` 是包含两个组件 jar 的完整源码包。

## 许可与致谢

本项目以 GPL-3.0 许可发布（随附的 ViaVersion / ViaBackwards / ViaProxy 组件同为 GPL-3.0）。主页设计方法参考 [unslop by @heydamir](https://github.com/heydamir/unslop)（CC-BY-4.0）；字体为 Noto Sans SC 与 JetBrains Mono（SIL OFL 1.1）。
