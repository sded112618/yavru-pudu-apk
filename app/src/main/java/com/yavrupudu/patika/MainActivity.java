package com.yavrupudu.patika;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            runOnUiThread(() -> {
                TextView tv = new TextView(this);
                tv.setText("COKME NEDENI:\n" + e.toString());
                tv.setPadding(32, 64, 32, 32);
                setContentView(tv);
            });
        });

        try {
            WebView wv = new WebView(this);
            WebSettings s = wv.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setAllowFileAccess(true);
            wv.setWebViewClient(new WebViewClient());
            setContentView(wv);
            wv.loadUrl("file:///android_asset/index.html");
        } catch (Throwable ex) {
            TextView tv = new TextView(this);
            tv.setText("ONCREATE HATASI:\n" + ex.toString());
            tv.setPadding(32, 64, 32, 32);
            setContentView(tv);
        }
    }
}
