package wiki.ecohub.ecoquests.tasks.service

import wiki.ecohub.ecoquests.api.task.TasksManager
import wiki.ecohub.ecoquests.core.registry.ConfigDrivenRegistry

/** The loaded task templates. */
class TaskService(private val registry: ConfigDrivenRegistry<TaskTemplate>) : TasksManager {
    override fun getTasks(): List<TaskTemplate> = registry.all().toList()

    override fun getTask(id: String): TaskTemplate? = registry.find(id)

    /** Every task ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
