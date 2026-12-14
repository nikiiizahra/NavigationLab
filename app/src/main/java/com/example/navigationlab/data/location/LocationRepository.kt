package com.example.navigationlab.data.location

interface LocationRepository {
    /** Mengambil lokasi satu kali. Mengembalikan null jika lokasi tidak tersedia. */
    suspend fun getCurrentLocation(): LocationData?
}
