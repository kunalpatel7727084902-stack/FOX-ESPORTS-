package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.MapPickerScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.StandingsScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.state.AppTab
import com.example.ui.state.MainViewModel
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.FfiTourneyTheme
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            FfiTourneyTheme {
                FfiTourneyApp()
            }
        }
    }
}

@Composable
fun FfiTourneyApp(
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.TOURNAMENTS) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        val isExpanded = maxWidth >= 700.dp

        Scaffold(
            containerColor = ArenaBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceCard,
                        contentColor = TextPrimary,
                        actionColor = FireOrange
                    )
                }
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = SurfaceElevated,
                        tonalElevation = 4.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        badgeCount = if (tab == AppTab.ROOMS) uiState.roomsNeedingIdCount else 0
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = FireOrange,
                                    selectedTextColor = FireOrange,
                                    indicatorColor = FireOrangeContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = SurfaceElevated,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        badgeCount = if (tab == AppTab.ROOMS) uiState.roomsNeedingIdCount else 0
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = FireOrange,
                                    selectedTextColor = FireOrange,
                                    indicatorColor = FireOrangeContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "tab_content"
                    ) { tab ->
                        when (tab) {
                            AppTab.TOURNAMENTS -> TournamentsScreen(
                                uiState = uiState,
                                onCreateTournament = viewModel::createTournament,
                                onUpdateTournamentStatus = viewModel::updateTournamentStatus,
                                onDeleteTournament = viewModel::deleteTournament,
                                onAddMatch = viewModel::addMatch,
                                onAddSundaySchedule = viewModel::addSundaySchedule,
                                onAddDailySchedule = viewModel::addDailySchedule,
                                onDeleteMatch = viewModel::deleteMatch,
                                onOpenRoomsTab = { currentTab = AppTab.ROOMS },
                                onOpenMapsTab = { currentTab = AppTab.MAPS },
                                onSelectTournament = viewModel::selectTournament,
                                onShowMessage = viewModel::emitMessage
                            )

                            AppTab.ROOMS -> RoomsScreen(
                                uiState = uiState,
                                onSaveRoomDetails = viewModel::saveRoomDetails,
                                onMarkRoomStatus = viewModel::markRoomStatus,
                                onRecordBroadcast = viewModel::recordBroadcast,
                                onRollMapForRoom = viewModel::rollMapForRoom,
                                onShowMessage = viewModel::emitMessage
                            )

                            AppTab.MAPS -> MapPickerScreen(
                                uiState = uiState,
                                onSpinRandomMap = viewModel::spinRandomMap,
                                onSelectManualMap = viewModel::selectManualMap,
                                onAddCustomMap = viewModel::addCustomMap,
                                onToggleMapEnabled = viewModel::toggleMapEnabled,
                                onDeleteCustomMap = viewModel::deleteCustomMap,
                                onAssignMapToMatch = viewModel::assignMapToMatch
                            )

                            AppTab.STANDINGS -> StandingsScreen(
                                uiState = uiState,
                                onSelectTournament = viewModel::selectTournament,
                                onAddTeam = viewModel::addTeam,
                                onToggleEntryFeePaid = viewModel::toggleEntryFeePaid,
                                onTogglePayoutSent = viewModel::togglePayoutSent,
                                onUpdateTeamPayoutHandle = viewModel::updateTeamPayoutHandle,
                                onUpdatePaymentSettings = viewModel::updatePaymentSettings,
                                onDeleteTeam = viewModel::deleteTeam,
                                onSaveMatchResults = viewModel::saveMatchResults,
                                onShowMessage = viewModel::emitMessage
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean, badgeCount: Int) {
    val icon = when (tab) {
        AppTab.TOURNAMENTS -> if (selected) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents
        AppTab.ROOMS -> if (selected) Icons.Filled.Campaign else Icons.Outlined.Campaign
        AppTab.MAPS -> if (selected) Icons.Filled.Casino else Icons.Outlined.Casino
        AppTab.STANDINGS -> if (selected) Icons.Filled.Leaderboard else Icons.Outlined.Leaderboard
    }
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = CrimsonAlert, contentColor = TextPrimary) {
                    Text(badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
