package com.willfp.ecoquests.global

import com.willfp.eco.core.data.ServerProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.quests.Quest
import java.util.concurrent.ConcurrentHashMap

/**
 * The XP each server has added to a global task.
 *
 * The keys are created on load, because eco only moves keys it knows about when an owner changes
 * the data handler.
 */
internal class GlobalShares(private val quest: Quest, private val keyPrefix: String) {
    private val keys = ConcurrentHashMap<String, PersistentDataKey<String>>()

    init {
        GlobalServers.allIds.forEach { key(it) }
    }

    val local: Double
        get() = read(GlobalServers.localId)

    val others: Double
        get() = GlobalServers.otherIds.sumOf { read(it) }

    val total: Double
        get() = GlobalServers.allIds.sumOf { read(it) }

    /**
     * This server's place among the servers that added XP, from 0, or null if it added none.
     */
    val turn: Int?
        get() = GlobalServers.allIds.filter { read(it) > 0 }.sorted().indexOf(GlobalServers.localId).takeIf { it >= 0 }

    /**
     * Add up to [amount] to this server's share, which can't go over [capacity]. Returns what was
     * added.
     */
    fun add(amount: Double, capacity: Double): Double {
        val epoch = quest.resetEpoch
        var added = 0.0

        ServerProfile.load().compute(key(GlobalServers.localId)) { saved ->
            val previous = GlobalXp.amountIn(epoch, saved)
            added = (capacity - previous).coerceIn(minimumValue = 0.0, maximumValue = amount)
            GlobalXp(epoch, previous + added).serialize()
        }

        return added
    }

    /**
     * Fetch what other servers have saved again. Blocks on the database.
     */
    fun refresh() {
        val profile = ServerProfile.load()

        for (key in GlobalServers.otherIds.map { key(it) }) {
            profile.invalidate(key)
            profile.read(key)
        }
    }

    private fun read(serverId: String): Double =
        GlobalXp.amountIn(quest.resetEpoch, ServerProfile.load().read(key(serverId)))

    private fun key(serverId: String) = keys.computeIfAbsent(serverId) { id ->
        PersistentDataKey(
            plugin.createNamespacedKey("${keyPrefix}_xp_$id"),
            PersistentDataKeyType.STRING,
            ""
        )
    }
}
