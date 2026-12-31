package org.moreshows.tv

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.Intent
import android.net.Uri

class MainActivity : Activity() {
    private val site = "https://moreshows.org/"
    private lateinit var root: LinearLayout
    private lateinit var content: FrameLayout
    private lateinit var web: WebView
    private var webReady = false

    private val bg = Color.rgb(9, 13, 24)
    private val panel = Color.rgb(18, 25, 42)
    private val accent = Color.rgb(240, 68, 56)
    private val muted = Color.rgb(155, 166, 189)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        showHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun button(label: String, filled: Boolean = false, action: () -> Unit): TextView =
        text(label, 15f, if (filled) Color.WHITE else Color.rgb(225, 231, 242), true).apply {
            gravity = android.view.Gravity.CENTER
            setPadding(dp(18), dp(14), dp(18), dp(14))
            background = rounded(if (filled) accent else panel, 14)
            isClickable = true; isFocusable = true; setOnClickListener { action() }
        }

    private fun page(title: String): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(14))
        }
        val brand = text("▶  MORESHOWS", 19f, Color.WHITE, true)
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(text("TV", 12f, accent, true))
        root.addView(header)
        val heading = text(title, 25f, Color.WHITE, true).apply { setPadding(dp(20), dp(8), dp(20), dp(12)) }
        root.addView(heading)
        content = FrameLayout(this)
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8), dp(8), dp(8), dp(10))
            setBackgroundColor(Color.rgb(13, 19, 32))
        }
        listOf("Главная", "Каталог", "Эфир", "Профиль").forEachIndexed { index, label ->
            val item = text(label, 12f, if ((title == "Moreshows TV" && index == 0) || (title == "Каталог" && index == 1) || (title == "Эфир" && index == 2) || (title == "Профиль" && index == 3)) accent else muted, true)
            item.gravity = android.view.Gravity.CENTER
            item.setPadding(0, dp(9), 0, dp(9))
            item.setOnClickListener { when(index) { 0 -> showHome(); 1 -> openSite("https://moreshows.org/"); 2 -> openSite("https://moreshows.org/"); 3 -> openSite("https://moreshows.org/") } }
            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)
        return root
    }

    private fun showHome() {
        page("Moreshows TV")
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(4), dp(20), dp(24)) }
        body.addView(text("Ваши шоу. Ваш вечер.", 28f, Color.WHITE, true))
        body.addView(text("Любимые шоу всегда рядом.", 17f, muted).apply { setPadding(0, dp(8), 0, dp(18)) })
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(18), dp(18), dp(18)); background = rounded(panel, 22)
        }
        hero.addView(text("TLC  •  ID XTRA  •  HGTV", 13f, accent, true))
        hero.addView(text("Реальные истории, расследования и дома мечты — на русском.", 18f, Color.WHITE, true).apply { setPadding(0, dp(12), 0, dp(16)) })
        hero.addView(button("Смотреть демо", true) { openSite(site) })
        hero.addView(button("Войти") { openSite("https://moreshows.org/login") }.apply { setPadding(0, dp(15), 0, dp(4)) })\n        hero.addView(button("Создать аккаунт") { openSite("https://moreshows.org/register") })
        body.addView(hero)
        body.addView(text("Смотрите любимые каналы", 20f, Color.WHITE, true).apply { setPadding(0, dp(24), 0, dp(12)) })
        listOf(
            Triple("TLC", "Истории людей, отношения и реалити-шоу", "https://moreshows.org/"),
            Triple("ID XTRA", "Расследования и реальные преступления", "https://moreshows.org/"),
            Triple("HGTV", "Дизайн, ремонт и дома мечты", "https://moreshows.org/")
        ).forEach { (name, desc, url) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(15), dp(16), dp(15)); background = rounded(panel, 16)
            }
            card.addView(text(name, 19f, Color.WHITE, true))
            card.addView(text(desc, 13f, muted).apply { setPadding(0, dp(5), 0, dp(12)) })
            card.addView(button("Открыть канал") { openSite(url) })
            val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(10)
            body.addView(card, lp)
        }
        body.addView(text("Каталог, телепрограмма и профиль доступны после входа. Для части контента нужна подписка.", 12f, muted).apply { setPadding(0, dp(10), 0, dp(8)) })
        scroll.addView(body)
        content.addView(scroll)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun openSite(url: String) {
        if (!webReady) {
            web = WebView(this)
            web.settings.javaScriptEnabled = true
            web.settings.domStorageEnabled = true
            web.settings.mediaPlaybackRequiresUserGesture = false
            web.settings.allowFileAccess = false
            web.settings.javaScriptCanOpenWindowsAutomatically = true
            web.settings.setSupportMultipleWindows(true)
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
            web.webChromeClient = WebChromeClient()
            web.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val target = request?.url ?: return false
                    return if ((target.host == "moreshows.org" || target.host?.endsWith(".moreshows.org") == true)) false else {
                        startActivity(Intent(Intent.ACTION_VIEW, target)); true
                    }
                }
            }
            webReady = true
        }
        content.removeAllViews()
        content.addView(web, FrameLayout.LayoutParams(-1, -1))
        web.loadUrl(url)
    }

    override fun onBackPressed() {
        if (webReady && web.parent != null && web.canGoBack()) web.goBack() else showHome()
    }
}
