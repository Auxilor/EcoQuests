package wiki.ecohub.ecoquests.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

internal fun CommandBuilder<CommandSender>.startCommand(services: CommandServices) = subcommand(
    name = "start",
    permission = "ecoquests.command.start"
) {
    executes {
        val player = player(0, missingKey = "invalid-player")
        val quest = quest(services, 1)

        if (quest.isGlobal) {
            fail("cannot-start-global")
        }

        if (services.progress.hasCompleted(player, quest)) {
            fail("cannot-start-completed")
        }

        if (services.progress.hasStarted(player, quest)) {
            fail("already-started")
        }

        player.runOwned(plugin) {
            services.progress.start(player, quest)
            replyWithoutPlaceholders("started-quest", "quest" to quest.name, "player" to player.name)
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.quests.ids().toList()
            else -> emptyList()
        }
    }
}
