package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.VehicleEntity
import com.example.data.vehicleDrawableRes
import com.example.ui.components.BigRoundedActionButton
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftPillBadge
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
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.util.IntentHelpers
import com.example.ui.viewmodel.BookingDraft
import com.example.ui.viewmodel.VoiceTarget
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    draft: BookingDraft,
    vehicles: List<VehicleEntity>,
    selectedVehicle: VehicleEntity?,
    adminDefaultPerKm: Int,
    onBack: () -> Unit,
    onSelectVehicle: (VehicleEntity) -> Unit,
    onPickupChange: (String) -> Unit,
    onDropChange: (String) -> Unit,
    onScheduleChange: (String) -> Unit,
    onDistanceChange: (Int) -> Unit,
    onPhotoSelected: (Uri?) -> Unit,
    onVoiceTap: (VoiceTarget) -> Unit,
    onSeePrice: () -> Unit,
    onWhatsAppBook: () -> Unit,
    onCallBook: () -> Unit,
    onClearForm: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showDatePicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoSelected(uri)
    }

    val effectivePerKm = selectedVehicle?.let {
        IntentHelpers.effectivePricePerKm(it.pricePerKm, adminDefaultPerKm)
    } ?: adminDefaultPerKm

    val totalFare = selectedVehicle?.let {
        IntentHelpers.calculateFare(it.basePrice, it.pricePerKm, adminDefaultPerKm, draft.distanceKm)
    } ?: 0

    val quickAreas = listOf("Sector 14", "Railway Station", "Main Market", "Bus Stand", "Model Town")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("booking_back_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = WarmWhite,
                        border = BorderStroke(1.dp, WarmOutline),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Peeche jao",
                                tint = SoftDarkGrey
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = draft.bookingMode,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Sirf 3 Aasan Steps — Bilkul WhatsApp jaisa",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                    )
                }
                if (draft.pickupLocation.isNotBlank() || draft.dropLocation.isNotBlank()) {
                    TextButton(
                        onClick = onClearForm,
                        modifier = Modifier.testTag("booking_clear_button")
                    ) {
                        Text(
                            text = "Saaf",
                            color = PeachOrangeDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Compact Vehicle Selector Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                vehicles.forEach { vehicle ->
                    val isSelected = selectedVehicle?.id == vehicle.id
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) PeachContainer else WarmWhite,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) PeachOrange else WarmOutline
                        ),
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .testTag("booking_vehicle_chip_${vehicle.imageKey}")
                            .clickable { onSelectVehicle(vehicle) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = vehicleDrawableRes(vehicle.imageKey)),
                                contentDescription = vehicle.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 44.dp, height = 34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column {
                                Text(
                                    text = vehicle.name,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isSelected) PeachOrangeDeep else SoftDarkGrey,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = "Rs ${vehicle.basePrice}+",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = SoftMutedGrey
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // STEP 1: Pickup Location
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StepTitleRow(
                        stepNum = "1",
                        title = "Kahan se uthana hai?",
                        badgeColor = MintContainer,
                        badgeTextColor = MintGreenDeep
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.pickupLocation,
                            onValueChange = onPickupChange,
                            placeholder = { Text("Location likho ya bolo") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    tint = MintGreenDeep
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintGreen,
                                unfocusedBorderColor = WarmOutline,
                                focusedContainerColor = CreamBackground,
                                unfocusedContainerColor = CreamBackground
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("booking_pickup_input")
                        )
                        VoiceMicSquareButton(
                            contentDescription = "Uthane ki location bolo",
                            containerColor = MintContainer,
                            tint = MintGreenDeep,
                            testTag = "booking_pickup_mic",
                            onClick = { onVoiceTap(VoiceTarget.PICKUP) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    QuickAreaChipsRow(
                        areas = quickAreas,
                        onPickArea = onPickupChange
                    )
                }
            }

            // STEP 2: Drop Location
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StepTitleRow(
                        stepNum = "2",
                        title = "Kahan pahuchana hai?",
                        badgeColor = PeachContainer,
                        badgeTextColor = PeachOrangeDeep
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.dropLocation,
                            onValueChange = onDropChange,
                            placeholder = { Text("Location likho ya bolo") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = PeachOrangeDeep
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PeachOrange,
                                unfocusedBorderColor = WarmOutline,
                                focusedContainerColor = CreamBackground,
                                unfocusedContainerColor = CreamBackground
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("booking_drop_input")
                        )
                        VoiceMicSquareButton(
                            contentDescription = "Pahuchane ki location bolo",
                            containerColor = PeachContainer,
                            tint = PeachOrangeDeep,
                            testTag = "booking_drop_mic",
                            onClick = { onVoiceTap(VoiceTarget.DROP) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    QuickAreaChipsRow(
                        areas = quickAreas.reversed(),
                        onPickArea = onDropChange
                    )
                }
            }

            // STEP 3: Kab chahiye? [Aaj / Kal / Date]
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StepTitleRow(
                        stepNum = "3",
                        title = "Kab chahiye?",
                        badgeColor = SkyContainer,
                        badgeTextColor = SkyBlueDeep
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val isCustomDate = draft.scheduleDate != "Aaj" && draft.scheduleDate != "Kal"
                        ScheduleOptionChip(
                            label = "Aaj",
                            selected = draft.scheduleDate == "Aaj",
                            modifier = Modifier.weight(1f),
                            testTag = "schedule_aaj",
                            onClick = { onScheduleChange("Aaj") }
                        )
                        ScheduleOptionChip(
                            label = "Kal",
                            selected = draft.scheduleDate == "Kal",
                            modifier = Modifier.weight(1f),
                            testTag = "schedule_kal",
                            onClick = { onScheduleChange("Kal") }
                        )
                        ScheduleOptionChip(
                            label = if (isCustomDate) draft.scheduleDate else "Date",
                            selected = isCustomDate,
                            icon = Icons.Rounded.CalendarMonth,
                            modifier = Modifier.weight(1.25f),
                            testTag = "schedule_date",
                            onClick = { showDatePicker = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Optional Saaman Photo Picker
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SoftCreamVariant,
                        border = BorderStroke(1.dp, WarmOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .testTag("booking_attach_photo")
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (draft.selectedPhotoUri != null) {
                                AsyncImage(
                                    model = draft.selectedPhotoUri,
                                    contentDescription = "Saaman photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Photo lag gayi ✓",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MintGreenDeep,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = draft.photoNote.ifBlank { "Badalne ke liye tap karein" },
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    tint = SkyBlueDeep
                                )
                                Text(
                                    text = "Saaman ki photo lagao (optional)",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = SoftDarkGrey,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // BIG BUTTON: PRICE DEKHO
            BigRoundedActionButton(
                text = "PRICE DEKHO",
                subText = "Pakka estimate turant dekho",
                containerColor = PeachOrange,
                contentColor = SoftDarkGrey,
                minHeight = 64.dp,
                testTag = "booking_price_dekho_button",
                onClick = onSeePrice
            )

            // Price Card + 2 Booking Buttons
            AnimatedVisibility(
                visible = draft.showPriceEstimate && selectedVehicle != null,
                enter = fadeIn() + expandVertically()
            ) {
                if (selectedVehicle != null) {
                    SoftCard(
                        containerColor = WarmWhite,
                        border = BorderStroke(2.dp, MintGreen),
                        cornerRadius = 26.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Image(
                                        painter = painterResource(id = vehicleDrawableRes(selectedVehicle.imageKey)),
                                        contentDescription = selectedVehicle.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = 64.dp, height = 50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Column {
                                        Text(
                                            text = selectedVehicle.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                        Text(
                                            text = "${selectedVehicle.capacityLabel} • ${draft.scheduleDate}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "₹$totalFare",
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            color = MintGreenDeep,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.testTag("booking_total_fare")
                                    )
                                    Text(
                                        text = "approx total",
                                        style = MaterialTheme.typography.labelSmall.copy(color = SoftMutedGrey)
                                    )
                                }
                            }

                            SoftPillBadge(
                                text = "Pakka Bhada • Koi Hidden Charge Nahi",
                                backgroundColor = MintContainer,
                                contentColor = MintGreenDeep,
                                icon = Icons.Rounded.Verified
                            )

                            // Distance Adjust Slider
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Doori (Distance): ${draft.distanceKm} km",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = SoftDarkGrey,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "Base ₹${selectedVehicle.basePrice} + ${draft.distanceKm}×₹$effectivePerKm",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                    )
                                }
                                Slider(
                                    value = draft.distanceKm.toFloat(),
                                    onValueChange = { onDistanceChange(it.toInt()) },
                                    valueRange = 1f..60f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = PeachOrangeDeep,
                                        activeTrackColor = PeachOrange
                                    )
                                )
                            }

                            // 2 BIG BUTTONS: [WHATSAPP PAR BOOK KARO] [CALL KARO]
                            BigRoundedActionButton(
                                text = "WHATSAPP PAR BOOK KARO",
                                icon = Icons.Rounded.Chat,
                                containerColor = WhatsAppGreen,
                                contentColor = WarmWhite,
                                minHeight = 60.dp,
                                testTag = "booking_whatsapp_button",
                                onClick = onWhatsAppBook
                            )

                            BigRoundedActionButton(
                                text = "CALL KARO",
                                icon = Icons.Rounded.Call,
                                containerColor = SkyBlue,
                                contentColor = SoftDarkGrey,
                                minHeight = 58.dp,
                                testTag = "booking_call_button",
                                onClick = onCallBook
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val fmt = SimpleDateFormat("dd MMM", Locale.getDefault())
                            onScheduleChange(fmt.format(Date(millis)))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Theek Hai")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Band Karo")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun StepTitleRow(
    stepNum: String,
    title: String,
    badgeColor: androidx.compose.ui.graphics.Color,
    badgeTextColor: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = badgeColor,
            modifier = Modifier.size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stepNum,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = badgeTextColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                color = SoftDarkGrey,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        )
    }
}

@Composable
private fun VoiceMicSquareButton(
    contentDescription: String,
    containerColor: androidx.compose.ui.graphics.Color,
    tint: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun QuickAreaChipsRow(
    areas: List<String>,
    onPickArea: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        areas.forEach { area ->
            Surface(
                shape = RoundedCornerShape(50),
                color = SoftCreamVariant,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { onPickArea(area) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = area,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SoftMutedGrey,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleOptionChip(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SkyBlue else SoftCreamVariant,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) SkyBlueDeep.copy(alpha = 0.45f) else WarmOutline
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(18.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SoftDarkGrey,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SkyBlueDeep,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = SoftDarkGrey,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
