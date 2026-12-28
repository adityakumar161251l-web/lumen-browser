package com.smartbrowser.glass.ui.browser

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartbrowser.glass.ui.components.GoogleGIcon
import com.smartbrowser.glass.ui.components.LensViewfinderIcon
import com.smartbrowser.glass.ui.components.liquidGlass
import com.smartbrowser.glass.ui.theme.GlassPalette
import dev.chrisbanes.haze.HazeState

@Composable
fun FloatingLiquidGlassDock(
    palette: GlassPalette,
    hazeState: HazeState,
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    isOnHome: Boolean,
    canGoBack: Boolean,
    canGoForward: Boolean,
    loadingProgress: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onShare: () -> Unit,
    onHome: () -> Unit,
    onTabs: () -> Unit,
    onMenu: () -> Unit,
    onReload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bottomVeilTop, palette.bottomVeilBottom)
                )
            )
            .imePadding()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Floating Search Bar Capsule (50dp full pill with real GPU Haze blur!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .liquidGlass(hazeState, palette, CircleShape, tint = palette.dockTint, blurRadius = 28.dp, shadowElevation = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoogleGIcon(20.dp)
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search or enter website",
                            fontSize = 15.sp,
                            color = palette.labelSecondary
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.labelPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(palette.iosBlue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                focusManager.clearFocus()
                                onSubmitQuery(query)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (isOnHome) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice Search",
                        tint = palette.labelSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    LensViewfinderIcon(color = palette.labelSecondary, size = 19.dp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reload",
                        tint = palette.labelSecondary,
                        modifier = Modifier.size(20.dp).clickable(onClick = onReload)
                    )
                }
            }

            if (loadingProgress in 1..99) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(loadingProgress / 100f)
                        .height(2.5.dp)
                        .background(Brush.horizontalGradient(listOf(palette.iosBlue, palette.iosPurple)))
                )
            }
        }

        // 2. Floating Nav Pill + Separate Circular (•••) Menu Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .liquidGlass(hazeState, palette, CircleShape, tint = palette.dockTint, blurRadius = 28.dp, shadowElevation = 12.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockNavIcon(Icons.Rounded.ChevronLeft, canGoBack, palette, onBack)
                DockNavIcon(Icons.Rounded.ChevronRight, canGoForward, palette, onForward)
                DockNavIcon(Icons.Rounded.IosShare, true, palette, onShare)
                // Active Home Orb
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isOnHome) palette.iosBlue.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable(onClick = onHome),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Home",
                        tint = if (isOnHome) palette.iosBlue else palette.labelPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                DockNavIcon(Icons.Rounded.FilterNone, true, palette, onTabs)
            }

            // Separate Circular Menu Button (•••)
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .liquidGlass(hazeState, palette, CircleShape, tint = palette.dockTint, blurRadius = 28.dp, shadowElevation = 12.dp)
                    .clickable(onClick = onMenu),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "Menu",
                    tint = palette.labelPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun DockNavIcon(
    icon: ImageVector,
    enabled: Boolean,
    palette: GlassPalette,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) palette.labelPrimary else palette.labelSecondary.copy(alpha = 0.42f),
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
fun GlassMenuSheetOverlay(
    palette: GlassPalette,
    hazeState: HazeState,
    onDismiss: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDownloads: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.24f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .navigationBarsPadding()
                .liquidGlass(hazeState, palette, RoundedCornerShape(32.dp), tint = palette.sheetTint, blurRadius = 32.dp, shadowElevation = 18.dp)
                .clickable(enabled = false) {}
                .padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(palette.labelSecondary.copy(alpha = 0.35f))
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Smart Browser Menu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.labelSecondary.copy(alpha = 0.16f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.labelPrimary, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            SheetActionRow("New Private Tab", Icons.Rounded.VisibilityOff, palette) {
                onDismiss()
                onNewPrivateTab()
            }
            Spacer(Modifier.height(10.dp))
            SheetActionRow("Bookmarks & Reading List", Icons.Rounded.BookmarkBorder, palette) {
                onDismiss()
                onOpenBookmarks()
            }
            Spacer(Modifier.height(10.dp))
            SheetActionRow("Downloads", Icons.Rounded.Download, palette) {
                onDismiss()
                onOpenDownloads()
            }
        }
    }
}

@Composable
private fun SheetActionRow(label: String, icon: ImageVector, palette: GlassPalette, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.85f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = palette.labelPrimary)
        Icon(icon, contentDescription = label, tint = palette.labelPrimary, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun GlassIntelligenceSheetOverlay(
    palette: GlassPalette,
    hazeState: HazeState,
    blockedCount: Int,
    onDismiss: () -> Unit,
    onAsk: (String) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.24f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .navigationBarsPadding()
                .imePadding()
                .liquidGlass(hazeState, palette, RoundedCornerShape(32.dp), tint = palette.sheetTint, blurRadius = 32.dp, shadowElevation = 18.dp)
                .clickable(enabled = false) {}
                .padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(palette.labelSecondary.copy(alpha = 0.35f))
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Smart Intelligence", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.labelSecondary.copy(alpha = 0.16f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.labelPrimary, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(palette.iosBlue.copy(alpha = 0.15f), palette.iosPurple.copy(alpha = 0.18f))
                        )
                    )
                    .padding(14.dp)
            ) {
                Text("✦ Today's Briefing", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Partly cloudy at 24°C. Your browser has blocked $blockedCount trackers today and is running with native Liquid Glass GPU blur.",
                    fontSize = 13.5.sp,
                    color = palette.labelPrimary.copy(alpha = 0.88f),
                    lineHeight = 19.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (palette.isDark) Color.White.copy(alpha = 0.10f) else Color.White)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                if (prompt.isEmpty()) {
                    Text("Ask Smart Browser anything...", fontSize = 14.sp, color = palette.labelSecondary)
                }
                BasicTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.labelPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(palette.iosBlue),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(palette.iosBlue, palette.iosPurple)))
                    .clickable {
                        val q = prompt.trim().ifEmpty { "latest tech news" }
                        onDismiss()
                        onAsk(q)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Ask with Intelligence", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
