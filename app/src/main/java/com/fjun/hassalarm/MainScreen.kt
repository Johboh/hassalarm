package com.fjun.hassalarm

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel(), onMenuClick: (Int) -> Unit) {
    val context = LocalContext.current
    val publishStatus by viewModel.publishStatus.collectAsState()
    val lastPublishAt by viewModel.lastPublishAt.collectAsState()
    val lastSuccessfulPublishAt by viewModel.lastSuccessfulPublishAt.collectAsState()
    val nextAlarm by viewModel.nextAlarm.collectAsState()
    val isIgnoringBatteryOptimizations by viewModel.isIgnoringBatteryOptimizations.collectAsState()
    val unusedAppRestrictionsEnabled by viewModel.unusedAppRestrictionsEnabled.collectAsState()
    // The unused app restrictions settings screen must be started for result.
    val unusedAppRestrictionsLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            viewModel.updateView()
        }
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            TopAppBar(
                backgroundColor = MaterialTheme.colors.primary,
                title = { Text(text = stringResource(id = R.string.app_name)) },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(onClick = {
                            onMenuClick(R.id.action_about)
                            showMenu = false
                        }) {
                            Text(text = stringResource(id = R.string.action_about))
                        }
                        DropdownMenuItem(onClick = {
                            onMenuClick(R.id.action_history)
                            showMenu = false
                        }) {
                            Text(text = stringResource(id = R.string.action_history))
                        }
                        DropdownMenuItem(onClick = {
                            onMenuClick(R.id.action_wakeup_log)
                            showMenu = false
                        }) {
                            Text(text = stringResource(id = R.string.action_wakeup_log))
                        }
                        DropdownMenuItem(onClick = {
                            onMenuClick(R.id.action_banlist)
                            showMenu = false
                        }) {
                            Text(text = stringResource(id = R.string.action_ban))
                        }
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = publishStatus,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                if (lastPublishAt.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = lastPublishAt)
                }
                if (lastSuccessfulPublishAt.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = lastSuccessfulPublishAt)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = nextAlarm)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {
                    context.startActivity(EditConnectionActivity.createIntent(context))
                }) {
                    Text(text = stringResource(id = R.string.edit_connection))
                }
                if (unusedAppRestrictionsEnabled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    WarningCard(
                        title = stringResource(R.string.unused_app_restrictions_title),
                        body = stringResource(R.string.unused_app_restrictions_body),
                        button = stringResource(R.string.unused_app_restrictions_button),
                        onClick = {
                            try {
                                unusedAppRestrictionsLauncher.launch(
                                    IntentCompat.createManageUnusedAppRestrictionsIntent(
                                        context,
                                        context.packageName
                                    )
                                )
                            } catch (e: Exception) {
                                openAppDetailsSettings(context)
                            }
                        }
                    )
                }
                if (!isIgnoringBatteryOptimizations) {
                    Spacer(modifier = Modifier.height(16.dp))
                    WarningCard(
                        title = stringResource(R.string.resticted_battery_title),
                        body = stringResource(R.string.resticted_battery_body),
                        button = stringResource(R.string.resticted_battery_button),
                        onClick = { openAppDetailsSettings(context) }
                    )
                }
            }
        }
    )
}

@Composable
private fun WarningCard(title: String, body: String, button: String, onClick: () -> Unit) {
    Card(
        backgroundColor = MaterialTheme.colors.error.copy(alpha = 0.1f),
        elevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colors.error,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onClick) {
                Text(text = button)
            }
        }
    }
}

private fun openAppDetailsSettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${context.packageName}".toUri()
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MainScreen(onMenuClick = {})
}
