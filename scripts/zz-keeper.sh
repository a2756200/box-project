#!/system/bin/sh
# KernelSU boot hook: place at /data/adb/service.d/zz-keeper.sh (chmod 700).
# Runs as root at every boot: enable IP forwarding + block STR deep-suspend
# (so the box wakes instantly instead of needing a long power-button hold).
echo 1 > /proc/sys/net/ipv4/ip_forward
echo -n disable_str > /sys/power/wake_lock
