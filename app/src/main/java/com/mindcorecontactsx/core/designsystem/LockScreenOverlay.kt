package com.mindcorecontactsx.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindcorecontactsx.core.security.BiometricStatus

@Composable
fun LockScreenOverlay(
    biometricStatus: BiometricStatus = BiometricStatus.AVAILABLE_STRONG,
    useCryptoBinding: Boolean = true,
    hasFallbackPasscode: Boolean = false,
    isLockedOut: Boolean = false,
    errorMessage: String? = null,
    onAuthenticateClick: () -> Unit,
    onUnlockWithPasscode: (String) -> Unit = {},
    onCreateFallbackPasscode: (String) -> Unit = {},
    onEnrollBiometricClick: () -> Unit = {},
    onContinueWithoutEnrollment: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    var showPasscodeEntry by remember(biometricStatus, hasFallbackPasscode, isLockedOut) {
        mutableStateOf(
            (!biometricStatus.canUseSystemPrompt && hasFallbackPasscode) ||
                (isLockedOut && hasFallbackPasscode)
        )
    }
    var showCreatePasscode by remember { mutableStateOf(false) }
    var passcodeInput by remember { mutableStateOf("") }
    var passcodeVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        EmeraldObsidian,
                        CyberSlate,
                        EmeraldObsidian
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Guardian Radar Mode Badge
            Card(
                shape = RoundedCornerShape(50.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x2200FF9D)),
                modifier = Modifier.border(1.dp, GlassBorderMint, CircleShape)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                if (biometricStatus.canUseSystemPrompt) NeonMint else GoldAccent,
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (biometricStatus == BiometricStatus.AVAILABLE_STRONG && useCryptoBinding) {
                            "GUARDIAN • KEYSTORE BIOMETRIC"
                        } else {
                            "GUARDIAN MODE • SAFEGUARD"
                        },
                        color = if (biometricStatus.canUseSystemPrompt) NeonMint else GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Radar Ping Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .scale(pulseScale)
                        .background(RadarGlowBrush, CircleShape)
                        .border(1.dp, Color(0x4400FF9D), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .background(CyberSlate, CircleShape)
                        .border(2.dp, NeonMint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (biometricStatus.canUseSystemPrompt) {
                                Icons.Default.Fingerprint
                            } else {
                                Icons.Default.Shield
                            },
                            contentDescription = "Biometric Lock",
                            modifier = Modifier.size(48.dp),
                            tint = NeonMint
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (biometricStatus.canUseSystemPrompt) "LOCKED" else "GUARD",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NeonMint
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "MindCore Contacts X",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "جهت دسترسی به مخاطبین، صندوق خصوصی و بک‌آپ‌های رمزنگاری‌شده، هویت خود را تأیید کنید",
                style = MaterialTheme.typography.bodyMedium,
                color = DarkOnSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Biometric hardware status pill
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSlateVariant.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (biometricStatus.canUseSystemPrompt) NeonMint.copy(alpha = 0.35f)
                        else GoldAccent.copy(alpha = 0.45f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (biometricStatus.canUseSystemPrompt) NeonMint else GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = biometricStatus.displayLabelFa,
                        color = CloudWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x33EF4444)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ErrorRed, RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFFF9999),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Biometric Authentication Action
            if (biometricStatus.canUseSystemPrompt) {
                Button(
                    onClick = onAuthenticateClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonMint,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "تأیید هویت بیومتریک و ورود",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (hasFallbackPasscode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = { showPasscodeEntry = !showPasscodeEntry }) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showPasscodeEntry) "بستن ورود با رمز پشتیبان" else "ورود با رمز عبور پشتیبان برنامه",
                            color = ElectricCyan,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Passcode Unlock Form (when fallback passcode is configured)
            AnimatedVisibility(visible = showPasscodeEntry && hasFallbackPasscode) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .border(1.dp, GlassBorderMint, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberSlate)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "ورود با رمز عبور پشتیبان",
                            color = CloudWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        OutlinedTextField(
                            value = passcodeInput,
                            onValueChange = { passcodeInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("رمز عبور برنامه") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (passcodeVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = { passcodeVisible = !passcodeVisible }) {
                                    Icon(
                                        imageVector = if (passcodeVisible) {
                                            Icons.Default.Visibility
                                        } else {
                                            Icons.Default.VisibilityOff
                                        },
                                        contentDescription = null,
                                        tint = DarkOnSurfaceVariant
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonMint,
                                unfocusedBorderColor = DarkOnSurfaceVariant.copy(alpha = 0.4f),
                                focusedTextColor = CloudWhite,
                                unfocusedTextColor = CloudWhite
                            )
                        )
                        Button(
                            onClick = {
                                val attempt = passcodeInput
                                passcodeInput = ""
                                onUnlockWithPasscode(attempt)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("بازگشایی برنامه", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // When device has no enrolled biometric or device credential yet
            if (!biometricStatus.canUseSystemPrompt && !hasFallbackPasscode) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (biometricStatus == BiometricStatus.NONE_ENROLLED) {
                        Button(
                            onClick = onEnrollBiometricClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonMint,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ثبت اثر انگشت / قفل در تنظیمات سیستم", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = { showCreatePasscode = !showCreatePasscode },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan)
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تنظیم رمز عبور امن برای برنامه", fontWeight = FontWeight.Bold)
                    }

                    AnimatedVisibility(visible = showCreatePasscode) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CyberSlate)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "رمز عبور حداقل ۴ کاراکتری تعیین کنید (ذخیره‌سازی با PBKDF2-SHA256)",
                                    color = DarkOnSurfaceVariant,
                                    fontSize = 12.sp
                                )
                                OutlinedTextField(
                                    value = passcodeInput,
                                    onValueChange = { passcodeInput = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("رمز عبور جدید") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    visualTransformation = PasswordVisualTransformation(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Button(
                                    onClick = {
                                        val candidate = passcodeInput
                                        passcodeInput = ""
                                        onCreateFallbackPasscode(candidate)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonMint,
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text("ذخیره رمز و ورود ایمن", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    TextButton(onClick = onContinueWithoutEnrollment) {
                        Text(
                            text = "ورود موقت (سخت‌افزار بیومتریک تنظیم نشده)",
                            color = DarkOnSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
