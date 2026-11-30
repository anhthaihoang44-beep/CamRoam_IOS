package com.camroam.roamcam.features.roam

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.automirrored.rounded._360
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.camroam.roamcam.core.i18n.AppStrings
import com.camroam.roamcam.core.services.ExternalLinks
import com.camroam.roamcam.core.theme.AppColors
import com.camroam.roamcam.core.utils.CoordFormatter
import com.camroam.roamcam.core.widgets.GlassCard
import com.camroam.roamcam.data.model.Landmark
import com.camroam.roamcam.data.model.PassportStamp
import com.camroam.roamcam.data.model.StampSource
import com.camroam.roamcam.ui.RoamUiState
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoamScreen(
    roamState: RoamUiState,
    strings: AppStrings,
    onOpenPanorama: (Landmark?) -> Unit,
    onOpenEarth3d: () -> Unit,
    onOpenPassport: () -> Unit
) {
    val daily = roamState.dailyDiscovery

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
                                append(strings.exploreRoam1)
                            }
                            withStyle(SpanStyle(color = AppColors.Emerald, fontWeight = FontWeight.ExtraBold)) {
                                append(strings.exploreRoam2)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BigFeatureCard(
                colors = listOf(Color(0xFF0D2137), Color(0xFF1A3A55)),
                icon = Icons.AutoMirrored.Rounded._360,
                accentColor = AppColors.Cyan,
                badgeText = "360°",
                title = strings.streetView,
                subtitle = strings.streetViewSub,
                buttonText = strings.exploreMap,
                onClick = { onOpenPanorama(null) }
            )

            BigFeatureCard(
                colors = listOf(Color(0xFF0A1F3D), Color(0xFF152E50)),
                icon = Icons.Rounded.Public,
                accentColor = AppColors.Emerald,
                badgeText = "3D",
                title = strings.earth3d,
                subtitle = strings.earth3dSub,
                buttonText = strings.launchGlobe,
                onClick = onOpenEarth3d
            )

            if (daily != null) {
                GlassCard(onClick = { onOpenPanorama(daily) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = daily.thumbnailUrl,
                            contentDescription = daily.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.SurfaceLight)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AppColors.Emerald.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(strings.dailyDiscovery, color = AppColors.Emerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(daily.name, color = AppColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("${daily.city}, ${daily.country}", color = AppColors.TextSecondary, fontSize = 12.sp)
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(14.dp))
                    }
                }
            }

            GlassCard(onClick = onOpenPassport, contentPadding = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(AppColors.PurpleGlow.copy(alpha = 0.85f), AppColors.Cyan.copy(alpha = 0.65f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Book, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.landmarkPassport, color = AppColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("${roamState.stamps.size} ${strings.stampsCollectedSuffix}", color = AppColors.TextSecondary, fontSize = 13.sp)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun BigFeatureCard(
    colors: List<Color>,
    icon: ImageVector,
    accentColor: Color,
    badgeText: String,
    title: String,
    subtitle: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 152.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors))
            .border(1.dp, AppColors.BorderSubtle, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .align(Alignment.TopEnd)
                .offset(x = 20.dp, y = (-20).dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.08f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.18f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(badgeText, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(title, color = AppColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = AppColors.TextSecondary, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(buttonText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Icon(icon, contentDescription = null, tint = accentColor.copy(alpha = 0.7f), modifier = Modifier.size(60.dp))
        }
    }
}

private data class GlobeCity(val name: String, val lat: Double, val lng: Double, val emoji: String, val country: String)

private val GLOBE_CITIES = listOf(
    GlobeCity("Tokyo", 35.6, 139.7, "🗼", "Japan"),
    GlobeCity("New York", 40.7, -74.0, "🗽", "United States"),
    GlobeCity("Paris", 48.8, 2.3, "🥐", "France"),
    GlobeCity("Sydney", -33.9, 151.2, "🦘", "Australia"),
    GlobeCity("Da Nang", 16.0, 108.2, "🐉", "Vietnam"),
    GlobeCity("Dubai", 25.2, 55.3, "🏙️", "UAE"),
    GlobeCity("London", 51.5, -0.1, "👑", "United Kingdom"),
    GlobeCity("Rio", -22.9, -43.2, "🏖️", "Brazil")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Earth3dScreen(
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenWebcamMap: () -> Unit
) {
    val context = LocalContext.current
    var manualAngle by remember { mutableFloatStateOf(0f) }
    var selectedCity by remember { mutableStateOf<GlobeCity?>(null) }

    val transition = rememberInfiniteTransition(label = "earth_spin")
    val autoAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(32_000, easing = LinearEasing)),
        label = "earth_rot"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "earth_glow"
    )

    Scaffold(
        containerColor = Color(0xFF040810),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text(strings.earth3d, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(strings.tapCityExplore, color = AppColors.TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(22.dp))

            val totalAngle = autoAngle + manualAngle
            Box(
                modifier = Modifier
                    .size(290.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            manualAngle += dragAmount.x * 0.01f
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = min(cx, cy) - 16f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(AppColors.Cyan.copy(alpha = 0.16f + 0.06f * glowPulse), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = radius + 24f
                        ),
                        radius = radius + 24f,
                        center = Offset(cx, cy)
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF1A4B6E), Color(0xFF0A2740), Color(0xFF050E1A)),
                            center = Offset(cx - radius * 0.3f, cy - radius * 0.3f),
                            radius = radius * 1.3f
                        ),
                        radius = radius,
                        center = Offset(cx, cy)
                    )

                    val gridColor = AppColors.Cyan.copy(alpha = 0.14f)
                    for (lat in -60..60 step 30) {
                        val latRad = lat * PI / 180.0
                        val y = cy + (radius * sin(latRad)).toFloat()
                        val r2 = (radius * cos(latRad)).toFloat()
                        if (r2 > 0) {
                            drawOval(
                                color = gridColor,
                                topLeft = Offset(cx - r2, y - r2 * 0.175f),
                                size = Size(r2 * 2f, r2 * 0.35f),
                                style = Stroke(width = 1.5f)
                            )
                        }
                    }

                    for (lng in 0 until 360 step 30) {
                        val a = (lng * PI / 180.0) + totalAngle
                        val xA = cx + (radius * sin(a)).toFloat()
                        val xB = cx - (radius * sin(a)).toFloat()
                        drawLine(gridColor, Offset(xA, cy - radius), Offset(xB, cy + radius), strokeWidth = 1.2f)
                    }

                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                AppColors.Cyan.copy(alpha = 0.35f),
                                Color.Transparent,
                                AppColors.Emerald.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        ),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 10f)
                    )
                }

                // Interactive projected city pins
                val density = LocalDensity.current
                val boxPx = with(density) { 290.dp.toPx() }
                val cx = boxPx / 2f
                val cy = boxPx / 2f
                val radius = min(cx, cy) - 16f

                GLOBE_CITIES.forEach { city ->
                    val lngRad = (city.lng * PI / 180.0) + totalAngle
                    val latRad = city.lat * PI / 180.0
                    val x = cx + (radius * cos(latRad) * sin(lngRad)).toFloat()
                    val y = cy - (radius * sin(latRad)).toFloat()
                    val z = (cos(latRad) * cos(lngRad)).toFloat()
                    if (z > 0.1f) {
                        val xDp = with(density) { (x - 18f).toDp() }
                        val yDp = with(density) { (y - 18f).toDp() }
                        Box(
                            modifier = Modifier
                                .offset(x = xDp, y = yDp)
                                .clip(CircleShape)
                                .background(AppColors.SurfaceCard.copy(alpha = 0.85f * z.coerceIn(0.4f, 1f)))
                                .border(1.dp, AppColors.Cyan.copy(alpha = z.coerceIn(0.3f, 1f)), CircleShape)
                                .clickable { selectedCity = city }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(city.emoji, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(GLOBE_CITIES, key = { it.name }) { city ->
                    Surface(
                        onClick = {
                            manualAngle = (city.lng * PI / 180.0).toFloat()
                            selectedCity = city
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = AppColors.SurfaceCard,
                        border = BorderStroke(1.dp, AppColors.BorderSubtle),
                        modifier = Modifier.width(92.dp).height(96.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(city.emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(city.name, color = AppColors.TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    selectedCity?.let { city ->
        ModalBottomSheet(
            onDismissRequest = { selectedCity = null },
            containerColor = AppColors.SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(city.emoji, fontSize = 34.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(city.name, color = AppColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("${city.country} • ${CoordFormatter.format(city.lat, city.lng, decimals = 1)}", color = AppColors.TextSecondary, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            selectedCity = null
                            onOpenWebcamMap()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exploreWebcams, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            selectedCity = null
                            ExternalLinks.openGoogleMaps(context, city.lat, city.lng)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AppColors.BorderSubtle)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.openInGoogleMaps, color = Color.White, fontSize = 12.5.sp)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Panorama360Screen(
    initialLandmark: Landmark?,
    landmarks: List<Landmark>,
    strings: AppStrings,
    onUnlockStamp: (Landmark, StampSource) -> Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var current by remember(initialLandmark, landmarks) {
        mutableStateOf(initialLandmark ?: landmarks.firstOrNull())
    }
    var yawOffset by remember { mutableFloatStateOf(0f) }
    var pitchOffset by remember { mutableFloatStateOf(0f) }
    var gyroEnabled by remember { mutableStateOf(true) }
    var showHint by remember { mutableStateOf(true) }

    LaunchedEffect(current?.id) {
        val lm = current ?: return@LaunchedEffect
        val isNew = onUnlockStamp(lm, StampSource.roam360)
        if (isNew) {
            Toast.makeText(context, "🏆 ${strings.collectedStampPrefix} ${lm.name}", Toast.LENGTH_SHORT).show()
        }
        showHint = true
        delay(3500L)
        showHint = false
    }

    // Gyroscope tilt-to-pan for 360° immersion
    DisposableEffect(gyroEnabled) {
        if (!gyroEnabled) return@DisposableEffect onDispose {}
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gyro = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                yawOffset = (yawOffset - event.values[1] * 8f).coerceIn(-600f, 600f)
                pitchOffset = (pitchOffset + event.values[0] * 5f).coerceIn(-160f, 160f)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (gyro != null) {
            sm.registerListener(listener, gyro, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose { sm.unregisterListener(listener) }
    }

    val active = current
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {},
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { gyroEnabled = !gyroEnabled },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            Icons.Rounded.ScreenRotation,
                            contentDescription = if (gyroEnabled) strings.gyroOn else strings.gyroOff,
                            tint = if (gyroEnabled) AppColors.Cyan else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (active != null) {
                        IconButton(
                            onClick = { ExternalLinks.openGoogleMaps(context, active.latitude, active.longitude) },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            )
        }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        yawOffset = (yawOffset + drag.x).coerceIn(-900f, 900f)
                        pitchOffset = (pitchOffset + drag.y * 0.5f).coerceIn(-180f, 180f)
                    }
                }
        ) {
            if (active != null) {
                val url = active.panorama360Url.ifBlank { active.thumbnailUrl }
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val density = LocalDensity.current
                    val maxTransX = with(density) { (maxWidth * 0.28f).toPx() }
                    val maxTransY = with(density) { (maxHeight * 0.22f).toPx() }
                    AsyncImage(
                        model = url,
                        contentDescription = active.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = 1.6f,
                                scaleY = 1.6f,
                                translationX = (yawOffset * 0.8f).coerceIn(-maxTransX, maxTransX),
                                translationY = (pitchOffset * 0.6f).coerceIn(-maxTransY, maxTransY)
                            )
                    )
                }
            }

            AnimatedVisibility(
                visible = showHint,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 104.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.dp, AppColors.Cyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.swipeExplore360, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (active != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.94f))))
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(active.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${active.city}, ${active.country}", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.Cyan.copy(alpha = 0.2f))
                                .border(1.dp, AppColors.Cyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded._360, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.view360, color = AppColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    if (active.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(active.description, color = Color.White.copy(alpha = 0.68f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(landmarks, key = { it.id }) { lm ->
                            val isSel = lm.id == active.id
                            Box(
                                modifier = Modifier
                                    .width(84.dp)
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSel) 2.5.dp else 1.dp,
                                        color = if (isSel) AppColors.Cyan else Color.White.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        current = lm
                                        yawOffset = 0f
                                        pitchOffset = 0f
                                    }
                            ) {
                                AsyncImage(
                                    model = lm.thumbnailUrl,
                                    contentDescription = lm.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(if (isSel) AppColors.Cyan.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.28f))
                                )
                                Text(
                                    text = lm.name,
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                )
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
fun PassportScreen(
    stamps: List<PassportStamp>,
    strings: AppStrings,
    onBack: () -> Unit,
    onExplore360: () -> Unit
) {
    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = AppColors.TextPrimary, fontWeight = FontWeight.Bold)) {
                                append(strings.landmarkPassport)
                            }
                        },
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (stamps.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("📖", fontSize = 58.sp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(strings.emptyPassportTitle, color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.emptyPassportBody, color = AppColors.TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onExplore360,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded._360, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.explore360, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(stamps, key = { it.landmarkId }) { stamp ->
                    StampCard(stamp)
                }
            }
        }
    }
}

@Composable
private fun StampCard(stamp: PassportStamp) {
    val sourceEmoji = when (stamp.source) {
        StampSource.liveWebcamView -> "📡"
        StampSource.gpsCameraCapture -> "📸"
        StampSource.roam360 -> "🌐"
        StampSource.manualDiscovery -> "🔎"
    }
    val dateLabel = remember(stamp.unlockedAtEpochMs) {
        Instant.ofEpochMilli(stamp.unlockedAtEpochMs)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("d/M/yyyy"))
    }

    Surface(
        modifier = Modifier.heightIn(min = 180.dp),
        shape = RoundedCornerShape(20.dp),
        color = AppColors.SurfaceCard,
        border = BorderStroke(1.5.dp, AppColors.Cyan.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(AppColors.SurfaceCard, AppColors.SurfaceLight)))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(AppColors.Cyan.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(sourceEmoji, fontSize = 24.sp)
            }
            Column {
                Text(stamp.title, color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(stamp.city, color = AppColors.TextSecondary, fontSize = 12.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(dateLabel, color = AppColors.TextMuted, fontSize = 10.5.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Emerald.copy(alpha = 0.15f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text("×${stamp.visitCount}", color = AppColors.Emerald, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}
