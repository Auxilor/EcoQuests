package wiki.ecohub.ecoquests.api.task

/** Looks up task templates. */
interface TasksManager {
    /** Every task, sorted by ID. */
    fun getTasks(): List<Task>

    /**
     * Get a task by ID.
     *
     * @param id The ID.
     * @return The task, or null if there is none.
     */
    fun getTask(id: String): Task?
}
