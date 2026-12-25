package com.box.strkeeper;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.PowerManager;
import android.content.Context;
import android.util.Log;

/**
 * Holds a PARTIAL_WAKE_LOCK forever. The CPU is therefore never allowed to
 * reach the kernel suspend path, so the box does not enter STR even after the
 * screen dims. Waking with the power key is then instant. Needs only the normal
 * WAKE_LOCK permission (no root).
 */
public class KeepService extends Service {

    private PowerManager.WakeLock wl;
    private static volatile boolean held = false;

    public static boolean isHeld() { return held; }

    @Override
    public void onCreate() {
        super.onCreate();
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "StrKeeper:keep");
        wl.setReferenceCounted(false);
        wl.acquire();
        held = true;
        Log.i(StrKeep.TAG, "KeepService acquired PARTIAL_WAKE_LOCK");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (wl != null && !wl.isHeld()) {
            wl.acquire();
            held = true;
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (wl != null) {
            if (wl.isHeld()) wl.release();
            held = false;
            Log.i(StrKeep.TAG, "KeepService released wake lock");
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
