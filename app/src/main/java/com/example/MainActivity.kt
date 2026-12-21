package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.data.BookingStatus
import com.example.ui.components.ApnaBottomBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiSaathiScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.CallBookSheet
import com.example.ui.screens.DriverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyBookingsScreen
import com.example.ui.screens.OtpLoginDialog
import com.example.ui.screens.PhotoPriceEstimatorScreen
import com.example.ui.screens.VehiclesScreen
import com.example.ui.screens.VoiceBookingDialog
import com.example.ui.theme.ApnaTransportTheme
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.SoftDarkGrey
import com.example.ui.theme.WarmWhite
import com.example.ui.util.IntentHelpers
import com.example.ui.viewmodel.AppOverlay
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.TransportViewModel
import com.example.ui.viewmodel.VoiceTarget

class MainActivity : ComponentActivity() {

    private val viewModel: TransportViewModel by viewModels {
        val app = application as ApnaTransportApp
        TransportViewModel.factory(app.repository, app.aiService)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            ApnaTransportTheme {
                ApnaTransportRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ApnaTransportRoot(viewModel: TransportViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val showBottomBar = state.overlay == AppOverlay.None

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SoftDarkGrey,
                    contentColor = WarmWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                ApnaBottomBar(
                    activeTab = state.activeTab,
                    pendingCount = state.pendingOrders.size,
                    onSelectTab = viewModel::selectTab
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = state.overlay,
                label = "overlay_transition"
            ) { overlay ->
                when (overlay) {
                    AppOverlay.Booking -> {
                        BookingScreen(
                            draft = state.draft,
                            vehicles = state.vehicles,
                            selectedVehicle = state.selectedVehicle,
                            adminDefaultPerKm = state.settings.defaultPricePerKm,
                            onBack = viewModel::closeOverlay,
                            onSelectVehicle = viewModel::selectBookingVehicle,
                            onPickupChange = viewModel::updatePickup,
                            onDropChange = viewModel::updateDrop,
                            onScheduleChange = viewModel::updateSchedule,
                            onDistanceChange = viewModel::updateDistanceKm,
                            onPhotoSelected = { uri -> viewModel.updateBookingPhoto(uri) },
                            onVoiceTap = { target -> viewModel.openVoiceDialog(target) },
                            onSeePrice = viewModel::revealPriceEstimate,
                            onWhatsAppBook = {
                                viewModel.confirmBooking("WhatsApp") { summary ->
                                    IntentHelpers.openWhatsApp(
                                        context,
                                        summary.whatsappNumber,
                                        summary.message
                                    )
                                }
                            },
                            onCallBook = {
                                viewModel.confirmBooking("Call") { summary ->
                                    IntentHelpers.openDialer(context, summary.helplinePhone)
                                }
                            },
                            onClearForm = viewModel::clearBookingDraft
                        )
                    }

                    AppOverlay.PhotoPrice -> {
                        PhotoPriceEstimatorScreen(
                            vehicles = state.vehicles,
                            adminDefaultPerKm = state.settings.defaultPricePerKm,
                            photoAiState = state.photoAiState,
                            onAnalyzePhotoWithAi = { uri, note ->
                                viewModel.analyzePhotoWithAi(context, uri, note)
                            },
                            onResetPhotoAi = viewModel::resetPhotoAiState,
                            onBack = viewModel::closeOverlay,
                            onBookRecommended = { vehicle, uri, note ->
                                viewModel.updateBookingPhoto(uri, note)
                                viewModel.startBooking(
                                    mode = "Photo Estimate Booking",
                                    vehicleId = vehicle.id
                                )
                            },
                            onSendPhotoWhatsApp = { msg ->
                                IntentHelpers.openWhatsApp(
                                    context,
                                    state.settings.whatsappNumber,
                                    msg
                                )
                            }
                        )
                    }

                    AppOverlay.MyBookings -> {
                        MyBookingsScreen(
                            bookings = state.bookings,
                            whatsappNumber = state.settings.whatsappNumber,
                            onBack = viewModel::closeOverlay,
                            onNewBookingClick = {
                                viewModel.startBooking(mode = "Saaman Bhejna")
                            }
                        )
                    }

                    AppOverlay.AiSaathi -> {
                        AiSaathiScreen(
                            messages = state.aiChatMessages,
                            status = state.aiChatStatus,
                            onBack = viewModel::closeOverlay,
                            onSendMessage = viewModel::sendAiChatMessage,
                            onRetryLast = viewModel::retryLastAiMessage,
                            onOpenBooking = {
                                viewModel.startBooking(mode = "Saaman Bhejna")
                            }
                        )
                    }

                    AppOverlay.None -> {
                        Crossfade(
                            targetState = state.activeTab,
                            label = "tab_transition"
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    loggedInPhone = state.settings.loggedInPhone,
                                    bookingsCount = state.bookings.size,
                                    onGharShiftClick = {
                                        viewModel.startBooking(
                                            mode = "Ghar Shift Karna Hai",
                                            preferredVehicleName = "Tempo 407"
                                        )
                                    },
                                    onSaamanBhejnaClick = {
                                        viewModel.selectTab(MainTab.VEHICLES)
                                    },
                                    onBikeClick = {
                                        viewModel.startBooking(
                                            mode = "Bike Bhejni Hai",
                                            preferredVehicleName = "Bike"
                                        )
                                    },
                                    onCallClick = viewModel::openCallSheet,
                                    onVoiceClick = { viewModel.openVoiceDialog(VoiceTarget.BOTH) },
                                    onPhotoPriceClick = viewModel::openPhotoPriceEstimator,
                                    onAiSaathiClick = viewModel::openAiSaathi,
                                    onOtpClick = viewModel::openOtpDialog,
                                    onHistoryClick = viewModel::openMyBookings
                                )

                                MainTab.VEHICLES -> VehiclesScreen(
                                    vehicles = state.vehicles,
                                    adminDefaultPerKm = state.settings.defaultPricePerKm,
                                    onSelectVehicle = { vehicle ->
                                        viewModel.startBooking(
                                            mode = "${vehicle.name} Book Karo",
                                            vehicleId = vehicle.id
                                        )
                                    },
                                    onPhotoPriceClick = viewModel::openPhotoPriceEstimator
                                )

                                MainTab.DRIVER -> DriverScreen(
                                    drivers = state.drivers,
                                    activeDriver = state.activeDriver,
                                    pendingOrders = state.pendingOrders,
                                    activeOrder = state.activeAcceptedOrder,
                                    completedBookings = state.bookings.filter { it.status == BookingStatus.COMPLETED },
                                    earnings = state.driverEarnings,
                                    commissionPercent = state.settings.commissionPercent,
                                    onSelectDriver = viewModel::selectActiveDriver,
                                    onToggleOnline = viewModel::toggleDriverOnline,
                                    onAcceptOrder = viewModel::driverAcceptOrder,
                                    onDeclineOrder = viewModel::driverDeclineOrder,
                                    onCompleteOrder = viewModel::driverCompleteOrder,
                                    onCallCustomer = { phone -> IntentHelpers.openDialer(context, phone) }
                                )

                                MainTab.ADMIN -> AdminScreen(
                                    bookings = state.bookings,
                                    drivers = state.drivers,
                                    vehicles = state.vehicles,
                                    settings = state.settings,
                                    totalRevenue = state.totalCompletedRevenue,
                                    totalCommission = state.totalCommissionEarned,
                                    onAddDriver = viewModel::adminAddDriver,
                                    onAddVehicle = viewModel::adminAddVehicle,
                                    onUpdateSettings = viewModel::adminUpdateSettings,
                                    onCallCustomer = { phone -> IntentHelpers.openDialer(context, phone) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showOtpDialog) {
        OtpLoginDialog(
            currentPhone = state.settings.loggedInPhone,
            currentName = state.settings.loggedInName,
            onDismiss = viewModel::dismissOtpDialog,
            onVerifySuccess = viewModel::verifyOtpAndLogin,
            onLogout = viewModel::logout
        )
    }

    if (state.showCallSheet) {
        CallBookSheet(
            helplinePhone = state.settings.helplinePhone,
            onDismiss = viewModel::dismissCallSheet,
            onDirectCall = {
                viewModel.dismissCallSheet()
                IntentHelpers.openDialer(context, state.settings.helplinePhone)
            },
            onWhatsAppChat = {
                viewModel.dismissCallSheet()
                IntentHelpers.openWhatsApp(
                    context,
                    state.settings.whatsappNumber,
                    "Namaste Bharavahanam! Mujhe phone/WhatsApp par gaadi book karni hai."
                )
            }
        )
    }

    if (state.showVoiceDialog) {
        VoiceBookingDialog(
            onDismiss = viewModel::dismissVoiceDialog,
            onSpokenText = viewModel::applyVoiceText
        )
    }
}
