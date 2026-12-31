package wiki.ecohub.ecoquests.commands

import wiki.ecohub.ecoquests.quests.service.Quest
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.platform.runGlobal

private const val ALL = "all"

/**
 * Resets a quest, or every quest with `all`, for a player, or for every player with `all`.
 * Resetting for every player runs on the global region.
 */
internal fun CommandBuilder<CommandSender>.resetPlayerCommand(services: CommandServices) = subcommand(
    name = "resetplayer",
    permission = "ecoquests.command.resetplayer"
) {
    executes {
        val allPlayers = args.getOrNull(0).equals(ALL, ignoreCase = true)
        val allQuests = args.getOrNull(1).equals(ALL, ignoreCase = true)

        val player = if (allPlayers) null else player(0, missingKey = "invalid-player")
        val quest = if (allQuests) null else quest(services, 1)
        val quests = quest?.let { listOf(it) } ?: services.quests.getQuests()

        if (player != null) {
            quests.forEach { services.progress.reset(player, it) }
            services.players.navigation.invalidateLayout(player)
            replyReset(quest, player)
        } else {
            Bukkit.getServer().runGlobal(plugin) {
                quests.forEach { services.players.resets.resetForAllPlayers(it) }
                Bukkit.getServer().onlinePlayers.forEach { services.players.navigation.invalidateLayout(it) }
                replyReset(quest, null)
            }
        }
    }

    completes {
        when (args.size) {
            1 -> listOf(ALL) + playerNames()
            2 -> listOf(ALL) + services.quests.ids()
            else -> emptyList()
        }
    }
}

private fun CommandContext<*>.replyReset(quest: Quest?, player: Player?) {
    val key = when {
        quest != null && player != null -> "reset-quest-for-player"
        quest != null -> "reset-quest-for-all-players"
        player != null -> "reset-all-quests-for-player"
        else -> "reset-all-quests-for-all-players"
    }

    replyWithoutPlaceholders(key, "quest" to quest?.name.orEmpty(), "player" to player?.name.orEmpty())
}
