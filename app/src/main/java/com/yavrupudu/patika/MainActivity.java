package com.yavrupudu.patika;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

public class MainActivity extends Activity {

    private int currentScore = 0;

    public class GameBridge {
        @JavascriptInterface
        public void setScore(int score) {
            currentScore = Math.max(0, score);
        }

        @JavascriptInterface
        public void addScore(int points) {
            currentScore = Math.max(0, currentScore + points);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            runOnUiThread(() -> {
                TextView tv = new TextView(this);
                tv.setText("HATA:\n" + e.toString());
                tv.setTextColor(Color.WHITE);
                tv.setBackgroundColor(Color.BLACK);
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
            s.setMediaPlaybackRequiresUserGesture(false);
            wv.addJavascriptInterface(new GameBridge(), "AndroidScore");
            wv.setWebViewClient(new WebViewClient());
            setContentView(wv);
            wv.loadUrl("file:///android_asset/index.html");
        } catch (Throwable ex) {
            TextView tv = new TextView(this);
            tv.setText("ACILIS HATASI:\n" + ex.toString());
            tv.setTextColor(Color.WHITE);
            tv.setBackgroundColor(Color.BLACK);
            tv.setPadding(32, 64, 32, 32);
            setContentView(tv);
        }
    }
}
