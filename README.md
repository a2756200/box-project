![banner](assets/banner.svg)

# 盒子小工具（box-project）—— 小白版使用说明

给**已 root 的安卓电视盒子**用的两个小工具 + 一键安装脚本。
作用一句话：

| 工具 | 干什么 | 你会感觉到什么 |
|---|---|---|
| **sleeper** | 盒子长时间没人用就自动休眠；**休眠前 8 秒先把直播 App 退回主页** | 看电视没人动 → 自动退出直播回桌面 → 再灭屏省电，不会卡在直播画面 |
| **strkeeper** | 让盒子别进“深度待机” | 按遥控器电源键**一秒亮屏**，不用长按好几秒 |

> 默认休眠等待时间 = **2 小时**无遥控操作。

---

## 📥 快速下载（点一下就下）
| 文件 | 说明 | 下载 |
|---|---|---|
| sleeper.apk | 自动休眠 + 睡前退直播 | [⬇ 下载](https://github.com/a2756200/box-project/raw/main/apk/sleeper.apk) |
| strkeeper.apk | 防深度待机·秒醒 | [⬇ 下载](https://github.com/a2756200/box-project/raw/main/apk/strkeeper.apk) |
| install-all.bat | 一键安装脚本 | [⬇ 下载](https://github.com/a2756200/box-project/raw/main/install-all.bat) |

![license](https://img.shields.io/badge/license-MIT-green) ![platform](https://img.shields.io/badge/Android-TV%20box-blue) ![root](https://img.shields.io/badge/needs-root-orange)

> 懒人三步：下载上面 3 个文件 → 放同一个文件夹 → 双击 `install-all.bat` → 回车。搞定。

---

## 一、你需要准备（都很简单）
1. 一台**已经 root 的安卓电视盒子**（本项目针对 KernelSU 的盒子，如 HK1 RBOX K8）。
2. 一台 **Windows 电脑**。
3. 电脑上有 **adb**（安卓调试工具）。没有的话见文末【怎么装 adb】。
4. 盒子开启了**网络调试（ADB over Network / TCP 调试）**，并和电脑在**同一个路由器/WiFi**下。

> 不知道盒子 IP？一般形如 `192.168.x.x`。可在盒子“设置 → 关于/网络”里看，或路由器后台看设备列表。

---

## 二、最简单用法（强烈推荐，零敲命令）
1. 到本页 **Releases**（右侧“ releases / 发行版”）下载两个文件：
   - `sleeper.apk`
   - `strkeeper.apk`
2. 把这两个 apk，和仓库里的 **`install-all.bat`**，放到**同一个文件夹**。
3. **双击 `install-all.bat`**：
   - 提示输入盒子 IP → 直接回车用默认，或输入你的盒子 IP。
   - 它会自动：连接盒子 → 装两个 App → 开权限 → 关深度待机。
4. 看到“完成！”就搞定了。

> 全程不用手敲任何命令。

---

## 三、手动方式（想自己来 / 一键脚本失败时）
把两个 apk 传到盒子并安装，然后开权限：
```bat
adb connect 你的盒子IP:5555
adb install -r sleeper.apk
adb install -r strkeeper.apk

:: 启用 sleeper（缺一不可）
adb shell settings put secure enabled_accessibility_services com.box.sleeper/.IdleService
adb shell settings put secure accessibility_enabled 1
adb shell dpm set-active-admin com.box.sleeper/.AdminReceiver
```
strkeeper 装完会自动开机常驻，无需额外操作。

---

## 四、常见问题（对照排查）

| 现象 | 原因 / 解决 |
|---|---|
| 双击 bat 一闪而过 / 说找不到 adb | 电脑没装 adb，见文末 |
| `adb connect` 连不上 | 盒子没开网络调试；或 IP 填错；或不在同一网络 |
| 装完不自动休眠 | 第 4 步权限没生效：确认 `accessibility_enabled=1` 且设备管理员已激活（脚本里有） |
| 休眠了但没先退直播 | 需要无障碍服务在跑；重启一次盒子让 sleeper 自启后再看 |
| 唤醒还是要按很久 | 第 5 步“关深度待机”没成功（盒子可能没 root）。root 盒子才会生效 |
| 想改休眠时间(默认2小时) | 改 `sleeper/java/com/box/sleeper/IdleService.java` 里的 `IDLE_MS`，重新编译（见下） |

---

## 五、想自己改代码 / 重新编译（进阶，可跳过）
需要 Android SDK(build-tools 34)、android.jar、JDK，并**自己建一个签名 keystore**（仓库不含密钥）：
```powershell
keytool -genkeypair -keystore debug.keystore -alias mykey -keyalg RSA -keysize 2048 -validity 10000
$env:KS_ALIAS="mykey"; $env:KS_PASS="你的密码"
pwsh ./sleeper/build.ps1        # 生成 sleeper/app.apk
pwsh ./strkeeper/build.ps1      # 生成 strkeeper/app.apk
```
把生成的 app.apk 改名成 sleeper.apk / strkeeper.apk 即可用。

---

## 六、怎么装 adb（电脑没有时）
1. 下载 Google 官方 “SDK Platform-Tools”（搜 “Android platform-tools download”）。
2. 解压到任意文件夹，例如 `D:\platform-tools`。
3. 在该文件夹地址栏输入 `cmd` 回车，就能用 `adb` 命令。
（一键脚本需要 adb 在电脑环境变量里，或和脚本放一起。）

---

## 安全 / 说明
- 本仓库**不含任何密码、签名密钥、订阅信息或你的内网 IP**。
- 仅用于**你自己的设备**。
- 许可：MIT。
