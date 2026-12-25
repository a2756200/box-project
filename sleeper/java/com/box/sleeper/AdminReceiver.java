package com.box.sleeper;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

/** Device admin that only requests force-lock, so lockNow() can sleep the screen. */
public class AdminReceiver extends DeviceAdminReceiver {
    @Override public void onEnabled(Context context, Intent intent) { }
    @Override public void onDisabled(Context context, Intent intent) { }
}
