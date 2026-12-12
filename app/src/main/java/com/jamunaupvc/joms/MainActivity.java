package com.jamunaupvc.joms;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.print.PrintManager;
import android.print.PrintAttributes;
import android.content.Context;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        webView.setWebViewClient(new WebViewClient());

        webView.addJavascriptInterface(
            new AndroidPrintBridge(this, webView),
            "AndroidPrint"
        );

        webView.loadUrl("file:///android_asset/index.html");
    }

    public class AndroidPrintBridge {

        private final Activity activity;
        private final WebView printWebView;

        AndroidPrintBridge(Activity activity, WebView webView) {
            this.activity = activity;
            this.printWebView = webView;
        }

        @JavascriptInterface
        public void print(String title) {
            activity.runOnUiThread(() -> {
                try {
                    PrintManager printManager =
                        (PrintManager) activity.getSystemService(
                            Context.PRINT_SERVICE
                        );

                    String jobName = (title == null || title.trim().isEmpty())
                        ? "JOMS-Print"
                        : title;

                    PrintAttributes attributes =
                        new PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .build();

                    printManager.print(
                        jobName,
                        printWebView.createPrintDocumentAdapter(jobName),
                        attributes
                    );

                } catch (Exception e) {
                    e.printStackTrace();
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
