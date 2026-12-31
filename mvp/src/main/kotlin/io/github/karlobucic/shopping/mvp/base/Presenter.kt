package io.github.karlobucic.shopping.mvp.base

/** What every presenter can do, no matter which screen it belongs to. */
interface Presenter<in V : Any> {

    /** Connects a view and shows it everything it needs, so a new view can pick up where the old one stopped. */
    fun attach(view: V)

    /** Lets go of the view. Work that was already started still finishes. */
    fun detach()

    /** Called once, when the user leaves the screen for good. */
    fun destroy()
}
