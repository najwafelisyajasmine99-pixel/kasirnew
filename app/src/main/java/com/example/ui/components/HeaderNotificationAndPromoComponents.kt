package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppHeaderNotification
import com.example.domain.model.NotificationSeverity
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

fun decodeImageDataUriToAndroidBitmap(raw: String): Bitmap? {
    val trimmed = raw.trim()
    if (!trimmed.startsWith("data:image", ignoreCase = true)) return null
    val commaIdx = trimmed.indexOf(',')
    if (commaIdx <= 0 || commaIdx >= trimmed.length - 1) return null
    return runCatching {
        val base64Payload = trimmed.substring(commaIdx + 1)
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val bytes = Base64.decode(base64Payload, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}

fun decodeImageDataUriBitmap(raw: String): ImageBitmap? =
    decodeImageDataUriToAndroidBitmap(raw)?.asImageBitmap()

@Composable
fun WelcomeTopPopupBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = slideInVertically(tween(260)) { -it } + fadeIn(tween(220)),
        exit = slideOutVertically(tween(220)) { -it } + fadeOut(tween(180)),
        modifier = modifier
    ) {
        if (!message.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .testTag("welcome_top_popup_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = SuccessGreenContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Berhasil Masuk",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = SlateTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("welcome_top_popup_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup Ucapan Selamat Datang",
                                tint = SlateTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderNotificationPopupDialog(
    notification: AppHeaderNotification,
    onActionClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val (accent, container, icon) = when (notification.severity) {
        NotificationSeverity.ERROR -> Triple(DangerRed, DangerRedContainer, Icons.Default.ErrorOutline)
        NotificationSeverity.WARNING -> Triple(WarningAmber, WarningAmberContainer, Icons.Default.WarningAmber)
        NotificationSeverity.SUCCESS -> Triple(SuccessGreen, SuccessGreenContainer, Icons.Default.CheckCircle)
        NotificationSeverity.INFO -> Triple(PrimaryBlue, PrimaryBlueContainer, Icons.Default.Info)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                color = container,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                }
            }
        },
        title = {
            Text(
                text = notification.title,
                fontWeight = FontWeight.Bold,
                color = SlateTextPrimary
            )
        },
        text = {
            Text(
                text = notification.message,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateTextPrimary
            )
        },
        confirmButton = {
            if (notification.targetAction != "NONE") {
                Button(
                    onClick = {
                        onDismiss()
                        onActionClick(notification.targetAction)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.testTag("header_notification_popup_action_button")
                ) {
                    Text(if (notification.targetAction == "PUSAT_COIN") "Buka Pusat Koin" else "Buka Setup")
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.testTag("header_notification_popup_ok_button")
                ) {
                    Text("Mengerti")
                }
            }
        },
        dismissButton = {
            if (notification.targetAction != "NONE") {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("header_notification_popup_dismiss_button")
                ) {
                    Text("Tutup")
                }
            }
        }
    )
}

@Composable
fun HeaderNotificationStrip(
    notification: AppHeaderNotification?,
    onActionClick: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = notification != null,
        enter = expandVertically(tween(220)) + fadeIn(tween(200)),
        exit = shrinkVertically(tween(180)) + fadeOut(tween(160)),
        modifier = modifier
    ) {
        if (notification != null) {
            val (bg, fg, icon) = when (notification.severity) {
                NotificationSeverity.ERROR -> Triple(DangerRedContainer, DangerRed, Icons.Default.ErrorOutline)
                NotificationSeverity.WARNING -> Triple(WarningAmberContainer, WarningAmber, Icons.Default.WarningAmber)
                NotificationSeverity.SUCCESS -> Triple(SuccessGreenContainer, SuccessGreen, Icons.Default.CheckCircle)
                NotificationSeverity.INFO -> Triple(PrimaryBlueContainer, PrimaryBlue, Icons.Default.Info)
            }
            Surface(
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = notification.targetAction != "NONE") {
                        onActionClick(notification.targetAction)
                        onDismiss()
                    }
                    .testTag("header_active_notification_strip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 7.dp, bottom = 7.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = notification.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (notification.targetAction != "NONE") {
                        TextButton(
                            onClick = {
                                onActionClick(notification.targetAction)
                                onDismiss()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (notification.targetAction == "PUSAT_COIN") "Pusat Coin" else "Setup",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = fg
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("header_strip_dismiss_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup Notifikasi",
                            tint = SlateTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

