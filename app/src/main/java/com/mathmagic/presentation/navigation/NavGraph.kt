package com.mathmagic.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mathmagic.presentation.game.blitz.SpeedBlitzScreen
import com.mathmagic.presentation.game.classic.ClassicGameScreen
import com.mathmagic.presentation.game.gridsum.NumberGridScreen
import com.mathmagic.presentation.game.memory.MemoryFlashScreen
import com.mathmagic.presentation.game.typeit.TypeItScreen
import com.mathmagic.presentation.home.HomeScreen
import com.mathmagic.presentation.result.ResultScreen

object Routes {
    const val HOME = "home"
    const val CLASSIC = "classic/{modeId}/{difficulty}"
    const val TYPE_IT = "typeit/{difficulty}"
    const val MEMORY = "memory/{difficulty}"
    const val GRID = "grid/{difficulty}"
    const val BLITZ = "blitz/{difficulty}"
    const val RESULT = "result/{modeId}/{difficulty}/{points}/{score}/{total}"

    fun classic(modeId: String, difficulty: String) = "classic/$modeId/$difficulty"
    fun typeIt(difficulty: String) = "typeit/$difficulty"
    fun memory(difficulty: String) = "memory/$difficulty"
    fun grid(difficulty: String) = "grid/$difficulty"
    fun blitz(difficulty: String) = "blitz/$difficulty"
    fun result(modeId: String, difficulty: String, points: Int, score: Int, total: Int) =
        "result/$modeId/$difficulty/$points/$score/$total"
}

@Composable
fun MathMagicNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onStartClassic = { modeId, diff ->
                    navController.navigate(Routes.classic(modeId, diff))
                },
                onStartChallenge = { modeId, diff ->
                    when (modeId) {
                        "typeit" -> navController.navigate(Routes.typeIt(diff))
                        "memory" -> navController.navigate(Routes.memory(diff))
                        "gridsum" -> navController.navigate(Routes.grid(diff))
                        "blitz" -> navController.navigate(Routes.blitz(diff))
                    }
                },
            )
        }
        composable(
            Routes.CLASSIC,
            arguments = listOf(navArgument("modeId") { type = NavType.StringType }, navArgument("difficulty") { type = NavType.StringType }),
        ) { entry ->
            ClassicGameScreen(
                modeId = entry.arguments?.getString("modeId") ?: "",
                difficulty = entry.arguments?.getString("difficulty") ?: "easy",
                onFinish = { modeId, diff, pts, score, total ->
                    navController.navigate(Routes.result(modeId, diff, pts, score, total)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Routes.TYPE_IT,
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType }),
        ) { entry ->
            TypeItScreen(
                difficulty = entry.arguments?.getString("difficulty") ?: "easy",
                onFinish = { diff, pts, score, total ->
                    navController.navigate(Routes.result("typeit", diff, pts, score, total)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Routes.MEMORY,
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType }),
        ) { entry ->
            MemoryFlashScreen(
                difficulty = entry.arguments?.getString("difficulty") ?: "easy",
                onFinish = { diff, pts, score, total ->
                    navController.navigate(Routes.result("memory", diff, pts, score, total)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Routes.GRID,
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType }),
        ) { entry ->
            NumberGridScreen(
                difficulty = entry.arguments?.getString("difficulty") ?: "easy",
                onFinish = { diff, pts, score, total ->
                    navController.navigate(Routes.result("gridsum", diff, pts, score, total)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Routes.BLITZ,
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType }),
        ) { entry ->
            SpeedBlitzScreen(
                difficulty = entry.arguments?.getString("difficulty") ?: "easy",
                onFinish = { diff, pts, score, total ->
                    navController.navigate(Routes.result("blitz", diff, pts, score, total)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Routes.RESULT,
            arguments = listOf(
                navArgument("modeId") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType },
                navArgument("points") { type = NavType.IntType },
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType },
            ),
        ) { entry ->
            ResultScreen(
                modeId = entry.arguments?.getString("modeId") ?: "",
                difficulty = entry.arguments?.getString("difficulty") ?: "easy",
                points = entry.arguments?.getInt("points") ?: 0,
                score = entry.arguments?.getInt("score") ?: 0,
                total = entry.arguments?.getInt("total") ?: 10,
                onPlayAgain = { modeId, diff ->
                    when (modeId) {
                        "typeit" -> navController.navigate(Routes.typeIt(diff)) { popUpTo(Routes.HOME) }
                        "memory" -> navController.navigate(Routes.memory(diff)) { popUpTo(Routes.HOME) }
                        "gridsum" -> navController.navigate(Routes.grid(diff)) { popUpTo(Routes.HOME) }
                        "blitz" -> navController.navigate(Routes.blitz(diff)) { popUpTo(Routes.HOME) }
                        else -> navController.navigate(Routes.classic(modeId, diff)) { popUpTo(Routes.HOME) }
                    }
                },
                onHome = { navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } } },
            )
        }
    }
}
