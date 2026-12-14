package com.example.agarzoom

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private val zoomMenuJs = """
        (function() {
            if (document.getElementById('apk-agar-zoom-menu')) return;

            let zoomLevel = 1.0;
            const minZoom = 0.25;
            const maxZoom = 2.5;
            const step = 0.05;

            const box = document.createElement('div');
            box.id = 'apk-agar-zoom-menu';
            box.style.cssText = `
                position: fixed;
                top: 12px;
                right: 12px;
                z-index: 2147483647;
                background: rgba(15, 18, 25, 0.92);
                color: #ffffff;
                padding: 10px 12px;
                border-radius: 12px;
                font-family: system-ui, sans-serif;
                font-size: 13px;
                border: 1px solid rgba(255, 255, 255, 0.16);
                box-shadow: 0 8px 20px rgba(0, 0, 0, 0.5);
                width: 176px;
                touch-action: manipulation;
                user-select: none;
            `;

            box.innerHTML = `
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:6px;">
                    <span style="font-weight:700;">Zoom</span>
                    <span id="apk-zoom-pct" style="color:#60a5fa; font-weight:700;">100%</span>
                </div>
                <input id="apk-zoom-slider" type="range" min="${'$'}{minZoom}" max="${'$'}{maxZoom}" step="${'$'}{step}" value="${'$'}{zoomLevel}"
                       style="width:100%; height:24px; accent-color:#3b82f6;">
                <div style="display:grid; grid-template-columns:1fr 1fr 1fr; gap:6px; margin-top:6px;">
                    <button id="apk-zoom-out" type="button"
                            style="padding:8px 0; border:none; border-radius:8px; background:#272c38; color:#fff; font-size:15px; font-weight:700;">-</button>
                    <button id="apk-zoom-reset" type="button"
                            style="padding:8px 0; border:none; border-radius:8px; background:#2563eb; color:#fff; font-size:12px; font-weight:700;">100%</button>
                    <button id="apk-zoom-in" type="button"
                            style="padding:8px 0; border:none; border-radius:8px; background:#272c38; color:#fff; font-size:15px; font-weight:700;">+</button>
                </div>
            `;

            document.body.appendChild(box);

            const slider = box.querySelector('#apk-zoom-slider');
            const pct = box.querySelector('#apk-zoom-pct');
            const outBtn = box.querySelector('#apk-zoom-out');
            const inBtn = box.querySelector('#apk-zoom-in');
            const resetBtn = box.querySelector('#apk-zoom-reset');

            function updateZoom(val) {
                zoomLevel = Math.min(maxZoom, Math.max(minZoom, Number(val)));
                slider.value = zoomLevel.toFixed(2);
                pct.textContent = Math.round(zoomLevel * 100) + '%';

                const canvas = document.querySelector('canvas');
                if (canvas) {
                    canvas.style.transformOrigin = 'center center';
                    canvas.style.transform = 'scale(' + zoomLevel + ')';
                } else {
                    document.documentElement.style.zoom = zoomLevel;
                }
            }

            slider.addEventListener('input', (e) => updateZoom(e.target.value));
            outBtn.addEventListener('click', () => updateZoom(zoomLevel - step * 2));
            inBtn.addEventListener('click', () => updateZoom(zoomLevel + step * 2));
            resetBtn.addEventListener('click', () => updateZoom(1.0));
        })();
    """.trimIndent()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT

            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    view?.evaluateJavascript(zoomMenuJs, null)
                }
            }

            loadUrl("https://agar.io")
        }

        setContentView(webView)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}
