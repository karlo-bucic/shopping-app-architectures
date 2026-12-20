package io.github.karlobucic.shopping.mvvm

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.karlobucic.shopping.core.ui.theme.ShoppingTheme
import io.github.karlobucic.shopping.mvvm.lists.ListsScreen
import io.github.karlobucic.shopping.mvvm.lists.ListsViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        val repository = (application as ShoppingApplication).repository
        setContent {
            ShoppingTheme {
                ListsScreen(viewModel = viewModel { ListsViewModel(repository) }, onListClick = {})
            }
        }
    }
}
