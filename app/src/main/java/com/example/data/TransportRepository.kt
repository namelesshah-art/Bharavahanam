package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

class TransportRepository(
    private val vehicleDao: VehicleDao,
    private val driverDao: DriverDao,
    private val bookingDao: BookingDao,
    private val settingsDao: AppSettingsDao
) {
    val vehicles: Flow<List<VehicleEntity>> = vehicleDao.observeAllVehicles()
    val drivers: Flow<List<DriverEntity>> = driverDao.observeAllDrivers()
    val bookings: Flow<List<BookingEntity>> = bookingDao.observeAllBookings()
    val settings: Flow<AppSettingsEntity> = settingsDao.observeSettings().map {
        it ?: AppSettingsEntity()
    }

    suspend fun ensureSeeded() {
        if (vehicleDao.countVehicles() == 0) {
            vehicleDao.insertAll(SeedData.defaultVehicles())
        }
        if (driverDao.countDrivers() == 0) {
            driverDao.insertAll(SeedData.defaultDrivers())
        }
        if (bookingDao.countBookings() == 0) {
            bookingDao.insertAll(SeedData.defaultBookings())
        }
        if (settingsDao.getSettingsOnce() == null) {
            settingsDao.saveSettings(AppSettingsEntity())
        }
    }

    suspend fun addVehicle(
        name: String,
        basePrice: Int,
        pricePerKm: Int,
        maxWeightKg: Int,
        bestFor: String,
        imageKey: String
    ) {
        vehicleDao.insertVehicle(
            VehicleEntity(
                name = name.trim(),
                basePrice = basePrice.coerceAtLeast(1),
                pricePerKm = pricePerKm.coerceAtLeast(1),
                maxWeightKg = maxWeightKg.coerceAtLeast(1),
                capacityLabel = "${maxWeightKg}kg tak",
                bestFor = bestFor.trim().ifEmpty { "Saaman delivery" },
                imageKey = imageKey
            )
        )
    }

    suspend fun addDriver(
        name: String,
        phone: String,
        vehicleNumber: String,
        vehicleType: String
    ) {
        driverDao.insertDriver(
            DriverEntity(
                name = name.trim(),
                phone = phone.trim(),
                vehicleNumber = vehicleNumber.trim().uppercase(),
                vehicleType = vehicleType.trim(),
                isOnline = true
            )
        )
    }

    suspend fun toggleDriverOnline(driver: DriverEntity) {
        driverDao.updateDriver(driver.copy(isOnline = !driver.isOnline))
    }

    suspend fun updateSettings(
        defaultPricePerKm: Int,
        commissionPercent: Int,
        helplinePhone: String
    ) {
        val current = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
        val sanitizedPhone = helplinePhone.filter { it.isDigit() }.ifEmpty { current.helplinePhone }
        val wa = if (sanitizedPhone.length == 10) "91$sanitizedPhone" else sanitizedPhone
        settingsDao.saveSettings(
            current.copy(
                defaultPricePerKm = defaultPricePerKm.coerceIn(5, 200),
                commissionPercent = commissionPercent.coerceIn(5, 50),
                helplinePhone = sanitizedPhone,
                whatsappNumber = wa
            )
        )
    }

    suspend fun saveLoggedInUser(phone: String, name: String) {
        val current = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
        settingsDao.saveSettings(
            current.copy(
                loggedInPhone = phone.trim(),
                loggedInName = name.trim()
            )
        )
    }

    suspend fun logoutUser() {
        val current = settingsDao.getSettingsOnce() ?: AppSettingsEntity()
        settingsDao.saveSettings(
            current.copy(
                loggedInPhone = "",
                loggedInName = ""
            )
        )
    }

    suspend fun createBooking(
        customerName: String,
        customerPhone: String,
        pickupLocation: String,
        dropLocation: String,
        scheduleDate: String,
        vehicle: VehicleEntity,
        distanceKm: Int,
        totalFare: Int,
        commissionPercent: Int,
        bookingMode: String,
        photoNote: String = ""
    ): Long {
        val commissionAmt = (totalFare * commissionPercent / 100.0).roundToInt()
        val driverEarn = (totalFare - commissionAmt).coerceAtLeast(0)
        return bookingDao.insertBooking(
            BookingEntity(
                customerName = customerName.ifBlank { "Bharavahanam Customer" },
                customerPhone = customerPhone.ifBlank { "9876543210" },
                pickupLocation = pickupLocation.trim(),
                dropLocation = dropLocation.trim(),
                scheduleDate = scheduleDate,
                vehicleId = vehicle.id,
                vehicleName = vehicle.name,
                distanceKm = distanceKm,
                totalFare = totalFare,
                commissionPercent = commissionPercent,
                commissionAmount = commissionAmt,
                driverEarning = driverEarn,
                status = BookingStatus.PENDING,
                bookingMode = bookingMode,
                photoNote = photoNote,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun acceptBooking(bookingId: Int, driver: DriverEntity) {
        bookingDao.updateBookingStatus(
            bookingId = bookingId,
            status = BookingStatus.ACCEPTED,
            driverId = driver.id,
            driverName = driver.name,
            completedAtMillis = null
        )
    }

    suspend fun declineBooking(bookingId: Int) {
        bookingDao.updateBookingStatus(
            bookingId = bookingId,
            status = BookingStatus.DECLINED,
            driverId = null,
            driverName = "",
            completedAtMillis = null
        )
    }

    suspend fun completeBooking(booking: BookingEntity, activeDriver: DriverEntity?) {
        bookingDao.updateBookingStatus(
            bookingId = booking.id,
            status = BookingStatus.COMPLETED,
            driverId = booking.driverId ?: activeDriver?.id,
            driverName = booking.driverName.ifEmpty { activeDriver?.name ?: "Ramesh Kumar" },
            completedAtMillis = System.currentTimeMillis()
        )
        if (activeDriver != null) {
            driverDao.updateDriver(activeDriver.copy(completedTrips = activeDriver.completedTrips + 1))
        }
    }
}
