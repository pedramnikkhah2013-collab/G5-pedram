package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ReminderSettings
import com.example.notifications.NotificationHelper
import com.example.util.formatTimePersian
import com.example.util.toPersianDigits

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderSettingsSheet(
    settings: ReminderSettings,
    onDismiss: () -> Unit,
    onSave: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onSendTestNotification: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var enabled by remember(settings) { mutableStateOf(settings.enabled) }
    var hour by remember(settings) { mutableIntStateOf(settings.hour) }
    var minute by remember(settings) { mutableIntStateOf(settings.minute) }
    var permissionDeniedWarning by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            permissionDeniedWarning = false
            enabled = true
        } else {
            permissionDeniedWarning = true
            enabled = false
        }
    }

    val testPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            permissionDeniedWarning = false
            onSendTestNotification()
        } else {
            permissionDeniedWarning = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "یادآور روزانه مرور",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "فعال‌سازی اعلان‌های مرور",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "به محض رسیدن زمان مرور کارت‌ها (۲۰ دقیقه، ۱ روز یا ۲ روز) و در ساعت روزانه اعلان ارسال می‌شود",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = enabled,
                        onCheckedChange = { wantsEnabled ->
                            if (wantsEnabled &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            } else {
                                enabled = wantsEnabled
                                permissionDeniedWarning = false
                            }
                        },
                        modifier = Modifier.testTag("reminder_enabled_switch")
                    )
                }
            }

            if (permissionDeniedWarning) {
                Text(
                    text = "برای دریافت اعلان‌ها، لطفاً دسترسی ارسال اعلان (Notifications) را در تنظیمات گوشی اجازه دهید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (enabled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ساعت یادآور",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Quick Presets
                    val presets = listOf(
                        9 to 0 to "صبح ۹:۰۰",
                        13 to 0 to "ظهر ۱۳:۰۰",
                        18 to 0 to "عصر ۱۸:۰۰",
                        20 to 30 to "شب ۲۰:۳۰"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presets.forEach { (timePair, label) ->
                            val (pHour, pMin) = timePair
                            FilterChip(
                                selected = hour == pHour && minute == pMin,
                                onClick = {
                                    hour = pHour
                                    minute = pMin
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    // Fine Hour/Minute Stepper
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { hour = (hour + 1) % 24 },
                                    modifier = Modifier.testTag("hour_plus_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "افزایش ساعت")
                                }
                                Text(
                                    text = "${hour.toString().padStart(2, '0').toPersianDigits()} ساعت",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(
                                    onClick = { hour = (hour + 23) % 24 },
                                    modifier = Modifier.testTag("hour_minus_button")
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "کاهش ساعت")
                                }
                            }

                            Text(
                                text = formatTimePersian(hour, minute),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { minute = (minute + 15) % 60 },
                                    modifier = Modifier.testTag("minute_plus_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "افزایش دقیقه")
                                }
                                Text(
                                    text = "${minute.toString().padStart(2, '0').toPersianDigits()} دقیقه",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(
                                    onClick = { minute = (minute + 45) % 60 },
                                    modifier = Modifier.testTag("minute_minus_button")
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "کاهش دقیقه")
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            testPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("test_notification_button")
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تست اعلان")
                }

                Button(
                    onClick = {
                        onSave(enabled, hour, minute)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_reminder_button")
                ) {
                    Text("ذخیره تنظیمات")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
