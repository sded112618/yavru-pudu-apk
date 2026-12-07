package com.yavrupudu.patika;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView scoreView;
    private int currentScore = 0;

    public class GameBridge {
        @JavascriptInterface
        public void setScore(int score) {
            runOnUiThread(() -> {
                currentScore = Math.max(0, score);
                scoreView.setText("PUAN: " + currentScore);
                scoreView.bringToFront();
            });
        }

        @JavascriptInterface
        public void addScore(int points) {
            runOnUiThread(() -> {
                currentScore = Math.max(0, currentScore + points);
                scoreView.setText("PUAN: " + currentScore);
                scoreView.bringToFront();
            });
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
            FrameLayout root = new FrameLayout(this);
            root.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            WebView wv = new WebView(this);
            wv.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            WebSettings s = wv.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setAllowFileAccess(true);
            s.setMediaPlaybackRequiresUserGesture(false);
            wv.addJavascriptInterface(new GameBridge(), "AndroidScore");
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    String hookJs = "javascript:(function(){" +
                        "if(window.__puduScoreHooked) return; window.__puduScoreHooked = true;" +
                        "let lastVal = null;" +
                        "function syncScore(){" +
                        "  try {" +
                        "    let candidates = [window.score, window.puan, window.currentScore, window.totalScore, window.points];" +
                        "    for (let i = 0; i < candidates.length; i++) {" +
                        "      if (typeof candidates[i] === 'number' && !isNaN(candidates[i]) && candidates[i] !== lastVal) {" +
                        "        lastVal = candidates[i];" +
                        "        if (window.AndroidScore && AndroidScore.setScore) AndroidScore.setScore(candidates[i]);" +
                        "        return;" +
                        "      }" +
                        "    }" +
                        "    let els = document.querySelectorAll('*');" +
                        "    for (let j = 0; j < els.length; j++) {" +
                        "      let txt = (els[j].innerText || '').trim();" +
                        "      let m = txt.match(/(?:PUAN|SKOR|SCORE)\\s*[:\\-]?\\s*(\\d+)/i);" +
                        "      if (m) {" +
                        "        let n = parseInt(m[1], 10);" +
                        "        if (!isNaN(n) && n !== lastVal) {" +
                        "          lastVal = n;" +
                        "          if (window.AndroidScore && AndroidScore.setScore) AndroidScore.setScore(n);" +
                        "          return;" +
                        "        }" +
                        "      }" +
                        "    }" +
                        "  } catch(e) {}" +
                        "}" +
                        "setInterval(syncScore, 350);" +
                        "})();";
                    view.loadUrl(hookJs);
                }
            });

            scoreView = new TextView(this);
            scoreView.setText("PUAN: 0");
            scoreView.setTextColor(Color.WHITE);
            scoreView.setTextSize(13f);
            scoreView.setTypeface(Typeface.DEFAULT_BOLD);
            scoreView.setSingleLine(true);
            scoreView.setElevation(20f);
            scoreView.setPadding(24, 10, 24, 10);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#E61B2432"));
            bg.setCornerRadius(24f);
            bg.setStroke(2, Color.parseColor("#FFD166"));
            scoreView.setBackground(bg);

            FrameLayout.LayoutParams scoreParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            scoreParams.gravity = Gravity.TOP | Gravity.END;
            scoreParams.setMargins(16, 130, 24, 16);
            scoreView.setLayoutParams(scoreParams);

            root.addView(wv);
            root.addView(scoreView);
            scoreView.bringToFront();
            setContentView(root);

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
