package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.example.R
import com.example.ui.components.BryoBrandHeader
import kotlinx.coroutines.delay
import java.io.File

private const val BRYOCATAT_WEB_URL = "https://s.id/bryocatat"

private class WebViewHolder {
    var instance: WebView? = null
    var filePathCallback: ValueCallback<Array<Uri>>? = null
    var pendingCameraUri: Uri? = null
    var allowMultipleFiles: Boolean = false
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebPortalScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var isSlowLoading by remember { mutableStateOf(false) }
    var hasLoadError by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var currentUrl by remember { mutableStateOf(BRYOCATAT_WEB_URL) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    val webViewHolder = remember { WebViewHolder() }

    fun deliverFileResult(uris: Array<Uri>?) {
        webViewHolder.filePathCallback?.onReceiveValue(uris)
        webViewHolder.filePathCallback = null
        webViewHolder.pendingCameraUri = null
    }

    val singlePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        deliverFileResult(if (uri != null) arrayOf(uri) else null)
    }

    val multiPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        deliverFileResult(if (uris.isNotEmpty()) uris.toTypedArray() else null)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val captured = webViewHolder.pendingCameraUri
        deliverFileResult(if (success && captured != null) arrayOf(captured) else null)
    }

    val genericFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val parsed = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        deliverFileResult(parsed)
    }

    LaunchedEffect(isLoading) {
        if (isLoading) {
            isSlowLoading = false
            delay(8_000L)
            if (isLoading) {
                isSlowLoading = true
            }
        } else {
            isSlowLoading = false
        }
    }

    BackHandler(enabled = canGoBack) {
        webViewHolder.instance?.goBack()
    }

    Column(modifier = modifier.fillMaxSize()) {
        BryoBrandHeader(
            badgeIcon = Icons.Rounded.Public,
            badgeLabel = stringResource(R.string.tab_web),
            trailingActions = {
                if (canGoBack) {
                    IconButton(
                        onClick = { webViewHolder.instance?.goBack() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("web_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.web_back_cd),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                IconButton(
                    onClick = {
                        hasLoadError = false
                        isLoading = true
                        webViewHolder.instance?.reload()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("web_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.web_refresh_cd),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
                            )
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("web_open_external_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.web_open_browser_cd),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )

        if (isLoading && loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                factory = { viewContext ->
                    WebView(viewContext).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        isFocusable = true
                        isFocusableInTouchMode = true
                        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
                        isNestedScrollingEnabled = true
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            setSupportZoom(true)
                            builtInZoomControls = true
                            displayZoomControls = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            allowFileAccess = true
                            allowContentAccess = true
                        }
                        CookieManager.getInstance().setAcceptCookie(true)
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                                isLoading = newProgress < 100
                            }

                            override fun onShowFileChooser(
                                webView: WebView?,
                                filePathCallback: ValueCallback<Array<Uri>>?,
                                fileChooserParams: FileChooserParams?,
                            ): Boolean {
                                webViewHolder.filePathCallback?.onReceiveValue(null)
                                webViewHolder.filePathCallback = filePathCallback
                                webViewHolder.allowMultipleFiles =
                                    fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE

                                val acceptTypes = fileChooserParams?.acceptTypes
                                    ?.filter { it.isNotBlank() }
                                    .orEmpty()
                                val wantsImages = acceptTypes.isEmpty() || acceptTypes.any { type ->
                                    type.startsWith("image/") || type == "*/*" ||
                                        type.contains("jpg", ignoreCase = true) ||
                                        type.contains("jpeg", ignoreCase = true) ||
                                        type.contains("png", ignoreCase = true) ||
                                        type.contains("webp", ignoreCase = true)
                                }

                                if (wantsImages) {
                                    showPhotoSourceDialog = true
                                } else {
                                    val intent = fileChooserParams?.createIntent()
                                    if (intent != null) {
                                        runCatching {
                                            genericFileLauncher.launch(intent)
                                        }.onFailure {
                                            deliverFileResult(null)
                                        }
                                    } else {
                                        deliverFileResult(null)
                                    }
                                }
                                return true
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                hasLoadError = false
                                isLoading = true
                                if (!url.isNullOrBlank()) {
                                    currentUrl = url
                                }
                                canGoBack = view?.canGoBack() == true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                if (!url.isNullOrBlank()) {
                                    currentUrl = url
                                }
                                canGoBack = view?.canGoBack() == true
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?,
                            ) {
                                if (request?.isForMainFrame == true) {
                                    hasLoadError = true
                                    isLoading = false
                                }
                            }

                            override fun onReceivedHttpError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                errorResponse: WebResourceResponse?,
                            ) {
                                if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 400) {
                                    hasLoadError = true
                                    isLoading = false
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean {
                                val targetUri = request?.url ?: return false
                                val scheme = targetUri.scheme?.lowercase()
                                if (scheme == "http" || scheme == "https") {
                                    return false
                                }
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, targetUri))
                                }
                                return true
                            }
                        }
                        webViewHolder.instance = this
                        loadUrl(BRYOCATAT_WEB_URL)
                    }
                },
                onRelease = { view ->
                    deliverFileResult(null)
                    webViewHolder.instance = null
                    view.stopLoading()
                    view.destroy()
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (isLoading && loadProgress < 35 && !hasLoadError) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "Memuat portal bryocatat…",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (isSlowLoading) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(BRYOCATAT_WEB_URL))
                                        )
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(stringResource(R.string.web_open_in_browser))
                            }
                        }
                    }
                }
            }

            if (hasLoadError) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.web_load_error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    hasLoadError = false
                                    isLoading = true
                                    webViewHolder.instance?.loadUrl(BRYOCATAT_WEB_URL)
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.retry_action))
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(BRYOCATAT_WEB_URL))
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(stringResource(R.string.web_open_in_browser))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = {
                showPhotoSourceDialog = false
                deliverFileResult(null)
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.web_upload_chooser_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showPhotoSourceDialog = false
                            if (webViewHolder.allowMultipleFiles) {
                                multiPhotoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } else {
                                singlePhotoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.web_upload_from_gallery))
                    }

                    OutlinedButton(
                        onClick = {
                            showPhotoSourceDialog = false
                            val photoUri = createTempCameraUri(context)
                            if (photoUri != null) {
                                webViewHolder.pendingCameraUri = photoUri
                                runCatching {
                                    cameraLauncher.launch(photoUri)
                                }.onFailure {
                                    deliverFileResult(null)
                                }
                            } else {
                                deliverFileResult(null)
                            }
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.web_upload_from_camera))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = {
                        showPhotoSourceDialog = false
                        deliverFileResult(null)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text("Batal")
                }
            },
        )
    }
}

private fun createTempCameraUri(context: Context): Uri? = runCatching {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    val photoFile = File.createTempFile("bryo_${System.currentTimeMillis()}_", ".jpg", dir)
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
}.getOrNull()
