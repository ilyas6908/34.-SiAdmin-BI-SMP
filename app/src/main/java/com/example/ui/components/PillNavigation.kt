package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NavBarBackground
import com.example.ui.theme.NavBarDivider
import com.example.ui.theme.NavItemActiveContent
import com.example.ui.theme.NavItemInactiveContent
import com.example.ui.theme.NavPillActiveBorder
import com.example.ui.theme.NavPillActiveFill

data class PillNavItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Standar Navigasi Bawah Pill-Style (PAKETAPLIKASI.MD).
 * Responsif untuk semua ukuran ponsel, dengan kapsul aktif berbingkai halus.
 */
@Composable
fun PillBottomNavigationBar(
    items: List<PillNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pill_bottom_nav"),
        color = NavBarBackground
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = NavBarDivider)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val selected = item.id == selectedId
                        PillNavButton(
                            item = item,
                            selected = selected,
                            onClick = { onSelect(item.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("nav_tab_${item.id}")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Varian adaptif layar lebar (Tablet / Foldable / Desktop) dengan gaya kapsul aktif berbingkai yang sama.
 */
@Composable
fun PillNavigationRail(
    items: List<PillNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(92.dp)
            .testTag("pill_nav_rail"),
        color = NavBarBackground
    ) {
        Row(modifier = Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    PillNavButton(
                        item = item,
                        selected = selected,
                        onClick = { onSelect(item.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rail_tab_${item.id}")
                    )
                }
            }
            VerticalDivider(thickness = 1.dp, color = NavBarDivider)
        }
    }
}

@Composable
private fun PillNavButton(
    item: PillNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(16.dp)
    val bgColor by animateColorAsState(
        targetValue = if (selected) NavPillActiveFill else Color.Transparent,
        animationSpec = spring(),
        label = "navPillBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) NavPillActiveBorder else Color.Transparent,
        animationSpec = spring(),
        label = "navPillBorder"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) NavItemActiveContent else NavItemInactiveContent,
        animationSpec = spring(),
        label = "navPillContent"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(pillShape)
            .clickable(onClick = onClick),
        shape = pillShape,
        color = bgColor,
        border = if (selected) BorderStroke(1.dp, borderColor) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
