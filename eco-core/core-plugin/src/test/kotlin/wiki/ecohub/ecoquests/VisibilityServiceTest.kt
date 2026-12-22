package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.quests.service.Quest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VisibilityServiceTest {
    private val hidden = quest("hidden", gui = gui(isEnabled = false, isAlways = true))
    private val always = quest("always", gui = gui(isAlways = true))
    private val locked = quest("locked", gui = gui(isAlways = true, hidesLocked = true))
    private val kept = quest("kept", gui = gui(showsCompleted = true))
    private val plain = quest("plain")
    private val services = TestServices(always, hidden, kept, locked, plain)
    private val player = services.player

    private fun complete(vararg quests: Quest) {
        for (quest in quests) {
            services.progress.start(player, quest)
            services.rotation.tasksOf(quest).forEach { services.fake.completed[it.keys] = true }
            services.progress.checkCompletion(player, quest)
        }
    }

    @Test
    fun `always and active are shown`() {
        services.progress.start(player, plain)

        assertEquals(listOf(always, locked, plain), services.visibility.shownQuests(player))
    }

    @Test
    fun `locked hides until unlocked`() {
        services.conditionsMet = false

        assertEquals(listOf(always), services.visibility.shownQuests(player))
    }

    @Test
    fun `completed shown only if kept`() {
        complete(always, kept, hidden)

        assertEquals(listOf(kept, locked), services.visibility.shownQuests(player))
        assertEquals(listOf(always, kept), services.visibility.shownCompletedQuests(player))
    }
}
