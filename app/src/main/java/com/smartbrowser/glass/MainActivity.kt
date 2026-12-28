package com.smartbrowser.glass

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.smartbrowser.glass.ui.browser.FloatingLiquidGlassDock
import com.smartbrowser.glass.ui.browser.GlassIntelligenceSheetOverlay
import com.smartbrowser.glass.ui.browser.GlassMenuSheetOverlay
import com.smartbrowser.glass.ui.components.AmbientMeshBackdrop
import com.smartbrowser.glass.ui.home.FloatingGlassHeader
import com.smartbrowser.glass.ui.home.SmartHomeContent
import com.smartbrowser.glass.ui.theme.AmbientTint
import com.smartbrowser.glass.ui.theme.glassPaletteFor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartBrowserGlassApp(
                onSyncSystemBars = { isDark ->
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                        }
                    )
                }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SmartBrowserGlassApp(
    onSyncSystemBars: (Boolean) -> Unit
) {
    val context = LocalContext.current

    var isDark by remember { mutableStateOf(false) }
    var tintIndex by remember { mutableIntStateOf(0) }
    val tint = AmbientTint.entries[tintIndex]
    val palette = remember(isDark, tint) { glassPaletteFor(isDark, tint) }

    LaunchedEffect(isDark) { onSyncSystemBars(isDark) }

    var isOnHome by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var currentUrl by remember { mutableStateOf("") }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var loadingProgress by remember { mutableIntStateOf(0) }
    var blockedCount by remember { mutableIntStateOf(52) }

    var showMenuSheet by remember { mutableStateOf(false) }
    var showIntelSheet by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Dual HazeState:
    // 1. bgHazeState captures the vibrant ambient mesh wallpaper for Home glass cards
    // 2. contentHazeState captures the scrolling Home + WebView for Floating Header, Dock & Sheets
    val bgHazeState = remember { HazeState() }
    val contentHazeState = remember { HazeState() }

    fun navigateTo(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return
        val targetUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=" + URLEncoder.encode(trimmed, "UTF-8")
        }
        isOnHome = false
        currentUrl = targetUrl
        searchQuery = targetUrl
        webViewRef?.loadUrl(targetUrl)
    }

    BackHandler(enabled = !isOnHome || showMenuSheet || showIntelSheet) {
        when {
            showMenuSheet -> showMenuSheet = false
            showIntelSheet -> showIntelSheet = false
            webViewRef?.canGoBack() == true -> webViewRef?.goBack()
            else -> {
                isOnHome = true
                searchQuery = ""
                loadingProgress = 0
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Main Content + Ambient Backdrop (marked as contentHazeState source!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = contentHazeState)
        ) {
            // Sub-layer 1a: Ambient Mesh Backdrop (marked as bgHazeState source!)
            AmbientMeshBackdrop(
                palette = palette,
                modifier = Modifier.hazeSource(state = bgHazeState)
            )

            // Sub-layer 1b: Home Screen OR Live WebView
            if (isOnHome) {
                SmartHomeContent(
                    palette = palette,
                    bgHazeState = bgHazeState,
                    onOpenUrl = { navigateTo(it) },
                    onOpenIntelligence = { showIntelSheet = true },
                    onOpenMenu = { showMenuSheet = true }
                )
            }

            // Keep WebView mounted cleanly (hidden when on Home)
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val u = request?.url?.toString() ?: return false
                                if (u.startsWith("http://") || u.startsWith("https://")) {
                                    return false
                                }
                                return true
                            }
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                if (!url.isNullOrBlank()) {
                                    currentUrl = url
                                    searchQuery = url
                                }
                                blockedCount += 1
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                            }
                            override fun onPageFinished(view: WebView?, url: String?) {
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                                loadingProgress = 0
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadingProgress = if (newProgress >= 100) 0 else newProgress
                            }
                        }
                        webViewRef = this
                    }
                },
                update = { wv ->
                    wv.visibility = if (isOnHome) android.view.View.GONE else android.view.View.VISIBLE
                },
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = 128.dp)
            )
        }

        // Layer 2: Floating Top Liquid Glass Header (only on Home, blurs scrolling cards live!)
        if (isOnHome) {
            FloatingGlassHeader(
                palette = palette,
                hazeState = contentHazeState,
                blockedCount = blockedCount,
                onShieldClick = { showIntelSheet = true },
                onTintCycle = {
                    tintIndex = (tintIndex + 1) % AmbientTint.entries.size
                    Toast.makeText(context, "Tint: ${AmbientTint.entries[tintIndex].label}", Toast.LENGTH_SHORT).show()
                },
                onToggleDark = { isDark = !isDark },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        // Layer 3: Floating Bottom Liquid Glass Dock (blurs scrolling Home OR WebView live!)
        FloatingLiquidGlassDock(
            palette = palette,
            hazeState = contentHazeState,
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSubmitQuery = { navigateTo(it) },
            isOnHome = isOnHome,
            canGoBack = !isOnHome && canGoBack,
            canGoForward = !isOnHome && canGoForward,
            loadingProgress = loadingProgress,
            onBack = { webViewRef?.goBack() },
            onForward = { webViewRef?.goForward() },
            onShare = {
                val shareUrl = currentUrl.ifBlank { "https://www.google.com" }
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareUrl)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share link"))
            },
            onHome = {
                isOnHome = true
                searchQuery = ""
                loadingProgress = 0
            },
            onTabs = {
                Toast.makeText(context, "Active Tab: ${if (isOnHome) "Home" else currentUrl}", Toast.LENGTH_SHORT).show()
            },
            onMenu = { showMenuSheet = true },
            onReload = { webViewRef?.reload() },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Layer 4: Haze-Blurred Modal Sheets
        if (showMenuSheet) {
            GlassMenuSheetOverlay(
                palette = palette,
                hazeState = contentHazeState,
                onDismiss = { showMenuSheet = false },
                onNewPrivateTab = {
                    webViewRef?.clearCache(true)
                    isOnHome = true
                    searchQuery = ""
                    Toast.makeText(context, "Private session cleared", Toast.LENGTH_SHORT).show()
                },
                onOpenBookmarks = { navigateTo("https://en.m.wikipedia.org/") },
                onOpenDownloads = { Toast.makeText(context, "Downloads ready", Toast.LENGTH_SHORT).show() }
            )
        }

        if (showIntelSheet) {
            GlassIntelligenceSheetOverlay(
                palette = palette,
                hazeState = contentHazeState,
                blockedCount = blockedCount,
                onDismiss = { showIntelSheet = false },
                onAsk = { q -> navigateTo(q) }
            )
        }
    }
}
