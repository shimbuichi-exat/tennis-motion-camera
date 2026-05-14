package jp.idobata.tennismotioncamera.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import jp.idobata.tennismotioncamera.feature.compare.CompareScreen
import jp.idobata.tennismotioncamera.feature.compare.SelectionScreen
import jp.idobata.tennismotioncamera.feature.detail.ClipDetailScreen
import jp.idobata.tennismotioncamera.feature.import_clip.ImportScreen
import jp.idobata.tennismotioncamera.feature.library.LibraryScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "library"
    ) {
        composable("library") {
            LibraryScreen(
                onNavigateToImport = { navController.navigate("import") },
                onNavigateToDetail = { clipId -> navController.navigate("clip/$clipId") },
                onNavigateToCompare = { navController.navigate("compare_select") }
            )
        }

        composable("import") {
            ImportScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "clip/{clipId}",
            arguments = listOf(navArgument("clipId") { type = NavType.StringType })
        ) {
            ClipDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("compare_select") {
            SelectionScreen(
                onNavigateBack = { navController.popBackStack() },
                onStartCompare = { clipAId, clipBId ->
                    navController.navigate("compare?clipAId=$clipAId&clipBId=$clipBId")
                }
            )
        }

        composable(
            route = "compare?clipAId={clipAId}&clipBId={clipBId}",
            arguments = listOf(
                navArgument("clipAId") { type = NavType.StringType },
                navArgument("clipBId") { type = NavType.StringType }
            )
        ) {
            CompareScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
