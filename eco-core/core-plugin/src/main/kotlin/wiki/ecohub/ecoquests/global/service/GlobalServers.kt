package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.ServerProfile

/**
 * The servers that share global quest progress.
 *
 * Each server only writes its own share of the progress, so servers on one database can never
 * overwrite each other.
 */
class GlobalServers(private val key: PersistentDataKey<List<String>>) {
    val localId: String
        get() = ServerProfile.load().getLocalServerID()

    val otherIds: List<String>
        get() = ServerProfile.load().read(key) - localId

    val allIds: List<String>
        get() = otherIds + localId

    /** Fetches the server list again, adding this server if it is missing. Blocks on the database. */
    fun refresh() {
        val profile = ServerProfile.load()
        val id = localId

        profile.invalidate(key)

        if (id !in profile.read(key)) {
            profile.compute(key) { (it + id).distinct() }
        }
    }
}
