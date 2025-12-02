package com.ashtonckj.twogetherwithme.feature_notification.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationDateFilterDialog(
    currentFilter: NotificationDateFilterType,
    onFilterSelected: (NotificationDateFilterType) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(currentFilter) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var customStartDate by remember {
        mutableStateOf<LocalDate?>(
            if (currentFilter is NotificationDateFilterType.CustomRange) currentFilter.startDate else null
        )
    }
    var customEndDate by remember {
        mutableStateOf<LocalDate?>(
            if (currentFilter is NotificationDateFilterType.CustomRange) currentFilter.endDate else null
        )
    }

    val startDatePickerState = rememberDatePickerState()
    val endDatePickerState = rememberDatePickerState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(getDp(16f)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = AppTheme.cardBackground
            )
        ) {
            Column(
                modifier = Modifier.padding(getDp(20f))
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter by Date",
                        fontSize = getSp(20f),
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.textPrimary
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AppTheme.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(getDp(16f)))

                // Filter Options
                val filterOptions = listOf(
                    NotificationFilterOption(
                        filter = NotificationDateFilterType.All,
                        title = "All Time",
                        icon = Icons.Default.CalendarToday,
                        description = "Show all notifications"
                    ),
                    NotificationFilterOption(
                        filter = NotificationDateFilterType.ThisMonth,
                        title = "This Month",
                        icon = Icons.Default.CalendarMonth,
                        description = "Show notifications from current month"
                    )
                )

                filterOptions.forEach { option ->
                    NotificationDateFilterOptionItem(
                        option = option,
                        isSelected = selectedFilter::class == option.filter::class,
                        onSelect = { selectedFilter = option.filter }
                    )
                }

                // Custom Range Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedFilter = NotificationDateFilterType.CustomRange(
                                customStartDate ?: LocalDate.now().minusMonths(1),
                                customEndDate ?: LocalDate.now()
                            )
                        }
                        .padding(vertical = getDp(8f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedFilter is NotificationDateFilterType.CustomRange,
                        onClick = {
                            selectedFilter = NotificationDateFilterType.CustomRange(
                                customStartDate ?: LocalDate.now().minusMonths(1),
                                customEndDate ?: LocalDate.now()
                            )
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = AppTheme.primary
                        )
                    )

                    Spacer(modifier = Modifier.width(getDp(12f)))

                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Custom Range",
                        tint = AppTheme.textPrimary,
                        modifier = Modifier.size(getDp(20f))
                    )

                    Spacer(modifier = Modifier.width(getDp(8f)))

                    Column {
                        Text(
                            text = "Custom Range",
                            fontSize = getSp(16f),
                            fontWeight = FontWeight.Medium,
                            color = AppTheme.textPrimary
                        )
                        Text(
                            text = "Select specific date range",
                            fontSize = getSp(12f),
                            color = AppTheme.textSecondary
                        )
                    }
                }

                // Custom Date Range Selectors
                if (selectedFilter is NotificationDateFilterType.CustomRange) {
                    Spacer(modifier = Modifier.height(getDp(8f)))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                    ) {
                        Button(
                            onClick = { showStartDatePicker = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTheme.dateTimeColor.copy(alpha = 0.7f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = customStartDate?.format(DateTimeFormatter.ofPattern("MMM dd"))
                                    ?: "Start Date",
                                fontSize = getSp(12f)
                            )
                        }

                        Button(
                            onClick = { showEndDatePicker = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTheme.dateTimeColor.copy(alpha = 0.7f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = customEndDate?.format(DateTimeFormatter.ofPattern("MMM dd"))
                                    ?: "End Date",
                                fontSize = getSp(12f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(getDp(20f)))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Cancel",
                            color = AppTheme.textSecondary
                        )
                    }

                    Button(
                        onClick = {
                            val finalFilter = if (selectedFilter is NotificationDateFilterType.CustomRange) {
                                NotificationDateFilterType.CustomRange(
                                    customStartDate ?: LocalDate.now().minusMonths(1),
                                    customEndDate ?: LocalDate.now()
                                )
                            } else {
                                selectedFilter
                            }
                            onFilterSelected(finalFilter)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.primary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Apply",
                            modifier = Modifier.size(getDp(16f))
                        )
                        Spacer(modifier = Modifier.width(getDp(4f)))
                        Text("Apply")
                    }
                }
            }
        }
    }

    // Date Picker Dialogs
    if (showStartDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        startDatePickerState.selectedDateMillis?.let { millis ->
                            customStartDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                        }
                        showStartDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = startDatePickerState)
        }
    }

    if (showEndDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        endDatePickerState.selectedDateMillis?.let { millis ->
                            customEndDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                        }
                        showEndDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = endDatePickerState)
        }
    }
}

