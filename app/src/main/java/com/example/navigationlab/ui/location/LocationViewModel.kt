package com.example.navigationlab.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.navigationlab.data.location.LocationAccess
import com.example.navigationlab.data.location.LocationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class LocationViewModel(
    private val repository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private var locationJob: Job? = null

    /** Dipanggil saat layar kembali aktif untuk menyesuaikan status izin. */
    fun onAccessChanged(access: LocationAccess) {
        if (access == _uiState.value.access) return

        // Level izin berubah: hasil dan proses lama tidak berlaku lagi.
        locationJob?.cancel()
        _uiState.update {
            it.copy(
                access = access,
                location = null,
                isLoading = false,
                permissionDenied = access == LocationAccess.NONE,
                errorMessage = null
            )
        }
    }

    /** Dipanggil setelah pengguna menjawab dialog izin. */
    fun onPermissionResult(access: LocationAccess) {
        onAccessChanged(access)
        if (access == LocationAccess.NONE) {
            _uiState.update { it.copy(permissionDenied = true) }
        } else {
            refreshLocation()
        }
    }

    fun refreshLocation() {
        if (_uiState.value.access == LocationAccess.NONE) return
        if (locationJob?.isActive == true) return // cegah permintaan ganda

        locationJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = withTimeoutOrNull(TIMEOUT_MILLIS) {
                    repository.getCurrentLocation()
                }
                _uiState.update {
                    if (result != null) {
                        it.copy(location = result, isLoading = false)
                    } else {
                        it.copy(isLoading = false, errorMessage = UNAVAILABLE_MESSAGE)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: SecurityException) {
                _uiState.update {
                    it.copy(
                        access = LocationAccess.NONE,
                        location = null,
                        isLoading = false,
                        permissionDenied = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal mengambil lokasi. Silakan coba lagi."
                    )
                }
            }
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 15_000L
        private const val UNAVAILABLE_MESSAGE =
            "Lokasi belum tersedia. Pastikan location aktif, lalu coba lagi."

        fun factory(repository: LocationRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LocationViewModel(repository) as T
                }
            }
    }
}
