@echo off
REM Disable STR deep-suspend on the TV box (wake becomes instant). Reversible via revert_str.bat.
REM Set BOX_IP to your box's LAN address first (do NOT hardcode your real IP if you publish this).
if "%BOX_IP%"=="" ( echo Set BOX_IP first, e.g.  set BOX_IP=192.168.1.50 & exit /b 1 )
adb connect %BOX_IP%:5555
adb -s %BOX_IP%:5555 shell "su -c 'echo -n disable_str > /sys/power/wake_lock'"
echo STR deep-suspend is OFF.
adb -s %BOX_IP%:5555 shell "su -c 'cat /sys/kernel/debug/wakeup_sources'" | findstr disable_str
pause