@Composable
fun NotificationTypeFilterDialog(
    currentFilter: NotificationTypeFilter,
    onFilterSelected: (NotificationTypeFilter) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(currentFilter) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(getDp(16f)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = AppTheme.cardBackground
            )
        ) {
            Column(
                modifier = Modifier.padding(getDp(20f))
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter by Type",
                        fontSize = getSp(20f),
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.textPrimary
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AppTheme.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(getDp(16f)))

                // Filter Options
                val filterOptions = listOf(
                    NotificationFilterOption(
                        filter = NotificationTypeFilter.All,
                        title = "All Types",
                        icon = Icons.Default.Notifications,
                        description = "Show all notification types"
                    ),
                    NotificationFilterOption(
                        filter = NotificationTypeFilter.Medication,
                        title = "Medication",
                        icon = Icons.Default.LocalHospital,
                        description = "Medication reminders only"
                    ),
                    NotificationFilterOption(
                        filter = NotificationTypeFilter.Appointment,
                        title = "Appointment",
                        icon = Icons.Default.DateRange,
                        description = "Appointment notifications only"
                    ),
                    NotificationFilterOption(
                        filter = NotificationTypeFilter.General,
                        title = "General",
                        icon = Icons.Default.Notifications,
                        description = "General notifications"
                    )
                )

                filterOptions.forEach { option ->
                    NotificationTypeFilterOptionItem(
                        option = option,
                        isSelected = selectedFilter::class == option.filter::class,
                        onSelect = { selectedFilter = option.filter }
                    )
                }

                Spacer(modifier = Modifier.height(getDp(20f)))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Cancel",
                            color = AppTheme.textSecondary
                        )
                    }

                    Button(
                        onClick = { onFilterSelected(selectedFilter) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.primary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Apply",
                            modifier = Modifier.size(getDp(16f))
                        )
                        Spacer(modifier = Modifier.width(getDp(4f)))
                        Text("Apply")
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationDateFilterOptionItem(
    option: NotificationFilterOption<out NotificationDateFilterType>,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .padding(vertical = getDp(8f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(
                selectedColor = AppTheme.primary
            )
        )

        Spacer(modifier = Modifier.width(getDp(12f)))

        Icon(
            imageVector = option.icon,
            contentDescription = option.title,
            tint = AppTheme.textPrimary,
            modifier = Modifier.size(getDp(20f))
        )

        Spacer(modifier = Modifier.width(getDp(8f)))

        Column {
            Text(
                text = option.title,
                fontSize = getSp(16f),
                fontWeight = FontWeight.Medium,
                color = AppTheme.textPrimary
            )
            if (option.description.isNotEmpty()) {
                Text(
                    text = option.description,
                    fontSize = getSp(12f),
                    color = AppTheme.textSecondary
                )
            }
        }
    }
}

@Composable
private fun NotificationTypeFilterOptionItem(
    option: NotificationFilterOption<out NotificationTypeFilter>,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .padding(vertical = getDp(8f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(
                selectedColor = AppTheme.primary
            )
        )

        Spacer(modifier = Modifier.width(getDp(12f)))

        Icon(
            imageVector = option.icon,
            contentDescription = option.title,
            tint = AppTheme.textPrimary,
            modifier = Modifier.size(getDp(20f))
        )

        Spacer(modifier = Modifier.width(getDp(8f)))

        Column {
            Text(
                text = option.title,
                fontSize = getSp(16f),
                fontWeight = FontWeight.Medium,
                color = AppTheme.textPrimary
            )
            if (option.description.isNotEmpty()) {
                Text(
                    text = option.description,
                    fontSize = getSp(12f),
                    color = AppTheme.textSecondary
                )
            }
        }
    }
}