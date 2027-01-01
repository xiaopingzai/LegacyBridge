# LegacyBridge

让 Beta 1.7.3 到 1.16.5 的老版本 Minecraft 客户端，直接连进 Minecraft 1.8.8 – 26.4.1 的服务端，并且看得见 y<0 的地下矿层和 y>255 的高空建筑。

- 在线主页：https://xiaopingzai.github.io/LegacyBridge/
- 下载：https://github.com/xiaopingzai/LegacyBridge/releases/latest

## 3.0.46：修好 1.17.1 – 1.21.1 官方客户端进 26.4.1 服务端

3.0.46 相对 3.0.45 的改动：

- 修好了 1.17.1、1.18.2、1.20.4、1.21.1 官方客户端连 26.4.1 服务端进不去的问题（3.0.45 时只有 1.19.4 能进）。原因是内置 ViaProxy 组件里的 ViaVersion 5.13.2 在 26.4.1 上有几处小毛病：1.20.2 之后的客户端在配置阶段被提前切到游戏阶段（表现为心跳包报错、CHANGE_DIFFICULTY 越界等），1.17.1 客户端缺少实体标签 freeze_immune_entity_types 被断开；插件内置的兼容补丁（LegacyBridge-ViaPatch.jar）已把这几处修好。
- 实测：1.17.1、1.18.2、1.19.4、1.20.4、1.21.1 五个官方客户端都能经原端口进 26.4.1 服务端并稳定停留在世界里。
- 翻译核心（LegacyBridge-Proxy.jar）没变，与 3.0.45 相同；ViaProxy 组件仍是 3.5.1，内容一致（3.0.45 的组件可直接沿用）。从 3.0.45 升级直接替换插件 jar 重启即可，不用删任何东西。

## 3.0.45：支持 26.4.1 服务端（内置 ViaProxy 组件升到 3.5.1）

3.0.45 相对 3.0.44 的改动：

- 现在能进 26.4.1 的服务端了：内置的 ViaProxy 组件从 3.5.0 升到官方 3.5.1，最高支持从 26.4 提到 26.4.1。翻译核心和 3.0.43 的丢物品 / 挖方块补丁都没变，仍然照常生效。
- 旧组件自动换新：升级后如果 `plugins/LegacyBridge/` 里还是 3.0.44 及更早的旧组件，插件会认出来并自动下载新版 `LegacyBridge-3.0.46-ViaProxy.jar`、校验 MD5 后载入；下载不到（离线或关闭自动下载）会给警告并暂时沿用旧版（旧版最高只到 26.4）。
- 启动时「服务端太新」的警告改成只在比 26.4.1 还新时才出现（以前 26.4.1 会误报）。
- 修复自动下载新组件时重复打印两行「已载入组件」的小问题。
- 从 3.0.44 升级直接替换插件 jar 重启即可，旧组件不用删。

## 3.0.44：补全 26.x 服务端版本识别

3.0.44 相对 3.0.43 的改动：

- 服务端版本识别补到 26.x：26.1 / 26.1.1 / 26.1.2（协议 775）、26.2（776）、26.3（777）、26.4（778）、26.4.1（779）都能正确识别，再往后的小版本按主版本号递增兜底。以前版本表只到 1.21.11，个别核心取不到协议号时老客户端可能不走翻译通道。
- 26.1 – 26.1.2 服务器的翻译目标版本名自动对应 ViaProxy 的写法 `26.1-26.1.2`。
- 服务端比内置 ViaProxy（最高支持 26.4）更新时（如 26.4.1），启动日志直接给出中文警告说明原因，不再让人摸不着头脑。
- 翻译核心、ViaProxy 组件与 3.0.43 的丢物品 / 挖方块补丁都没改，从 3.0.43 升级直接换插件 jar 即可。

## 3.0.43：修好老客户端丢物品、挖方块被踢

3.0.43 相对 3.0.42 的改动：

- 修掉「丢物品、挖方块时被踢」：老客户端按 Q 丢东西、按住左键挖方块时，有些服务器会把玩家踢出，屏幕显示 `An unhandled error occurred… InformativeException`。原因是 ViaProxy 自带的协议转换组件里有个小毛病，现在由插件自带的补丁自动修正，启动日志里看到 `已释放 ViaProxy 协议补丁 LegacyBridge-ViaPatch.jar` 即已生效，不用手动改任何文件。
- 3.0.42 的诊断文件照旧保留：真遇到别的翻译出错，`plugins/LegacyBridge/proxy/翻译错误-日期-时间.txt` 还是会自动生成，发给作者即可。

