package com.example.snake

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.PrintWriter
import java.io.StringWriter

class MainActivity : Activity() {

    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1) 全屏：全部容错，任何一步失败都不影响启动
        safeImmersive()

        try {
            web = WebView(this)
            web.setBackgroundColor(Color.parseColor("#1a1a2e"))

            val s = web.settings
            s.javaScriptEnabled = true
            s.domStorageEnabled = true
            s.allowFileAccess = true
            s.allowContentAccess = true
            s.setSupportZoom(false)
            s.builtInZoomControls = false
            s.displayZoomControls = false
            s.useWideViewPort = false
            s.loadWithOverviewMode = false
            s.cacheMode = WebSettings.LOAD_NO_CACHE

            web.isVerticalScrollBarEnabled = false
            web.isHorizontalScrollBarEnabled = false
            web.overScrollMode = View.OVER_SCROLL_NEVER
            web.isLongClickable = false
            web.setOnLongClickListener { true }
            web.webViewClient = WebViewClient()

            web.loadUrl("file:///android_asset/snake.html")
            setContentView(web)
        } catch (t: Throwable) {
            showCrash(t)
        }
    }

    private fun safeImmersive() {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    window.setDecorFitsSystemWindows(false)
                } catch (t: Throwable) {
                    Log.w("Snake", "setDecorFitsSystemWindows failed", t)
                }
                try {
                    val c = window.insetsController
                    if (c != null) {
                        c.hide(android.view.WindowInsets.Type.statusBars() or
                               android.view.WindowInsets.Type.navigationBars())
                        c.systemBarsBehavior =
                            android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    }
                } catch (t: Throwable) {
                    Log.w("Snake", "insetsController failed", t)
                }
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
            }
        } catch (t: Throwable) {
            Log.w("Snake", "immersive failed entirely", t)
        }
    }

    /** 崩溃兜底：把异常显示在屏幕上，方便定位 */
    private fun showCrash(t: Throwable) {
        try {
            val sw = StringWriter()
            t.printStackTrace(PrintWriter(sw))
            val text = "启动失败\n\n" + sw.toString()
            Log.e("Snake", text)

            val tv = android.widget.TextView(this)
            tv.text = text
            tv.setTextColor(Color.parseColor("#ff6b6b"))
            tv.setBackgroundColor(Color.parseColor("#1a1a2e"))
            tv.textSize = 10f
            tv.setPadding(24, 80, 24, 24)
            tv.isVerticalScrollBarEnabled = true
            val sc = android.widget.ScrollView(this)
            sc.addView(tv)
            setContentView(sc)
        } catch (ignored: Throwable) {
            // 连兜底都失败就没办法了
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) safeImmersive()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        try {
            if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
        } catch (t: Throwable) {
            super.onBackPressed()
        }
    }
}