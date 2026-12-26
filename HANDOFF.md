# 交接文档 HANDOFF（给接手的 AI 读）

> 目的：让你（接手的 AI）在不了解历史的情况下，能继续完善这个“电视盒子改造”项目。
> 本仓库公开：https://github.com/a2756200/box-project

## 0. 一句话背景
用户家里有一台**已 root 的安卓电视盒子**，做了一系列自动化改造（自动休眠、防深睡、旁路由尝试），并把工具开源到本仓库。用户**技术水平偏小白**：不要让他手敲命令或自己找菜单，能端到端替他做完就做完；讲东西要“表格+大白话+直接结论”。家里有老人看电视，盒子自动化要求“老人零额外操作”。

## 1. 目标设备环境（已实测）
- 盒子：**HK1 RBOX K8**，Rockchip（rk30board），**Android 13**，**arm64-v8a**，**4GB/4核**，带**以太网 eth0**。
- 局域网 IP：**192.168.2.25**（eth0，静态），主路由约 192.168.2.1。
- root 方式：**KernelSU**（`/data/adb/ksu`，`/system/bin/su`）。**注意**：KernelSU 默认对“未授权 App”隐藏 su（App 里 exec su 会报 no such file），需在 KernelSU 管理器里给 App 授权；**adb shell 本身是 root**（uid=0, SELinux permissive）。
- 连接方式：**无线 adb**（`adb connect 192.168.2.25:5555`）。
- 其它同网设备：PC=192.168.2.218（Windows，装了 v2rayN，代理 127.0.0.1:10808）；另有 3 台**乐橙/Imou(大华)摄像头**（见 §4 待办）。

## 2. 已完成
### 2.1 STR 深睡问题（“按很久才开机”）
- 真因：Rockchip 进 **Suspend-To-RAM** 后唤醒极慢，需长按电源键。`init.svc.system_suspend=running`。
- 解法：挂内核唤醒锁阻止 STR：`echo -n disable_str > /sys/power/wake_lock`（root）。
- 持久化：写 KernelSU 开机脚本 `/data/adb/service.d/zz-keeper.sh`（每次开机以 root 执行，开 ip_forward + 重挂 disable_str）。见 `scripts/zz-keeper.sh`。
- 另做了 `strkeeper` App（PARTIAL_WAKE_LOCK，无需 root）作为冗余。

### 2.2 sleeper App（本仓库核心）
- `com.box.sleeper`，AccessibilityService 实现：
  - **2 小时**无遥控操作 → 自动 `lockNow()` 休眠（设备管理员主路径，无障碍 GLOBAL_ACTION_LOCK_SCREEN 兜底）。
  - **休眠前 8 秒**先发 HOME Intent（ACTION_MAIN/CATEGORY_HOME）把前台直播 App 退回主页，避免卡在直播画面。
  - 检查间隔 5 秒；任意用户操作重置计时。
- 启用三命令（见 README）：无障碍服务 + `accessibility_enabled=1` + `dpm set-active-admin com.box.sleeper/.AdminReceiver`。
- 改休眠时长：改 `IdleService.java` 的 `IDLE_MS`。

### 2.3 开源仓库
- 已脱敏（无 keystore/密码/订阅token/内网IP），MIT，含源码+APK+一键脚本+详细中文README+CHANGELOG。
- GitHub 账号：a2756200。

## 3. 重要“坑”与结论（别重复踩）
- **Karing 旁路由（给其他设备翻墙）在 Android 上做不成**：实测 Karing(1.2.29, sing-box) 的 VpnService/TUN 只接管盒子自身流量；“网络共享”端口(4066/4067)实测走**直连**不吃代理；改网关的转发流量进不了隧道（无 TPROXY 规则，`auto_redirect` 也没生成）。即便 `proxy_all=true` 仍直连。**结论：盒子自身翻墙OK；给别的设备当透明旁路由，Karing Android 不行，需 OpenWrt/Linux。** 替代方案：各设备各自装客户端（PC 已有 v2rayN，可导入同一订阅；手机/平板装 Karing）。
- **geosite/geoip 规则集缺失**：`service_core.log` 报 `flutter_assets/assets/datas/geosite: no such file`；开 `use_remote_geosite` 又因盒子直连不到 github ruleset 主机而下载失败（死锁）。
- **盒子 `/system /vendor /product` 全部 100% 满**，只有 `/data` 有空间 → 常驻脚本放 `/data/adb/service.d/`（KernelSU）或 `/data/local`。
- **盒子里没有 curl/wget**（只有 toybox，含 nc，走不了 HTTPS）→ 下载类操作改在 PC 做再 adb push。PC 直连 GitHub 需 `curl --ssl-no-revoke --noproxy '*'`（schannel 吊销检查会失败）。
- 构建链在 PC：`F:\android-sdk\build-tools\34.0.0`、`F:\android-sdk\platforms\android-34\android.jar`、JDK17 `C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot\bin`。签名 keystore 在本地（**未进仓库**），build.ps1 已改为从环境变量 `KS_ALIAS/KS_PASS` 读。
- **PowerShell 坑**：adb shell 命令里别用双引号嵌套和 `$(...)`、`2>/dev/null`（会被 PowerShell 吞）；复杂命令写成 .sh 用 `su -c 'sh /data/local/tmp/x.sh'` 跑；写文件用 .NET `WriteAllText`+UTF8(无BOM)，别用 `Set-Content -Encoding UTF8`（会加 BOM，javac 报错）。