## 3.0.42：翻译出错时自动存一份诊断文件，发一个文件就能定位

3.0.42 相对 3.0.41 的改动：

- 翻译出错自动留证据：老客户端遇到服务端翻译出错被断开时（屏幕显示「服务端协议翻译出错，连接已断开」），插件现在会把排查要用的东西一次性写进 `plugins/LegacyBridge/proxy/` 下的 `翻译错误-日期-时间.txt`，包括完整的出错环节、异常信息和 ViaProxy 日志里的堆栈。遇到问题把这个 txt 发给作者即可定位。
- 屏幕上的提示也跟着改：出错时显示「出错环节」「详细记录 翻译错误-xxxx.txt（请发给作者）」「底层异常」三行，仍然不超过 1.6.4 的 256 字限制。
- 3.0.41 的改动照旧生效：升级自动换新翻译核心、出错提示改中文、代理内存按电脑内存自动放大。

## 3.0.41：升级自动换新翻译核心，出错提示看得懂，代理内存自动放大

- 升级自动替换旧翻译核心：插件升级后不再沿用 `plugins/LegacyBridge/proxy/` 里上一版的 `LegacyBridge-Proxy.jar`，每次启动都会用内置新版覆盖（日志里显示「已更新内置组件 LegacyBridge-Proxy.jar」）。
- 翻译出错时给玩家看得懂的提示：不再是一长串英文，而是「服务端协议翻译出错，连接已断开」+ 出错环节 + 底层异常。
- 代理内存自动放大：ViaProxy 按物理内存 1/8（384 MB–1024 MB），翻译核心 1/16（256 MB–512 MB）。

## 翻译核心内置，只下载 ViaProxy 一个组件

翻译核心（`LegacyBridge-Proxy.jar`，8 MB）重新打进插件 jar，启动时直接释放，不用联网下载。只有 53 MB 的 ViaProxy 组件不内置：

```
plugins/
├─ LegacyBridge-3.0.46-Paper.jar        ← 按核心选同名的一个（Paper/Spigot/CraftBukkit/Purpur/Folia，内容相同，约 7.2 MB）
└─ LegacyBridge/                        ← 首次启动自动生成
   ├─ LegacyBridge-3.0.46-ViaProxy.jar   ← 自动下载（ViaProxy 组件，53.2 MB）
   ├─ proxy/                            ← 内置翻译核心自动释放到这里
   └─ viaproxy/                         ← ViaProxy 自动复制到位
```

- 只需要把插件 jar 放进 `plugins/`。缺 ViaProxy 时插件会自己下载：自定义地址（若有）→ 豆包 CDN 镜像 → GitHub 加速代理 `gh-proxy.com` → GitHub 原站；豆包 CDN 打不开或卡住（连接 8 秒、30 秒无新数据）会自动切到 `gh-proxy.com`（新发布文件代理偶尔先回 404，会隔 2 秒重试一次），校验 MD5 后存到 `plugins/LegacyBridge/` 并拉起。
- 离线环境想手动放：下 `LegacyBridge-3.0.46-ViaProxy.jar` 放进 `plugins/LegacyBridge/` 即可。目录里已有的 3.0.45 组件内容与 3.0.46 完全一致（MD5 相同），插件直接沿用；3.0.44 及更早的旧 ViaProxy 组件（文件名以 `-ViaProxy.jar` 结尾）会被自动认出并换成新版，下载不到时才会暂时沿用旧版。
- 从 3.0.35 – 3.0.45 升级：直接替换插件 jar 重启，旧的 ViaProxy 组件不用删，插件会沿用 3.0.45 的组件或自动换成新版。
- `config.yml` 的 `auto-download-components: true` 可关闭自动下载，`component-download-urls: []` 可指定自己的镜像地址。
- 本机需要有 Java 17 以上（翻译核心是单独的 Java 17 进程；服务端本身用 Java 8 也行，在 `config.yml` 的 `java-path` 指到 Java 17 即可）。
- 不需要另装 ViaVersion / ViaBackwards 插件；面板仍然只放行服务端主端口，组件只监听 `127.0.0.1`。

## 下载（国内镜像 / GitHub 代理）

GitHub 打不开或很慢时，用下面的豆包 CDN 直链，文件与 Release 完全一致（MD5 相同）：

