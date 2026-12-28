package com.smartbrowser.app.compose

import android.content.Context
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

interface SmartComposeCallbacks {
    fun onNavigate(urlOrQuery: String)
    fun onOpenMenu()
    fun onOpenTabs()
    fun onOpenQr()
    fun onOpenNotes()
    fun onOpenCustomize()
    fun onOpenVoice()
    fun onOpenQuickPages()
    fun onOpenShare()
    fun onToggleDarkMode(isDark: Boolean)
    fun getBlockedCount(): Int
}

object SmartComposeHomeHost {
    internal val isDarkState = mutableStateOf(false)
    internal val blockedCountState = mutableIntStateOf(0)

    @JvmStatic
    fun syncState(isDark: Boolean, blockedCount: Int) {
        isDarkState.value = isDark
        blockedCountState.intValue = blockedCount
    }

    @JvmStatic
    fun createHomeView(context: Context, cb: SmartComposeCallbacks): ComposeView {
        return ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                SmartComposeHomeScreen(cb)
            }
        }
    }
}

private data class QuickSite(val key: String, val name: String, val url: String)

private val defaultQuickSites = listOf(
    QuickSite("wikipedia", "Wikipedia", "https://en.m.wikipedia.org/"),
    QuickSite("amazon", "Amazon", "https://www.amazon.in/"),
    QuickSite("instagram", "Instagram", "https://www.instagram.com/"),
    QuickSite("x", "X", "https://x.com/"),
    QuickSite("github", "GitHub", "https://github.com/")
)

