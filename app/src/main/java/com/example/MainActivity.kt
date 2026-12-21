package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppMode
import com.example.model.FixoraDestination
import com.example.model.FixoraTab
import com.example.ui.components.FixoraAmbientCanvas
import com.example.ui.components.FloatingBottomNav
import com.example.ui.screens.AdminShellScreen
import com.example.ui.screens.BookingFlowScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.DiagnosisScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LaptopBrandsScreen
import com.example.ui.screens.LaptopModelDetailScreen
import com.example.ui.screens.LaptopModelsScreen
import com.example.ui.screens.LiveTrackingScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TechnicianProfileScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.FixoraTheme
import com.example.ui.theme.PremiumWhite
import com.example.viewmodel.FixoraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            FixoraTheme {
                FixoraApp()
            }
        }
    }
}

@Composable
fun FixoraApp(vm: FixoraViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeSnackbar()
        }
    }

    val destination = state.currentDestination
    val isAdminMode = state.appMode == AppMode.ADMIN
    val isSplash = !isAdminMode && destination is FixoraDestination.Splash
    val showBottomBar = !isAdminMode && destination is FixoraDestination.MainShell

    Box(modifier = Modifier.fillMaxSize()) {
        // Airy light-lavender animated studio ambient canvas
        FixoraAmbientCanvas(
            glowIntensity = if (isSplash) 1.15f else 0.78f,
            showParticles = isSplash
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            AnimatedContent(
                targetState = state.appMode,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                label = "aur_mode_switch"
            ) { mode ->
                if (mode == AppMode.ADMIN) {
                    AdminShellScreen(
                        state = state,
                        onSelectTab = vm::selectAdminTab,
                        onSwitchToUser = { vm.switchAppMode(AppMode.USER) },
                        onFilterOrders = vm::setAdminOrderFilter,
                        onAssignTech = vm::adminAssignTechnician,
                        onAdvanceOrder = vm::adminAdvanceBookingStatus,
                        onCancelOrder = vm::adminCancelBooking,
                        onOpenOrderOnMap = vm::openOrderOnAdminMap,
                        onSelectMapTech = vm::selectMapTech,
                        onMoveTechNextStop = vm::adminMoveTechnicianNextStop,
                        onToggleTechAvailability = vm::adminToggleTechnicianAvailability,
                        onAdjustServicePrice = vm::adminAdjustServicePrice,
                        onToggleServiceEnabled = vm::adminToggleServiceEnabled,
                        onToggleOfferEnabled = vm::adminToggleOfferEnabled,
                        onReplyChat = vm::adminReplyToUserChat,
                        onResolveComplaint = vm::adminResolveComplaint
                    )
                } else {
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    val isFromSplash = initialState is FixoraDestination.Splash
                    val isTabSwitch = initialState is FixoraDestination.MainShell && targetState is FixoraDestination.MainShell
                    when {
                        isFromSplash -> (scaleIn(tween(260), initialScale = 0.94f) + fadeIn(tween(220))) togetherWith fadeOut(tween(150))
                        isTabSwitch -> fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        else -> (slideInHorizontally(tween(240)) { it / 6 } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(180)) { -it / 8 } + fadeOut(tween(150)))
                    }
                },
                label = "fixora_nav"
            ) { dest ->
                when (dest) {
                    FixoraDestination.Splash -> {
                        SplashScreen(onFinished = vm::finishSplash)
                    }

                    is FixoraDestination.MainShell -> {
                        when (dest.tab) {
                            FixoraTab.HOME -> HomeScreen(
                                state = state,
                                onSelectLocation = vm::setLocation,
                                onMarkNotificationsRead = vm::markAllNotificationsRead,
                                onSearchChange = vm::setSearchQuery,
                                onOpenServices = { vm.selectTab(FixoraTab.SERVICES) },
                                onOpenBrands = { vm.navigateTo(FixoraDestination.LaptopBrands) },
                                onOpenBrandModels = vm::openBrandModels,
                                onOpenDiagnosis = { vm.openDiagnosis() },
                                onOpenBooking = { srvId -> vm.openBooking(serviceId = srvId) },
                                onOpenTechnicians = { vm.openTechnicians() },
                                onOpenSupport = vm::openSupport,
                                onOpenOffers = { vm.selectTab(FixoraTab.OFFERS) },
                                onOpenProfile = { vm.selectTab(FixoraTab.PROFILE) },
                                onApplyOffer = { off -> vm.applyCoupon(off.code) },
                                onOpenActiveTracking = vm::openLiveTracking
                            )

                            FixoraTab.SERVICES -> ServicesScreen(
                                state = state,
                                onSearchChange = vm::setSearchQuery,
                                onSelectCategory = vm::setServiceCategory,
                                onOpenDiagnosis = { vm.openDiagnosis() },
                                onBookService = { srvId -> vm.openBooking(serviceId = srvId) }
                            )

                            FixoraTab.BOOKINGS -> BookingsScreen(
                                state = state,
                                onSelectFilter = vm::setBookingFilter,
                                onTrackRepair = vm::openLiveTracking,
                                onCancelBooking = vm::cancelBooking,
                                onBookNew = { vm.openBooking() }
                            )

                            FixoraTab.OFFERS -> OffersScreen(
                                state = state,
                                onApplyOffer = { off ->
                                    vm.applyCoupon(off.code)
                                    vm.openBooking()
                                },
                                onRedeemPoints = vm::redeemPoints,
                                onTogglePrime = vm::togglePrime,
                                onCopyReferral = { vm.showMessage("Referral code FIXAARAV copied!") }
                            )

                            FixoraTab.PROFILE -> ProfileScreen(
                                state = state,
                                onOpenSavedLaptop = vm::openModelDetail,
                                onOpenSupport = vm::openSupport,
                                onOpenBookings = { vm.selectTab(FixoraTab.BOOKINGS) },
                                onOpenTechnicians = { vm.openTechnicians() },
                                onTogglePush = vm::togglePushNotifications,
                                onToggleEta = vm::toggleLiveEtaAlerts,
                                onToggleWarrantySync = vm::toggleAutoWarrantySync,
                                onOpenAdmin = { vm.switchAppMode(AppMode.ADMIN) }
                            )
                        }
                    }

                    FixoraDestination.LaptopBrands -> LaptopBrandsScreen(
                        state = state,
                        onBack = vm::navigateBack,
                        onSelectBrand = vm::openBrandModels
                    )

                    is FixoraDestination.LaptopModels -> LaptopModelsScreen(
                        state = state,
                        initialBrandId = dest.brandId,
                        onBack = vm::navigateBack,
                        onSwitchBrand = vm::openBrandModels,
                        onSelectModel = vm::openModelDetail
                    )

                    is FixoraDestination.LaptopModelDetail -> LaptopModelDetailScreen(
                        state = state,
                        modelId = dest.modelId,
                        onBack = vm::navigateBack,
                        onSelectFinish = vm::selectModelFinish,
                        onDiagnose = { vm.openDiagnosis(dest.modelId) },
                        onBookRepair = { vm.openBooking(modelId = dest.modelId) }
                    )

                    is FixoraDestination.Diagnosis -> DiagnosisScreen(
                        state = state,
                        onBack = vm::navigateBack,
                        onSelectProblem = vm::selectProblem,
                        onBookFix = { srvId, note ->
                            vm.openBooking(serviceId = srvId, modelId = dest.modelId, note = note)
                        }
                    )

                    is FixoraDestination.Booking -> BookingFlowScreen(
                        state = state,
                        estimate = vm.computeEstimate(),
                        onBack = vm::navigateBack,
                        onSelectService = vm::updateDraftService,
                        onSelectModel = vm::updateDraftModel,
                        onDescriptionChange = vm::updateDraftDescription,
                        onPhotosPicked = vm::addDraftPhotos,
                        onRemovePhoto = vm::removeDraftPhoto,
                        onSelectFulfillment = vm::updateDraftFulfillment,
                        onSelectAddress = vm::updateDraftAddress,
                        onSelectDate = vm::updateDraftDate,
                        onSelectSlot = vm::updateDraftSlot,
                        onProceedToPayment = vm::proceedToPayment
                    )

                    FixoraDestination.Payment -> PaymentScreen(
                        state = state,
                        estimate = vm.computeEstimate(),
                        onBack = vm::navigateBack,
                        onSelectPayment = vm::selectPaymentMethod,
                        onApplyCoupon = vm::applyCoupon,
                        onConfirmPayment = vm::confirmPayment,
                        onTrackOrder = vm::finishPaymentAndTrack
                    )

                    is FixoraDestination.Technicians -> TechnicianProfileScreen(
                        state = state,
                        selectedTechId = dest.selectedTechId,
                        onBack = vm::navigateBack,
                        onBookWithTech = { vm.openBooking() }
                    )

                    is FixoraDestination.LiveTracking -> LiveTrackingScreen(
                        state = state,
                        bookingId = dest.bookingId,
                        onBack = vm::navigateBack,
                        onOpenSupport = vm::openSupport
                    )

                    FixoraDestination.Support -> SupportScreen(
                        state = state,
                        onBack = vm::navigateBack,
                        onSendChat = vm::sendChatMessage,
                        onSubmitComplaint = vm::submitComplaint
                    )
                }
            }
                }
            }
        }

        // Persistent floating bottom nav across main tabs
        if (showBottomBar) {
            FloatingBottomNav(
                selectedTab = state.currentTab,
                onSelectTab = vm::selectTab,
                hasActiveBooking = state.hasActiveBooking,
                offersCount = state.offers.size,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Elevated frosted toast feedback
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = if (showBottomBar) 92.dp else 20.dp, start = 20.dp, end = 20.dp)
        ) { data ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.labelLarge.copy(color = PremiumWhite),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    }
}
