package com.joaohouto.clusterlauncher.ui.cockpit.dialogs

import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

import com.joaohouto.clusterlauncher.R
import com.joaohouto.clusterlauncher.data.location.GpsLocationRepository
import com.joaohouto.clusterlauncher.data.map.MBTilesRepository
import com.joaohouto.clusterlauncher.ui.cockpit.components.MapLibreMapHelper
import com.joaohouto.clusterlauncher.ui.cockpit.components.MapLibreRenderTracker
import com.joaohouto.clusterlauncher.ui.cockpit.components.MapProjectionHelper
import com.joaohouto.clusterlauncher.ui.cockpit.components.OsmRenderTracker
import com.joaohouto.clusterlauncher.ui.cockpit.components.OsmdroidMapHelper
import com.joaohouto.clusterlauncher.ui.cockpit.components.VehicleMarkerOverlay
import com.joaohouto.clusterlauncher.ui.theme.LocalClusterAccent
import com.joaohouto.clusterlauncher.ui.theme.LocalClusterColors
import com.joaohouto.clusterlauncher.ui.theme.SurfaceCardBorder
import com.joaohouto.clusterlauncher.ui.theme.TextDisabled
import com.joaohouto.clusterlauncher.ui.theme.TextPrimary
import com.joaohouto.clusterlauncher.ui.theme.TextSecondary
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import kotlin.math.roundToInt

/**
 * Modal de visualização de mapa offline em tela cheia powered by osmdroid.
 * Oferece renderização nativa de MBTiles com suporte a pan suave, inércia,
 * pinch-to-zoom multi-touch contínuo e botões táteis ampliados para uso veicular.
 */
