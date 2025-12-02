package com.ashtonckj.twogetherwithme.feature_profile.ui.screen

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.navigation.ScreenNavigation
import com.ashtonckj.twogetherwithme.core.ui.sidebar.DrawerWrapper
import com.ashtonckj.twogetherwithme.core.ui.sidebar.SideBarProvider.handleDrawerNavigation
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBar
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBarConfigurations
import com.ashtonckj.twogetherwithme.feature_notification.ui.viewmodel.NotificationViewModel
import com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel,
    notificationViewModel: NotificationViewModel
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    val currentRoute = navController.currentDestination?.route

    // Load current user's profile when screen opens
    LaunchedEffect(Unit) {
        profileViewModel.loadCurrentUserProfile()
    }

    val profile = uiState.currentProfile

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            profileViewModel.clearError()
        }
    }

    DrawerWrapper(
        onDrawerItemClick = { item ->
            handleDrawerNavigation(item, navController, currentRoute)
        },
        enableSwipeGesture = true
    ) { drawerState, scope ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.screenBackground)
        ) {
            TopBar(
                config = TopBarConfigurations.getProfileMainTopBarConfig(),
                notificationViewModel = notificationViewModel,
                onLeftIconClick = {
                    scope.launch {
                        drawerState.open()
                    }
                },
                onRightIconClick = {
                    navController.navigate(ScreenNavigation.Notification.route)
                }
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppTheme.primary)
                }
                return@DrawerWrapper
            }

            if (profile == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Profile not found", color = AppTheme.textSecondary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }) {
                            Text("Back to Login")
                        }
                    }
                }
                return@DrawerWrapper
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppTheme.screenBackground)
            ) {
                // Header with profile image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppTheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 32.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.size(100.dp),
                            shape = CircleShape,
                            color = Color.White
                        ) {
                            Image(
                                painter = painterResource(R.drawable.default_profile),
                                contentDescription = "Profile",
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            profile.name.ifEmpty { "User" },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            profile.phone,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    ProfileMenuItem(
                        icon = Icons.Default.Person,
                        title = "Personal Information",
                        iconTint = AppTheme.primary,
                        onClick = { navController.navigate(ScreenNavigation.ProfileInfo.route) }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.Edit,
                        title = "Edit Profile",
                        iconTint = AppTheme.primary,
                        onClick = { navController.navigate(ScreenNavigation.EditProfile.route) }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.Lock,
                        title = "Change Password",
                        iconTint = AppTheme.primary,
                        onClick = { navController.navigate(ScreenNavigation.ChangePassword.route) }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.Link,
                        title = "Linked Account",
                        iconTint = AppTheme.primary,
                        onClick = { navController.navigate(ScreenNavigation.LinkedAccount.route) }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    ProfileMenuItem(
                        icon = Icons.Default.Delete,
                        title = "Delete Account",
                        iconTint = AppTheme.error,
                        textColor = AppTheme.error,
                        onClick = { showDeleteDialog = true }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.ExitToApp,
                        title = "Logout",
                        iconTint = AppTheme.error,
                        textColor = AppTheme.error,
                        onClick = {
                            profileViewModel.logout()
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account") },
            text = { Text("Are you sure you want to delete your account? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        profile?.let {
                            profileViewModel.deleteProfile(it.phone)
                        }
                        showDeleteDialog = false
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppTheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    iconTint: Color,
    textColor: Color = AppTheme.textPrimary,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.cardBackground
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                fontSize = 16.sp,
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = AppTheme.textSecondary
            )
        }
    }
}