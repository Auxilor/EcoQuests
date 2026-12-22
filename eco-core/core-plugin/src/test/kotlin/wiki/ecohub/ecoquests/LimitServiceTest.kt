package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.quests.service.LimitService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

class LimitServiceTest {
    private val player = mockk<Player> { every { uniqueId } returns UUID.randomUUID() }
    private var calculated = 0
    private var active = 0

    private val limits = LimitService({ calculated++ + 2 }) { active }

    @Test
    fun `no permissions plugin no cache`() {
        limits.getMaxActiveQuests(player)
        limits.getMaxActiveQuests(player)

        assertEquals(2, calculated)
    }

    @Test
    fun `same permissions are cached`() {
        val version = Any()
        limits.permissionsVersion = { version }

        assertEquals(2, limits.getMaxActiveQuests(player))
        assertEquals(2, limits.getMaxActiveQuests(player))
        assertEquals(1, calculated)
    }

    @Test
    fun `new permissions recalculate`() {
        limits.permissionsVersion = { Any() }

        limits.getMaxActiveQuests(player)
        limits.getMaxActiveQuests(player)

        assertEquals(2, calculated)
    }

    @Test
    fun `forget drops the cache`() {
        val version = Any()
        limits.permissionsVersion = { version }
        limits.getMaxActiveQuests(player)

        limits.forget(player.uniqueId)
        limits.getMaxActiveQuests(player)
        limits.invalidateAll()
        limits.getMaxActiveQuests(player)

        assertEquals(3, calculated)
    }

    @Test
    fun `reached at the limit`() {
        val version = Any()
        limits.permissionsVersion = { version }
        active = 1
        assertFalse(limits.hasReachedMax(player))

        active = 2
        assertTrue(limits.hasReachedMax(player))
    }
}
