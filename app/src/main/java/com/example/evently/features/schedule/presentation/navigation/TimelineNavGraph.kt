package com.example.evently.presentation.timeline.presentation.navigation

import android.app.Activity
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.evently.presentation.timeline.presentation.ui.AddTimelineScreen
import com.example.evently.presentation.timeline.presentation.ui.EditTimelineScreen
import com.example.evently.presentation.timeline.presentation.ui.TimelineScreen
import com.example.evently.presentation.timeline.presentation.ui.TimelineViewModel

object TimelineRoutes {
    const val LIST = "timeline"
    const val ADD = "timeline/add"
    const val ARG_ID = "timelineId"
    const val EDIT = "timeline/edit/{$ARG_ID}"

    fun edit(id: Long) = "timeline/edit/$id"
}

/**
 * Navigasi alur Timeline: List -> Add / Edit -> kembali ke List.
 * ViewModel dibuat sekali di sini (scope Activity) dan dibagi ke semua layar.
 */
@Composable
fun TimelineNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: TimelineViewModel = viewModel(),
) {
    val activity = LocalContext.current as? Activity

    NavHost(
        navController = navController,
        startDestination = TimelineRoutes.LIST,
        modifier = modifier,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 4 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 4 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() },
    ) {
        composable(TimelineRoutes.LIST) {
            TimelineScreen(
                viewModel = viewModel,
                onBackClick = { activity?.finish() },
                onAddClick = { navController.navigate(TimelineRoutes.ADD) },
                onEditClick = { id -> navController.navigate(TimelineRoutes.edit(id)) },
            )
        }

        composable(TimelineRoutes.ADD) {
            AddTimelineScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
            )
        }

        composable(
            route = TimelineRoutes.EDIT,
            arguments = listOf(navArgument(TimelineRoutes.ARG_ID) { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong(TimelineRoutes.ARG_ID) ?: -1L
            EditTimelineScreen(
                timelineId = id,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}
