package com.ashtonckj.twogetherwithme.feature_notification.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBar
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBarConfigurations
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.NotificationDateFilterDialog
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.NotificationFilterBar
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.NotificationTypeFilterDialog
import com.ashtonckj.twogetherwithme.feature_notification.ui.components.PaginationComponent
import com.ashtonckj.twogetherwithme.feature_notification.ui.uistate.NotificationUiMapper.getNotificationBackground
import com.ashtonckj.twogetherwithme.feature_notification.ui.uistate.NotificationUiMapper.getNotificationIcon
import com.ashtonckj.twogetherwithme.feature_notification.ui.uistate.NotificationUiMapper.getNotificationTextColor
import com.ashtonckj.twogetherwithme.feature_notification.ui.uistate.NotificationUiState
import com.ashtonckj.twogetherwithme.feature_notification.ui.viewmodel.NotificationViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class NotificationTab { RECEIVED, SENT }

@Composable
fun NotificationsScreen(
    notificationViewModel: NotificationViewModel,
    navController: NavController,
    onMarkAllAsRead: () -> Unit,
    onNotificationClick: (NotificationUiState) -> Unit,
    onReturnHomeClick: () -> Unit = {},
    onMarkAsRead: (String) -> Unit,
) {
    val uiState by notificationViewModel.uiState.collectAsState()
    val filters by notificationViewModel.filters.collectAsState()
    val sentPagination by notificationViewModel.sentPagination.collectAsState()
    val receivedPagination by notificationViewModel.receivedPagination.collectAsState()

    var showMarkAllDialog by remember { mutableStateOf(false) }
    var showReadNotifications by remember { mutableStateOf(false) }
    var selectedNotification by remember { mutableStateOf<NotificationUiState?>(null) }
    var selectedTab by remember { mutableStateOf(NotificationTab.RECEIVED) }
    var showDateFilterDialog by remember { mutableStateOf(false) }
    var showTypeFilterDialog by remember { mutableStateOf(false) }

    // Handle error display
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            delay(3000)
            notificationViewModel.clearError()
        }
    }

    val userType = notificationViewModel.userType

    val notificationTopBarConfig = when (userType) {
        UserType.ELDERLY -> TopBarConfigurations.getElderlyNotificationTopBarConfig()
        UserType.CHILDREN -> TopBarConfigurations.getChildrenNotificationTopBarConfig()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.screenBackground)
    ) {
        TopBar(
            config = notificationTopBarConfig,
            notificationViewModel = notificationViewModel,
            onLeftIconClick = {
                navController.popBackStack()
            },
            onRightIconClick = { notificationViewModel.refreshNotifications() }
        )

        // Filter Bar
        NotificationFilterBar(
            filters = filters,
            onDateFilterClick = { showDateFilterDialog = true },
            onTypeFilterClick = { showTypeFilterDialog = true },
            modifier = Modifier.padding(getDp(12f))
        )

        // Tab Row
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = AppTheme.cardBackground,
            contentColor = AppTheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = selectedTab == NotificationTab.RECEIVED,
                onClick = { selectedTab = NotificationTab.RECEIVED },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                    ) {
                        Icon(
                            Icons.Default.Inbox,
                            contentDescription = null,
                            modifier = Modifier.size(getDp(16f))
                        )
                        Text(
                            text = stringResource(R.string.received_text) + " (${uiState.filteredReceivedCount})",
                            fontSize = getSp(14f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                selectedContentColor = AppTheme.primary,
                unselectedContentColor = AppTheme.textSecondary
            )
            Tab(
                selected = selectedTab == NotificationTab.SENT,
                onClick = { selectedTab = NotificationTab.SENT },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(getDp(16f))
                        )
                        Text(
                            text = stringResource(R.string.sent_text) + " (${uiState.filteredSentCount})",
                            fontSize = getSp(14f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                selectedContentColor = AppTheme.primary,
                unselectedContentColor = AppTheme.textSecondary
            )
        }

        // Loading state
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(getDp(16f))
                ) {
                    CircularProgressIndicator(
                        color = AppTheme.primary
                    )
                    Text(
                        text = stringResource(R.string.loading_notification),
                        color = AppTheme.textSecondary,
                        fontSize = getSp(16f)
                    )
                }
            }
        } else {
            // Content based on selected tab
            when (selectedTab) {
                NotificationTab.RECEIVED -> {
                    ReceivedNotificationsTab(
                        uiState = uiState,
                        pagination = receivedPagination,
                        onMarkAllAsRead = { showMarkAllDialog = true },
                        onNotificationClick = { selectedNotification = it },
                        onMarkAsRead = onMarkAsRead,
                        showReadNotifications = showReadNotifications,
                        onToggleReadNotifications = { showReadNotifications = !showReadNotifications },
                        onPageChange = { notificationViewModel.updateReceivedPage(it) }
                    )
                }
                NotificationTab.SENT -> {
                    SentNotificationsTab(
                        sentNotifications = uiState.sentNotifications,
                        pagination = sentPagination,
                        onNotificationClick = { selectedNotification = it },
                        onPageChange = { notificationViewModel.updateSentPage(it) }
                    )
                }
            }
        }
    }

    // Filter Dialogs
    if (showDateFilterDialog) {
        NotificationDateFilterDialog(
            currentFilter = filters.dateFilter,
            onFilterSelected = { filter ->
                notificationViewModel.updateDateFilter(filter)
                showDateFilterDialog = false
            },
            onDismiss = { showDateFilterDialog = false }
        )
    }

    if (showTypeFilterDialog) {
        NotificationTypeFilterDialog(
            currentFilter = filters.typeFilter,
            onFilterSelected = { filter ->
                notificationViewModel.updateTypeFilter(filter)
                showTypeFilterDialog = false
            },
            onDismiss = { showTypeFilterDialog = false }
        )
    }

    // Mark all as read confirmation dialog (only for received tab)
    if (showMarkAllDialog && selectedTab == NotificationTab.RECEIVED) {
        AlertDialog(
            onDismissRequest = { showMarkAllDialog = false },
            containerColor = AppTheme.cardBackground,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(getDp(12f))
                ) {
                    Surface(
                        color = AppTheme.primary.copy(alpha = 0.1f),
                        shape = CircleShape,
                        modifier = Modifier.size(getDp(40f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = AppTheme.primary,
                                modifier = Modifier.size(getDp(20f))
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.notification_dialog_title),
                        fontSize = getSp(20f),
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.textPrimary
                    )
                }
            },
            text = {
                Text(
                    text = stringResource(R.string.notification_dialog_subtitle) + "${uiState.unreadReceivedNotifications.size}" + stringResource(R.string.notification_dialog_body),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    lineHeight = getSp(22f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        notificationViewModel.markAllAsRead()
                        showMarkAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                    ) {
                        Icon(
                            Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = AppTheme.cardBackground,
                            modifier = Modifier.size(getDp(16f))
                        )
                        Text(
                            text = stringResource(R.string.notification_dialog_yes_button),
                            color = AppTheme.cardBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showMarkAllDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AppTheme.textSecondary
                    )
                ) {
                    Text(
                        text = stringResource(R.string.cancel_button),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }

    // Notification detail popup
    selectedNotification?.let { notification ->
        NotificationDetailDialog(
            notification = notification,
            onDismiss = { selectedNotification = null },
            onMarkAsRead = {
                if (!notification.readStatus && notification.canMarkAsRead) {
                    // Close dialog immediately
                    selectedNotification = null
                    // Then mark as read (this will update the UI state)
                    notificationViewModel.markAsRead(notification.id)
                } else {
                    selectedNotification = null
                }
            }
        )
    }
}

@Composable
private fun ReceivedNotificationsTab(
    uiState: com.ashtonckj.twogetherwithme.feature_notification.ui.uistate.NotificationScreenUiState,
    pagination: com.ashtonckj.twogetherwithme.feature_notification.ui.components.PaginationState,
    onMarkAllAsRead: () -> Unit,
    onNotificationClick: (NotificationUiState) -> Unit,
    onMarkAsRead: (String) -> Unit,
    showReadNotifications: Boolean,
    onToggleReadNotifications: () -> Unit,
    onPageChange: (Int) -> Unit
) {
    if (uiState.filteredReceivedCount == 0) {
        EmptyNotificationsState(
            icon = Icons.Default.Inbox,
            title = if (uiState.totalReceivedCount == 0) stringResource(R.string.no_received_notifications_title)
            else "No notifications match your filters",
            subtitle = if (uiState.totalReceivedCount == 0) stringResource(R.string.no_received_notifications_subtitle)
            else "Try adjusting your filters to see more results"
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pagination at top
            if (pagination.totalPages > 1) {
                PaginationComponent(
                    paginationState = pagination,
                    onPageChange = onPageChange,
                    modifier = Modifier.padding(getDp(16f))
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(getDp(16f)),
                verticalArrangement = Arrangement.spacedBy(getDp(8f))
            ) {
                // Unread section
                val unreadInCurrentPage = uiState.receivedNotifications.filter { !it.readStatus }
                if (unreadInCurrentPage.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = getDp(8f)),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.new_text) + " (${unreadInCurrentPage.size})",
                                fontSize = getSp(18f),
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.textPrimary
                            )

                            Button(
                                onClick = onMarkAllAsRead,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppTheme.primary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = getDp(12f), vertical = getDp(6f)),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(getDp(4f))
                                ) {
                                    Icon(
                                        Icons.Default.DoneAll,
                                        contentDescription = null,
                                        tint = AppTheme.cardBackground,
                                        modifier = Modifier.size(getDp(16f))
                                    )
                                    Text(
                                        text = stringResource(R.string.mark_all_read),
                                        color = AppTheme.cardBackground,
                                        fontSize = getSp(12f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    items(
                        items = unreadInCurrentPage,
                        key = { it.id }
                    ) { notification ->
                        NotificationCard(
                            notification = notification,
                            onClick = { onNotificationClick(notification) },
                            onMarkAsRead = { onMarkAsRead(notification.id) }
                        )
                    }
                }

                // Read section
                val readInCurrentPage = uiState.receivedNotifications.filter { it.readStatus }
                if (readInCurrentPage.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(getDp(8f)))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleReadNotifications() }
                                .padding(vertical = getDp(8f)),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.read_text) + " (${readInCurrentPage.size})",
                                fontSize = getSp(18f),
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.textSecondary
                            )

                            Icon(
                                if (showReadNotifications) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (showReadNotifications) stringResource(R.string.hide_text) else stringResource(R.string.show_text),
                                tint = AppTheme.textSecondary
                            )
                        }
                    }

                    if (showReadNotifications) {
                        items(
                            items = readInCurrentPage,
                            key = { it.id }
                        ) { notification ->
                            NotificationCard(
                                notification = notification,
                                onClick = { onNotificationClick(notification) },
                                onMarkAsRead = { } // Already read
                            )
                        }
                    }
                }
            }

            // Pagination at bottom
            if (pagination.totalPages > 1) {
                PaginationComponent(
                    paginationState = pagination,
                    onPageChange = onPageChange,
                    modifier = Modifier.padding(getDp(16f))
                )
            }
        }
    }
}

