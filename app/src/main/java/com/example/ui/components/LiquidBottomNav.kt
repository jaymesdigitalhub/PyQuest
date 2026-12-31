package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.NavTab
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgMain
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCardMain
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyShadowDark
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted

private fun NavTab.icon(selected: Boolean): ImageVector = when (this) {
    NavTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    NavTab.LEARN -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    NavTab.PLAY -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
    NavTab.AWARDS -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
    NavTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}

/**
 * Custom liquid-style bottom navigation bar per PyQuest spec:
 * - Max width 400dp, ~70dp bar height, #0D1D2B background, rounded pill container
 * - Sliding circular amber indicator rising above the bar
 * - Active icon moves into the raised circle; active label fades into view
 * - Respects WindowInsets.navigationBars cleanly
 */
@Composable
fun LiquidBottomNav(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = NavTab.entries
    val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .height(86.dp), // Room for the raised amber circle above the 70dp bar
            contentAlignment = Alignment.BottomCenter,
        ) {
            val slotWidth = maxWidth / tabs.size
            val bubbleSize = 54.dp
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedIndex + (slotWidth - bubbleSize) / 2,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "liquidIndicator",
            )

            // Main rounded #0D1D2B navigation container (~70dp tall)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .drawBehind {
                        val r = 28.dp.toPx()
                        drawRoundRect(
                            color = PyShadowDark.copy(alpha = 0.78f),
                            topLeft = Offset(0f, 8.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(r, r),
                        )
                    }
                    .clip(RoundedCornerShape(28.dp))
                    .background(PyBgSecondary)
                    .border(1.dp, PyDivider.copy(alpha = 0.7f), RoundedCornerShape(28.dp)),
            )

            // Raised outer cutout ring + sliding circular amber indicator
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = indicatorOffset - 4.dp, y = 0.dp)
                    .size(bubbleSize + 8.dp)
                    .clip(CircleShape)
                    .background(PyBgMain),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(bubbleSize)
                        .clip(CircleShape)
                        .background(PyAmber)
                        .border(2.dp, PyBgSecondary.copy(alpha = 0.2f), CircleShape),
                )
            }

            // Tab buttons overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == selectedIndex
                    val iconOffsetY by animateDpAsState(
                        targetValue = if (isSelected) (-26).dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        label = "tabIconLift_$index",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("nav_${tab.name.lowercase()}")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelectTab(tab) },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Icon(
                                imageVector = tab.icon(isSelected),
                                contentDescription = tab.label,
                                tint = if (isSelected) PyBgSecondary else PyTextMuted,
                                modifier = Modifier
                                    .offset(y = iconOffsetY)
                                    .size(if (isSelected) 26.dp else 24.dp),
                            )
                            AnimatedVisibility(
                                visible = isSelected,
                                enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
                                exit = fadeOut(spring(stiffness = Spring.StiffnessHigh)),
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PyAmber,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    modifier = Modifier.offset(y = (-1).dp),
                                )
                            }
                            if (!isSelected) {
                                Spacer(Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Distinct side navigation rail for expanded tablet / desktop screens.
 */
@Composable
fun DesktopNavRail(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(220.dp)
            .background(PyBgSecondary)
            .border(width = 1.dp, color = PyDivider.copy(alpha = 0.6f), shape = RoundedCornerShape(0.dp))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 24.dp, start = 4.dp),
            ) {
                PythonTwoSnakesLogo(modifier = Modifier.size(42.dp))
                Column {
                    Text(
                        text = "PyQuest",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = PyTextMain,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    )
                    Text(
                        text = "Python Game",
                        style = MaterialTheme.typography.labelSmall.copy(color = PyAmber),
                    )
                }
            }

            NavTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) PyAmber else PyCardMain.copy(alpha = if (selected) 1f else 0f))
                        .testTag("rail_${tab.name.lowercase()}")
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = tab.icon(selected),
                        contentDescription = tab.label,
                        tint = if (selected) PyBgSecondary else PyTextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (selected) PyBgSecondary else PyTextMain,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PyCardMain)
                .clickable(onClick = onOpenSettings)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = PyTextMain,
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.labelLarge.copy(color = PyTextMain),
            )
        }
    }
}
