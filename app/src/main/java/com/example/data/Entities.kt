package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object BookingStatus {
    const val PENDING = "PENDING"
    const val ACCEPTED = "ACCEPTED"
    const val COMPLETED = "COMPLETED"
    const val DECLINED = "DECLINED"
}

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val basePrice: Int,
    val pricePerKm: Int,
    val maxWeightKg: Int,
    val capacityLabel: String,
    val bestFor: String,
    val imageKey: String,
    val isActive: Boolean = true
)

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val vehicleNumber: String,
    val vehicleType: String,
    val isOnline: Boolean = true,
    val rating: Float = 4.8f,
    val completedTrips: Int = 0
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val pickupLocation: String,
    val dropLocation: String,
    val scheduleDate: String,
    val vehicleId: Int,
    val vehicleName: String,
    val distanceKm: Int,
    val totalFare: Int,
    val commissionPercent: Int,
    val commissionAmount: Int,
    val driverEarning: Int,
    val status: String,
    val bookingMode: String,
    val photoNote: String = "",
    val driverId: Int? = null,
    val driverName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val defaultPricePerKm: Int = 18,
    val commissionPercent: Int = 20,
    val helplinePhone: String = "9876501234",
    val whatsappNumber: String = "919876501234",
    val loggedInPhone: String = "",
    val loggedInName: String = ""
)
