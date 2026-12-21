package com.nexora.browser.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexora.browser.ui.theme.AccentGitHubDark
import com.nexora.browser.ui.theme.AccentGitHubLight
import com.nexora.browser.ui.theme.AccentGoogle
import com.nexora.browser.ui.theme.AccentReddit
import com.nexora.browser.ui.theme.AccentWikipediaDark
import com.nexora.browser.ui.theme.AccentWikipediaLight
import com.nexora.browser.ui.theme.AccentYouTube
import com.nexora.browser.ui.theme.NexoraTheme

@Composable
fun ShortcutItem(
    websiteName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = NexoraTheme.extras
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "shortcutScale"
    )

    val accentColor = remember(websiteName, extras.isDark) {
        siteAccentColor(websiteName, extras.isDark)
    }
    val tileSurface = accentColor.copy(alpha = if (extras.isDark) 0.13f else 0.10f)
    val tileBorder = accentColor.copy(alpha = if (extras.isDark) 0.22f else 0.18f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp)
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(18.dp),
            color = tileSurface,
            border = BorderStroke(1.dp, tileBorder)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = websiteName.firstOrNull()?.uppercase() ?: "?",
                    color = accentColor,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = websiteName,
            color = extras.textSecondary,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

internal fun siteAccentColor(name: String, isDark: Boolean): Color {
    return when (name.lowercase()) {
        "google" -> AccentGoogle
        "youtube" -> AccentYouTube
        "github" -> if (isDark) AccentGitHubDark else AccentGitHubLight
        "reddit" -> AccentReddit
        "wikipedia" -> if (isDark) AccentWikipediaDark else AccentWikipediaLight
        else -> if (isDark) Color(0xFF5B95FF) else Color(0xFF2563EB)
    }
}
