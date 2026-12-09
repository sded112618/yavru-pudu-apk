package com.yavrupudu.patika;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class MainActivity extends Activity {

    private WebView webView;
    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;
    private boolean isLoadingInterstitial = false;
    private boolean isLoadingRewarded = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Resmi Google Test Reklam Birimi Kimlikleri
    private static final String INTERSTITIAL_TEST_ID = "ca-app-pub-3940256099942544/1033173712";
    private static final String REWARDED_TEST_ID = "ca-app-pub-3940256099942544/5224354917";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        GameBridge bridge = new GameBridge();
        webView.addJavascriptInterface(bridge, "AndroidScore");
        webView.addJavascriptInterface(bridge, "GameBridge");

        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/index.html");

        MobileAds.initialize(this, initializationStatus -> {
            loadInterstitialAd();
            loadRewardedAd();
        });
    }

    private void loadInterstitialAd() {
        if (isLoadingInterstitial || interstitialAd != null) return;
        isLoadingInterstitial = true;

        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, INTERSTITIAL_TEST_ID, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(InterstitialAd ad) {
                interstitialAd = ad;
                isLoadingInterstitial = false;
            }

            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                interstitialAd = null;
                isLoadingInterstitial = false;
                mainHandler.postDelayed(() -> loadInterstitialAd(), 10000);
            }
        });
    }

    private void loadRewardedAd() {
        if (isLoadingRewarded || rewardedAd != null) return;
        isLoadingRewarded = true;

        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, REWARDED_TEST_ID, adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(RewardedAd ad) {
                rewardedAd = ad;
                isLoadingRewarded = false;
            }

            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                rewardedAd = null;
                isLoadingRewarded = false;
                Toast.makeText(MainActivity.this, "Reklam yüklenemedi (Kod: " + loadAdError.getCode() + ")", Toast.LENGTH_SHORT).show();
                mainHandler.postDelayed(() -> loadRewardedAd(), 8000);
            }
        });
    }

    public class GameBridge {

        @JavascriptInterface
        public void setScore(int score) {
        }

        @JavascriptInterface
        public void showAd() {
            runOnUiThread(() -> {
                if (interstitialAd != null) {
                    interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            interstitialAd = null;
                            loadInterstitialAd();
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(AdError adError) {
                            interstitialAd = null;
                            loadInterstitialAd();
                        }
                    });
                    interstitialAd.show(MainActivity.this);
                } else {
                    loadInterstitialAd();
                }
            });
        }

        @JavascriptInterface
        public void showRewardedAd() {
            runOnUiThread(() -> {
                if (rewardedAd != null) {
                    rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            rewardedAd = null;
                            loadRewardedAd();
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(AdError adError) {
                            rewardedAd = null;
                            loadRewardedAd();
                            Toast.makeText(MainActivity.this, "Reklam gösterim hatası: " + adError.getCode(), Toast.LENGTH_SHORT).show();
                            webView.evaluateJavascript("window.onAdRewardFailed && window.onAdRewardFailed('Reklam gösterilemedi');", null);
                        }
                    });

                    rewardedAd.show(MainActivity.this, rewardItem -> {
                        webView.evaluateJavascript("window.onAdRewardEarned && window.onAdRewardEarned();", null);
                    });
                } else {
                    Toast.makeText(MainActivity.this, "Test reklamı hazırlanıyor, 3 saniye sonra tekrar basın...", Toast.LENGTH_SHORT).show();
                    loadRewardedAd();
                    webView.evaluateJavascript("window.onAdRewardFailed && window.onAdRewardFailed('Reklam hazırlanıyor');", null);
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
