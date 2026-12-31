package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.quests.model.QuestGuiState
import org.bukkit.inventory.ItemStack

/** A quest's icon and name in each menu state; a null name means the config.yml default. */
class QuestGuiLook(
    private val items: Map<QuestGuiState, ItemStack>,
    private val names: Map<QuestGuiState, String?>
) {
    fun itemFor(state: QuestGuiState): ItemStack = items.getValue(state)

    fun nameFor(state: QuestGuiState): String? = names[state]
}
