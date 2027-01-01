package com.example.smsautoforwarder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) && c.getSharedPreferences("forwarder", Context.MODE_PRIVATE).getBoolean("enabled", false)) {
            Intent service = new Intent(c, ForwarderService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) c.startForegroundService(service); else c.startService(service);
        }
    }
}