## 4. 待办 / 可继续完善的方向
1. **sleeper 增强**：把 `IDLE_MS`/`PRE_HOME_MS` 做成可配置（读 SharedPreferences 或设置页）；加“仅当某前台包名(如 xiao.bu.tv)时才退直播”的判断；加看门狗保证无障碍服务存活。
2. **strkeeper 与 service.d 二选一即可**（都防深睡）；可加“检测到 STR 又生效就自动重挂”的自检。
3. **摄像头**：3 台乐橙/Imou，疑似 192.168.2.3 等；待用户给 IP+本地密码后，探 554(RTSP)/80(Web)/37777/8000，做本地预览/录像或接入 Home Assistant。注意网络扫描在这台 PC 上很慢。
4. **文档**：可加英文版 README、给 APK 配图标、GitHub Pages 首页。
5. 若坚持“全家透明旁路由”，评估给盒子刷 OpenWrt/Linux（风险大，需用户明确同意）。

## 4b. 电脑实时操控盒子画面（scrcpy，已跑通）
- 用 **scrcpy** 在电脑上看盒子画面并用鼠标键盘操控。已装：WinGet 的 `Genymobile.scrcpy` v5.0.1。
- 一键脚本：`scripts/scrcpy-view.bat`（双击 → 连盒子 → 唤醒 → 弹画面窗口，带 `--stay-awake` 看画面时不休眠）。
- 手动命令：
  ```bat
  adb connect 192.168.2.25:5555
  scrcpy -s 192.168.2.25:5555 --stay-awake --max-size 1280 --video-bit-rate 4M
  ```
- **常见故障**：黑屏/看不了 = 盒子睡了(`mWakefulness=Asleep`)或 adb 掉线。解法：`adb -s <ip>:5555 shell input keyevent 26` 唤醒，再重开 scrcpy。（本会话已实测此流程。）
- 注意：sleeper 的 2 小时自动休眠会在无人看时灭屏；scrcpy 开着时 `--stay-awake` 可压住。

## 4c. 手机手势遥控项目（⚠️ 源码已丢失，需重建）
- 目标：**手机当遥控器**，用手势通过网络控制盒子（点按/滑动/返回/主页/音量等）。
- 原设计（凭记录，代码已不在本机、盒子也未安装 `com.box.gestureremote`）：
  - 盒子端 App 包名 `com.box.gestureremote`，含 `GestureRemoteApp`、`GestureHttpService`（前台服务起一个 HTTP 服务，端口约 8080）、`HttpServer`、`GestureMapper`（把指令映射成动作）、`GestureView`。
  - 动作实现：优先 **AccessibilityService.performGlobalAction**（HOME/BACK/RECENTS），音量/方向键用 `dispatchGesture` 或注入按键；IR 相关记录为 `/sys/class/sec/tsp/cmd`（**存疑，需在该盒子核实是否真有 IR 节点**）。
  - 手机端 APK 曾命名 `手势遥控器-无权限版.apk`（无系统权限版，走网络发指令）。
  - 已知坑：`GestureRemoteApp.onCreate` 需 Toast 确认服务启动；盒子重启后 adb_keys 恢复自动化 pending。
- **接手者任务**：按上述规格重写 Android 工程（可复用本仓库 sleeper 的 build.ps1 构建流程），或改用更简单的方案（如盒子端跑一个接收 HTTP→`input`/无障碍的脚本，手机端网页/小程序发指令）。
- 现状：**无可交付代码**，仅本规格。若你能连到旧设备/备份可尝试找回 `com.box.gestureremote` 的 apk 反编译。

## 5. 安全红线
- 只用用户自己的设备/账号/密码；不绕过授权、不碰盗版/破解（用户曾要“Skydive第三方免费版”，那是付费跳伞App的破解版，已拒绝）。
- 仓库里**永远不要**提交：keystore、签名密码、订阅URL/token、真实内网IP、adb私钥。
- 用户会临时发 GitHub 令牌让我代操作；用完提醒他删除令牌。

## 6. 快速上手（接手者）
```
git clone https://github.com/a2756200/box-project
# 改代码后本地编译：见 README 第五节（需自备 keystore + Android SDK）
# 装到盒子：双击 install-all.bat（或手动 adb，见 README 第三节）
```
