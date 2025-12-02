package com.ashtonckj.twogetherwithme.core.ui.sidebar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.theme.ThemeManager
import com.ashtonckj.twogetherwithme.core.ui.theme.UserType
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun DrawerWrapper(
    onDrawerItemClick: (SideBarItemUiState) -> Unit = {},
    enableSwipeGesture: Boolean = true,
    content: @Composable (drawerState: DrawerState, scope: CoroutineScope) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var gesturesEnabled by remember { mutableStateOf(false) }

    val userType by ThemeManager.currentUserType.collectAsState()

    val sideBarConfig = when (userType) {
        UserType.ELDERLY -> SideBarConfigurations.getElderlySideBarConfig()
        UserType.CHILDREN -> SideBarConfigurations.getChildrenSideBarConfig()
    }

    val sideBarItems = when (userType) {
        UserType.ELDERLY -> SideBarProvider.elderlySideBarItemUiState
        UserType.CHILDREN -> SideBarProvider.childrenSideBarItemUiState
    }

    LaunchedEffect(drawerState.currentValue) {
        gesturesEnabled = drawerState.isOpen
    }

    Box {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = gesturesEnabled,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxHeight(),
                    windowInsets = WindowInsets(0)
                ) {
                    SideBarDrawerHeader(
                        drawerState = drawerState,
                        scope = scope,
                        config = sideBarConfig
                    )
                    SideBarDrawerBody(
                        items = sideBarItems,
                        onItemClick = { item ->
                            scope.launch {
                                drawerState.close()
                            }
                            onDrawerItemClick(item)
                        }
                    )
                }
            }
        ) {
            Box {
                // Content goes here (TopBar, main content, etc.)
                content(drawerState, scope)

                // Swipe gesture area (only show when drawer is closed and gesture is enabled)
                if (drawerState.isClosed && enableSwipeGesture) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(getDp(16f))
                            .pointerInput(Unit) {
                                var totalDragX = 0f
                                detectDragGestures(
                                    onDragStart = { totalDragX = 0f },
                                    onDrag = { change, dragAmount ->
                                        totalDragX += dragAmount.x
                                        if (totalDragX > 6f && drawerState.isClosed) {
                                            scope.launch { drawerState.open() }
                                        }
                                    }
                                )
                            }
                    )
                }
            }
        }
    }
}

@Composable
fun SideBarDrawerHeader(
    drawerState: DrawerState,
    scope: CoroutineScope,
    config: SideBarConfig
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        AppTheme.topBarBackground,
                        AppTheme.topBarBackground.copy(alpha = 0.8f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = {
                scope.launch {
                    drawerState.close()
                }
            },
            modifier = Modifier
                .padding(top = getDp(40f), bottom = getDp(10f), start = getDp(10f), end = getDp(10f))
                .align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.qr_code_dialog_icon_close),
                tint = AppTheme.topBarText,
                modifier = Modifier.size(getDp(28f))
            )
        }

        Column(
            modifier = Modifier.padding(top = getDp(60f), bottom = getDp(40f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        AppTheme.topBarText.copy(alpha = 0.2f),
                        CircleShape
                    )
                    .border(
                        width = getDp(3f),
                        color = AppTheme.topBarText.copy(alpha = 0.3f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = config.icon ?: Icons.Default.Person,
                    contentDescription = stringResource(R.string.profile_img),
                    tint = AppTheme.topBarText,
                    modifier = Modifier.size(getDp(50f))
                )
            }

            Spacer(modifier = Modifier.height(getDp(20f)))

            Text(
                text = config.headerSubtitle,
                color = AppTheme.topBarText,
                fontSize = getSp(16f),
                fontWeight = FontWeight.Medium
            )

            Text(
                text = config.headerTitle,
                color = AppTheme.topBarText,
                fontSize = getSp(20f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SideBarDrawerBody(
    items: List<SideBarItemUiState>,
    modifier: Modifier = Modifier,
    onItemClick: (SideBarItemUiState) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.screenBackground)
    ) {
        LazyColumn(
            modifier = Modifier.padding(top = getDp(24f)),
            verticalArrangement = Arrangement.spacedBy(getDp(8f))
        ) {
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = getDp(16f))
                        .clickable { onItemClick(item) },
                    colors = CardDefaults.cardColors(
                        containerColor = AppTheme.cardBackground
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = getDp(20f), vertical = getDp(16f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(getDp(40f))
                                .background(
                                    AppTheme.primary.copy(alpha = 0.1f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.contentDescription,
                                tint = AppTheme.primary,
                                modifier = Modifier.size(getDp(22f))
                            )
                        }
                        Spacer(modifier = Modifier.width(getDp(16f)))
                        Text(
                            text = item.title,
                            fontSize = getSp(18f),
                            fontWeight = FontWeight.Medium,
                            color = AppTheme.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.navigate_text),
                            tint = AppTheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(getDp(20f))
                        )
                    }
                }
            }

            // Enhanced logout section
            item {
                Spacer(modifier = Modifier.height(getDp(24f)))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = getDp(32f)),
                    thickness = 1.dp,
                    color = AppTheme.border
                )
                Spacer(modifier = Modifier.height(getDp(16f)))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = getDp(16f))
                        .clickable {
                            // Create logout item and call onItemClick
                            val logoutItem = SideBarItemUiState(
                                id = "logout",
                                title = "Logout",
                                contentDescription = "Logout",
                                icon = Icons.AutoMirrored.Filled.ExitToApp
                            )
                            onItemClick(logoutItem)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = AppTheme.error.copy(alpha = 0.05f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = AppTheme.error.copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = getDp(20f), vertical = getDp(16f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(getDp(40f))
                                .background(
                                    AppTheme.error.copy(alpha = 0.1f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(R.string.logout),
                                tint = AppTheme.error,
                                modifier = Modifier.size(getDp(22f))
                            )
                        }
                        Spacer(modifier = Modifier.width(getDp(16f)))
                        Text(
                            text = stringResource(R.string.logout),
                            fontSize = getSp(18f),
                            color = AppTheme.error,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(getDp(24f)))
            }
        }
    }
}