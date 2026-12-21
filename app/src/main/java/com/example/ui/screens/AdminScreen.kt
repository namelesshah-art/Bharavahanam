package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettingsEntity
import com.example.data.BookingEntity
import com.example.data.DriverEntity
import com.example.data.VehicleEntity
import com.example.data.vehicleDrawableRes
import com.example.ui.components.BigRoundedActionButton
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.SoftCreamVariant
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.SoftMutedGrey
import com.example.ui.theme.WarmHoneyContainer
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite
import com.example.ui.util.IntentHelpers

@Composable
fun AdminScreen(
    bookings: List<BookingEntity>,
    drivers: List<DriverEntity>,
    vehicles: List<VehicleEntity>,
    settings: AppSettingsEntity,
    totalRevenue: Int,
    totalCommission: Int,
    onAddDriver: (name: String, phone: String, vehicleNumber: String, vehicleType: String) -> Unit,
    onAddVehicle: (name: String, basePrice: Int, pricePerKm: Int, maxWeightKg: Int, bestFor: String, imageKey: String) -> Unit,
    onUpdateSettings: (pricePerKm: Int, commissionPercent: Int, helplinePhone: String) -> Unit,
    onCallCustomer: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Bookings, 1=Drivers, 2=Gaadi & Rates
    var showAddDriverDialog by remember { mutableStateOf(false) }
    var showAddVehicleDialog by remember { mutableStateOf(false) }

    var rateText by remember(settings.defaultPricePerKm) { mutableStateOf(settings.defaultPricePerKm.toString()) }
    var commissionText by remember(settings.commissionPercent) { mutableStateOf(settings.commissionPercent.toString()) }
    var helplineText by remember(settings.helplinePhone) { mutableStateOf(settings.helplinePhone) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "Admin Control Panel",
                    subtitle = "Bookings, Drivers, Gaadi, Price/KM & ${settings.commissionPercent}% Commission"
                )
            }

            // KPI Summary Grid (2 x 2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiStatCard(
                            label = "Total Bookings",
                            value = "${bookings.size}",
                            sub = "${bookings.count { it.status == "PENDING" }} new",
                            bg = SkyContainer,
                            valueColor = SkyBlueDeep,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            label = "${settings.commissionPercent}% Commission",
                            value = "₹$totalCommission",
                            sub = "Company kamai",
                            bg = PeachContainer,
                            valueColor = PeachOrangeDeep,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiStatCard(
                            label = "Total Revenue",
                            value = "₹$totalRevenue",
                            sub = "Completed orders",
                            bg = MintContainer,
                            valueColor = MintGreenDeep,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            label = "Active Drivers",
                            value = "${drivers.count { it.isOnline }}/${drivers.size}",
                            sub = "${vehicles.size} gaadiyan",
                            bg = WarmHoneyContainer,
                            valueColor = SoftDarkGrey,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3 Rounded Sub-Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf("Bookings", "Drivers", "Gaadi & Rates")
                    tabs.forEachIndexed { idx, label ->
                        val active = idx == selectedTab
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) PeachOrange else WarmWhite,
                            border = BorderStroke(1.dp, if (active) PeachOrangeDeep.copy(alpha = 0.35f) else WarmOutline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("admin_tab_$idx")
                                .clickable { selectedTab = idx }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = SoftDarkGrey,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    items(bookings, key = { it.id }) { booking ->
                        SoftCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                Text(
                                    text = "${booking.pickupLocation}  →  ${booking.dropLocation}",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SoftDarkGrey)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${booking.customerName} • ${booking.scheduleDate}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                    )
                                    Text(
                                        text = "₹${booking.totalFare}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PeachOrangeDeep
                                        )
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SoftPillBadge(
                                            text = "Fee ${booking.commissionPercent}%: ₹${booking.commissionAmount}",
                                            backgroundColor = PeachContainer,
                                            contentColor = PeachOrangeDeep
                                        )
                                        SoftPillBadge(
                                            text = "Driver: ₹${booking.driverEarning}",
                                            backgroundColor = MintContainer,
                                            contentColor = MintGreenDeep
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = SkyContainer,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable { onCallCustomer(booking.customerPhone) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Call,
                                                contentDescription = "Call customer",
                                                tint = SkyBlueDeep,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        BigRoundedActionButton(
                            text = "ADD DRIVER",
                            icon = Icons.Rounded.PersonAdd,
                            containerColor = MintGreen,
                            contentColor = SoftDarkGrey,
                            minHeight = 56.dp,
                            testTag = "admin_add_driver_button",
                            onClick = { showAddDriverDialog = true }
                        )
                    }
                    items(drivers, key = { it.id }) { driver ->
                        SoftCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (driver.isOnline) MintContainer else SoftCreamVariant,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = driver.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                color = if (driver.isOnline) MintGreenDeep else SoftMutedGrey,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = driver.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = SoftDarkGrey
                                        )
                                    )
                                    Text(
                                        text = "${driver.vehicleType} • ${driver.vehicleNumber}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                    )
                                    Text(
                                        text = "+91 ${driver.phone} • ${driver.completedTrips} trips",
                                        style = MaterialTheme.typography.labelSmall.copy(color = SoftMutedGrey)
                                    )
                                }
                                SoftPillBadge(
                                    text = if (driver.isOnline) "ONLINE" else "OFFLINE",
                                    backgroundColor = if (driver.isOnline) MintContainer else SoftCreamVariant,
                                    contentColor = if (driver.isOnline) MintGreenDeep else SoftMutedGrey
                                )
                            }
                        }
                    }
                }

                2 -> {
                    // Price per KM & 20% Commission Settings
                    item {
                        SoftCard(
                            containerColor = WarmWhite,
                            border = BorderStroke(1.5.dp, PeachOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = PeachOrangeDeep
                                    )
                                    Text(
                                        text = "Price per KM & Commission Setting",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = SoftDarkGrey
                                        )
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = rateText,
                                        onValueChange = { rateText = it.filter(Char::isDigit) },
                                        label = { Text("Price / KM (₹)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_rate_input")
                                    )
                                    OutlinedTextField(
                                        value = commissionText,
                                        onValueChange = { commissionText = it.filter(Char::isDigit) },
                                        label = { Text("Commission (%)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_commission_input")
                                    )
                                }

                                OutlinedTextField(
                                    value = helplineText,
                                    onValueChange = { helplineText = it.filter(Char::isDigit).take(12) },
                                    label = { Text("Helpline / WhatsApp Number") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                BigRoundedActionButton(
                                    text = "SETTINGS SAVE KARO",
                                    containerColor = PeachOrange,
                                    minHeight = 54.dp,
                                    testTag = "admin_save_settings_button",
                                    onClick = {
                                        onUpdateSettings(
                                            rateText.toIntOrNull() ?: settings.defaultPricePerKm,
                                            commissionText.toIntOrNull() ?: settings.commissionPercent,
                                            helplineText.ifBlank { settings.helplinePhone }
                                        )
                                    }
                                )
                            }
                        }
                    }

                    item {
                        BigRoundedActionButton(
                            text = "ADD VEHICLE (NAYI GAADI)",
                            icon = Icons.Rounded.Add,
                            containerColor = SkyBlue,
                            contentColor = SoftDarkGrey,
                            minHeight = 56.dp,
                            testTag = "admin_add_vehicle_button",
                            onClick = { showAddVehicleDialog = true }
                        )
                    }

                    items(vehicles, key = { it.id }) { vehicle ->
                        val effectivePerKm = IntentHelpers.effectivePricePerKm(vehicle.pricePerKm, settings.defaultPricePerKm)
                        SoftCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = vehicleDrawableRes(vehicle.imageKey)),
                                    contentDescription = vehicle.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 74.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = vehicle.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = SoftDarkGrey
                                        )
                                    )
                                    Text(
                                        text = "${vehicle.capacityLabel} • ${vehicle.bestFor}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "₹${vehicle.basePrice}+",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = PeachOrangeDeep,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Text(
                                        text = "₹$effectivePerKm/km",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MintGreenDeep)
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

    if (showAddDriverDialog) {
        AddDriverDialog(
            vehicles = vehicles,
            onDismiss = { showAddDriverDialog = false },
            onSave = { n, p, num, type ->
                onAddDriver(n, p, num, type)
                showAddDriverDialog = false
            }
        )
    }

    if (showAddVehicleDialog) {
        AddVehicleDialog(
            onDismiss = { showAddVehicleDialog = false },
            onSave = { n, base, perKm, weight, best, key ->
                onAddVehicle(n, base, perKm, weight, best, key)
                showAddVehicleDialog = false
            }
        )
    }
}

