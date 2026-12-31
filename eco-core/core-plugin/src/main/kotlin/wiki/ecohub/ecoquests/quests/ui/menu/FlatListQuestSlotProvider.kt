package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.quests.service.Quest
import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.menu.MenuUtils

class FlatListQuestSlotProvider(
    private val getQuests: (Player) -> List<Quest>
) : QuestSlotProvider {
    override fun getQuestAt(
        player: Player,
        page: Int,
        location: SlotLocation,
        columnSize: Int,
        pageSize: Int
    ): Quest? {
        val index = MenuUtils.rowColumnToSlot(
            row = location.row,
            column = location.column,
            columns = columnSize
        ) + (page - 1) * pageSize

        return getQuests(player).filter { it.gui.isEnabled }.getOrNull(index)
    }

    override fun getPages(player: Player, pageSize: Int): Int =
        ((getQuests(player).size + pageSize - 1) / pageSize).coerceAtLeast(1)
}
