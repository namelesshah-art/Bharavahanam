package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookingStatus
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachOrange
import com.example.ui.theme.PeachOrangeDeep
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SoftCoralContainer
import com.example.ui.theme.SoftCoralDeep
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.SoftMutedGrey
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite
import com.example.ui.viewmodel.MainTab

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WarmWhite,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 4.dp,
    border: BorderStroke? = BorderStroke(1.dp, WarmOutline.copy(alpha = 0.65f)),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseMod = modifier
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = PeachOrange.copy(alpha = 0.14f),
            spotColor = SoftDarkGrey.copy(alpha = 0.12f)
        )
        .clip(shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Surface(
        modifier = baseMod,
        shape = shape,
        color = containerColor,
        border = border
    ) {
        content()
    }
}

@Composable
fun SoftPillBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = contentColor,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
    val (label, bg, fg) = when (status) {
        BookingStatus.PENDING -> Triple("NAYA ORDER", SkyContainer, SkyBlueDeep)
        BookingStatus.ACCEPTED -> Triple("CHAL RAHA HAI", PeachContainer, PeachOrangeDeep)
        BookingStatus.COMPLETED -> Triple("HO GAYA ✓", MintContainer, MintGreenDeep)
        BookingStatus.DECLINED -> Triple("SKIP KIYA", SoftCoralContainer, SoftCoralDeep)
        else -> Triple(status, SkyContainer, SkyBlueDeep)
    }
    SoftPillBadge(text = label, backgroundColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun BigRoundedActionButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color = SoftDarkGrey,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subText: String? = null,
    minHeight: Dp = 60.dp,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .shadow(
                elevation = if (enabled) 5.dp else 0.dp,
                shape = shape,
                ambientColor = containerColor.copy(alpha = 0.35f),
                spotColor = SoftDarkGrey.copy(alpha = 0.16f)
            )
            .clip(shape)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it }
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = contentColor
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subText.isNullOrBlank()) {
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = contentColor.copy(alpha = 0.85f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ApnaBottomBar(
    activeTab: MainTab,
    pendingCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ambientColor = PeachOrange.copy(alpha = 0.12f),
                spotColor = SoftDarkGrey.copy(alpha = 0.12f)
            ),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = WarmWhite
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            val items = listOf(
                Triple(MainTab.HOME, "Ghar", Icons.Rounded.Home),
                Triple(MainTab.VEHICLES, "Gaadi", Icons.Rounded.LocalShipping),
                Triple(MainTab.DRIVER, "Driver", Icons.Rounded.DirectionsCar),
                Triple(MainTab.ADMIN, "Admin", Icons.Rounded.AdminPanelSettings)
            )
            items.forEach { (tab, label, icon) ->
                val selected = tab == activeTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                    icon = {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(25.dp)
                            )
                            if (tab == MainTab.DRIVER && pendingCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(PeachOrangeDeep),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (pendingCount > 9) "9+" else pendingCount.toString(),
                                        color = WarmWhite,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PeachOrangeDeep,
                        selectedTextColor = PeachOrangeDeep,
                        indicatorColor = PeachContainer,
                        unselectedIconColor = SoftMutedGrey,
                        unselectedTextColor = SoftMutedGrey
                    )
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(
                color = SoftDarkGrey,
                fontWeight = FontWeight.Bold
            )
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = SoftMutedGrey)
            )
        }
    }
}