@Composable
private fun SmartComposeHomeScreen(cb: SmartComposeCallbacks) {
    val isDark by remember { SmartComposeHomeHost.isDarkState }
    var tintIndex by remember { mutableIntStateOf(0) }
    val tint = AmbientTint.entries[tintIndex]
    val palette = remember(isDark, tint) { glassPaletteFor(isDark, tint) }
    var blockedCount by remember { mutableIntStateOf(cb.getBlockedCount()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("For You", "Tech", "Finance", "World")

    LaunchedEffect(Unit) {
        while (true) {
            blockedCount = cb.getBlockedCount()
            delay(2500L)
        }
    }

    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val cal = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val greeting = remember(cal.get(Calendar.HOUR_OF_DAY)) {
        val h = cal.get(Calendar.HOUR_OF_DAY)
        when {
            h < 12 -> "Good Morning"
            h < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
    val timeText = remember(nowMs) { SimpleDateFormat("h:mm:ss", Locale.US).format(Date(nowMs)) }
    val amPmText = remember(nowMs) { SimpleDateFormat("a", Locale.US).format(Date(nowMs)) }
    val dateText = remember(nowMs) { SimpleDateFormat("EEEE d MMM", Locale.US).format(Date(nowMs)) }
    val dayFraction = remember(nowMs) {
        val mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        (mins / 1440f).coerceIn(0.05f, 0.99f)
    }
    val dayPercent = (dayFraction * 100).toInt()

    val bgHazeState = remember { HazeState() }
    val contentHazeState = remember { HazeState() }
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Backdrop + Scrollable Content (source for floating header & bottom dock)
        Box(modifier = Modifier.fillMaxSize().hazeSource(state = contentHazeState)) {
            AmbientMeshBackdrop(palette = palette, modifier = Modifier.hazeSource(state = bgHazeState))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 100.dp, bottom = 168.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. QUICK PAGES Card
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
                            BasicText("QUICK PAGES", style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.labelSecondary))
                            BasicText(
                                "View All",
                                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.iosBlue),
                                modifier = Modifier.clickable { cb.onOpenQuickPages() }
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            defaultQuickSites.forEach { site ->
                                Column(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { cb.onNavigate(site.url) },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    QuickPageSquircleIcon(site.key, palette.isDark, 54.dp)
                                    Spacer(Modifier.height(7.dp))
                                    BasicText(site.name, style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.labelSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // 2. Utility Chips Row (all 4 cleanly inside margins!)
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UtilityChip(palette, bgHazeState, palette.iosBlue, "Currency", badgeText = "₹", modifier = Modifier.weight(1f)) {
                            cb.onNavigate("https://www.google.com/search?q=currency+converter")
                        }
                        UtilityChip(palette, bgHazeState, palette.iosGreen, "QR Scan", iconKind = "qr", modifier = Modifier.weight(1f)) {
                            cb.onOpenQr()
                        }
                        UtilityChip(palette, bgHazeState, palette.iosOrange, "Notes", iconKind = "notes", modifier = Modifier.weight(0.86f)) {
                            cb.onOpenNotes()
                        }
                        UtilityChip(palette, bgHazeState, palette.iosPurple, "Customize", iconKind = "sliders", modifier = Modifier.weight(1.08f)) {
                            cb.onOpenCustomize()
                        }
                    }
                }

                // 3. Your Day (14sp matching Edit) + Live Weather & Cricket Carousel
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText("Your Day", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary))
                            BasicText(
                                "Edit",
                                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.iosBlue),
                                modifier = Modifier.clickable { cb.onOpenCustomize() }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(268.dp)
                                    .height(172.dp)
                                    .liquidGlass(bgHazeState, palette, RoundedCornerShape(24.dp), blurRadius = 22.dp, shadowElevation = 10.dp)
                                    .clickable { cb.onNavigate("https://www.google.com/search?q=weather") }
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Box(modifier = Modifier.clip(CircleShape).background(palette.iosBlue.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                                        BasicText("▲ Dhanbad", style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.iosBlue))
                                    }
                                    Box(modifier = Modifier.clip(CircleShape).background(palette.iosPurple.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                                        BasicText("$dayPercent% day", style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.iosPurple))
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            BasicText(timeText, style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary, letterSpacing = (-0.5).sp))
                                            Spacer(Modifier.width(4.dp))
                                            BasicText(amPmText, style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.labelSecondary), modifier = Modifier.padding(bottom = 3.dp))
                                        }
                                        BasicText(dateText, style = TextStyle(fontSize = 12.sp, color = palette.labelSecondary))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        GlassVectorIcon("sun", palette.iosOrange, 26.dp)
                                        BasicText("24°", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary))
                                    }
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(palette.labelSecondary.copy(alpha = 0.16f))) {
                                    Box(modifier = Modifier.fillMaxWidth(dayFraction).height(4.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(palette.iosBlue, palette.iosPurple))))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    BasicText("Partly Cloudy", style = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = palette.iosBlue))
                                    BasicText("H:25° · L:15°", style = TextStyle(fontSize = 12.sp, color = palette.labelSecondary))
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .width(210.dp)
                                    .height(172.dp)
                                    .liquidGlass(bgHazeState, palette, RoundedCornerShape(24.dp), blurRadius = 22.dp, shadowElevation = 10.dp)
                                    .clickable { cb.onNavigate("https://www.google.com/search?q=live+cricket+score") }
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                BasicText("2nd Test · Live", style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.labelSecondary))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        BasicText("🇿🇦  SA", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary))
                                        BasicText("142/3", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        BasicText("🇮🇳  IND", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary))
                                        BasicText("Yet to bat", style = TextStyle(fontSize = 12.sp, color = palette.labelSecondary))
                                    }
                                }
                                BasicText("Lunch Break · Day 1", style = TextStyle(fontSize = 12.sp, color = palette.labelSecondary))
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
                        Row(modifier = Modifier.fillMaxWidth().clip(CircleShape).background(palette.segTrack).padding(4.dp)) {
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
                                    BasicText(title, style = TextStyle(fontSize = 12.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) palette.labelPrimary else palette.labelSecondary))
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            BasicText(if (selectedTab == 0) "TRENDING FOR YOU" else "${tabs[selectedTab].uppercase()} BRIEFING", style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp, color = palette.labelSecondary))
                            BasicText("Updated just now", style = TextStyle(fontSize = 11.sp, color = palette.labelSecondary))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TrendTile("Photo Gallery", "18 Photos", listOf(Color(0xFFFB7185), Color(0xFFBE185D)), "gallery", palette, Modifier.weight(1f)) { cb.onNavigate("https://unsplash.com/") }
                            TrendTile("Free Games", "Instant Play", listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)), "gamepad", palette, Modifier.weight(1f)) { cb.onNavigate("https://poki.com/") }
                            TrendTile("Shorts", "0:45", listOf(Color(0xFF818CF8), Color(0xFF6D28D9)), "play", palette, Modifier.weight(0.76f)) { cb.onNavigate("https://m.youtube.com/shorts") }
                        }
                        Spacer(Modifier.height(16.dp))
                        NewsRow("Reuters", "Global clean-energy grids set new winter solar & battery storage records", "31m ago", palette) { cb.onNavigate("https://www.reuters.com/") }
                        Spacer(Modifier.height(12.dp))
                        NewsRow("BBC News", "Winter travel outlook across Europe and Asia sees strong year-end demand", "1h ago", palette) { cb.onNavigate("https://www.bbc.com/news") }
                    }
                }
            }
        }

        // Layer 2: Floating Top Liquid Glass Header (live GPU Haze blur!)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                    .padding(start = 6.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IndianFlagCircle(32.dp)
                Spacer(Modifier.width(9.dp))
                Column(verticalArrangement = Arrangement.Center) {
                    BasicText(greeting, style = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = palette.labelSecondary))
                    BasicText("Smart Browser", style = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary, letterSpacing = (-0.3).sp))
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .height(42.dp)
                    .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                    .clickable { cb.onOpenMenu() }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassVectorIcon("shield", palette.iosGreen, 17.dp)
                Spacer(Modifier.width(5.dp))
                BasicText(blockedCount.toString(), style = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary))
            }
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                    .clickable { tintIndex = (tintIndex + 1) % AmbientTint.entries.size },
                contentAlignment = Alignment.Center
            ) {
                GlassVectorIcon("sparkle", palette.iosBlue, 18.dp)
            }
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                    .clickable {
                        val next = !isDark
                        SmartComposeHomeHost.isDarkState.value = next
                        cb.onToggleDarkMode(next)
                    },
                contentAlignment = Alignment.Center
            ) {
                GlassVectorIcon("contrast", palette.labelPrimary, 18.dp)
            }
        }

        // Layer 3: Floating Bottom Liquid Glass Search + Nav Pill + ••• Menu Button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(palette.bottomVeilTop, palette.bottomVeilBottom)))
                .imePadding()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.dockTint, blurRadius = 28.dp, shadowElevation = 12.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    GoogleGIcon(20.dp)
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            BasicText("Search or enter website", style = TextStyle(fontSize = 15.sp, color = palette.labelSecondary))
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = palette.labelPrimary, fontSize = 15.sp),
                            cursorBrush = SolidColor(palette.iosBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = {
                                val q = searchQuery.trim()
                                if (q.isNotEmpty()) {
                                    focusManager.clearFocus()
                                    searchQuery = ""
                                    cb.onNavigate(q)
                                }
                            }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(modifier = Modifier.size(30.dp).clickable { cb.onOpenVoice() }, contentAlignment = Alignment.Center) {
                        GlassVectorIcon("mic", palette.labelSecondary, 19.dp)
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.size(30.dp).clickable { cb.onOpenQr() }, contentAlignment = Alignment.Center) {
                        GlassVectorIcon("lens", palette.labelSecondary, 18.dp)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.dockTint, blurRadius = 28.dp, shadowElevation = 12.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassVectorIcon("back", palette.labelSecondary.copy(alpha = 0.42f), 20.dp)
                    GlassVectorIcon("fwd", palette.labelSecondary.copy(alpha = 0.42f), 20.dp)
                    Box(modifier = Modifier.size(38.dp).clip(CircleShape).clickable { cb.onOpenShare() }, contentAlignment = Alignment.Center) {
                        GlassVectorIcon("share", palette.labelPrimary, 20.dp)
                    }
                    Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(palette.iosBlue.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        GlassVectorIcon("home", palette.iosBlue, 20.dp)
                    }
                    Box(modifier = Modifier.size(38.dp).clip(CircleShape).clickable { cb.onOpenTabs() }, contentAlignment = Alignment.Center) {
                        GlassVectorIcon("tabs", palette.labelPrimary, 19.dp)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.dockTint, blurRadius = 28.dp, shadowElevation = 12.dp)
                        .clickable { cb.onOpenMenu() },
                    contentAlignment = Alignment.Center
                ) {
                    GlassVectorIcon("more", palette.labelPrimary, 22.dp)
                }
            }
        }
    }
}

