@echo off
chcp 65001 >nul
REM ============================================================
REM  电脑实时看/操控盒子画面（scrcpy 一键启动）
REM  前提：电脑装了 scrcpy（含 adb）。盒子开了网络调试。
REM  双击即可：连接盒子 -> 弹出可鼠标操控的实时画面窗口
REM ============================================================
set "BOX_IP=192.168.2.25"
set /p BOX_IP=盒子IP（回车=默认 %BOX_IP%）:

REM 定位 scrcpy（winget 安装路径优先，其次 PATH）
set "SCRCPY=scrcpy"
if exist "%LOCALAPPDATA%\Microsoft\WinGet\Packages" (
  for /d %%D in ("%LOCALAPPDATA%\Microsoft\WinGet\Packages\Genymobile.scrcpy_*") do set "SCRCPY=%%D\scrcpy-win64-v5.0.1\scrcpy.exe"
)

adb connect %BOX_IP%:5555
REM 若盒子在睡觉, 先唤醒
adb -s %BOX_IP%:5555 shell "dumpsys power | grep -q 'Asleep' && input keyevent 26"

echo 启动 scrcpy（--stay-awake 让盒子看画面期间不休眠）...
start "" "%SCRCPY%" -s %BOX_IP%:5555 --stay-awake --max-size 1280 --video-bit-rate 4M
exit /b 0
