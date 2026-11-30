package com.camroam.roamcam.features.tools

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.drawable.BitmapDrawable
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.ExploreOff
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FlipCameraIos
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SocialDistance
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.camroam.roamcam.core.i18n.AppStrings
import com.camroam.roamcam.core.services.CompassReading
import com.camroam.roamcam.core.services.CompassSensorManager
import com.camroam.roamcam.core.services.ExternalLinks
import com.camroam.roamcam.core.services.GpsPhotoManager
import com.camroam.roamcam.core.services.LocationHelper
import com.camroam.roamcam.core.services.WatermarkStyle
import com.camroam.roamcam.core.theme.AppColors
import com.camroam.roamcam.core.utils.CoordFormatter
import com.camroam.roamcam.core.utils.GeoPoint
import com.camroam.roamcam.core.utils.HaversineCalc
import com.camroam.roamcam.core.widgets.GlassCard
import com.camroam.roamcam.data.model.PhotoRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    strings: AppStrings,
    onOpenTraffic: () -> Unit,
    onOpenGpsCamera: () -> Unit,
    onOpenCompass: () -> Unit,
    onOpenDistance: () -> Unit,
    onOpenPhotoHistory: () -> Unit
) {
    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = AppColors.TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                                append(strings.geoToolkit1)
                            }
                            withStyle(SpanStyle(color = AppColors.Cyan, fontWeight = FontWeight.ExtraBold)) {
                                append(strings.geoToolkit2)
                            }
                        },
                        fontSize = 22.sp
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(AppColors.LiveRed.copy(alpha = 0.72f), AppColors.HotOrange.copy(alpha = 0.65f))
                        )
                    )
                    .clickable(onClick = onOpenTraffic)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Traffic, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.liveTraffic, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(strings.liveTrafficSub, color = Color.White.copy(alpha = 0.8f), fontSize = 12.5.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenTraffic,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = AppColors.LiveRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(strings.openTrafficMap, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ToolGridCard(
                    icon = Icons.Rounded.CameraAlt,
                    color = AppColors.Cyan,
                    title = strings.gpsCamera,
                    subtitle = strings.gpsCameraSub,
                    onClick = onOpenGpsCamera,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                ToolGridCard(
                    icon = Icons.Rounded.Explore,
                    color = AppColors.Emerald,
                    title = strings.digitalCompass,
                    subtitle = strings.digitalCompassSub,
                    onClick = onOpenCompass,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ToolGridCard(
                    icon = Icons.Rounded.SocialDistance,
                    color = AppColors.PurpleGlow,
                    title = strings.distanceCalc,
                    subtitle = strings.distanceCalcSub,
                    onClick = onOpenDistance,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                ToolGridCard(
                    icon = Icons.Rounded.PhotoLibrary,
                    color = AppColors.HotOrange,
                    title = strings.photoHistory,
                    subtitle = strings.photoHistorySub,
                    onClick = onOpenPhotoHistory,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun ToolGridCard(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.heightIn(min = 158.dp),
        onClick = onClick,
        contentPadding = 18.dp
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            }
            Column {
                Text(title, color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(3.dp))
                Text(subtitle, color = AppColors.TextSecondary, fontSize = 11.5.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun GpsCameraScreen(
    strings: AppStrings,
    onPhotoSaved: (PhotoRecord) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasLocPerm by remember { mutableStateOf(LocationHelper.hasLocationPermission(context)) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasCameraPerm = grants[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasLocPerm = LocationHelper.hasLocationPermission(context)
    }

    LaunchedEffect(Unit) {
        val needed = buildList {
            if (!hasCameraPerm) add(Manifest.permission.CAMERA)
            if (!hasLocPerm) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        if (needed.isNotEmpty()) {
            permLauncher.launch(needed.toTypedArray())
        }
    }

    var useFrontCamera by remember { mutableStateOf(false) }
    var flashOn by remember { mutableStateOf(false) }
    var style by remember { mutableStateOf(WatermarkStyle.CLASSIC) }
    var styleMenuExpanded by remember { mutableStateOf(false) }

    var showAddress by remember { mutableStateOf(true) }
    var showTime by remember { mutableStateOf(true) }
    var showDate by remember { mutableStateOf(true) }
    var showCoords by remember { mutableStateOf(true) }

    var address by remember { mutableStateOf(strings.fetchingLocation) }
    var coords by remember { mutableStateOf("") }
    var currentGeo by remember { mutableStateOf<GeoPoint?>(null) }
    var timeStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }
    var isTaking by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalDateTime.now()
            timeStr = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            dateStr = now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            delay(1000L)
        }
    }

    LaunchedEffect(hasLocPerm) {
        if (!hasLocPerm) {
            address = strings.permissionDenied
            return@LaunchedEffect
        }
        val pt = LocationHelper.getCurrentLocation(context)
        if (pt != null) {
            currentGeo = pt
            coords = CoordFormatter.format(pt.latitude, pt.longitude)
            address = LocationHelper.reverseGeocode(context, pt.latitude, pt.longitude)
        } else {
            address = strings.locationUnavailable
        }
    }

    val previewView = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    DisposableEffect(hasCameraPerm, useFrontCamera, lifecycleOwner) {
        if (!hasCameraPerm) return@DisposableEffect onDispose {}
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val runnable = Runnable {
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
            val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
            runCatching {
                provider.unbindAll()
                val cam = provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                cam.cameraControl.enableTorch(flashOn && !useFrontCamera)
                boundCamera = cam
                imageCapture = capture
            }
        }
        providerFuture.addListener(runnable, executor)
        onDispose {
            runCatching { providerFuture.get().unbindAll() }
        }
    }

    LaunchedEffect(flashOn, boundCamera) {
        boundCamera?.cameraControl?.enableTorch(flashOn && !useFrontCamera)
    }

    val overlayLines = remember(showAddress, showTime, showDate, showCoords, address, timeStr, dateStr, coords) {
        buildList {
            if (showAddress && address.isNotBlank()) add("📍 $address")
            if (showTime && timeStr.isNotBlank()) add("🕐 $timeStr")
            if (showDate && dateStr.isNotBlank()) add("📅 $dateStr")
            if (showCoords && coords.isNotBlank()) add("🛰️ $coords")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (hasCameraPerm) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(strings.cameraPermissionPrompt, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { permLauncher.launch(arrayOf(Manifest.permission.CAMERA)) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black)
                ) {
                    Text(strings.grantPermission, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CamRoundButton(icon = Icons.AutoMirrored.Rounded.ArrowBackIos, onClick = onBack)

                Box {
                    Surface(
                        onClick = { styleMenuExpanded = true },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, AppColors.Cyan.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(style.label, color = AppColors.Cyan, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    DropdownMenu(
                        expanded = styleMenuExpanded,
                        onDismissRequest = { styleMenuExpanded = false },
                        modifier = Modifier.background(AppColors.SurfaceCard)
                    ) {
                        WatermarkStyle.entries.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.label, color = AppColors.TextPrimary) },
                                onClick = {
                                    style = item
                                    styleMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CamRoundButton(
                        icon = if (flashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        onClick = { flashOn = !flashOn }
                    )
                    CamRoundButton(
                        icon = Icons.Rounded.FlipCameraIos,
                        onClick = { useFrontCamera = !useFrontCamera }
                    )
                }
            }

            if (hasCameraPerm && overlayLines.isNotEmpty()) {
                WatermarkOverlayPreview(lines = overlayLines, style = style)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverlayToggleChip(strings.addressLabel, showAddress) { showAddress = !showAddress }
                OverlayToggleChip(strings.timeLabel, showTime) { showTime = !showTime }
                OverlayToggleChip(strings.dateLabel, showDate) { showDate = !showDate }
                OverlayToggleChip(strings.coordsLabel, showCoords) { showCoords = !showCoords }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color.White, CircleShape)
                    .clickable(enabled = hasCameraPerm && !isTaking) {
                        val cap = imageCapture ?: return@clickable
                        isTaking = true
                        val rawFile = File(context.cacheDir, "raw_${System.currentTimeMillis()}.jpg")
                        val outOpts = ImageCapture.OutputFileOptions.Builder(rawFile).build()
                        cap.takePicture(
                            outOpts,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    scope.launch {
                                        runCatching {
                                            GpsPhotoManager.processAndSaveCapturedPhoto(
                                                context = context,
                                                rawFile = rawFile,
                                                lines = overlayLines,
                                                style = style,
                                                latitude = currentGeo?.latitude,
                                                longitude = currentGeo?.longitude,
                                                address = address,
                                                coords = coords
                                            )
                                        }.onSuccess { record ->
                                            onPhotoSaved(record)
                                            Toast.makeText(context, "📸 ${strings.photoSavedGallery}", Toast.LENGTH_SHORT).show()
                                        }.onFailure { err ->
                                            Toast.makeText(context, err.localizedMessage ?: strings.errorOccurred, Toast.LENGTH_SHORT).show()
                                        }
                                        isTaking = false
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isTaking = false
                                    Toast.makeText(context, exception.localizedMessage ?: strings.errorOccurred, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isTaking) 52.dp else 60.dp)
                        .clip(CircleShape)
                        .background(if (isTaking) AppColors.Cyan.copy(alpha = 0.7f) else Color.White)
                )
            }
        }
    }
}

@Composable
private fun WatermarkOverlayPreview(lines: List<String>, style: WatermarkStyle) {
    val modifier = when (style) {
        WatermarkStyle.CLASSIC -> Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
        WatermarkStyle.MODERN -> Modifier.padding(4.dp)
        WatermarkStyle.CYBER_HUD -> Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.48f))
            .border(1.4.dp, AppColors.Cyan, RoundedCornerShape(8.dp))
            .padding(12.dp)
    }
    val textColor = if (style == WatermarkStyle.CYBER_HUD) AppColors.Cyan else AppColors.TextPrimary
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        lines.forEach { line ->
            Text(line, color = textColor, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CamRoundButton(icon: ImageVector, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.48f))
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun OverlayToggleChip(label: String, enabled: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) AppColors.Cyan.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.55f))
            .border(1.dp, if (enabled) AppColors.Cyan else Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, color = if (enabled) Color.Black else Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoHistoryScreen(
    photos: List<PhotoRecord>,
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = { Text(strings.photoHistory, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (photos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(strings.noPhotosYet, color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.noPhotosSub, color = AppColors.TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onOpenCamera,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.openCamera, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(photos, key = { it.id }) { item ->
                    val dateText = remember(item.capturedAtEpochMs) {
                        Instant.ofEpochMilli(item.capturedAtEpochMs)
                            .atZone(ZoneId.systemDefault())
                            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm"))
                    }
                    GlassCard(contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = File(item.filePath),
                                contentDescription = item.address,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.SurfaceLight)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.address.ifBlank { item.coordinates }, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (item.coordinates.isNotBlank()) {
                                    Text(item.coordinates, color = AppColors.Cyan, fontSize = 12.sp)
                                }
                                Text("$dateText • ${item.overlayStyle}", color = AppColors.TextSecondary, fontSize = 11.5.sp)
                            }
                            IconButton(onClick = { GpsPhotoManager.sharePhoto(context, item.filePath, strings.share) }) {
                                Icon(Icons.Rounded.Share, contentDescription = strings.share, tint = AppColors.Cyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompassScreen(
    strings: AppStrings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var reading by remember { mutableStateOf<CompassReading?>(null) }
    var coords by remember { mutableStateOf(strings.acquiringGps) }

    DisposableEffect(context) {
        reading = null
        onDispose { }
    }

    LaunchedEffect(Unit) {
        val pt = LocationHelper.getCurrentLocation(context)
        coords = if (pt != null) CoordFormatter.format(pt.latitude, pt.longitude) else strings.locationUnavailable
    }

    LaunchedEffect(Unit) {
        CompassSensorManager.headingFlow(context).collect { reading = it }
    }

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = { Text(strings.digitalCompass, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (val r = reading) {
                null -> CircularProgressIndicator(color = AppColors.Cyan)
                CompassReading.Unavailable -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Rounded.ExploreOff, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(strings.compassUnavailable, color = AppColors.TextSecondary, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(strings.compassNoMagnetometer, color = AppColors.TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
                is CompassReading.Heading -> {
                    val heading = r.degrees.toDouble()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(modifier = Modifier.size(280.dp), contentAlignment = Alignment.Center) {
                            CompassDialCanvas(heading = heading)
                            Column(
                                modifier = Modifier.padding(horizontal = 42.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    CoordFormatter.formatHeading(heading),
                                    color = AppColors.TextPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(strings.magneticNorth, color = AppColors.TextSecondary, fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(26.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = AppColors.SurfaceCard,
                            border = BorderStroke(1.dp, AppColors.BorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(coords, color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 32.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.HotOrange.copy(alpha = 0.1f))
                                .border(1.dp, AppColors.HotOrange.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = AppColors.HotOrange, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.compassCalibrationTip, color = AppColors.TextSecondary, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompassDialCanvas(heading: Double) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = min(cx, cy) - 4.dp.toPx()

        drawCircle(
            color = AppColors.BorderSubtle,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = AppColors.Cyan.copy(alpha = 0.35f),
            radius = radius * 0.87f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        for (deg in 0 until 360 step 5) {
            val isCardinal = deg % 90 == 0
            val isMajor = deg % 45 == 0
            val len = when {
                isCardinal -> radius * 0.11f
                isMajor -> radius * 0.075f
                else -> radius * 0.04f
            }
            val angle = (deg - heading) * PI / 180.0
            val outerR = radius - 3.dp.toPx()
            val start = Offset(
                cx + outerR * sin(angle).toFloat(),
                cy - outerR * cos(angle).toFloat()
            )
            val end = Offset(
                cx + (outerR - len) * sin(angle).toFloat(),
                cy - (outerR - len) * cos(angle).toFloat()
            )
            drawLine(
                color = if (isCardinal) AppColors.Cyan else AppColors.TextMuted.copy(alpha = 0.65f),
                start = start,
                end = end,
                strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val labelPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            textSize = 15.sp.toPx()
            textAlign = AndroidPaint.Align.CENTER
            isFakeBoldText = true
        }
        val cardinals = mapOf("N" to 0, "E" to 90, "S" to 180, "W" to 270)
        cardinals.forEach { (label, deg) ->
            val angle = (deg - heading) * PI / 180.0
            val r = radius * 0.72f
            val x = cx + r * sin(angle).toFloat()
            val y = cy - r * cos(angle).toFloat() + 5.sp.toPx()
            labelPaint.color = if (label == "N") android.graphics.Color.rgb(0, 245, 212) else android.graphics.Color.rgb(240, 246, 252)
            drawContext.canvas.nativeCanvas.drawText(label, x, y, labelPaint)
        }

        val needleLen = radius * 0.56f
        drawLine(AppColors.Emerald, Offset(cx, cy), Offset(cx, cy - needleLen), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(AppColors.LiveRed, Offset(cx, cy), Offset(cx, cy + needleLen * 0.6f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(AppColors.SurfaceCard, radius = 8.dp.toPx(), center = Offset(cx, cy))
        drawCircle(AppColors.Emerald, radius = 5.dp.toPx(), center = Offset(cx, cy))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistanceScreen(
    defaultInMiles: Boolean,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val points = remember { mutableStateListOf<GeoPoint>() }
    var inMiles by remember(defaultInMiles) { mutableStateOf(defaultInMiles) }

    val totalKm = remember(points.size) { HaversineCalc.routeDistanceKm(points) }
    val distanceText = if (points.size < 2) "—" else HaversineCalc.format(totalKm, inMiles = inMiles, decimals = 2)

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(4.5)
            controller.setCenter(OsmGeoPoint(21.0285, 105.8542))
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

    LaunchedEffect(points.size) {
        mapView.overlays.clear()
        val tapOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: OsmGeoPoint): Boolean {
                points.add(GeoPoint(p.latitude, p.longitude))
                return true
            }

            override fun longPressHelper(p: OsmGeoPoint): Boolean = false
        })
        mapView.overlays.add(tapOverlay)

        if (points.size >= 2) {
            val line = Polyline().apply {
                setPoints(points.map { OsmGeoPoint(it.latitude, it.longitude) })
                outlinePaint.color = android.graphics.Color.rgb(0, 229, 255)
                outlinePaint.strokeWidth = 7f
            }
            mapView.overlays.add(line)
        }

        points.forEachIndexed { idx, pt ->
            val marker = Marker(mapView).apply {
                position = OsmGeoPoint(pt.latitude, pt.longitude)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = numberedPinDrawable(context, idx + 1, isStart = idx == 0)
            }
            mapView.overlays.add(marker)
        }
        mapView.invalidate()
    }

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = { Text(strings.distanceCalculator, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                },
                actions = {
                    TextButton(onClick = { inMiles = !inMiles }) {
                        Text(if (inMiles) "mi → km" else "km → mi", color = AppColors.Cyan, fontWeight = FontWeight.Bold)
                    }
                    if (points.isNotEmpty()) {
                        TextButton(onClick = { points.clear() }) {
                            Text(strings.clear, color = AppColors.LiveRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
                if (points.isEmpty()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(12.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.72f)
                    ) {
                        Text(
                            strings.tapMapHint,
                            color = Color.White,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Surface)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(strings.totalDistance, color = AppColors.TextSecondary, fontSize = 12.sp)
                        Text(distanceText, color = AppColors.Cyan, fontSize = 26.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${points.size} ${strings.pointsSuffix}", color = AppColors.TextMuted, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                val pt = LocationHelper.getCurrentLocation(context)
                                if (pt != null) {
                                    points.add(pt)
                                    mapView.controller.animateTo(OsmGeoPoint(pt.latitude, pt.longitude), 10.0, 500L)
                                } else {
                                    Toast.makeText(context, strings.locationUnavailable, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addCurrentLocation, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

private fun numberedPinDrawable(context: android.content.Context, number: Int, isStart: Boolean): BitmapDrawable {
    val size = 56
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val fill = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = if (isStart) android.graphics.Color.rgb(0, 229, 255) else android.graphics.Color.rgb(0, 245, 212)
    }
    val stroke = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        style = AndroidPaint.Style.STROKE
        strokeWidth = 4f
        color = android.graphics.Color.WHITE
    }
    val text = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = 24f
        isFakeBoldText = true
        textAlign = AndroidPaint.Align.CENTER
    }
    val c = size / 2f
    canvas.drawCircle(c, c, c - 4f, fill)
    canvas.drawCircle(c, c, c - 4f, stroke)
    canvas.drawText(number.toString(), c, c + 8f, text)
    return BitmapDrawable(context.resources, bmp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrafficMapScreen(
    strings: AppStrings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(5.0)
            controller.setCenter(OsmGeoPoint(21.0285, 105.8542))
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

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = { Text(strings.liveTrafficMap, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { ExternalLinks.openGoogleTraffic(context) }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = AppColors.Cyan)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(factory = { mapView }, modifier = Modifier.weight(1f).fillMaxWidth())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Surface)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.trafficHint, color = AppColors.TextSecondary, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { ExternalLinks.openGoogleTraffic(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.LiveRed, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.openTraffic, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
