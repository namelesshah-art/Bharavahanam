package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiPhotoAnalysis
import com.example.ai.BharavahanamAiService
import com.example.data.AppSettingsEntity
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.DriverEntity
import com.example.data.TransportRepository
import com.example.data.VehicleEntity
import com.example.ui.util.IntentHelpers
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

private const val TAG = "TransportViewModel"

enum class MainTab {
    HOME,
    VEHICLES,
    DRIVER,
    ADMIN
}

sealed interface AppOverlay {
    data object None : AppOverlay
    data object Booking : AppOverlay
    data object PhotoPrice : AppOverlay
    data object MyBookings : AppOverlay
    data object AiSaathi : AppOverlay
}

data class AiChatMessage(
    val id: Long,
    val text: String,
    val isUser: Boolean
)

sealed interface AiChatStatus {
    data object Idle : AiChatStatus
    data object Loading : AiChatStatus
    data object Streaming : AiChatStatus
    data class Error(val message: String) : AiChatStatus
}

sealed interface PhotoAiState {
    data object Idle : PhotoAiState
    data object Loading : PhotoAiState
    data class Success(val analysis: AiPhotoAnalysis) : PhotoAiState
    data class Error(val message: String) : PhotoAiState
}

data class BookingDraft(
    val bookingMode: String = "Saaman Bhejna",
    val selectedVehicleId: Int? = null,
    val pickupLocation: String = "",
    val dropLocation: String = "",
    val scheduleDate: String = "Aaj",
    val distanceKm: Int = 8,
    val showPriceEstimate: Boolean = false,
    val selectedPhotoUri: Uri? = null,
    val photoNote: String = ""
)

data class DriverEarningsSummary(
    val todayAmount: Int = 0,
    val todayTrips: Int = 0,
    val weekAmount: Int = 0,
    val weekTrips: Int = 0,
    val monthAmount: Int = 0,
    val monthTrips: Int = 0
)

