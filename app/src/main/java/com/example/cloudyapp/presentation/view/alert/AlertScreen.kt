package com.example.cloudyapp.ui.alerts

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.livedata.observeAsState
import com.example.cloudyapp.utilites.NetworkMonitor
import com.example.cloudyapp.presentation.view.offline.OfflineScreen
import com.example.cloudyapp.R
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.db.DatabaseProvider
import com.example.cloudyapp.data.model.AlertEntity
import com.example.cloudyapp.data.repo.local.LocalWeatherRepo
import com.example.cloudyapp.utilites.AnimatedBackground
import com.example.cloudyapp.worker.AlertWorker
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val viewModel: AlertViewModel = viewModel(
        factory = AlertViewModelFactory(
            LocalWeatherRepo(
                context,
                LocalDataSource(
                    DatabaseProvider.getDatabase(context).favoriteLocationDao(),
                    DatabaseProvider.getDatabase(context).alertDao()
                ),
            )
        )
    )

    val networkMonitor = remember { NetworkMonitor(context) }
    val isConnected by networkMonitor.observeAsState(initial = true)

    if (!isConnected) {
        OfflineScreen()
        return
    }

    val alerts by viewModel.alerts.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedBackground(modifier = Modifier.fillMaxSize()) {
            if (alerts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🔔",
                            fontSize = 48.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.no_alerts_yet),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(alerts, key = { it.id }) { alert ->
                        AlertItem(
                            alert = alert,
                            onDelete = { viewModel.deleteAlert(alert) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            containerColor = Color.White,
            contentColor = Color(0xFF2E1371),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Alert"
            )
        }
    }


    if (showDialog) {
        AddAlertDialog(
            onDismiss = { showDialog = false },
            onConfirm = { startTime, endTime, type ->
                viewModel.addAlert(startTime, endTime, type)
                showDialog = false
            }
        )
    }
}


@Composable
fun AlertItem(
    alert: AlertEntity,
    onDelete: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (alert.type == AlertWorker.TYPE_ALARM) "🔔 ${stringResource(R.string.alarm_sound)}" else "📳 ${stringResource(R.string.notifications)}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.from)} ${sdf.format(Date(alert.startTime))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = "${stringResource(R.string.to)} ${sdf.format(Date(alert.endTime))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Alert",
                    tint = Color(0xFFFF5252)
                )
            }
        }
    }
}

@Composable
fun AddAlertDialog(
    onDismiss: () -> Unit,
    onConfirm: (startTime: Long, endTime: Long, type: String) -> Unit
) {
    val context = LocalContext.current

    var startCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var endCalendar by remember {
        mutableStateOf(Calendar.getInstance().apply { add(Calendar.HOUR, 1) })
    }
    var selectedType by remember { mutableStateOf(AlertWorker.TYPE_NOTIFICATION) }

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E2A5E),
        titleContentColor = Color.White,
        textContentColor = Color.White.copy(alpha = 0.8f),
        title = { Text(stringResource(R.string.add_weather_alert)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {


                Text(stringResource(R.string.start_time), fontWeight = FontWeight.SemiBold, color = Color.White)
                OutlinedButton(
                    onClick = {
                        pickDateTime(context, startCalendar) { startCalendar = it }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text(sdf.format(startCalendar.time))
                }


                Text(stringResource(R.string.end_time), fontWeight = FontWeight.SemiBold, color = Color.White)
                OutlinedButton(
                    onClick = {
                        pickDateTime(context, endCalendar) { endCalendar = it }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text(sdf.format(endCalendar.time))
                }

                Text(stringResource(R.string.alert_type), fontWeight = FontWeight.SemiBold, color = Color.White)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedType == AlertWorker.TYPE_NOTIFICATION,
                        onClick = { selectedType = AlertWorker.TYPE_NOTIFICATION },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF00C2FF),
                            unselectedColor = Color.White.copy(alpha = 0.6f)
                        )
                    )
                    Text(stringResource(R.string.notifications), color = Color.White)
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = selectedType == AlertWorker.TYPE_ALARM,
                        onClick = { selectedType = AlertWorker.TYPE_ALARM },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF00C2FF),
                            unselectedColor = Color.White.copy(alpha = 0.6f)
                        )
                    )
                    Text(stringResource(R.string.alarm_sound), color = Color.White)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        startCalendar.timeInMillis,
                        endCalendar.timeInMillis,
                        selectedType
                    )
                },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF00C2FF))
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Helper - Date + Time Picker
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
private fun pickDateTime(
    context: android.content.Context,
    initial: Calendar,
    onPicked: (Calendar) -> Unit
) {
    val cal = initial.clone() as Calendar
    DatePickerDialog(
        context,
        { _: DatePicker, year, month, day ->
            cal.set(year, month, day)
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    cal.set(Calendar.HOUR_OF_DAY, hour)
                    cal.set(Calendar.MINUTE, minute)
                    cal.set(Calendar.SECOND, 0)
                    onPicked(cal)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
            ).show()
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}