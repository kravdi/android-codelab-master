package com.sap.codelab.repository

import com.sap.codelab.model.LocationData

internal interface LocationProvider {
    fun startTracking(onLocationUpdate: (LocationData) -> Unit)
    fun stopTracking()
}
