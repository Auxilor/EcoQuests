package wiki.ecohub.ecoquests.quests.ui.menu

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.component.PositionedComponent
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.ui.text.formatEco

/** The button that opens the completed quests menu. */
class QuestInfoComponent(
    config: Config,
    openCompleted: (Player) -> Unit
) : PositionedComponent {
    private val baseItem = Items.lookup(config.getString("item"))

    private val slot = slot({ player, _ ->
        baseItem.getItem().clone().modify {
            setDisplayName(config.getString("name").formatEco(player, formatPlaceholders = true))
            addLoreLines(config.getStrings("lore").formatEco(player, formatPlaceholders = true))
        }
    }) {
        onLeftClick { player, _, _, _ -> openCompleted(player) }
    }

    override val isEnabled = config.getBoolOrNull("enabled") != false
    override val locations = config.getSlotLocations()

    override fun getSlotAt(row: Int, column: Int) = slot
}
