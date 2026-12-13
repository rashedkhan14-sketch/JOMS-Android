
package com.jamunaupvc.joms;

import android.app.Activity;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.ConsoleMessage;
import android.widget.Toast;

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
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);

        webView.setWebViewClient(new WebViewClient());

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage message) {
                if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                    Toast.makeText(
                        MainActivity.this,
                        "JS Error: " + message.message(),
                        Toast.LENGTH_LONG
                    ).show();
                }
                return true;
            }
        });

        webView.addJavascriptInterface(new Object() {

            @JavascriptInterface
            public void printPage(String title) {
                runOnUiThread(() -> createPrintJob(title));
            }

        }, "Android");

        webView.loadUrl("file:///android_asset/index.html");
    }

    private void createPrintJob(String title) {

        PrintManager printManager =
            (PrintManager) getSystemService(PRINT_SERVICE);

        if (printManager == null) {
            Toast.makeText(this,
                "Print service unavailable",
                Toast.LENGTH_LONG).show();
            return;
        }

        String jobName =
            (title == null || title.trim().isEmpty())
            ? "JOMS Document" : title;

        android.print.PrintDocumentAdapter adapter =
            webView.createPrintDocumentAdapter(jobName);

        PrintAttributes attributes =
            new PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .setResolution(new PrintAttributes.Resolution(
                    "joms", "JOMS Resolution", 300, 300))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build();

        printManager.print(jobName, adapter, attributes);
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
