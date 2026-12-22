package wiki.ecohub.ecoquests.commands

import wiki.ecohub.ecoquests.quests.service.ResetService
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.platform.runGlobal

/**
 * Resetting a quest for everyone runs on the global region.
 */
internal fun CommandBuilder<CommandSender>.resetCommand(services: CommandServices, resets: ResetService) = subcommand(
    name = "reset",
    permission = "ecoquests.command.reset"
) {
    executes {
        val quest = quest(services, 0)

        if (quest.isResettable) {
            Bukkit.getServer().runGlobal(plugin) {
                resets.reset(quest)
                replyWithoutPlaceholders("reset-quest", "quest" to quest.name)
            }
        } else {
            replyWithoutPlaceholders("quest-not-resettable", "quest" to quest.name)
        }
    }

    completes {
        if (args.size == 1) services.quests.ids().toList() else emptyList()
    }
}
