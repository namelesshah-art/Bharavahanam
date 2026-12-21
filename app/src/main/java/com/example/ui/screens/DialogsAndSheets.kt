package com.example.ui.screens

import android.app.Activity
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BigRoundedActionButton
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachOrange
import com.example.ui.theme.PeachOrangeDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftCreamVariant
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.SoftMutedGrey
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.util.IntentHelpers

@Composable
fun OtpLoginDialog(
    currentPhone: String,
    currentName: String,
    onDismiss: () -> Unit,
    onVerifySuccess: (phone: String, name: String) -> Unit,
    onLogout: () -> Unit
) {
    var phone by remember { mutableStateOf(currentPhone) }
    var name by remember { mutableStateOf(currentName) }
    var otpSent by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (currentPhone.isNotBlank()) MintContainer else PeachContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (currentPhone.isNotBlank()) Icons.Rounded.VerifiedUser else Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = if (currentPhone.isNotBlank()) MintGreenDeep else PeachOrangeDeep
                        )
                    }
                }
                Column {
                    Text(
                        text = if (currentPhone.isNotBlank()) "Aapka Account" else "Mobile Number OTP",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Koi Password Nahi • Sirf OTP",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (currentPhone.isNotBlank() && !otpSent) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MintContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = currentName.ifBlank { "Bharavahanam Member" },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = SoftDarkGrey,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "+91 $currentPhone ✓ Verified",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MintGreenDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    BigRoundedActionButton(
                        text = "Logout / Number Badlo",
                        icon = Icons.Rounded.Logout,
                        containerColor = SoftCreamVariant,
                        contentColor = SoftDarkGrey,
                        minHeight = 52.dp,
                        onClick = {
                            onLogout()
                            phone = ""
                            name = ""
                        }
                    )
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Aapka Naam (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it.filter(Char::isDigit).take(10)
                            errorMsg = null
                        },
                        label = { Text("10-digit Mobile Number") },
                        prefix = { Text("+91 ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_phone_input")
                    )

                    if (otpSent) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SkyContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Demo OTP bheja gaya: 1234",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SkyBlueDeep,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = {
                                otpCode = it.filter(Char::isDigit).take(4)
                                errorMsg = null
                            },
                            label = { Text("4-digit OTP Daalo (1234)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input")
                        )
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(color = PeachOrangeDeep)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (currentPhone.isBlank() || otpSent) {
                TextButton(
                    modifier = Modifier.testTag("otp_confirm_button"),
                    onClick = {
                        if (!otpSent) {
                            if (phone.length == 10) {
                                otpSent = true
                                otpCode = "1234"
                                errorMsg = null
                            } else {
                                errorMsg = "Kripya 10-digit mobile number daalo"
                            }
                        } else {
                            if (otpCode == "1234" || otpCode.length == 4) {
                                onVerifySuccess(phone, name)
                            } else {
                                errorMsg = "Sahi 4-digit OTP daalo (demo: 1234)"
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (!otpSent) "OTP BHEJO" else "VERIFY KARO",
                        fontWeight = FontWeight.ExtraBold,
                        color = PeachOrangeDeep
                    )
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Theek Hai", fontWeight = FontWeight.Bold, color = PeachOrangeDeep)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Band Karo", color = SoftMutedGrey)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallBookSheet(
    helplinePhone: String,
    onDismiss: () -> Unit,
    onDirectCall: () -> Unit,
    onWhatsAppChat: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Call Karke Book Karo 📞",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = SoftDarkGrey,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Bharavahanam Helpline: +91 $helplinePhone\nHindi ya English mein seedhi baat karein!",
                style = MaterialTheme.typography.bodyMedium.copy(color = SoftMutedGrey)
            )
            Spacer(modifier = Modifier.height(4.dp))
            BigRoundedActionButton(
                text = "ABHI CALL KARO (+91 $helplinePhone)",
                icon = Icons.Rounded.Call,
                containerColor = PeachOrange,
                contentColor = SoftDarkGrey,
                minHeight = 60.dp,
                testTag = "sheet_direct_call_button",
                onClick = onDirectCall
            )
            BigRoundedActionButton(
                text = "WHATSAPP PAR BAAT KARO",
                icon = Icons.Rounded.Chat,
                containerColor = WhatsAppGreen,
                contentColor = WarmWhite,
                minHeight = 58.dp,
                testTag = "sheet_whatsapp_button",
                onClick = onWhatsAppChat
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
fun VoiceBookingDialog(
    onDismiss: () -> Unit,
    onSpokenText: (String) -> Unit
) {
    var fallbackError by remember { mutableStateOf(false) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val heard = matches?.firstOrNull()
            if (!heard.isNullOrBlank()) {
                onSpokenText(heard)
            }
        }
    }

    val sampleVoicePhrases = listOf(
        "Sector 14 se Railway Station, Tata Ace, Aaj",
        "Main Market se Model Town, Auto, Kal",
        "Bus Stand se Green Park, Bike",
        "Sadar Bazar se Shastri Nagar, Tempo 407"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = PeachContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = PeachOrangeDeep
                        )
                    }
                }
                Column {
                    Text(
                        text = "Bol Kar Book Karein 🎙️",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Bolein: \"Sector 14 se Station, Tata Ace\"",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BigRoundedActionButton(
                    text = "MIC DABAO AUR BOLO",
                    icon = Icons.Rounded.Mic,
                    containerColor = PeachOrange,
                    contentColor = SoftDarkGrey,
                    minHeight = 58.dp,
                    testTag = "voice_launch_mic_button",
                    onClick = {
                        try {
                            speechLauncher.launch(IntentHelpers.buildSpeechIntent())
                        } catch (_: Exception) {
                            fallbackError = true
                        }
                    }
                )

                if (fallbackError) {
                    Text(
                        text = "Is device mein mic service nahi mili — neeche tap karke try karein:",
                        style = MaterialTheme.typography.bodySmall.copy(color = PeachOrangeDeep)
                    )
                }

                Text(
                    text = "Ya ek tap mein example chuno:",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = SoftMutedGrey,
                        fontWeight = FontWeight.Bold
                    )
                )

                sampleVoicePhrases.forEach { phrase ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SoftCreamVariant,
                        border = BorderStroke(1.dp, WarmOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSpokenText(phrase) }
                    ) {
                        Text(
                            text = "“$phrase”",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SoftDarkGrey,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Band Karo", color = SoftMutedGrey)
            }
        }
    )
}
