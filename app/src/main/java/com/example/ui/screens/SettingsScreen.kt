package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationAdd
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ReminderSettings
import com.example.domain.ScreenHintId
import com.example.notifications.NotificationHelper
import com.example.ui.components.AdminMenuDialog
import com.example.ui.components.LibrarianScreenHintCard
import com.example.ui.components.pressScale
import com.example.util.formatTimePersian

@Composable
fun SettingsScreen(
    settings: ReminderSettings,
    companionName: String,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleBgMusic: (Boolean) -> Unit,
    onToggleTeasing: (Boolean) -> Unit,
    onOpenReminderSettings: () -> Unit,
    onSendTestNotification: () -> Unit,
    showScreenHint: Boolean = false,
    onDismissScreenHint: () -> Unit = {},
    onReplayTutorial: () -> Unit = {},
    onNotificationPermissionDenied: () -> Unit = {},
    currentStars: Int = 0,
    currentCoins: Int = 0,
    currentStage: Int = 1,
    onAdminAddStars: (Int, (String) -> Unit) -> Unit = { _, _ -> },
    onAdminSetStars: (Int, (String) -> Unit) -> Unit = { _, _ -> },
    onAdminAddCoins: (Int, (String) -> Unit) -> Unit = { _, _ -> },
    onAdminSetCoins: (Int, (String) -> Unit) -> Unit = { _, _ -> },
    onAdminSetStage: (Int, (String) -> Unit) -> Unit = { _, _ -> },
    onAdminUnlockAllItems: ((String) -> Unit) -> Unit = {},
    onAdminResetItems: ((String) -> Unit) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val testNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onSendTestNotification()
        } else {
            onNotificationPermissionDenied()
        }
    }

    var accessCodeInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showAdminDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "تنظیمات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "شخصی‌سازی صدا، لرزش، موسیقی و یادآورهای $companionName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showScreenHint) {
                item(key = "settings_librarian_hint") {
                    LibrarianScreenHintCard(
                        hintId = ScreenHintId.SETTINGS,
                        onDismiss = onDismissScreenHint
                    )
                }
            }

            item {
                SettingsSwitchCard(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "صداهای برنامه و صدای $companionName",
                    subtitle = "پخش افکت صوتی ملایم، صدای خوردن ستاره، تپش تخم و رشد کردن",
                    checked = settings.soundEnabled,
                    onCheckedChange = onToggleSound,
                    switchTag = "sound_settings_switch"
                )
            }

            item {
                SettingsSwitchCard(
                    icon = Icons.Rounded.Vibration,
                    title = "لرزش (ویبره)",
                    subtitle = "تپش قلب تخم، لرزش هنگام غذا خوردن، دکمه‌ها و اعلان‌های مرور",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = onToggleVibration,
                    switchTag = "vibration_settings_switch"
                )
            }

            item {
                SettingsSwitchCard(
                    icon = Icons.Rounded.MusicNote,
                    title = "موسیقی ملایم پس‌زمینه",
                    subtitle = "پخش آهنگ آرامش‌بخش در صفحه‌ی اصلی (به‌طور پیش‌فرض خاموش است)",
                    checked = settings.bgMusicEnabled,
                    onCheckedChange = onToggleBgMusic,
                    switchTag = "bg_music_settings_switch"
                )
            }

            item {
                SettingsSwitchCard(
                    icon = Icons.Rounded.SentimentVerySatisfied,
                    title = "شوخی‌های موجود",
                    subtitle = "شوخی‌های دوستانه و بامزه‌ی $companionName وقتی پشت‌سرهم دکمه‌ی «آسان» را می‌زنی",
                    checked = settings.teasingEnabled,
                    onCheckedChange = onToggleTeasing,
                    switchTag = "teasing_settings_switch"
                )
            }

            item {
                SettingsActionRowCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "یادآور و ساعت اعلان",
                    subtitle = if (settings.enabled) {
                        "فعال • یادآور روزانه ساعت ${formatTimePersian(settings.hour, settings.minute)}"
                    } else {
                        "غیرفعال"
                    },
                    onClick = onOpenReminderSettings,
                    rowTag = "settings_reminder_row"
                )
            }

            item {
                SettingsActionRowCard(
                    icon = Icons.Rounded.NotificationAdd,
                    title = "ارسال اعلان آزمایشی",
                    subtitle = "همین الان یک اعلان واقعی با لحن $companionName دریافت و امتحان کن",
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            testNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                        }
                    },
                    rowTag = "settings_test_notification_row"
                )
            }

            item {
                SettingsActionRowCard(
                    icon = Icons.Rounded.School,
                    title = "آموزش دوباره",
                    subtitle = "اجرای دوباره‌ی راهنمای گام‌به‌گام برنامه همراه با کتابدار",
                    onClick = onReplayTutorial,
                    rowTag = "settings_replay_tutorial_row"
                )
            }

            // Small Access Code Section at bottom
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("access_code_section")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = "کد دسترسی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = accessCodeInput,
                                onValueChange = {
                                    accessCodeInput = it
                                    if (errorMessage != null) errorMessage = null
                                },
                                placeholder = { Text("کد دسترسی...") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("access_code_input")
                            )

                            Button(
                                onClick = {
                                    if (accessCodeInput == "aNRavaGk11") {
                                        errorMessage = null
                                        accessCodeInput = ""
                                        showAdminDialog = true
                                    } else {
                                        errorMessage = "کد درست نیست"
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("access_code_submit_button")
                            ) {
                                Text("تأیید")
                            }
                        }

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.testTag("access_code_error_text")
                            )
                        }
                    }
                }
            }
        }

        AdminMenuDialog(
            show = showAdminDialog,
            onDismiss = { showAdminDialog = false },
            currentStars = currentStars,
            currentCoins = currentCoins,
            currentStage = currentStage,
            onAddStars = onAdminAddStars,
            onSetStars = onAdminSetStars,
            onAddCoins = onAdminAddCoins,
            onSetCoins = onAdminSetCoins,
            onSetStage = onAdminSetStage,
            onUnlockAllItems = onAdminUnlockAllItems,
            onResetItems = onAdminResetItems
        )
    }
}

@Composable
private fun SettingsActionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    rowTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .pressScale(interactionSource)
            .testTag(rowTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(switchTag)
            )
        }
    }
}
