package com.mofit.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mofit.app.data.repository.UserRepository
import com.mofit.app.ui.onboarding.OnboardingScreen
import com.mofit.app.ui.onboarding.OnboardingViewModel
import com.mofit.app.ui.profile.ProfileScreen
import com.mofit.app.ui.record.ManualInputScreen
import com.mofit.app.ui.summary.SummaryScreen
import com.mofit.app.ui.tracking.TrackingScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Main : Screen("main")
    object Tracking : Screen("tracking")
    object Summary : Screen("summary/{workoutId}") {
        fun createRoute(workoutId: Long) = "summary/$workoutId"
    }
    object Profile : Screen("profile")
    object ManualInput : Screen("manual_input?workoutId={workoutId}") {
        fun createRoute(workoutId: Long? = null): String {
            return if (workoutId != null) "manual_input?workoutId=$workoutId" else "manual_input"
        }
    }
}

@HiltViewModel
class NavViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {
    suspend fun hasProfile(): Boolean = userRepository.hasProfile()
}

@Composable
fun NavGraph(viewModel: NavViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        startDestination = if (viewModel.hasProfile()) {
            Screen.Main.route
        } else {
            Screen.Onboarding.route
        }
    }

    if (startDestination == null) return

    NavHost(navController = navController, startDestination = startDestination!!) {
        composable(Screen.Onboarding.route) {
            val viewModel: OnboardingViewModel = hiltViewModel()
            OnboardingScreen(
                viewModel = viewModel,
                onComplete = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToTracking = {
                    navController.navigate(Screen.Tracking.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onNavigateToManualInput = { workoutId ->
                    navController.navigate(Screen.ManualInput.createRoute(workoutId))
                },
            )
        }

        composable(Screen.Tracking.route) {
            TrackingScreen(
                onNavigateToSummary = { workoutId ->
                    navController.navigate(Screen.Summary.createRoute(workoutId)) {
                        popUpTo(Screen.Tracking.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Screen.Summary.route,
            arguments = listOf(navArgument("workoutId") { type = NavType.LongType }),
        ) {
            SummaryScreen(
                onNavigateHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Screen.ManualInput.route,
            arguments = listOf(
                navArgument("workoutId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) { backStackEntry ->
            val workoutId = backStackEntry.arguments?.getLong("workoutId") ?: 0L
            ManualInputScreen(
                workoutId = if (workoutId > 0) workoutId else null,
                onBack = { navController.popBackStack() },
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
