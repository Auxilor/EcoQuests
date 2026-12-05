package com.willfp.ecoquests.commands

import com.willfp.eco.core.command.impl.PluginCommand
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.tasks.isTaskGainXpDisplayEnabled
import com.willfp.ecoquests.tasks.toggleTaskGainXpDisplay
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

object CommandToggleProgress : PluginCommand(
    plugin,
    "toggleprogress",
    "ecoquests.command.quests.toggleprogress",
    true
) {
    override fun onExecute(sender: CommandSender, args: List<String>) {
        val player = sender as Player

        player.toggleTaskGainXpDisplay()

        sender.sendMessage(
            plugin.langYml.getMessage(
                if (player.isTaskGainXpDisplayEnabled) "enabled-progress-messages" else "disabled-progress-messages"
            )
        )
    }
}
