# 更新日志 (CHANGELOG)

本项目遵循“能跑就行”的版本记录。

## v1.0 (2026-12-26)
### 新增
- **sleeper**：2 小时无遥控操作自动休眠；**休眠前 8 秒先把前台直播 App 退回主页**，避免卡在直播画面。
  - 熄屏主路径：设备管理员 `lockNow()`；兜底：无障碍 `GLOBAL_ACTION_LOCK_SCREEN`。
  - 任意遥控操作会重置计时。
- **strkeeper**：开机常驻，持有 `PARTIAL_WAKE_LOCK`，阻止盒子进入 STR 深度待机 → 遥控器电源键**秒醒**。
- **install-all.bat**：一键安装+启用脚本（连盒子、装两个 App、开无障碍与设备管理员、关深度待机）。
- **scripts/**：`disable_str.bat` / `revert_str.bat`（手动开关深度待机）、`zz-keeper.sh`（KernelSU 开机钩子，重启自动生效）。
- 仓库提供 `apk/sleeper.apk`、`apk/strkeeper.apk` 直接下载。

### 安全
- 仓库不含签名密钥、密码、订阅信息或内网 IP；构建脚本改为从环境变量读取签名信息。

### 许可
- MIT
