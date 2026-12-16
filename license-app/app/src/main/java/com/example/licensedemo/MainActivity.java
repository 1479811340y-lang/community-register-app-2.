package com.example.licensedemo;

import android.app.Activity;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Locale;

public class MainActivity extends Activity {
    // 部署 Cloudflare Worker 后，把这里替换为你的 https://xxx.workers.dev
    private static final String API_BASE = "https://autumn-star-9bb5.1479811340y.workers.dev";
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private String deviceId;
    private EditText codeInput;
    private TextView status;
    private Button login;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (deviceId == null) deviceId = "unknown-device";
        showUi();
        String token = getPreferences(MODE_PRIVATE).getString("token", null);
        if (token != null) validateSaved(token);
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
        desc.setText("联网验证 · 首次激活绑定本机"); desc.setTextSize(14); desc.setTextColor(Color.DKGRAY);
        desc.setGravity(Gravity.CENTER); desc.setPadding(0,0,0,28); root.addView(desc);
        codeInput = new EditText(this); codeInput.setSingleLine(true);
        codeInput.setHint("请输入授权码"); codeInput.setTextSize(16); codeInput.setPadding(16,14,16,14);
        root.addView(codeInput,new LinearLayout.LayoutParams(-1,-2));
        login = new Button(this); login.setText("验证并登录"); root.addView(login,new LinearLayout.LayoutParams(-1,-2));
        status = new TextView(this); status.setTextSize(14); status.setTextColor(Color.DKGRAY);
        status.setPadding(4,20,4,20); root.addView(status);
        Button clear = new Button(this); clear.setText("退出登录"); root.addView(clear);
        TextView note = new TextView(this);
        note.setText("需要先部署授权服务器并配置服务地址。"); note.setTextSize(12);
        note.setTextColor(Color.GRAY); note.setPadding(0,26,0,0); root.addView(note);
        setContentView(root);
        login.setOnClickListener(v -> activate());
        clear.setOnClickListener(v -> {getPreferences(MODE_PRIVATE).edit().clear().apply();status.setText("已退出登录");});
        status.setText("尚未登录");
    }

    private JSONObject post(String path, JSONObject body) throws Exception {
        URL url = new URL(API_BASE + path);
        HttpURLConnection c = (HttpURLConnection)url.openConnection();
        c.setRequestMethod("POST"); c.setConnectTimeout(12000); c.setReadTimeout(12000);
        c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json; charset=utf-8");
        try(OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes(StandardCharsets.UTF_8));}
        int code=c.getResponseCode();
        InputStream is=(code>=200&&code<400)?c.getInputStream():c.getErrorStream();
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] buf=new byte[2048]; int n; while((n=is.read(buf))!=-1)out.write(buf,0,n);
        c.disconnect();
        return new JSONObject(out.toString("UTF-8"));
    }

    private void activate() {
        String code=codeInput.getText().toString().trim().toUpperCase(Locale.ROOT);
        if(code.isEmpty()){status.setText("请输入授权码");return;}
        if(API_BASE.contains("YOUR-WORKER")){status.setText("服务器地址尚未配置，不能进行真实验证");return;}
        login.setEnabled(false); status.setText("正在连接服务器验证…");
        io.execute(() -> {
            try {
                JSONObject b=new JSONObject();b.put("code",code);b.put("deviceId",deviceId);
                JSONObject r=post("/api/activate",b);
                if(!r.optBoolean("ok"))throw new Exception(r.optString("error","验证失败"));
                String token=r.getString("token");
                getPreferences(MODE_PRIVATE).edit().putString("token",token).apply();
                runOnUiThread(() -> {status.setText("授权成功，已绑定本机");login.setEnabled(true);});
            } catch(Exception e){runOnUiThread(() -> {status.setText("登录失败："+e.getMessage());login.setEnabled(true);});}
        });
    }

    private void validateSaved(String token) {
        if(API_BASE.contains("YOUR-WORKER"))return;
        io.execute(() -> {
            try {
                JSONObject b=new JSONObject();b.put("token",token);b.put("deviceId",deviceId);
                JSONObject r=post("/api/validate",b);
                runOnUiThread(() -> status.setText(r.optBoolean("ok")?"已登录：服务器授权有效":"登录失效："+r.optString("error")));
            } catch(Exception e){runOnUiThread(() -> status.setText("暂时无法连接授权服务器"));}
        });
    }

    @Override protected void onDestroy(){super.onDestroy();io.shutdown();}
}
