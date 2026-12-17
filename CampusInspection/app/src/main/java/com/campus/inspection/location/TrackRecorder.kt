package com.campus.inspection.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.campus.inspection.data.TrackPoint

class TrackRecorder(private val context: Context) {

    private val manager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private var listener: LocationListener? = null

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    fun isLocationEnabled(): Boolean =
        runCatching {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)

    fun start(onPoint: (TrackPoint) -> Unit): Boolean {
        if (!hasPermission()) return false
        stop()
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER
            else -> return false
        }
        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onPoint(location.toTrackPoint())
            }

            override fun onProviderEnabled(provider: String) = Unit

            override fun onProviderDisabled(provider: String) = Unit
        }
        listener = locationListener
        return runCatching {
            manager.requestLocationUpdates(
                provider,
                1000L,
                1f,
                locationListener,
                Looper.getMainLooper()
            )
            true
        }.getOrDefault(false)
    }

    fun stop() {
        listener?.let { manager.removeUpdates(it) }
        listener = null
    }

    private fun Location.toTrackPoint() = TrackPoint(
        latitude = latitude,
        longitude = longitude,
        timestamp = time,
        accuracy = accuracy
    )
}
