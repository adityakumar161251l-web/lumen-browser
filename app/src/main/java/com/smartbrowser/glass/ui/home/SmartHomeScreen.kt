package com.smartbrowser.glass.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartbrowser.glass.ui.components.IndianFlagCircle
import com.smartbrowser.glass.ui.components.QuickPageSquircleIcon
import com.smartbrowser.glass.ui.components.liquidGlass
import com.smartbrowser.glass.ui.theme.GlassPalette
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class QuickSite(val key: String, val name: String, val url: String)

private val defaultQuickSites = listOf(
    QuickSite("wikipedia", "Wikipedia", "https://en.m.wikipedia.org/"),
    QuickSite("amazon", "Amazon", "https://www.amazon.in/"),
    QuickSite("instagram", "Instagram", "https://www.instagram.com/"),
    QuickSite("x", "X", "https://x.com/"),
    QuickSite("github", "GitHub", "https://github.com/")
)

@Composable
fun FloatingGlassHeader(
    palette: GlassPalette,
    hazeState: HazeState,
    blockedCount: Int,
    onShieldClick: () -> Unit,
    onTintCycle: () -> Unit,
    onToggleDark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            h < 12 -> "Good Morning"
            h < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Brand Capsule
        Row(
            modifier = Modifier
                .height(44.dp)
                .liquidGlass(hazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                .padding(start = 6.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IndianFlagCircle(32.dp)
            Spacer(Modifier.width(9.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = greeting,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.labelSecondary,
                    lineHeight = 12.sp
                )
                Text(
                    text = "Smart Browser",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.labelPrimary,
                    letterSpacing = (-0.3).sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Right Shield Pill
        Row(
            modifier = Modifier
                .height(42.dp)
                .liquidGlass(hazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                .clickable(onClick = onShieldClick)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = "Shield",
                tint = palette.iosGreen,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = blockedCount.toString(),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.labelPrimary
            )
        }

        Spacer(Modifier.width(7.dp))

        // Sparkle Ambient Tint Switcher
        Box(
            modifier = Modifier
                .size(42.dp)
                .liquidGlass(hazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                .clickable(onClick = onTintCycle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Ambient Tint",
                tint = palette.iosBlue,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(Modifier.width(7.dp))

        // Day / Night Mode Toggle
        Box(
            modifier = Modifier
                .size(42.dp)
                .liquidGlass(hazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                .clickable(onClick = onToggleDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Contrast,
                contentDescription = "Theme",
                tint = palette.labelPrimary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun SmartHomeContent(
    palette: GlassPalette,
    bgHazeState: HazeState,
    onOpenUrl: (String) -> Unit,
    onOpenIntelligence: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val cal = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val timeText = remember(nowMs) { SimpleDateFormat("h:mm:ss", Locale.US).format(Date(nowMs)) }
    val amPmText = remember(nowMs) { SimpleDateFormat("a", Locale.US).format(Date(nowMs)) }
    val dateText = remember(nowMs) { SimpleDateFormat("EEEE d MMM", Locale.US).format(Date(nowMs)) }
    val dayFraction = remember(nowMs) {
        val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        (mins / 1440f).coerceIn(0.05f, 0.99f)
    }
    val dayPercent = (dayFraction * 100).toInt()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("For You", "Tech", "Finance", "World")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 102.dp, // Clears FloatingGlassHeader + status bar
            bottom = 172.dp // Clears Floating Bottom Liquid Glass Dock
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. QUICK PAGES Card (Exact 5-column equal grid matching 5540.jpg)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(bgHazeState, palette, RoundedCornerShape(28.dp), blurRadius = 22.dp, shadowElevation = 10.dp)
                    .padding(horizontal = 14.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUICK PAGES",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                        color = palette.labelSecondary
                    )
                    Text(
                        text = "View All",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.iosBlue,
                        modifier = Modifier.clickable { onOpenUrl("https://www.google.com") }
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    defaultQuickSites.forEach { site ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenUrl(site.url) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            QuickPageSquircleIcon(site.key, palette.isDark, 54.dp)
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = site.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.labelSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2. Utility Chips Row (All 4 cleanly inside margins!)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UtilityGlassChip(
                    palette = palette,
                    hazeState = bgHazeState,
                    accent = palette.iosBlue,
                    label = "Currency",
                    badgeText = "₹",
                    onClick = { onOpenUrl("https://www.google.com/search?q=currency+converter") },
                    modifier = Modifier.weight(1f)
                )
                UtilityGlassChip(
                    palette = palette,
                    hazeState = bgHazeState,
                    accent = palette.iosGreen,
                    label = "QR Scan",
                    icon = Icons.Rounded.QrCodeScanner,
                    onClick = onOpenMenu,
                    modifier = Modifier.weight(1f)
                )
                UtilityGlassChip(
                    palette = palette,
                    hazeState = bgHazeState,
                    accent = palette.iosOrange,
                    label = "Notes",
                    icon = Icons.Rounded.Description,
                    onClick = onOpenIntelligence,
                    modifier = Modifier.weight(0.88f)
                )
                UtilityGlassChip(
                    palette = palette,
                    hazeState = bgHazeState,
                    accent = palette.iosPurple,
                    label = "Customize",
                    icon = Icons.Rounded.Tune,
                    onClick = onOpenMenu,
                    modifier = Modifier.weight(1.06f)
                )
            }
        }

        // 3. "Your Day" Section Header (14sp matching Edit!) + Live Cards Carousel
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Day",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.labelPrimary
                    )
                    Text(
                        text = "Edit",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.iosBlue,
                        modifier = Modifier.clickable(onClick = onOpenMenu)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Weather + Live Clock Card (268dp wide)
                    Column(
                        modifier = Modifier
                            .width(268.dp)
                            .height(172.dp)
                            .liquidGlass(bgHazeState, palette, RoundedCornerShape(24.dp), blurRadius = 22.dp, shadowElevation = 10.dp)
                            .clickable { onOpenUrl("https://www.google.com/search?q=weather") }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.iosBlue.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("▲ Dhanbad", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.iosBlue)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.iosPurple.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("$dayPercent% day", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.iosPurple)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = timeText,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.labelPrimary,
                                        letterSpacing = (-0.5).sp
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = amPmText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.labelSecondary,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                                Text(dateText, fontSize = 12.sp, color = palette.labelSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Icon(
                                    imageVector = Icons.Rounded.WbSunny,
                                    contentDescription = "Sun",
                                    tint = palette.iosOrange,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text("24°", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary)
                            }
                        }

                        // Day Progress Bar (#007AFF -> #AF52DE)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(palette.labelSecondary.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(dayFraction)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(palette.iosBlue, palette.iosPurple)))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Partly Cloudy", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = palette.iosBlue)
                            Text("H:25° · L:15°", fontSize = 12.sp, color = palette.labelSecondary)
                        }
                    }

                    // Live Cricket Card
                    Column(
                        modifier = Modifier
                            .width(210.dp)
                            .height(172.dp)
                            .liquidGlass(bgHazeState, palette, RoundedCornerShape(24.dp), blurRadius = 22.dp, shadowElevation = 10.dp)
                            .clickable { onOpenUrl("https://www.google.com/search?q=live+cricket+score") }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("2nd Test · Live", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.labelSecondary)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("🇿🇦  SA", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary)
                                Text("142/3", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("🇮🇳  IND", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary)
                                Text("Yet to bat", fontSize = 12.sp, color = palette.labelSecondary)
                            }
                        }
                        Text("Lunch Break · Day 1", fontSize = 12.sp, color = palette.labelSecondary)
                    }
                }
            }
        }

        // 4. Discover / For You Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(bgHazeState, palette, RoundedCornerShape(28.dp), blurRadius = 22.dp, shadowElevation = 10.dp)
                    .padding(16.dp)
            ) {
                // Segmented Pill Track
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(palette.segTrack)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    tabs.forEachIndexed { idx, title ->
                        val active = idx == selectedTab
                        val bg by animateColorAsState(if (active) palette.segThumb else Color.Transparent, label = "seg")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .then(if (active) Modifier.shadow(3.dp, CircleShape, ambientColor = palette.shadowColor) else Modifier)
                                .background(bg)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.labelPrimary else palette.labelSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedTab == 0) "TRENDING FOR YOU" else "${tabs[selectedTab].uppercase()} BRIEFING",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = palette.labelSecondary
                    )
                    Text("Updated just now", fontSize = 11.sp, color = palette.labelSecondary)
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TrendingTile(
                        title = "Photo Gallery",
                        tag = "18 Photos",
                        colors = listOf(Color(0xFFFB7185), Color(0xFFBE185D)),
                        icon = Icons.Rounded.PhotoLibrary,
                        palette = palette,
                        onClick = { onOpenUrl("https://unsplash.com/") },
                        modifier = Modifier.weight(1f)
                    )
                    TrendingTile(
                        title = "Free Games",
                        tag = "Instant Play",
                        colors = listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)),
                        icon = Icons.Rounded.SportsEsports,
                        palette = palette,
                        onClick = { onOpenUrl("https://poki.com/") },
                        modifier = Modifier.weight(1f)
                    )
                    TrendingTile(
                        title = "Shorts",
                        tag = "0:45",
                        colors = listOf(Color(0xFF818CF8), Color(0xFF6D28D9)),
                        icon = Icons.Rounded.PlayArrow,
                        palette = palette,
                        onClick = { onOpenUrl("https://m.youtube.com/shorts") },
                        modifier = Modifier.weight(0.75f)
                    )
                }

                Spacer(Modifier.height(16.dp))
                NewsHeadlineRow(
                    source = "Reuters",
                    headline = "Global clean-energy grids set new winter solar & battery storage records",
                    timeAgo = "31m ago",
                    palette = palette,
                    onClick = { onOpenUrl("https://www.reuters.com/") }
                )
                Spacer(Modifier.height(12.dp))
                NewsHeadlineRow(
                    source = "BBC News",
                    headline = "Winter travel outlook across Europe and Asia sees strong year-end demand",
                    timeAgo = "1h ago",
                    palette = palette,
                    onClick = { onOpenUrl("https://www.bbc.com/news") }
                )
            }
        }
    }
}

@Composable
private fun UtilityGlassChip(
    palette: GlassPalette,
    hazeState: HazeState,
    accent: Color,
    label: String,
    badgeText: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .liquidGlass(hazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 20.dp, shadowElevation = 6.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            if (badgeText != null) {
                Text(badgeText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = accent)
            } else if (icon != null) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(12.dp))
            }
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TrendingTile(
    title: String,
    tag: String,
    colors: List<Color>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: GlassPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(colors))
                .padding(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.34f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(tag, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun NewsHeadlineRow(
    source: String,
    headline: String,
    timeAgo: String,
    palette: GlassPalette,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Text(source, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.iosBlue)
        Spacer(Modifier.height(3.dp))
        Text(
            text = headline,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.labelPrimary,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(timeAgo, fontSize = 11.sp, color = palette.labelSecondary)
    }
}
