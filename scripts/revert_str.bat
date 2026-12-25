@echo off
REM Restore normal STR deep-suspend (undo disable_str.bat).
if "%BOX_IP%"=="" ( echo Set BOX_IP first. & exit /b 1 )
adb connect %BOX_IP%:5555
adb -s %BOX_IP%:5555 shell "su -c 'echo -n disable_str > /sys/power/wake_unlock'"
echo STR deep-suspend restored.
pause
