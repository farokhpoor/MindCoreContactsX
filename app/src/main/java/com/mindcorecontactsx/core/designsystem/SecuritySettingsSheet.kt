package com.mindcorecontactsx.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindcorecontactsx.core.security.AutoLockTimeout
import com.mindcorecontactsx.core.security.BiometricStatus
import com.mindcorecontactsx.core.security.SecuritySessionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsSheet(
    state: SecuritySessionUiState,
    onDismiss: () -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onToggleCryptoBinding: (Boolean) -> Unit,
    onToggleVaultBiometric: (Boolean) -> Unit,
    onToggleBackupBiometric: (Boolean) -> Unit,
    onTogglePreventScreenshots: (Boolean) -> Unit,
    onSelectAutoLockTimeout: (AutoLockTimeout) -> Unit,
    onSetFallbackPasscode: (String) -> Boolean,
    onClearFallbackPasscode: () -> Unit,
    onEnrollBiometricClick: () -> Unit,
    onLockNowClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPasscodeEditor by remember { mutableStateOf(false) }
    var newPasscode by remember { mutableStateOf("") }
    var passcodeFeedback by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .border(1.dp, GlassBorderMint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "لایه احراز هویت بیومتریک",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "AndroidX Biometric + Android Keystore AES-256",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Hardware & Session Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (state.biometricStatus.canUseSystemPrompt) {
                            NeonMint.copy(alpha = 0.4f)
                        } else {
                            GoldAccent.copy(alpha = 0.45f)
                        },
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (state.biometricStatus.canUseSystemPrompt) NeonMint else GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = state.biometricStatus.displayLabelFa,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    state.lastAuthMethod?.let { method ->
                        Text(
                            text = "آخرین تأیید نشست: ${method.labelFa}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (state.isCryptoVerified) {
                        Text(
                            text = "اتصال رمزنگاری CryptoObject در Keystore تأیید شد",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NeonMint
                        )
                    }
                }
            }

            if (state.biometricStatus == BiometricStatus.NONE_ENROLLED) {
                OutlinedButton(
                    onClick = onEnrollBiometricClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ثبت اثر انگشت یا چهره در تنظیمات اندروید", fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Security Toggles
            SecurityToggleRow(
                title = "قفل بیومتریک ورود به برنامه",
                subtitle = "الزام احراز هویت برای مشاهده مخاطبین و اطلاعات",
                checked = state.config.isAppLockEnabled,
                onCheckedChange = onToggleAppLock
            )

            SecurityToggleRow(
                title = "اتصال سخت‌افزاری Keystore (CryptoObject)",
                subtitle = "اعتبارسنجی کلید AES-256-GCM با اثر انگشت قوی",
                checked = state.config.useCryptoObjectBinding,
                enabled = state.biometricStatus == BiometricStatus.AVAILABLE_STRONG,
                onCheckedChange = onToggleCryptoBinding
            )

            SecurityToggleRow(
                title = "قفل اختصاصی صندوق خصوصی (Vault)",
                subtitle = "احراز هویت مجدد در هر بار ورود به صندوق مخفی",
                checked = state.config.requireBiometricForVault,
                onCheckedChange = onToggleVaultBiometric
            )

            SecurityToggleRow(
                title = "تأیید بیومتریک برای بک‌آپ و بازیابی",
                subtitle = "محافظت از عملیات ساخت و بازیابی فایل .mcxbak",
                checked = state.config.requireBiometricForBackup,
                onCheckedChange = onToggleBackupBiometric
            )

            SecurityToggleRow(
                title = "مسدودسازی اسکرین‌شات و Recents",
                subtitle = "جلوگیری از ثبت تصویر صفحه در پس‌زمینه سیستم",
                checked = state.config.preventScreenshots,
                onCheckedChange = onTogglePreventScreenshots
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Auto-Lock Timeout Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "قفل خودکار پس از رفتن به پس‌زمینه",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AutoLockTimeout.entries) { option ->
                        FilterChip(
                            selected = state.config.autoLockTimeout == option,
                            onClick = { onSelectAutoLockTimeout(option) },
                            label = { Text(option.labelFa, fontSize = 12.sp) },
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Fallback Passcode Management
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "رمز عبور پشتیبان برنامه",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (state.config.hasFallbackPasscode) "فعال (رمزنگاری PBKDF2-SHA256)" else "تنظیم نشده",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row {
                        TextButton(onClick = { showPasscodeEditor = !showPasscodeEditor }) {
                            Text(if (state.config.hasFallbackPasscode) "تغییر" else "تنظیم")
                        }
                        if (state.config.hasFallbackPasscode) {
                            TextButton(onClick = {
                                onClearFallbackPasscode()
                                passcodeFeedback = "رمز عبور پشتیبان حذف شد."
                            }) {
                                Text("حذف", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                if (showPasscodeEditor) {
                    OutlinedTextField(
                        value = newPasscode,
                        onValueChange = { newPasscode = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("رمز عبور جدید (حداقل ۴ کاراکتر)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            val ok = onSetFallbackPasscode(newPasscode)
                            if (ok) {
                                newPasscode = ""
                                showPasscodeEditor = false
                                passcodeFeedback = "رمز عبور پشتیبان با موفقیت ذخیره شد."
                            } else {
                                passcodeFeedback = "رمز عبور باید حداقل ۴ کاراکتر باشد."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("ذخیره رمز پشتیبان", fontWeight = FontWeight.Bold)
                    }
                }

                passcodeFeedback?.let { feedback ->
                    Text(
                        text = feedback,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Lock Now Button
            Button(
                onClick = {
                    onDismiss()
                    onLockNowClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("قفل فوری برنامه", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SecurityToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = NeonMint
            )
        )
    }
}
