package com.example.navigationlab.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

fun Context.currentLocationAccess(): LocationAccess {
    fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) ==
                PackageManager.PERMISSION_GRANTED

    return when {
        isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ->
            LocationAccess.PRECISE
        isGranted(Manifest.permission.ACCESS_COARSE_LOCATION) ->
            LocationAccess.APPROXIMATE
        else -> LocationAccess.NONE
    }
}