- 插件本体（五个核心内容相同，按自己用的核心选一个）：
  - Paper：https://aka.doubaocdn.com/s/bmgfMHodxf
  - Spigot：https://aka.doubaocdn.com/s/q1fNUWOFDc
  - CraftBukkit：https://aka.doubaocdn.com/s/9cqU2fuPNa
  - Purpur：https://aka.doubaocdn.com/s/AbYsbO5qeG
  - Folia：https://aka.doubaocdn.com/s/3KVec9Ezz2
- 翻译核心 `LegacyBridge-3.0.46-Proxy.jar`（8 MB，插件已内置，一般不用单独下）：https://aka.doubaocdn.com/s/3NwTI96gYA
- ViaProxy 组件 `LegacyBridge-3.0.46-ViaProxy.jar`（53.2 MB，唯一需要下载的组件）：https://aka.doubaocdn.com/s/nNuQ6UZsV4
- 完整包 `LegacyBridge-3.0.46-Full.zip`（56.9 MB）：https://aka.doubaocdn.com/s/Tf172ffLZO
- 源码 `LegacyBridge-3.0.46-source.zip`（59.8 MB）：https://aka.doubaocdn.com/s/cyCNxpXGrn

**GitHub 加速代理**：如果豆包 CDN 或 GitHub 都慢，在任意 GitHub 下载链接前加上 `https://gh-proxy.com/` 即可（第三方节点，实测 53 MB 的 ViaProxy 约 8 秒下完，MD5 一致）。例如：

`https://gh-proxy.com/https://github.com/xiaopingzai/LegacyBridge/releases/download/v3.0.46/LegacyBridge-3.0.46-Paper.jar`

该节点可能随时失效；失效时到 https://www.moretools.app/zh-CN/github-proxy 换一个可用节点，同样把原 GitHub 链接粘进去。

## 它做什么

- 只装插件 jar，老客户端照旧连原来的服务器地址和端口（翻译组件缺失时自动下载）。
- 服务端把 384 格高的世界分成 LOW、HIGH 两条 256 格的高度带，按玩家所在高度自动切换，老客户端的 y 坐标跟着平移。
- 支持 Paper、Spigot、CraftBukkit、Purpur、Folia 五个核心，同一个 jar 通吃 Minecraft 服务端 1.8.8 – 26.4.1（含 1.21.11、26.4、26.4.1），已逐版实测 43 个服务端版本。

## 安装

1. 把插件 jar 放进 `plugins/`。
2. 重启服务端（全新安装首次会自动下载组件，约 1 分钟）。控制台出现 `接入方式：主端口 … 单端口分流` 就绪。
3. 老客户端直连原端口；服务器控制台输入 `/legacy` 可以看运行状态。

详细说明、实测截图和更新内容见主页：https://xiaopingzai.github.io/LegacyBridge/

## 实测情况

3.0.35 在 Paper 1.21.11 上用真实客户端跑过 1.7.10、1.8.9、1.9.4、1.10.2、1.11.2、1.12.2、1.13.2、1.14.4、1.15.2、1.16.5 共 10 个版本，均能进服并在两条高度带看到对应方块。3.0.36 精简包在 Paper 1.21.11 全新空目录复测：1.14.4、1.7.10、1.6.4 均可进服；3.0.37 复测 1.7.10、1.6.4 进服成功；3.0.38 在 Paper 1.21.11 全新目录只放插件 jar：组件自动从豆包 CDN 镜像下载并通过 MD5 校验、自动载入，1.6.4 进服成功；3.0.40 把豆包 CDN 镜像屏蔽后复测：自动切到 GitHub 代理 gh-proxy.com 下载两个组件并通过 MD5 校验、拉起就绪，1.6.4 进服成功；3.0.41 在 Paper 26.4 复测：旧版翻译核心被插件内置新版自动覆盖（日志「已更新内置组件 LegacyBridge-Proxy.jar」），1.6.4 客户端正常进服；3.0.42 在 Paper 26.4 复测：旧翻译核心再次被自动覆盖为新版，1.6.4 客户端（ViaFabricPlus 1.6.4 模式）进服、聊天与白天场景正常，出错诊断文件格式已单测通过；3.0.43 在 Paper 26.4 复测：1.6.4 客户端按 Q 丢物品、Ctrl+Q 丢一组、放方块、按住左键挖方块全部正常，不再被踢（viaproxy 日志 0 报错）。3.0.44 在 Paper 26.4 复测：补丁照常释放，1.6.4 客户端丢物品、右键放石头（第 1 格 64→63）、按住左键挖掉石头均正常，viaproxy 日志无新增报错。3.0.45 在 Paper 26.4.1 全新测试服复测：模拟从 3.0.44 升级（先放旧的 3.0.44 组件），插件自动下载新组件并通过 MD5 校验、载入（ViaProxy 3.5.1，最高支持 26.4.1），1.6.4 客户端进服、放石头、挖石头、丢石头均正常；Paper 26.4 回归同样通过。3.0.45 另外把五个服务端核心逐项跑了一遍：Paper 26.4.1、Spigot 26.4.1、CraftBukkit 26.4.1、Purpur 26.4.1、Folia 26.3 均启动正常，1.6.4 客户端经主端口进服成功，翻译代理与 ViaProxy 就绪。

