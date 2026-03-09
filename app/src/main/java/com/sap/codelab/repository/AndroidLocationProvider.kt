package com.sap.codelab.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationListener
import android.location.LocationManager
import com.sap.codelab.model.LocationData

internal class AndroidLocationProvider(context: Context) : LocationProvider {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private var locationListener: LocationListener? = null

    @SuppressLint("MissingPermission")
    override fun startTracking(onLocationUpdate: (LocationData) -> Unit) {
        locationListener =
            LocationListener { location -> onLocationUpdate(LocationData(location.latitude, location.longitude)) }
        val listener = locationListener ?: return

        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000L,
                    5f,
                    listener
                )
            }
        } catch (_: SecurityException) {
        }

        try {
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    10_000L,
                    50f,
                    listener
                )
            }
        } catch (_: SecurityException) {
        }
    }

    override fun stopTracking() {
        locationListener?.let { locationManager.removeUpdates(it) }
        locationListener = null
    }
}
