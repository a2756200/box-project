package com.box.sleeper;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

/**
 * Self-contained idle sleeper. Auto-starts on boot (system restores enabled
 * accessibility services). Watches user activity; after IDLE_MS with no remote
 * input it locks the screen so the box suspends and stops wasting bandwidth.
 */
public class IdleService extends AccessibilityService {

    private static final String TAG = "BoxSleeper";
    private static final long IDLE_MS = 2L * 60L * 60L * 1000L; // 2 hours
    private static final long CHECK_MS = 5L * 1000L;        // every 5 seconds
    /** Exit the foreground app (live TV) to the launcher this long before sleep. */
    private static final long PRE_HOME_MS = 8L * 1000L;     // 8s before sleep

    private volatile long lastActivity = System.currentTimeMillis();
    private volatile boolean homeSent = false;

    /** Bring the launcher to the foreground so the live-streaming app exits. */
    private void goHome() {
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(home);
            Log.i(TAG, "pre-sleep -> home (live app exited)");
        } catch (Throwable t) {
            Log.e(TAG, "goHome failed", t);
        }
    }

    /** Sleep the display. Primary: device-admin lockNow (independent of keyguard).
     *  Fallback: the classic accessibility lock-screen action. */
    private void lockScreen() {
        boolean ok = false;
        try {
            DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
            if (dpm != null && dpm.isAdminActive(new ComponentName(this, AdminReceiver.class))) {
                dpm.lockNow();
                ok = true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "lockNow failed", t);
        }
        if (!ok) {
            ok = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }
        Log.i(TAG, "idle -> lock screen, ok=" + ok);
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            try {
                long idle = System.currentTimeMillis() - lastActivity;
                if (idle >= IDLE_MS) {
                    lockScreen();
                    homeSent = false;
                    // reset so we don't spam lock on the next tick if it fails
                    lastActivity = System.currentTimeMillis();
                } else if (!homeSent && IDLE_MS - idle <= PRE_HOME_MS) {
                    // 5-10s window before the scheduled sleep: leave the live app.
                    goHome();
                    homeSent = true;
                }
            } catch (Throwable t) {
                Log.e(TAG, "ticker error", t);
            }
            handler.postDelayed(this, CHECK_MS);
        }
    };

    private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            // Any wake / unlock / presence resets the idle timer.
            lastActivity = System.currentTimeMillis();
            homeSent = false;
        }
    };

    @Override
    protected void onServiceConnected() {
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPE_VIEW_CLICKED
                | AccessibilityEvent.TYPE_VIEW_LONG_CLICKED
                | AccessibilityEvent.TYPE_VIEW_FOCUSED
                | AccessibilityEvent.TYPE_VIEW_SCROLLED
                | AccessibilityEvent.TYPE_VIEW_SELECTED
                | AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED
                | AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.notificationTimeout = 100;
        info.flags = AccessibilityServiceInfo.DEFAULT;
        setServiceInfo(info);

        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_SCREEN_ON);
        f.addAction(Intent.ACTION_USER_PRESENT);
        try { registerReceiver(screenReceiver, f); } catch (Throwable ignored) {}

        lastActivity = System.currentTimeMillis();
        handler.removeCallbacks(ticker);
        handler.postDelayed(ticker, CHECK_MS);
        Log.i(TAG, "IdleService connected, threshold=" + IDLE_MS + "ms");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Real user interaction (clicks, focus moves from remote navigation, text changes).
        lastActivity = System.currentTimeMillis();
        homeSent = false;
    }

    @Override
    public void onInterrupt() { }

    @Override
    public boolean onUnbind(Intent intent) {
        handler.removeCallbacks(ticker);
        try { unregisterReceiver(screenReceiver); } catch (Throwable ignored) {}
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(ticker);
        try { unregisterReceiver(screenReceiver); } catch (Throwable ignored) {}
        super.onDestroy();
    }
}
