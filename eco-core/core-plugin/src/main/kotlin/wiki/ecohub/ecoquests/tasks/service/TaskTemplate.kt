package wiki.ecohub.ecoquests.tasks.service

import wiki.ecohub.ecoquests.api.task.Task
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.counter.Counter
import java.util.Objects
import wiki.ecohub.config.Config

/** One loaded task config. Each quest using it binds its own copies of [xpGainMethods]. */
class TaskTemplate(
    override val id: String,
    override val description: String,
    val xpGainMethods: List<Counter>,
    val onComplete: Chain?,
    val gainXp: Config? = null
) : Task, KRegistrable {
    override fun equals(other: Any?): Boolean = other is TaskTemplate && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)
}
