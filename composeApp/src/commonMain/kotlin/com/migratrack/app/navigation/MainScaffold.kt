package com.migratrack.app.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.migratrack.app.di.LocalAppGraph
import com.migratrack.app.feature.episode.EpisodeEditorScreen
import com.migratrack.app.feature.episode.EpisodeTarget
import com.migratrack.app.feature.episode.LeaveGuard
import com.migratrack.app.feature.export.ExportScreen
import com.migratrack.app.feature.insights.InsightsScreen
import com.migratrack.app.feature.legal.LegalDocument
import com.migratrack.app.feature.legal.LegalScreen
import com.migratrack.app.feature.log.LogEpisodeScreen
import com.migratrack.app.feature.onboarding.BaselineEditor
import com.migratrack.app.feature.settings.SettingsScreen
import com.migratrack.app.feature.summary.SummaryScreen
import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.episode_ended_banner
import com.migratrack.app.generated.resources.episode_saved_banner
import com.migratrack.app.ui.components.Banner
import com.migratrack.app.ui.components.LocalBottomBarInset
import com.migratrack.app.ui.components.LocalHostWindow
import com.migratrack.app.ui.components.Tab
import com.migratrack.app.ui.components.TabBar
import com.migratrack.app.ui.components.TabBarHeight
import com.migratrack.app.ui.components.TabRail
import com.migratrack.app.ui.components.TabRailWidth
import com.migratrack.app.ui.icons.Symbols
import com.migratrack.app.ui.stringResource
import com.migratrack.app.ui.theme.MtColors
import com.migratrack.domain.model.Episode
import com.migratrack.domain.model.EpisodeId
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

@Serializable
data object MainRoute

@Serializable
data object SettingsRoute

@Serializable
data class EditBaselineRoute(val step: Int)

/** [document] is a [LegalDocument] name; navigation on iOS has no built-in argument type for enums. */
@Serializable
data class LegalRoute(val document: String)

/** Edit Episode for [episodeId], or Log Episode on [date] (ISO) from the calendar. */
@Serializable
data class EpisodeRoute(val episodeId: String? = null, val date: String? = null) {
    fun target(): EpisodeTarget =
        episodeId?.let { EpisodeTarget.Edit(EpisodeId(it)) } ?: EpisodeTarget.NewOn(LocalDate.parse(requireNotNull(date)))
}

/**
 * Tabs with a shared push stack, as a UITabBarController hosting navigation controllers.
 * The tab bar floats over the NavHost, so a pushed screen slides in under it and the
 * system edge swipe pops it. Baseline editors hide the bar, like hidesBottomBarWhenPushed.
 */
@Composable
fun MainScaffold() {
    val navController = rememberNavController()
    val graph = LocalAppGraph.current
    val startScreen = graph.services.appInfo.startScreen
    var selectedTab by rememberSaveable { mutableStateOf(Tab.entries.firstOrNull { it.name == startScreen } ?: Tab.Summary) }
    var banner by remember { mutableStateOf<BannerMessage?>(null) }
    val leaveGuard = remember { LeaveGuard() }
    val scope = rememberCoroutineScope()
    val entry by navController.currentBackStackEntryAsState()
    val tabBarVisible = entry?.destination?.hasRoute<EditBaselineRoute>() != true

    LaunchedEffect(Unit) {
        if (startScreen == "Settings") navController.navigate(SettingsRoute)
    }

    LaunchedEffect(banner) {
        banner?.let {
            delay(if (it.onUndo == null) 2_500 else 6_000)
            banner = null
        }
    }

    TabFrame(
        selected = selectedTab,
        onSelect = { tab ->
            scope.launch {
                if (leaveGuard.confirm?.invoke() == false) return@launch
                selectedTab = tab
                navController.popBackStack(MainRoute, inclusive = false)
            }
        },
        tabBarVisible = tabBarVisible,
        banner = banner,
    ) {
        NavHost(navController, startDestination = MainRoute) {
            composable<MainRoute> { backStackEntry ->
                TabContent(
                    selected = selectedTab,
                    onSelect = { selectedTab = it },
                    openSettings = { navController.navigateFrom(backStackEntry, SettingsRoute) },
                    openLog = { selectedTab = Tab.Log },
                    openEpisode = { route -> navController.navigateFrom(backStackEntry, route) },
                    onEpisodeSaved = {
                        selectedTab = Tab.Summary
                        banner = BannerMessage(Res.string.episode_saved_banner)
                    },
                    onEpisodeEnded = { episode ->
                        banner = BannerMessage(Res.string.episode_ended_banner) {
                            banner = null
                            scope.launch { graph.reopenEpisode(episode) }
                        }
                    },
                )
            }
            composable<EpisodeRoute> { backStackEntry ->
                EpisodeEditorScreen(
                    target = backStackEntry.toRoute<EpisodeRoute>().target(),
                    onBack = { navController.popFrom(backStackEntry) },
                    onDone = { message ->
                        navController.popFrom(backStackEntry)
                        banner = BannerMessage(message)
                    },
                    leaveGuard = leaveGuard,
                )
            }
            composable<SettingsRoute> { backStackEntry ->
                SettingsScreen(
                    onBack = { navController.popFrom(backStackEntry) },
                    onEditBaseline = { step -> navController.navigateFrom(backStackEntry, EditBaselineRoute(step)) },
                    onOpenDocument = { document -> navController.navigateFrom(backStackEntry, LegalRoute(document.name)) },
                )
            }
            composable<LegalRoute> { backStackEntry ->
                LegalScreen(LegalDocument.valueOf(backStackEntry.toRoute<LegalRoute>().document), onBack = { navController.popFrom(backStackEntry) })
            }
            composable<EditBaselineRoute> { backStackEntry ->
                BaselineEditor(
                    step = backStackEntry.toRoute<EditBaselineRoute>().step,
                    onClose = { navController.popFrom(backStackEntry) },
                )
            }
        }
    }
}

