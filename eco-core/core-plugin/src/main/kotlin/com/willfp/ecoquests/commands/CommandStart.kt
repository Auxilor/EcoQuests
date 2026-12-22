package com.willfp.ecoquests.commands

import com.willfp.eco.core.command.impl.PluginCommand
import com.willfp.eco.util.StringUtils
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.quests.Quests
import com.willfp.ecoquests.runOwned
import org.bukkit.command.CommandSender
import org.bukkit.util.StringUtil

object CommandStart : PluginCommand(
    plugin,
    "start",
    "ecoquests.command.start",
    false
) {
    override fun onExecute(sender: CommandSender, args: List<String>) {
        val player = notifyPlayerRequired(args.getOrNull(0), "invalid-player")
        val quest = notifyNull(Quests[args.getOrNull(1)], "invalid-quest")

        val refusal = when {
            quest.isGlobal -> "cannot-start-global"
            quest.hasCompleted(player) -> "cannot-start-completed"
            quest.hasStarted(player) -> "already-started"
            else -> null
        }

        if (refusal != null) {
            sender.sendMessage(plugin.langYml.getMessage(refusal))
            return
        }

        player.runOwned {
            quest.start(player)

            sender.sendMessage(
                plugin.langYml.getMessage("started-quest", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace("%quest%", quest.name)
                    .replace("%player%", player.name)
            )
        }
    }

    override fun tabComplete(sender: CommandSender, args: List<String>): List<String> {
        val completions = mutableListOf<String>()

        if (args.size == 1) {
            StringUtil.copyPartialMatches(
                args[0],
                plugin.server.onlinePlayers.map { it.name },
                completions
            )
        }

        if (args.size == 2) {
            StringUtil.copyPartialMatches(
                args[1],
                Quests.values().map { it.id },
                completions
            )
        }

        return completions
    }
}

