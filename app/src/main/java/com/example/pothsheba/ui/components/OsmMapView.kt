package com.example.pothsheba.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.createBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.pothsheba.BuildConfig
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.Severity
import com.example.pothsheba.ui.theme.CivicNavy
import com.example.pothsheba.ui.theme.PothShebaTheme
import com.example.pothsheba.ui.theme.SeverityCritical
import com.example.pothsheba.ui.theme.SeverityHigh
import com.example.pothsheba.ui.theme.SeverityLow
import com.example.pothsheba.ui.theme.SeverityMedium
import com.example.pothsheba.ui.theme.SignalEmerald
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.modules.SqlTileWriter
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.io.File
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val OSM_USER_AGENT =
    "PothSheba/${BuildConfig.VERSION_NAME} (Android; +https://pothsheba.vercel.app)"
private const val MAP_TILE_EXPIRATION_MS = 30L * 24L * 60L * 60L * 1000L

fun configureOsmdroid(context: Context) {
    // Store saved map tiles in persistent filesDir so Android never evicts them on app restart
    val osmBaseDir = File(context.filesDir, "osmdroid").apply { mkdirs() }
    val osmTilesDir = File(osmBaseDir, "tiles").apply { mkdirs() }

    // Clean up legacy cacheDir tiles once if present
    val legacyCacheDir = File(context.cacheDir, "osmdroid")
    if (legacyCacheDir.exists()) {
        runCatching { legacyCacheDir.deleteRecursively() }
    }

    // Never purge or refetch valid saved tiles on startup
    SqlTileWriter.setCleanupOnStart(false)

    Configuration.getInstance().apply {
        userAgentValue = OSM_USER_AGENT
        osmdroidBasePath = osmBaseDir
        osmdroidTileCache = osmTilesDir
        tileFileSystemCacheMaxBytes = 300L * 1024L * 1024L
        tileFileSystemCacheTrimBytes = 250L * 1024L * 1024L
        expirationOverrideDuration = MAP_TILE_EXPIRATION_MS
        cacheMapTileCount = 24
        tileDownloadThreads = 4
        tileDownloadMaxQueueSize = 40
    }
}

@Stable
class OsmMapController {
    internal var mapView: MapView? = null

    fun zoomIn() {
        mapView?.controller?.zoomIn()
    }

    fun zoomOut() {
        mapView?.controller?.zoomOut()
    }

    fun animateTo(latitude: Double, longitude: Double, zoom: Double? = null) {
        val mv = mapView ?: return
        val target = GeoPoint(latitude, longitude)
        if (zoom != null) {
            mv.controller.animateTo(target, zoom, 420L)
        } else {
            mv.controller.animateTo(target)
        }
    }
}

@Composable
fun rememberOsmMapController(): OsmMapController = remember { OsmMapController() }

private enum class PinGlyph {
    DOT,
    RING,
    TRIANGLE,
    EXCLAMATION,
    CROSSHAIR
}

private fun Severity.toPinGlyph(): PinGlyph = when (this) {
    Severity.LOW -> PinGlyph.DOT
    Severity.MEDIUM -> PinGlyph.RING
    Severity.HIGH -> PinGlyph.TRIANGLE
    Severity.CRITICAL -> PinGlyph.EXCLAMATION
}

/**
 * Creates a hue-preserving lightness-inverted ColorMatrixColorFilter so OSM Mapnik tiles
 * look like a dark slate civic map in dark mode without distorting water/park hues.
 */
