package com.ashtonckj.twogetherwithme.feature_emergency.ui.screen

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.feature_emergency.ui.viewmodel.EmergencyViewModel
import com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.delay
import androidx.core.net.toUri

@Composable
fun EmergencyScreen(
    onCancel: () -> Unit,
    onConfirmEmergency: () -> Unit,
    profileViewModel: ProfileViewModel,
    emergencyViewModel: EmergencyViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val uiState by emergencyViewModel.uiState.collectAsState()
    val profileUiState by profileViewModel.uiState.collectAsState()

    var cancelHoldProgress by remember { mutableStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableStateOf(10) }
    var showExitDialog by remember { mutableStateOf(false) }

    // Load current user profile on screen entry
    LaunchedEffect(Unit) {
        profileViewModel.loadCurrentUserProfile()
    }

    // Show loading state while profile is being loaded
    if (profileUiState.isLoading || profileUiState.currentProfile == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFD32F2F)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    // At this point, currentProfile is guaranteed to be non-null
    val profile = profileUiState.currentProfile!!
    val callerPhone = profile.phone
    val recipientPhone = profile.linkedAccountPhone
    val isLinkedMutual = profileUiState.linkedAccountStatus.first
    val callerName = profile.name

    // Validate linked account exists
    if (recipientPhone.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFD32F2F)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "No Linked Account",
                    tint = Color.White,
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "No Linked Account",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Please link an account before using emergency services",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    )
                ) {
                    Text("Go Back", color = Color(0xFFD32F2F))
                }
            }
        }
        return
    }

    // Warn if not mutually linked
    LaunchedEffect(isLinkedMutual) {
        if (!isLinkedMutual) {
            Toast.makeText(
                context,
                "Warning: Link is not mutual. Emergency notification may not work properly.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Handle error display
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            delay(3000)
            emergencyViewModel.clearError()
        }
    }

    // Handle successful notification
    LaunchedEffect(uiState.isNotificationSent) {
        if (uiState.isNotificationSent) {
            Toast.makeText(context, "✅ Emergency notification sent!", Toast.LENGTH_LONG).show()
        }
    }

    // Back button confirmation dialog
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.emergency_exit_dialog_title),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )
            },
            text = {
                Text(stringResource(R.string.emergency_exit_dialog_text))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        emergencyViewModel.resetState()
                        onCancel()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F)
                    )
                ) {
                    Text(stringResource(R.string.emergency_exit_button), color = Color.White)
                }
            },
            dismissButton = {
                Button(
                    onClick = { showExitDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Gray
                    )
                ) {
                    Text(stringResource(R.string.emergency_stay_button), color = Color.White)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Handle back button with confirmation
    DisposableEffect(Unit) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitDialog = true
                vibrateOnce(context, 200)
            }
        }

        activity.onBackPressedDispatcher.addCallback(callback)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            activity.setShowWhenLocked(true)
            activity.setTurnScreenOn(true)
            val keyguardManager = activity.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(activity, null)
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }

        onDispose {
            callback.remove()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                activity.setShowWhenLocked(false)
                activity.setTurnScreenOn(false)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
            }
        }
    }

    // Countdown timer - pauses when holding cancel button or dialog is open
    LaunchedEffect(timeRemaining, isHolding, showExitDialog) {
        if (!isHolding && !showExitDialog && timeRemaining > 0) {
            delay(1000)
            timeRemaining--
            if (timeRemaining == 0) {
                Log.d("EmergencyScreen", "Emergency triggered: $callerPhone -> $recipientPhone")

                // Send emergency notification via ViewModel
                emergencyViewModel.sendEmergencyNotification(
                    elderlyPhone = callerPhone,
                    childrenPhone = recipientPhone
                )

                // Trigger other emergency actions (WhatsApp, calls, etc.)
                triggerEmergencyActions(context, recipientPhone)
                onConfirmEmergency()
            }
        }
    }

    // Handle cancel button hold progress
    LaunchedEffect(isHolding) {
        while (isHolding && cancelHoldProgress < 1f) {
            delay(50)
            cancelHoldProgress += 0.033f
            if (cancelHoldProgress >= 1f) {
                emergencyViewModel.resetState()
                onCancel()
                break
            }
        }

        if (!isHolding) {
            while (cancelHoldProgress > 0f) {
                delay(20)
                cancelHoldProgress -= 0.1f
                if (cancelHoldProgress < 0f) cancelHoldProgress = 0f
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFD32F2F)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(getDp(32f))
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = stringResource(R.string.emergency_title),
                tint = Color.White,
                modifier = Modifier.size(getDp(120f))
            )

            Spacer(modifier = Modifier.height(getDp(32f)))

            Text(
                text = stringResource(R.string.emergency_title),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(getDp(16f)))

            Text(
                text = stringResource(R.string.emergency_subtitle),
                fontSize = 20.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(getDp(8f)))

            Text(
                text = stringResource(R.string.emergency_text) + " $timeRemaining " + stringResource(R.string.emergency_time),
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            if (uiState.isLoading) {
                Spacer(modifier = Modifier.height(getDp(8f)))
                Text(
                    text = "Sending emergency notification...",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            } else if (uiState.isNotificationSent) {
                Spacer(modifier = Modifier.height(getDp(8f)))
                Text(
                    text = "✅ Emergency notification sent!",
                    fontSize = 14.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(getDp(64f)))

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isHolding = true
                                vibrateOnce(context, 100)
                                tryAwaitRelease()
                                isHolding = false
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = cancelHoldProgress,
                    modifier = Modifier.size(180.dp),
                    color = Color.White,
                    strokeWidth = 8.dp
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cancel_button),
                        tint = Color.White,
                        modifier = Modifier.size(getDp(48f))
                    )

                    Spacer(modifier = Modifier.height(getDp(8f)))

                    Text(
                        text = if (isHolding) stringResource(R.string.emergency_keep_holding) else stringResource(R.string.emergency_hold_to_cancel),
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(getDp(32f)))

            Text(
                text = stringResource(R.string.emergency_hold_3_seconds),
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = getDp(16f))
            )
        }
    }
}

