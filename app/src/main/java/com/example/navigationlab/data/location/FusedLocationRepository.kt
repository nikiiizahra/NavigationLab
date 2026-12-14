package com.example.navigationlab.data.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.tasks.await

class FusedLocationRepository(
    private val context: Context
) : LocationRepository {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    // Izin diperiksa lewat currentLocationAccess() sebelum API lokasi dipanggil.
    @SuppressLint("MissingPermission")
    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun getCurrentLocation(): LocationData? {
        val priority = when (context.currentLocationAccess()) {
            LocationAccess.PRECISE -> Priority.PRIORITY_HIGH_ACCURACY
            LocationAccess.APPROXIMATE -> Priority.PRIORITY_BALANCED_POWER_ACCURACY
            LocationAccess.NONE -> throw SecurityException("Izin lokasi belum diberikan")
        }

        val cancellation = CancellationTokenSource()
        val location = client
            .getCurrentLocation(priority, cancellation.token)
            .await(cancellation)
            ?: return null

        return LocationData(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
            updatedAtMillis = System.currentTimeMillis()
        )
    }
}
