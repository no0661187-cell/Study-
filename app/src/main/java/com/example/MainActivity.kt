package com.example

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewAssetLoader
import com.example.bridge.ConnectXBridge
import com.example.bridge.NativeBridgeHost
import com.example.data.local.AppDatabase
import com.example.data.local.NearbyHistoryEntity
import com.example.nearby.NearbyConnectionsManager
import com.example.network.NetworkMonitor
import com.example.permissions.PermissionGroup
import com.example.permissions.PermissionHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity(), NativeBridgeHost {

    private var webView: WebView? = null
    private var bridge: ConnectXBridge? = null
    private lateinit var networkMonitor: NetworkMonitor
    private lateinit var database: AppDatabase
    private lateinit var nearbyManager: NearbyConnectionsManager

    private var pendingPermissionGroup: PermissionGroup? = null
    private var rationaleGroup by mutableStateOf<PermissionGroup?>(null)
    private var canGoBackInWebView by mutableStateOf(false)
    private var isLightTheme by mutableStateOf(false)

    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var photoPickerLauncher: ActivityResultLauncher<PickVisualMediaRequest>
    private lateinit var documentPickerLauncher: ActivityResultLauncher<Array<String>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedTheme = getSharedPreferences("connectx_prefs", MODE_PRIVATE).getString("ui_theme", "dark")
        isLightTheme = savedTheme == "light"
        applySystemBars(isLightTheme)

        database = AppDatabase.getInstance(applicationContext)

        networkMonitor = NetworkMonitor(this) { status ->
            bridge?.emitEvent("networkChanged", status.toJson())
        }

        nearbyManager = NearbyConnectionsManager(applicationContext) { eventName, payload ->
            if (eventName == "nearbyConnectionEstablished") {
                val endpointId = payload.optString("endpointId")
                val endpointName = payload.optString("endpointName")
                if (endpointId.isNotEmpty()) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        database.nearbyHistoryDao().upsertHistory(
                            NearbyHistoryEntity(
                                endpointId = endpointId,
                                endpointName = endpointName,
                                status = "connected",
                                lastConnectedAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
            bridge?.emitEvent(eventName, payload)
        }

        registerActivityLaunchers()

        setContent {
            ConnectXShellTheme(isLightTheme = isLightTheme) {
                ConnectXRootScreen(
                    isLightTheme = isLightTheme,
                    rationaleGroup = rationaleGroup,
                    canGoBack = canGoBackInWebView,
                    onDismissRationale = { rationaleGroup = null },
                    onOpenSettings = {
                        rationaleGroup = null
                        openAppSettings()
                    },
                    onNavigateBack = {
                        webView?.takeIf { it.canGoBack() }?.goBack()
                    },
                    onWebViewCreated = { createdWebView ->
                        attachWebView(createdWebView)
                    }
                )
            }
        }
    }

    private fun applySystemBars(light: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = if (light) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            else SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = if (light) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            else SystemBarStyle.dark(Color.TRANSPARENT)
        )
    }

    override fun onStart() {
        super.onStart()
        networkMonitor.start()
    }

    override fun onStop() {
        super.onStop()
        networkMonitor.stop()
    }

    override fun onResume() {
        super.onResume()
        webView?.onResume()
        bridge?.emitEvent("permissionsUpdated", PermissionHelper.getPermissionStatusJson(this))
    }

    override fun onPause() {
        webView?.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        nearbyManager.stopAll()
        webView?.apply {
            removeJavascriptInterface(ConnectXBridge.JS_INTERFACE_NAME)
            destroy()
        }
        webView = null
        bridge = null
        super.onDestroy()
    }

    private fun registerActivityLaunchers() {
        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            val group = pendingPermissionGroup
            pendingPermissionGroup = null
            val granted = results.values.all { it }
            if (!granted && group != null) {
                rationaleGroup = group
            }
            bridge?.emitEvent(
                "permissionsUpdated",
                PermissionHelper.getPermissionStatusJson(this).apply {
                    put("lastGroup", group?.name ?: "")
                    put("granted", granted)
                }
            )
        }

        photoPickerLauncher = registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                emitSelectedFile("mediaSelected", uri)
            }
        }

        documentPickerLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                runCatching {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                emitSelectedFile("documentSelected", uri)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun attachWebView(view: WebView) {
        if (webView === view) return
        webView = view

        view.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        view.overScrollMode = View.OVER_SCROLL_NEVER
        view.isVerticalScrollBarEnabled = true

        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        view.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            mediaPlaybackRequiresUserGesture = false
            builtInZoomControls = false
            displayZoomControls = false
        }

        view.setBackgroundColor(Color.parseColor(if (isLightTheme) "#F3F7FB" else "#090D16"))

        val createdBridge = ConnectXBridge(
            context = applicationContext,
            webView = view,
            networkMonitor = networkMonitor,
            database = database,
            nearbyManager = nearbyManager,
            host = this
        )
        bridge = createdBridge
        view.addJavascriptInterface(createdBridge, ConnectXBridge.JS_INTERFACE_NAME)

        view.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                Log.d(
                    "ConnectXWebView",
                    "[${consoleMessage.messageLevel()}] ${consoleMessage.message()} (${consoleMessage.sourceId()}:${consoleMessage.lineNumber()})"
                )
                return true
            }
        }

        view.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                return assetLoader.shouldInterceptRequest(request.url)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val uri = request.url
                return !(uri.scheme == "https" && uri.host == APP_ASSETS_HOST)
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                canGoBackInWebView = view.canGoBack()
                createdBridge.emitEvent("nativeReady", networkMonitor.currentStatus().toJson())
            }
        }

        view.loadUrl(ENTRY_URL)
    }

    override fun requestPermissionGroup(group: PermissionGroup) {
        val required = PermissionHelper.getPermissionsForGroup(group)
        if (required.isEmpty() || PermissionHelper.isGroupGranted(this, group)) {
            bridge?.emitEvent(
                "permissionsUpdated",
                PermissionHelper.getPermissionStatusJson(this).apply {
                    put("lastGroup", group.name)
                    put("granted", true)
                }
            )
            return
        }
        pendingPermissionGroup = group
        permissionLauncher.launch(required.toTypedArray())
    }

    override fun launchPhotoPicker(mediaType: String) {
        val visualType = when (mediaType) {
            "image" -> ActivityResultContracts.PickVisualMedia.ImageOnly
            "video" -> ActivityResultContracts.PickVisualMedia.VideoOnly
            else -> ActivityResultContracts.PickVisualMedia.ImageAndVideo
        }
        photoPickerLauncher.launch(PickVisualMediaRequest(visualType))
    }

    override fun launchDocumentPicker() {
        documentPickerLauncher.launch(arrayOf("*/*"))
    }

    override fun onLanguageUpdated(languageCode: String) = Unit

    override fun onThemeUpdated(theme: String) {
        val light = theme == "light"
        isLightTheme = light
        applySystemBars(light)
        webView?.setBackgroundColor(Color.parseColor(if (light) "#F3F7FB" else "#090D16"))
    }

    private fun emitSelectedFile(eventName: String, uri: Uri) {
        val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
        val displayName = resolveDisplayName(uri)
        val payload = JSONObject().apply {
            put("name", displayName)
            put("mimeType", mimeType)
            put("uri", uri.toString())
        }
        bridge?.emitEvent(eventName, payload)
    }

    private fun resolveDisplayName(uri: Uri): String {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    return cursor.getString(index) ?: "attachment"
                }
            }
        }
        return uri.lastPathSegment ?: "attachment"
    }

    private fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
        startActivity(intent)
    }

    companion object {
        private const val APP_ASSETS_HOST = "appassets.androidplatform.net"
        private const val ENTRY_URL = "https://$APP_ASSETS_HOST/assets/index.html"
    }
}

