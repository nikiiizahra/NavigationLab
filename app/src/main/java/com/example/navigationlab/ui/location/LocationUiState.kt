package com.example.navigationlab.ui.location

import com.example.navigationlab.data.location.LocationAccess
import com.example.navigationlab.data.location.LocationData

data class LocationUiState(
    val access: LocationAccess = LocationAccess.NONE,
    val location: LocationData? = null,
    val isLoading: Boolean = false,
    val permissionDenied: Boolean = false,
    val errorMessage: String? = null
)
