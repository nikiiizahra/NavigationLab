package com.example.navigationlab.ui.screen

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.navigationlab.data.location.LocationAccess
import com.example.navigationlab.data.location.LocationData
import com.example.navigationlab.data.location.currentLocationAccess
import com.example.navigationlab.ui.location.LocationUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val locationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

@Composable
fun LocationScreen(
    uiState: LocationUiState,
    onAccessChanged: (LocationAccess) -> Unit,
    onPermissionResult: (LocationAccess) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onPermissionResult(context.currentLocationAccess())
    }

    // Izin bisa diubah dari Settings, jadi diperiksa ulang setiap layar aktif.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onAccessChanged(context.currentLocationAccess())
    }

    ScreenScaffold(title = "Lokasi Saya", onBack = onBack) {
        IconAvatar(
            icon = Icons.Default.LocationOn,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        AccessLabel(uiState.access)

        if (uiState.permissionDenied) {
            PermissionDeniedCard(
                onRequestAgain = { permissionLauncher.launch(locationPermissions) },
                onOpenSettings = { context.openAppSettings() }
            )
        }

        uiState.errorMessage?.let { message ->
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }

        val location = uiState.location
        if (location != null) {
            LocationCard(location)
        } else {
            Text("Lokasi belum diambil.")
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        Button(
            onClick = {
                val access = context.currentLocationAccess()
                if (access == LocationAccess.NONE) {
                    permissionLauncher.launch(locationPermissions)
                } else {
                    onAccessChanged(access)
                    onRefresh()
                }
            },
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Perbarui Lokasi")
        }
    }
}

@Composable
private fun AccessLabel(access: LocationAccess) {
    val label = when (access) {
        LocationAccess.PRECISE -> "Precise"
        LocationAccess.APPROXIMATE -> "Approximate"
        LocationAccess.NONE -> "Belum diizinkan"
    }
    Text(
        text = "Jenis akses: $label",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun PermissionDeniedCard(
    onRequestAgain: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Izin lokasi ditolak. Aplikasi tidak dapat menampilkan lokasi tanpa izin tersebut. Jika dialog tidak muncul lagi, aktifkan izin melalui pengaturan.",
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Button(onClick = onRequestAgain, modifier = Modifier.fillMaxWidth()) {
                Text("Minta Izin Lagi")
            }
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text("Buka Pengaturan")
            }
        }
    }
}

@Composable
private fun LocationCard(location: LocationData) {
    val updatedAt = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
        .format(Date(location.updatedAtMillis))
    val accuracy = location.accuracyMeters?.let {
        String.format(Locale.getDefault(), "%.1f meter", it)
    } ?: "Tidak tersedia"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            InfoRow("Latitude", location.latitude.toString())
            HorizontalDivider()
            InfoRow("Longitude", location.longitude.toString())
            HorizontalDivider()
            InfoRow("Accuracy", accuracy)
            HorizontalDivider()
            InfoRow("Terakhir diperbarui", updatedAt)
        }
    }
}

private fun Context.openAppSettings() {
    startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
    )
}
