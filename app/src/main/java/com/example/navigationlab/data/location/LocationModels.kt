package com.example.navigationlab.data.location

/** Tingkat izin lokasi yang sedang dimiliki aplikasi. */
enum class LocationAccess {
    NONE,
    APPROXIMATE,
    PRECISE
}

val LocationAccess.label: String
    get() = when (this) {
        LocationAccess.PRECISE -> "Precise"
        LocationAccess.APPROXIMATE -> "Approximate"
        LocationAccess.NONE -> "None"
    }

/** Data lokasi yang dibutuhkan UI, tidak bergantung pada class Android. */
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val updatedAtMillis: Long
)
