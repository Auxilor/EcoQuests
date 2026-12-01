package com.willfp.ecoquests.commands

import com.willfp.eco.core.Prerequisite
import com.willfp.eco.core.command.impl.PluginCommand
import com.willfp.eco.util.StringUtils
import com.willfp.ecoquests.gui.QuestsGUI
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.quests.Quest
import com.willfp.ecoquests.quests.Quests
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.util.StringUtil

object CommandResetPlayer : PluginCommand(
    plugin,
    "resetplayer",
    "ecoquests.command.resetplayer",
    false
) {
    private const val ALL = "all"

    override fun onExecute(sender: CommandSender, args: List<String>) {
        val allPlayers = args.getOrNull(0).equals(ALL, ignoreCase = true)
        val allQuests = args.getOrNull(1).equals(ALL, ignoreCase = true)

        val player = if (allPlayers) null else notifyPlayerRequired(args.getOrNull(0), "invalid-player")
        val quest = if (allQuests) null else notifyNull(Quests[args.getOrNull(1)], "invalid-quest")
        val quests = quest?.let { listOf(it) } ?: Quests.values().toList()

        if (player != null) {
            quests.forEach { it.reset(player) }
            QuestsGUI.invalidateLayout(player)
            sender.sendMessage(message(quest, player))
        } else if (Prerequisite.HAS_FOLIA.isMet && !Bukkit.isGlobalTickThread()) {
            plugin.scheduler.global().run { resetForAllPlayers(sender, quests, quest) }
        } else {
            resetForAllPlayers(sender, quests, quest)
        }
    }

    private fun resetForAllPlayers(sender: CommandSender, quests: List<Quest>, quest: Quest?) {
        quests.forEach { it.resetForAllPlayers() }
        Bukkit.getOnlinePlayers().forEach { QuestsGUI.invalidateLayout(it) }
        sender.sendMessage(message(quest, null))
    }

    private fun message(quest: Quest?, player: Player?): String {
        val key = when {
            quest != null && player != null -> "reset-quest-for-player"
            quest != null -> "reset-quest-for-all-players"
            player != null -> "reset-all-quests-for-player"
            else -> "reset-all-quests-for-all-players"
        }

        return plugin.langYml.getMessage(key, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
            .replace("%quest%", quest?.name.orEmpty())
            .replace("%player%", player?.name.orEmpty())
    }

    override fun tabComplete(sender: CommandSender, args: List<String>): List<String> {
        val completions = mutableListOf<String>()

        if (args.size == 1) {
            StringUtil.copyPartialMatches(
                args[0],
                listOf(ALL) + plugin.server.onlinePlayers.map { it.name },
                completions
            )
        }

        if (args.size == 2) {
            StringUtil.copyPartialMatches(
                args[1],
                listOf(ALL) + Quests.values().map { it.id },
                completions
            )
        }

        return completions
    }
}
