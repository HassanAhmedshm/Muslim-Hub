package com.muslimhub.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ButtonDefaults
import com.muslimhub.app.ui.icons.AppIcons
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import com.muslimhub.app.MainActivity
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.service.AdhanPlaybackService
import com.muslimhub.app.ui.azkar.AzkarDetailScreen
import com.muslimhub.app.ui.azkar.AzkarListScreen
import com.muslimhub.app.ui.components.AccessibleNavTab
import com.muslimhub.app.ui.components.MuslimHubBottomBar
import com.muslimhub.app.ui.hadith.HadithDetailScreen
import com.muslimhub.app.ui.hadith.HadithListScreen
import com.muslimhub.app.ui.home.HomeScreen
import com.muslimhub.app.ui.library.IslamicLibraryScreen
import com.muslimhub.app.ui.qiblah.QiblahScreen
import com.muslimhub.app.ui.settings.AdhanLibraryScreen
import com.muslimhub.app.ui.settings.CityPickerScreen
import com.muslimhub.app.ui.settings.SettingsScreen
import com.muslimhub.app.ui.tasbih.TasbihScreen

object Routes {
    const val HOME = "home"
    const val AZKAR = "azkar"
    const val AZKAR_DETAIL = "azkar/{categoryId}"
    const val AZKAR_FAVORITES = "azkar_favorites"
    const val HADITH = "hadith"
    const val HADITH_DETAIL = "hadith/{hadithId}"
    const val QIBLAH = "qiblah"
    const val TASBIH = "tasbih"
    const val SETTINGS = "settings"
    const val SETTINGS_PATTERN = "settings?focusAdhan={focusAdhan}"
    const val ADHAN_LIBRARY = "adhan_library"
    const val ADHAN_LIBRARY_PATTERN = "adhan_library?type={type}"
    const val CITY_PICKER = "city_picker"
    const val ISLAMIC_LIBRARY = "islamic_library"

    fun azkarDetail(categoryId: Int) = "azkar/$categoryId"
    fun hadithDetail(hadithId: String) = "hadith/$hadithId"
    fun adhanSettings() = "settings?focusAdhan=true"
    fun adhanLibrary(isFajr: Boolean) = "adhan_library?type=${if (isFajr) "fajr" else "regular"}"
}