private fun createDarkMapColorFilter(): ColorMatrixColorFilter {
    val invert = ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    // 180-degree hue rotation around luminance weights (0.213, 0.715, 0.072)
    val hueRotate180 = ColorMatrix(
        floatArrayOf(
            -0.574f, 1.430f, 0.144f, 0f, 0f,
            0.426f, 0.430f, 0.144f, 0f, 0f,
            0.426f, 1.430f, -0.856f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    // Soften brightness & add subtle cool navy slate bias to match DarkPothShebaColors
    val slateTone = ColorMatrix(
        floatArrayOf(
            0.86f, 0f, 0f, 0f, 8f,
            0f, 0.88f, 0f, 0f, 14f,
            0f, 0f, 0.94f, 0f, 24f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    invert.postConcat(hueRotate180)
    invert.postConcat(slateTone)
    return ColorMatrixColorFilter(invert)
}

private fun applyMapTheme(
    mapView: MapView,
    isDark: Boolean,
    canvasBackgroundInt: Int,
    loadingLineInt: Int,
    darkFilter: ColorMatrixColorFilter
) {
    mapView.setBackgroundColor(canvasBackgroundInt)
    mapView.overlayManager.tilesOverlay.apply {
        setColorFilter(if (isDark) darkFilter else null)
        loadingBackgroundColor = canvasBackgroundInt
        loadingLineColor = loadingLineInt
    }
}

private fun createTeardropPinDrawable(
    context: Context,
    fillColorInt: Int,
    glyph: PinGlyph,
    isSelected: Boolean = false
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val widthDp = if (isSelected) 44f else 34f
    val heightDp = if (isSelected) 54f else 42f
    val widthPx = (widthDp * density).roundToInt().coerceAtLeast(36)
    val heightPx = (heightDp * density).roundToInt().coerceAtLeast(44)

    val bitmap = createBitmap(widthPx, heightPx)
    val canvas = Canvas(bitmap)

    val cx = widthPx / 2f
    val topMargin = if (isSelected) 6f * density else 3.5f * density
    val bottomMargin = 3.5f * density
    val headRadius = widthPx * (if (isSelected) 0.34f else 0.36f)
    val headCy = topMargin + headRadius
    val tipY = heightPx - bottomMargin

    // 1. Soft ground shadow beneath pin tip
    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(if (isSelected) 72 else 52, 0, 0, 0)
        style = Paint.Style.FILL
    }
    canvas.drawOval(
        RectF(
            cx - headRadius * 0.56f,
            tipY - 2.2f * density,
            cx + headRadius * 0.56f,
            tipY + 2.4f * density
        ),
        shadowPaint
    )

    // 2. Selection halo ring around head
    if (isSelected) {
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(
                75,
                android.graphics.Color.red(fillColorInt),
                android.graphics.Color.green(fillColorInt),
                android.graphics.Color.blue(fillColorInt)
            )
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, headCy, headRadius + 5.5f * density, haloPaint)
    }

    // 3. Teardrop silhouette path
    val startAngleDeg = 145.0
    val startRad = Math.toRadians(startAngleDeg)
    val leftX = cx + (headRadius * cos(startRad)).toFloat()
    val leftY = headCy + (headRadius * sin(startRad)).toFloat()

    val pinPath = Path().apply {
        arcTo(
            RectF(cx - headRadius, headCy - headRadius, cx + headRadius, headCy + headRadius),
            startAngleDeg.toFloat(),
            250f,
            true
        )
        quadTo(cx + headRadius * 0.42f, headCy + headRadius * 1.24f, cx, tipY)
        quadTo(cx - headRadius * 0.42f, headCy + headRadius * 1.24f, leftX, leftY)
        close()
    }

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL_AND_STROKE
        strokeWidth = (if (isSelected) 3.0f else 2.2f) * density
        strokeJoin = Paint.Join.ROUND
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColorInt
        style = Paint.Style.FILL
    }
    canvas.drawPath(pinPath, borderPaint)
    canvas.drawPath(pinPath, fillPaint)

    // 4. Inner white glyph (non-color accessibility cue)
    val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    when (glyph) {
        PinGlyph.DOT -> {
            canvas.drawCircle(cx, headCy, headRadius * 0.34f, glyphPaint)
        }

        PinGlyph.RING -> {
            glyphPaint.style = Paint.Style.STROKE
            glyphPaint.strokeWidth = 2.1f * density
            canvas.drawCircle(cx, headCy, headRadius * 0.36f, glyphPaint)
        }

        PinGlyph.TRIANGLE -> {
            val r = headRadius * 0.44f
            val triPath = Path().apply {
                moveTo(cx, headCy - r * 0.92f)
                lineTo(cx + r * 0.88f, headCy + r * 0.72f)
                lineTo(cx - r * 0.88f, headCy + r * 0.72f)
                close()
            }
            canvas.drawPath(triPath, glyphPaint)
        }

        PinGlyph.EXCLAMATION -> {
            val barHalfW = 1.45f * density
            val topY = headCy - headRadius * 0.50f
            val barBottomY = headCy + headRadius * 0.14f
            canvas.drawRoundRect(
                RectF(cx - barHalfW, topY, cx + barHalfW, barBottomY),
                barHalfW,
                barHalfW,
                glyphPaint
            )
            canvas.drawCircle(cx, headCy + headRadius * 0.44f, 1.55f * density, glyphPaint)
        }

        PinGlyph.CROSSHAIR -> {
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 1.8f * density
            }
            canvas.drawCircle(cx, headCy, headRadius * 0.42f, ringPaint)
            canvas.drawCircle(cx, headCy, headRadius * 0.18f, glyphPaint)
        }
    }

    return BitmapDrawable(context.resources, bitmap)
}

