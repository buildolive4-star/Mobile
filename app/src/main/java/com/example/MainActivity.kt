package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AruGoogleAuthScreen
import com.example.auth.configureAppCheck
import com.example.auth.firebaseAuthUserFlow
import com.example.auth.signOutUser
import com.example.data.AruContentRepository
import com.example.data.AruFirestoreRepository
import com.example.model.FixoraDestination
import com.example.model.FixoraTab
import com.example.notifications.AruNotificationHelper
import com.example.ui.components.FixoraAmbientCanvas
import com.example.ui.components.FloatingBottomNav
import com.example.ui.components.WebRtcCallDialog
import com.example.ui.screens.AllCategoriesScreen
import com.example.ui.screens.BookingFlowScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.CustomProblemScreen
import com.example.ui.screens.DiagnosisScreen
import com.example.ui.screens.ExpertApplicationScreen
import com.example.ui.screens.ExpertPortalScreen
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
import com.example.ui.screens.SupportChatScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TechnicianProfileScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.FixoraTheme
import com.example.ui.theme.PremiumWhite
import com.example.viewmodel.FixoraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before UI or Firebase operations.
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
        )
        setContent {
            FixoraTheme {
                AruRootHost()
            }
        }
    }
}

@Composable
fun AruRootHost() {
    var showSplash by remember { mutableStateOf(true) }
    val authUser by remember { firebaseAuthUserFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    Box(modifier = Modifier.fillMaxSize()) {
        FixoraAmbientCanvas()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            if (authUser == null) {
                if (!showSplash) {
                    AruGoogleAuthScreen()
                }
            } else {
                val signedInUser = authUser!!
                key(signedInUser.uid) {
                    FixoraApp(user = signedInUser)
                }
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(tween(280)) + slideOutVertically(tween(340, easing = FastOutSlowInEasing)) { -it / 10 }
        ) {
            SplashScreen(onFinished = { showSplash = false })
        }
    }
}

private fun tabDisplayOrder(tab: FixoraTab): Int = when (tab) {
    FixoraTab.HOME -> 0
    FixoraTab.SERVICES -> 1
    FixoraTab.BOOKINGS -> 2
    FixoraTab.OFFERS, FixoraTab.EXPERT_PORTAL -> 3
    FixoraTab.PROFILE -> 4
}

@Composable
fun FixoraApp(
    user: FirebaseUser
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember(user.uid) {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    val repo = remember(user.uid) { AruFirestoreRepository(db, Firebase.auth) }
    val contentRepo = remember(user.uid) { AruContentRepository(db, Firebase.auth) }
    val vm: FixoraViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                FixoraViewModel(
                    appContext = context.applicationContext,
                    repo = repo,
                    contentRepo = contentRepo,
                    uid = user.uid,
                    initialDisplayName = user.displayName,
                    initialEmail = user.email,
                    initialPhotoUrl = user.photoUrl?.toString()
                )
            }
        }
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeSnackbar()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled gracefully by helper */ }

    LaunchedEffect(state.pushNotificationsEnabled) {
        if (state.pushNotificationsEnabled) {
            AruNotificationHelper.ensureChannels(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    var bookingsSeeded by remember { mutableStateOf(false) }
    var prevBookingStates by remember { mutableStateOf<Map<String, Triple<String, String, String>>>(emptyMap()) }
    LaunchedEffect(state.bookings, state.pushNotificationsEnabled) {
        val currentMap = state.bookings.associate { it.bookingId to Triple(it.status.name, it.arrivalStatus, it.workflowStage) }
        if (!bookingsSeeded) {
            bookingsSeeded = true
            prevBookingStates = currentMap
        } else if (state.pushNotificationsEnabled) {
            state.bookings.forEach { b ->
                val prev = prevBookingStates[b.bookingId]
                if (prev != null) {
                    if (prev.third != "ESTIMATE_GENERATED" && b.workflowStage == "ESTIMATE_GENERATED") {
                        AruNotificationHelper.show(
                            context = context,
                            id = 1100 + b.bookingId.hashCode().and(0x0FFF),
                            title = "Estimate Ready • ₹${b.estimateTotal}",
                            message = "Tap to Approve or Reject quotation for ${b.laptopName}."
                        )
                    } else if (prev.third != "JOB_PAUSED" && b.workflowStage == "JOB_PAUSED") {
                        AruNotificationHelper.show(
                            context = context,
                            id = 1150 + b.bookingId.hashCode().and(0x0FFF),
                            title = "Job Paused • Parts Pending",
                            message = "${b.materialPausedReason.ifBlank { "Spare part unavailable" }} (~${b.materialExpectedDays} days)."
                        )
                    } else if (prev.third != "INVOICE_GENERATED" && b.workflowStage == "INVOICE_GENERATED") {
                        AruNotificationHelper.show(
                            context = context,
                            id = 1180 + b.bookingId.hashCode().and(0x0FFF),
                            title = "Invoice Ready • ${b.invoiceNumber}",
                            message = "Final payable ₹${b.invoiceTotal} for ${b.laptopName}."
                        )
                    } else if (prev.third != "JOB_CLOSED" && b.workflowStage == "JOB_CLOSED") {
                        AruNotificationHelper.show(
                            context = context,
                            id = 1190 + b.bookingId.hashCode().and(0x0FFF),
                            title = "Job Closed ✓",
                            message = "${b.laptopName} repair completed and payment received."
                        )
                    } else if (prev.second != "PENDING_USER" && b.arrivalStatus == "PENDING_USER") {
                        val otpPart = if (b.arrivalOtp.isNotBlank()) "Share OTP ${b.arrivalOtp} or tap Approve" else "Tap Approve in app"
                        AruNotificationHelper.show(
                            context = context,
                            id = 1000 + b.bookingId.hashCode().and(0x0FFF),
                            title = "Expert Arrived!",
                            message = "$otpPart for ${b.laptopName}."
                        )
                    } else if (prev.second != "VERIFIED" && b.arrivalStatus == "VERIFIED") {
                        AruNotificationHelper.show(
                            context = context,
                            id = 1200 + b.bookingId.hashCode().and(0x0FFF),
                            title = "Service Verified",
                            message = "Your doorstep verification for ${b.laptopName} is complete."
                        )
                    } else if (prev.first != b.status.name) {
                        AruNotificationHelper.show(
                            context = context,
                            id = 1400 + b.bookingId.hashCode().and(0x0FFF),
                            title = "Booking ${b.status.label}",
                            message = "${b.laptopName} • ${b.statusLabel}"
                        )
                    }
                }
            }
            prevBookingStates = currentMap
        } else {
            prevBookingStates = currentMap
        }
    }

    var chatsSeeded by remember { mutableStateOf(false) }
    var prevChatIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(state.chatMessages, state.pushNotificationsEnabled) {
        val currentChatIds = state.chatMessages.map { it.id }.toSet()
        if (!chatsSeeded) {
            chatsSeeded = true
            prevChatIds = currentChatIds
        } else if (state.pushNotificationsEnabled) {
            state.chatMessages.filter { !it.isFromUser && it.id !in prevChatIds }.takeLast(2).forEach { msg ->
                AruNotificationHelper.show(
                    context = context,
                    id = 1800 + msg.id.hashCode().and(0x0FFF),
                    title = "ARU Support Reply",
                    message = msg.text.ifBlank { "New reply from support" }
                )
            }
            prevChatIds = currentChatIds
        } else {
            prevChatIds = currentChatIds
        }
    }

    val destination = state.currentDestination
    val showBottomBar = destination is FixoraDestination.MainShell

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = {
                        val easeOut = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                        val isTabSwitch = initialState is FixoraDestination.MainShell && targetState is FixoraDestination.MainShell
                        val anim = if (isTabSwitch) {
                            val fromIdx = tabDisplayOrder((initialState as FixoraDestination.MainShell).tab)
                            val toIdx = tabDisplayOrder((targetState as FixoraDestination.MainShell).tab)
                            val dir = if (toIdx >= fromIdx) 1 else -1
                            (slideInHorizontally(tween(220, easing = easeOut)) { (it * 0.14f * dir).toInt() } +
                                fadeIn(tween(180))) togetherWith
                                (slideOutHorizontally(tween(180, easing = easeOut)) { -(it * 0.10f * dir).toInt() } +
                                    fadeOut(tween(140)))
                        } else if (state.isNavigatingBack || targetState is FixoraDestination.MainShell) {
                            (slideInHorizontally(tween(250, easing = easeOut)) { -(it * 0.18f).toInt() } +
                                fadeIn(tween(200))) togetherWith
                                (slideOutHorizontally(tween(220, easing = easeOut)) { (it * 0.28f).toInt() } +
                                    fadeOut(tween(160)))
                        } else {
                            (slideInHorizontally(tween(260, easing = easeOut)) { (it * 0.24f).toInt() } +
                                fadeIn(tween(210))) togetherWith
                                (slideOutHorizontally(tween(220, easing = easeOut)) { -(it * 0.12f).toInt() } +
                                    fadeOut(tween(160)))
                        }
                        anim.using(SizeTransform(clip = true))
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
                                    onQuickAction = vm::openBookingForQuickAction,
                                    onOpenTechnicians = { vm.openTechnicians() },
                                    onOpenSupport = vm::openSupport,
                                    onOpenOffers = {
                                        if (state.isApprovedExpert) vm.navigateTo(FixoraDestination.Offers)
                                        else vm.selectTab(FixoraTab.OFFERS)
                                    },
                                    onOpenProfile = { vm.selectTab(FixoraTab.PROFILE) },
                                    onApplyOffer = { off ->
                                        vm.applyCoupon(off.code)
                                        vm.openBooking()
                                    },
                                    onOpenActiveTracking = vm::openLiveTracking,
                                    onOpenCustomProblem = { vm.navigateTo(FixoraDestination.CustomProblem) },
                                    onOpenAllCategories = { vm.navigateTo(FixoraDestination.AllCategories) }
                                )

                                FixoraTab.SERVICES -> ServicesScreen(
                                    state = state,
                                    onSearchChange = vm::setSearchQuery,
                                    onSelectCategory = vm::setServiceCategory,
                                    onOpenDiagnosis = { vm.openDiagnosis() },
                                    onBookService = { srvId -> vm.openBooking(serviceId = srvId) },
                                    onOpenCustomProblem = { vm.navigateTo(FixoraDestination.CustomProblem) }
                                )

                                FixoraTab.BOOKINGS -> BookingsScreen(
                                    state = state,
                                    onSelectFilter = vm::setBookingFilter,
                                    onTrackRepair = vm::openLiveTracking,
                                    onCancelBooking = vm::cancelBooking,
                                    onBookNew = { vm.openBooking() }
                                )

                                FixoraTab.OFFERS -> {
                                    if (state.isApprovedExpert) {
                                        ExpertPortalScreen(
                                            state = state,
                                            onOpenSupport = vm::openSupport,
                                            onTrackBooking = vm::openLiveTracking,
                                            onOpenOffers = { vm.navigateTo(FixoraDestination.Offers) },
                                            onUpdateLiveLocation = vm::updateExpertLiveLocation,
                                            onRequestArrivalApproval = vm::requestArrivalApproval
                                        )
                                    } else {
                                        OffersScreen(
                                            state = state,
                                            onApplyOffer = { off ->
                                                vm.applyCoupon(off.code)
                                                vm.openBooking()
                                            },
                                            onTogglePrime = vm::togglePrime
                                        )
                                    }
                                }

                                FixoraTab.EXPERT_PORTAL -> ExpertPortalScreen(
                                    state = state,
                                    onOpenSupport = vm::openSupport,
                                    onTrackBooking = vm::openLiveTracking,
                                    onOpenOffers = { vm.navigateTo(FixoraDestination.Offers) },
                                    onUpdateLiveLocation = vm::updateExpertLiveLocation,
                                    onRequestArrivalApproval = vm::requestArrivalApproval
                                )

                                FixoraTab.PROFILE -> ProfileScreen(
                                    state = state,
                                    onOpenSavedLaptop = vm::openModelDetail,
                                    onOpenSupport = vm::openSupport,
                                    onOpenBookings = { vm.selectTab(FixoraTab.BOOKINGS) },
                                    onOpenTechnicians = { vm.openTechnicians() },
                                    onSaveAddress = vm::saveUserAddress,
                                    onSaveProfileInfo = vm::updateProfileInfo,
                                    onOpenExpertApplication = { vm.navigateTo(FixoraDestination.ExpertApplication) },
                                    onOpenOffers = { vm.navigateTo(FixoraDestination.Offers) },
                                    onTogglePush = vm::togglePushNotifications,
                                    onToggleEta = vm::toggleLiveEtaAlerts,
                                    onToggleWarrantySync = vm::toggleAutoWarrantySync,
                                    onSignOut = {
                                        scope.launch { signOutUser(context) }
                                    }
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
                        onBookFix = { kind, note ->
                            vm.openBookingForServiceKind(kind = kind, note = note)
                        }
                    )

                    is FixoraDestination.Booking -> BookingFlowScreen(
                        state = state,
                        estimate = vm.computeEstimate(),
                        onBack = vm::navigateBack,
                        onSelectService = vm::updateDraftService,
                        onSelectModel = vm::updateDraftModel,
                        onCustomLaptopChange = vm::updateDraftCustomLaptopName,
                        onDescriptionChange = vm::updateDraftDescription,
                        onPhotosPicked = vm::addDraftPhotos,
                        onRemovePhoto = vm::removeDraftPhoto,
                        onSelectFulfillment = vm::updateDraftFulfillment,
                        onAddressChange = vm::updateDraftAddressText,
                        onCustomerNameChange = vm::updateDraftCustomerName,
                        onCustomerPhoneChange = vm::updateDraftCustomerPhone,
                        onAutofetchLocation = vm::autofetchCurrentLocation,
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
                        onCustomerNameChange = vm::updateDraftCustomerName,
                        onCustomerPhoneChange = vm::updateDraftCustomerPhone,
                        onAddressChange = vm::updateDraftAddressText,
                        onAutofetchLocation = vm::autofetchCurrentLocation,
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
                        onOpenSupport = vm::openSupport,
                        onApproveArrival = vm::approveExpertArrival,
                        onApproveEstimate = vm::approveEstimate,
                        onRejectEstimate = vm::rejectEstimate
                    )

                    FixoraDestination.Support -> SupportScreen(
                        state = state,
                        onBack = vm::navigateBack,
                        onOpenChat = { tab -> vm.openSupportChat(tab) },
                        onStartExpertCall = vm::startExpertCall,
                        onSubmitComplaint = vm::submitComplaint,
                        onShowMessage = vm::showMessage
                    )

                    is FixoraDestination.SupportChat -> SupportChatScreen(
                        state = state,
                        initialTab = dest.initialTab,
                        onBack = vm::navigateBack,
                        onSendAiMessage = vm::sendAiMessage,
                        onRetryAiMessage = vm::retryLastAiMessage,
                        onClearAiChat = vm::clearAiChat,
                        onSendAdminChat = vm::sendChatMessage
                    )

                    FixoraDestination.CustomProblem -> CustomProblemScreen(
                        state = state,
                        onBack = vm::navigateBack,
                        onSubmitCustomProblem = { problems, desc, uris, laptop ->
                            vm.submitCustomProblemBooking(problems, desc, uris, laptop)
                            vm.navigateBack()
                        }
                    )

                    FixoraDestination.ExpertApplication -> ExpertApplicationScreen(
                        state = state,
                        onBack = vm::navigateBack,
                        onSubmitExpertApp = { phone, spec, yrs, bio, area ->
                            vm.submitExpertApplication(phone, spec, yrs, bio, area)
                        }
                    )

                    FixoraDestination.AllCategories -> AllCategoriesScreen(
                        state = state,
                        onBack = vm::navigateBack,
                        onCategoryClick = { cat ->
                            val matched = state.activeServices.firstOrNull {
                                it.kind.name.equals(cat.targetKind, ignoreCase = true) ||
                                    it.category.equals(cat.name, ignoreCase = true)
                            }
                            if (matched != null) vm.openBooking(serviceId = matched.id)
                            else vm.openBooking()
                        },
                        onOpenCustomProblem = { vm.navigateTo(FixoraDestination.CustomProblem) }
                    )

                    FixoraDestination.Offers -> OffersScreen(
                        state = state,
                        onApplyOffer = { off ->
                            vm.applyCoupon(off.code)
                            vm.openBooking()
                        },
                        onTogglePrime = vm::togglePrime,
                        onBack = vm::navigateBack
                    )
                }
            }
            }

            // Rock-solid pinned glowing glass bottom dock with smooth slide-in/out when entering sub-screens
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(
                    spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
                ) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(180))
            ) {
                FloatingBottomNav(
                    selectedTab = state.currentTab,
                    onSelectTab = vm::selectTab,
                    isApprovedExpert = state.isApprovedExpert,
                    hasActiveBooking = state.hasActiveBooking,
                    offersCount = state.offers.size,
                    modifier = Modifier.fillMaxWidth()
                )
            }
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

        // Global incoming/active WebRTC expert audio call dialog
        val callSession = state.activeCall
        if (callSession != null) {
            val isCaller = callSession.callerUid == vm.uid
            WebRtcCallDialog(
                session = callSession,
                isCaller = isCaller,
                onSendOffer = { sdp -> vm.sendCallOffer(callSession.callId, sdp) },
                onSendAnswer = { sdp -> vm.sendCallAnswer(callSession.callId, sdp) },
                onSendIce = { cand -> vm.sendCallIce(callSession.callId, isCaller, cand) },
                onAcceptCall = { vm.acceptActiveCall(callSession.callId) },
                onEndCall = { vm.endActiveCall(callSession.callId) }
            )
        }
    }
}