@Composable
fun FullScreenMapModal(
    isDarkMode: Boolean = true,
    initialDarkMode: Boolean = isDarkMode,
    followHeading: Boolean = true,
    is3dPerspective: Boolean = true,
    fullScreenMode: Boolean = false,
    onToggleDarkMode: ((Boolean) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val mapState by MBTilesRepository.mapState.collectAsState()
    val locationState by GpsLocationRepository.locationState.collectAsState()

    var currentZoom by remember { mutableIntStateOf(17) }
    var isMapPanned by remember { mutableStateOf(false) }
    var osmdroidMapView by remember { mutableStateOf<MapView?>(null) }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var mapLibreMapView by remember { mutableStateOf<org.maplibre.android.maps.MapView?>(null) }

    val colors = LocalClusterColors.current
    val isDayHighContrast = colors.isDayHighContrast

    BackHandler { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
            // 1. Motor de Renderização do Mapa (MapLibre Vetorial, Osmdroid Raster ou Fallback Radar)
            val activeFile = mapState.activeFile
            val accentTheme = LocalClusterAccent.current
            val primaryColor = accentTheme.primary.toArgb()
            val darkColor = accentTheme.dark.toArgb()

            if (mapState.isMapLoaded && activeFile != null && activeFile.exists()) {
                androidx.compose.runtime.key(activeFile.absolutePath, activeFile.lastModified(), mapState.isVectorMap) {
                if (mapState.isVectorMap) {
                    // No mapa ampliado, exibimos sempre de cima (top-down, sem angulação 3D)
                    val modalPitch = MapLibreMapHelper.PITCH_2D_DEGREES
                    // Mapa Vetorial PBF via MapLibre Native
                    AndroidView(
                        factory = { ctx ->
                            val mapView = MapLibreMapHelper.createMapView(
                                context = ctx,
                                mbtilesFile = activeFile,
                                initialLocation = locationState,
                                isInteractive = true,
                                initialZoom = 17.0,
                                primaryColor = primaryColor,
                                darkColor = darkColor,
                                followVehicleHeading = followHeading,
                                is3dPerspective = false,
                                isDayHighContrast = isDayHighContrast
                            ) { map ->
                                mapLibreMap = map
                                map.uiSettings.isTiltGesturesEnabled = false
                                map.addOnCameraMoveStartedListener { reason ->
                                    if (reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) {
                                        isMapPanned = true
                                    }
                                }
                                map.addOnCameraMoveListener {
                                    val newZoom = map.cameraPosition.zoom.roundToInt()
                                    if (newZoom != currentZoom) {
                                        currentZoom = newZoom
                                    }
                                }
                            }
                            mapView.setOnTouchListener { _, event ->
                                if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_MOVE) {
                                    isMapPanned = true
                                }
                                false
                            }
                            mapLibreMapView = mapView
                            mapView
                        },
                        update = { mapView ->
                            val map = mapLibreMap ?: return@AndroidView
                            val tracker = mapView.tag as? MapLibreRenderTracker
                            val contrastChanged = tracker?.hasContrastModeChanged(isDayHighContrast) == true
                            if (tracker != null && !tracker.shouldUpdate(locationState, followHeading, false, primaryColor, isDayHighContrast)) {
                                return@AndroidView
                            }

                            if (contrastChanged) {
                                mapView.setBackgroundColor(android.graphics.Color.parseColor(colors.mapBackgroundHex))
                                MapLibreMapHelper.applyCockpitStyle(
                                    context = mapView.context,
                                    map = map,
                                    isDayHighContrast = isDayHighContrast,
                                    location = locationState,
                                    primaryColor = primaryColor,
                                    darkColor = darkColor,
                                    followVehicleHeading = followHeading,
                                    is3dPerspective = false
                                )
                            }

                            if (!isMapPanned) {
                                val currentZ = map.cameraPosition.zoom
                                val target = MapProjectionHelper.calculateRoadAheadTarget(
                                    location = locationState,
                                    followHeading = followHeading,
                                    zoom = currentZ,
                                    viewportHeightPx = if (mapView.height > 0) mapView.height else 600,
                                    forwardOffset = false
                                )

                                val cameraPosition = CameraPosition.Builder()
                                    .target(LatLng(target.latitude, target.longitude))
                                    .zoom(currentZ)
                                    .tilt(modalPitch)
                                    .bearing(target.bearing.toDouble())
                                    .build()
                                map.easeCamera(CameraUpdateFactory.newCameraPosition(cameraPosition), 850)
                            }
                            if (!contrastChanged) {
                                MapLibreMapHelper.updateVehicleLocation(
                                    mapView.context,
                                    mapLibreMap,
                                    locationState,
                                    primaryColor,
                                    darkColor,
                                    followVehicleHeading = followHeading,
                                    is3dPerspective = false
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.background)
                    )

                    DisposableEffect(Unit) {
                        onDispose {
                            mapLibreMapView?.onPause()
                            mapLibreMapView?.onStop()
                            mapLibreMapView?.onDestroy()
                            mapLibreMapView = null
                            mapLibreMap = null
                        }
                    }
                } else {
                    // Mapa Rasterizado via osmdroid
                    AndroidView(
                        factory = { ctx ->
                            val mapView = OsmdroidMapHelper.createMapView(
                                context = ctx,
                                mbtilesFile = activeFile,
                                initialLocation = locationState,
                                isInteractive = true,
                                isDarkMode = initialDarkMode,
                                initialZoom = 17.0,
                                primaryColor = primaryColor,
                                darkColor = darkColor,
                                followHeading = followHeading,
                                isDayHighContrast = isDayHighContrast
                            )

                            mapView.setOnTouchListener { _, event ->
                                if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_MOVE) {
                                    isMapPanned = true
                                }
                                false
                            }

                            mapView.addMapListener(object : MapListener {
                                override fun onScroll(event: ScrollEvent?): Boolean = false

                                override fun onZoom(event: ZoomEvent?): Boolean {
                                    val newZoom = mapView.zoomLevelDouble.roundToInt()
                                    if (newZoom != currentZoom) {
                                        currentZoom = newZoom
                                    }
                                    return false
                                }
                            })

                            osmdroidMapView = mapView
                            mapView
                        },
                        update = { mapView ->
                            val tracker = mapView.tag as? OsmRenderTracker
                            if (tracker != null && !tracker.shouldUpdate(locationState, followHeading, false, initialDarkMode, primaryColor, isDayHighContrast)) {
                                return@AndroidView
                            }

                            mapView.overlayManager.tilesOverlay.setColorFilter(
                                OsmdroidMapHelper.resolveColorFilter(initialDarkMode, isDayHighContrast)
                            )

                            if (!isMapPanned) {
                                val target = MapProjectionHelper.calculateRoadAheadTarget(
                                    location = locationState,
                                    followHeading = followHeading,
                                    zoom = mapView.zoomLevelDouble,
                                    viewportHeightPx = if (mapView.height > 0) mapView.height else 600,
                                    forwardOffset = false
                                )
                                mapView.controller.setCenter(GeoPoint(target.latitude, target.longitude))
                                mapView.mapOrientation = if (followHeading) -locationState.bearing else 0f
                            }

                            for (overlay in mapView.overlays) {
                                if (overlay is VehicleMarkerOverlay) {
                                    overlay.location = locationState
                                    overlay.followHeading = followHeading
                                    overlay.updateColors(primaryColor, darkColor)
                                    break
                                }
                            }
                            mapView.invalidate()
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0C0D10))
                    )

                    DisposableEffect(Unit) {
                        onDispose {
                            osmdroidMapView?.onPause()
                            osmdroidMapView?.onDetach()
                            osmdroidMapView = null
                        }
                    }
                }
                }
            } else {
                val accent = accentTheme.primary
                val accentDark = accentTheme.dark
                val accentGlow = accentTheme.glow

                // Fallback: Radar HUD automotivo caso nenhum arquivo offline esteja ativo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension / 2.2f
                    val radarBearing = if (followHeading) -locationState.bearing else 0f
                    val arrowRotation = if (followHeading) 0f else locationState.bearing

                    rotate(degrees = radarBearing, pivot = center) {
                        drawCircle(
                            color = Color(0x18FFFFFF),
                            radius = maxR,
                            center = center,
                            style = Stroke(width = 1.5f)
                        )
                        drawCircle(
                            color = Color(0x10FFFFFF),
                            radius = maxR * 0.65f,
                            center = center,
                            style = Stroke(width = 1f)
                        )
                        drawCircle(
                            color = accentGlow,
                            radius = maxR * 0.25f,
                            center = center
                        )
                        drawLine(
                            color = Color(0x20FFFFFF),
                            start = Offset(center.x - maxR, center.y),
                            end = Offset(center.x + maxR, center.y),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = Color(0x20FFFFFF),
                            start = Offset(center.x, center.y - maxR),
                            end = Offset(center.x, center.y + maxR),
                            strokeWidth = 1f
                        )
                    }

                    // Indicador circular do carro estilo Android Auto
                    drawCircle(
                        color = Color(0x66000000),
                        radius = 30f,
                        center = Offset(center.x, center.y + 2f)
                    )
                    drawCircle(
                        color = accent,
                        radius = 26f,
                        center = center
                    )
                    drawCircle(
                        color = Color(0x40FFFFFF),
                        radius = 25f,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )

                    rotate(degrees = arrowRotation, pivot = center) {
                        val arrowPath = Path().apply {
                            moveTo(center.x, center.y - 15f)
                            lineTo(center.x + 12f, center.y + 11.5f)
                            lineTo(center.x, center.y + 5.5f)
                            lineTo(center.x - 12f, center.y + 11.5f)
                            close()
                        }
                        drawPath(path = arrowPath, color = Color.White)
                    }
                }
            }

            // 2. HUD Superior: Botão Voltar Ampliado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .then(
                        if (fullScreenMode) {
                            Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp)
                        } else {
                            Modifier
                                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                                .padding(start = 24.dp, top = 16.dp, end = 24.dp)
                        }
                    ),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botão Voltar Grande para uso automotivo (alvo ampliado 62dp)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.floatingOverlaySurface,
                    border = BorderStroke(1.5.dp, colors.metallicBorder),
                    modifier = Modifier
                        .height(62.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onDismiss() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Voltar",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. HUD Inferior Direito: Controles Interativos Ampliados de Zoom (+/-) e Recentralizar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .then(
                        if (fullScreenMode) {
                            Modifier.padding(end = 24.dp, bottom = 24.dp)
                        } else {
                            Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout))
                                .padding(end = 24.dp, bottom = 24.dp)
                        }
                    ),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val accent = LocalClusterAccent.current.primary

                // Botão de Recentralizar no Carro Ampliado
                AnimatedVisibility(
                    visible = isMapPanned,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.floatingOverlaySurface,
                        border = BorderStroke(1.5.dp, accent),
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .clickable {
                                val target = MapProjectionHelper.calculateRoadAheadTarget(
                                    location = locationState,
                                    followHeading = followHeading,
                                    zoom = currentZoom.toDouble(),
                                    viewportHeightPx = 600,
                                    forwardOffset = false
                                )
                                if (mapState.isVectorMap) {
                                    mapLibreMap?.let { map ->
                                        val cameraPosition = CameraPosition.Builder()
                                            .target(LatLng(target.latitude, target.longitude))
                                            .tilt(MapLibreMapHelper.PITCH_2D_DEGREES)
                                            .bearing(target.bearing.toDouble())
                                            .build()
                                        map.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition))
                                    }
                                } else {
                                    osmdroidMapView?.let { mv ->
                                        mv.controller.animateTo(
                                            GeoPoint(target.latitude, target.longitude)
                                        )
                                        if (followHeading) {
                                            mv.mapOrientation = -locationState.bearing
                                        }
                                    }
                                }
                                isMapPanned = false
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "Centralizar no veículo",
                                tint = accent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                // Bloco de Controle de Zoom Vertical Ampliado
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.floatingOverlaySurface,
                    border = BorderStroke(1.5.dp, colors.surfaceCardBorder)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        // Zoom In (+) Ampliado
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    isMapPanned = true
                                    if (mapState.isVectorMap) {
                                        mapLibreMap?.let { map ->
                                            map.animateCamera(CameraUpdateFactory.zoomIn())
                                        }
                                    } else {
                                        osmdroidMapView?.controller?.zoomIn()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Zoom In",
                                tint = TextPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Divisor limpo entre + e - (sem jargão "17z")
                        HorizontalDivider(
                            modifier = Modifier
                                .width(36.dp)
                                .padding(vertical = 2.dp),
                            thickness = 1.dp,
                            color = colors.surfaceCardBorder
                        )

                        // Zoom Out (-) Ampliado
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    isMapPanned = true
                                    if (mapState.isVectorMap) {
                                        mapLibreMap?.let { map ->
                                            map.animateCamera(CameraUpdateFactory.zoomOut())
                                        }
                                    } else {
                                        osmdroidMapView?.controller?.zoomOut()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Zoom Out",
                                tint = TextPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
}
