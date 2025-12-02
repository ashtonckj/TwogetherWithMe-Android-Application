package com.ashtonckj.twogetherwithme.core.ui.topbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.network.NetworkViewModel
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_notification.ui.viewmodel.NotificationViewModel

@Composable
fun TopBar(
    config: TopBarConfig,
    notificationViewModel: NotificationViewModel? = null,
    onLeftIconClick: () -> Unit = {},
    onRightIconClick: () -> Unit = {},
    networkViewModel: NetworkViewModel = hiltViewModel()
) {
    val networkStatus by networkViewModel.networkStatus.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = config.backgroundColor,
            contentColor = config.textColor
        ),
        shape = RoundedCornerShape(
            bottomStart = config.cornerRadius,
            bottomEnd = config.cornerRadius
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = config.elevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = getDp(40f), bottom = getDp(20f), start = getDp(20f), end = getDp(20f)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // LEFT SECTION: Menu button + App title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false) // Don't fill remaining space
            ) {
                // Only show left icon if it's not null
                config.leftIcon?.let { leftIcon ->
                    IconButton(
                        onClick = onLeftIconClick,
                        modifier = Modifier
                            .background(
                                config.textColor.copy(alpha = 0.1f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            imageVector = leftIcon,
                            contentDescription = when (leftIcon) {
                                Icons.Filled.Menu -> stringResource(R.string.menu_button)
                                Icons.Filled.ArrowBack -> stringResource(R.string.back_button)
                                else -> stringResource(R.string.left_action)
                            },
                            tint = config.textColor
                        )
                    }
                    Spacer(modifier = Modifier.width(getDp(12f)))
                }

                Text(
                    text = config.appTitle,
                    fontSize = getSp(22f),
                    fontWeight = FontWeight.Bold,
                    color = config.textColor
                )
            }

            // RIGHT SECTION: Network status + Right icon button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(getDp(12f))
            ) {
                // Network status indicator
                Surface(
                    color = if (networkStatus)
                        Color.Green.copy(alpha = 0.15f)
                    else
                        Color.Red.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = getDp(12f), vertical = getDp(8f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(getDp(6f))
                    ) {
                        Icon(
                            imageVector = if (networkStatus) Icons.Default.Wifi else Icons.Default.WifiOff,
                            contentDescription = if (networkStatus) stringResource(R.string.online) else stringResource(R.string.offline),
                            tint = if (networkStatus) Color.Green else Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(getDp(18f))
                        )
                        Text(
                            text = if (networkStatus) stringResource(R.string.online) else stringResource(R.string.offline),
                            fontSize = getSp(13f),
                            fontWeight = FontWeight.Medium,
                            color = if (networkStatus) Color.Green else Color.Red.copy(alpha = 0.7f)
                        )
                    }
                }

                // Only show right icon if it's not null
                config.rightIcon?.let { rightIcon ->
                    if (config.showNotificationBadge && notificationViewModel != null) {
                        val unreadCount by notificationViewModel.getUnreadCount().collectAsStateWithLifecycle()
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(
                                        containerColor = config.notificationRed,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            if (unreadCount > 99) stringResource(R.string.notifications_count) else unreadCount.toString()
                                        )
                                    }
                                }
                            }
                        ) {
                            IconButton(
                                onClick = onRightIconClick,
                                modifier = Modifier.background(
                                    config.textColor.copy(alpha = 0.1f),
                                    RoundedCornerShape(12.dp)
                                )
                            ) {
                                Icon(
                                    imageVector = rightIcon,
                                    contentDescription = when (rightIcon) {
                                        Icons.Filled.Notifications -> stringResource(R.string.notifications)
                                        Icons.Filled.Refresh -> stringResource(R.string.refresh_button)
                                        else -> stringResource(R.string.right_action)
                                    },
                                    tint = config.textColor
                                )
                            }
                        }
                    } else {
                        IconButton(
                            onClick = onRightIconClick,
                            modifier = Modifier.background(
                                config.textColor.copy(alpha = 0.1f),
                                RoundedCornerShape(12.dp)
                            )
                        ) {
                            Icon(
                                imageVector = rightIcon,
                                contentDescription = when (rightIcon) {
                                    Icons.Filled.Notifications -> stringResource(R.string.notifications)
                                    Icons.Filled.Refresh -> stringResource(R.string.refresh_button)
                                    else -> stringResource(R.string.right_action)
                                },
                                tint = config.textColor
                            )
                        }
                    }
                }
            }
        }
    }
}