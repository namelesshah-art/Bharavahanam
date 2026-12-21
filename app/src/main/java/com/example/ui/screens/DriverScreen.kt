package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.DriverEntity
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
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftCoralContainer
import com.example.ui.theme.SoftCoralDeep
import com.example.ui.theme.SoftCreamVariant
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.SoftMutedGrey
import com.example.ui.theme.WarmHoneyContainer
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.WarmWhite
import com.example.ui.viewmodel.DriverEarningsSummary

@Composable
fun DriverScreen(
    drivers: List<DriverEntity>,
    activeDriver: DriverEntity?,
    pendingOrders: List<BookingEntity>,
    activeOrder: BookingEntity?,
    completedBookings: List<BookingEntity>,
    earnings: DriverEarningsSummary,
    commissionPercent: Int,
    onSelectDriver: (Int) -> Unit,
    onToggleOnline: (DriverEntity) -> Unit,
    onAcceptOrder: (BookingEntity) -> Unit,
    onDeclineOrder: (BookingEntity) -> Unit,
    onCompleteOrder: (BookingEntity) -> Unit,
    onCallCustomer: (String) -> Unit
) {
    var selectedEarningsPeriod by remember { mutableIntStateOf(0) } // 0=Aaj, 1=Hafta, 2=Mahina

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "Driver Saathi App 🚗",
                    subtitle = "Seedha kaam • Haan / Nahi / Kaam Ho Gaya"
                )
            }

            // Active Driver Card + Online Toggle
            if (activeDriver != null) {
                item {
                    SoftCard(
                        containerColor = if (activeDriver.isOnline) MintContainer else SoftCreamVariant,
                        border = BorderStroke(1.5.dp, if (activeDriver.isOnline) MintGreen else WarmOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = WarmWhite,
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.DirectionsCar,
                                            contentDescription = activeDriver.name,
                                            tint = if (activeDriver.isOnline) MintGreenDeep else SoftMutedGrey,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeDriver.name,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = SoftDarkGrey
                                        )
                                    )
                                    Text(
                                        text = "${activeDriver.vehicleType} • ${activeDriver.vehicleNumber}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = PeachOrangeDeep,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${activeDriver.rating} • ${activeDriver.completedTrips} trips",
                                            style = MaterialTheme.typography.labelSmall.copy(color = SoftDarkGrey)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Switch(
                                        checked = activeDriver.isOnline,
                                        onCheckedChange = { onToggleOnline(activeDriver) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = WarmWhite,
                                            checkedTrackColor = MintGreenDeep
                                        ),
                                        modifier = Modifier.testTag("driver_online_switch")
                                    )
                                    Text(
                                        text = if (activeDriver.isOnline) "ONLINE" else "OFFLINE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (activeDriver.isOnline) MintGreenDeep else SoftMutedGrey,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }

                            if (drivers.size > 1) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    drivers.forEach { d ->
                                        val isCurrent = d.id == activeDriver.id
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isCurrent) WarmWhite else WarmWhite.copy(alpha = 0.55f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isCurrent) MintGreenDeep else WarmOutline
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(50))
                                                .clickable { onSelectDriver(d.id) }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = d.name.substringBefore(" "),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = if (isCurrent) MintGreenDeep else SoftMutedGrey,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ACTIVE JOB: [KAAM HO GAYA] button
            if (activeOrder != null) {
                item {
                    SoftCard(
                        containerColor = WarmWhite,
                        border = BorderStroke(2.dp, PeachOrange),
                        cornerRadius = 26.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Chalu Kaam #BV${activeOrder.id}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = PeachOrangeDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                StatusPill(status = BookingStatus.ACCEPTED)
                            }
                            RouteRow(
                                pickup = activeOrder.pickupLocation,
                                drop = activeOrder.dropLocation
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Aapki Kamai (${100 - activeOrder.commissionPercent}%)",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                    )
                                    Text(
                                        text = "₹${activeOrder.driverEarning}",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            color = MintGreenDeep,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = SkyContainer,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onCallCustomer(activeOrder.customerPhone) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Call,
                                            contentDescription = "Customer ko call karo",
                                            tint = SkyBlueDeep,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Call Customer",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = SkyBlueDeep,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                            BigRoundedActionButton(
                                text = "KAAM HO GAYA",
                                subText = "Delivery complete & paisa jodo",
                                icon = Icons.Rounded.DoneAll,
                                containerColor = MintGreen,
                                contentColor = SoftDarkGrey,
                                minHeight = 64.dp,
                                testTag = "driver_job_done_button",
                                onClick = { onCompleteOrder(activeOrder) }
                            )
                        }
                    }
                }
            }

            // NEW ORDER CARD: [HAAN] [NAHI] buttons ONLY
            item {
                val nextOrder = pendingOrders.firstOrNull()
                if (nextOrder != null) {
                    SoftCard(
                        containerColor = WarmWhite,
                        border = BorderStroke(2.dp, SkyBlue),
                        cornerRadius = 26.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SoftPillBadge(
                                    text = "NAYA ORDER #BV${nextOrder.id}",
                                    backgroundColor = SkyContainer,
                                    contentColor = SkyBlueDeep,
                                    icon = Icons.Rounded.NotificationsActive
                                )
                                Text(
                                    text = nextOrder.vehicleName,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = SoftDarkGrey,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            RouteRow(
                                pickup = nextOrder.pickupLocation,
                                drop = nextOrder.dropLocation
                            )

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = WarmHoneyContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Aapki Kamai",
                                            style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                        )
                                        Text(
                                            text = "₹${nextOrder.driverEarning}",
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                color = MintGreenDeep,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${nextOrder.distanceKm} km • ${nextOrder.scheduleDate}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = SoftDarkGrey,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = "Total ₹${nextOrder.totalFare} (${nextOrder.commissionPercent}% fee)",
                                            style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                        )
                                    }
                                }
                            }

                            // ONLY [HAAN] [NAHI] BUTTONS
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BigRoundedActionButton(
                                    text = "HAAN",
                                    icon = Icons.Rounded.Check,
                                    containerColor = MintGreen,
                                    contentColor = SoftDarkGrey,
                                    minHeight = 64.dp,
                                    modifier = Modifier.weight(1f),
                                    testTag = "driver_accept_button",
                                    onClick = { onAcceptOrder(nextOrder) }
                                )
                                BigRoundedActionButton(
                                    text = "NAHI",
                                    icon = Icons.Rounded.Close,
                                    containerColor = SoftCoralContainer,
                                    contentColor = SoftCoralDeep,
                                    minHeight = 64.dp,
                                    modifier = Modifier.weight(1f),
                                    testTag = "driver_decline_button",
                                    onClick = { onDeclineOrder(nextOrder) }
                                )
                            }
                        }
                    }
                } else {
                    SoftCard(
                        containerColor = SoftOffWhiteSafe,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Abhi koi naya order nahi hai",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SoftDarkGrey
                                )
                            )
                            Text(
                                text = "Customer booking karega to turant yahan dikhega",
                                style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                            )
                        }
                    }
                }
            }

            // EARNINGS SECTION: Aaj / Is Hafte / Is Mahine
            item {
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Meri Kamai 💰",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SoftDarkGrey
                                )
                            )
                            SoftPillBadge(
                                text = "${100 - commissionPercent}% Driver Share",
                                backgroundColor = PeachContainer,
                                contentColor = PeachOrangeDeep
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val periods = listOf(
                                Triple(0, "Aaj", earnings.todayAmount to earnings.todayTrips),
                                Triple(1, "Is Hafte", earnings.weekAmount to earnings.weekTrips),
                                Triple(2, "Is Mahine", earnings.monthAmount to earnings.monthTrips)
                            )
                            periods.forEach { (idx, label, pair) ->
                                val selected = idx == selectedEarningsPeriod
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) PeachOrange else SoftCreamVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 66.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .testTag("driver_earnings_tab_$idx")
                                        .clickable { selectedEarningsPeriod = idx }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (selected) SoftDarkGrey else SoftMutedGrey,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "₹${pair.first}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = SoftDarkGrey,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp
                                            )
                                        )
                                        Text(
                                            text = "${pair.second} trips",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = SoftDarkGrey.copy(alpha = 0.72f)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (completedBookings.isNotEmpty()) {
                item {
                    Text(
                        text = "Poore Kiye Kaam",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(completedBookings.take(5), key = { it.id }) { booking ->
                    SoftCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${booking.pickupLocation} → ${booking.dropLocation}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SoftDarkGrey
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "#BV${booking.id} • ${booking.vehicleName} • ${booking.distanceKm} km",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SoftMutedGrey)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "+₹${booking.driverEarning}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MintGreenDeep,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

private val SoftOffWhiteSafe = Color(0xFFFFFCF7)

@Composable
private fun RouteRow(pickup: String, drop: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MyLocation,
                contentDescription = "Pickup",
                tint = MintGreenDeep,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = pickup,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = SoftDarkGrey,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = "Drop",
                tint = PeachOrangeDeep,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = drop,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = SoftDarkGrey,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
