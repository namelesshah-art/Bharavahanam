package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.VehicleEntity
import com.example.data.vehicleDrawableRes
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftCard
import com.example.ui.components.SoftPillBadge
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.PeachContainer
import com.example.ui.theme.PeachOrange
import com.example.ui.theme.PeachOrangeDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.SoftMutedGrey
import com.example.ui.theme.WarmWhite
import com.example.ui.util.IntentHelpers

@Composable
fun VehiclesScreen(
    vehicles: List<VehicleEntity>,
    adminDefaultPerKm: Int,
    onSelectVehicle: (VehicleEntity) -> Unit,
    onPhotoPriceClick: () -> Unit
) {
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
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "Apni Gaadi Chuno 🚚",
                    subtitle = "Saaf rate, photo, aur wazan ke hisaab se sahi gaadi"
                )
            }

            item {
                SoftCard(
                    containerColor = SkyContainer,
                    border = BorderStroke(1.dp, SkyBlue),
                    onClick = onPhotoPriceClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicles_photo_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WarmWhite,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = "Photo bhej ke price pucho",
                                    tint = SkyBlueDeep,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Confuse ho? Photo bhej ke price pucho!",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = SoftDarkGrey,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Saaman ki photo chuno, hum sahi gaadi batayenge",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SkyBlueDeep
                                )
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = SkyBlueDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            items(vehicles, key = { it.id }) { vehicle ->
                val effectivePerKm = IntentHelpers.effectivePricePerKm(vehicle.pricePerKm, adminDefaultPerKm)
                VehicleCard(
                    vehicle = vehicle,
                    effectivePerKm = effectivePerKm,
                    onClick = { onSelectVehicle(vehicle) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun VehicleCard(
    vehicle: VehicleEntity,
    effectivePerKm: Int,
    onClick: () -> Unit
) {
    SoftCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vehicle_card_${vehicle.imageKey}"),
        containerColor = WarmWhite,
        cornerRadius = 24.dp,
        elevation = 4.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 88.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CreamBackground)
            ) {
                Image(
                    painter = painterResource(id = vehicleDrawableRes(vehicle.imageKey)),
                    contentDescription = vehicle.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = vehicle.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = SoftDarkGrey,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Rs ${vehicle.basePrice} se",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PeachOrangeDeep,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = vehicle.bestFor,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SoftMutedGrey,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SoftPillBadge(
                        text = vehicle.capacityLabel,
                        backgroundColor = MintContainer,
                        contentColor = MintGreenDeep,
                        icon = Icons.Rounded.Scale
                    )
                    SoftPillBadge(
                        text = "₹$effectivePerKm/km",
                        backgroundColor = PeachContainer,
                        contentColor = PeachOrangeDeep
                    )
                }
            }
        }

        // Subtle warm Book pill strip at bottom-right
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = PeachOrange.copy(alpha = 0.22f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Book Karein",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = PeachOrangeDeep,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = PeachOrangeDeep,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
