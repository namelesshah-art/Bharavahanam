package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CreamBackground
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
import com.example.ui.theme.WarmHoneyContainer
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite

@Composable
fun HomeScreen(
    loggedInPhone: String,
    bookingsCount: Int,
    onGharShiftClick: () -> Unit,
    onSaamanBhejnaClick: () -> Unit,
    onBikeClick: () -> Unit,
    onCallClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onPhotoPriceClick: () -> Unit,
    onAiSaathiClick: () -> Unit,
    onOtpClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WarmHoneyContainer.copy(alpha = 0.45f), CreamBackground, CreamBackground)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            // Top bar: Brand + OTP Login Chip + My Bookings
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PeachOrange,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.LocalShipping,
                                contentDescription = "Bharavahanam logo",
                                tint = WarmWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SoftDarkGrey
                            )
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PeachOrangeDeep,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onHistoryClick,
                        modifier = Modifier.testTag("home_history_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Surface(
                                shape = CircleShape,
                                color = WarmWhite,
                                border = BorderStroke(1.dp, WarmOutline),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = "Meri Bookings",
                                        tint = SoftDarkGrey,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (bookingsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(PeachOrangeDeep),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (bookingsCount > 9) "9+" else "$bookingsCount",
                                        color = WarmWhite,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (loggedInPhone.isNotBlank()) MintContainer else WarmWhite,
                        border = BorderStroke(
                            1.dp,
                            if (loggedInPhone.isNotBlank()) MintGreen else WarmOutline
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("home_otp_button")
                            .clickable(onClick = onOtpClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (loggedInPhone.isNotBlank()) {
                                    Icons.Rounded.VerifiedUser
                                } else {
                                    Icons.Rounded.Person
                                },
                                contentDescription = "OTP Login",
                                tint = if (loggedInPhone.isNotBlank()) MintGreenDeep else PeachOrangeDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (loggedInPhone.isNotBlank()) {
                                    "••${loggedInPhone.takeLast(4)}"
                                } else {
                                    "OTP Login"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (loggedInPhone.isNotBlank()) MintGreenDeep else SoftDarkGrey,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Warm Greeting Banner with Cute Family Shifting Illustration
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = WarmWhite,
                border = BorderStroke(1.dp, WarmOutline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 5.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = PeachOrange.copy(alpha = 0.16f),
                        spotColor = SoftDarkGrey.copy(alpha = 0.10f)
                    )
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_home_hero),
                            contentDescription = "Happy Indian family shifting home with Bharavahanam",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            WarmWhite.copy(alpha = 0.25f),
                                            WarmWhite
                                        )
                                    )
                                )
                        )
                    }
                    Column(
                        modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 16.dp)
                    ) {
                        Text(
                            text = "Namaste 🙏, Kahan Saaman Bhejna Hai?",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = SoftDarkGrey,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                lineHeight = 27.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Parivaar jaisa bharosa • Safe delivery, seedha rate",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SoftMutedGrey
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ONLY 4 BIG SOFT BUTTONS
            BigHomeChoiceButton(
                emoji = "🏠",
                title = "GHAR SHIFT KARNA HAI",
                subtitle = "1 BHK, 2 BHK, 3 BHK • Safe Shifting",
                containerColor = PeachOrange,
                iconBgColor = WarmWhite.copy(alpha = 0.85f),
                iconTint = PeachOrangeDeep,
                fallbackIcon = Icons.Rounded.HomeWork,
                contentColor = SoftDarkGrey,
                testTag = "home_btn_ghar_shift",
                onClick = onGharShiftClick
            )

            Spacer(modifier = Modifier.height(14.dp))

            BigHomeChoiceButton(
                emoji = "🚚",
                title = "SAAMAN BHEJNA HAI",
                subtitle = "Auto, Tata Ace, Pickup, Tempo, Truck",
                containerColor = SkyBlue,
                iconBgColor = WarmWhite.copy(alpha = 0.88f),
                iconTint = SkyBlueDeep,
                fallbackIcon = Icons.Rounded.LocalShipping,
                contentColor = SoftDarkGrey,
                testTag = "home_btn_saaman_bhejna",
                onClick = onSaamanBhejnaClick
            )

            Spacer(modifier = Modifier.height(14.dp))

            BigHomeChoiceButton(
                emoji = "🏍️",
                title = "BIKE BHEJNI HAI",
                subtitle = "Fast Parcel & Bike • Rs 49 se shuru",
                containerColor = MintGreen,
                iconBgColor = WarmWhite.copy(alpha = 0.88f),
                iconTint = MintGreenDeep,
                fallbackIcon = Icons.Rounded.TwoWheeler,
                contentColor = SoftDarkGrey,
                testTag = "home_btn_bike",
                onClick = onBikeClick
            )

            Spacer(modifier = Modifier.height(14.dp))

            BigHomeChoiceButton(
                emoji = "📞",
                title = "CALL KARKE BOOK KARO",
                subtitle = "Direct phone ya WhatsApp par baat karo",
                containerColor = WarmWhite,
                iconBgColor = PeachContainer,
                iconTint = PeachOrangeDeep,
                fallbackIcon = Icons.Rounded.Call,
                contentColor = SoftDarkGrey,
                border = BorderStroke(2.dp, PeachOrange.copy(alpha = 0.7f)),
                testTag = "home_btn_call",
                onClick = onCallClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Gentle Voice & Photo Helper Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HelperPillChip(
                    icon = Icons.Rounded.Mic,
                    label = "Bol Kar Book",
                    subLabel = "Voice Booking",
                    bg = SoftCreamVariant,
                    iconBg = PeachContainer,
                    iconTint = PeachOrangeDeep,
                    modifier = Modifier.weight(1f),
                    testTag = "home_voice_button",
                    onClick = onVoiceClick
                )
                HelperPillChip(
                    icon = Icons.Rounded.CameraAlt,
                    label = "AI Photo Price",
                    subLabel = "Estimate Pucho",
                    bg = SoftCreamVariant,
                    iconBg = SkyContainer,
                    iconTint = SkyBlueDeep,
                    modifier = Modifier.weight(1f),
                    testTag = "home_photo_button",
                    onClick = onPhotoPriceClick
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            HelperPillChip(
                icon = Icons.Rounded.AutoAwesome,
                label = "AI Saathi se Pucho",
                subLabel = "Sahi gaadi, rate & packing tips",
                bg = PeachContainer.copy(alpha = 0.72f),
                iconBg = WarmWhite,
                iconTint = PeachOrangeDeep,
                modifier = Modifier.fillMaxWidth(),
                testTag = "home_ai_saathi_button",
                onClick = onAiSaathiClick
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BigHomeChoiceButton(
    emoji: String,
    title: String,
    subtitle: String,
    containerColor: Color,
    iconBgColor: Color,
    iconTint: Color,
    fallbackIcon: ImageVector,
    contentColor: Color,
    border: BorderStroke? = null,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = containerColor.copy(alpha = 0.45f),
                spotColor = SoftDarkGrey.copy(alpha = 0.14f)
            )
            .clip(shape)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = shape,
        color = containerColor,
        border = border
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = iconBgColor,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = emoji,
                        fontSize = 26.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        fontSize = 18.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = contentColor.copy(alpha = 0.80f),
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HelperPillChip(
    icon: ImageVector,
    label: String,
    subLabel: String,
    bg: Color,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(shape)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = iconBg,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = SoftDarkGrey,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SoftMutedGrey
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