@Composable
fun MuslimHubApp(
    container: AppContainer,
    settings: UserSettings,
    deepLinkRequest: MainActivity.DeepLinkRequest?,
    onConsumeDeepLink: () -> Unit
) {
    val navController = rememberNavController()
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val playbackState by AdhanPlaybackService.playbackState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    val navTabs = listOf(
        AccessibleNavTab(Routes.HOME, AppIcons.AccessTime, strings.navPrayer),
        AccessibleNavTab(Routes.AZKAR, AppIcons.AutoStories, strings.navAzkhar),
        AccessibleNavTab(Routes.HADITH, AppIcons.MenuBook, strings.navHadith),
        AccessibleNavTab(Routes.QIBLAH, AppIcons.Explore, strings.navQiblah),
        AccessibleNavTab(Routes.TASBIH, AppIcons.TouchApp, strings.navTasbih)
    )
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { navTabs.size })

    val switchToTab: (String) -> Unit = { route ->
        val targetIndex = navTabs.indexOfFirst { it.route == route }
        if (targetIndex >= 0) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(targetIndex)
            }
        }
    }

    LaunchedEffect(deepLinkRequest?.token) {
        val req = deepLinkRequest ?: return@LaunchedEffect
        when (req.destination) {
            MainActivity.DEST_HOME -> {
                navController.popBackStack(Routes.HOME, inclusive = false)
                pagerState.scrollToPage(0)
            }
            MainActivity.DEST_AZKAR -> {
                navController.popBackStack(Routes.HOME, inclusive = false)
                pagerState.scrollToPage(1)
            }
            MainActivity.DEST_HADITH_DETAIL -> {
                val id = req.hadithId
                if (!id.isNullOrBlank()) {
                    navController.navigate(Routes.hadithDetail(id)) { launchSingleTop = true }
                } else {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                    pagerState.scrollToPage(2)
                }
            }
        }
        onConsumeDeepLink()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val showBottomBar = currentDest?.route == Routes.HOME
    val selectedRoute = navTabs.getOrNull(pagerState.targetPage)?.route ?: Routes.HOME

    BackHandler(enabled = showBottomBar && pagerState.currentPage != 0) {
        coroutineScope.launch {
            pagerState.animateScrollToPage(0)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                MuslimHubBottomBar(
                    tabs = navTabs,
                    selectedRoute = selectedRoute,
                    settings = settings,
                    onSelectTab = switchToTab,
                    pageOffsetProvider = {
                        (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                            .coerceIn(0f, (navTabs.size - 1).toFloat())
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(visible = playbackState.isPlaying) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = AppIcons.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            val prayerTitle = playbackState.prayerType?.localizedName(settings.language).orEmpty()
                            Text(
                                text = "${strings.adhanPlayingBanner}${if (prayerTitle.isNotBlank()) " — $prayerTitle" else ""}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        FilledTonalButton(
                            onClick = { AdhanPlaybackService.stopAdhan(context) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(AppIcons.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.stopAdhan, maxLines = 1)
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME
                ) {
                    composable(Routes.HOME) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when (page) {
                                0 -> HomeScreen(
                                    container = container,
                                    settings = settings,
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                    onOpenAdhanSettings = { navController.navigate(Routes.adhanSettings()) },
                                    onOpenCityPicker = { navController.navigate(Routes.CITY_PICKER) },
                                    onOpenAzkarCategory = { id -> navController.navigate(Routes.azkarDetail(id)) },
                                    onOpenHadithDetail = { id -> navController.navigate(Routes.hadithDetail(id)) },
                                    onOpenQiblah = { switchToTab(Routes.QIBLAH) },
                                    onOpenTasbih = { switchToTab(Routes.TASBIH) },
                                    onOpenIslamicLibrary = { navController.navigate(Routes.ISLAMIC_LIBRARY) }
                                )
                                1 -> AzkarListScreen(
                                    container = container,
                                    settings = settings,
                                    onOpenCategory = { id -> navController.navigate(Routes.azkarDetail(id)) },
                                    onOpenFavorites = { navController.navigate(Routes.AZKAR_FAVORITES) }
                                )
                                2 -> HadithListScreen(
                                    container = container,
                                    settings = settings,
                                    onOpenHadith = { id -> navController.navigate(Routes.hadithDetail(id)) },
                                    onOpenIslamicLibrary = { navController.navigate(Routes.ISLAMIC_LIBRARY) }
                                )
                                3 -> QiblahScreen(
                                    settings = settings,
                                    onOpenCityPicker = { navController.navigate(Routes.CITY_PICKER) }
                                )
                                4 -> TasbihScreen(
                                    container = container,
                                    settings = settings
                                )
                            }
                        }
                    }
                    composable(
                        route = Routes.AZKAR_DETAIL,
                        arguments = listOf(navArgument("categoryId") { type = NavType.IntType })
                    ) { backStack ->
                        val catId = backStack.arguments?.getInt("categoryId") ?: 27
                        AzkarDetailScreen(
                            container = container,
                            settings = settings,
                            categoryId = catId,
                            favoritesOnly = false,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.AZKAR_FAVORITES) {
                        AzkarDetailScreen(
                            container = container,
                            settings = settings,
                            categoryId = -1,
                            favoritesOnly = true,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.ISLAMIC_LIBRARY) {
                        IslamicLibraryScreen(
                            container = container,
                            settings = settings,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = Routes.HADITH_DETAIL,
                        arguments = listOf(navArgument("hadithId") { type = NavType.StringType })
                    ) { backStack ->
                        val hadithId = backStack.arguments?.getString("hadithId") ?: ""
                        HadithDetailScreen(
                            container = container,
                            settings = settings,
                            hadithId = hadithId,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = Routes.SETTINGS_PATTERN,
                        arguments = listOf(
                            navArgument("focusAdhan") {
                                type = NavType.BoolType
                                defaultValue = false
                            }
                        )
                    ) { backStack ->
                        SettingsScreen(
                            container = container,
                            settings = settings,
                            focusAdhanSection = backStack.arguments?.getBoolean("focusAdhan") ?: false,
                            onBack = { navController.popBackStack() },
                            onOpenRegularAdhanLibrary = { navController.navigate(Routes.adhanLibrary(isFajr = false)) },
                            onOpenFajrAdhanLibrary = { navController.navigate(Routes.adhanLibrary(isFajr = true)) },
                            onOpenCityPicker = { navController.navigate(Routes.CITY_PICKER) }
                        )
                    }
                    composable(
                        route = Routes.ADHAN_LIBRARY_PATTERN,
                        arguments = listOf(
                            navArgument("type") {
                                type = NavType.StringType
                                defaultValue = "regular"
                            }
                        )
                    ) { backStack ->
                        val isFajrMode = backStack.arguments?.getString("type") == "fajr"
                        AdhanLibraryScreen(
                            container = container,
                            settings = settings,
                            isFajrMode = isFajrMode,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.CITY_PICKER) {
                        CityPickerScreen(
                            container = container,
                            settings = settings,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