private fun createUserLocationDrawable(context: Context, accentColorInt: Int): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (36f * density).roundToInt().coerceAtLeast(36)
    val bitmap = createBitmap(sizePx, sizePx)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(
            56,
            android.graphics.Color.red(accentColorInt),
            android.graphics.Color.green(accentColorInt),
            android.graphics.Color.blue(accentColorInt)
        )
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColorInt
        style = Paint.Style.FILL
    }

    canvas.drawCircle(cx, cy, sizePx * 0.46f, haloPaint)
    canvas.drawCircle(cx, cy, sizePx * 0.27f, borderPaint)
    canvas.drawCircle(cx, cy, sizePx * 0.19f, dotPaint)

    return BitmapDrawable(context.resources, bitmap)
}

@SuppressLint("ClickableViewAccessibility")
@Composable
fun OsmPinPickerMap(
    latitude: Double,
    longitude: Double,
    onLocationSelected: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = PothShebaTheme.colors
    val strings = PothShebaTheme.strings
    val latestOnLocationSelected by rememberUpdatedState(onLocationSelected)

    val selectedPinTitle = strings.selectedReportPin
    val darkFilter = remember { createDarkMapColorFilter() }
    val pickerDrawable = remember(context) {
        createTeardropPinDrawable(
            context = context,
            fillColorInt = SignalEmerald.toArgb(),
            glyph = PinGlyph.CROSSHAIR,
            isSelected = true
        )
    }

    // Track last applied coordinates so unrelated Compose recompositions never reset pan/zoom
    val lastAppliedLatLng = remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val mapView = remember {
        Configuration.getInstance().userAgentValue = OSM_USER_AGENT
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isTilesScaledToDpi = true
            minZoomLevel = 10.0
            maxZoomLevel = 19.0
            controller.setZoom(15.5)
            controller.setCenter(GeoPoint(latitude, longitude))
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
        }
    }

    val tapOverlay = remember(mapView) {
        MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                if (p != null) {
                    latestOnLocationSelected(p.latitude, p.longitude)
                }
                return true
            }

            override fun longPressHelper(p: GeoPoint?): Boolean = false
        })
    }

    val pinMarker = remember(mapView) {
        Marker(mapView).apply {
            position = GeoPoint(latitude, longitude)
            title = selectedPinTitle
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            icon = pickerDrawable
            isDraggable = true
            setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                override fun onMarkerDrag(m: Marker?) {}
                override fun onMarkerDragStart(m: Marker?) {}
                override fun onMarkerDragEnd(m: Marker?) {
                    m?.position?.let { pos ->
                        lastAppliedLatLng.value = pos.latitude to pos.longitude
                        latestOnLocationSelected(pos.latitude, pos.longitude)
                    }
                }
            })
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = {
                mapView.apply {
                    overlays.clear()
                    overlays.add(tapOverlay)
                    overlays.add(pinMarker)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                applyMapTheme(
                    mapView = view,
                    isDark = colors.isDark,
                    canvasBackgroundInt = colors.canvasBackground.toArgb(),
                    loadingLineInt = colors.surfaceBlock.toArgb(),
                    darkFilter = darkFilter
                )
                pinMarker.title = selectedPinTitle

                val prev = lastAppliedLatLng.value
                val coordsChanged = prev == null ||
                    abs(prev.first - latitude) > 1e-6 ||
                    abs(prev.second - longitude) > 1e-6

                if (coordsChanged) {
                    val point = GeoPoint(latitude, longitude)
                    pinMarker.position = point
                    if (prev != null) {
                        view.controller.animateTo(point)
                    } else {
                        view.controller.setCenter(point)
                    }
                    lastAppliedLatLng.value = latitude to longitude
                    view.invalidate()
                }
            }
        )

        // Top-end Center on Pin action
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                    mapView.controller.animateTo(GeoPoint(latitude, longitude), 16.0, 380L)
                },
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceCard.copy(alpha = 0.95f),
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.GpsFixed,
                    contentDescription = strings.centerOnPin,
                    tint = colors.accentPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Bottom-end Zoom +/- pill
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceCard.copy(alpha = 0.95f),
            shadowElevation = 3.dp
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { mapView.controller.zoomIn() }
                        .semantics { contentDescription = strings.zoomIn },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.zoomIn,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.width(24.dp),
                    thickness = 1.dp,
                    color = colors.surfaceSubtle
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { mapView.controller.zoomOut() }
                        .semantics { contentDescription = strings.zoomOut },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = strings.zoomOut,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Bottom-start subtle OSM attribution pill
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
            shape = RoundedCornerShape(8.dp),
            color = colors.surfaceCard.copy(alpha = 0.85f)
        ) {
            Text(
                text = strings.osmAttributionShort,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = colors.textSecondary
            )
        }
    }
}