3.0.46 在 Paper 26.4.1 + 内置 ViaProxy 3.5.1 上实测：1.17.1、1.18.2、1.19.4、1.20.4、1.21.1 五个官方客户端全部通过——经原端口（单端口分流）进服成功，进服后稳定停留在世界里超过 1 分钟，服务端无断开、客户端无报错。其中 1.17.1 之前因缺少实体标签 freeze_immune_entity_types 被断开，1.20.4 / 1.21.1 之前因配置阶段被提前切到游戏阶段而踢出（keep_alive 多出 16 字节 / CHANGE_DIFFICULTY 越界），1.18.2 之前心跳应答对不上，3.0.46 的内置兼容补丁已把这几处修好。1.7.10–1.16.5 走翻译核心的链路不受影响（3.0.35 已实测 10 个版本）。

补充（3.0.46 发布后补测，Paper 26.4.1 + ViaProxy 3.5.1 同一套构建）：1.7.10、1.8.9、1.9.4、1.10.2、1.11.2、1.12.2、1.13.2、1.14.4、1.15.2、1.16.5 十个官方客户端也都能经原端口进 26.4.1 服务端并稳定停留；并在 1.16.5 上抽查了药水效果、骑乘前进、物品展示框，均正常。已知现象：1.13–1.16.5 客户端在 26.4.1 世界里面远处的「云」会贴在地面附近（半透明白色薄片）——旧版客户端世界高度只有 0–256 格，进 26.4.1（-64..320）时整张地图抬升 64 格（1.16.5 调试界面里 Y=130 对应服务端 66 格），而旧版云层固定画在 128 格，于是落到地面附近；属旧版客户端自身限制，客户端「视频设置 → 云」关掉即可，不影响进服与交互，1.17+ 客户端无此现象。详见 `docs/3.0.46回归记录.md` 第四节。 随后又补测：1.16.5 官方客户端的潜行、疾跑、床与睡觉、空地图变已填写地图、右键箱子打开界面都正常；1.16.5 与 1.18.2 客户端都能看到 y=200、230、260、290 的高空方块；1.6.4 老客户端在 Paper 26.4.1、Purpur 26.4.1、Spigot 26.4.1、CraftBukkit 26.4.1 四个核心上用新存档启动都能经主端口进服（Folia 官方还没有 26.4.1，最新只到 26.3）。数据包（函数、进度、配方、战利品表、谓词）在 1.16.5 客户端上实测全部生效；26.4.1 新增的物品和方块（如 vault、trial_spawner、pale_oak 系列）在 1.16.5 客户端上会显示为 1.16.5 里相近的替代物品/方块，不踢人也不报错。

## 目录

- `index.html`、`assets/`：项目主页（GitHub Pages）。
- `plugin8/`：插件本体源码（`src/main/java` 与 `plugin.yml`、`config.yml`）。
- `core-src/`：翻译核心源码（b1.7.3–1.6.4 客户端协议翻译，源自 Beta2Release，含 1.6.4 支持与乱码/踢出提示修复；构建见 `core-src/README.md`）。
- `patches/`：ViaProxy 内的高度带补丁源码（1.17 / 1.18 协议）。
- `via-patch/`：ViaProxy 协议覆盖补丁源码（修复丢物品 / 挖方块被踢，编译成 `LegacyBridge-ViaPatch.jar` 随插件内置）。
- `docs/`：协议覆盖表与更新说明。
- Release 里的 `source.zip` 是完整源码包（插件源码 + 翻译核心源码 + 协议补丁源码 + 两个组件 jar）。

## 许可与致谢

本项目以 GPL-3.0 许可发布（随附的 ViaVersion / ViaBackwards / ViaProxy 组件同为 GPL-3.0）。主页设计方法参考 [unslop by @heydamir](https://github.com/heydamir/unslop)（CC-BY-4.0）；字体为 Noto Sans SC 与 JetBrains Mono（SIL OFL 1.1）。