@Composable
private fun SentNotificationsTab(
    sentNotifications: List<NotificationUiState>,
    pagination: com.ashtonckj.twogetherwithme.feature_notification.ui.components.PaginationState,
    onNotificationClick: (NotificationUiState) -> Unit,
    onPageChange: (Int) -> Unit
) {
    if (sentNotifications.isEmpty()) {
        EmptyNotificationsState(
            icon = Icons.Default.Send,
            title = stringResource(R.string.no_sent_notifications_title),
            subtitle = stringResource(R.string.no_sent_notifications_subtitle)
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pagination at top
            if (pagination.totalPages > 1) {
                PaginationComponent(
                    paginationState = pagination,
                    onPageChange = onPageChange,
                    modifier = Modifier.padding(getDp(16f))
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(getDp(16f)),
                verticalArrangement = Arrangement.spacedBy(getDp(8f))
            ) {
                items(
                    items = sentNotifications,
                    key = { it.id }
                ) { notification ->
                    SentNotificationCard(
                        notification = notification,
                        onClick = { onNotificationClick(notification) }
                    )
                }
            }

            // Pagination at bottom
            if (pagination.totalPages > 1) {
                PaginationComponent(
                    paginationState = pagination,
                    onPageChange = onPageChange,
                    modifier = Modifier.padding(getDp(16f))
                )
            }
        }
    }
}

@Composable
private fun EmptyNotificationsState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(getDp(32f)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = AppTheme.secondary.copy(alpha = 0.1f),
            shape = CircleShape,
            modifier = Modifier.size(getDp(120f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = AppTheme.secondary,
                    modifier = Modifier.size(getDp(60f))
                )
            }
        }

        Spacer(modifier = Modifier.height(getDp(24f)))

        Text(
            text = title,
            fontSize = getSp(24f),
            fontWeight = FontWeight.Bold,
            color = AppTheme.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(getDp(8f)))

        Text(
            text = subtitle,
            fontSize = getSp(16f),
            color = AppTheme.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NotificationCard(
    notification: NotificationUiState,
    onClick: () -> Unit,
    onMarkAsRead: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (notification.readStatus)
                AppTheme.cardBackground
            else
                AppTheme.appointmentBackground
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (notification.readStatus) 1.dp else 3.dp
        ),
        border = if (!notification.readStatus)
            BorderStroke(1.dp, AppTheme.secondary.copy(alpha = 0.3f))
        else null
    ) {
        Row(
            modifier = Modifier.padding(getDp(16f)),
            horizontalArrangement = Arrangement.spacedBy(getDp(12f))
        ) {
            // Notification icon
            Surface(
                color = getNotificationBackground(notification.type),
                shape = CircleShape,
                modifier = Modifier.size(getDp(44f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = getNotificationIcon(notification.type),
                        contentDescription = null,
                        tint = getNotificationTextColor(notification.type),
                        modifier = Modifier.size(getDp(22f))
                    )
                }
            }

            // Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(getDp(4f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = notification.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.textPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!notification.readStatus) {
                        Surface(
                            color = AppTheme.accent,
                            shape = CircleShape,
                            modifier = Modifier.size(getDp(8f))
                        ) {}
                    }
                }

                Text(
                    text = notification.message,
                    fontSize = 14.sp,
                    color = AppTheme.textSecondary,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimestamp(notification.timestamp),
                        fontSize = 12.sp,
                        color = AppTheme.textSecondary.copy(alpha = 0.7f)
                    )

                    if (notification.canMarkAsRead) {
                        TextButton(
                            onClick = {
                                // This will trigger immediate UI update
                                onMarkAsRead()
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = AppTheme.secondary
                            ),
                            contentPadding = PaddingValues(horizontal = getDp(8f), vertical = getDp(4f))
                        ) {
                            Text(
                                text = stringResource(R.string.mark_as_read),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else if (notification.readStatus) {
                        Text(
                            text = stringResource(R.string.read_text),
                            fontSize = 11.sp,
                            color = AppTheme.textSecondary.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SentNotificationCard(
    notification: NotificationUiState,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.cardBackground
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, AppTheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(getDp(16f)),
            horizontalArrangement = Arrangement.spacedBy(getDp(12f))
        ) {
            // Sent icon
            Surface(
                color = AppTheme.primary.copy(alpha = 0.1f),
                shape = CircleShape,
                modifier = Modifier.size(getDp(44f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = AppTheme.primary,
                        modifier = Modifier.size(getDp(22f))
                    )
                }
            }

            // Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(getDp(4f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = notification.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.textPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Surface(
                        color = if (notification.readStatus) AppTheme.textSecondary.copy(alpha = 0.1f) else AppTheme.accent.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (notification.readStatus) stringResource(R.string.read_text) else stringResource(R.string.unread_text),
                            fontSize = 10.sp,
                            color = if (notification.readStatus) AppTheme.textSecondary else AppTheme.accent,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = getDp(6f), vertical = getDp(2f))
                        )
                    }
                }

                Text(
                    text = notification.message,
                    fontSize = 14.sp,
                    color = AppTheme.textSecondary,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimestamp(notification.timestamp),
                        fontSize = 12.sp,
                        color = AppTheme.textSecondary.copy(alpha = 0.7f)
                    )

                    if (notification.readStatus && notification.readAt != null) {
                        Text(
                            text = "Read " + formatTimestamp(notification.readAt),
                            fontSize = 11.sp,
                            color = AppTheme.textSecondary.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationDetailDialog(
    notification: NotificationUiState,
    onDismiss: () -> Unit,
    onMarkAsRead: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppTheme.cardBackground,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(getDp(12f))
            ) {
                Surface(
                    color = getNotificationBackground(notification.type),
                    shape = CircleShape,
                    modifier = Modifier.size(getDp(40f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = getNotificationIcon(notification.type),
                            contentDescription = null,
                            tint = getNotificationTextColor(notification.type),
                            modifier = Modifier.size(getDp(20f))
                        )
                    }
                }
                Text(
                    notification.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.textPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(getDp(12f))) {
                Text(
                    text = notification.message,
                    fontSize = 15.sp,
                    color = AppTheme.textSecondary,
                    lineHeight = 20.sp
                )

                HorizontalDivider(
                    Modifier,
                    DividerDefaults.Thickness,
                    color = AppTheme.border.copy(alpha = 0.5f)
                )

                // Show sender/receiver info
                if (notification.isSentByCurrentUser) {
                    Text(
                        text = "Sent to: ${notification.receiverPhone}",
                        fontSize = 13.sp,
                        color = AppTheme.textSecondary.copy(alpha = 0.8f)
                    )
                } else {
                    Text(
                        text = "From: ${notification.senderPhone}",
                        fontSize = 13.sp,
                        color = AppTheme.textSecondary.copy(alpha = 0.8f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (notification.isSentByCurrentUser) {
                            "Sent: " + formatFullTimestamp(notification.timestamp)
                        } else {
                            "Received: " + formatFullTimestamp(notification.timestamp)
                        },
                        fontSize = 13.sp,
                        color = AppTheme.textSecondary.copy(alpha = 0.8f)
                    )

                    Surface(
                        color = if (notification.readStatus)
                            AppTheme.textSecondary.copy(alpha = 0.1f)
                        else
                            AppTheme.accent.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (notification.readStatus) stringResource(R.string.read_text) else stringResource(R.string.new_text),
                            fontSize = 11.sp,
                            color = if (notification.readStatus)
                                AppTheme.textSecondary
                            else
                                AppTheme.accent,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = getDp(8f), vertical = getDp(4f))
                        )
                    }
                }

                // Additional details based on type
                when (notification.type) {
                    "medication" -> {
                        Surface(
                            color = AppTheme.medicationBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(getDp(12f)),
                                verticalArrangement = Arrangement.spacedBy(getDp(4f))
                            ) {
                                Text(
                                    text = stringResource(R.string.medication_reminder_title),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.medicationText
                                )
                                Text(
                                    text = stringResource(R.string.medication_reminder_subtitle),
                                    fontSize = 12.sp,
                                    color = AppTheme.medicationText.copy(alpha = 0.8f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                    "appointment" -> {
                        Surface(
                            color = AppTheme.appointmentBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(getDp(12f)),
                                verticalArrangement = Arrangement.spacedBy(getDp(4f))
                            ) {
                                Text(
                                    text = stringResource(R.string.appointment_card_details),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.appointmentText
                                )
                                Text(
                                    text = stringResource(R.string.appointment_subtitle),
                                    fontSize = 12.sp,
                                    color = AppTheme.appointmentText.copy(alpha = 0.8f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                    else -> {
                        // No additional details for general notifications
                    }
                }
            }
        },
        confirmButton = {
            if (notification.canMarkAsRead) {
                Button(
                    onClick = onMarkAsRead,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.accent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(getDp(6f))
                    ) {
                        Icon(
                            Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = AppTheme.cardBackground,
                            modifier = Modifier.size(getDp(16f))
                        )
                        Text(
                            stringResource(R.string.mark_as_read),
                            color = AppTheme.cardBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.qr_code_dialog_icon_close),
                        color = AppTheme.cardBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        dismissButton = {
            if (notification.canMarkAsRead) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AppTheme.textSecondary
                    )
                ) {
                    Text(
                        text = stringResource(R.string.qr_code_dialog_icon_close),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    )
}

// Helper functions for timestamp formatting
private fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        diff < 604800_000 -> "${diff / 86400_000}d ago"
        else -> {
            val date = Date(timestamp)
            SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
        }
    }
}

private fun formatFullTimestamp(timestamp: Long): String {
    val date = Date(timestamp)
    return SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault()).format(date)
}