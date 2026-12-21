package com.nexora.browser.ui.screens.browser

import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.nexora.browser.ui.theme.NexoraTheme
import java.net.URI

@Composable
fun BrowserScreen(
    url: String,
    onBack: () -> Unit = {}
) {
    val extras = NexoraTheme.extras
    val colorScheme = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf(url) }
    var isLoading by remember { mutableStateOf(true) }
    var loadProgress by remember { mutableFloatStateOf(0f) }
    var searchText by remember { mutableStateOf(url) }

    val omniboxInteraction = remember { MutableInteractionSource() }
    val isOmniboxFocused by omniboxInteraction.collectIsFocusedAsState()
    val latestIsOmniboxFocused by rememberUpdatedState(isOmniboxFocused)

    LaunchedEffect(isOmniboxFocused, currentUrl) {
        if (!isOmniboxFocused) {
            searchText = currentUrl
        }
    }

    val isSecure = remember(currentUrl) {
        currentUrl.startsWith("https://", ignoreCase = true)
    }
    val displayHost = remember(currentUrl) {
        extractDisplayHost(currentUrl)
    }

    val omniboxBorderColor by animateColorAsState(
        targetValue = if (isOmniboxFocused) colorScheme.primary.copy(alpha = 0.85f) else extras.border,
        animationSpec = tween(160),
        label = "browserOmniboxBorder"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = loadProgress.coerceIn(0f, 1f),
        animationSpec = tween(180),
        label = "browserLoadProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extras.chromeBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Browser Chrome Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = extras.chromeBackground
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Back Button
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Back",
                                onClick = {
                                    if (webViewInstance?.canGoBack() == true) {
                                        webViewInstance?.goBack()
                                    } else {
                                        onBack()
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = extras.textPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Sleek Omnibox Pill
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = extras.tileBackground,
                        border = BorderStroke(if (isOmniboxFocused) 1.5.dp else 1.dp, omniboxBorderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSecure) Icons.Rounded.Lock else Icons.Rounded.Public,
                                contentDescription = if (isSecure) "Secure connection" else "Website",
                                tint = if (isSecure) extras.secureTint else extras.textTertiary,
                                modifier = Modifier.size(15.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (!isOmniboxFocused && searchText.isNotEmpty()) {
                                    Text(
                                        text = displayHost,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extras.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                BasicTextField(
                                    value = searchText,
                                    onValueChange = { searchText = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isOmniboxFocused) {
                                            extras.textPrimary
                                        } else {
                                            extras.textPrimary.copy(alpha = 0f)
                                        }
                                    ),
                                    cursorBrush = SolidColor(colorScheme.primary),
                                    interactionSource = omniboxInteraction,
                                    keyboardOptions = KeyboardOptions(
                                        imeAction = ImeAction.Go,
                                        keyboardType = KeyboardType.Uri
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onGo = {
                                            if (searchText.isNotBlank()) {
                                                currentUrl = searchText
                                                webViewInstance?.loadUrl(searchText)
                                                focusManager.clearFocus()
                                            }
                                        }
                                    )
                                )
                            }

                            AnimatedVisibility(
                                visible = isOmniboxFocused && searchText.isNotEmpty(),
                                enter = fadeIn(tween(120)),
                                exit = fadeOut(tween(100))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            role = Role.Button,
                                            onClickLabel = "Clear",
                                            onClick = { searchText = "" }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = extras.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Refresh / Stop Button
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = if (isLoading) "Stop loading" else "Refresh",
                                onClick = {
                                    if (isLoading) {
                                        webViewInstance?.stopLoading()
                                        isLoading = false
                                    } else {
                                        webViewInstance?.reload()
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                            contentDescription = if (isLoading) "Stop" else "Refresh",
                            tint = extras.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Subtle Bottom Hairline + Animated Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                ) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = extras.borderSubtle,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isLoading && animatedProgress < 1f,
                        enter = fadeIn(tween(100)),
                        exit = fadeOut(tween(240))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceAtLeast(0.08f))
                                .fillMaxHeight()
                                .background(colorScheme.primary)
                        )
                    }
                }
            }
        }

        // WebView Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colorScheme.background)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                super.onProgressChanged(view, newProgress)
                                loadProgress = newProgress / 100f
                                if (newProgress >= 100) {
                                    isLoading = false
                                }
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                url?.let {
                                    currentUrl = it
                                    if (!latestIsOmniboxFocused) {
                                        searchText = it
                                    }
                                }
                                isLoading = false
                                loadProgress = 1f
                            }

                            override fun onPageStarted(
                                view: WebView?,
                                url: String?,
                                favicon: Bitmap?
                            ) {
                                super.onPageStarted(view, url, favicon)
                                isLoading = true
                                url?.let {
                                    currentUrl = it
                                    if (!latestIsOmniboxFocused) {
                                        searchText = it
                                    }
                                }
                            }
                        }
                        loadUrl(url)
                        webViewInstance = this
                    }
                }
            )
        }
    }
}

private fun extractDisplayHost(rawUrl: String): String {
    return try {
        val host = URI(rawUrl).host
        if (!host.isNullOrBlank()) host.removePrefix("www.") else rawUrl
    } catch (_: Exception) {
        rawUrl.removePrefix("https://").removePrefix("http://").removePrefix("www.")
    }
}
