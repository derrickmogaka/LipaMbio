package com.example.lipambio.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    var showEmailDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showStatementDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsGroup(title = "Appearance") {
                SettingsToggleItem(
                    icon = Icons.Default.DarkMode,
                    title = "Dark Theme",
                    checked = isDarkTheme,
                    onCheckedChange = onThemeChange
                )
            }

            Divider()

            SettingsGroup(title = "Account") {
                SettingsClickItem(
                    icon = Icons.Default.Email,
                    title = "Change Email",
                    onClick = { showEmailDialog = true }
                )
                SettingsClickItem(
                    icon = Icons.Default.Lock,
                    title = "Change Password",
                    onClick = { showPasswordDialog = true }
                )
            }

            Divider()

            SettingsGroup(title = "Transactions") {
                SettingsClickItem(
                    icon = Icons.Default.Description,
                    title = "Request Transaction Statement",
                    subtitle = "Sent to your registered email",
                    onClick = { showStatementDialog = true }
                )
            }
        }
    }

    // Dialogs
    if (showEmailDialog) {
        SimpleInputDialog(
            title = "Change Email",
            label = "New Email",
            onDismiss = { showEmailDialog = false },
            onConfirm = { /* TODO: Update Email */ }
        )
    }

    if (showPasswordDialog) {
        SimpleInputDialog(
            title = "Change Password",
            label = "New Password",
            onDismiss = { showPasswordDialog = false },
            onConfirm = { /* TODO: Update Password */ }
        )
    }

    if (showStatementDialog) {
        AlertDialog(
            onDismissRequest = { showStatementDialog = false },
            title = { Text("Request Statement") },
            text = { Text("A PDF of your transaction history for the last 30 days will be sent to your email. Proceed?") },
            confirmButton = {
                TextButton(onClick = { showStatementDialog = false }) {
                    Text("Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStatementDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        content()
    }
}

@Composable
fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        },
        modifier = Modifier.clickable { onCheckedChange(!checked) }
    )
}

@Composable
fun SettingsClickItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = subtitle?.let { { Text(it) } },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleInputDialog(
    title: String,
    label: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(label) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(text); onDismiss() }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
