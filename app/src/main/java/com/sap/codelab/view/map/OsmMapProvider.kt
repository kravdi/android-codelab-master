package com.sap.codelab.view.map

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.sap.codelab.R
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

internal class OsmMapProvider : MapProvider {

    private lateinit var mapView: MapView
    private var locationListener: ((Double, Double) -> Unit)? = null
    private var marker: Marker? = null
    private var eventsOverlay: MapEventsOverlay? = null
    private var myLocationOverlay: MyLocationNewOverlay? = null

    override fun createMapView(context: Context): View {
        Configuration.getInstance().userAgentValue = context.packageName
        mapView = MapView(context)
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                placeMarker(p)
                locationListener?.invoke(p.latitude, p.longitude)
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        })
        mapView.overlays.add(eventsOverlay)

        centerOnCoarseLocation(context)

        val fab = FloatingActionButton(context).apply {
            setImageResource(R.drawable.ic_my_location)
            contentDescription = context.getString(R.string.my_location)
            size = FloatingActionButton.SIZE_MINI
            setOnClickListener { zoomToMyLocation() }
        }

        val fabLp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.END
        ).apply {
            val margin = (16 * context.resources.displayMetrics.density).toInt()
            setMargins(margin, margin, margin, margin)
        }

        val container = FrameLayout(context).apply {
            addView(mapView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
            addView(fab, fabLp)
        }

        return container
    }

    override fun onResume() {
        if (::mapView.isInitialized) mapView.onResume()
        myLocationOverlay?.enableMyLocation()
    }

    override fun onPause() {
        myLocationOverlay?.disableMyLocation()
        if (::mapView.isInitialized) mapView.onPause()
    }

    override fun setOnLocationSelectedListener(listener: (Double, Double) -> Unit) {
        locationListener = listener
    }

    override fun setInitialCenter(latitude: Double, longitude: Double, zoomLevel: Double) {
        if (::mapView.isInitialized) {
            mapView.controller.setZoom(zoomLevel)
            mapView.controller.setCenter(GeoPoint(latitude, longitude))
        }
    }

    override fun showMarker(latitude: Double, longitude: Double) {
        if (::mapView.isInitialized) {
            placeMarker(GeoPoint(latitude, longitude))
        }
    }

    override fun setReadOnly(readOnly: Boolean) {
        if (::mapView.isInitialized && readOnly) {
            eventsOverlay?.let { mapView.overlays.remove(it) }
            eventsOverlay = null
        }
    }

    override fun enableMyLocation() {
        if (!::mapView.isInitialized || myLocationOverlay != null) return
        val overlay = MyLocationNewOverlay(GpsMyLocationProvider(mapView.context), mapView)
        overlay.enableMyLocation()
        mapView.overlays.add(overlay)
        myLocationOverlay = overlay
    }

    override fun zoomToMyLocation() {
        val overlay = myLocationOverlay ?: return
        overlay.runOnFirstFix {
            mapView.post {
                overlay.myLocation?.let {
                    mapView.controller.animateTo(it, 17.0, null)
                }
            }
        }
    }

    private fun placeMarker(point: GeoPoint) {
        marker?.let { mapView.overlays.remove(it) }
        marker = Marker(mapView).apply {
            position = point
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        mapView.overlays.add(marker)
        mapView.invalidate()
    }

    @SuppressLint("MissingPermission")
    private fun centerOnCoarseLocation(context: Context) {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val location = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (location != null) {
                setInitialCenter(location.latitude, location.longitude, 10.0)
            } else {
                setInitialCenter(0.0, 0.0, 2.0)
            }
        } catch (_: SecurityException) {
            setInitialCenter(0.0, 0.0, 2.0)
        }
    }
}
