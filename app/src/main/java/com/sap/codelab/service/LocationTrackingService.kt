package com.sap.codelab.service

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.sap.codelab.model.LocationData
import com.sap.codelab.repository.IMemoRepository
import com.sap.codelab.repository.LocationProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.android.ext.android.inject

internal class LocationTrackingService : LifecycleService() {

    private val repository: IMemoRepository by inject()
    private val locationProvider: LocationProvider by inject()
    private val notifyMutex = Mutex()
    private var permissionDenied = false

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                NotificationHelper.buildServiceNotification(this),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(
                NOTIFICATION_ID,
                NotificationHelper.buildServiceNotification(this)
            )
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionDenied = true
            stopSelf()
            return
        }
        locationProvider.startTracking { location ->
            lifecycleScope.launch { notifyNearbyMemos(location) }
        }
    }

    private suspend fun notifyNearbyMemos(location: LocationData) = notifyMutex.withLock {
        val memos = repository.getMemosInRadius(location.latitude, location.longitude, PROXIMITY_RADIUS)
        for (memo in memos) {
            NotificationHelper.showMemoNotification(this, memo)
            repository.markMemosNotified(memo.id)
        }
    }

    override fun onDestroy() {
        locationProvider.stopTracking()
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return if (permissionDenied) START_NOT_STICKY else START_STICKY
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val PROXIMITY_RADIUS = 200.0
    }
}
