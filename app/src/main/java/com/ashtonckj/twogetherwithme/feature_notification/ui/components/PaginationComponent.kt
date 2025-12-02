package com.ashtonckj.twogetherwithme.feature_notification.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.core.ui.theme.AppTheme
import com.ashtonckj.twogetherwithme.core.utils.getDp
import com.ashtonckj.twogetherwithme.core.utils.getSp

@Composable
fun PaginationComponent(
    paginationState: PaginationState,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showGoToPageDialog by remember { mutableStateOf(false) }

    if (paginationState.totalPages <= 1) return

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Page info
        Text(
            text = "Page ${paginationState.currentPage} of ${paginationState.totalPages} • ${paginationState.totalItems} total items",
            fontSize = getSp(12f),
            color = AppTheme.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(getDp(8f)))

        // Pagination controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous button
            IconButton(
                onClick = { onPageChange(paginationState.currentPage - 1) },
                enabled = paginationState.hasPreviousPage
            ) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = "Previous page",
                    tint = if (paginationState.hasPreviousPage) AppTheme.primary else AppTheme.textSecondary.copy(alpha = 0.5f)
                )
            }

            // Page numbers
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(getDp(4f)),
                contentPadding = PaddingValues(horizontal = getDp(8f))
            ) {
                val visiblePages = getVisiblePages(paginationState.currentPage, paginationState.totalPages)

                items(visiblePages.size) { index ->
                    val page = visiblePages[index]
                    when (page) {
                        is PageItem.Page -> {
                            PageNumberButton(
                                pageNumber = page.number,
                                isCurrentPage = page.number == paginationState.currentPage,
                                onClick = { onPageChange(page.number) }
                            )
                        }
                        is PageItem.Ellipsis -> {
                            EllipsisButton(
                                onClick = { showGoToPageDialog = true }
                            )
                        }
                    }
                }
            }

            // Next button
            IconButton(
                onClick = { onPageChange(paginationState.currentPage + 1) },
                enabled = paginationState.hasNextPage
            ) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Next page",
                    tint = if (paginationState.hasNextPage) AppTheme.primary else AppTheme.textSecondary.copy(alpha = 0.5f)
                )
            }
        }
    }

    // Go to page dialog
    if (showGoToPageDialog) {
        GoToPageDialog(
            totalPages = paginationState.totalPages,
            currentPage = paginationState.currentPage,
            onPageSelected = { page ->
                onPageChange(page)
                showGoToPageDialog = false
            },
            onDismiss = { showGoToPageDialog = false }
        )
    }
}

@Composable
private fun PageNumberButton(
    pageNumber: Int,
    isCurrentPage: Boolean,
    onClick: () -> Unit
) {
    if (isCurrentPage) {
        Surface(
            shape = CircleShape,
            color = AppTheme.primary,
            modifier = Modifier
                .size(getDp(36f))
                .clickable(enabled = false) { }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = pageNumber.toString(),
                    fontSize = getSp(14f),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.size(getDp(36f)),
            shape = CircleShape,
            border = BorderStroke(1.dp, AppTheme.border),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = AppTheme.textPrimary,
                containerColor = Color.Transparent
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = pageNumber.toString(),
                fontSize = getSp(14f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun EllipsisButton(
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        modifier = Modifier
            .size(getDp(36f))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Default.MoreHoriz,
                contentDescription = "Go to page",
                tint = AppTheme.textSecondary,
                modifier = Modifier.size(getDp(20f))
            )
        }
    }
}

@Composable
private fun GoToPageDialog(
    totalPages: Int,
    currentPage: Int,
    onPageSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var pageInput by remember { mutableStateOf(currentPage.toString()) }
    var isValid by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppTheme.cardBackground,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Go to Page",
                fontSize = getSp(20f),
                fontWeight = FontWeight.Bold,
                color = AppTheme.textPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter a page number (1-$totalPages)",
                    fontSize = getSp(14f),
                    color = AppTheme.textSecondary
                )

                Spacer(modifier = Modifier.height(getDp(12f)))

                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { input ->
                        pageInput = input.filter { it.isDigit() }
                        val page = pageInput.toIntOrNull()
                        isValid = page != null && page in 1..totalPages
                    },
                    label = { Text("Page Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = !isValid,
                    supportingText = {
                        if (!isValid) {
                            Text(
                                text = "Please enter a valid page number (1-$totalPages)",
                                color = AppTheme.accent
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val page = pageInput.toIntOrNull()
                    if (page != null && page in 1..totalPages) {
                        onPageSelected(page)
                    }
                },
                enabled = isValid && pageInput.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.primary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Go", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = AppTheme.textSecondary
                )
            ) {
                Text("Cancel")
            }
        }
    )
}

// Helper classes and functions for pagination logic
private sealed class PageItem {
    data class Page(val number: Int) : PageItem()
    object Ellipsis : PageItem()
}

private fun getVisiblePages(currentPage: Int, totalPages: Int): List<PageItem> {
    if (totalPages <= 7) {
        // Show all pages if total is 7 or fewer
        return (1..totalPages).map { PageItem.Page(it) }
    }

    val pages = mutableListOf<PageItem>()

    when {
        currentPage <= 4 -> {
            // Show: 1 2 3 4 5 ... totalPages
            (1..5).forEach { pages.add(PageItem.Page(it)) }
            pages.add(PageItem.Ellipsis)
            pages.add(PageItem.Page(totalPages))
        }
        currentPage >= totalPages - 3 -> {
            // Show: 1 ... (totalPages-4) (totalPages-3) (totalPages-2) (totalPages-1) totalPages
            pages.add(PageItem.Page(1))
            pages.add(PageItem.Ellipsis)
            (totalPages - 4..totalPages).forEach { pages.add(PageItem.Page(it)) }
        }
        else -> {
            // Show: 1 ... (currentPage-1) currentPage (currentPage+1) ... totalPages
            pages.add(PageItem.Page(1))
            pages.add(PageItem.Ellipsis)
            (currentPage - 1..currentPage + 1).forEach { pages.add(PageItem.Page(it)) }
            pages.add(PageItem.Ellipsis)
            pages.add(PageItem.Page(totalPages))
        }
    }

    return pages
}