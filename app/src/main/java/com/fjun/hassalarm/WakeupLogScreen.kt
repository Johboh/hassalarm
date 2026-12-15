package com.fjun.hassalarm

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fjun.hassalarm.history.AppDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WakeupLogScreen(
    viewModel: WakeupLogViewModel = viewModel(
        factory = WakeupLogViewModelFactory(
            AppDatabase.getDatabase(LocalContext.current).wakeupEventDao()
        )
    )
) {
    val context = LocalContext.current
    val events by viewModel.list.collectAsState()
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    Scaffold(
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            TopAppBar(
                backgroundColor = MaterialTheme.colors.primary,
                title = { Text(text = stringResource(id = R.string.action_wakeup_log)) },
                navigationIcon = {
                    IconButton(onClick = { (context as? Activity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(18.dp)
            ) {
                Text(text = stringResource(id = R.string.wakeup_log_info))
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {
                    viewModel.clear()
                    Toast.makeText(context, R.string.wakeup_log_cleared, Toast.LENGTH_SHORT).show()
                }) {
                    Text(text = stringResource(id = R.string.wakeup_log_clear))
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn {
                    itemsIndexed(events, key = { _, event -> event.id }) { index, event ->
                        Column(
                            modifier = Modifier
                                .background(
                                    if (index % 2 == 0) Color.LightGray.copy(alpha = 0.3f) else Color.Transparent
                                )
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "${sdf.format(Date(event.timestamp))}  ${event.source}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (!event.detail.isNullOrEmpty()) {
                                Text(text = event.detail, fontSize = 13.sp)
                            }
                        }
                        Divider()
                    }
                }
            }
        }
    )
}