@Composable
private fun UtilityChip(
    palette: GlassPalette,
    hazeState: HazeState,
    accent: Color,
    label: String,
    badgeText: String? = null,
    iconKind: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .liquidGlass(hazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 20.dp, shadowElevation = 6.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            if (badgeText != null) {
                BasicText(badgeText, style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = accent))
            } else if (iconKind != null) {
                GlassVectorIcon(iconKind, accent, 12.dp)
            }
        }
        Spacer(Modifier.width(4.dp))
        BasicText(label, style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.labelPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun TrendTile(title: String, tag: String, colors: List<Color>, iconKind: String, palette: GlassPalette, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(modifier = Modifier.fillMaxWidth().height(106.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(colors)).padding(10.dp)) {
            Box(modifier = Modifier.align(Alignment.TopEnd)) { GlassVectorIcon(iconKind, Color.White.copy(alpha = 0.92f), 22.dp) }
            Box(modifier = Modifier.align(Alignment.BottomStart).clip(CircleShape).background(Color.Black.copy(alpha = 0.34f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                BasicText(tag, style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White), maxLines = 1)
            }
        }
        Spacer(Modifier.height(6.dp))
        BasicText(title, style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.labelPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun NewsRow(source: String, headline: String, timeAgo: String, palette: GlassPalette, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 4.dp)) {
        BasicText(source, style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.iosBlue))
        Spacer(Modifier.height(3.dp))
        BasicText(headline, style = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = palette.labelPrimary, lineHeight = 18.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(3.dp))
        BasicText(timeAgo, style = TextStyle(fontSize = 11.sp, color = palette.labelSecondary))
    }
}
