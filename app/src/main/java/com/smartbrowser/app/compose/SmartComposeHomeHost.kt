package com.smartbrowser.app.compose

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import java.util.Calendar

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
    fun onTintChanged(tintIndex: Int)
    fun getBlockedCount(): Int
}

object SmartComposeHomeHost {
    internal val isDarkState = mutableStateOf(false)
    internal val tintIndexState = mutableIntStateOf(0)
    internal val blockedCountState = mutableIntStateOf(0)

    @JvmStatic
    fun syncState(isDark: Boolean, blockedCount: Int) {
        isDarkState.value = isDark
        blockedCountState.intValue = blockedCount
    }

    @JvmStatic
    fun syncTint(tintIndex: Int) {
        tintIndexState.intValue = ((tintIndex % 3) + 3) % 3
    }

    @JvmStatic
    fun createHomeView(context: Context, realHomeScrollView: View, cb: SmartComposeCallbacks): ComposeView {
        return ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                SmartComposeHomeWrapper(realHomeScrollView, cb)
            }
        }
    }
}

@Composable
private fun SmartComposeHomeWrapper(realHomeScrollView: View, cb: SmartComposeCallbacks) {
    val isDark by remember { SmartComposeHomeHost.isDarkState }
    val tintIndex by remember { SmartComposeHomeHost.tintIndexState }
    val tint = AmbientTint.entries[tintIndex.coerceIn(0, AmbientTint.entries.lastIndex)]
    val palette = remember(isDark, tint) { glassPaletteFor(isDark, tint) }

    var blockedCount by remember { mutableIntStateOf(cb.getBlockedCount()) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            blockedCount = cb.getBlockedCount()
            delay(2500L)
        }
    }

    val greeting = remember {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            h < 12 -> "Good Morning"
            h < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    val contentHazeState = remember { HazeState() }
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Vibrant Ambient Mesh Backdrop + YOUR REAL Live Home ScrollView (News, Celeb pics, 6 Your Day cards, AdMob Ad, 27 Games, Quick Pages!)
        Box(modifier = Modifier.fillMaxSize().hazeSource(state = contentHazeState)) {
            AmbientMeshBackdrop(palette = palette)
            AndroidView(
                factory = {
                    (realHomeScrollView.parent as? ViewGroup)?.removeView(realHomeScrollView)
                    realHomeScrollView.visibility = View.VISIBLE
                    realHomeScrollView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Layer 2: Floating Top Liquid Glass Header (live GPU Haze blur over scrolling real cards!)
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
                    .iosSpringClickable { cb.onOpenMenu() }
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
                    .iosSpringClickable {
                        val next = (tintIndex + 1) % AmbientTint.entries.size
                        SmartComposeHomeHost.tintIndexState.intValue = next
                        cb.onTintChanged(next)
                    },
                contentAlignment = Alignment.Center
            ) {
                GlassVectorIcon("sparkle", palette.iosBlue, 18.dp)
            }
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.pillTint, blurRadius = 26.dp, shadowElevation = 10.dp)
                    .iosSpringClickable {
                        val next = !isDark
                        SmartComposeHomeHost.isDarkState.value = next
                        cb.onToggleDarkMode(next)
                    },
                contentAlignment = Alignment.Center
            ) {
                GlassVectorIcon("contrast", palette.labelPrimary, 18.dp)
            }
        }

        // Layer 3: Floating Bottom Liquid Glass Search Bar + Nav Pill + ••• Menu Button (live GPU Haze blur!)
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
                    Box(modifier = Modifier.size(30.dp).iosSpringClickable { cb.onOpenVoice() }, contentAlignment = Alignment.Center) {
                        GlassVectorIcon("mic", palette.labelSecondary, 19.dp)
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.size(30.dp).iosSpringClickable { cb.onOpenQr() }, contentAlignment = Alignment.Center) {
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
                    Box(modifier = Modifier.size(38.dp).clip(CircleShape).iosSpringClickable { cb.onOpenShare() }, contentAlignment = Alignment.Center) {
                        GlassVectorIcon("share", palette.labelPrimary, 20.dp)
                    }
                    Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(palette.iosBlue.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        GlassVectorIcon("home", palette.iosBlue, 20.dp)
                    }
                    Box(modifier = Modifier.size(38.dp).clip(CircleShape).iosSpringClickable { cb.onOpenTabs() }, contentAlignment = Alignment.Center) {
                        GlassVectorIcon("tabs", palette.labelPrimary, 19.dp)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .liquidGlass(contentHazeState, palette, CircleShape, tint = palette.dockTint, blurRadius = 28.dp, shadowElevation = 12.dp)
                        .iosSpringClickable { cb.onOpenMenu() },
                    contentAlignment = Alignment.Center
                ) {
                    GlassVectorIcon("more", palette.labelPrimary, 22.dp)
                }
            }
        }
    }
}
