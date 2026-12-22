package wiki.ecohub.ecoquests.quests.integration

import wiki.ecohub.ecoquests.quests.model.QuestGuiState
import wiki.ecohub.ecoquests.quests.service.QuestGuiLook
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items

/**
 * Reads `gui.item` and `gui.name`. Each is a string for every state, or a section with `default`,
 * `started`, `completed` and `locked`. The older `gui.started-item`, `gui.completed-item` and
 * `gui.locked-item` still apply.
 */
object QuestGuiLooks {
    fun read(config: Config): QuestGuiLook {
        val itemSection = config.getSubsectionOrNull("gui.item")
        val nameSection = config.getSubsectionOrNull("gui.name")
        val default = Items.lookup(
            itemSection?.getStringOrNull(QuestGuiState.DEFAULT.configKey) ?: config.getString("gui.item")
        ).getItem()

        val items = QuestGuiState.entries.associateWith { state ->
            val configured = itemSection?.getStringOrNull(state.configKey)
                ?: config.getStringOrNull("gui.${state.configKey}-item").takeIf { state != QuestGuiState.DEFAULT }

            configured?.let { Items.lookup(it).getItem() } ?: default
        }

        val names = QuestGuiState.entries.associateWith { state ->
            if (nameSection == null) {
                config.getStringOrNull("gui.name")
            } else {
                nameSection.getStringOrNull(state.configKey)
                    ?: nameSection.getStringOrNull(QuestGuiState.DEFAULT.configKey)
            }
        }

        return QuestGuiLook(items, names)
    }
}
