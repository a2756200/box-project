@echo off
chcp 65001 >nul
REM ============================================================
REM  一键安装：给电视盒子装 sleeper + strkeeper 并自动启用
REM  用法：
REM   1) 把 sleeper.apk、strkeeper.apk 和这个 install-all.bat 放同一个文件夹
REM   2) 双击本文件，按提示输入盒子IP（回车默认 192.168.2.25）
REM  前提：电脑装了 adb，盒子开了“网络调试(ADB)”
REM ============================================================
set "BOX_IP=192.168.2.25"
set /p BOX_IP=请输入盒子IP（直接回车=用默认 %BOX_IP%）: 

echo.
echo [1/5] 连接盒子 %BOX_IP% ...
adb connect %BOX_IP%:5555
timeout /t 2 /nobreak >nul

echo [2/5] 安装 sleeper（自动休眠+睡前退桌面）...
adb -s %BOX_IP%:5555 install -r sleeper.apk

echo [3/5] 安装 strkeeper（防深度待机，唤醒秒亮）...
adb -s %BOX_IP%:5555 install -r strkeeper.apk

echo [4/5] 启用 sleeper 所需权限（无障碍 + 设备管理员）...
adb -s %BOX_IP%:5555 shell "settings put secure enabled_accessibility_services com.box.sleeper/.IdleService"
adb -s %BOX_IP%:5555 shell "settings put secure accessibility_enabled 1"
adb -s %BOX_IP%:5555 shell "dpm set-active-admin com.box.sleeper/.AdminReceiver"

echo [5/5] 顺手关掉“深度待机”（可选，让盒子唤醒更快）...
adb -s %BOX_IP%:5555 shell "su -c 'echo -n disable_str > /sys/power/wake_lock'" 2>nul

echo.
echo ========================================
echo  完成！现在：
echo   - 盒子 2 小时没遥控 → 先退回主页再自动休眠
echo   - 按遥控器电源键 → 秒醒
echo  如果第4步报“already”或成功提示，都正常。
echo ========================================
pause
