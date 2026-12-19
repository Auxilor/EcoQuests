package wiki.ecohub.ecoquests.commands

import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<Player>.cancelCommand(services: CommandServices) = subcommand(
    name = "cancel",
    permission = "ecoquests.command.quests.cancel"
) {
    executes {
        val quest = quest(services, 0)

        if (!services.progress.isActive(sender, quest)) {
            fail("quest-not-active")
        }

        if (services.progress.cancel(sender, quest)) {
            replyWithoutPlaceholders("cancelled-quest", "quest" to quest.name)
        }
    }

    completes {
        if (args.size == 1) services.progress.activeQuests(sender).map { it.id } else emptyList()
    }
}
