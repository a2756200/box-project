package com.box.strkeeper;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Control panel. Opening it also lifts the app's "stopped" state so
 * BOOT_COMPLETED reliably fires on future reboots.
 */
public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        int pad = dp(24);
        root.setPadding(pad, pad, pad, pad);

        status = new TextView(this);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        root.addView(status, lp());

        Button on = new Button(this);
        on.setText("开启秒醒（阻止 STR）");
        on.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startService(new Intent(MainActivity.this, KeepService.class));
                refresh();
            }
        });
        root.addView(on, lp());

        Button off = new Button(this);
        off.setText("恢复深睡（停止 keeper）");
        off.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                stopService(new Intent(MainActivity.this, KeepService.class));
                StrKeep.release();
                refresh();
            }
        });
        root.addView(off, lp());

        setContentView(root);
        // Start on launch so opening the app once is enough for this session.
        startService(new Intent(this, KeepService.class));
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean keep = KeepService.isHeld();
        boolean kernel = StrKeep.isActive();
        status.setText("keeper 服务：" + (keep ? "运行中 · STR 已阻止（秒醒）" : "未运行")
                + (kernel ? "\n内核锁：已挂" : ""));
    }

    private static LinearLayout.LayoutParams lp() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(12);
        return p;
    }

    private static int dp(int v) { return (int) (v * 1.0f + 0.5f); }
}
