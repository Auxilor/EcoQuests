package wiki.ecohub.ecoquests.commands

import wiki.ecohub.ecoquests.quests.service.ResetService
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoQuestsCommand(services: CommandServices, resets: ResetService) = command(
    name = "ecoquests",
    permission = "ecoquests.command.ecoquests"
) {
    reloadSubcommand(
        "ecoquests.command.reload",
        "quests" to { services.quests.getQuests().size },
        "tasks" to { services.tasks.getTasks().size }
    )
    startCommand(services)
    resetPlayerCommand(services)
    resetCommand(services, resets)
    addExpCommand(services)
}
