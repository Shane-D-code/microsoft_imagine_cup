package com.example.myapplication.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.app.ActivityCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.UserRepository
import com.example.myapplication.model.IncidentReport
import com.example.myapplication.model.IncidentType
import com.example.myapplication.model.SeverityLevel
import com.example.myapplication.network.ApiService
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReportIncidentViewModel(
    application: Application,
    private val apiService: ApiService,
    private val userRepository: UserRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ReportIncidentUiState())
    val uiState: StateFlow<ReportIncidentUiState> = _uiState.asStateFlow()

    private val _reportState = MutableStateFlow<ReportState>(ReportState.Idle)
    val reportState: StateFlow<ReportState> = _reportState.asStateFlow()

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    init {
        getCurrentLocation()
    }

    fun updateIncidentType(type: IncidentType) {
        _uiState.value = _uiState.value.copy(selectedType = type)
        validateForm()
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(
            description = description,
            descriptionError = if (description.isBlank()) "Description is required" else null
        )
        validateForm()
    }

    fun updateSeverity(severity: SeverityLevel) {
        _uiState.value = _uiState.value.copy(selectedSeverity = severity)
        validateForm()
    }

    fun updateAnonymous(isAnonymous: Boolean) {
        _uiState.value = _uiState.value.copy(isAnonymous = isAnonymous)
    }

    fun updateMediaUri(uri: String?) {
        _uiState.value = _uiState.value.copy(mediaUri = uri)
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                getApplication(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                getApplication(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            _uiState.value = _uiState.value.copy(
                locationError = "Location permission not granted"
            )
            return
        }

        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            numUpdates = 1
        }

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val location = locationResult.lastLocation
                if (location != null) {
                    _uiState.value = _uiState.value.copy(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        locationError = null
                    )
                    validateForm()
                } else {
                    _uiState.value = _uiState.value.copy(
                        locationError = "Unable to get current location"
                    )
                }
                fusedLocationClient.removeLocationUpdates(this)
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    fun refreshLocation() {
        _uiState.value = _uiState.value.copy(locationError = null)
        getCurrentLocation()
    }

    fun updateLocation(latitude: Double, longitude: Double) {
        _uiState.value = _uiState.value.copy(
            latitude = latitude,
            longitude = longitude,
            locationError = null
        )
        validateForm()
    }

    private fun validateForm() {
        val currentState = _uiState.value
        val isValid = currentState.description.isNotBlank() &&
                currentState.latitude != 0.0 &&
                currentState.longitude != 0.0 &&
                currentState.locationError == null

        _uiState.value = currentState.copy(isFormValid = isValid)
    }

    fun submitIncident() {
        val currentState = _uiState.value
        if (!currentState.isFormValid) return

        _reportState.value = ReportState.Loading

        viewModelScope.launch {
            try {
                val deviceId = userRepository.getUserId()
                val incident = IncidentReport(
                    type = currentState.selectedType.name,
                    description = currentState.description,
                    latitude = currentState.latitude,
                    longitude = currentState.longitude,
                    severity = currentState.selectedSeverity.name,
                    mediaUri = currentState.mediaUri,
                    isAnonymous = currentState.isAnonymous,
                    deviceId = deviceId
                )

                val response = apiService.reportIncidentEnhanced(incident)
                if (response.isSuccessful && response.body()?.success == true) {
                    _reportState.value = ReportState.Success(
                        response.body()?.incidentId ?: incident.id
                    )
                    resetForm()
                } else {
                    _reportState.value = ReportState.Error(
                        response.body()?.message ?: "Failed to report incident"
                    )
                }
            } catch (e: Exception) {
                _reportState.value = ReportState.Error(
                    e.message ?: "Network error occurred"
                )
            }
        }
    }

    fun resetReportState() {
        _reportState.value = ReportState.Idle
    }

    private fun resetForm() {
        _uiState.value = ReportIncidentUiState()
        getCurrentLocation()
    }
}

data class ReportIncidentUiState(
    val selectedType: IncidentType = IncidentType.OTHER,
    val description: String = "",
    val descriptionError: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationError: String? = null,
    val selectedSeverity: SeverityLevel = SeverityLevel.MEDIUM,
    val mediaUri: String? = null,
    val isAnonymous: Boolean = true,
    val isFormValid: Boolean = false
)

sealed class ReportState {
    object Idle : ReportState()
    object Loading : ReportState()
    data class Success(val incidentId: String) : ReportState()
    data class Error(val message: String) : ReportState()
}