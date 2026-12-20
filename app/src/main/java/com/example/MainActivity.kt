package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.example.model.FixoraDestination
import com.example.model.FixoraTab
import com.example.ui.components.FixoraAmbientCanvas
import com.example.ui.components.FloatingBottomNav
import com.example.ui.screens.BookingFlowScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.BrandModelsScreen
import com.example.ui.screens.DiagnosisScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ModelDetailScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TechnicianProfileScreen
import com.example.ui.theme.ElevatedGlass
import com.example.ui.theme.FixoraTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.viewmodel.FixoraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FixoraTheme {
                FixoraAppRoot()
            }
        }
    }
}

@Composable
fun FixoraAppRoot(viewModel: FixoraViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val destination = uiState.currentDestination

        // Persistent ambient midnight-cyan backdrop for all screens after Splash
        if (destination !is FixoraDestination.Splash && destination !is FixoraDestination.Onboarding) {
            FixoraAmbientCanvas(
                glowIntensity = if (uiState.ambientGlowEnabled) 1f else 0.2f,
                showParticles = uiState.ambientGlowEnabled
            )
        }

        AnimatedContent(
            targetState = destination,
            transitionSpec = {
                (fadeIn() + scaleIn(initialScale = 0.97f)) togetherWith fadeOut()
            },
            label = "root_nav"
        ) { dest ->
            when (dest) {
                FixoraDestination.Splash -> {
                    SplashScreen(onFinished = viewModel::finishSplash)
                }

                FixoraDestination.Onboarding -> {
                    OnboardingScreen(onFinish = viewModel::completeOnboarding)
                }

                is FixoraDestination.MainShell -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            when (uiState.selectedTab) {
                                FixoraTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    services = viewModel.services,
                                    brands = viewModel.brands,
                                    models = viewModel.models,
                                    technicians = viewModel.technicians,
                                    onSelectLocation = viewModel::updateLocation,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onMarkNotificationsRead = viewModel::markNotificationsRead,
                                    onBookRepair = { serviceId ->
                                        viewModel.navigateTo(FixoraDestination.BookingFlow(preselectedServiceId = serviceId))
                                    },
                                    onExploreServices = { viewModel.selectTab(FixoraTab.SERVICES) },
                                    onSelectBrand = { brandId ->
                                        viewModel.navigateTo(FixoraDestination.BrandModels(brandId))
                                    },
                                    onSelectModel = { modelId ->
                                        viewModel.navigateTo(FixoraDestination.ModelDetail(modelId))
                                    },
                                    onOpenDiagnosis = {
                                        viewModel.navigateTo(FixoraDestination.Diagnosis())
                                    },
                                    onOpenBookingsTab = { viewModel.selectTab(FixoraTab.BOOKINGS) },
                                    onOpenTechnician = { techId ->
                                        viewModel.navigateTo(FixoraDestination.TechnicianDetail(techId))
                                    },
                                    onOpenProfileTab = { viewModel.selectTab(FixoraTab.PROFILE) }
                                )

                                FixoraTab.SERVICES -> ServicesScreen(
                                    services = viewModel.services,
                                    selectedFilter = uiState.selectedServiceFilter,
                                    onSelectFilter = viewModel::updateServiceFilter,
                                    onExploreService = { serviceId ->
                                        viewModel.navigateTo(FixoraDestination.BookingFlow(preselectedServiceId = serviceId))
                                    },
                                    onOpenDiagnosis = {
                                        viewModel.navigateTo(FixoraDestination.Diagnosis())
                                    }
                                )

                                FixoraTab.BOOKINGS -> BookingsScreen(
                                    bookings = uiState.bookings,
                                    technicians = viewModel.technicians,
                                    onOpenTechnician = { techId ->
                                        viewModel.navigateTo(FixoraDestination.TechnicianDetail(techId))
                                    },
                                    onBookNewRepair = {
                                        viewModel.navigateTo(FixoraDestination.BookingFlow())
                                    }
                                )

                                FixoraTab.OFFERS -> OffersScreen(
                                    coupons = viewModel.coupons,
                                    loyaltyPoints = uiState.loyaltyPoints,
                                    isPrimeMember = uiState.isPrimeMember,
                                    appliedCouponCode = uiState.bookingDraft.appliedCouponCode,
                                    onApplyCoupon = viewModel::applyCoupon,
                                    onRedeemPoints = viewModel::redeemPointsForCoupon,
                                    onTogglePrime = viewModel::togglePrimeMembership,
                                    onCopyReferral = {
                                        viewModel.showToast("Referral code FIX-AARAV25 copied!")
                                    }
                                )

                                FixoraTab.PROFILE -> ProfileScreen(
                                    uiState = uiState,
                                    savedDevices = viewModel.savedDevices,
                                    savedAddresses = viewModel.savedAddresses,
                                    paymentMethods = viewModel.paymentMethods,
                                    warranties = viewModel.warranties,
                                    onInspectDevice = { modelId ->
                                        viewModel.navigateTo(FixoraDestination.ModelDetail(modelId))
                                    },
                                    onOpenBookings = { viewModel.selectTab(FixoraTab.BOOKINGS) },
                                    onOpenOffers = { viewModel.selectTab(FixoraTab.OFFERS) },
                                    onToggleDoorstepAlerts = viewModel::toggleDoorstepAlerts,
                                    onToggleHaptics = viewModel::toggleHaptics,
                                    onToggleAmbientGlow = viewModel::toggleAmbientGlow,
                                    onSupportTap = {
                                        viewModel.showToast("24/7 Concierge desk pinged — avg reply 2 min.")
                                    }
                                )
                            }
                        }

                        // Floating Futuristic Bottom Navigation Bar
                        FloatingBottomNav(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab,
                            hasActiveBooking = uiState.activeBooking != null,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

                is FixoraDestination.BrandModels -> {
                    BrandModelsScreen(
                        initialBrandId = dest.brandId,
                        brands = viewModel.brands,
                        models = viewModel.models,
                        onBack = viewModel::popBack,
                        onSelectModel = { modelId ->
                            viewModel.navigateTo(FixoraDestination.ModelDetail(modelId))
                        }
                    )
                }

                is FixoraDestination.ModelDetail -> {
                    val model = viewModel.models.find { it.id == dest.modelId } ?: viewModel.models.first()
                    ModelDetailScreen(
                        model = model,
                        onBack = viewModel::popBack,
                        onDiagnose = {
                            viewModel.navigateTo(FixoraDestination.Diagnosis(model.id))
                        },
                        onBookRepair = {
                            viewModel.navigateTo(FixoraDestination.BookingFlow(preselectedModelId = model.id))
                        }
                    )
                }

                is FixoraDestination.Diagnosis -> {
                    val model = viewModel.models.find { it.id == dest.modelId } ?: viewModel.models.first()
                    DiagnosisScreen(
                        model = model,
                        parts = viewModel.diagnosisParts,
                        selectedArea = uiState.selectedDiagnosisArea,
                        onSelectArea = viewModel::selectDiagnosisArea,
                        onBack = viewModel::popBack,
                        onProceedToBooking = { serviceId, note ->
                            viewModel.navigateTo(
                                FixoraDestination.BookingFlow(
                                    preselectedServiceId = serviceId,
                                    preselectedModelId = model.id,
                                    initialNote = note
                                )
                            )
                        }
                    )
                }

                is FixoraDestination.BookingFlow -> {
                    val estimate = viewModel.computeBookingEstimate(uiState.bookingDraft)
                    BookingFlowScreen(
                        draft = uiState.bookingDraft,
                        confirmedBookingId = uiState.bookingConfirmedId,
                        services = viewModel.services,
                        brands = viewModel.brands,
                        models = viewModel.models,
                        estimate = estimate,
                        onBack = viewModel::popBack,
                        onStepChange = viewModel::setBookingStep,
                        onUpdateDraft = viewModel::updateBookingDraft,
                        onToggleIssueTag = viewModel::toggleIssueTag,
                        onAddPhotos = viewModel::addBookingPhotos,
                        onRemovePhoto = viewModel::removeBookingPhoto,
                        onApplyCoupon = viewModel::applyCoupon,
                        onConfirmBooking = viewModel::confirmBooking,
                        onTrackOrder = viewModel::openBookingInTracker
                    )
                }

                is FixoraDestination.TechnicianDetail -> {
                    TechnicianProfileScreen(
                        initialTechId = dest.technicianId,
                        technicians = viewModel.technicians,
                        onBack = viewModel::popBack,
                        onShowMessage = viewModel::showToast
                    )
                }
            }
        }

        // Sleek floating snackbar toast positioned cleanly above bottom nav
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ElevatedGlass,
                contentColor = PremiumWhite,
                actionColor = NeonCyan,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}
