package com.flightfocus.app.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.flightfocus.app.model.Airport
import com.flightfocus.app.model.AirportRepository
import com.flightfocus.app.ui.theme.EmeraldLanded
import com.flightfocus.app.ui.theme.LocalAppAccent
import com.flightfocus.app.ui.theme.NavyCard
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun RealFlightMap(
    from: Airport,
    to: Airport,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accent = LocalAppAccent.current
    val primaryArgb = accent.primary.toArgb()
    val secondaryArgb = accent.secondary.toArgb()
    val emeraldArgb = EmeraldLanded.toArgb()

    val routePoints = remember(from.code, to.code) {
        AirportRepository.greatCirclePoints(from, to, steps = 72)
            .map { GeoPoint(it.first, it.second) }
    }

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    val planeDrawable = remember(primaryArgb) {
        createPlaneDrawable(context, primaryArgb)
    }
    val depDrawable = remember(secondaryArgb) {
        createBeaconDrawable(context, secondaryArgb)
    }
    val arrDrawable = remember(emeraldArgb) {
        createBeaconDrawable(context, emeraldArgb)
    }

    DisposableEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        onDispose {
            mapViewRef?.onPause()
            mapViewRef?.onDetach()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    isTilesScaledToDpi = true

                    // Sleek dark-cockpit color inversion & tint filter
                    val invertMatrix = ColorMatrix(
                        floatArrayOf(
                            -0.85f, 0f, 0f, 0f, 235f,
                            0f, -0.82f, 0f, 0f, 238f,
                            0f, 0f, -0.70f, 0f, 245f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                    overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(invertMatrix))

                    post {
                        zoomToRoute(this, routePoints)
                    }
                    mapViewRef = this
                }
            },
            update = { mapView ->
                mapView.overlays.clear()

                // 1. Full Planned Great-Circle Path (muted)
                val plannedLine = Polyline(mapView).apply {
                    setPoints(routePoints)
                    outlinePaint.color = android.graphics.Color.argb(120, 148, 163, 184)
                    outlinePaint.strokeWidth = 6f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                }
                mapView.overlays.add(plannedLine)

                // 2. Flown Great-Circle Path (accent glow)
                val clamped = progress.coerceIn(0f, 1f)
                val currentIdx = ((routePoints.size - 1) * clamped).toInt().coerceIn(0, routePoints.size - 1)
                if (currentIdx >= 1) {
                    val flownLine = Polyline(mapView).apply {
                        setPoints(routePoints.subList(0, currentIdx + 1))
                        outlinePaint.color = primaryArgb
                        outlinePaint.strokeWidth = 10f
                        outlinePaint.strokeCap = Paint.Cap.ROUND
                    }
                    mapView.overlays.add(flownLine)
                }

                // 3. Departure & Destination Beacons
                val depMarker = Marker(mapView).apply {
                    position = routePoints.first()
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = depDrawable
                    title = "${from.city} (${from.code})"
                }
                val arrMarker = Marker(mapView).apply {
                    position = routePoints.last()
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = arrDrawable
                    title = "${to.city} (${to.code})"
                }
                mapView.overlays.add(depMarker)
                mapView.overlays.add(arrMarker)

                // 4. Live Airplane Marker rotated to true heading
                val planePos = routePoints[currentIdx]
                val nextPos = routePoints[(currentIdx + 1).coerceAtMost(routePoints.size - 1)]
                val prevPos = routePoints[(currentIdx - 1).coerceAtLeast(0)]
                val bearing = if (currentIdx < routePoints.size - 1) {
                    AirportRepository.bearingDegrees(planePos.latitude, planePos.longitude, nextPos.latitude, nextPos.longitude)
                } else {
                    AirportRepository.bearingDegrees(prevPos.latitude, prevPos.longitude, planePos.latitude, planePos.longitude)
                }

                val planeMarker = Marker(mapView).apply {
                    position = planePos
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = planeDrawable
                    rotation = -bearing
                    isFlat = true
                }
                mapView.overlays.add(planeMarker)
                mapView.invalidate()
            }
        )

        // Recenter Route Button
        IconButton(
            onClick = {
                mapViewRef?.let { zoomToRoute(it, routePoints) }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 74.dp, end = 16.dp)
                .size(40.dp)
                .background(NavyCard.copy(alpha = 0.85f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.CenterFocusStrong,
                contentDescription = "居中航线",
                tint = accent.primary
            )
        }
    }
}

private fun zoomToRoute(mapView: MapView, points: List<GeoPoint>) {
    if (points.isEmpty()) return
    val minLat = points.minOf { it.latitude }
    val maxLat = points.maxOf { it.latitude }
    val minLon = points.minOf { it.longitude }
    val maxLon = points.maxOf { it.longitude }
    val latPad = ((maxLat - minLat) * 0.25).coerceAtLeast(3.0)
    val lonPad = ((maxLon - minLon) * 0.25).coerceAtLeast(3.0)
    val box = BoundingBox(
        (maxLat + latPad).coerceAtMost(85.0),
        (maxLon + lonPad).coerceAtMost(180.0),
        (minLat - latPad).coerceAtLeast(-85.0),
        (minLon - lonPad).coerceAtLeast(-180.0)
    )
    mapView.zoomToBoundingBox(box, true, 80)
}

private fun createBeaconDrawable(context: android.content.Context, colorArgb: Int): BitmapDrawable {
    val size = 44
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val c = size / 2f
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorArgb
        alpha = 85
    }
    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorArgb
        alpha = 255
    }
    canvas.drawCircle(c, c, 18f, haloPaint)
    canvas.drawCircle(c, c, 9f, corePaint)
    return BitmapDrawable(context.resources, bmp)
}

private fun createPlaneDrawable(context: android.content.Context, accentArgb: Int): BitmapDrawable {
    val size = 72
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val c = size / 2f

    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentArgb
        alpha = 70
    }
    canvas.drawCircle(c, c, 28f, glowPaint)

    val planePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val path = Path().apply {
        moveTo(c, c - 22f)
        lineTo(c + 5f, c - 6f)
        lineTo(c + 22f, c + 6f)
        lineTo(c + 22f, c + 11f)
        lineTo(c + 5f, c + 6f)
        lineTo(c + 4f, c + 17f)
        lineTo(c + 10f, c + 22f)
        lineTo(c - 10f, c + 22f)
        lineTo(c - 4f, c + 17f)
        lineTo(c - 5f, c + 6f)
        lineTo(c - 22f, c + 11f)
        lineTo(c - 22f, c + 6f)
        lineTo(c - 5f, c - 6f)
        close()
    }
    canvas.drawPath(path, planePaint)
    return BitmapDrawable(context.resources, bmp)
}
