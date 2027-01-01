package com.example.smsautoforwarder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.telephony.SmsMessage;
import android.telephony.SmsManager;
import android.util.Log;
import java.util.ArrayList;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsAutoForwarder";
    @Override public void onReceive(Context context, Intent intent) {
        if (!"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) return;
        SharedPreferences p = context.getSharedPreferences("forwarder", Context.MODE_PRIVATE);
        if (!p.getBoolean("enabled", false)) return;
        String allowed1 = digits(p.getString("sender1", ""));
        String allowed2 = digits(p.getString("sender2", ""));
        String dest = p.getString("destination", "");
        if (dest.trim().isEmpty()) return;
        Object[] pdus = (Object[]) intent.getExtras().get("pdus");
        if (pdus == null) return;
        String format = intent.getStringExtra("format");
        StringBuilder body = new StringBuilder(); String sender = null;
        for (Object raw : pdus) {
            SmsMessage sms = SmsMessage.createFromPdu((byte[]) raw, format);
            if (sms == null) continue;
            if (sender == null) sender = sms.getOriginatingAddress();
            body.append(sms.getMessageBody());
        }
        if (sender == null) return;
        String from = digits(sender);
        if (!from.equals(allowed1) && !from.equals(allowed2)) return;
        try {
            String forwarded = "پیامک دریافتی از " + sender + ":\n" + body;
            SmsManager manager = SmsManager.getDefault();
            ArrayList<String> parts = manager.divideMessage(forwarded);
            manager.sendMultipartTextMessage(dest, null, parts, null, null);
        } catch (Exception e) { Log.e(TAG, "SMS forwarding failed", e); }
    }
    private static String digits(String s) { return s == null ? "" : s.replaceAll("[^0-9]", ""); }
}
