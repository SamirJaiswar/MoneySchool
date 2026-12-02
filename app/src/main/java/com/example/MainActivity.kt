package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Profession
import com.example.ui.hubs.AcademyHub
import com.example.ui.hubs.ChallengesHub
import com.example.ui.screens.CharacterCreationScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.theme.MoneySchoolTheme
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoneySchoolTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MoneySchoolApp()
                }
            }
        }
    }
}

@Composable
fun MoneySchoolApp(viewModel: GameViewModel = viewModel()) {
    val currentScreen by viewModel.screen.collectAsState()
    val gameState by viewModel.gameState.collectAsState()
    val marketCatalog by viewModel.marketCatalog.collectAsState()

    var showMainMenuTutorialGuidebook by remember { mutableStateOf(false) }
    var showMainMenuTutorialTour by remember { mutableStateOf(false) }

    when (currentScreen) {
        Screen.MainMenu -> {
            MainMenuScreen(
                hasSavedGame = viewModel.hasSavedGame,
                onContinueGame = { viewModel.continueGame() },
                onNewGame = { viewModel.navigateTo(Screen.CharacterCreation) },
                onOpenAcademy = { viewModel.navigateTo(Screen.Academy) },
                onOpenChallenges = { viewModel.navigateTo(Screen.Challenges) },
                onOpenTutorial = { showMainMenuTutorialGuidebook = true }
            )

            if (showMainMenuTutorialGuidebook) {
                com.example.ui.screens.TutorialGuidebookDialog(
                    onDismiss = { showMainMenuTutorialGuidebook = false },
                    onStartInteractiveTour = {
                        showMainMenuTutorialGuidebook = false
                        showMainMenuTutorialTour = true
                    }
                )
            }

            if (showMainMenuTutorialTour) {
                com.example.ui.screens.TutorialWalkthroughOverlay(
                    onDismiss = { showMainMenuTutorialTour = false }
                )
            }
        }

        Screen.CharacterCreation -> {
            BackHandler {
                viewModel.navigateTo(Screen.MainMenu)
            }
            CharacterCreationScreen(
                onStartGame = { name, avatarId, profession ->
                    viewModel.startNewGame(name, avatarId, profession)
                },
                onBack = {
                    viewModel.navigateTo(Screen.MainMenu)
                }
            )
        }

        Screen.City -> {
            GameScreen(
                viewModel = viewModel,
                onOpenMainMenu = {
                    viewModel.navigateTo(Screen.MainMenu)
                }
            )
        }

        Screen.Academy -> {
            BackHandler {
                viewModel.navigateTo(Screen.MainMenu)
            }
            AcademyHub(
                gameState = gameState,
                onCompleteLesson = { id, xp ->
                    viewModel.completeAcademyLesson(id, xp)
                },
                onClose = {
                    viewModel.navigateTo(Screen.MainMenu)
                }
            )
        }

        Screen.Challenges -> {
            BackHandler {
                viewModel.navigateTo(Screen.MainMenu)
            }
            ChallengesHub(
                gameState = gameState,
                marketCatalog = marketCatalog,
                onClaimReward = {
                    viewModel.claimChallengeReward(it)
                },
                onClose = {
                    viewModel.navigateTo(Screen.MainMenu)
                }
            )
        }
    }
}
