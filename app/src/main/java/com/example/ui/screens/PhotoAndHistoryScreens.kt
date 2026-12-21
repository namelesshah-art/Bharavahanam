package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.VehicleEntity
import com.example.data.vehicleDrawableRes
import com.example.ui.components.BigRoundedActionButton
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftCoralContainer
import com.example.ui.theme.SoftCoralDeep
import com.example.ui.theme.SoftCreamVariant
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.SoftMutedGrey
import com.example.ui.theme.WarmHoneyContainer
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.util.IntentHelpers
import com.example.ui.viewmodel.PhotoAiState

private data class SaamanItemHint(
    val label: String,
    val approxWeightKg: Int
)

private val saamanPresets = listOf(
    SaamanItemHint("Parcel / Dabba", 12),
    SaamanItemHint("Cycle / Small Box", 45),
    SaamanItemHint("Fridge / Washing Machine", 95),
    SaamanItemHint("Sofa / Double Bed", 320),
    SaamanItemHint("1 BHK Poora Saaman", 480),
    SaamanItemHint("Dukaan ka Maal", 700),
    SaamanItemHint("2 BHK Ghar Shift", 1250),
    SaamanItemHint("Office / 3 BHK", 2500),
    SaamanItemHint("Bada Factory Load", 5500)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoPriceEstimatorScreen(
    vehicles: List<VehicleEntity>,
    adminDefaultPerKm: Int,
    photoAiState: PhotoAiState,
    onAnalyzePhotoWithAi: (Uri, String) -> Unit,
    onResetPhotoAi: () -> Unit,
    onBack: () -> Unit,
    onBookRecommended: (VehicleEntity, Uri?, String) -> Unit,
    onSendPhotoWhatsApp: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedHints by remember { mutableStateOf(setOf<String>()) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            onResetPhotoAi()
        }
    }

    val totalWeightKg = remember(selectedHints) {
        saamanPresets.filter { it.label in selectedHints }.sumOf { it.approxWeightKg }
    }

    val aiSuccess = (photoAiState as? PhotoAiState.Success)?.analysis

    val recommendedVehicle = remember(aiSuccess, totalWeightKg, vehicles) {
        if (vehicles.isEmpty()) null
        else if (aiSuccess != null) {
            vehicles.firstOrNull {
                it.name.equals(aiSuccess.recommendedVehicleName, ignoreCase = true)
            } ?: vehicles.firstOrNull { it.maxWeightKg >= aiSuccess.estimatedWeightKg }
                ?: vehicles.last()
        } else {
            vehicles.firstOrNull { it.maxWeightKg >= totalWeightKg.coerceAtLeast(15) }
                ?: vehicles.last()
        }
    }

    val noteSummary = when {
        aiSuccess != null -> aiSuccess.detectedItems.joinToString(", ")
        selectedHints.isNotEmpty() -> selectedHints.joinToString(", ")
        else -> "Saaman photo estimate"
    }
    val displayWeight = aiSuccess?.estimatedWeightKg ?: totalWeightKg
    val estimatedLocalFare = recommendedVehicle?.let {
        IntentHelpers.calculateFare(it.basePrice, it.pricePerKm, adminDefaultPerKm, 8)
    } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("photo_back_button")) {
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
                Column {
                    Text(
                        text = "AI Photo Price Estimator 📸",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Photo lagao • AI sahi gaadi aur rate batayega",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                    )
                }
            }

            // Photo Picker Card (zero-permission Android Photo Picker)
            SoftCard(
                containerColor = if (pickedUri != null) WarmWhite else SkyContainer,
                border = BorderStroke(1.5.dp, if (pickedUri != null) MintGreen else SkyBlue),
                onClick = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("photo_picker_card")
            ) {
                if (pickedUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    ) {
                        AsyncImage(
                            model = pickedUri,
                            contentDescription = "Chuni hui saaman ki photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WarmWhite.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Photo Badlo",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SkyBlueDeep,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = WarmWhite,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Gallery se photo chuno",
                                    tint = SkyBlueDeep,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Yahan tap karke photo chuno",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SoftDarkGrey,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Photo aapke phone se safe gallery se aayegi",
                            style = MaterialTheme.typography.bodySmall.copy(color = SkyBlueDeep)
                        )
                    }
                }
            }

            // Live AI Photo Analyze Button
            if (pickedUri != null) {
                BigRoundedActionButton(
                    text = if (photoAiState is PhotoAiState.Loading) {
                        "AI PHOTO DEKH RAHA HAI..."
                    } else {
                        "AI SE PHOTO CHECK KARO"
                    },
                    subText = "Asli saaman pehchan kar best gaadi batayega",
                    icon = Icons.Rounded.AutoAwesome,
                    containerColor = PeachOrange,
                    contentColor = SoftDarkGrey,
                    enabled = photoAiState !is PhotoAiState.Loading,
                    minHeight = 60.dp,
                    testTag = "photo_ai_analyze_button",
                    onClick = {
                        pickedUri?.let { uri ->
                            onAnalyzePhotoWithAi(uri, selectedHints.joinToString(", "))
                        }
                    }
                )
            }

            // AI Loading / Error / Result Card
            when (photoAiState) {
                is PhotoAiState.Loading -> {
                    SoftCard(containerColor = WarmHoneyContainer, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = PeachOrangeDeep
                            )
                            Text(
                                text = "AI Saathi aapki photo dekhkar sahi gaadi aur wazan calculate kar raha hai...",
                                style = MaterialTheme.typography.bodyMedium.copy(color = SoftDarkGrey)
                            )
                        }
                    }
                }

                is PhotoAiState.Error -> {
                    SoftCard(
                        containerColor = SoftCoralContainer,
                        border = BorderStroke(1.dp, SoftCoral),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = SoftCoralDeep
                            )
                            Text(
                                text = photoAiState.message,
                                style = MaterialTheme.typography.bodySmall.copy(color = SoftCoralDeep),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                is PhotoAiState.Success -> {
                    val info = photoAiState.analysis
                    SoftCard(
                        containerColor = WarmWhite,
                        border = BorderStroke(1.5.dp, PeachOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SoftPillBadge(
                                text = "AI Photo Report • ~${info.estimatedWeightKg} kg",
                                backgroundColor = PeachContainer,
                                contentColor = PeachOrangeDeep,
                                icon = Icons.Rounded.AutoAwesome
                            )
                            Text(
                                text = "Dikha: ${info.detectedItems.joinToString(", ")}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = SoftDarkGrey,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = info.reasonHinglish,
                                style = MaterialTheme.typography.bodyMedium.copy(color = SoftDarkGrey)
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WarmHoneyContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TipsAndUpdates,
                                        contentDescription = null,
                                        tint = PeachOrangeDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = info.packingTip,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = SoftDarkGrey,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                PhotoAiState.Idle -> Unit
            }

            // Item Selector Chips
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Kya-kya saaman hai? (Tap karein)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        saamanPresets.forEach { preset ->
                            val selected = preset.label in selectedHints
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) PeachOrange else SoftCreamVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) PeachOrangeDeep else WarmOutline
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        selectedHints = if (selected) {
                                            selectedHints - preset.label
                                        } else {
                                            selectedHints + preset.label
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SoftDarkGrey,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = SoftDarkGrey,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recommendation Card
            if (recommendedVehicle != null) {
                SoftCard(
                    containerColor = MintContainer,
                    border = BorderStroke(1.5.dp, MintGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SoftPillBadge(
                            text = if (aiSuccess != null) "AI Ki Salah • Best Gaadi" else "Hamari Salah • Best Gaadi",
                            backgroundColor = WarmWhite,
                            contentColor = MintGreenDeep,
                            icon = Icons.Rounded.LocalShipping
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = vehicleDrawableRes(recommendedVehicle.imageKey)),
                                contentDescription = recommendedVehicle.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 96.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = recommendedVehicle.name,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = SoftDarkGrey,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${recommendedVehicle.capacityLabel} • ${recommendedVehicle.bestFor}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Approx Bhada (8 km): ₹$estimatedLocalFare",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = MintGreenDeep,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                        BigRoundedActionButton(
                            text = "YE GAADI BOOK KARO",
                            containerColor = PeachOrange,
                            contentColor = SoftDarkGrey,
                            testTag = "photo_book_recommended",
                            onClick = {
                                onBookRecommended(recommendedVehicle, pickedUri, noteSummary)
                            }
                        )
                        BigRoundedActionButton(
                            text = "WHATSAPP PAR PRICE PUCHO",
                            icon = Icons.Rounded.Chat,
                            containerColor = WhatsAppGreen,
                            contentColor = WarmWhite,
                            minHeight = 56.dp,
                            testTag = "photo_whatsapp_quote",
                            onClick = {
                                val msg = buildString {
                                    append("Namaste Bharavahanam! Mujhe saaman ka pakka rate jaanna hai.\n")
                                    append("Saaman: $noteSummary\n")
                                    if (displayWeight > 0) append("Andaza Wazan: ~${displayWeight}kg\n")
                                    append("Suggested Gaadi: ${recommendedVehicle.name} (Approx ₹$estimatedLocalFare)\n")
                                    append("(Saaman ki photo is chat mein attach kar raha/rahi hoon)")
                                }
                                onSendPhotoWhatsApp(msg)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MyBookingsScreen(
    bookings: List<BookingEntity>,
    whatsappNumber: String,
    onBack: () -> Unit,
    onNewBookingClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filtered = remember(bookings, selectedFilter) {
        if (selectedFilter == "ALL") bookings
        else bookings.filter { it.status == selectedFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("history_back_button")) {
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
                Column {
                    Text(
                        text = "Meri Bookings",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Saare orders ka live haal aur receipt yahan dekho",
                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                    )
                }
            }

            // Status Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    "ALL" to "Sab (${bookings.size})",
                    BookingStatus.PENDING to "Naya",
                    BookingStatus.ACCEPTED to "Chalu",
                    BookingStatus.COMPLETED to "Ho Gaya"
                )
                filters.forEach { (key, label) ->
                    val active = key == selectedFilter
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) PeachOrange else WarmWhite,
                        border = BorderStroke(1.dp, if (active) PeachOrangeDeep.copy(alpha = 0.4f) else WarmOutline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedFilter = key }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SoftDarkGrey,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = PeachOrange,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (selectedFilter == "ALL") "Abhi koi booking nahi hai" else "Is filter mein koi order nahi hai",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BigRoundedActionButton(
                        text = "NAYI GAADI BOOK KARO",
                        containerColor = PeachOrange,
                        onClick = onNewBookingClick
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { booking ->
                        SoftCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#BV${booking.id} • ${booking.vehicleName}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SoftDarkGrey
                                        )
                                    )
                                    StatusPill(status = booking.status)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = PeachOrangeDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${booking.pickupLocation}  →  ${booking.dropLocation}",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = SoftDarkGrey)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${booking.scheduleDate} • ${booking.distanceKm} km",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                    )
                                    Text(
                                        text = "₹${booking.totalFare}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = PeachOrangeDeep,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (booking.driverName.isNotBlank()) {
                                        SoftPillBadge(
                                            text = "Driver: ${booking.driverName}",
                                            backgroundColor = PeachContainer,
                                            contentColor = PeachOrangeDeep
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MintContainer,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                val receipt = buildString {
                                                    append("Bharavahanam Receipt #BV${booking.id}\n")
                                                    append("Gaadi: ${booking.vehicleName}\n")
                                                    append("${booking.pickupLocation} -> ${booking.dropLocation}\n")
                                                    append("Date: ${booking.scheduleDate} (${booking.distanceKm} km)\n")
                                                    append("Total Bhada: Rs ${booking.totalFare}\n")
                                                    append("Status: ${booking.status}")
                                                }
                                                IntentHelpers.openWhatsApp(context, whatsappNumber, receipt)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Share,
                                                contentDescription = "Receipt share karo",
                                                tint = MintGreenDeep,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Share Receipt",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MintGreenDeep,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(14.dp)) }
                }
            }
        }
    }
}
