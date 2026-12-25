package com.box.sleeper;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * adb test trigger: adb shell am broadcast -a com.box.sleeper.TEST_LOCK
 * Lets us verify the lockNow path on demand instead of waiting for the 40-min idle.
 */
public class TestTrigger extends BroadcastReceiver {
    private static final String TAG = "BoxSleeper";

    @Override public void onReceive(Context context, Intent intent) {
        try {
            android.app.admin.DevicePolicyManager dpm = (android.app.admin.DevicePolicyManager)
                    context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            boolean ok = false;
            if (dpm != null && dpm.isAdminActive(new ComponentName(context, AdminReceiver.class))) {
                dpm.lockNow();
                ok = true;
            }
            Log.i(TAG, "TEST_LOCK -> lockNow, ok=" + ok);
        } catch (Throwable t) {
            Log.e(TAG, "TEST_LOCK error", t);
        }
    }
}
