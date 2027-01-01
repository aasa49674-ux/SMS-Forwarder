package com.example.smsautoforwarder;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.PhoneNumberUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQ = 71;
    private EditText sender1, sender2, destination;
    private TextView status;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("forwarder", MODE_PRIVATE);
        buildUi();
        sender1.setText(prefs.getString("sender1", ""));
        sender2.setText(prefs.getString("sender2", ""));
        destination.setText(prefs.getString("destination", ""));
        updateStatus();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 32, 28, 24);
        root.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LOCALE);
        TextView title = new TextView(this); title.setText("فوروارد خودکار پیامک"); title.setTextSize(23); title.setGravity(Gravity.CENTER);
        root.addView(title, match());
        TextView notice = new TextView(this);
        notice.setText("این برنامه فقط پیامک‌های دو شماره‌ای را که در زیر وارد می‌کنید، به شماره مقصد می‌فرستد. با فعال‌سازی، محتوای پیامک‌ها از طریق SMS ارسال می‌شود. فقط برای شماره‌ها و پیامک‌هایی استفاده کنید که مجوز دریافت و انتقال آن‌ها را دارید.");
        notice.setTextSize(14); notice.setPadding(0, 20, 0, 20); root.addView(notice, match());
        sender1 = field(root, "شماره فرستنده اول");
        sender2 = field(root, "شماره فرستنده دوم");
        destination = field(root, "شماره مقصد فوروارد");
        Button save = new Button(this); save.setText("ذخیره شماره‌ها"); root.addView(save, match());
        Button start = new Button(this); start.setText("ذخیره و فعال‌سازی فوروارد"); root.addView(start, match());
        Button stop = new Button(this); stop.setText("توقف فوروارد"); root.addView(stop, match());
        status = new TextView(this); status.setTextSize(14); status.setPadding(0, 18, 0, 0); root.addView(status, match());
        save.setOnClickListener(v -> { if (saveValues()) toast("شماره‌ها ذخیره شدند."); });
        start.setOnClickListener(v -> { if (saveValues()) requestAndStart(); });
        stop.setOnClickListener(v -> { prefs.edit().putBoolean("enabled", false).apply(); stopService(new Intent(this, ForwarderService.class)); updateStatus(); toast("فوروارد متوقف شد."); });
        setContentView(root);
        status.setText(prefs.getBoolean("enabled", false) ? "وضعیت: فعال" : "وضعیت: غیرفعال");
    }

    private EditText field(LinearLayout root, String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setInputType(3); root.addView(e, match()); return e;
    }
    private LinearLayout.LayoutParams match() { return new LinearLayout.LayoutParams(-1, -2); }
    private boolean saveValues() {
        String a = sender1.getText().toString().trim(), b = sender2.getText().toString().trim(), d = destination.getText().toString().trim();
        if (a.isEmpty() || b.isEmpty() || d.isEmpty() || digits(a).length() < 7 || digits(b).length() < 7 || digits(d).length() < 7) { toast("هر سه شماره را با کد کشور وارد کنید."); return false; }
        if (digits(a).equals(digits(b))) { toast("دو شماره فرستنده باید متفاوت باشند."); return false; }
        prefs.edit().putString("sender1", a).putString("sender2", b).putString("destination", d).apply(); return true;
    }
    private void requestAndStart() {
        if (checkSelfPermission(Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED || checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECEIVE_SMS, Manifest.permission.SEND_SMS}, REQ);
        } else startForwarder();
    }
    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r,p,g);
        if (r == REQ) { boolean ok = true; for (int x : g) if (x != PackageManager.PERMISSION_GRANTED) ok = false; if (ok) startForwarder(); else toast("بدون مجوز دریافت و ارسال پیامک، برنامه کار نمی‌کند."); }
    }
    private void startForwarder() {
        prefs.edit().putBoolean("enabled", true).apply();
        startService(new Intent(this, ForwarderService.class));
        updateStatus(); toast("فوروارد فعال شد.");
    }
    private void updateStatus() { if (status != null) status.setText(prefs.getBoolean("enabled", false) ? "وضعیت: فعال" : "وضعیت: غیرفعال"); }
    private String digits(String s) { return s.replaceAll("[^0-9]", ""); }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
