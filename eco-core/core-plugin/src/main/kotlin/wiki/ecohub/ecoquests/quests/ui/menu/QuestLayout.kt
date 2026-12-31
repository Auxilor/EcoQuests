package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.quests.service.Quest
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.menu.MenuUtils
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/**
 * Merges positioned quests (gui.position) and auto-placed quests into a
 * single per-player grid. Position validity (bounds/collisions) is computed
 * once, at construction, against all quests regardless of visibility.
 * Per-player visibility and page contents are computed lazily and cached
 * until [invalidate] is called. An invalid gui.quest-area config (already
 * warned in init) gives one empty page instead of looping forever trying to
 * drain the auto-placement queue into a page that can never hold any slots.
 */
class QuestLayout(
    areaConfig: Config,
    allQuests: List<Quest>,
    private val getVisibleQuests: (Player) -> List<Quest>,
    private val logger: Logger
) : QuestSlotProvider {
    private val topLeftRow = areaConfig.getInt("top-left.row")
    private val topLeftColumn = areaConfig.getInt("top-left.column")
    private val rowSize = areaConfig.getInt("bottom-right.row") - topLeftRow + 1
    private val columnSize = areaConfig.getInt("bottom-right.column") - topLeftColumn + 1
    private val pageSize = rowSize * columnSize

    init {
        if (pageSize <= 0) {
            logger.warning(
                "gui.quest-area has a non-positive size (rowSize=$rowSize, columnSize=$columnSize) - " +
                    "check that bottom-right is below/right of top-left in config.yml. " +
                    "The quest GUI will show no quests until this is fixed."
            )
        }
    }

    // questId -> (page, localRow, localColumn), only for quests whose configured
    // gui.position passed bounds/collision validation.
    private val validatedPositions: Map<String, Triple<Int, Int, Int>> = validate(allQuests)

    // Cache of the full per-page grid for a player, valid until invalidate() is called.
    private val cache = ConcurrentHashMap<UUID, List<Map<Int, Quest>>>()

    private fun validate(allQuests: List<Quest>): Map<String, Triple<Int, Int, Int>> {
        val result = mutableMapOf<String, Triple<Int, Int, Int>>()
        val seen = mutableMapOf<Triple<Int, Int, Int>, String>()

        for (quest in allQuests) {
            val position = quest.gui.position ?: continue
            val key = Triple(
                first = position.page,
                second = position.row - topLeftRow + 1,
                third = position.column - topLeftColumn + 1
            )
            val existing = seen[key]
            val where = "gui.position (page ${position.page}, row ${position.row}, column ${position.column})"

            if (position.page < 1 || key.second !in 1..rowSize || key.third !in 1..columnSize) {
                logger.warning(
                    "Quest '${quest.id}' has $where outside gui.quest-area bounds; " +
                        "falling back to automatic placement."
                )
            } else if (existing != null) {
                logger.warning(
                    "Quest '${quest.id}' has $where colliding with quest '$existing'; " +
                        "falling back to automatic placement."
                )
            } else {
                seen[key] = quest.id
                result[quest.id] = key
            }
        }

        return result
    }

    private fun buildPages(player: Player): List<Map<Int, Quest>> {
        if (pageSize <= 0) {
            return listOf(emptyMap())
        }

        val visible = getVisibleQuests(player)
        val positionedByPage = visible.filter { validatedPositions.containsKey(it.id) }
            .groupBy { validatedPositions.getValue(it.id).first }
        val autoQueue = ArrayDeque(visible.filterNot { validatedPositions.containsKey(it.id) })
        val maxPositionedPage = positionedByPage.keys.maxOrNull() ?: 1

        val pages = mutableListOf<Map<Int, Quest>>()
        var page = 1

        while (page <= maxPositionedPage || autoQueue.isNotEmpty()) {
            val grid = mutableMapOf<Int, Quest>()

            for (quest in positionedByPage[page].orEmpty()) {
                val (_, localRow, localColumn) = validatedPositions.getValue(quest.id)
                grid[MenuUtils.rowColumnToSlot(row = localRow, column = localColumn, columns = columnSize)] = quest
            }

            for (slotIndex in 0 until pageSize) {
                if (slotIndex !in grid && autoQueue.isNotEmpty()) {
                    grid[slotIndex] = autoQueue.removeFirst()
                }
            }

            pages.add(grid)
            page++
        }

        if (pages.isEmpty()) {
            pages.add(emptyMap())
        }

        return pages
    }

    private fun pagesFor(player: Player): List<Map<Int, Quest>> =
        cache.computeIfAbsent(player.uniqueId) { buildPages(player) }

    fun invalidate(player: Player) {
        cache.remove(player.uniqueId)
    }

    override fun getQuestAt(
        player: Player,
        page: Int,
        location: SlotLocation,
        columnSize: Int,
        pageSize: Int
    ): Quest? = pagesFor(player).getOrNull(page - 1)
        ?.get(MenuUtils.rowColumnToSlot(row = location.row, column = location.column, columns = this.columnSize))

    override fun getPages(player: Player, pageSize: Int): Int = pagesFor(player).size
}
