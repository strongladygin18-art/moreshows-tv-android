package org.moreshows.tv

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CookieManager.getInstance().setAcceptCookie(true)

        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFocusable = true
            isFocusableInTouchMode = true
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(true)
            settings.builtInZoomControls = false
            settings.displayZoomControls = false
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean = false

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    enableTvFocus()
                }
            }
            webChromeClient = WebChromeClient()
            loadUrl("https://moreshows.org/")
        }
        setContentView(webView)
        webView.requestFocus()
    }

    // WebView handles DPAD navigation and Enter/OK natively. Keep focus in the page.
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (::webView.isInitialized && event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    toggleVideoPlayback()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    runVideoCommand("play")
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    runVideoCommand("pause")
                    return true
                }
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    if (!webView.hasFocus()) webView.requestFocus()
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun toggleVideoPlayback() {
        webView.evaluateJavascript(
            "(function(){var v=document.querySelector('video');if(!v)return;" +
                "if(v.paused){v.play();}else{v.pause();}})();",
            null
        )
    }

    private fun runVideoCommand(command: String) {
        webView.evaluateJavascript(
            "(function(){var v=document.querySelector('video');if(v)v.$command();})();",
            null
        )
    }

    private fun enableTvFocus() {
        webView.evaluateJavascript(
            """
            (function() {
              if (document.getElementById('moreshows-tv-focus-style')) return;
              var style = document.createElement('style');
              style.id = 'moreshows-tv-focus-style';
              style.textContent =
                ' :focus { outline: 3px solid #ffcc33 !important; outline-offset: 3px !important; }' +
                ' button,a,input,select,textarea,[role="button"],video { scroll-margin: 80px; }';
              document.head.appendChild(style);

              function prepareControls(root) {
                var selector = 'a,button,input,select,textarea,[role="button"],video';
                if (root.matches && root.matches(selector) &&
                    !root.hasAttribute('tabindex')) root.setAttribute('tabindex', '0');
                if (root.querySelectorAll) {
                  root.querySelectorAll(selector).forEach(function(el) {
                    if (!el.hasAttribute('tabindex')) el.setAttribute('tabindex', '0');
                  });
                }
              }
              prepareControls(document);
              new MutationObserver(function(records) {
                records.forEach(function(record) {
                  record.addedNodes.forEach(function(node) {
                    if (node.nodeType === 1) prepareControls(node);
                  });
                });
              }).observe(document.documentElement, {childList:true,subtree:true});
            })();
            """.trimIndent(),
            null
        )
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}
