package wiki.ecohub.ecoquests.core.lifecycle

/** A repeating task owned by [LifecycleManager] rather than scheduling itself. */
interface Tickable {
    /** Ticks between runs. */
    val tickInterval: Long

    /** If it runs off the server's threads, for work that blocks. */
    val isAsync: Boolean
        get() = false

    fun tick()
}
