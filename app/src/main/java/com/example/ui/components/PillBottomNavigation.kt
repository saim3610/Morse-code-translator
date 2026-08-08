package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.appColors
import com.example.ui.viewmodels.ScreenRoute

data class NavItemData(
    val route: ScreenRoute,
    val title: String,
    val icon: ImageVector,
    val testTag: String,
    val isSelected: Boolean,
    val onClick: () -> Unit
)

@Composable
fun PillBottomNavigation(
    currentRoute: ScreenRoute,
    onNavigate: (ScreenRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavItemData(
            route = ScreenRoute.Dashboard,
            title = "Home",
            icon = Icons.Default.Home,
            testTag = "nav_home",
            isSelected = currentRoute == ScreenRoute.Dashboard,
            onClick = { onNavigate(ScreenRoute.Dashboard) }
        ),
        NavItemData(
            route = ScreenRoute.History,
            title = "History",
            icon = Icons.Default.History,
            testTag = "nav_history",
            isSelected = currentRoute == ScreenRoute.History || currentRoute == ScreenRoute.Favorites,
            onClick = { onNavigate(ScreenRoute.History) }
        ),
        NavItemData(
            route = ScreenRoute.LearnMorse,
            title = "Learn",
            icon = Icons.Default.School,
            testTag = "nav_learn",
            isSelected = currentRoute == ScreenRoute.LearnMorse || currentRoute == ScreenRoute.PracticeQuiz,
            onClick = { onNavigate(ScreenRoute.LearnMorse) }
        ),
        NavItemData(
            route = ScreenRoute.Settings,
            title = "Settings",
            icon = Icons.Default.Settings,
            testTag = "nav_settings",
            isSelected = currentRoute == ScreenRoute.Settings,
            onClick = { onNavigate(ScreenRoute.Settings) }
        )
    )

    val isDark = MaterialTheme.appColors.isDark

    val containerBg = if (isDark) {
        MaterialTheme.appColors.secondaryBackground
    } else {
        MaterialTheme.appColors.cardBackground
    }

    val containerBorder = MaterialTheme.appColors.border

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = containerBg,
            border = BorderStroke(1.dp, containerBorder),
            shadowElevation = if (isDark) 4.dp else 10.dp,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    PillNavItem(
                        item = item,
                        isDark = isDark
                    )
                }
            }
        }
    }
}

@Composable
private fun PillNavItem(
    item: NavItemData,
    isDark: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }

    val pillBgColor by animateColorAsState(
        targetValue = when {
            item.isSelected && isDark -> MaterialTheme.appColors.cardBackground
            item.isSelected -> MaterialTheme.appColors.secondaryBackground
            isDark -> MaterialTheme.appColors.cardBackground
            else -> MaterialTheme.appColors.primaryAccentContainer
        },
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "pillBgColor"
    )

    val iconCircleBgColor by animateColorAsState(
        targetValue = when {
            item.isSelected && isDark -> MaterialTheme.appColors.primaryAccent
            item.isSelected -> MaterialTheme.colorScheme.primary
            else -> Color.Transparent
        },
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "iconCircleBgColor"
    )

    val iconTint by animateColorAsState(
        targetValue = when {
            item.isSelected && isDark -> MaterialTheme.appColors.secondaryBackground
            item.isSelected -> Color.White
            isDark -> MaterialTheme.appColors.textSecondary
            else -> MaterialTheme.appColors.iconBlue
        },
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "iconTint"
    )

    val pillBorder = if (item.isSelected) {
        BorderStroke(1.dp, MaterialTheme.appColors.border)
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = pillBgColor,
        border = pillBorder,
        shadowElevation = if (item.isSelected) 2.dp else 0.dp,
        modifier = Modifier
            .testTag(item.testTag)
            .height(52.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { item.onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = if (item.isSelected) 6.dp else 5.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconCircleBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = item.isSelected,
                enter = fadeIn(animationSpec = tween(200, delayMillis = 80)) + expandHorizontally(
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ),
                exit = fadeOut(animationSpec = tween(100)) + shrinkHorizontally(
                    animationSpec = tween(250, easing = FastOutSlowInEasing)
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = MaterialTheme.appColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            }
        }
    }
}
