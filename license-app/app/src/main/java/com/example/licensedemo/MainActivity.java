package com.example.licensedemo;

import android.app.Activity;
import android.os.Bundle;
import android.provider.Settings;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/** Standalone demonstration only. Production licensing must be verified by a server. */
public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private TextView status;
    private EditText codeInput;
    private String deviceId;
    private static final String DEMO_CODE = "DEMO-2026-ABCD-EFGH";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("license_demo", MODE_PRIVATE);
        deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (deviceId == null) deviceId = "unknown-device";
        showUi();
    }

    private void showUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(246,248,251));

        TextView title = new TextView(this);
        title.setText("授权码登录"); title.setTextSize(26); title.setTextColor(Color.rgb(25,45,75));
        title.setGravity(Gravity.CENTER); title.setPadding(0,20,0,12);
        root.addView(title, new LinearLayout.LayoutParams(-1,-2));

        TextView desc = new TextView(this);
        desc.setText("独立授权系统演示版 · 首次激活绑定本机"); desc.setTextSize(14); desc.setTextColor(Color.DKGRAY);
        desc.setGravity(Gravity.CENTER); desc.setPadding(0,0,0,28);
        root.addView(desc);

        codeInput = new EditText(this);
        codeInput.setSingleLine(true); codeInput.setHint("请输入授权码"); codeInput.setTextSize(16);
        codeInput.setPadding(16,14,16,14);
        root.addView(codeInput, new LinearLayout.LayoutParams(-1,-2));

        Button login = new Button(this); login.setText("验证并登录");
        root.addView(login, new LinearLayout.LayoutParams(-1,-2));
        status = new TextView(this); status.setTextSize(14); status.setTextColor(Color.DKGRAY); status.setPadding(4,20,4,20);
        root.addView(status);

        Button clear = new Button(this); clear.setText("清除本机演示登录状态"); root.addView(clear);
        TextView note = new TextView(this);
        note.setText("测试码："+DEMO_CODE+"\n注意：这是离线演示码，不具备生产级防伪能力。正式授权必须接入 HTTPS 服务端。");
        note.setTextSize(12); note.setTextColor(Color.GRAY); note.setPadding(0,26,0,0);
        root.addView(note);
        setContentView(root);

        login.setOnClickListener(v -> verify());
        clear.setOnClickListener(v -> { prefs.edit().clear().apply(); status.setText("已清除本机登录状态"); });
        String saved = prefs.getString("bound_device", null);
        if (saved != null && saved.equals(deviceId) && prefs.getBoolean("logged_in", false)) {
            status.setText("已登录：本机授权有效（演示状态）");
        } else {
            status.setText("尚未登录");
        }
    }

    private void verify() {
        String code = codeInput.getText().toString().trim().toUpperCase(Locale.ROOT);
        if (!code.matches("[A-Z0-9]{3,8}(-[A-Z0-9]{3,8}){2,3}")) {
            status.setText("授权码格式不正确"); return;
        }
        String bound = prefs.getString("bound_device", null);
        if (!DEMO_CODE.equals(code)) { status.setText("授权码无效"); return; }
        if (bound != null && !bound.equals(deviceId)) { status.setText("此授权码已绑定其他设备"); return; }
        prefs.edit().putString("bound_device", deviceId).putBoolean("logged_in", true).apply();
        status.setText("验证成功！已绑定本机并保存登录状态。");
    }
}
