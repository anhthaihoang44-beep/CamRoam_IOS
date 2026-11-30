package com.camroam.roamcam.features.live

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.camroam.roamcam.core.i18n.AppStrings
import com.camroam.roamcam.core.services.ExternalLinks
import com.camroam.roamcam.core.services.GpsPhotoManager
import com.camroam.roamcam.core.services.LocationHelper
import com.camroam.roamcam.core.theme.AppColors
import com.camroam.roamcam.core.utils.CoordFormatter
import com.camroam.roamcam.core.widgets.CategoryChipsRow
import com.camroam.roamcam.core.widgets.ErrorRetryView
import com.camroam.roamcam.core.widgets.HotBadge
import com.camroam.roamcam.core.widgets.LiveBadge
import com.camroam.roamcam.core.widgets.SkeletonLoader
import com.camroam.roamcam.data.model.Webcam
import com.camroam.roamcam.ui.LiveFeedUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private val CATEGORIES = listOf("All", "Skyline", "Beach", "Traffic", "Historic", "Mountain", "Nature")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScreen(
    liveState: LiveFeedUiState,
    favoriteIds: Set<String>,
    strings: AppStrings,
    onRequestLocationRefresh: () -> Unit,
    onRetry: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenMap: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWebcam: (Webcam) -> Unit
) {
    val context = LocalContext.current
    val locPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onRequestLocationRefresh()
    }

    LaunchedEffect(Unit) {
        if (LocationHelper.hasLocationPermission(context)) {
            onRequestLocationRefresh()
        } else {
            locPermLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(AppColors.CyanGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.TravelExplore,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            buildAnnotatedString {
                                withStyle(SpanStyle(color = AppColors.TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                                    append("Roam")
                                }
                                withStyle(SpanStyle(color = AppColors.Cyan, fontWeight = FontWeight.ExtraBold)) {
                                    append("Cam")
                                }
                            },
                            fontSize = 22.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = strings.settingsTitle, tint = AppColors.TextPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            liveState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    SkeletonLoader(height = 185.dp, cornerRadius = 24.dp)
                    SkeletonLoader(height = 28.dp, cornerRadius = 10.dp)
                    SkeletonLoader(height = 180.dp, cornerRadius = 20.dp)
                    SkeletonLoader(height = 180.dp, cornerRadius = 20.dp)
                }
            }
            liveState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorRetryView(
                        message = liveState.errorMessage,
                        retryLabel = strings.retry,
                        onRetry = onRetry
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp)
                ) {
                    HeroGlobeBanner(strings = strings, onExploreMap = onOpenMap)

                    Spacer(modifier = Modifier.height(14.dp))
                    SectionHeader(title = strings.liveWorldwide, seeAllLabel = strings.seeAll, onSeeAll = onOpenMap)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(liveState.allWebcams.take(15), key = { it.id }) { cam ->
                            WebcamCard(
                                webcam = cam,
                                isFavorite = favoriteIds.contains(cam.id),
                                onToggleFavorite = { onToggleFavorite(cam.id) },
                                onClick = { onOpenWebcam(cam) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    SectionHeader(title = strings.liveNearYou, seeAllLabel = strings.seeAll, onSeeAll = onOpenMap)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(liveState.nearbyWebcams, key = { "near_${it.id}" }) { cam ->
                            WebcamCard(
                                webcam = cam,
                                isFavorite = favoriteIds.contains(cam.id),
                                onToggleFavorite = { onToggleFavorite(cam.id) },
                                onClick = { onOpenWebcam(cam) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = strings.exploreCategories,
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CategoryChipsRow(
                        categories = CATEGORIES,
                        selectedCategory = liveState.selectedCategory,
                        onSelect = onSelectCategory
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(liveState.filteredWebcams, key = { "cat_${it.id}" }) { cam ->
                            WebcamCard(
                                webcam = cam,
                                isFavorite = favoriteIds.contains(cam.id),
                                onToggleFavorite = { onToggleFavorite(cam.id) },
                                onClick = { onOpenWebcam(cam) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroGlobeBanner(strings: AppStrings, onExploreMap: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "hero_globe")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing)),
        label = "hero_angle"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0F1E36), Color(0xFF0A1324))
                )
            )
            .border(1.2.dp, AppColors.Cyan.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiveBadge(compact = true, fontSize = 10.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Cyan.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        strings.liveHeroBadge,
                        color = AppColors.Cyan,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = AppColors.TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                        append(strings.liveHeroTitle1)
                    }
                    withStyle(SpanStyle(color = AppColors.Cyan, fontWeight = FontWeight.ExtraBold)) {
                        append(strings.liveHeroTitle2)
                    }
                },
                fontSize = 21.sp,
                lineHeight = 25.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.liveHeroSubtitle,
                color = AppColors.TextSecondary,
                fontSize = 12.5.sp,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onExploreMap,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.exploreMap, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            }
        }

        Box(
            modifier = Modifier
                .size(104.dp)
                .rotate(angle),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AppColors.Cyan.copy(alpha = 0.30f),
                                AppColors.PurpleGlow.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF0D253F), Color(0xFF144D6B))))
                    .border(1.5.dp, AppColors.Cyan.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(46.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, seeAllLabel: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        TextButton(onClick = onSeeAll) {
            Text(seeAllLabel, color = AppColors.Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(2.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(12.dp))
        }
    }
}

@Composable
fun WebcamCard(
    webcam: Webcam,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(220.dp)
            .height(190.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = AppColors.SurfaceCard,
        border = BorderStroke(1.dp, AppColors.BorderSubtle)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AsyncImage(
                    model = webcam.thumbnailUrl,
                    contentDescription = webcam.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, AppColors.SurfaceCard.copy(alpha = 0.92f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    LiveBadge(compact = true, fontSize = 9.5.sp)
                    if (webcam.isHot) HotBadge(fontSize = 9.5.sp)
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) AppColors.LiveRed else Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                Text(
                    text = webcam.title,
                    color = AppColors.TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${webcam.city}, ${webcam.country}",
                        color = AppColors.TextSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalMapScreen(
    webcams: List<Webcam>,
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenWebcam: (Webcam) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var selected by remember { mutableStateOf<Webcam?>(null) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(2.5)
            controller.setCenter(OsmGeoPoint(20.0, 0.0))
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

    LaunchedEffect(webcams, selected) {
        mapView.overlays.clear()
        webcams.forEach { cam ->
            val isSel = selected?.id == cam.id
            val marker = Marker(mapView).apply {
                position = OsmGeoPoint(cam.latitude, cam.longitude)
                title = "${cam.title} • ${cam.city}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = createPinDrawable(context, isSelected = isSel)
                setOnMarkerClickListener { _, _ ->
                    selected = cam
                    mapView.controller.animateTo(OsmGeoPoint(cam.latitude, cam.longitude), 7.5, 500L)
                    true
                }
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
                title = { Text(strings.globalStreetWebcams, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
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
        ) {
            Box(modifier = Modifier.weight(1f)) {
                AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
                selected?.let { cam ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(12.dp)
                            .fillMaxWidth(),
                        color = AppColors.SurfaceCard.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, AppColors.Cyan.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = cam.thumbnailUrl,
                                contentDescription = cam.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cam.title, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${cam.city}, ${cam.country}", color = AppColors.TextSecondary, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onOpenWebcam(cam) },
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(strings.openPlayer, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Surface)
                    .padding(vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AppColors.LiveRed))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${webcams.size} ${strings.activeFeeds}", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(webcams, key = { it.id }) { cam ->
                        val isSel = selected?.id == cam.id
                        Box(
                            modifier = Modifier
                                .width(136.dp)
                                .height(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isSel) 2.dp else 1.dp,
                                    color = if (isSel) AppColors.Cyan else AppColors.BorderSubtle,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    selected = cam
                                    mapView.controller.animateTo(OsmGeoPoint(cam.latitude, cam.longitude), 7.5, 500L)
                                }
                        ) {
                            AsyncImage(
                                model = cam.thumbnailUrl,
                                contentDescription = cam.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f))
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                            ) {
                                Text(cam.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(cam.city, color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun createPinDrawable(context: android.content.Context, isSelected: Boolean): BitmapDrawable {
    val size = if (isSelected) 54 else 38
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = size / 2f
    val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.argb(110, 0, 229, 255) else android.graphics.Color.argb(100, 255, 23, 68)
    }
    canvas.drawCircle(cx, cx, cx, glow)
    val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.rgb(0, 229, 255) else android.graphics.Color.rgb(255, 23, 68)
    }
    canvas.drawCircle(cx, cx, cx * 0.62f, core)
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = android.graphics.Color.WHITE
    }
    canvas.drawCircle(cx, cx, cx * 0.62f, border)
    return BitmapDrawable(context.resources, bmp)
}

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebcamPlayerScreen(
    initialWebcam: Webcam,
    allWebcams: List<Webcam>,
    favoriteIds: Set<String>,
    strings: AppStrings,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var currentCam by remember { mutableStateOf(initialWebcam) }
    var showInAppStream by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf(ZonedDateTime.now()) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val viewerCount = remember(currentCam.id) { 800 + (abs(currentCam.id.hashCode()) % 1400) }
    val isFav = favoriteIds.contains(currentCam.id)

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = ZonedDateTime.now()
            delay(1000L)
        }
    }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        zoomScale = (zoomScale * zoomChange).coerceIn(1f, 3.5f)
        panOffset = if (zoomScale > 1f) panOffset + panChange else Offset.Zero
    }

    val localTimeFormatted = remember(currentTime, currentCam.timezone) {
        runCatching {
            val zone = ZoneId.of(currentCam.timezone)
            val zoned = currentTime.withZoneSameInstant(zone)
            val hms = zoned.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            val offset = zoned.offset.id.let { if (it == "Z") "+0" else it }
            "$hms (UTC$offset)"
        }.getOrDefault("Live")
    }

    Scaffold(
        containerColor = Color(0xFF070B14),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF070B14)),
                title = { Text(currentCam.city, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleFavorite(currentCam.id) }) {
                        Icon(
                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFav) AppColors.LiveRed else Color.White
                        )
                    }
                    IconButton(onClick = {
                        ExternalLinks.shareText(
                            context,
                            "Watch live: ${currentCam.title} (${currentCam.city}, ${currentCam.country}) on RoamCam:\n${currentCam.streamUrl}",
                            strings.share
                        )
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = strings.share, tint = Color.White)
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
                .padding(bottom = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(255.dp)
                    .background(Color.Black)
                    .clip(RoundedCornerShape(0.dp))
            ) {
                if (showInAppStream && currentCam.streamUrl.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                webViewClient = WebViewClient()
                                loadUrl(currentCam.streamUrl)
                            }
                        },
                        update = { view ->
                            if (view.url != currentCam.streamUrl) {
                                view.loadUrl(currentCam.streamUrl)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { showInAppStream = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = Color.White)
                    }
                } else {
                    AsyncImage(
                        model = currentCam.thumbnailUrl,
                        contentDescription = currentCam.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = zoomScale,
                                scaleY = zoomScale,
                                translationX = panOffset.x,
                                translationY = panOffset.y
                            )
                            .transformable(transformState)
                            .pointerInput(Unit) {
                                detectTapGestures(onDoubleTap = {
                                    if (zoomScale > 1.2f) {
                                        zoomScale = 1f
                                        panOffset = Offset.Zero
                                    } else {
                                        zoomScale = 2.2f
                                    }
                                })
                            }
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiveBadge()
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$viewerCount ${strings.watchingSuffix}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("1080p HD • 60 FPS", color = AppColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                    }

                    Surface(
                        onClick = { showInAppStream = true },
                        modifier = Modifier.align(Alignment.Center),
                        shape = RoundedCornerShape(30.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        border = BorderStroke(1.5.dp, AppColors.Cyan)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.watchLiveStream, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(AppColors.Emerald))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "REC • $localTimeFormatted",
                            color = Color.White.copy(alpha = 0.8f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(strings.doubleTapHint, color = Color.White.copy(alpha = 0.45f), fontSize = 10.sp)
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiveBadge()
                    if (currentCam.isHot) {
                        Spacer(modifier = Modifier.width(8.dp))
                        HotBadge()
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppColors.Cyan.copy(alpha = 0.12f))
                            .border(1.dp, AppColors.Cyan.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(currentCam.category, color = AppColors.Cyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(currentCam.title, color = AppColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${currentCam.city}, ${currentCam.country}", color = AppColors.TextSecondary, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (!ExternalLinks.openUrl(context, currentCam.streamUrl)) {
                                Toast.makeText(context, strings.unableOpenStream, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1.15f),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(strings.watchLive, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val ok = GpsPhotoManager.saveRemoteImageSnapshot(context, currentCam.thumbnailUrl, currentCam.title)
                                Toast.makeText(
                                    context,
                                    if (ok) strings.snapshotSaved else strings.errorOccurred,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AppColors.BorderSubtle),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.snapshot, color = Color.White, fontSize = 12.sp, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { ExternalLinks.openGoogleMaps(context, currentCam.latitude, currentCam.longitude) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AppColors.BorderSubtle),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.map, color = Color.White, fontSize = 12.sp, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AppColors.SurfaceCard,
                    border = BorderStroke(1.dp, AppColors.BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SpecRow(Icons.Rounded.Schedule, strings.localTime, localTimeFormatted)
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 10.dp))
                        SpecRow(Icons.Rounded.Public, strings.gpsCoordinates, CoordFormatter.format(currentCam.latitude, currentCam.longitude))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 10.dp))
                        SpecRow(Icons.Rounded.CellTower, strings.cameraStatus, strings.onlineSignal, AppColors.Emerald)
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                Text(strings.featuredLiveWebcams, color = AppColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(allWebcams, key = { it.id }) { cam ->
                    val isCurr = cam.id == currentCam.id
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isCurr) 2.dp else 1.dp,
                                color = if (isCurr) AppColors.Cyan else AppColors.BorderSubtle,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                currentCam = cam
                                showInAppStream = false
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            }
                    ) {
                        AsyncImage(
                            model = cam.thumbnailUrl,
                            contentDescription = cam.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Text(cam.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(cam.city, color = Color.White.copy(alpha = 0.75f), fontSize = 9.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecRow(icon: ImageVector, label: String, value: String, valueColor: Color = AppColors.TextPrimary) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(label, color = AppColors.TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
