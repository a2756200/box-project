package com.box.strkeeper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Fires at boot and starts the wakelock keeper service. Because the app is
 * legacy targetSdk, starting a background service from here is allowed.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? "?" : intent.getAction();
        Log.i(StrKeep.TAG, "boot broadcast: " + action);
        try {
            context.startService(new Intent(context, KeepService.class));
        } catch (Throwable t) {
            Log.e(StrKeep.TAG, "startService failed", t);
        }
        // Bonus: if a working su exists, also arm the kernel lock (idempotent).
        StrKeep.applyWithRetry(3, 2000L);
    }
}