fun createCommunityMapView(context: Context): MapView {
    Configuration.getInstance().userAgentValue = OSM_USER_AGENT
    return MapView(context).apply {
        // The shell owns this view across tab switches and detaches it itself.
        setDestroyMode(false)
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        isTilesScaledToDpi = true
        minZoomLevel = 4.0
        maxZoomLevel = 19.0
    }
}

@Composable
fun OsmCommunityMap(
    reports: List<ReportDto>,
    centerLat: Double,
    centerLng: Double,
    zoomLevel: Double = 12.4,
    selectedReportId: Int? = null,
    userLocation: Pair<Double, Double>? = null,
    controller: OsmMapController = rememberOsmMapController(),
    onViewportChanged: (Double, Double, Double) -> Unit = { _, _, _ -> },
    onMarkerClick: (ReportDto) -> Unit,
    onMapTap: () -> Unit = {},
    modifier: Modifier = Modifier,
    retainedMapView: MapView? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = PothShebaTheme.colors
    val latestOnMarkerClick by rememberUpdatedState(onMarkerClick)
    val latestOnViewportChanged by rememberUpdatedState(onViewportChanged)
    val latestOnMapTap by rememberUpdatedState(onMapTap)

    val darkFilter = remember { createDarkMapColorFilter() }

    val ownMapView = remember(retainedMapView) {
        retainedMapView ?: createCommunityMapView(context)
    }
    val mapView = ownMapView
    remember(mapView) {
        // Position only a map that has not been shown yet; a retained map keeps where the user left it.
        if (mapView.tag == null) {
            mapView.controller.setZoom(zoomLevel)
            mapView.controller.setCenter(GeoPoint(centerLat, centerLng))
        }
        // Marker listeners belong to the previous composition, so rebuild them.
        mapView.tag = null
    }

    // Debounced viewport callback so panning never triggers per-frame Compose recomposition
    DisposableEffect(mapView) {
        controller.mapView = mapView
        val pendingEmit = Runnable {
            val c = mapView.mapCenter
            latestOnViewportChanged(c.latitude, c.longitude, mapView.zoomLevelDouble)
        }
        val listener = object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean {
                mapView.removeCallbacks(pendingEmit)
                mapView.postDelayed(pendingEmit, 220L)
                return false
            }

            override fun onZoom(event: ZoomEvent?): Boolean {
                mapView.removeCallbacks(pendingEmit)
                mapView.postDelayed(pendingEmit, 160L)
                return false
            }
        }
        mapView.addMapListener(listener)
        onDispose {
            mapView.removeCallbacks(pendingEmit)
            mapView.removeMapListener(listener)
            if (controller.mapView === mapView) {
                controller.mapView = null
            }
        }
    }

    val normalDrawables = remember(context) {
        mapOf(
            Severity.LOW to createTeardropPinDrawable(
                context, SeverityLow.toArgb(), Severity.LOW.toPinGlyph(), isSelected = false
            ),
            Severity.MEDIUM to createTeardropPinDrawable(
                context, SeverityMedium.toArgb(), Severity.MEDIUM.toPinGlyph(), isSelected = false
            ),
            Severity.HIGH to createTeardropPinDrawable(
                context, SeverityHigh.toArgb(), Severity.HIGH.toPinGlyph(), isSelected = false
            ),
            Severity.CRITICAL to createTeardropPinDrawable(
                context, SeverityCritical.toArgb(), Severity.CRITICAL.toPinGlyph(), isSelected = false
            )
        )
    }

    val selectedDrawables = remember(context) {
        mapOf(
            Severity.LOW to createTeardropPinDrawable(
                context, SeverityLow.toArgb(), Severity.LOW.toPinGlyph(), isSelected = true
            ),
            Severity.MEDIUM to createTeardropPinDrawable(
                context, SeverityMedium.toArgb(), Severity.MEDIUM.toPinGlyph(), isSelected = true
            ),
            Severity.HIGH to createTeardropPinDrawable(
                context, SeverityHigh.toArgb(), Severity.HIGH.toPinGlyph(), isSelected = true
            ),
            Severity.CRITICAL to createTeardropPinDrawable(
                context, SeverityCritical.toArgb(), Severity.CRITICAL.toPinGlyph(), isSelected = true
            )
        )
    }

    val fallbackDrawable = remember(context) {
        createTeardropPinDrawable(context, CivicNavy.toArgb(), PinGlyph.DOT, isSelected = false)
    }

    val userLocationDrawable = remember(context) {
        createUserLocationDrawable(context, Color(0xFF2563EB).toArgb())
    }

    val mapTapOverlay = remember(mapView) {
        MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                latestOnMapTap()
                return false
            }

            override fun longPressHelper(p: GeoPoint?): Boolean = false
        })
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            mapView.onResume()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            if (retainedMapView == null) mapView.onDetach()
        }
    }

    AndroidView(
        factory = {
            (mapView.parent as? ViewGroup)?.removeView(mapView)
            mapView
        },
        modifier = modifier,
        update = { view ->
            applyMapTheme(
                mapView = view,
                isDark = colors.isDark,
                canvasBackgroundInt = colors.canvasBackground.toArgb(),
                loadingLineInt = colors.surfaceBlock.toArgb(),
                darkFilter = darkFilter
            )

            val signature = Triple(
                reports.map { "${it.id}:${it.currentStatus.apiValue}:${it.severity.apiValue}" },
                selectedReportId,
                userLocation
            )
            if (view.tag == signature) return@AndroidView
            view.tag = signature

            view.overlays.clear()
            view.overlays.add(mapTapOverlay)

            // Draw non-selected markers first, then selected marker on top
            val sortedReports = if (selectedReportId != null) {
                reports.sortedBy { it.id == selectedReportId }
            } else {
                reports
            }

            sortedReports.forEach { report ->
                val isSelected = report.id == selectedReportId
                val marker = Marker(view).apply {
                    position = GeoPoint(report.latitude, report.longitude)
                    title = "${report.trackingCode} • ${report.category}"
                    snippet = report.area?.areaName ?: ""
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = if (isSelected) {
                        selectedDrawables[report.severity] ?: fallbackDrawable
                    } else {
                        normalDrawables[report.severity] ?: fallbackDrawable
                    }
                    setOnMarkerClickListener { _, _ ->
                        latestOnMarkerClick(report)
                        true
                    }
                }
                view.overlays.add(marker)
            }

            if (userLocation != null) {
                val userMarker = Marker(view).apply {
                    position = GeoPoint(userLocation.first, userLocation.second)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = userLocationDrawable
                    infoWindow = null
                    setOnMarkerClickListener { _, _ -> true }
                }
                view.overlays.add(userMarker)
            }

            view.invalidate()
        }
    )
}
