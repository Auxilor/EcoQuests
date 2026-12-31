package wiki.ecohub.ecoquests.commands

import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerToggle

internal fun CommandBuilder<Player>.toggleProgressCommand(toggle: PlayerToggle) = subcommand(
    name = "toggleprogress",
    permission = "ecoquests.command.quests.toggleprogress"
) {
    executes {
        val key = if (toggle.toggle(sender)) "enabled-progress-messages" else "disabled-progress-messages"

        reply(key)
    }
}
