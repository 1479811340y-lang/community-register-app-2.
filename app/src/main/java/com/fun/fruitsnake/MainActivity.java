package com.fun.fruitsnake;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.graphics.Color;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int CREATE_DOC = 4101;
    private static final int PICK_IMAGE = 4102;
    private WebView web;
    private String pendingHtml;
    private ValueCallback<Uri[]> fileCallback;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(23,107,85));
        getWindow().setNavigationBarColor(Color.rgb(23,107,85));
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(true);
        web.addJavascriptInterface(new JsBridge(), "Android");
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                try { startActivityForResult(Intent.createChooser(intent, "选择调查照片"), PICK_IMAGE); }
                catch (Exception e) { fileCallback = null; callback.onReceiveValue(null); return false; }
                return true;
            }
        });
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    private class JsBridge {
        @JavascriptInterface public void saveWord(String html) {
            runOnUiThread(() -> {
                pendingHtml = html;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/msword");
                intent.putExtra(Intent.EXTRA_TITLE, "涟水县2027年度城市体检调查记录.doc");
                try { startActivityForResult(intent, CREATE_DOC); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "无法打开文件保存窗口", Toast.LENGTH_LONG).show(); }
            });
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CREATE_DOC) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingHtml != null) {
                try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                    out.write(new byte[]{(byte)0xEF,(byte)0xBB,(byte)0xBF});
                    out.write(pendingHtml.getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this, "Word文件已保存", Toast.LENGTH_LONG).show();
                } catch (Exception e) { Toast.makeText(this, "保存失败："+e.getMessage(), Toast.LENGTH_LONG).show(); }
            }
            pendingHtml = null;
        } else if (requestCode == PICK_IMAGE && fileCallback != null) {
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int n = data.getClipData().getItemCount();
                    results = new Uri[n];
                    for (int i=0;i<n;i++) results[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) results = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(results);
            fileCallback = null;
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}