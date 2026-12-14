package com.example.navigationlab.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.navigationlab.data.model.AccessType

class LocationRepository(
    private val context: Context
) {
    fun hasFinePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasCoarsePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasAnyLocationPermission(): Boolean {
        return hasFinePermission() || hasCoarsePermission()
    }

    fun currentAccessType(): AccessType {
        return when {
            hasFinePermission() -> AccessType.PRECISE
            hasCoarsePermission() -> AccessType.APPROXIMATE
            else -> AccessType.NONE
        }
    }
}
