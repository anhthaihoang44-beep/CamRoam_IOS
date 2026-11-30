package com.camroam.roamcam.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.camroam.roamcam.core.i18n.AppStringsProvider
import com.camroam.roamcam.core.theme.AppColors
import com.camroam.roamcam.features.live.GlobalMapScreen
import com.camroam.roamcam.features.live.LiveScreen
import com.camroam.roamcam.features.live.WebcamPlayerScreen
import com.camroam.roamcam.features.roam.Earth3dScreen
import com.camroam.roamcam.features.roam.Panorama360Screen
import com.camroam.roamcam.features.roam.PassportScreen
import com.camroam.roamcam.features.roam.RoamScreen
import com.camroam.roamcam.features.settings.PrivacyScreen
import com.camroam.roamcam.features.settings.SettingsScreen
import com.camroam.roamcam.features.tools.CompassScreen
import com.camroam.roamcam.features.tools.DistanceScreen
import com.camroam.roamcam.features.tools.GpsCameraScreen
import com.camroam.roamcam.features.tools.PhotoHistoryScreen
import com.camroam.roamcam.features.tools.ToolsScreen
import com.camroam.roamcam.features.tools.TrafficMapScreen

private object Routes {
    const val LIVE = "live"
    const val ROAM = "roam"
    const val TOOLS = "tools"
    const val MAP_WEBCAMS = "map_webcams"
    const val LIVE_PLAYER = "live_player"
    const val PANORAMA = "panorama"
    const val EARTH_3D = "earth3d"
    const val PASSPORT = "passport"
    const val GPS_CAMERA = "gps_camera"
    const val PHOTO_HISTORY = "photo_history"
    const val COMPASS = "compass"
    const val DISTANCE = "distance"
    const val TRAFFIC = "traffic"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
}

@Composable
fun RoamNavHost(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val roamState by viewModel.roamState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val useMiles by viewModel.useMiles.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val photoHistory by viewModel.photoHistory.collectAsStateWithLifecycle()

    val strings = AppStringsProvider.get(language)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.LIVE, Routes.ROAM, Routes.TOOLS)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            NavHost(navController = navController, startDestination = Routes.LIVE) {
                composable(Routes.LIVE) {
                    LiveScreen(
                        liveState = liveState,
                        favoriteIds = favoriteIds,
                        strings = strings,
                        onRequestLocationRefresh = { viewModel.refreshNearbyFromGps() },
                        onRetry = { viewModel.loadAll() },
                        onSelectCategory = { viewModel.selectCategory(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onOpenMap = { navController.navigate(Routes.MAP_WEBCAMS) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenWebcam = { cam -> navController.navigate("${Routes.LIVE_PLAYER}/${cam.id}") }
                    )
                }

                composable(Routes.ROAM) {
                    RoamScreen(
                        roamState = roamState,
                        strings = strings,
                        onOpenPanorama = { lm ->
                            val id = lm?.id ?: "default"
                            navController.navigate("${Routes.PANORAMA}/$id")
                        },
                        onOpenEarth3d = { navController.navigate(Routes.EARTH_3D) },
                        onOpenPassport = { navController.navigate(Routes.PASSPORT) }
                    )
                }

                composable(Routes.TOOLS) {
                    ToolsScreen(
                        strings = strings,
                        onOpenTraffic = { navController.navigate(Routes.TRAFFIC) },
                        onOpenGpsCamera = { navController.navigate(Routes.GPS_CAMERA) },
                        onOpenCompass = { navController.navigate(Routes.COMPASS) },
                        onOpenDistance = { navController.navigate(Routes.DISTANCE) },
                        onOpenPhotoHistory = { navController.navigate(Routes.PHOTO_HISTORY) }
                    )
                }

                composable(Routes.MAP_WEBCAMS) {
                    GlobalMapScreen(
                        webcams = liveState.allWebcams,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onOpenWebcam = { cam -> navController.navigate("${Routes.LIVE_PLAYER}/${cam.id}") }
                    )
                }

                composable(
                    route = "${Routes.LIVE_PLAYER}/{webcamId}",
                    arguments = listOf(navArgument("webcamId") { type = NavType.StringType })
                ) { entry ->
                    val camId = entry.arguments?.getString("webcamId")
                    val cam = viewModel.findWebcamById(camId)
                    if (cam != null) {
                        WebcamPlayerScreen(
                            initialWebcam = cam,
                            allWebcams = liveState.allWebcams,
                            favoriteIds = favoriteIds,
                            strings = strings,
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(
                    route = "${Routes.PANORAMA}/{landmarkId}",
                    arguments = listOf(navArgument("landmarkId") { type = NavType.StringType })
                ) { entry ->
                    val lmId = entry.arguments?.getString("landmarkId")
                    val lm = if (lmId == "default") null else viewModel.findLandmarkById(lmId)
                    Panorama360Screen(
                        initialLandmark = lm,
                        landmarks = roamState.landmarks,
                        strings = strings,
                        onUnlockStamp = { landmark, source -> viewModel.unlockStamp(landmark, source) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.EARTH_3D) {
                    Earth3dScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onOpenWebcamMap = { navController.navigate(Routes.MAP_WEBCAMS) }
                    )
                }

                composable(Routes.PASSPORT) {
                    PassportScreen(
                        stamps = roamState.stamps,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onExplore360 = { navController.navigate("${Routes.PANORAMA}/default") }
                    )
                }

                composable(Routes.GPS_CAMERA) {
                    GpsCameraScreen(
                        strings = strings,
                        onPhotoSaved = { viewModel.savePhotoRecord(it) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PHOTO_HISTORY) {
                    PhotoHistoryScreen(
                        photos = photoHistory,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onOpenCamera = { navController.navigate(Routes.GPS_CAMERA) }
                    )
                }

                composable(Routes.COMPASS) {
                    CompassScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.DISTANCE) {
                    DistanceScreen(
                        defaultInMiles = useMiles,
                        strings = strings,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.TRAFFIC) {
                    TrafficMapScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        language = language,
                        useMiles = useMiles,
                        strings = strings,
                        onLanguageChange = { viewModel.setLanguage(it) },
                        onUseMilesChange = { viewModel.setUseMiles(it) },
                        onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PRIVACY) {
                    PrivacyScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        if (showBottomBar) {
            NavigationBar(containerColor = AppColors.Surface) {
                val tabs = listOf(
                    Triple(Routes.LIVE, strings.tabLive, Icons.Rounded.Videocam to Icons.Outlined.Videocam),
                    Triple(Routes.ROAM, strings.tabRoam, Icons.Rounded.Explore to Icons.Outlined.Explore),
                    Triple(Routes.TOOLS, strings.tabTools, Icons.Rounded.Construction to Icons.Outlined.Construction)
                )
                tabs.forEach { (route, label, icons) ->
                    val selected = currentRoute == route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) icons.first else icons.second,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AppColors.Cyan,
                            selectedTextColor = AppColors.Cyan,
                            unselectedIconColor = AppColors.TextSecondary,
                            unselectedTextColor = AppColors.TextSecondary,
                            indicatorColor = AppColors.Cyan.copy(alpha = 0.18f)
                        )
                    )
                }
            }
        }
    }
}
