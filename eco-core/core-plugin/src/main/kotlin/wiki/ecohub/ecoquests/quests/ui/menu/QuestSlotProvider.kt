package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.quests.service.Quest
import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.helper.SlotLocation

interface QuestSlotProvider {
    fun getQuestAt(player: Player, page: Int, location: SlotLocation, columnSize: Int, pageSize: Int): Quest?

    fun getPages(player: Player, pageSize: Int): Int
}
