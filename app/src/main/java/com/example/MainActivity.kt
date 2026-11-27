package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.SmartShieldViewModel
import com.example.ui.components.SettingsDialog
import com.example.ui.components.SplashScreen
import com.example.ui.screens.AnalyzerScreen
import com.example.ui.screens.FamilyGuideScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.theme.AmberSuspicious
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyDark
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrustBlue
import com.example.ui.theme.SmartShieldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SmartShieldTheme {
                SmartShieldApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartShieldApp(
    viewModel: SmartShieldViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val savedApiKey by viewModel.savedApiKey.collectAsStateWithLifecycle()
    val userProgress by viewModel.userProgress.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.showSplash,
        transitionSpec = {
            fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(220))
        },
        label = "splash_to_main"
    ) { showSplash ->
        if (showSplash) {
            SplashScreen(onEnterClick = viewModel::enterAppFromSplash)
        } else {
            // If user is on a secondary tab, system back returns to the Analyzer tab
            BackHandler(enabled = uiState.selectedTab != AppTab.ANALYZER) {
                viewModel.selectTab(AppTab.ANALYZER)
            }

            Scaffold(
                containerColor = DeepNavy,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TopAppBar(
                        windowInsets = WindowInsets.statusBars,
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = SlateBlue,
                            titleContentColor = TextPrimary
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(TrustBlue.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = SkyAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = "سپر هوشیار",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            OnlineStatusBadge(isOnline = isOnline)
                            IconButton(
                                onClick = viewModel::openSettings,
                                modifier = Modifier.testTag("settings_gear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "تنظیمات",
                                    tint = TextPrimary
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = DeepNavyDark,
                        contentColor = TextPrimary,
                        tonalElevation = 8.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SkyAccent,
                                    selectedTextColor = SkyAccent,
                                    indicatorColor = TrustBlue.copy(alpha = 0.24f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Crossfade(
                    targetState = uiState.selectedTab,
                    animationSpec = tween(220),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    label = "tab_crossfade"
                ) { tab ->
                    when (tab) {
                        AppTab.ANALYZER -> AnalyzerScreen(
                            uiState = uiState,
                            sampleCases = viewModel.sampleCases,
                            hasApiKey = savedApiKey.isNotBlank(),
                            isOnline = isOnline,
                            onTextChange = viewModel::updateInputText,
                            onUrlChange = viewModel::updateInputUrl,
                            onImageSelected = viewModel::selectImage,
                            onSelectSample = viewModel::applySampleCase,
                            onAnalyzeClick = viewModel::analyzeCurrentContent,
                            onClearAll = viewModel::clearInputs,
                            onToggleChecklist = viewModel::toggleChecklistItem
                        )
                        AppTab.LEARN -> LearnScreen(
                            uiState = uiState,
                            progress = userProgress,
                            onToggleBookmarkedFilter = viewModel::toggleBookmarkedLessonsFilter,
                            onToggleExpandLesson = viewModel::toggleLessonExpanded,
                            onToggleReadLesson = viewModel::toggleLessonRead,
                            onToggleBookmarkLesson = viewModel::toggleLessonBookmark
                        )
                        AppTab.QUIZ -> QuizScreen(
                            uiState = uiState,
                            progress = userProgress,
                            onSelectOption = viewModel::submitQuizOption,
                            onNextQuestion = viewModel::advanceQuizQuestion,
                            onStartNewRound = viewModel::startNewChallengeRound
                        )
                        AppTab.FAMILY -> FamilyGuideScreen(
                            uiState = uiState,
                            progress = userProgress,
                            onToggleChecklistQuestion = viewModel::toggleFamilyChecklistQuestion,
                            onResetChecklist = viewModel::clearFamilyChecklist,
                            onToggleParentTopic = viewModel::toggleParentTopicExpanded
                        )
                    }
                }
            }

            if (uiState.showSettingsDialog) {
                SettingsDialog(
                    isOnline = isOnline,
                    currentApiKey = savedApiKey,
                    feedbackMessage = uiState.settingsFeedback,
                    onSaveKey = viewModel::saveApiKey,
                    onClearKey = viewModel::clearApiKey,
                    onDismiss = viewModel::closeSettings
                )
            }
        }
    }
}

@Composable
private fun OnlineStatusBadge(isOnline: Boolean) {
    val badgeColor = if (isOnline) EmeraldSafe else AmberSuspicious
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = badgeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .padding(end = 4.dp)
            .testTag("network_status_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Text(
                text = if (isOnline) "آنلاین" else "آفلاین",
                style = MaterialTheme.typography.labelSmall,
                color = badgeColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.ANALYZER -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
    AppTab.LEARN -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    AppTab.QUIZ -> if (selected) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents
    AppTab.FAMILY -> if (selected) Icons.Filled.FamilyRestroom else Icons.Outlined.FamilyRestroom
}
