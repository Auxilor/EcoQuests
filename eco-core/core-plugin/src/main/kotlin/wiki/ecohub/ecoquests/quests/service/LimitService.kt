package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.api.limit.QuestLimitsManager
import wiki.ecohub.ecoquests.quests.model.hasReachedLimit
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.entity.Player

/**
 * How many quests each player may have active at once. Cached per player while a permissions
 * plugin reports their permissions unchanged.
 */
class LimitService(
    private val calculate: (Player) -> Int,
    private val activeCount: (Player) -> Int
) : QuestLimitsManager {
    private val cache = ConcurrentHashMap<UUID, CachedMax>()

    /**
     * Returns an object that is replaced whenever the player's permissions change, or null when
     * no permissions plugin provides one, which disables the cache.
     */
    @Volatile
    var permissionsVersion: ((Player) -> Any)? = null

    /** [player]'s limit; -1 means no limit. */
    override fun getMaxActiveQuests(player: Player): Int {
        val version = permissionsVersion?.invoke(player)
        val cached = cache[player.uniqueId]?.takeIf { version != null && it.version === version }

        return cached?.max ?: calculate(player).also { max ->
            if (version != null) {
                cache[player.uniqueId] = CachedMax(version, max)
            }
        }
    }

    override fun hasReachedMax(player: Player): Boolean =
        hasReachedLimit(max = getMaxActiveQuests(player), active = activeCount(player))

    fun invalidateAll() {
        cache.clear()
    }

    fun forget(player: UUID) {
        cache.remove(player)
    }

    private class CachedMax(val version: Any, val max: Int)
}
