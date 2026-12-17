package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.BryoChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MorphologyScreen
import com.example.ui.screens.ObservationWorkspaceScreen
import com.example.viewmodel.BryoTab
import com.example.viewmodel.BryoViewModel

private data class NavDestination(
    val tab: BryoTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val Destinations = listOf(
    NavDestination(
        tab = BryoTab.HOME,
        labelRes = R.string.tab_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    NavDestination(
        tab = BryoTab.OBSERVATION,
        labelRes = R.string.tab_observation,
        selectedIcon = Icons.Rounded.Science,
        unselectedIcon = Icons.Outlined.Science,
        testTag = "nav_observation",
    ),
    NavDestination(
        tab = BryoTab.MORPHOLOGY,
        labelRes = R.string.tab_morphology,
        selectedIcon = Icons.Rounded.Biotech,
        unselectedIcon = Icons.Outlined.Biotech,
        testTag = "nav_morphology",
    ),
    NavDestination(
        tab = BryoTab.CHAT,
        labelRes = R.string.tab_chat,
        selectedIcon = Icons.Rounded.Forum,
        unselectedIcon = Icons.Outlined.Forum,
        testTag = "nav_chat",
    ),
)

@Composable
fun BryoCatatApp(
    viewModel: BryoViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.activeTab != BryoTab.HOME) {
        viewModel.selectTab(BryoTab.HOME)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxSize(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Destinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        BryoTabContent(
                            viewModel = viewModel,
                            modifier = Modifier
                                .widthIn(max = 1040.dp)
                                .fillMaxSize(),
                        )
                    }
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            Destinations.forEach { dest ->
                                val selected = uiState.activeTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                BryoTabContent(
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun BryoTabContent(
    viewModel: BryoViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState.activeTab) {
        BryoTab.HOME -> {
            HomeScreen(
                onOpenObservation = { viewModel.selectTab(BryoTab.OBSERVATION) },
                onOpenChat = { viewModel.selectTab(BryoTab.CHAT) },
                modifier = modifier,
            )
        }
        BryoTab.OBSERVATION -> {
            ObservationWorkspaceScreen(
                uiState = uiState,
                onSelectPhoto = { bitmap -> viewModel.setObservationImage(bitmap) },
                onLocationChange = { loc -> viewModel.setObservationLocation(loc) },
                onTimestampChange = { millis -> viewModel.setObservationTimestamp(millis) },
                onSpeciesChange = { sp -> viewModel.setSelectedSpecies(sp) },
                onColorChange = { c -> viewModel.setSelectedColor(c) },
                onFormChange = { f -> viewModel.setSelectedForm(f) },
                onSizeChange = { s -> viewModel.setSelectedSize(s) },
                onTextureChange = { t -> viewModel.setSelectedTexture(t) },
                onConditionChange = { cond -> viewModel.setSelectedCondition(cond) },
                onNotesChange = { notes -> viewModel.setObservationNotes(notes) },
                onProcessDiagnosis = { viewModel.processMossDiagnosis() },
                onDeleteRecord = { id -> viewModel.deleteObservationRecord(id) },
                onClearAllRecords = { viewModel.clearAllRecords() },
                onLoadRecordPhoto = { path -> viewModel.loadRecordPhoto(path) },
                onGoHome = { viewModel.selectTab(BryoTab.HOME) },
                modifier = modifier,
            )
        }
        BryoTab.MORPHOLOGY -> {
            MorphologyScreen(
                onDiscussTopic = { prompt -> viewModel.askBryoFromReference(prompt) },
                modifier = modifier,
            )
        }
        BryoTab.CHAT -> {
            BryoChatScreen(
                uiState = uiState,
                onSendMessage = { prompt -> viewModel.sendMessage(prompt) },
                onAttachImage = { bitmap -> viewModel.setPendingImage(bitmap) },
                onNewChat = { viewModel.startNewChat() },
                onRetry = { viewModel.retryLastMessage() },
                modifier = modifier,
            )
        }
    }
}