// Helper function to get vibrator with proper API level handling
fun getVibrator(context: Context): Vibrator {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // API 31+ - Use VibratorManager
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        // API 30 and below - Use deprecated VIBRATOR_SERVICE
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
}

// Helper function to vibrate safely
fun vibrateOnce(context: Context, duration: Long = 200, amplitude: Int = VibrationEffect.DEFAULT_AMPLITUDE) {
    try {
        val vibrator = getVibrator(context)
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
        }
    } catch (e: Exception) {
        // Silently handle vibration errors - not critical for app functionality
    }
}

// Emergency actions function
fun triggerEmergencyActions(
    context: Context,
    childrenPhoneNumber: String
) {
    // 🔧 TESTING SECTION - EASY TO REMOVE/MODIFY

    // Replace these test numbers with real ones from Firestore in production
    val hospitalNumber = "999" // This would come from Firestore

    // TEST WhatsApp Call to friend (REMOVE THIS BLOCK IN PRODUCTION)
    try {
        openWhatsAppCall(context, childrenPhoneNumber)
        Toast.makeText(context, "📞 TEST: WhatsApp call opened to friend", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "❌ WhatsApp call failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }

    // END OF TESTING SECTION


    // 1. Send WhatsApp message to child (free)
    try {
        sendWhatsAppMessage(
            context,
            childrenPhoneNumber,
            "🚨 EMERGENCY ALERT 🚨\n\nYour elderly family member needs IMMEDIATE assistance! Please check on them right now and call for help if needed.\n\nThis is an automated emergency message from WithMe app."
        )
        Toast.makeText(context, "✅ WhatsApp message opened for child", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "❌ WhatsApp message failed", Toast.LENGTH_SHORT).show()
    }

    // 2. Hospital call (demo with toast)
    Toast.makeText(context, "✅ Emergency call would be made to hospital: $hospitalNumber", Toast.LENGTH_LONG).show()

    // Uncomment below for actual hospital call (use with caution!)
    // try {
    //     makePhoneCall(context, hospitalNumber)
    // } catch (e: Exception) {
    //     Toast.makeText(context, "❌ Hospital call failed", Toast.LENGTH_SHORT).show()
    // }
}

// WhatsApp message function
fun sendWhatsAppMessage(context: Context, phoneNumber: String, message: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = "https://api.whatsapp.com/send?phone=$phoneNumber&text=${Uri.encode(message)}".toUri()
            setPackage("com.whatsapp")
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback to WhatsApp web if app not installed
        val webIntent = Intent(Intent.ACTION_VIEW).apply {
            data = "https://web.whatsapp.com/send?phone=$phoneNumber&text=${Uri.encode(message)}".toUri()
        }
        context.startActivity(webIntent)
    }
}

// WhatsApp call function
fun openWhatsAppCall(context: Context, phoneNumber: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = "https://api.whatsapp.com/send?phone=$phoneNumber".toUri()
            setPackage("com.whatsapp")
        }
        context.startActivity(intent)

        // Show instructions to user
        Toast.makeText(context, "📞 Tap the call button in WhatsApp to start emergency call", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        throw e
    }
}

// Regular phone call function (for future use)
fun makePhoneCall(context: Context, phoneNumber: String) {
    try {
        val callIntent = Intent(Intent.ACTION_CALL).apply {
            data = "tel:$phoneNumber".toUri()
        }
        context.startActivity(callIntent)
    } catch (e: Exception) {
        // Fallback to dial if CALL_PHONE permission is not granted
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            data = "tel:$phoneNumber".toUri()
        }
        context.startActivity(dialIntent)
    }
}