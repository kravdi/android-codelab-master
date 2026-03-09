package com.sap.codelab.view.map

import android.content.Context
import android.view.View

internal interface MapProvider {
    fun createMapView(context: Context): View
    fun onResume()
    fun onPause()
    fun setOnLocationSelectedListener(listener: (Double, Double) -> Unit)
    fun setInitialCenter(latitude: Double, longitude: Double, zoomLevel: Double)
    fun showMarker(latitude: Double, longitude: Double)
    fun setReadOnly(readOnly: Boolean)
    fun enableMyLocation()
    fun zoomToMyLocation()
}
