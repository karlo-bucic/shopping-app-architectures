package io.github.karlobucic.shopping.mvp.base

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Keeps a presenter alive while the screen is rotated or covered by another one.
 *
 * Android offers only a ViewModel for that. This one has no state or logic, everything is in the presenter.
 */
internal class PresenterHolder<P : Presenter<*>>(val presenter: P) : ViewModel() {
    override fun onCleared() = presenter.destroy()
}

/** Returns the presenter of the current screen and creates it only the first time. */
@Composable
internal fun <P : Presenter<*>> retainPresenter(create: () -> P): P =
    viewModel { PresenterHolder(create()) }.presenter

/** Keeps [view] attached to [presenter] while the screen is visible. */
@Composable
internal fun <V : Any> AttachView(presenter: Presenter<V>, view: V) {
    LifecycleStartEffect(presenter, view) {
        presenter.attach(view)
        onStopOrDispose { presenter.detach() }
    }
}
