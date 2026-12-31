package io.github.karlobucic.shopping.mvp.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Handles the lifecycle that all presenters share. */
abstract class BasePresenter<V : Any> : Presenter<V> {

    /** Lives as long as the presenter, so that saving is not cut off when the view goes away. */
    protected val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** Null while the screen is not visible. */
    protected var view: V? = null
        private set

    private var observing: Job? = null

    final override fun attach(view: V) {
        this.view = view
        showState(view)
        observing = scope.launch { observeData() }
    }

    final override fun detach() {
        observing?.cancel()
        view = null
    }

    final override fun destroy() {
        detach()
        scope.cancel()
    }

    /** Shows a newly attached view everything the presenter already knows. */
    protected abstract fun showState(view: V)

    /** Collects the data of the screen. Runs only while a view is attached. */
    protected abstract suspend fun observeData()
}
