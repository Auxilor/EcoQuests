package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.quests.model.StartRefusal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StartServiceTest {
    private val first = quest("first", rules = rules(autoStarts = true))
    private val second = quest("second", rules = rules(autoStarts = true))
    private val manual = quest("manual")
    private val services = TestServices(first, second, manual)
    private val player = services.player

    @Test
    fun `refusals in order`() {
        assertNull(services.start.refusalFor(player, manual))

        services.max = 0
        assertEquals(StartRefusal.LIMIT, services.start.refusalFor(player, manual))

        services.conditionsMet = false
        assertEquals(StartRefusal.CONDITIONS, services.start.refusalFor(player, manual))

        services.progress.start(player, manual)
        assertEquals(StartRefusal.STARTED, services.start.refusalFor(player, manual))

        services.fake.completed.keys.forEach { services.fake.completed[it] = true }
        services.progress.checkCompletion(player, manual)
        assertEquals(StartRefusal.COMPLETED, services.start.refusalFor(player, manual))
    }

    @Test
    fun `auto start skips manual`() {
        services.start.autoStart(player)

        assertEquals(listOf(first, second), services.progress.activeQuests(player))
    }

    @Test
    fun `auto start stops at limit`() {
        services.max = 1

        services.start.autoStart(player)

        assertEquals(listOf(first), services.progress.activeQuests(player))
    }

    @Test
    fun `auto start needs conditions`() {
        services.conditionsMet = false

        services.start.autoStart(player)

        assertTrue(services.progress.activeQuests(player).isEmpty())
    }

    @Test
    fun `hide locked needs conditions`() {
        val locked = quest("locked", gui = gui(hidesLocked = true))
        val lockedServices = TestServices(locked)

        assertTrue(lockedServices.start.isUnlockedFor(player, locked))
        lockedServices.conditionsMet = false
        assertFalse(lockedServices.start.isUnlockedFor(player, locked))
        assertTrue(services.start.isUnlockedFor(player, manual))
    }
}
