package io.github.karlobucic.shopping.mvvm

import android.app.Application
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository

class ShoppingApplication : Application() {

    val repository: ShoppingRepository by lazy { ShoppingRepository.create(this) }
}
