package com.yourapp.examples

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.yourapp.ui.components.BottomFadeScrim
import com.yourapp.ui.components.BottomTab
import com.yourapp.ui.components.FloatingBottomBar
import com.yourapp.ui.components.GlassNavBar
import com.yourapp.ui.components.LocalAppBackdrop
import com.yourapp.ui.components.LocalLiquidGlassEnabled
import com.yourapp.ui.components.backdrop.backdrops.layerBackdrop
import com.yourapp.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.yourapp.ui.components.floatingNavBarBottomClearance
import com.yourapp.ui.components.floatingtabbar.rememberFloatingTabBarScrollConnection
import com.yourapp.ui.components.isGlassSupported
import com.yourapp.ui.icons.AppIcons
import kotlinx.coroutines.launch

/**
 * Minimal, self-contained example wiring:
 * - Default FloatingBottomBar vs. opt-in GlassNavBar
 * - Conditional layerBackdrop + nestedScroll (zero GPU overhead when Liquid Glass is OFF)
 * - BottomFadeScrim 16-stop gradient behind the bar
 * - floatingNavBarBottomClearance() on scrollable lists
 */
@Composable
fun MainScaffoldExample(
    liquidGlassEnabled: Boolean,
    onToggleLiquidGlass: (Boolean) -> Unit,
    onOpenSearch: () -> Unit,
) {
    val useGlass = liquidGlassEnabled && isGlassSupported()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val tabs = remember {
        listOf(
            BottomTab(label = "Inicio", icon = AppIcons.Home),
            BottomTab(label = "Biblia", icon = AppIcons.Bible),
            BottomTab(label = "Cantos", icon = AppIcons.Songs),
            BottomTab(label = "Guardados", icon = AppIcons.Bookmarks),
            BottomTab(label = "Buscar", icon = AppIcons.Search), // Standalone circle when collapsed
        )
    }

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val listStates = List(4) { rememberLazyListState() }
    val glassScrollConnection = rememberFloatingTabBarScrollConnection()

    // Always paint an opaque background inside the backdrop layer so blur has solid pixels to sample
    val windowBackground = MaterialTheme.colorScheme.surfaceContainerLowest
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(windowBackground) {
        {
            drawRect(windowBackground)
            drawContent()
        }
    }
    val appBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    CompositionLocalProvider(
        LocalLiquidGlassEnabled provides liquidGlassEnabled,
        LocalAppBackdrop provides appBackdrop,
    ) {
        Scaffold(
            containerColor = windowBackground,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 92.dp),
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (useGlass) Modifier.layerBackdrop(appBackdrop) else Modifier)
                        .then(if (useGlass) Modifier.nestedScroll(glassScrollConnection) else Modifier),
                ) {
                    SampleTabList(
                        tabTitle = tabs[selectedTabIndex].label,
                        listState = listStates[selectedTabIndex],
                        liquidGlassEnabled = liquidGlassEnabled,
                        onToggleLiquidGlass = onToggleLiquidGlass,
                    )
                }

                BottomFadeScrim(
                    pageColor = windowBackground,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(5f),
                )

                val onSelectIndex: (Int) -> Unit = { index ->
                    if (index == tabs.lastIndex) {
                        onOpenSearch()
                    } else {
                        selectedTabIndex = index
                    }
                }
                val onActiveTabTap: () -> Unit = {
                    coroutineScope.launch {
                        listStates[selectedTabIndex].animateScrollToItem(0)
                    }
                }

                if (useGlass) {
                    GlassNavBar(
                        tabs = tabs,
                        selectedIndex = selectedTabIndex,
                        onTabSelected = onSelectIndex,
                        scrollConnection = glassScrollConnection,
                        onActiveTabTap = onActiveTabTap,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .zIndex(6f),
                    )
                } else {
                    FloatingBottomBar(
                        tabs = tabs,
                        selectedIndex = selectedTabIndex,
                        onTabSelected = onSelectIndex,
                        onActiveTabTap = onActiveTabTap,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .zIndex(6f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SampleTabList(
    tabTitle: String,
    listState: LazyListState,
    liquidGlassEnabled: Boolean,
    onToggleLiquidGlass: (Boolean) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = floatingNavBarBottomClearance(),
        ),
    ) {
        item {
            Text(
                text = tabTitle,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            LiquidGlassSettingsCard(
                liquidGlassEnabled = liquidGlassEnabled,
                onToggleLiquidGlass = onToggleLiquidGlass,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            )
        }
        items(30) { index ->
            Text(
                text = "$tabTitle — Item #${index + 1}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            )
        }
    }
}
