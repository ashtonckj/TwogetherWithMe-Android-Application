package com.ashtonckj.twogetherwithme.feature_notification.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp

@Composable
fun NotificationFilterBar(
    filters: NotificationFilters,
    onDateFilterClick: () -> Unit,
    onTypeFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.cardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        // Center-aligned filter buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(getDp(12f)),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date filter button
            FilterChip(
                label = filters.dateFilter.displayName,
                icon = Icons.Default.CalendarToday,
                onClick = onDateFilterClick
            )

            Spacer(modifier = Modifier.width(getDp(16f)))

            // Type filter button
            FilterChip(
                label = filters.typeFilter.displayName,
                icon = filters.typeFilter.icon,
                onClick = onTypeFilterClick
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.primary.copy(alpha = 0.1f))
            .clickable { onClick() }
            .padding(horizontal = getDp(16f), vertical = getDp(10f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppTheme.primary,
                modifier = Modifier.size(getDp(16f))
            )

            Spacer(modifier = Modifier.width(getDp(6f)))

            Text(
                text = label,
                fontSize = getSp(14f),
                fontWeight = FontWeight.Medium,
                color = AppTheme.primary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.width(getDp(4f)))

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = AppTheme.primary,
                modifier = Modifier.size(getDp(14f))
            )
        }
    }
}