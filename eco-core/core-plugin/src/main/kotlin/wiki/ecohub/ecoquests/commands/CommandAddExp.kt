package wiki.ecohub.ecoquests.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private const val TASK_ARGS = 3

internal fun CommandBuilder<CommandSender>.addExpCommand(services: CommandServices) = subcommand(
    name = "addexp",
    permission = "ecoquests.command.addexp"
) {
    executes {
        val player = player(0, missingKey = "invalid-player")
        val quest = quest(services, 1)
        val template = args.getOrNull(2)?.let { services.tasks.getTask(it) } ?: fail("invalid-task")
        val task = services.taskState.rotation.taskOf(quest, template.id) ?: fail("invalid-task")

        val value = args.getOrNull(TASK_ARGS)?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
            ?: fail("invalid-exp-value")

        if (!services.progress.hasStarted(player, quest)) {
            fail("quest-not-started")
        }

        player.runOwned(plugin) {
            services.taskState.taskProgress.gainExperience(player, task, value)

            replyWithoutPlaceholders(
                "exp-added",
                "xp" to value.toString(),
                "quest" to quest.name,
                "task" to task.template.id,
                "player" to player.name
            )
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.quests.ids().toList()
            TASK_ARGS -> services.quests.getQuest(args[1])
                ?.let { quest -> services.taskState.rotation.tasksOf(quest).map { it.template.id } }
                .orEmpty()
            else -> emptyList()
        }
    }
}
