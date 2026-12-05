package com.willfp.ecoquests.api.task

interface TasksManager {
    /** Every task, sorted by ID. */
    fun getTasks(): List<Task>

    fun getTask(id: String): Task?
}
