package com.willfp.ecoquests.global

import com.willfp.eco.core.data.ServerProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.ecoquests.plugin

/**
 * The servers that share global quest progress.
 *
 * Each server only writes its own share of the progress, so servers on one database can never
 * overwrite each other.
 */
internal object GlobalServers {
    private val serversKey = PersistentDataKey(
        plugin.createNamespacedKey("global_quest_servers"),
        PersistentDataKeyType.STRING_LIST,
        emptyList()
    )

    val localId: String
        get() = ServerProfile.load().localServerID

    val otherIds: List<String>
        get() = ServerProfile.load().read(serversKey) - localId

    val allIds: List<String>
        get() = otherIds + localId

    /**
     * Fetch the server list again, adding this server if it is missing. Blocks on the database.
     */
    fun refresh() {
        val profile = ServerProfile.load()
        val id = localId

        profile.invalidate(serversKey)

        if (id !in profile.read(serversKey)) {
            profile.compute(serversKey) { (it + id).distinct() }
        }
    }
}
