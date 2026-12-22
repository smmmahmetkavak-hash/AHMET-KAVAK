package com.ucbaykus.mahjong;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class MainActivity extends Activity {
    // TEST ödüllü reklam kimliği (Google'ın). Yayından önce kendi AdMob kimliğinizle değiştirin.
    private static final String ODULLU_REKLAM_ID = "ca-app-pub-3940256099942544/5224354917";

    private WebView web;
    private RewardedAd reklam;
    private boolean odulAlindi = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());
        web.setBackgroundColor(0xFF1A5239);
        web.addJavascriptInterface(new ReklamKopru(), "AndroidReklam");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");

        // Aile politikası: çocuklara uygun reklam ayarları
        RequestConfiguration ayar = MobileAds.getRequestConfiguration().toBuilder()
                .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
                .setTagForUnderAgeOfConsent(RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build();
        MobileAds.setRequestConfiguration(ayar);
        MobileAds.initialize(this, durum -> reklamYukle());
    }

    private void reklamYukle() {
        RewardedAd.load(this, ODULLU_REKLAM_ID, new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd ad) { reklam = ad; }
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError hata) { reklam = null; }
        });
    }

    private void sonucGonder(boolean ok) {
        web.post(() -> web.evaluateJavascript("window.reklamSonuc && reklamSonuc(" + ok + ")", null));
    }

    private void reklamGoster() {
        if (reklam == null) { sonucGonder(false); reklamYukle(); return; }
        odulAlindi = false;
        reklam.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                reklam = null;
                sonucGonder(odulAlindi);
                reklamYukle();
            }
            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull com.google.android.gms.ads.AdError hata) {
                reklam = null;
                sonucGonder(false);
                reklamYukle();
            }
        });
        reklam.show(this, odul -> odulAlindi = true);
    }

    private class ReklamKopru {
        @JavascriptInterface
        public void goster() { runOnUiThread(MainActivity.this::reklamGoster); }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript("window.geriTusu ? geriTusu() : 'cikis'", value -> {
            if (value != null && value.contains("cikis")) finish();
        });
    }
}
