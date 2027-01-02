package com.example.engineer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engineer.data.EngineerRepository
import com.example.engineer.model.EngineerTab
import com.example.engineer.model.EngineerUiState
import com.example.engineer.model.JobFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EngineerViewModel(
    private val repo: EngineerRepository,
    private val uid: String,
    private val email: String,
    private val displayName: String,
    private val photoUrl: String
) : ViewModel() {

    private val _state = MutableStateFlow(
        EngineerUiState(
            uid = uid,
            email = email,
            displayName = displayName.ifBlank { "ARU Engineer" },
            photoUrl = photoUrl,
            isLoadingProfile = true
        )
    )
    val state: StateFlow<EngineerUiState> = _state.asStateFlow()

    private var approvedJobs: List<Job> = emptyList()

    init {
        observeProfile()
        observeStorefront()
        observePriceCards()
        observeMyLocation()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            repo.observeMyProfile(uid).collect { profile ->
                val wasApproved = _state.value.isApproved
                val nowApproved = profile?.status.equals("APPROVED", ignoreCase = true)
                _state.update {
                    it.copy(
                        isLoadingProfile = false,
                        profile = profile
                    )
                }
                if (nowApproved && !wasApproved) {
                    startApprovedListeners()
                } else if (!nowApproved && wasApproved) {
                    stopApprovedListeners()
                }
            }
        }
    }

    private fun observeStorefront() {
        viewModelScope.launch {
            repo.observeStorefront().collect { sf ->
                _state.update { it.copy(storefront = sf) }
            }
        }
    }

    private fun observePriceCards() {
        viewModelScope.launch {
            repo.observePriceCards().collect { cards ->
                _state.update { it.copy(priceCards = cards) }
            }
        }
    }

    private fun observeMyLocation() {
        viewModelScope.launch {
            repo.observeMyLocation(uid).collect { loc ->
                _state.update { it.copy(liveLocation = loc) }
            }
        }
    }

    private fun startApprovedListeners() {
        stopApprovedListeners()
        val bookingsJob = viewModelScope.launch {
            repo.observeBookings().collect { list ->
                _state.update { it.copy(bookings = list) }
            }
        }
        val callsJob = viewModelScope.launch {
            repo.observeCalls(uid).collect { calls ->
                _state.update {
                    it.copy(
                        activeCalls = calls.filter { c -> c.status == "RINGING" || c.status == "ACCEPTED" },
                        recentCalls = calls
                    )
                }
            }
        }
        approvedJobs = listOf(bookingsJob, callsJob)
    }

    private fun stopApprovedListeners() {
        approvedJobs.forEach { it.cancel() }
        approvedJobs = emptyList()
    }

    fun selectTab(tab: EngineerTab) {
        _state.update { it.copy(currentTab = tab) }
    }

    fun selectJobFilter(filter: JobFilter) {
        _state.update { it.copy(jobFilter = filter) }
    }

    fun openBookingDetail(bookingId: String?) {
        _state.update { it.copy(selectedBookingId = bookingId) }
    }

    fun consumeSnackbar() {
        _state.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(msg: String) {
        _state.update { it.copy(snackbarMessage = msg) }
    }

    fun submitApplication(
        name: String,
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        areaName: String
    ) {
        if (phone.isBlank() || specialty.isBlank()) {
            showMessage("Phone aur specialty fill karna zaroori hai")
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = repo.submitApplication(
                displayName = name.ifBlank { displayName },
                email = email,
                phone = phone,
                specialty = specialty,
                experienceYears = experienceYears,
                bio = bio,
                areaName = areaName,
                lat = _state.value.liveLocation.lat,
                lng = _state.value.liveLocation.lng,
                photoUrl = photoUrl
            )
            _state.update { it.copy(isBusy = false) }
            res.onSuccess {
                showMessage("Application bhej di gayi! Admin approval ka wait karein.")
            }.onFailure { err ->
                showMessage("Submit failed: ${err.message}")
            }
        }
    }

    fun updateProfile(
        name: String,
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        areaName: String
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = repo.updateProfileDetails(
                displayName = name,
                phone = phone,
                specialty = specialty,
                experienceYears = experienceYears,
                bio = bio,
                areaName = areaName
            )
            _state.update { it.copy(isBusy = false) }
            res.onSuccess { showMessage("Profile update ho gaya") }
                .onFailure { err -> showMessage("Update failed: ${err.message}") }
        }
    }

    fun toggleBreakDate(dateKey: String, displayLabel: String) {
        val profile = _state.value.profile ?: return
        val current = profile.breakDates.toMutableSet()
        val isAdding = !current.contains(dateKey)
        if (isAdding) {
            if (current.size >= 45) {
                showMessage("Maximum 45 break days limit reached")
                return
            }
            current.add(dateKey)
        } else {
            current.remove(dateKey)
        }
        val updated = current.toList().sorted()
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = repo.updateBreakDates(updated)
            _state.update { it.copy(isBusy = false) }
            res.onSuccess {
                showMessage(
                    if (isAdding) "$displayLabel marked as Break Day"
                    else "$displayLabel marked Available"
                )
            }.onFailure { err ->
                showMessage("Calendar update failed: ${err.message}")
            }
        }
    }

    fun updateLiveLocation(
        lat: Double,
        lng: Double,
        areaName: String,
        isOnTrip: Boolean,
        activeBookingId: String
    ) {
        val currentName = _state.value.profile?.displayName?.ifBlank { displayName } ?: displayName
        viewModelScope.launch {
            repo.updateLiveLocation(
                displayName = currentName,
                areaName = areaName.ifBlank { _state.value.profile?.areaName.orEmpty() },
                lat = lat,
                lng = lng,
                isOnTrip = isOnTrip,
                activeBookingId = activeBookingId
            ).onFailure { err ->
                showMessage("Location sync failed: ${err.message}")
            }
        }
    }

    fun requestArrivalApproval(bookingId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = repo.requestArrivalApproval(bookingId)
            _state.update { it.copy(isBusy = false) }
            res.onSuccess {
                showMessage("Arrival request User ko bhej di gayi! Customer se 4-digit OTP lekar verify karein.")
            }.onFailure { err ->
                showMessage("Failed: ${err.message}")
            }
        }
    }

    fun verifyArrivalOtp(bookingId: String, enteredOtp: String, expectedOtp: String) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = repo.verifyArrivalOtp(bookingId, enteredOtp, expectedOtp)
            _state.update { it.copy(isBusy = false) }
            res.onSuccess {
                showMessage("OTP Verified! Proceed to Appliance Diagnosis.")
            }.onFailure { err ->
                showMessage(err.message ?: "OTP verification failed")
            }
        }
    }

    fun acceptJob(bookingId: String) {
        runWorkflowAction("Job accepted! Verify doorstep location to continue.") {
            repo.acceptJob(bookingId)
        }
    }

    fun verifyLocationWithin600m(
        bookingId: String,
        distanceMeters: Double,
        isReverify: Boolean,
        enforce600m: Boolean = true
    ) {
        val distMsg = if (enforce600m) "${distanceMeters.toInt()}m" else "Doorstep GPS"
        runWorkflowAction(
            if (isReverify) "Location re-verified ($distMsg). Tap Resume Job."
            else "Location verified ($distMsg)! Ask customer for 4-digit OTP."
        ) {
            repo.verifyLocation(bookingId, distanceMeters, isReverify, enforce600m)
        }
    }

    fun saveDiagnosis(bookingId: String, note: String) {
        runWorkflowAction("Diagnosis saved! Now generate customer estimate.") {
            repo.saveDiagnosis(bookingId, note)
        }
    }

    fun generateEstimate(
        bookingId: String,
        diagnosisNote: String,
        priceCardId: String,
        issueTitle: String,
        partsCost: Int,
        labourCost: Int,
        visitChargeAdjusted: Int,
        taxAmount: Int,
        commissionPercent: Int,
        estimateNote: String
    ) {
        runWorkflowAction("Estimate sent to customer for approval!") {
            repo.generateEstimate(
                bookingId = bookingId,
                diagnosisNote = diagnosisNote,
                priceCardId = priceCardId,
                issueTitle = issueTitle,
                partsCost = partsCost,
                labourCost = labourCost,
                visitChargeAdjusted = visitChargeAdjusted,
                taxAmount = taxAmount,
                commissionPercent = commissionPercent,
                estimateNote = estimateNote
            )
        }
    }

    fun startRepair(bookingId: String) {
        runWorkflowAction("Repair started! Check material availability as needed.") {
            repo.startRepair(bookingId)
        }
    }

    fun pauseForMaterial(bookingId: String, reason: String, expectedDays: Int) {
        runWorkflowAction("Job paused — customer & Admin notified.") {
            repo.pauseForMaterial(bookingId, reason, expectedDays)
        }
    }

    fun markMaterialAvailable(bookingId: String) {
        runWorkflowAction("Material marked available! Re-verify 600m location on revisit.") {
            repo.markMaterialAvailable(bookingId)
        }
    }

    fun resumeJob(bookingId: String) {
        runWorkflowAction("Job resumed! Complete the repair.") {
            repo.resumeJob(bookingId)
        }
    }

    fun markWorkCompleted(bookingId: String) {
        runWorkflowAction("Work completed! Upload repair & part proof photos.") {
            repo.markWorkCompleted(bookingId)
        }
    }

    fun uploadWorkProof(
        context: android.content.Context,
        bookingId: String,
        photoUris: List<android.net.Uri>,
        existingUrls: List<String>,
        proofNote: String
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val uploaded = existingUrls.toMutableList()
            for (uri in photoUris) {
                val up = com.example.engineer.data.EngineerImgBbUploader.uploadImage(context, uri)
                if (up.isFailure) {
                    _state.update { it.copy(isBusy = false) }
                    showMessage(up.exceptionOrNull()?.message ?: "Photo upload failed")
                    return@launch
                }
                uploaded.add(up.getOrThrow())
            }
            val res = repo.uploadWorkProof(bookingId, uploaded, proofNote)
            _state.update { it.copy(isBusy = false) }
            res.onSuccess {
                showMessage("Work proof uploaded! Generate final invoice now.")
            }.onFailure { err ->
                showMessage(err.message ?: "Could not save proof")
            }
        }
    }

    fun generateInvoice(
        bookingId: String,
        subtotal: Int,
        taxAmount: Int,
        total: Int,
        visitChargeAdjusted: Int,
        commissionPercent: Int
    ) {
        runWorkflowAction("Invoice generated & shared with customer!") {
            repo.generateInvoice(bookingId, subtotal, taxAmount, total, visitChargeAdjusted, commissionPercent)
        }
    }

    fun confirmPaymentReceived(bookingId: String, method: String) {
        runWorkflowAction("Payment received ($method) recorded!") {
            repo.confirmPaymentReceived(bookingId, method)
        }
    }

    fun closeJob(bookingId: String, paymentMethod: String) {
        runWorkflowAction("Job Closed successfully! Admin & Customer updated.") {
            repo.closeJob(bookingId, paymentMethod)
        }
    }

    private fun runWorkflowAction(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = block()
            _state.update { it.copy(isBusy = false) }
            res.onSuccess { showMessage(successMsg) }
                .onFailure { err -> showMessage(err.message ?: "Action failed") }
        }
    }

    fun sendOfferSdp(callId: String, sdp: String) {
        viewModelScope.launch { repo.sendOfferSdp(callId, sdp) }
    }

    fun sendAnswerSdp(callId: String, sdp: String) {
        viewModelScope.launch { repo.sendAnswerSdp(callId, sdp) }
    }

    fun appendIceCandidate(callId: String, isCaller: Boolean, candidateJson: String) {
        viewModelScope.launch { repo.appendIceCandidate(callId, isCaller, candidateJson) }
    }

    fun updateCallStatus(callId: String, status: String) {
        viewModelScope.launch {
            repo.updateCallStatus(callId, status)
                .onFailure { err -> showMessage("Call error: ${err.message}") }
        }
    }

    override fun onCleared() {
        stopApprovedListeners()
        super.onCleared()
    }
}
