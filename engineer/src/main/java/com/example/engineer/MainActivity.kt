package com.example.engineer

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.engineer.auth.engineerAuthUserFlow
import com.example.engineer.auth.signOutEngineer
import com.example.engineer.data.EngineerRepository
import com.example.engineer.model.EngineerTab
import com.example.engineer.notifications.EngineerNotificationHelper
import com.example.engineer.ui.components.EngineerBottomBar
import com.example.engineer.ui.components.EngineerWebRtcCallDialog
import com.example.engineer.ui.components.StatusPill
import com.example.engineer.ui.screens.EngineerCalendarTab
import com.example.engineer.ui.screens.EngineerCallsTab
import com.example.engineer.ui.screens.EngineerGoogleAuthScreen
import com.example.engineer.ui.screens.EngineerHomeTab
import com.example.engineer.ui.screens.EngineerJobsTab
import com.example.engineer.ui.screens.EngineerOnboardingScreen
import com.example.engineer.ui.screens.EngineerProfileTab
import com.example.engineer.ui.theme.AruEngineerTheme
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.CanvasBg
import com.example.engineer.ui.theme.EmeraldPrimary
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.viewmodel.EngineerViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private val SmoothEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
        )
        setContent {
            AruEngineerTheme {
                val user by remember { engineerAuthUserFlow() }
                    .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

                val currentUser = user
                if (currentUser == null) {
                    EngineerGoogleAuthScreen()
                } else {
                    key(currentUser.uid) {
                        EngineerAuthenticatedShell(user = currentUser)
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun EngineerAuthenticatedShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember(user.uid) {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    val repo = remember(user.uid) { EngineerRepository(db, Firebase.auth) }
    val vm: EngineerViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                EngineerViewModel(
                    repo = repo,
                    uid = user.uid,
                    email = user.email.orEmpty(),
                    displayName = user.displayName.orEmpty(),
                    photoUrl = user.photoUrl?.toString().orEmpty()
                )
            }
        }
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.consumeSnackbar()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled gracefully by helper */ }

    LaunchedEffect(Unit) {
        EngineerNotificationHelper.ensureChannels(context)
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

    var bookingsSeeded by remember { mutableStateOf(false) }
    var prevBookingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var prevArrivalById by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var prevDecisionById by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(state.bookings) {
        val currentIds = state.bookings.map { it.bookingId }.toSet()
        val currentArrivals = state.bookings.associate { it.bookingId to it.arrivalStatus }
        val currentDecisions = state.bookings.associate { it.bookingId to it.estimateDecision }
        if (!bookingsSeeded) {
            if (state.bookings.isNotEmpty() || !state.isLoadingProfile) {
                bookingsSeeded = true
                prevBookingIds = currentIds
                prevArrivalById = currentArrivals
                prevDecisionById = currentDecisions
            }
        } else {
            state.bookings.forEach { b ->
                if (b.bookingId !in prevBookingIds && (b.status == "PENDING" || b.status == "ACTIVE")) {
                    EngineerNotificationHelper.show(
                        context = context,
                        id = 3000 + b.bookingId.hashCode().and(0x0FFF),
                        title = "New Repair Job",
                        message = "${b.serviceName} • ₹${b.price} (${b.addressArea.ifBlank { "Doorstep" }})"
                    )
                } else if (prevArrivalById[b.bookingId] != "VERIFIED" && b.arrivalStatus == "VERIFIED") {
                    EngineerNotificationHelper.show(
                        context = context,
                        id = 3500 + b.bookingId.hashCode().and(0x0FFF),
                        title = "OTP Verified",
                        message = "${b.bookingId} customer verified your arrival. Proceed to Diagnosis."
                    )
                } else if (prevDecisionById[b.bookingId] != "APPROVED" && b.estimateDecision == "APPROVED") {
                    EngineerNotificationHelper.show(
                        context = context,
                        id = 3600 + b.bookingId.hashCode().and(0x0FFF),
                        title = "Estimate Approved ✓",
                        message = "${b.laptopName} estimate ₹${b.estimateTotal} approved! Start repair now."
                    )
                } else if (prevDecisionById[b.bookingId] != "REJECTED" && b.estimateDecision == "REJECTED") {
                    EngineerNotificationHelper.show(
                        context = context,
                        id = 3700 + b.bookingId.hashCode().and(0x0FFF),
                        title = "Estimate Rejected",
                        message = "${b.laptopName} declined (${b.rejectionReason}). Job closed as rejected."
                    )
                }
            }
            prevBookingIds = currentIds
            prevArrivalById = currentArrivals
            prevDecisionById = currentDecisions
        }
    }

    var lastProfileStatus by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.profile?.status) {
        val st = state.profile?.status ?: return@LaunchedEffect
        if (lastProfileStatus != null && lastProfileStatus != "APPROVED" && st == "APPROVED") {
            EngineerNotificationHelper.show(
                context = context,
                id = 3901,
                title = "Account Approved",
                message = "You are verified and can now accept live repair jobs."
            )
        }
        lastProfileStatus = st
    }

    var callsSeeded by remember { mutableStateOf(false) }
    var prevRingingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(state.activeCalls) {
        val incomingRinging = state.activeCalls.filter {
            it.status == "RINGING" && it.callerUid != state.uid
        }
        val currentRingingIds = incomingRinging.map { it.callId }.toSet()
        if (!callsSeeded) {
            callsSeeded = true
            prevRingingIds = currentRingingIds
        } else {
            incomingRinging.filter { it.callId !in prevRingingIds }.forEach { call ->
                EngineerNotificationHelper.show(
                    context = context,
                    id = 4000 + call.callId.hashCode().and(0x0FFF),
                    title = "Incoming Call",
                    message = "${call.callerName.ifBlank { "ARU Customer" }} is calling..."
                )
            }
            prevRingingIds = currentRingingIds
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var lastCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var isGpsProviderEnabled by remember {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        mutableStateOf(
            lm != null && (
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ||
                    runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
                )
        )
    }
    val isGpsAlwaysOn = state.isApproved && hasLocationPermission

    val activeBookingId = state.bookings.firstOrNull {
        it.status == "PENDING" || it.status == "ACTIVE"
    }?.bookingId.orEmpty()

    val refreshProviderState: () -> Unit = {
        hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        isGpsProviderEnabled = lm != null && (
            runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ||
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
            )
    }

    val fetchGpsSnapshot: () -> Unit = {
        refreshProviderState()
        val locManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locManager != null && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            runCatching {
                val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                var best: Location? = null
                for (p in providers) {
                    val l = runCatching { locManager.getLastKnownLocation(p) }.getOrNull() ?: continue
                    if (best == null || l.accuracy < best.accuracy) best = l
                }
                if (best != null) {
                    lastCoords = best.latitude to best.longitude
                    vm.updateLiveLocation(
                        lat = best.latitude,
                        lng = best.longitude,
                        areaName = state.profile?.areaName.orEmpty(),
                        isOnTrip = isGpsAlwaysOn,
                        activeBookingId = activeBookingId
                    )
                }
                val activeProvider = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                    .firstOrNull { runCatching { locManager.isProviderEnabled(it) }.getOrDefault(false) }
                if (activeProvider != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        locManager.getCurrentLocation(activeProvider, null, context.mainExecutor) { loc ->
                            if (loc != null) {
                                lastCoords = loc.latitude to loc.longitude
                                vm.updateLiveLocation(
                                    lat = loc.latitude,
                                    lng = loc.longitude,
                                    areaName = state.profile?.areaName.orEmpty(),
                                    isOnTrip = isGpsAlwaysOn,
                                    activeBookingId = activeBookingId
                                )
                            }
                        }
                    } else {
                        val oneShot = object : LocationListener {
                            override fun onLocationChanged(location: Location) {
                                runCatching { locManager.removeUpdates(this) }
                                lastCoords = location.latitude to location.longitude
                                vm.updateLiveLocation(
                                    lat = location.latitude,
                                    lng = location.longitude,
                                    areaName = state.profile?.areaName.orEmpty(),
                                    isOnTrip = isGpsAlwaysOn,
                                    activeBookingId = activeBookingId
                                )
                            }
                        }
                        locManager.requestLocationUpdates(activeProvider, 0L, 0f, oneShot, Looper.getMainLooper())
                    }
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
        refreshProviderState()
        if (granted) {
            fetchGpsSnapshot()
        }
    }

    // Auto-request GPS permission immediately on app open once Partner is approved
    LaunchedEffect(state.isApproved) {
        if (state.isApproved) {
            refreshProviderState()
            if (!hasLocationPermission) {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                fetchGpsSnapshot()
            }
        }
    }

    DisposableEffect(lifecycleOwner, state.isApproved) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && state.isApproved) {
                refreshProviderState()
                if (hasLocationPermission) {
                    fetchGpsSnapshot()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(isGpsAlwaysOn, isGpsProviderEnabled, state.isApproved) {
        val locManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                lastCoords = location.latitude to location.longitude
                vm.updateLiveLocation(
                    lat = location.latitude,
                    lng = location.longitude,
                    areaName = state.profile?.areaName.orEmpty(),
                    isOnTrip = true,
                    activeBookingId = activeBookingId
                )
            }
        }
        if (isGpsAlwaysOn && locManager != null) {
            runCatching {
                val seed = locManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (seed != null) {
                    lastCoords = seed.latitude to seed.longitude
                    vm.updateLiveLocation(
                        lat = seed.latitude,
                        lng = seed.longitude,
                        areaName = state.profile?.areaName.orEmpty(),
                        isOnTrip = true,
                        activeBookingId = activeBookingId
                    )
                }
                if (locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 6_000L, 10f, listener)
                }
                if (locManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 8_000L, 15f, listener)
                }
            }
        }
        onDispose {
            if (locManager != null) {
                runCatching { locManager.removeUpdates(listener) }
            }
        }
    }

    val openLocationSettings: () -> Unit = {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        }
    }

    val doSignOut: () -> Unit = {
        scope.launch {
            signOutEngineer(context)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(CanvasBg)) {
        when {
            state.isLoadingProfile -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }
            !state.isApproved -> {
                EngineerOnboardingScreen(
                    state = state,
                    onSubmit = vm::submitApplication,
                    onSignOut = doSignOut
                )
            }
            else -> {
                val activeJobsCount = state.bookings.count { it.status == "PENDING" || it.status == "ACTIVE" }
                val ringingCount = state.activeCalls.count { it.status == "RINGING" }

                Scaffold(
                    containerColor = CanvasBg,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Surface(
                            color = PureWhite,
                            shadowElevation = 0.dp,
                            border = BorderStroke(1.dp, BorderSoft)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_aur_logo),
                                        contentDescription = "ARU Partner",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                    )
                                    Column {
                                        Text(
                                            text = "ARU Partner",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = InkDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = when {
                                                hasLocationPermission && isGpsProviderEnabled -> "Live GPS • Always On"
                                                !hasLocationPermission -> "GPS Permission Required"
                                                else -> "Turn On Phone GPS"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary)
                                        )
                                    }
                                }
                                StatusPill(
                                    label = if (hasLocationPermission && isGpsProviderEnabled) "GPS LIVE" else "ALLOW GPS",
                                    color = EmeraldPrimary
                                )
                            }
                        }
                    },
                    bottomBar = {
                        EngineerBottomBar(
                            currentTab = state.currentTab,
                            activeJobsCount = activeJobsCount,
                            ringingCallsCount = ringingCount,
                            onSelect = vm::selectTab
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = state.currentTab,
                            transitionSpec = {
                                val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                (slideInHorizontally(tween(240, easing = SmoothEase)) { it / 6 * dir } +
                                    fadeIn(tween(200, easing = SmoothEase))) togetherWith
                                    (slideOutHorizontally(tween(200, easing = SmoothEase)) { -it / 8 * dir } +
                                        fadeOut(tween(150, easing = SmoothEase))) using
                                    SizeTransform(clip = true)
                            },
                            label = "engineer_tab_transition"
                        ) { tab ->
                            when (tab) {
                                EngineerTab.HOME -> EngineerHomeTab(
                                    state = state,
                                    isGpsActive = isGpsAlwaysOn,
                                    hasLocationPermission = hasLocationPermission,
                                    isGpsProviderEnabled = isGpsProviderEnabled,
                                    lastCoords = lastCoords,
                                    onRequestPermission = {
                                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                    },
                                    onOpenLocationSettings = openLocationSettings,
                                    onSyncLocationNow = {
                                        if (!hasLocationPermission) {
                                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                        } else if (!isGpsProviderEnabled) {
                                            openLocationSettings()
                                        } else {
                                            fetchGpsSnapshot()
                                            val c = lastCoords ?: ((state.profile?.lat ?: 26.9124) to (state.profile?.lng ?: 75.7873))
                                            vm.updateLiveLocation(c.first, c.second, state.profile?.areaName.orEmpty(), true, activeBookingId)
                                        }
                                    },
                                    onOpenJobs = { vm.selectTab(EngineerTab.JOBS) },
                                    onOpenCalls = { vm.selectTab(EngineerTab.CALLS) },
                                    onOpenBooking = { id ->
                                        vm.openBookingDetail(id)
                                        vm.selectTab(EngineerTab.JOBS)
                                    },
                                    onAcceptAndStartJob = { id ->
                                        vm.acceptJob(id)
                                        vm.openBookingDetail(id)
                                        vm.selectTab(EngineerTab.JOBS)
                                    }
                                )
                                EngineerTab.JOBS -> EngineerJobsTab(
                                    state = state,
                                    currentCoords = lastCoords,
                                    hasLocationPermission = hasLocationPermission,
                                    onRequestGpsFix = {
                                        if (!hasLocationPermission) {
                                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                        } else if (!isGpsProviderEnabled) {
                                            openLocationSettings()
                                        } else {
                                            fetchGpsSnapshot()
                                        }
                                    },
                                    onSelectFilter = vm::selectJobFilter,
                                    onOpenBooking = vm::openBookingDetail,
                                    onRequestArrival = vm::requestArrivalApproval,
                                    onVerifyOtp = vm::verifyArrivalOtp,
                                    onAcceptJob = vm::acceptJob,
                                    onVerifyLocation = vm::verifyLocationWithin600m,
                                    onSaveDiagnosis = vm::saveDiagnosis,
                                    onGenerateEstimate = vm::generateEstimate,
                                    onStartRepair = vm::startRepair,
                                    onPauseForMaterial = vm::pauseForMaterial,
                                    onMarkMaterialAvailable = vm::markMaterialAvailable,
                                    onResumeJob = vm::resumeJob,
                                    onMarkWorkCompleted = vm::markWorkCompleted,
                                    onUploadWorkProof = { id, uris, existing, note ->
                                        vm.uploadWorkProof(context, id, uris, existing, note)
                                    },
                                    onGenerateInvoice = vm::generateInvoice,
                                    onConfirmPayment = vm::confirmPaymentReceived,
                                    onCloseJob = vm::closeJob
                                )
                                EngineerTab.CALENDAR -> EngineerCalendarTab(
                                    state = state,
                                    onToggleBreakDate = vm::toggleBreakDate
                                )
                                EngineerTab.CALLS -> EngineerCallsTab(
                                    state = state,
                                    onAcceptCall = { id -> vm.updateCallStatus(id, "ACCEPTED") },
                                    onDeclineOrEndCall = { id, status -> vm.updateCallStatus(id, status) }
                                )
                                EngineerTab.PROFILE -> EngineerProfileTab(
                                    state = state,
                                    onSaveProfile = vm::updateProfile,
                                    onSignOut = doSignOut
                                )
                            }
                        }
                    }
                }
            }
        }

        val activeCall = state.activeCall
        if (state.isApproved && activeCall != null) {
            val isCaller = activeCall.callerUid == state.uid
            EngineerWebRtcCallDialog(
                session = activeCall,
                isCaller = isCaller,
                onSendOffer = { sdp -> vm.sendOfferSdp(activeCall.callId, sdp) },
                onSendAnswer = { sdp -> vm.sendAnswerSdp(activeCall.callId, sdp) },
                onSendIce = { cand -> vm.appendIceCandidate(activeCall.callId, isCaller, cand) },
                onAcceptCall = { vm.updateCallStatus(activeCall.callId, "ACCEPTED") },
                onEndCall = {
                    vm.updateCallStatus(
                        activeCall.callId,
                        if (!isCaller && activeCall.status == "RINGING") "DECLINED" else "ENDED"
                    )
                }
            )
        }
    }
}
