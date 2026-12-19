package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.event.PlayerQuestCancelEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestResetEvent
import wiki.ecohub.ecoquests.api.event.QuestResetEvent
import io.mockk.every
import io.mockk.mockk
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@Suppress("F010")
@ExtendWith(MainThread::class)
class ApiEventsTest {
    private val player = mockk<Player>()
    private val miner = quest("miner")

    @Test
    fun `cancel is cancellable`() {
        val event = PlayerQuestCancelEvent(player, miner)
        assertFalse(event.isCancelled)

        event.isCancelled = true

        assertTrue(event.isCancelled)
        assertSame(miner, event.quest)
        assertSame(PlayerQuestCancelEvent.handlerList, event.handlers)
    }

    @Test
    fun `player reset is sync on main`() {
        val event = PlayerQuestResetEvent(player, miner)

        assertFalse(event.isAsynchronous)
        assertSame(player, event.player)
        assertSame(miner, event.quest)
        assertSame(PlayerQuestResetEvent.handlerList, event.handlers)
    }

    @Test
    fun `player reset is async off it`() {
        every { Bukkit.isPrimaryThread() } returns false

        assertTrue(PlayerQuestResetEvent(player, miner).isAsynchronous)
    }

    @Test
    fun `quest reset follows thread`() {
        val event = QuestResetEvent(miner)

        assertFalse(event.isAsynchronous)
        assertSame(miner, event.quest)
        assertSame(QuestResetEvent.handlerList, event.handlers)

        every { Bukkit.isPrimaryThread() } returns false
        assertTrue(QuestResetEvent(miner).isAsynchronous)
    }
}
