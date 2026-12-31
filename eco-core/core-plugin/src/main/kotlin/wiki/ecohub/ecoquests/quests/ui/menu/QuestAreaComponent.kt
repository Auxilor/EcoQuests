package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.quests.service.Quest
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.component.PositionedComponent
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.slot.Slot

class QuestAreaComponent(
    config: Config,
    private val provider: QuestSlotProvider,
    private val slotOf: (Quest) -> Slot?
) : PositionedComponent {
    private val row = config.getInt("top-left.row")
    private val column = config.getInt("top-left.column")

    override val locations = listOf(SlotLocation(row, column))

    override val rowSize = config.getInt("bottom-right.row") - row + 1
    override val columnSize = config.getInt("bottom-right.column") - column + 1

    private val pageSize = rowSize * columnSize

    fun getPages(player: Player): Int = provider.getPages(player, pageSize)

    override fun getSlotAt(row: Int, column: Int, player: Player, menu: Menu): Slot? =
        provider.getQuestAt(
            player,
            menu.getPage(player),
            SlotLocation(row = row, column = column),
            columnSize,
            pageSize
        )?.let(slotOf)
}
