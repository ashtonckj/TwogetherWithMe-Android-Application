package com.ashtonckj.twogetherwithme.core.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ashtonckj.twogetherwithme.LocalRefreshTrigger

@Composable
fun TestAccountDebugPanel(
    onAccountChanged: () -> Unit = {}
) {
    val context = LocalContext.current
    val refreshTrigger = LocalRefreshTrigger.current

    // Create instances directly
    val sessionManager = remember { SessionManager(context) }
    val testAccountSwitcher = remember { TestAccountSwitcher(sessionManager) }

    var accountInfo by remember {
        mutableStateOf(testAccountSwitcher.getCurrentTestAccountInfo())
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "🔧 DEBUG",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Text(
                text = accountInfo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        testAccountSwitcher.toggleTestAccount()
                        accountInfo = testAccountSwitcher.getCurrentTestAccountInfo()
                        refreshTrigger() // Trigger theme refresh!
                        onAccountChanged() // Notify parent to refresh data
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Account")
                }

                OutlinedButton(
                    onClick = {
                        testAccountSwitcher.toggleLinkedAccount()
                        accountInfo = testAccountSwitcher.getCurrentTestAccountInfo()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Link")
                }
            }

            OutlinedButton(
                onClick = {
                    testAccountSwitcher.clearTestAccount()
                    accountInfo = testAccountSwitcher.getCurrentTestAccountInfo()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear Session")
            }
        }
    }
}