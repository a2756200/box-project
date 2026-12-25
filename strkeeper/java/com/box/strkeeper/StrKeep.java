package com.box.strkeeper;

import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Holds a kernel wake lock so the box never enters STR (Suspend-To-RAM).
 * Screen still dims after the timeout, but the power key wakes instantly
 * instead of the slow "hold a long time" resume from deep sleep.
 *
 * Mechanism: write a name to /sys/power/wake_lock (root). Fully reversible
 * by writing the same name to /sys/power/wake_unlock.
 */
public final class StrKeep {

    static final String TAG = "StrKeeper";
    static final String LOCK = "disable_str";

    private StrKeep() { }

    /** Run one root command, returning trimmed stdout (or null on failure). */
    private static String su(String cmd) {
        try {
            Process p = Runtime.getRuntime().exec(new String[] { "su", "-c", cmd });
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
            int code = p.waitFor();
            if (code != 0) Log.w(TAG, "su rc=" + code + " for: " + cmd);
            return sb.toString();
        } catch (Throwable t) {
            Log.e(TAG, "su failed: " + cmd, t);
            return null;
        }
    }

    /** True if our lock is currently present in the kernel wakeup_sources. */
    public static boolean isActive() {
        String out = su("grep -c " + LOCK + " /sys/kernel/debug/wakeup_sources 2>/dev/null");
        return out != null && out.trim().matches("[1-9].*");
    }

    /** (Re-)arm the lock. Idempotent; calling twice is harmless. */
    public static boolean apply() {
        su("echo -n " + LOCK + " > /sys/power/wake_lock");
        boolean ok = isActive();
        Log.i(TAG, "apply lock -> " + ok);
        return ok;
    }

    /** Release the lock and restore normal STR deep-suspend. */
    public static boolean release() {
        su("echo -n " + LOCK + " > /sys/power/wake_unlock");
        boolean gone = !isActive();
        Log.i(TAG, "release lock -> " + gone);
        return gone;
    }

    /** Try to arm repeatedly until it sticks (covers early-boot timing). */
    public static boolean applyWithRetry(int attempts, long delayMs) {
        for (int i = 1; i <= attempts; i++) {
            if (apply()) return true;
            try { Thread.sleep(delayMs); } catch (InterruptedException ignored) { }
        }
        return isActive();
    }
}
