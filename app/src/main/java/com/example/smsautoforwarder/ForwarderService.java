package com.example.smsautoforwarder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

public class ForwarderService extends Service {
    private static final String CHANNEL = "sms_forwarder_active";
    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "وضعیت فوروارد پیامک", NotificationManager.IMPORTANCE_LOW));
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        b.setSmallIcon(android.R.drawable.sym_action_email).setContentTitle("فوروارد پیامک فعال است").setContentText("پیامک‌های دو فرستنده مجاز بررسی می‌شوند.").setOngoing(true);
        startForeground(17, b.build());
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (!getSharedPreferences("forwarder", MODE_PRIVATE).getBoolean("enabled", false)) stopSelf();
        return START_STICKY;
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
