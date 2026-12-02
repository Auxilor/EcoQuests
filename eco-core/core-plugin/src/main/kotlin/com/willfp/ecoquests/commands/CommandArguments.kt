package com.willfp.ecoquests.commands

import com.willfp.ecoquests.quests.Quest
import com.willfp.ecoquests.quests.Quests
import wiki.ecohub.core.command.CommandContext

internal fun CommandContext<*>.quest(index: Int): Quest = Quests[args.getOrNull(index)] ?: fail("invalid-quest")

internal fun questIds(): List<String> = Quests.values().map { it.id }

