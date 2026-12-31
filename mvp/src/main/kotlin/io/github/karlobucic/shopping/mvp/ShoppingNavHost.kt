package io.github.karlobucic.shopping.mvp

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import io.github.karlobucic.shopping.mvp.base.retainPresenter
import io.github.karlobucic.shopping.mvp.detail.ListDetailPresenter
import io.github.karlobucic.shopping.mvp.detail.ListDetailScreen
import io.github.karlobucic.shopping.mvp.lists.ListsPresenter
import io.github.karlobucic.shopping.mvp.lists.ListsScreen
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
                presenter = retainPresenter { ListsPresenter(repository) },
                onListClick = { listId ->
                    navController.navigate(ListDetailRoute(listId)) { launchSingleTop = true }
                },
            )
        }
        composable<ListDetailRoute> { entry ->
            val listId = entry.toRoute<ListDetailRoute>().listId
            ListDetailScreen(
                presenter = retainPresenter { ListDetailPresenter(listId, repository) },
                // Naming the target keeps a double click on back from closing the lists too.
                onClose = { navController.popBackStack<ListsRoute>(inclusive = false) },
            )
        }
    }
}