/** A confirmation at the top of the screen. With [onUndo], it has an Undo button and stays longer. */
internal class BannerMessage(val text: StringResource, val onUndo: (() -> Unit)? = null)

/**
 * The tab bar around [content], and the confirmation [banner] over it.
 * Where the status bar is a column on the right edge, as on iPhone Duo, the bar is a [TabRail] under it instead.
 */
@Composable
internal fun TabFrame(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    tabBarVisible: Boolean,
    banner: BannerMessage?,
    content: @Composable () -> Unit,
) {
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusBarColumn = LocalHostWindow.current.statusBarColumn
    // The banner keeps its text while it slides out.
    var lastBanner by remember { mutableStateOf(banner) }
    if (banner != null) lastBanner = banner
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val useRail = statusBarColumn != null
        val railSpace = maxOf(TabRailWidth, maxWidth - (statusBarColumn?.left ?: maxWidth))
        val railWidth = if (useRail && tabBarVisible) railSpace else 0.dp
        val bottomBarInset = if (!useRail && tabBarVisible) TabBarHeight + bottomInset else 0.dp
        val railInsets = PaddingValues.Absolute(right = railWidth)

        CompositionLocalProvider(LocalBottomBarInset provides bottomBarInset) {
            Box(Modifier.padding(railInsets).consumeWindowInsets(railInsets)) { content() }
        }

        AnimatedVisibility(
            visible = tabBarVisible && !useRail,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            TabBar(selected = selected, onSelect = onSelect)
        }

        AnimatedVisibility(
            visible = tabBarVisible && useRail,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(AbsoluteAlignment.CenterRight),
        ) {
            TabRail(selected = selected, onSelect = onSelect, modifier = Modifier.width(railSpace))
        }

        AnimatedVisibility(
            visible = banner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
                .padding(railInsets)
                .consumeWindowInsets(railInsets)
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp),
        ) {
            lastBanner?.let { Banner(stringResource(it.text), Symbols.CheckCircle, MtColors.Cyan, onUndo = it.onUndo) }
        }
    }
}

/**
 * The tab screens side by side, so a horizontal swipe moves to the next tab.
 * A tap on the bar jumps straight to its tab, without the tabs between.
 */
@Composable
internal fun TabPager(selected: Tab, onSelect: (Tab) -> Unit, page: @Composable (Tab) -> Unit) {
    val pagerState = rememberPagerState(initialPage = selected.ordinal) { Tab.entries.size }
    val currentOnSelect by rememberUpdatedState(onSelect)
    LaunchedEffect(selected) {
        if (pagerState.settledPage != selected.ordinal) pagerState.scrollToPage(selected.ordinal)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { currentOnSelect(Tab.entries[it]) }
    }
    // The pager keeps the saved state of each page by its key, so a tab keeps its scroll position.
    HorizontalPager(pagerState, Modifier.fillMaxSize(), key = { Tab.entries[it].name }) { index -> page(Tab.entries[index]) }
}

@Composable
private fun TabContent(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    openSettings: () -> Unit,
    openLog: () -> Unit,
    openEpisode: (EpisodeRoute) -> Unit,
    onEpisodeSaved: () -> Unit,
    onEpisodeEnded: (Episode) -> Unit,
) {
    val editEpisode = { id: EpisodeId -> openEpisode(EpisodeRoute(episodeId = id.value)) }
    TabPager(selected, onSelect) { tab ->
        when (tab) {
            Tab.Summary -> SummaryScreen(onOpenSettings = openSettings, onLogEpisode = openLog, onEditEpisode = editEpisode, onEpisodeEnded = onEpisodeEnded)
            Tab.Log -> LogEpisodeScreen(onOpenSettings = openSettings, onSaved = onEpisodeSaved, onEnded = onEpisodeEnded)
            Tab.Insights -> InsightsScreen(
                onOpenSettings = openSettings,
                onEditEpisode = editEpisode,
                onLogOn = { date -> openEpisode(EpisodeRoute(date = date.toString())) },
            )
            Tab.Export -> ExportScreen(onOpenSettings = openSettings)
        }
    }
}
