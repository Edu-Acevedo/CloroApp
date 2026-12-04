package cl.duoc.clorocontrol.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat

/** Obtiene una ubicación puntual del dispositivo usando proveedores Android nativos. */
object DeviceLocationProvider {
    @SuppressLint("MissingPermission")
    fun requestCurrentLocation(
        context: Context,
        onResult: (Result<Location>) -> Unit
    ) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            onResult(Result.failure(IllegalStateException("Se necesita permiso de ubicación para obtener las coordenadas.")))
            return
        }

        val locationManager = context.getSystemService(LocationManager::class.java)
        if (locationManager == null) {
            onResult(Result.failure(IllegalStateException("El servicio de ubicación no está disponible en este dispositivo.")))
            return
        }
        val enabledProviders = locationManager.getProviders(true)
        val provider = when {
            fineGranted && LocationManager.GPS_PROVIDER in enabledProviders -> LocationManager.GPS_PROVIDER
            LocationManager.NETWORK_PROVIDER in enabledProviders -> LocationManager.NETWORK_PROVIDER
            fineGranted && LocationManager.PASSIVE_PROVIDER in enabledProviders -> LocationManager.PASSIVE_PROVIDER
            else -> null
        }

        if (provider == null) {
            onResult(Result.failure(IllegalStateException("Activa la ubicación del dispositivo e inténtalo nuevamente.")))
            return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                locationManager.getCurrentLocation(
                    provider,
                    CancellationSignal(),
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (location == null) {
                        onResult(Result.failure(IllegalStateException("No se pudo obtener una ubicación. Comprueba la señal GPS e inténtalo otra vez.")))
                    } else {
                        onResult(Result.success(location))
                    }
                }
            } else {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationManager.removeUpdates(this)
                        onResult(Result.success(location))
                    }

                    @Deprecated("Deprecated by Android")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }
        } catch (securityError: SecurityException) {
            onResult(Result.failure(IllegalStateException("Android no autorizó el acceso a la ubicación.")))
        } catch (error: Exception) {
            onResult(Result.failure(IllegalStateException(error.message ?: "No se pudo obtener la ubicación.")))
        }
    }
}
