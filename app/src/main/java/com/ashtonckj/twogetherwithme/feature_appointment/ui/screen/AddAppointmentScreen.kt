package com.ashtonckj.twogetherwithme.feature_appointment.ui.screen

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.theme.ThemeManager
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBar
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBarConfigurations
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentEntity
import com.ashtonckj.twogetherwithme.feature_appointment.domain.model.AppointmentStatus
import com.ashtonckj.twogetherwithme.feature_appointment.ui.viewmodel.AddAppointmentViewModel
import com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAppointmentScreen(
    navController: NavController,
    isRebook: Boolean = false,
    hospital: String = "",
    medicalSpeciality: String = "",
    doctorName: String = "",
    originalAppointmentId: String? = null,
    originalScheduledAt: Long? = null,
    originalNotes: String? = null,
    addAppointmentViewModel: AddAppointmentViewModel,
    profileViewModel: ProfileViewModel
) {
    val uiState by addAppointmentViewModel.uiState.collectAsStateWithLifecycle()
    val profileUiState by profileViewModel.uiState.collectAsState()
    val sessionManager = addAppointmentViewModel.sessionManager

    // Extract phone numbers and determine roles
    val currentPhone = sessionManager.getCurrentPhoneNumber() ?: ""
    val linkedPhone = sessionManager.getLinkedPhoneNumber() ?: ""
    val isCurrentUserChild = sessionManager.isChildren()

    // Determine child and elderly phones based on user type
    val childPhone = if (isCurrentUserChild) currentPhone else linkedPhone
    val elderlyPhone = if (isCurrentUserChild) linkedPhone else currentPhone

    val profileImageKey = profileUiState.currentProfile?.profileImageKey
    val profileName = profileUiState.currentProfile?.name ?: ""

    if (currentPhone.isEmpty() || linkedPhone.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = AppTheme.primary)
                Spacer(modifier = Modifier.height(getDp(16f)))
                Text("Loading profile...", color = AppTheme.textSecondary)
            }
        }
        return
    }

    // Form fields
    var selectedHospital by remember { mutableStateOf(hospital) }
    var selectedSpecialty by remember { mutableStateOf(medicalSpeciality) }
    var selectedDoctor by remember { mutableStateOf(doctorName) }
    var selectedDateTime by remember { mutableStateOf<LocalDateTime?>(null) }
    var additionalNotes by remember { mutableStateOf(originalNotes ?: "") }
    var showDateTimePicker by remember { mutableStateOf(false) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }

    // Check if form has been modified
    val hasFormData = selectedHospital.isNotBlank() ||
            selectedSpecialty.isNotBlank() ||
            selectedDateTime != null ||
            additionalNotes.isNotBlank()

    var showConfirmDialog by remember { mutableStateOf(false) }
    var appointmentToConfirm by remember { mutableStateOf<AppointmentEntity?>(null) }

    // Load profile on screen entry
    LaunchedEffect(Unit) {
        profileViewModel.loadCurrentUserProfile()
        delay(500)
    }

    LaunchedEffect(Unit) {
        Log.d("AddAppointmentScreen", "=== SCREEN LOADED ===")
        Log.d("AddAppointmentScreen", "Current user: $currentPhone")
        Log.d("AddAppointmentScreen", "Linked user: $linkedPhone")
        Log.d("AddAppointmentScreen", "Child phone: $childPhone")
        Log.d("AddAppointmentScreen", "Elderly phone: $elderlyPhone")
    }

    // Handle hardware back button
    BackHandler {
        if (hasFormData) {
            showExitConfirmDialog = true
        } else {
            navController.navigateUp()
        }
    }

    // Handle navigation after successful appointment creation
    LaunchedEffect(uiState.isSuccess) {
        Log.d("AddAppointmentScreen", "isSuccess changed to: ${uiState.isSuccess}")
        if (uiState.isSuccess) {
            Log.d("AddAppointmentScreen", "Navigating back...")
            navController.navigateUp()
            addAppointmentViewModel.clearState()
        }
    }

    val userType by ThemeManager.currentUserType.collectAsState()

    val topBarConfig = when (isRebook) {
        true -> TopBarConfigurations.getChildrenRebookAppointmentTopBarConfig()
        false -> TopBarConfigurations.getChildrenAddAppointmentTopBarConfig()
    }

    Scaffold(
        containerColor = AppTheme.screenBackground,
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                TopBar(
                    config = topBarConfig,
                    onLeftIconClick = {
                        if (hasFormData) {
                            showExitConfirmDialog = true
                        } else {
                            navController.navigateUp()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(getDp(16f)))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = getDp(16f))
                ) {
                    // Rebook Banner (only show if rebooking)
                    if (isRebook) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFF6B6B).copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(getDp(16f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = stringResource(R.string.appointment_rebook_button),
                                        tint = Color(0xFFFF6B6B),
                                        modifier = Modifier.size(getDp(24f))
                                    )
                                    Spacer(modifier = Modifier.width(getDp(12f)))
                                    Text(
                                        text = stringResource(R.string.add_appointment_rebooking_appointment),
                                        fontSize = getSp(18f),
                                        fontWeight = FontWeight.Bold,
                                        color = AppTheme.error
                                    )
                                }
                                Spacer(modifier = Modifier.height(getDp(8f)))
                                Text(
                                    text = stringResource(R.string.add_appointment_rebook_banner_subtitle),
                                    fontSize = getSp(16f),
                                    color = AppTheme.error
                                )

                                Spacer(modifier = Modifier.height(getDp(12f)))

                                Text(
                                    text = stringResource(R.string.add_appointment_rebook_banner_original_title),
                                    fontSize = getSp(16f),
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.textPrimary
                                )

                                Spacer(modifier = Modifier.height(getDp(4f)))

                                originalScheduledAt?.let { scheduledTime ->
                                    val originalDateTime = LocalDateTime.ofInstant(
                                        Instant.ofEpochMilli(scheduledTime),
                                        ZoneId.systemDefault()
                                    )
                                    Text(
                                        text = originalDateTime.format(
                                            DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a")
                                        ),
                                        fontSize = getSp(16f),
                                        fontWeight = FontWeight.Bold,
                                        color = AppTheme.error.copy(alpha = 0.7f)
                                    )
                                }

                                Text(
                                    text = "$hospital - $medicalSpeciality",
                                    fontSize = getSp(16f),
                                    color = AppTheme.textSecondary
                                )

                                if (doctorName.isNotBlank()) {
                                    Text(
                                        text = doctorName,
                                        fontSize = getSp(16f),
                                        color = AppTheme.textSecondary.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(getDp(20f)))
                    }

                    // Patient Profile Section
                    Card(
                        modifier = Modifier
                            .padding(horizontal = getDp(32f))
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = AppTheme.cardBackground
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(getDp(20f)),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProfileImage(
                                imageUrl = profileImageKey,
                                isChildrenAccount = true,
                                size = 80.dp,
                                borderWidth = 3.dp,
                                screenBackground = AppTheme.cardBackground
                            )

                            Spacer(modifier = Modifier.height(getDp(10f)))

                            Text(
                                text = profileName.ifBlank { stringResource(R.string.add_appointment_patient_name) },
                                fontSize = getSp(20f),
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.textPrimary
                            )

                            Text(
                                text = linkedPhone.ifBlank { stringResource(R.string.add_appointment_elderly_phone) },
                                fontSize = getSp(16f),
                                color = AppTheme.textSecondary
                            )

                            Text(
                                text = if (isRebook) stringResource(R.string.add_appointment_rebooking_appointment) else stringResource(R.string.add_appointment_new_appointment),
                                fontSize = getSp(16f),
                                color = if (isRebook) AppTheme.error else AppTheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(getDp(16f)))

                    // Form Section
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = getDp(16f)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = AppTheme.cardBackground
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(getDp(20f))
                        ) {
                            Text(
                                text = stringResource(R.string.appointment_card_details),
                                fontSize = getSp(18f),
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.textPrimary
                            )

                            Spacer(modifier = Modifier.height(getDp(16f)))

                            Button(
                                onClick = { showDateTimePicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedDateTime != null)
                                        AppTheme.primary else AppTheme.dateTimeColor
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = stringResource(R.string.add_appointment_select_date_and_time),
                                    modifier = Modifier.size(getDp(20f))
                                )
                                Spacer(modifier = Modifier.width(getDp(8f)))
                                Text(
                                    text = selectedDateTime?.format(
                                        DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a")
                                    ) ?: stringResource(R.string.add_appointment_select_date_and_time),
                                    fontSize = getSp(16f)
                                )
                            }

                            Spacer(modifier = Modifier.height(getDp(16f)))

                            OutlinedTextField(
                                value = selectedHospital,
                                onValueChange = { selectedHospital = it },
                                label = { Text(stringResource(R.string.appointment_text_hospital)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.LocalHospital,
                                        contentDescription = stringResource(R.string.appointment_text_hospital)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppTheme.primary,
                                    focusedLabelColor = AppTheme.primary
                                ),
                                singleLine = true,
                                readOnly = isRebook && hospital.isNotBlank(),
                                enabled = !(isRebook && hospital.isNotBlank())
                            )

                            Spacer(modifier = Modifier.height(getDp(16f)))

                            OutlinedTextField(
                                value = selectedSpecialty,
                                onValueChange = { selectedSpecialty = it },
                                label = { Text(stringResource(R.string.appointment_text_speciality)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.MedicalServices,
                                        contentDescription = stringResource(R.string.appointment_text_speciality)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppTheme.primary,
                                    focusedLabelColor = AppTheme.primary
                                ),
                                singleLine = true,
                                readOnly = isRebook && medicalSpeciality.isNotBlank(),
                                enabled = !(isRebook && medicalSpeciality.isNotBlank())
                            )

                            Spacer(modifier = Modifier.height(getDp(16f)))

                            OutlinedTextField(
                                value = selectedDoctor,
                                onValueChange = { selectedDoctor = it },
                                label = { Text(stringResource(R.string.appointment_text_doctor_name)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = stringResource(R.string.appointment_text_doctor_name)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppTheme.primary,
                                    focusedLabelColor = AppTheme.primary
                                ),
                                singleLine = true,
                                readOnly = isRebook && doctorName.isNotBlank(),
                                enabled = !(isRebook && doctorName.isNotBlank())
                            )

                            Spacer(modifier = Modifier.height(getDp(16f)))

                            OutlinedTextField(
                                value = additionalNotes,
                                onValueChange = { additionalNotes = it },
                                label = { Text(stringResource(R.string.appointment_text_notes)) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppTheme.primary,
                                    focusedLabelColor = AppTheme.primary
                                ),
                                minLines = 2,
                                maxLines = 4
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(getDp(24f)))

                    // Action Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = getDp(16f)),
                        horizontalArrangement = Arrangement.spacedBy(getDp(12f))
                    ) {
                        Button(
                            onClick = {
                                if (hasFormData) {
                                    showExitConfirmDialog = true
                                } else {
                                    navController.navigateUp()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTheme.textSecondary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cancel_button),
                                modifier = Modifier.size(getDp(20f))
                            )
                            Spacer(modifier = Modifier.width(getDp(8f)))
                            Text(
                                text = stringResource(R.string.cancel_button),
                                fontSize = getSp(16f),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Button(
                            onClick = {
                                selectedDateTime?.let { dateTime ->
                                    val scheduledTime = dateTime.atZone(ZoneId.systemDefault())
                                        .toInstant().toEpochMilli()

                                    val newAppointment = AppointmentEntity(
                                        elderlyPhone = elderlyPhone,
                                        childrenPhone = childPhone,
                                        hospital = selectedHospital,
                                        doctorName = selectedDoctor.ifBlank { null },
                                        medicalSpeciality = selectedSpecialty,
                                        scheduledAt = scheduledTime,
                                        notes = additionalNotes.ifBlank { null },
                                        status = AppointmentStatus.UPCOMING
                                    )

                                    appointmentToConfirm = newAppointment
                                    showConfirmDialog = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            enabled = selectedHospital.isNotBlank() &&
                                    selectedSpecialty.isNotBlank() &&
                                    selectedDateTime != null &&
                                    !uiState.isLoading
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(getDp(16f))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Done,
                                    contentDescription = stringResource(R.string.confirm_appointment_title),
                                    modifier = Modifier.size(getDp(18f))
                                )
                            }
                            Spacer(modifier = Modifier.width(getDp(8f)))
                            Text(
                                text = if (isRebook) stringResource(R.string.appointment_rebook_button) else stringResource(R.string.appointment_confirm_button),
                                fontSize = getSp(16f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(getDp(32f)))

                    if (showConfirmDialog && appointmentToConfirm != null) {
                        ConfirmAppointmentDialog(
                            appointmentEntity = appointmentToConfirm!!,
                            onDismiss = { showConfirmDialog = false },
                            onConfirm = { appointment ->
                                if (isRebook && originalAppointmentId != null) {
                                    addAppointmentViewModel.rebookAppointment(
                                        appointmentId = originalAppointmentId,
                                        newScheduledTime = appointment.scheduledAt,
                                        hospital = appointment.hospital,
                                        medicalSpeciality = appointment.medicalSpeciality,
                                        originalAppointmentId = null,
                                        childPhone = childPhone,
                                        elderlyPhone = elderlyPhone
                                    )
                                } else {
                                    addAppointmentViewModel.addAppointment(
                                        appointment = appointment,
                                        childPhone = childPhone,
                                        elderlyPhone = elderlyPhone
                                    )
                                }
                                showConfirmDialog = false
                            },
                            isRebooking = isRebook
                        )
                    }
                }
            }
        }
    )

    if (showDateTimePicker) {
        DateTimePickerDialog(
            onDateTimeSelected = { dateTime ->
                selectedDateTime = dateTime
                showDateTimePicker = false
            },
            onDismiss = { showDateTimePicker = false }
        )
    }

    if (showExitConfirmDialog) {
        ExitConfirmationDialog(
            onConfirmExit = {
                showExitConfirmDialog = false
                navController.navigateUp()
            },
            onCancel = { showExitConfirmDialog = false }
        )
    }

    uiState.error?.let { error ->
        LaunchedEffect(error) {
            Log.e("AddAppointmentScreen", "Error displayed: $error")
            // TODO: Show a Snackbar or Toast here
        }
    }

    // ADD THIS TOO - show loading/success state
    LaunchedEffect(uiState.isLoading) {
        Log.d("AddAppointmentScreen", "isLoading: ${uiState.isLoading}")
    }
}

@Composable
fun ConfirmAppointmentDialog(
    appointmentEntity: AppointmentEntity,
    onDismiss: () -> Unit,
    onConfirm: (AppointmentEntity) -> Unit,
    isRebooking: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppTheme.cardBackground,
        titleContentColor = AppTheme.textPrimary,
        textContentColor = AppTheme.textSecondary,
        title = {
            Text(
                text = if (isRebooking) stringResource(R.string.add_appointment_rebook_banner_original_title) else stringResource(R.string.confirm_appointment_title),
                fontSize = getSp(20f),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.add_appointment_dialog_discard_title),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary
                )

                Spacer(modifier = Modifier.height(getDp(12f)))

                Text(
                    text = "${stringResource(R.string.appointment_text_hospital)}: ${appointmentEntity.hospital}",
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "${stringResource(R.string.appointment_text_speciality)}: ${appointmentEntity.medicalSpeciality}",
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Medium
                )

                appointmentEntity.doctorName?.let { doctor ->
                    if (doctor.isNotBlank()) {
                        Text(
                            text = "${stringResource(R.string.appointment_text_doctor_name)}: $doctor",
                            fontSize = getSp(16f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "${stringResource(R.string.add_appointment_select_date_and_time)}: ${
                        LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(appointmentEntity.scheduledAt),
                            ZoneId.systemDefault()
                        ).format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a"))
                    }",
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Medium
                )

                appointmentEntity.notes?.let { notes ->
                    if (notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(getDp(8f)))
                        Text(
                            text = "${stringResource(R.string.appointment_text_notes)}: $notes",
                            fontSize = getSp(14f),
                            color = AppTheme.textSecondary
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = AppTheme.textSecondary
                )
            ) {
                Text(
                    text = stringResource(R.string.cancel_button),
                    fontSize = getSp(16f)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(appointmentEntity) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.primary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isRebooking) stringResource(R.string.appointment_rebook_button) else stringResource(R.string.appointment_confirm_button),
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ExitConfirmationDialog(
    onConfirmExit: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { /* Prevent dismissing by clicking outside */ },
        containerColor = AppTheme.cardBackground,
        titleContentColor = AppTheme.textPrimary,
        textContentColor = AppTheme.textSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(getDp(8f))
            ) {
                Text(
                    text = stringResource(R.string.add_appointment_dialog_discard_title),
                    fontSize = getSp(20f),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(getDp(8f))
            ) {
                Text(
                    text = stringResource(R.string.add_appointment_dialog_discard_subtitle),
                    fontSize = getSp(16f),
                    lineHeight = getSp(20f)
                )
                Text(
                    text = stringResource(R.string.add_appointment_dialog_discard_body),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    lineHeight = getSp(18f)
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancel,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = AppTheme.textSecondary
                )
            ) {
                Text(
                    text = stringResource(R.string.add_appointment_dialog_keep_editing_button),
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmExit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.error,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.add_appointment_dialog_discard_button),
                    fontSize = getSp(16f),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerDialog(
    onDateTimeSelected: (LocalDateTime) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentDate = LocalDate.now()
    var selectedDate by remember { mutableStateOf(currentDate) }
    var selectedYear by remember { mutableIntStateOf(currentDate.year) }
    var selectedMonth by remember { mutableIntStateOf(currentDate.monthValue) }
    var selectedDay by remember { mutableIntStateOf(currentDate.dayOfMonth) }
    var showDatePicker by remember { mutableStateOf(true) }

    val currentTime = LocalTime.now()
    val initialHour = if (currentTime.hour == 0) 12 else if (currentTime.hour > 12) currentTime.hour - 12 else currentTime.hour
    val initialAmPm = if (currentTime.hour < 12) stringResource(R.string.add_appointment_text_am) else stringResource(R.string.add_appointment_text_pm)

    var selectedHour by remember { mutableStateOf(initialHour) }
    var selectedMinute by remember { mutableStateOf(currentTime.minute) }
    var selectedAmPm by remember { mutableStateOf(initialAmPm) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(getDp(16f)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppTheme.cardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(getDp(24f))
            ) {
                Text(
                    text = stringResource(R.string.add_appointment_select_date_and_time),
                    fontSize = getSp(20f),
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(getDp(20f)))

                // Tab-like buttons for Date/Time selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                ) {
                    Button(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showDatePicker)
                                AppTheme.primary
                            else
                                AppTheme.primary.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.appointment_text_date), fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = { showDatePicker = false },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!showDatePicker)
                                AppTheme.primary
                            else
                                AppTheme.primary.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.appointment_text_time), fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(getDp(20f)))

                if (showDatePicker) {
                    // Custom Date Picker
                    CustomDatePicker(
                        selectedYear = selectedYear,
                        selectedMonth = selectedMonth,
                        selectedDay = selectedDay,
                        onDateChanged = { year, month, day ->
                            selectedYear = year
                            selectedMonth = month
                            selectedDay = day
                            selectedDate = LocalDate.of(year, month, day)
                        }
                    )
                } else {
                    // Time Picker
                    CustomTimePicker(
                        selectedHour = selectedHour,
                        selectedMinute = selectedMinute,
                        selectedAmPm = selectedAmPm,
                        selectedDate = selectedDate,
                        onTimeChanged = { hour, minute, amPm ->
                            selectedHour = hour
                            selectedMinute = minute
                            selectedAmPm = amPm
                        }
                    )
                }

                Spacer(modifier = Modifier.height(getDp(24f)))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(getDp(12f))
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            stringResource(R.string.cancel_button),
                            color = AppTheme.textSecondary,
                            fontSize = getSp(16f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Button(
                        onClick = {
                            val selectedTime24Hour = if (selectedAmPm == context.getString(R.string.add_appointment_text_am)) {
                                if (selectedHour == 12) 0 else selectedHour
                            } else {
                                if (selectedHour == 12) 12 else selectedHour + 12
                            }
                            val selectedTime = LocalTime.of(selectedTime24Hour, selectedMinute)
                            val dateTime = LocalDateTime.of(selectedDate, selectedTime)
                            onDateTimeSelected(dateTime)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.appointment_confirm_button),
                            fontSize = getSp(16f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomTimePicker(
    selectedHour: Int, // 12-hour format (1-12)
    selectedMinute: Int, // 0-59
    selectedAmPm: String, // "AM" or "PM"
    onTimeChanged: (Int, Int, String) -> Unit,
    selectedDate: LocalDate
) {
    val context = LocalContext.current
    val currentDateTime = LocalDateTime.now()
    val currentTime = LocalTime.now()
    val isToday = selectedDate.isEqual(currentDateTime.toLocalDate())

    val hours = (1..12).toList()
    val minutes = (0..59).toList()
    val amPmOptions = listOf(stringResource(R.string.add_appointment_text_am), stringResource(R.string.add_appointment_text_pm))

    fun isTimeInPast(hour: Int, minute: Int, amPm: String): Boolean {
        if (!isToday) return false

        val selectedTime24Hour = if (amPm == context.getString(R.string.add_appointment_text_am)) {
            if (hour == 12) 0 else hour
        } else {
            if (hour == 12) 12 else hour + 12
        }

        val selectedTime = LocalTime.of(selectedTime24Hour, minute)
        return selectedTime.isBefore(currentTime)
    }

    Column {
        // Display selected time
        Text(
            text = String.format("%02d:%02d %s", selectedHour, selectedMinute, selectedAmPm),
            fontSize = getSp(18f),
            fontWeight = FontWeight.Medium,
            color = AppTheme.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(getDp(16f)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(getDp(8f))
        ) {
            // Hour picker
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_appointment_text_hour),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    modifier = Modifier.padding(bottom = getDp(4f))
                )
                LazyColumn(
                    modifier = Modifier.height(getDp(120f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(hours.size) { index ->
                        val hour = hours[index]
                        val isPastTime = isTimeInPast(hour, selectedMinute, selectedAmPm)
                        Text(
                            text = hour.toString(),
                            fontSize = getSp(16f),
                            color = if (isPastTime) {
                                AppTheme.textSecondary.copy(alpha = 0.4f)
                            } else if (hour == selectedHour) {
                                AppTheme.primary
                            } else {
                                AppTheme.textPrimary
                            },
                            fontWeight = if (hour == selectedHour) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable(enabled = !isPastTime) {
                                    if (!isPastTime) {
                                        onTimeChanged(hour, selectedMinute, selectedAmPm)
                                    }
                                }
                                .padding(vertical = getDp(8f))
                        )
                    }
                }
            }

            // Minute picker
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_appointment_text_minute),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    modifier = Modifier.padding(bottom = getDp(4f))
                )
                LazyColumn(
                    modifier = Modifier.height(getDp(120f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(minutes.size) { index ->
                        val minute = minutes[index]
                        val isPastTime = isTimeInPast(selectedHour, minute, selectedAmPm)
                        Text(
                            text = String.format("%02d", minute),
                            fontSize = getSp(16f),
                            color = if (isPastTime) {
                                AppTheme.textSecondary.copy(alpha = 0.4f)
                            } else if (minute == selectedMinute) {
                                AppTheme.primary
                            } else {
                                AppTheme.textPrimary
                            },
                            fontWeight = if (minute == selectedMinute) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable(enabled = !isPastTime) {
                                    if (!isPastTime) {
                                        onTimeChanged(selectedHour, minute, selectedAmPm)
                                    }
                                }
                                .padding(vertical = getDp(8f))
                        )
                    }
                }
            }

            // AM/PM picker
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_appointment_text_am_and_pm),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    modifier = Modifier.padding(bottom = getDp(4f))
                )
                LazyColumn(
                    modifier = Modifier.height(getDp(120f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(amPmOptions.size) { index ->
                        val amPm = amPmOptions[index]
                        val isPastTime = isTimeInPast(selectedHour, selectedMinute, amPm)
                        Text(
                            text = amPm,
                            fontSize = getSp(16f),
                            color = if (isPastTime) {
                                AppTheme.textSecondary.copy(alpha = 0.4f)
                            } else if (amPm == selectedAmPm) {
                                AppTheme.primary
                            } else {
                                AppTheme.textPrimary
                            },
                            fontWeight = if (amPm == selectedAmPm) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable(enabled = !isPastTime) {
                                    if (!isPastTime) {
                                        onTimeChanged(selectedHour, selectedMinute, amPm)
                                    }
                                }
                                .padding(vertical = getDp(8f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomDatePicker(
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    onDateChanged: (Int, Int, Int) -> Unit
) {
    val currentDate = LocalDate.now()
    val years = (currentDate.year..currentDate.year + 2).toList()

    val months = if (selectedYear == currentDate.year) {
        (currentDate.monthValue..12).toList()
    } else {
        (1..12).toList()
    }

    val daysInMonth = LocalDate.of(selectedYear, selectedMonth, 1).lengthOfMonth()

    val days = if (selectedYear == currentDate.year && selectedMonth == currentDate.monthValue) {
        (currentDate.dayOfMonth..daysInMonth).toList()
    } else {
        (1..daysInMonth).toList()
    }

    Column {
        Text(
            text = LocalDate.of(selectedYear, selectedMonth, selectedDay)
                .format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")),
            fontSize = getSp(18f),
            fontWeight = FontWeight.Medium,
            color = AppTheme.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(getDp(16f)))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(getDp(8f))
        ) {
            // Year picker
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_appointment_text_year),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    modifier = Modifier.padding(bottom = getDp(4f))
                )
                LazyColumn(
                    modifier = Modifier.height(getDp(120f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(years.size) { index ->
                        val year = years[index]
                        Text(
                            text = year.toString(),
                            fontSize = getSp(16f),
                            color = if (year == selectedYear)
                                AppTheme.primary
                            else
                                AppTheme.textPrimary,
                            fontWeight = if (year == selectedYear) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable { onDateChanged(year, selectedMonth, selectedDay) }
                                .padding(vertical = getDp(8f))
                        )
                    }
                }
            }

            // Month picker
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_appointment_text_month),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    modifier = Modifier.padding(bottom = getDp(4f))
                )
                LazyColumn(
                    modifier = Modifier.height(getDp(120f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(months.size) { index ->
                        val month = months[index]
                        val monthName = LocalDate.of(2023, month, 1)
                            .format(DateTimeFormatter.ofPattern("MMM"))
                        Text(
                            text = monthName,
                            fontSize = getSp(16f),
                            color = if (month == selectedMonth)
                                AppTheme.primary
                            else
                                AppTheme.textPrimary,
                            fontWeight = if (month == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable {
                                    val adjustedDay =
                                        if (selectedDay > LocalDate.of(selectedYear, month, 1)
                                                .lengthOfMonth()
                                        ) {
                                            LocalDate.of(selectedYear, month, 1).lengthOfMonth()
                                        } else {
                                            if (selectedYear == currentDate.year && month == currentDate.monthValue) {
                                                maxOf(selectedDay, currentDate.dayOfMonth)
                                            } else {
                                                selectedDay
                                            }
                                        }
                                    onDateChanged(selectedYear, month, adjustedDay)
                                }
                                .padding(vertical = getDp(8f))
                        )
                    }
                }
            }

            // Day picker
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.add_appointment_text_day),
                    fontSize = getSp(16f),
                    color = AppTheme.textSecondary,
                    modifier = Modifier.padding(bottom = getDp(4f))
                )
                LazyColumn(
                    modifier = Modifier.height(getDp(120f)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(days.size) { index ->
                        val day = days[index]
                        Text(
                            text = day.toString(),
                            fontSize = getSp(16f),
                            color = if (day == selectedDay)
                                AppTheme.primary
                            else
                                AppTheme.textPrimary, 
                            fontWeight = if (day == selectedDay) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable { onDateChanged(selectedYear, selectedMonth, day) }
                                .padding(vertical = getDp(8f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CircularProfileImage(
    imageUrl: String?,
    isChildrenAccount: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    borderWidth: Dp = 3.dp,
    screenBackground: Color = Color.White
) {
    val borderColor = if (isChildrenAccount) Color(0xFF4CAF50) else Color(0xFF1565C0)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(screenBackground, CircleShape)
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = if (imageUrl.isNullOrBlank()) stringResource(R.string.add_appointment_profile_default) else stringResource(R.string.add_appointment_profile_user),
            modifier = Modifier.size(size * 0.6f),
            tint = borderColor
        )
    }
}