package wiki.ecohub.ecoquests.tasks.integration

import wiki.ecohub.ecoquests.core.error.LoadContext
import wiki.ecohub.ecoquests.core.registry.ConfigLoader
import wiki.ecohub.ecoquests.tasks.service.TaskTemplate
import wiki.ecohub.config.Config
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.rules.effect.Effects

class TaskLoader : ConfigLoader<TaskTemplate> {
    override fun load(id: String, config: Config, context: LoadContext): TaskTemplate = TaskTemplate(
        id = id,
        description = config.getString("description"),
        xpGainMethods = config.getSubsections("xp-gain-methods").mapNotNull {
            Counters.compile(it, context.violationContext.with("xp-gain-methods"))
        },
        onComplete = Effects.compileChain(
            config.getSubsections("on-complete"),
            context.violationContext.with("on-complete")
        ),
        gainXp = config.getSubsectionOrNull("gain-xp")
    )
}