data class ApnaUiState(
    val activeTab: MainTab = MainTab.HOME,
    val overlay: AppOverlay = AppOverlay.None,
    val vehicles: List<VehicleEntity> = emptyList(),
    val drivers: List<DriverEntity> = emptyList(),
    val bookings: List<BookingEntity> = emptyList(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val draft: BookingDraft = BookingDraft(),
    val showOtpDialog: Boolean = false,
    val showCallSheet: Boolean = false,
    val showVoiceDialog: Boolean = false,
    val voiceTargetField: VoiceTarget = VoiceTarget.BOTH,
    val toastMessage: String? = null,
    val selectedDriverId: Int? = null,
    val aiChatMessages: List<AiChatMessage> = emptyList(),
    val aiChatStatus: AiChatStatus = AiChatStatus.Idle,
    val photoAiState: PhotoAiState = PhotoAiState.Idle
) {
    val activeDriver: DriverEntity?
        get() = drivers.find { it.id == selectedDriverId } ?: drivers.firstOrNull()

    val selectedVehicle: VehicleEntity?
        get() = vehicles.find { it.id == draft.selectedVehicleId } ?: vehicles.getOrNull(2) ?: vehicles.firstOrNull()

    val pendingOrders: List<BookingEntity>
        get() = bookings.filter { it.status == BookingStatus.PENDING }

    val activeAcceptedOrder: BookingEntity?
        get() = bookings.firstOrNull {
            it.status == BookingStatus.ACCEPTED &&
                (activeDriver == null || it.driverId == activeDriver?.id)
        } ?: bookings.firstOrNull { it.status == BookingStatus.ACCEPTED }

    val driverEarnings: DriverEarningsSummary
        get() {
            val now = System.currentTimeMillis()
            val oneDay = TimeUnit.DAYS.toMillis(1)
            val oneWeek = TimeUnit.DAYS.toMillis(7)
            val oneMonth = TimeUnit.DAYS.toMillis(30)
            val completed = bookings.filter { it.status == BookingStatus.COMPLETED }

            val todayList = completed.filter { now - (it.completedAtMillis ?: it.createdAtMillis) <= oneDay }
            val weekList = completed.filter { now - (it.completedAtMillis ?: it.createdAtMillis) <= oneWeek }
            val monthList = completed.filter { now - (it.completedAtMillis ?: it.createdAtMillis) <= oneMonth }

            return DriverEarningsSummary(
                todayAmount = todayList.sumOf { it.driverEarning },
                todayTrips = todayList.size,
                weekAmount = weekList.sumOf { it.driverEarning },
                weekTrips = weekList.size,
                monthAmount = monthList.sumOf { it.driverEarning },
                monthTrips = monthList.size
            )
        }

    val totalCommissionEarned: Int
        get() = bookings.filter { it.status == BookingStatus.COMPLETED }.sumOf { it.commissionAmount }

    val totalCompletedRevenue: Int
        get() = bookings.filter { it.status == BookingStatus.COMPLETED }.sumOf { it.totalFare }
}

enum class VoiceTarget {
    PICKUP,
    DROP,
    BOTH
}

class TransportViewModel(
    private val repository: TransportRepository,
    private val aiService: BharavahanamAiService
) : ViewModel() {

    private val messageIdCounter = AtomicLong(1L)
    private val aiHistory = mutableListOf<Content>()
    private var lastUserAiPrompt: String? = null

    private val localNav = MutableStateFlow(
        LocalControlState(
            aiChatMessages = listOf(
                AiChatMessage(
                    id = messageIdCounter.getAndIncrement(),
                    text = "Namaste 🙏 Main Bharavahanam AI Saathi hoon! Aapko ghar shift karna ho, saaman bhejna ho, ya sahi gaadi aur rate jaanna ho — seedha poochiye.",
                    isUser = false
                )
            )
        )
    )

    private data class LocalControlState(
        val activeTab: MainTab = MainTab.HOME,
        val overlay: AppOverlay = AppOverlay.None,
        val draft: BookingDraft = BookingDraft(),
        val showOtpDialog: Boolean = false,
        val showCallSheet: Boolean = false,
        val showVoiceDialog: Boolean = false,
        val voiceTargetField: VoiceTarget = VoiceTarget.BOTH,
        val toastMessage: String? = null,
        val selectedDriverId: Int? = null,
        val aiChatMessages: List<AiChatMessage> = emptyList(),
        val aiChatStatus: AiChatStatus = AiChatStatus.Idle,
        val photoAiState: PhotoAiState = PhotoAiState.Idle
    )

    val uiState: StateFlow<ApnaUiState> = combine(
        localNav,
        repository.vehicles,
        repository.drivers,
        repository.bookings,
        repository.settings
    ) { local, vehicles, drivers, bookings, settings ->
        ApnaUiState(
            activeTab = local.activeTab,
            overlay = local.overlay,
            vehicles = vehicles,
            drivers = drivers,
            bookings = bookings,
            settings = settings,
            draft = local.draft,
            showOtpDialog = local.showOtpDialog,
            showCallSheet = local.showCallSheet,
            showVoiceDialog = local.showVoiceDialog,
            voiceTargetField = local.voiceTargetField,
            toastMessage = local.toastMessage,
            selectedDriverId = local.selectedDriverId,
            aiChatMessages = local.aiChatMessages,
            aiChatStatus = local.aiChatStatus,
            photoAiState = local.photoAiState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ApnaUiState()
    )

    fun selectTab(tab: MainTab) {
        localNav.update { it.copy(activeTab = tab, overlay = AppOverlay.None) }
    }

    fun closeOverlay() {
        localNav.update { it.copy(overlay = AppOverlay.None) }
    }

    fun openMyBookings() {
        localNav.update { it.copy(overlay = AppOverlay.MyBookings) }
    }

    fun openPhotoPriceEstimator() {
        localNav.update { it.copy(overlay = AppOverlay.PhotoPrice) }
    }

    fun openAiSaathi() {
        localNav.update { it.copy(overlay = AppOverlay.AiSaathi) }
    }

    fun resetPhotoAiState() {
        localNav.update { it.copy(photoAiState = PhotoAiState.Idle) }
    }

    fun analyzePhotoWithAi(context: Context, uri: Uri, userNote: String) {
        val vehicles = uiState.value.vehicles
        if (vehicles.isEmpty()) return

        localNav.update { it.copy(photoAiState = PhotoAiState.Loading) }
        viewModelScope.launch {
            try {
                val bitmap = aiService.decodeScaledBitmap(context, uri, maxDimPx = 1024)
                val result = aiService.analyzePhotoForVehicle(bitmap, userNote, vehicles)
                localNav.update { it.copy(photoAiState = PhotoAiState.Success(result)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI photo analysis timed out", e)
                localNav.update {
                    it.copy(photoAiState = PhotoAiState.Error("AI response mein samay lag raha hai. Kripya dubara try karein."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI photo analysis failed", e)
                localNav.update {
                    it.copy(
                        photoAiState = PhotoAiState.Error(
                            e.localizedMessage ?: "AI photo check abhi fail hua. Internet check karke dubara try karein."
                        )
                    )
                }
            }
        }
    }

    fun sendAiChatMessage(rawMessage: String) {
        val userText = rawMessage.trim()
        if (userText.isEmpty()) return

        lastUserAiPrompt = userText
        val userMsg = AiChatMessage(
            id = messageIdCounter.getAndIncrement(),
            text = userText,
            isUser = true
        )
        val streamingId = messageIdCounter.getAndIncrement()

        localNav.update {
            it.copy(
                aiChatMessages = it.aiChatMessages + userMsg,
                aiChatStatus = AiChatStatus.Loading
            )
        }

        val stateSnapshot = uiState.value
        viewModelScope.launch {
            try {
                val finalReply = aiService.streamChatReply(
                    history = aiHistory.toList(),
                    userMessage = userText,
                    vehicles = stateSnapshot.vehicles,
                    settings = stateSnapshot.settings,
                    onPartialText = { partial ->
                        localNav.update { current ->
                            val existingIdx = current.aiChatMessages.indexOfFirst { it.id == streamingId }
                            val updatedList = if (existingIdx >= 0) {
                                current.aiChatMessages.toMutableList().apply {
                                    this[existingIdx] = this[existingIdx].copy(text = partial)
                                }
                            } else {
                                current.aiChatMessages + AiChatMessage(
                                    id = streamingId,
                                    text = partial,
                                    isUser = false
                                )
                            }
                            current.copy(
                                aiChatMessages = updatedList,
                                aiChatStatus = AiChatStatus.Streaming
                            )
                        }
                    }
                )
                if (finalReply.isNotBlank()) {
                    aiHistory.add(content("user") { text(userText) })
                    aiHistory.add(content("model") { text(finalReply) })
                    localNav.update { it.copy(aiChatStatus = AiChatStatus.Idle) }
                } else {
                    localNav.update {
                        it.copy(aiChatStatus = AiChatStatus.Error("AI se jawab nahi mila. Dubara koshish karein."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                localNav.update {
                    it.copy(aiChatStatus = AiChatStatus.Error("Network slow hai — jawab aane mein timeout hua. Dubara try karein."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                localNav.update {
                    it.copy(
                        aiChatStatus = AiChatStatus.Error(
                            e.localizedMessage ?: "AI Saathi abhi connect nahi ho pa raha. Kripya dubara try karein."
                        )
                    )
                }
            }
        }
    }

    fun retryLastAiMessage() {
        val last = lastUserAiPrompt ?: return
        sendAiChatMessage(last)
    }

    fun startBooking(mode: String, preferredVehicleName: String? = null, vehicleId: Int? = null) {
        val currentVehicles = uiState.value.vehicles
        val chosen = when {
            vehicleId != null -> currentVehicles.find { it.id == vehicleId }
            preferredVehicleName != null -> currentVehicles.find {
                it.name.equals(preferredVehicleName, ignoreCase = true)
            }
            else -> currentVehicles.find { it.name.contains("Tata Ace", ignoreCase = true) }
        }
        localNav.update {
            it.copy(
                overlay = AppOverlay.Booking,
                draft = it.draft.copy(
                    bookingMode = mode,
                    selectedVehicleId = chosen?.id ?: it.draft.selectedVehicleId,
                    showPriceEstimate = false
                )
            )
        }
    }

    fun clearBookingDraft() {
        val currentVehicle = uiState.value.selectedVehicle
        localNav.update {
            it.copy(draft = BookingDraft(selectedVehicleId = currentVehicle?.id))
        }
        showToast("Form saaf ho gaya")
    }

    fun selectBookingVehicle(vehicle: VehicleEntity) {
        localNav.update {
            it.copy(draft = it.draft.copy(selectedVehicleId = vehicle.id))
        }
    }

    fun updatePickup(text: String) {
        localNav.update {
            val dist = IntentHelpers.estimateDistanceKm(text, it.draft.dropLocation)
            it.copy(draft = it.draft.copy(pickupLocation = text, distanceKm = dist))
        }
    }

    fun updateDrop(text: String) {
        localNav.update {
            val dist = IntentHelpers.estimateDistanceKm(it.draft.pickupLocation, text)
            it.copy(draft = it.draft.copy(dropLocation = text, distanceKm = dist))
        }
    }

    fun updateSchedule(schedule: String) {
        localNav.update { it.copy(draft = it.draft.copy(scheduleDate = schedule)) }
    }

    fun updateDistanceKm(km: Int) {
        localNav.update { it.copy(draft = it.draft.copy(distanceKm = km.coerceIn(1, 80))) }
    }

    fun updateBookingPhoto(uri: Uri?, note: String = "") {
        localNav.update {
            it.copy(draft = it.draft.copy(selectedPhotoUri = uri, photoNote = note))
        }
    }

    fun revealPriceEstimate() {
        val draft = localNav.value.draft
        if (draft.pickupLocation.isBlank() || draft.dropLocation.isBlank()) {
            showToast("Pehle Step 1 aur Step 2 mein location daalo")
            return
        }
        localNav.update { it.copy(draft = it.draft.copy(showPriceEstimate = true)) }
    }

    fun confirmBooking(channel: String, onCreated: (BookingSummaryMessage) -> Unit) {
        val state = uiState.value
        val vehicle = state.selectedVehicle ?: return
        val draft = state.draft
        val pickup = draft.pickupLocation.trim().ifEmpty { "Pickup Point" }
        val drop = draft.dropLocation.trim().ifEmpty { "Drop Point" }
        val distance = draft.distanceKm.coerceAtLeast(1)
        val totalFare = IntentHelpers.calculateFare(
            basePrice = vehicle.basePrice,
            vehiclePerKm = vehicle.pricePerKm,
            adminDefaultPerKm = state.settings.defaultPricePerKm,
            distanceKm = distance
        )
        val customerPhone = state.settings.loggedInPhone.ifBlank { "9876543210" }
        val customerName = state.settings.loggedInName.ifBlank { "Bharavahanam Customer" }

        viewModelScope.launch {
            val id = repository.createBooking(
                customerName = customerName,
                customerPhone = customerPhone,
                pickupLocation = pickup,
                dropLocation = drop,
                scheduleDate = draft.scheduleDate,
                vehicle = vehicle,
                distanceKm = distance,
                totalFare = totalFare,
                commissionPercent = state.settings.commissionPercent,
                bookingMode = draft.bookingMode,
                photoNote = draft.photoNote
            )
            val msg = buildString {
                append("Namaste Bharavahanam! Mujhe gaadi book karni hai.\n")
                append("Booking ID: #BV$id\n")
                append("Gaadi: ${vehicle.name}\n")
                append("Uthana hai: $pickup\n")
                append("Pahuchana hai: $drop\n")
                append("Kab chahiye: ${draft.scheduleDate}\n")
                append("Distance: ~$distance km\n")
                append("Estimated Bhada: Rs $totalFare\n")
                if (draft.photoNote.isNotBlank()) {
                    append("Saaman: ${draft.photoNote}\n")
                }
                append("Phone: $customerPhone")
            }
            localNav.update {
                it.copy(
                    toastMessage = "Booking #BV$id pakki ho gayi! ($channel)",
                    draft = BookingDraft(selectedVehicleId = vehicle.id),
                    overlay = AppOverlay.MyBookings
                )
            }
            onCreated(
                BookingSummaryMessage(
                    whatsappNumber = state.settings.whatsappNumber,
                    helplinePhone = state.settings.helplinePhone,
                    message = msg
                )
            )
        }
    }

    data class BookingSummaryMessage(
        val whatsappNumber: String,
        val helplinePhone: String,
        val message: String
    )

    fun openCallSheet() {
        localNav.update { it.copy(showCallSheet = true) }
    }

    fun dismissCallSheet() {
        localNav.update { it.copy(showCallSheet = false) }
    }

    fun openOtpDialog() {
        localNav.update { it.copy(showOtpDialog = true) }
    }

    fun dismissOtpDialog() {
        localNav.update { it.copy(showOtpDialog = false) }
    }

    fun verifyOtpAndLogin(phone: String, name: String) {
        viewModelScope.launch {
            repository.saveLoggedInUser(phone = phone, name = name.ifBlank { "Bharavahanam Member" })
            localNav.update {
                it.copy(
                    showOtpDialog = false,
                    toastMessage = "Swagat hai! +91 $phone verified ✓"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
            showToast("Mobile number logout ho gaya")
        }
    }

    fun openVoiceDialog(target: VoiceTarget) {
        localNav.update { it.copy(showVoiceDialog = true, voiceTargetField = target) }
    }

    fun dismissVoiceDialog() {
        localNav.update { it.copy(showVoiceDialog = false) }
    }

    fun applyVoiceText(spokenText: String) {
        val target = localNav.value.voiceTargetField
        val parsed = IntentHelpers.parseVoiceCommand(spokenText)
        localNav.update { current ->
            var nextDraft = current.draft
            when (target) {
                VoiceTarget.PICKUP -> {
                    val p = parsed.pickup ?: spokenText.trim()
                    nextDraft = nextDraft.copy(
                        pickupLocation = p,
                        distanceKm = IntentHelpers.estimateDistanceKm(p, nextDraft.dropLocation)
                    )
                }
                VoiceTarget.DROP -> {
                    val d = parsed.drop ?: parsed.pickup ?: spokenText.trim()
                    nextDraft = nextDraft.copy(
                        dropLocation = d,
                        distanceKm = IntentHelpers.estimateDistanceKm(nextDraft.pickupLocation, d)
                    )
                }
                VoiceTarget.BOTH -> {
                    val p = parsed.pickup ?: nextDraft.pickupLocation
                    val d = parsed.drop ?: nextDraft.dropLocation
                    val vehicleMatch = parsed.vehicleHint?.let { hint ->
                        uiState.value.vehicles.find { it.name.equals(hint, ignoreCase = true) }?.id
                    }
                    nextDraft = nextDraft.copy(
                        pickupLocation = p,
                        dropLocation = d,
                        scheduleDate = parsed.schedule ?: nextDraft.scheduleDate,
                        selectedVehicleId = vehicleMatch ?: nextDraft.selectedVehicleId,
                        distanceKm = IntentHelpers.estimateDistanceKm(p, d),
                        showPriceEstimate = p.isNotBlank() && d.isNotBlank()
                    )
                }
            }
            current.copy(
                overlay = AppOverlay.Booking,
                showVoiceDialog = false,
                draft = nextDraft,
                toastMessage = "Sun liya: \"$spokenText\""
            )
        }
    }

    fun selectActiveDriver(driverId: Int) {
        localNav.update { it.copy(selectedDriverId = driverId) }
    }

    fun toggleDriverOnline(driver: DriverEntity) {
        viewModelScope.launch {
            repository.toggleDriverOnline(driver)
            showToast(if (!driver.isOnline) "${driver.name} ab ONLINE hain" else "${driver.name} ab OFFLINE hain")
        }
    }

    fun driverAcceptOrder(booking: BookingEntity) {
        val driver = uiState.value.activeDriver ?: return
        viewModelScope.launch {
            repository.acceptBooking(booking.id, driver)
            showToast("Order #BV${booking.id} aapka hua! Chalo pickup par")
        }
    }

    fun driverDeclineOrder(booking: BookingEntity) {
        viewModelScope.launch {
            repository.declineBooking(booking.id)
            showToast("Order #BV${booking.id} skip kar diya gaya")
        }
    }

    fun driverCompleteOrder(booking: BookingEntity) {
        val driver = uiState.value.activeDriver
        viewModelScope.launch {
            repository.completeBooking(booking, driver)
            showToast("Shabash! ₹${booking.driverEarning} aapki kamai mein jud gaye")
        }
    }

    fun adminAddDriver(name: String, phone: String, vehicleNumber: String, vehicleType: String) {
        viewModelScope.launch {
            repository.addDriver(name, phone, vehicleNumber, vehicleType)
            showToast("Driver $name jud gaye!")
        }
    }

    fun adminAddVehicle(
        name: String,
        basePrice: Int,
        pricePerKm: Int,
        maxWeightKg: Int,
        bestFor: String,
        imageKey: String
    ) {
        viewModelScope.launch {
            repository.addVehicle(name, basePrice, pricePerKm, maxWeightKg, bestFor, imageKey)
            showToast("Gaadi $name list mein jud gayi!")
        }
    }

    fun adminUpdateSettings(pricePerKm: Int, commissionPercent: Int, helplinePhone: String) {
        viewModelScope.launch {
            repository.updateSettings(pricePerKm, commissionPercent, helplinePhone)
            showToast("Naye rates aur $commissionPercent% commission save ho gaye!")
        }
    }

    fun showToast(message: String) {
        localNav.update { it.copy(toastMessage = message) }
    }

    fun consumeToast() {
        localNav.update { it.copy(toastMessage = null) }
    }

    companion object {
        fun factory(
            repository: TransportRepository,
            aiService: BharavahanamAiService
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TransportViewModel(repository, aiService) as T
                }
            }
        }
    }
}
