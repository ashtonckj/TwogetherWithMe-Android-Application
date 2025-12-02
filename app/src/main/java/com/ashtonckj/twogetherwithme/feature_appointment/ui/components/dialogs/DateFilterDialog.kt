package com.ashtonckj.twogetherwithme.feature_appointment.ui.components.dialogs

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
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Today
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ashtonckj.twogetherwithme.R
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.DateFilterType
import com.ashtonckj.twogetherwithme.feature_appointment.ui.components.FilterOption
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateFilterDialog(
    currentFilter: DateFilterType,
    onFilterSelected: (DateFilterType) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(currentFilter) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var customStartDate by remember {
        mutableStateOf<LocalDate?>(
            if (currentFilter is DateFilterType.CustomRange) currentFilter.startDate else null
        )
    }
    var customEndDate by remember {
        mutableStateOf<LocalDate?>(
            if (currentFilter is DateFilterType.CustomRange) currentFilter.endDate else null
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
                        text = stringResource(R.string.date_filter_dialog_title),
                        fontSize = getSp(20f),
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.textPrimary
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.qr_code_dialog_icon_close),
                            tint = AppTheme.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(getDp(16f)))

                // Filter Options
                val filterOptions = listOf(
                    FilterOption(
                        filter = DateFilterType.All,
                        title = stringResource(R.string.date_filer_dialog_all_time),
                        icon = Icons.Default.CalendarToday,
                        description = stringResource(R.string.date_filter_dialog_all_time_desc)
                    ),
                    FilterOption(
                        filter = DateFilterType.Today,
                        title = stringResource(R.string.date_filer_dialog_today),
                        icon = Icons.Default.Today,
                        description = stringResource(R.string.date_filter_dialog_today_desc)
                    ),
                    FilterOption(
                        filter = DateFilterType.ThisWeek,
                        title = stringResource(R.string.date_filer_dialog_this_week),
                        icon = Icons.Default.CalendarViewWeek,
                        description = stringResource(R.string.date_filter_dialog_this_week_desc)
                    ),
                    FilterOption(
                        filter = DateFilterType.ThisMonth,
                        title = stringResource(R.string.date_filer_dialog_this_month),
                        icon = Icons.Default.CalendarMonth,
                        description = stringResource(R.string.date_filter_dialog_this_month_desc)
                    )
                )

                filterOptions.forEach { option ->
                    FilterOptionItem(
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
                            selectedFilter = DateFilterType.CustomRange(
                                customStartDate ?: LocalDate.now(),
                                customEndDate ?: LocalDate.now().plusDays(7)
                            )
                        }
                        .padding(vertical = getDp(8f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedFilter is DateFilterType.CustomRange,
                        onClick = {
                            selectedFilter = DateFilterType.CustomRange(
                                customStartDate ?: LocalDate.now(),
                                customEndDate ?: LocalDate.now().plusDays(7)
                            )
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = AppTheme.primary
                        )
                    )

                    Spacer(modifier = Modifier.width(getDp(12f)))

                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.date_filter_dialog_custom_range),
                        tint = AppTheme.textPrimary,
                        modifier = Modifier.size(getDp(20f))
                    )

                    Spacer(modifier = Modifier.width(getDp(8f)))

                    Column {
                        Text(
                            text = stringResource(R.string.date_filter_dialog_custom_range),
                            fontSize = getSp(16f),
                            fontWeight = FontWeight.Medium,
                            color = AppTheme.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.date_filter_dialog_custom_range_text),
                            fontSize = getSp(12f),
                            color = AppTheme.textSecondary
                        )
                    }
                }

                // Custom Date Range Selectors (shown when custom range is selected)
                if (selectedFilter is DateFilterType.CustomRange) {
                    Spacer(modifier = Modifier.height(getDp(8f)))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(getDp(8f))
                    ) {
                        // Start Date Button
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
                                    ?: stringResource(R.string.date_filter_dialog_custom_range_start),
                                fontSize = getSp(12f)
                            )
                        }

                        // End Date Button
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
                                    ?: stringResource(R.string.date_filter_dialog_custom_range_end),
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
                            text = stringResource(R.string.cancel_button),
                            color = AppTheme.textSecondary
                        )
                    }

                    Button(
                        onClick = {
                            val finalFilter = if (selectedFilter is DateFilterType.CustomRange) {
                                DateFilterType.CustomRange(
                                    customStartDate ?: LocalDate.now(),
                                    customEndDate ?: LocalDate.now().plusDays(7)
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
                            contentDescription = stringResource(R.string.date_filter_dialog_apply_button),
                            modifier = Modifier.size(getDp(16f))
                        )
                        Spacer(modifier = Modifier.width(getDp(4f)))
                        Text(stringResource(R.string.date_filter_dialog_apply_button))
                    }
                }
            }
        }
    }

    // Start Date Picker Dialog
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
                    Text(stringResource(R.string.date_filter_dialog_OK_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showStartDatePicker = false }
                ) {
                    Text(stringResource(R.string.cancel_button))
                }
            }
        ) {
            DatePicker(state = startDatePickerState)
        }
    }

    // End Date Picker Dialog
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
                    Text(stringResource(R.string.date_filter_dialog_OK_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEndDatePicker = false }
                ) {
                    Text(stringResource(R.string.cancel_button))
                }
            }
        ) {
            DatePicker(state = endDatePickerState)
        }
    }
}

@Composable
private fun FilterOptionItem(
    option: FilterOption,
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
            Text(
                text = option.description,
                fontSize = getSp(12f),
                color = AppTheme.textSecondary
            )
        }
    }
}