private val ConnectXDarkScheme = darkColorScheme(
    primary = ComposeColor(0xFF00FF9D),
    secondary = ComposeColor(0xFF00B8FF),
    background = ComposeColor(0xFF090D16),
    surface = ComposeColor(0xFF111827),
    onPrimary = ComposeColor(0xFF04130C),
    onBackground = ComposeColor(0xFFF3F4F6),
    onSurface = ComposeColor(0xFFF3F4F6)
)

private val ConnectXLightScheme = lightColorScheme(
    primary = ComposeColor(0xFF00B36B),
    secondary = ComposeColor(0xFF0284C7),
    background = ComposeColor(0xFFF3F7FB),
    surface = ComposeColor(0xFFFFFFFF),
    onPrimary = ComposeColor.White,
    onBackground = ComposeColor(0xFF0F172A),
    onSurface = ComposeColor(0xFF0F172A)
)

@Composable
private fun ConnectXShellTheme(isLightTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isLightTheme) ConnectXLightScheme else ConnectXDarkScheme,
        content = content
    )
}

@Composable
private fun ConnectXRootScreen(
    isLightTheme: Boolean,
    rationaleGroup: PermissionGroup?,
    canGoBack: Boolean,
    onDismissRationale: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateBack: () -> Unit,
    onWebViewCreated: (WebView) -> Unit
) {
    BackHandler(enabled = canGoBack) {
        onNavigateBack()
    }

    val bgColor = if (isLightTheme) ComposeColor(0xFFF3F7FB) else ComposeColor(0xFF090D16)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = bgColor,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("connectx_webview"),
                factory = { context ->
                    WebView(context).also(onWebViewCreated)
                }
            )
        }
    }

    if (rationaleGroup != null) {
        AlertDialog(
            onDismissRequest = onDismissRationale,
            containerColor = if (isLightTheme) ComposeColor.White else ComposeColor(0xFF111827),
            titleContentColor = if (isLightTheme) ComposeColor(0xFF0F172A) else ComposeColor(0xFFF3F4F6),
            textContentColor = if (isLightTheme) ComposeColor(0xFF475569) else ComposeColor(0xFFD1D5DB),
            title = {
                Text(text = stringResource(R.string.permission_rationale_title))
            },
            text = {
                Text(text = stringResource(PermissionHelper.getRationaleMessageRes(rationaleGroup)))
            },
            confirmButton = {
                TextButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("permission_open_settings_button"),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ComposeColor(0xFF00C896)
                    )
                ) {
                    Text(text = stringResource(R.string.action_open_settings))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissRationale,
                    modifier = Modifier.testTag("permission_dismiss_button"),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ComposeColor(0xFF00B8FF)
                    )
                ) {
                    Text(text = stringResource(R.string.action_dismiss))
                }
            }
        )
    }
}
