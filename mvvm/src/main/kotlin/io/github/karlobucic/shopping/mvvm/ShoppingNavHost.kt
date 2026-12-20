package io.github.karlobucic.shopping.mvvm

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import io.github.karlobucic.shopping.mvvm.detail.ListDetailScreen
import io.github.karlobucic.shopping.mvvm.detail.ListDetailViewModel
import io.github.karlobucic.shopping.mvvm.lists.ListsScreen
import io.github.karlobucic.shopping.mvvm.lists.ListsViewModel
import kotlinx.serialization.Serializable

@Serializable
data object ListsRoute

@Serializable
data class ListDetailRoute(val listId: Long)

@Composable
fun ShoppingNavHost(repository: ShoppingRepository) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ListsRoute) {
        composable<ListsRoute> {
            ListsScreen(
                viewModel = viewModel { ListsViewModel(repository) },
                onListClick = { listId ->
                    navController.navigate(ListDetailRoute(listId)) { launchSingleTop = true }
                },
            )
        }
        composable<ListDetailRoute> { entry ->
            val listId = entry.toRoute<ListDetailRoute>().listId
            ListDetailScreen(
                viewModel = viewModel { ListDetailViewModel(listId, repository) },
                // Naming the target keeps a double click on back from closing the lists too.
                onBack = { navController.popBackStack<ListsRoute>(inclusive = false) },
            )
        }
    }
}
