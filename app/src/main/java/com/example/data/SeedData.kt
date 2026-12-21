package com.example.data

import java.util.concurrent.TimeUnit

object SeedData {

    fun defaultVehicles(): List<VehicleEntity> = listOf(
        VehicleEntity(
            name = "Bike",
            basePrice = 49,
            pricePerKm = 9,
            maxWeightKg = 20,
            capacityLabel = "20kg tak",
            bestFor = "Parcel ke liye",
            imageKey = "bike"
        ),
        VehicleEntity(
            name = "Auto",
            basePrice = 99,
            pricePerKm = 13,
            maxWeightKg = 100,
            capacityLabel = "100kg tak",
            bestFor = "Chhota saaman",
            imageKey = "auto"
        ),
        VehicleEntity(
            name = "Tata Ace",
            basePrice = 299,
            pricePerKm = 18,
            maxWeightKg = 500,
            capacityLabel = "500kg tak",
            bestFor = "1 BHK ke liye best",
            imageKey = "tata_ace"
        ),
        VehicleEntity(
            name = "Pickup",
            basePrice = 499,
            pricePerKm = 22,
            maxWeightKg = 750,
            capacityLabel = "750kg tak",
            bestFor = "Dukaan ka saaman",
            imageKey = "pickup"
        ),
        VehicleEntity(
            name = "Tempo 407",
            basePrice = 799,
            pricePerKm = 28,
            maxWeightKg = 1500,
            capacityLabel = "1500kg tak",
            bestFor = "2 BHK ke liye best",
            imageKey = "tempo"
        ),
        VehicleEntity(
            name = "Truck 14 Ft",
            basePrice = 1299,
            pricePerKm = 36,
            maxWeightKg = 3000,
            capacityLabel = "3000kg tak",
            bestFor = "3 BHK / Office",
            imageKey = "truck_14"
        ),
        VehicleEntity(
            name = "Truck 19 Ft",
            basePrice = 1999,
            pricePerKm = 46,
            maxWeightKg = 7000,
            capacityLabel = "7000kg tak",
            bestFor = "Bada saaman",
            imageKey = "truck_19"
        )
    )

    fun defaultDrivers(): List<DriverEntity> = listOf(
        DriverEntity(
            name = "Ramesh Kumar",
            phone = "9811223344",
            vehicleNumber = "HR 26 DK 4821",
            vehicleType = "Tata Ace",
            isOnline = true,
            rating = 4.9f,
            completedTrips = 128
        ),
        DriverEntity(
            name = "Suresh Yadav",
            phone = "9822334455",
            vehicleNumber = "DL 1L AA 2049",
            vehicleType = "Tempo 407",
            isOnline = true,
            rating = 4.8f,
            completedTrips = 94
        ),
        DriverEntity(
            name = "Mahesh Sharma",
            phone = "9833445566",
            vehicleNumber = "UP 14 BT 7781",
            vehicleType = "Auto",
            isOnline = true,
            rating = 4.9f,
            completedTrips = 215
        ),
        DriverEntity(
            name = "Vikram Singh",
            phone = "9844556677",
            vehicleNumber = "RJ 14 GC 9102",
            vehicleType = "Pickup",
            isOnline = false,
            rating = 4.7f,
            completedTrips = 63
        )
    )

    fun defaultBookings(nowMillis: Long = System.currentTimeMillis()): List<BookingEntity> {
        val oneHour = TimeUnit.HOURS.toMillis(1)
        val oneDay = TimeUnit.DAYS.toMillis(1)
        return listOf(
            BookingEntity(
                customerName = "Sunita Devi",
                customerPhone = "9876511223",
                pickupLocation = "Sector 14 Market",
                dropLocation = "Rajendra Nagar Block B",
                scheduleDate = "Aaj",
                vehicleId = 3,
                vehicleName = "Tata Ace",
                distanceKm = 8,
                totalFare = 443,
                commissionPercent = 20,
                commissionAmount = 89,
                driverEarning = 354,
                status = BookingStatus.PENDING,
                bookingMode = "Ghar Shift",
                photoNote = "1 bed, fridge, 6 boxes",
                driverId = null,
                driverName = "",
                createdAtMillis = nowMillis - oneHour
            ),
            BookingEntity(
                customerName = "Rajesh Gupta",
                customerPhone = "9810099887",
                pickupLocation = "Sadar Bazar Dukaan 12",
                dropLocation = "Model Town Phase 2",
                scheduleDate = "Aaj",
                vehicleId = 4,
                vehicleName = "Pickup",
                distanceKm = 12,
                totalFare = 763,
                commissionPercent = 20,
                commissionAmount = 153,
                driverEarning = 610,
                status = BookingStatus.COMPLETED,
                bookingMode = "Saaman",
                driverId = 1,
                driverName = "Ramesh Kumar",
                createdAtMillis = nowMillis - (4 * oneHour),
                completedAtMillis = nowMillis - (2 * oneHour)
            ),
            BookingEntity(
                customerName = "Ankit Verma",
                customerPhone = "9911002233",
                pickupLocation = "City Railway Station",
                dropLocation = "Green Park Colony",
                scheduleDate = "Kal",
                vehicleId = 2,
                vehicleName = "Auto",
                distanceKm = 6,
                totalFare = 177,
                commissionPercent = 20,
                commissionAmount = 35,
                driverEarning = 142,
                status = BookingStatus.PENDING,
                bookingMode = "Saaman",
                createdAtMillis = nowMillis - (3 * oneHour)
            ),
            BookingEntity(
                customerName = "Meena Tiwari",
                customerPhone = "9899887766",
                pickupLocation = "Old Bus Stand",
                dropLocation = "Shastri Nagar",
                scheduleDate = "2 din pehle",
                vehicleId = 5,
                vehicleName = "Tempo 407",
                distanceKm = 15,
                totalFare = 1219,
                commissionPercent = 20,
                commissionAmount = 244,
                driverEarning = 975,
                status = BookingStatus.COMPLETED,
                bookingMode = "Ghar Shift",
                driverId = 1,
                driverName = "Ramesh Kumar",
                createdAtMillis = nowMillis - (2 * oneDay),
                completedAtMillis = nowMillis - (2 * oneDay) + (2 * oneHour)
            ),
            BookingEntity(
                customerName = "Deepak Joshi",
                customerPhone = "9717005544",
                pickupLocation = "IT Park Gate 3",
                dropLocation = "Kaveri Apartments",
                scheduleDate = "Is Mahine",
                vehicleId = 6,
                vehicleName = "Truck 14 Ft",
                distanceKm = 22,
                totalFare = 2091,
                commissionPercent = 20,
                commissionAmount = 418,
                driverEarning = 1673,
                status = BookingStatus.COMPLETED,
                bookingMode = "Office Shift",
                driverId = 1,
                driverName = "Ramesh Kumar",
                createdAtMillis = nowMillis - (12 * oneDay),
                completedAtMillis = nowMillis - (12 * oneDay) + (3 * oneHour)
            )
        )
    }
}
