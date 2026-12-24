package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.MotoriViewModel
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StageSelectScreen
import com.example.ui.theme.MotoriTheme

object MotoriRoutes {
  const val ROUTE_HOME = "home"
  const val ROUTE_STAGES = "stages"
  const val ROUTE_GARAGE = "garage"
  const val ROUTE_PLAY = "play/{stageNumber}"

  fun playRoute(stageNumber: Int): String = "play/$stageNumber"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val appContainer = (application as MotoriApplication).container

    setContent {
      MotoriTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          val viewModel: MotoriViewModel = viewModel(
            factory = MotoriViewModel.factory(appContainer.repository)
          )
          val uiState by viewModel.uiState.collectAsStateWithLifecycle()
          val navController = rememberNavController()

          NavHost(
            navController = navController,
            startDestination = MotoriRoutes.ROUTE_HOME
          ) {
            composable(MotoriRoutes.ROUTE_HOME) {
              HomeScreen(
                uiState = uiState,
                onQuickPlayStage = { stage ->
                  navController.navigate(MotoriRoutes.playRoute(stage))
                },
                onOpenStages = {
                  navController.navigate(MotoriRoutes.ROUTE_STAGES)
                },
                onOpenGarage = {
                  navController.navigate(MotoriRoutes.ROUTE_GARAGE)
                },
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics
              )
            }

            composable(MotoriRoutes.ROUTE_STAGES) {
              StageSelectScreen(
                uiState = uiState,
                onSelectStage = { stage ->
                  navController.navigate(MotoriRoutes.playRoute(stage))
                },
                onBack = { navController.popBackStack() }
              )
            }

            composable(MotoriRoutes.ROUTE_GARAGE) {
              GarageScreen(
                uiState = uiState,
                onSelectBike = viewModel::selectBike,
                onPurchaseBike = viewModel::purchaseBike,
                onUpgradeStat = viewModel::upgradeBikeStat,
                onClearToast = viewModel::clearToast,
                onBack = { navController.popBackStack() }
              )
            }

            composable(
              route = MotoriRoutes.ROUTE_PLAY,
              arguments = listOf(navArgument("stageNumber") { type = NavType.IntType })
            ) { backStackEntry ->
              val stageNumber = backStackEntry.arguments?.getInt("stageNumber") ?: 1
              GamePlayScreen(
                stageNumber = stageNumber,
                uiState = uiState,
                onRecordOutcome = { stage, won, score, coins, nearMisses ->
                  viewModel.recordOutcome(stage, won, score, coins, nearMisses)
                },
                onNextStage = { nextStage ->
                  navController.navigate(MotoriRoutes.playRoute(nextStage)) {
                    popUpTo(MotoriRoutes.ROUTE_HOME)
                  }
                },
                onOpenGarage = {
                  navController.navigate(MotoriRoutes.ROUTE_GARAGE) {
                    popUpTo(MotoriRoutes.ROUTE_HOME)
                  }
                },
                onExitToMenu = {
                  navController.popBackStack(MotoriRoutes.ROUTE_HOME, inclusive = false)
                }
              )
            }
          }
        }
      }
    }
  }
}
