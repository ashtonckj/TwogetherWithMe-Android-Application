package com.ashtonckj.twogetherwithme.feature_profile.ui.screen

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ashtonckj.twogetherwithme.core.ui.sidebar.DrawerWrapper
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBar
import com.ashtonckj.twogetherwithme.core.ui.topbar.TopBarConfigurations
import com.ashtonckj.twogetherwithme.core.utils.ValidationUtils
import com.ashtonckj.twogetherwithme.feature_profile.ui.viewmodel.ProfileViewModel

@Composable
fun EditProfileScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var medicalCondition by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var bloodType by remember { mutableStateOf("") }
    var insurance by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }
    var emergencyContactName by remember { mutableStateOf("") }
    var icNum by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var bloodTypeError by remember { mutableStateOf<String?>(null) }
    var emergencyContactError by remember { mutableStateOf<String?>(null) }
    var emergencyContactNameError by remember { mutableStateOf<String?>(null) }

    var hasUnsavedChanges by remember { mutableStateOf(false) }
    var showUnsavedDialog by remember { mutableStateOf(false) }
    var showICDialog by remember { mutableStateOf(false) }
    var icPassword by remember { mutableStateOf("") }
    var icPasswordVisible by remember { mutableStateOf(false) }
    var icPasswordError by remember { mutableStateOf<String?>(null) }

    // Load current user's profile when screen opens
    LaunchedEffect(Unit) {
        profileViewModel.loadCurrentUserProfile()
    }

    val profile = uiState.currentProfile

    LaunchedEffect(profile) {
        profile?.let {
            name = it.name
            address = it.address
            medicalCondition = it.medicalCondition
            allergies = it.allergies
            bloodType = it.bloodType
            insurance = it.insurance
            emergencyContact = it.emergencyContact
            emergencyContactName = it.emergencyContactName
            icNum = it.icNum
        }
    }

    LaunchedEffect(name, address, medicalCondition, allergies, bloodType, insurance, emergencyContact, emergencyContactName) {
        profile?.let {
            hasUnsavedChanges = name != it.name ||
                    address != it.address ||
                    medicalCondition != it.medicalCondition ||
                    allergies != it.allergies ||
                    bloodType != it.bloodType ||
                    insurance != it.insurance ||
                    emergencyContact != it.emergencyContact ||
                    emergencyContactName != it.emergencyContactName
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            profileViewModel.clearSuccessMessage()
            hasUnsavedChanges = false
            navController.popBackStack()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            profileViewModel.clearError()
        }
    }

    BackHandler(enabled = hasUnsavedChanges) {
        showUnsavedDialog = true
    }

    if (uiState.isLoading || profile == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AppTheme.primary)
        }
        return
    }

    DrawerWrapper(
        enableSwipeGesture = !hasUnsavedChanges
    ) { drawerState, scope ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.screenBackground)
        ) {
            TopBar(
                config = TopBarConfigurations.getEditProfileTopBarConfig(),
                onLeftIconClick = {
                    if (hasUnsavedChanges) {
                        showUnsavedDialog = true
                    } else {
                        navController.popBackStack()
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppTheme.screenBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                SectionTitle("Personal Information")

                ValidatedEditField(
                    icon = Icons.Default.Person,
                    label = "Name",
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = ValidationUtils.validateName(it).errorMessage
                    },
                    iconTint = AppTheme.primary,
                    error = nameError
                )

                ValidatedEditField(
                    icon = Icons.Default.Home,
                    label = "Address",
                    value = address,
                    onValueChange = {
                        address = it
                        addressError = ValidationUtils.validateAddress(it).errorMessage
                    },
                    iconTint = AppTheme.primary,
                    error = addressError
                )

                InfoField(Icons.Default.Phone, "Phone", profile.phone, AppTheme.primary)
                InfoField(Icons.Default.Cake, "Age", profile.age.toString(), AppTheme.primary)
                InfoField(Icons.Default.Wc, "Gender", profile.gender, AppTheme.primary)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = AppTheme.cardBackground
                    ),
                    onClick = { showICDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CreditCard, null, tint = AppTheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "IC Number: ",
                            fontSize = 14.sp,
                            color = AppTheme.textSecondary
                        )
                        Text(
                            profile.icNum.ifEmpty { "Not Set" },
                            fontSize = 14.sp,
                            color = AppTheme.textPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.Lock, null, tint = AppTheme.primary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                SectionTitle("Emergency Medical Information")

                EditField(
                    icon = Icons.Default.MedicalServices,
                    label = "Medical Condition",
                    value = medicalCondition,
                    onValueChange = { medicalCondition = it },
                    iconTint = AppTheme.primary
                )

                EditField(
                    icon = Icons.Default.Warning,
                    label = "Allergies",
                    value = allergies,
                    onValueChange = { allergies = it },
                    iconTint = AppTheme.primary
                )

                ValidatedEditField(
                    icon = Icons.Default.Bloodtype,
                    label = "Blood Type (e.g., A+, O-)",
                    value = bloodType,
                    onValueChange = {
                        bloodType = it.uppercase()
                        bloodTypeError = ValidationUtils.validateBloodType(it).errorMessage
                    },
                    iconTint = AppTheme.primary,
                    error = bloodTypeError
                )

                EditField(
                    icon = Icons.Default.Assignment,
                    label = "Insurance",
                    value = insurance,
                    onValueChange = { insurance = it },
                    iconTint = AppTheme.primary
                )

                ValidatedEditField(
                    icon = Icons.Default.Phone,
                    label = "Emergency Contact",
                    value = emergencyContact,
                    onValueChange = {
                        emergencyContact = it
                        emergencyContactError = ValidationUtils.validatePhoneNumber(it).errorMessage
                    },
                    iconTint = AppTheme.primary,
                    error = emergencyContactError,
                    keyboardType = KeyboardType.Phone
                )

                ValidatedEditField(
                    icon = Icons.Default.Person,
                    label = "Emergency Contact Name",
                    value = emergencyContactName,
                    onValueChange = {
                        emergencyContactName = it
                        emergencyContactNameError = ValidationUtils.validateEmergencyContactName(it).errorMessage
                    },
                    iconTint = AppTheme.primary,
                    error = emergencyContactNameError
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val hasErrors = nameError != null ||
                                addressError != null ||
                                bloodTypeError != null ||
                                emergencyContactError != null ||
                                emergencyContactNameError != null

                        if (!hasErrors) {
                            val updatedProfile = profile.copy(
                                name = name,
                                address = address,
                                medicalCondition = medicalCondition,
                                allergies = allergies,
                                bloodType = bloodType,
                                insurance = insurance,
                                emergencyContact = emergencyContact,
                                emergencyContactName = emergencyContactName
                            )
                            profileViewModel.updateProfile(updatedProfile)
                        } else {
                            Toast.makeText(context, "Please fix all errors before saving", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = hasUnsavedChanges,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = { Text("Unsaved Changes") },
            text = { Text("You have unsaved changes. Do you want to save them before leaving?") },
            confirmButton = {
                Button(
                    onClick = {
                        val hasErrors = nameError != null ||
                                addressError != null ||
                                bloodTypeError != null ||
                                emergencyContactError != null ||
                                emergencyContactNameError != null

                        if (!hasErrors) {
                            val updatedProfile = profile.copy(
                                name = name,
                                address = address,
                                medicalCondition = medicalCondition,
                                allergies = allergies,
                                bloodType = bloodType,
                                insurance = insurance,
                                emergencyContact = emergencyContact,
                                emergencyContactName = emergencyContactName
                            )
                            updatedProfile.let { profileViewModel.updateProfile(it) }
                            showUnsavedDialog = false
                        } else {
                            Toast.makeText(context, "Please fix all errors before saving", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showUnsavedDialog = false
                        hasUnsavedChanges = false
                        navController.popBackStack()
                    }) {
                        Text("Discard", color = AppTheme.error)
                    }
                    TextButton(onClick = { showUnsavedDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    if (showICDialog) {
        AlertDialog(
            onDismissRequest = {
                showICDialog = false
                icPassword = ""
                icPasswordError = null
                icPasswordVisible = false
            },
            title = { Text("Change IC Number") },
            text = {
                Column {
                    Text("For security, please enter your password to change your IC number.")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = icPassword,
                        onValueChange = {
                            icPassword = it
                            icPasswordError = null
                        },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, null, tint = AppTheme.primary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { icPasswordVisible = !icPasswordVisible }) {
                                Icon(
                                    if (icPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    null
                                )
                            }
                        },
                        visualTransformation = if (icPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        isError = icPasswordError != null
                    )
                    icPasswordError?.let {
                        Text(
                            it,
                            color = AppTheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = icNum,
                        onValueChange = { icNum = it },
                        label = { Text("IC Number (12 digits)") },
                        leadingIcon = {
                            Icon(Icons.Default.CreditCard, null, tint = AppTheme.primary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val validation = ValidationUtils.validateMalaysianIC(icNum)
                        if (!validation.isValid) {
                            Toast.makeText(context, validation.errorMessage, Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        profileViewModel.verifyPasswordAndSaveIC(profile.phone, icPassword, icNum)
                        showICDialog = false
                        icPassword = ""
                        icPasswordVisible = false
                    }
                ) {
                    Text("Save IC")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showICDialog = false
                    icPassword = ""
                    icPasswordError = null
                    icPasswordVisible = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = AppTheme.textPrimary,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
private fun EditField(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    iconTint: Color,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(icon, null, tint = iconTint)
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = iconTint,
            unfocusedBorderColor = AppTheme.border
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
private fun ValidatedEditField(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    iconTint: Color,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(icon, null, tint = iconTint)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (error != null) AppTheme.error else iconTint,
                unfocusedBorderColor = if (error != null) AppTheme.error else AppTheme.border
            ),
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
        )
        if (error != null) {
            Text(
                error,
                color = AppTheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun InfoField(
    icon: ImageVector,
    label: String,
    value: String,
    iconTint: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.cardBackground.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "$label: ",
                fontSize = 14.sp,
                color = AppTheme.textSecondary
            )
            Text(
                value,
                fontSize = 14.sp,
                color = AppTheme.textPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}