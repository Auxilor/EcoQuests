package wiki.ecohub.ecoquests.commands

import wiki.ecohub.ecoquests.quests.ui.menu.QuestNavigation
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.questsCommand(services: CommandServices, navigation: QuestNavigation) =
    playerCommand(name = "quests", permission = "ecoquests.command.quests") {
        aliases("q", "quest")

        cancelCommand(services)
        toggleProgressCommand(services.players.progressToggle)

        executes {
            val categoryId = args.firstOrNull()

            if (categoryId == null) {
                navigation.openQuests(sender)
            } else {
                navigation.openCategory(sender, services.categories.getCategory(categoryId) ?: fail("invalid-category"))
            }
        }

        completes {
            if (args.size == 1) services.categories.ids().toList() else emptyList()
        }
    }
