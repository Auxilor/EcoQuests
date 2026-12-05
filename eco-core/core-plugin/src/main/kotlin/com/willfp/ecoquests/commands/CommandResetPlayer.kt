package com.willfp.ecoquests.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.resetPlayerCommand(services: CommandServices) = subcommand(
    name = "resetplayer",
    permission = "ecoquests.command.resetplayer"
) {
    executes {
        val player = player(0, missingKey = "invalid-player")
        val quest = quest(services, 1)

        services.progress.reset(player, quest)

        replyWithoutPlaceholders("reset-quest-for-player", "quest" to quest.name, "player" to player.name)
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.quests.ids().toList()
            else -> emptyList()
        }
    }
}
