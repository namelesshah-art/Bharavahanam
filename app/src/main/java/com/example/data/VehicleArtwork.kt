package com.example.data

import com.example.R

fun vehicleDrawableRes(imageKey: String): Int {
    return when (imageKey.lowercase()) {
        "bike" -> R.drawable.img_vehicle_bike
        "auto" -> R.drawable.img_vehicle_auto
        "tata_ace", "ace" -> R.drawable.img_vehicle_tata_ace
        "pickup" -> R.drawable.img_vehicle_pickup
        "tempo", "tempo_407" -> R.drawable.img_vehicle_tempo
        "truck_14", "truck14" -> R.drawable.img_vehicle_truck_14
        "truck_19", "truck19" -> R.drawable.img_vehicle_truck_19
        else -> R.drawable.img_vehicle_tata_ace
    }
}
