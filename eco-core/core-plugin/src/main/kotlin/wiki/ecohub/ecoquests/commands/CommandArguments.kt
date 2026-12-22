package wiki.ecohub.ecoquests.commands

import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.core.command.CommandContext

internal fun CommandContext<*>.quest(services: CommandServices, index: Int): Quest =
    args.getOrNull(index)?.let { services.quests.getQuest(it) } ?: fail("invalid-quest")
