package com.nexora.browser.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexora.browser.data.Website
import com.nexora.browser.ui.components.SearchBar
import com.nexora.browser.ui.components.ShortcutItem
import com.nexora.browser.ui.theme.NexoraTheme

@Composable
fun HomeScreen(
    onOpenWebsite: (String) -> Unit
) {
    val extras = NexoraTheme.extras
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    var searchQuery by remember { mutableStateOf("") }

    val websites = remember {
        listOf(
            Website("Google", "https://www.google.com"),
            Website("YouTube", "https://www.youtube.com"),
            Website("GitHub", "https://github.com"),
            Website("Reddit", "https://www.reddit.com"),
            Website("Wikipedia", "https://www.wikipedia.org")
        )
    }

    val glowColor = extras.ambientGlow.copy(alpha = if (extras.isDark) 0.42f else 0.72f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.08f),
                        radius = size.width * 0.95f
                    )
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Minimal Browser Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        colorScheme.primary,
                                        colorScheme.primary.copy(alpha = 0.75f)
                                    )
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "Nexora Logo",
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "NEXORA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = extras.textPrimary,
                        letterSpacing = 2.2.sp
                    )
                }

                Surface(
                    onClick = { /* bookmarks */ },
                    shape = CircleShape,
                    color = extras.cardBackground.copy(alpha = if (extras.isDark) 0.75f else 0.9f),
                    border = BorderStroke(1.dp, extras.borderSubtle),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmarks",
                            tint = extras.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(56.dp))

            // Hero Greeting
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome to Nexora",
                    style = MaterialTheme.typography.displaySmall,
                    color = extras.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "What would you like to explore today?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = extras.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Centerpiece Omnibox
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = { query ->
                    if (query.isNotBlank()) {
                        onOpenWebsite(query)
                    }
                }
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Quick Access Section
            Text(
                text = "QUICK ACCESS",
                style = MaterialTheme.typography.labelSmall,
                color = extras.textTertiary,
                modifier = Modifier.padding(start = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = extras.cardBackground.copy(alpha = if (extras.isDark) 0.7f else 0.95f),
                border = BorderStroke(1.dp, extras.borderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    websites.forEach { website ->
                        ShortcutItem(
                            websiteName = website.name,
                            onClick = { onOpenWebsite(website.url) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Recent Activity Section
            Text(
                text = "RECENT ACTIVITY",
                style = MaterialTheme.typography.labelSmall,
                color = extras.textTertiary,
                modifier = Modifier.padding(start = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = extras.cardBackground.copy(alpha = if (extras.isDark) 0.7f else 0.95f),
                border = BorderStroke(1.dp, extras.borderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extras.tileBackground,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = extras.textTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "No recent browsing history",
                            color = extras.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Your visited pages will appear here",
                            color = extras.textTertiary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
