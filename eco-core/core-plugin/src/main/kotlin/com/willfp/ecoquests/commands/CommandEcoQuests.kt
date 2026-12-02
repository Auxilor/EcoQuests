package com.willfp.ecoquests.commands

import com.willfp.ecoquests.EcoQuestsPlugin
import com.willfp.ecoquests.quests.Quests
import com.willfp.ecoquests.tasks.Tasks
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoQuestsPlugin.ecoQuestsCommand() = command(
    name = "ecoquests",
    permission = "ecoquests.command.ecoquests"
) {
    reloadSubcommand(
        "ecoquests.command.reload",
        "quests" to { Quests.values().size },
        "tasks" to { Tasks.values().size }
    )
    startCommand()
    resetPlayerCommand()
    resetCommand()
    addExpCommand()
}