@Composable
private fun KpiStatCard(
    label: String,
    value: String,
    sub: String,
    bg: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    SoftCard(
        containerColor = bg,
        border = BorderStroke(1.dp, WarmOutline.copy(alpha = 0.5f)),
        elevation = 2.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = SoftMutedGrey,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = valueColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp
                ),
                maxLines = 1
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall.copy(color = SoftDarkGrey.copy(alpha = 0.72f)),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AddDriverDialog(
    vehicles: List<VehicleEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var vehicleNumber by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf(vehicles.firstOrNull()?.name ?: "Tata Ace") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text("Naya Driver Jodo", fontWeight = FontWeight.Bold, color = SoftDarkGrey)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Driver ka Naam") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                    label = { Text("Mobile Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it },
                    label = { Text("Gaadi Number (e.g. DL 1L AB 1234)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = vehicleType,
                    onValueChange = { vehicleType = it },
                    label = { Text("Gaadi Type (Auto / Tata Ace / Tempo)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && phone.length >= 10 && vehicleNumber.isNotBlank(),
                onClick = { onSave(name, phone, vehicleNumber, vehicleType) }
            ) {
                Text("Save Karo", fontWeight = FontWeight.Bold, color = PeachOrangeDeep)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Band Karo", color = SoftMutedGrey)
            }
        }
    )
}

@Composable
private fun AddVehicleDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Int, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var basePrice by remember { mutableStateOf("599") }
    var pricePerKm by remember { mutableStateOf("24") }
    var weightKg by remember { mutableStateOf("1000") }
    var bestFor by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmWhite,
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = SkyBlueDeep)
                Text("Nayi Gaadi Jodo", fontWeight = FontWeight.Bold, color = SoftDarkGrey)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Gaadi ka Naam") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = basePrice,
                        onValueChange = { basePrice = it.filter(Char::isDigit) },
                        label = { Text("Base ₹") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pricePerKm,
                        onValueChange = { pricePerKm = it.filter(Char::isDigit) },
                        label = { Text("₹/KM") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = weightKg,
                    onValueChange = { weightKg = it.filter(Char::isDigit) },
                    label = { Text("Capacity (KG)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bestFor,
                    onValueChange = { bestFor = it },
                    label = { Text("Kis kaam ke liye best hai?") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    val lower = name.lowercase()
                    val imageKey = when {
                        lower.contains("bike") -> "bike"
                        lower.contains("auto") -> "auto"
                        lower.contains("pickup") -> "pickup"
                        lower.contains("tempo") -> "tempo"
                        lower.contains("19") -> "truck_19"
                        lower.contains("14") || lower.contains("truck") -> "truck_14"
                        else -> "tata_ace"
                    }
                    onSave(
                        name,
                        basePrice.toIntOrNull() ?: 399,
                        pricePerKm.toIntOrNull() ?: 20,
                        weightKg.toIntOrNull() ?: 1000,
                        bestFor.ifBlank { "All purpose delivery" },
                        imageKey
                    )
                }
            ) {
                Text("Add Karo", fontWeight = FontWeight.Bold, color = SkyBlueDeep)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Band Karo", color = SoftMutedGrey)
            }
        }
    )
}
