package com.muslimhub.app.alarm

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.muslimhub.app.data.model.CalcMethodOption
import com.muslimhub.app.data.repository.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val cityEn: String,
    val cityAr: String,
    val countryEn: String,
    val countryAr: String,
    val recommendedMethod: CalcMethodOption
)

class LocationServicesDisabledException : IllegalStateException("Location services are turned off")

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationServicesEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return LocationManagerCompat.isLocationEnabled(lm)
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): Result<ResolvedLocation> = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) {
            return@withContext Result.failure(SecurityException("Location permission not granted"))
        }
        if (!isLocationServicesEnabled(context)) {
            return@withContext Result.failure(LocationServicesDisabledException())
        }

        val fusedClient = runCatching {
            LocationServices.getFusedLocationProviderClient(context)
        }.getOrNull()

        val location = (fusedClient?.let { getCurrentFusedLocation(it) })
            ?: (fusedClient?.let { getLastFusedLocation(it) })
            ?: getCurrentFrameworkLocation(context)
            ?: getLastKnownFrameworkLocation(context)
            ?: return@withContext Result.failure(IllegalStateException("Unable to acquire device location"))

        val lat = location.latitude
        val lon = location.longitude
        val (cityEn, countryEn) = reverseGeocode(context, lat, lon, Locale.ENGLISH)
        val (cityAr, countryAr) = reverseGeocode(context, lat, lon, Locale("ar"))

        val finalCityEn = cityEn.ifBlank { "%.2f, %.2f".format(Locale.US, lat, lon) }
        val finalCityAr = cityAr.ifBlank { finalCityEn }

        Result.success(
            ResolvedLocation(
                latitude = lat,
                longitude = lon,
                cityEn = finalCityEn,
                cityAr = finalCityAr,
                countryEn = countryEn,
                countryAr = countryAr.ifBlank { countryEn },
                recommendedMethod = PrayerTimeCalculator.recommendMethodForCoordinates(lat, lon)
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentFusedLocation(
        client: com.google.android.gms.location.FusedLocationProviderClient
    ): Location? = withTimeoutOrNull(8_000L) {
        runCatching {
            suspendCancellableCoroutine<Location?> { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    .addOnCanceledListener { if (cont.isActive) cont.resume(null) }
            }
        }.getOrNull()
    }

    @SuppressLint("MissingPermission")
    private suspend fun getLastFusedLocation(
        client: com.google.android.gms.location.FusedLocationProviderClient
    ): Location? = withTimeoutOrNull(3_000L) {
        runCatching {
            suspendCancellableCoroutine<Location?> { cont ->
                client.lastLocation
                    .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }.getOrNull()
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentFrameworkLocation(context: Context): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val provider = when {
            lm.isProviderEnabled(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> return null
        }
        return withTimeoutOrNull(6_000L) {
            runCatching {
                suspendCancellableCoroutine<Location?> { cont ->
                    val signal = android.os.CancellationSignal()
                    cont.invokeOnCancellation { signal.cancel() }
                    lm.getCurrentLocation(provider, signal, Dispatchers.IO.asExecutor()) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                }
            }.getOrNull()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownFrameworkLocation(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        return providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(
        context: Context,
        lat: Double,
        lon: Double,
        locale: Locale
    ): Pair<String, String> {
        if (!Geocoder.isPresent()) return "" to ""
        val geocoder = Geocoder(context, locale)
        return withTimeoutOrNull(4_000L) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(
                            lat,
                            lon,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    val addr = addresses.firstOrNull()
                                    val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea ?: ""
                                    val country = addr?.countryName ?: ""
                                    if (cont.isActive) cont.resume(city to country)
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume("" to "")
                                }
                            }
                        )
                    }
                } else {
                    val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                    val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea ?: ""
                    val country = addr?.countryName ?: ""
                    city to country
                }
            }.getOrDefault("" to "")
        } ?: ("" to "")
    }
}
