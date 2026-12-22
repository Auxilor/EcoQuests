package wiki.ecohub.ecoquests.quests.integration

import wiki.ecohub.ecoquests.quests.service.LimitService
import net.luckperms.api.LuckPermsProvider
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.ExternalProvider

/** Caches active quest limits until LuckPerms reports a player's permissions changed. */
class LuckPermsIntegration(private val limits: LimitService) : ExternalProvider {
    override fun onLoad(plugin: BaseEcoPlugin) {
        val playerAdapter = LuckPermsProvider.get().getPlayerAdapter(Player::class.java)

        limits.permissionsVersion = { playerAdapter.getPermissionData(it) }
    }
}
