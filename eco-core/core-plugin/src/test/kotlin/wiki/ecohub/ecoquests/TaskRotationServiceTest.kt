package wiki.ecohub.ecoquests

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TaskRotationServiceTest {
    private val pool = listOf(template("a"), template("b"), template("c"))

    @Test
    fun `full pool keeps config order`() {
        val miner = quest(rules = rules(pool = options(*pool.toTypedArray())))
        val services = TestServices(miner)

        assertEquals(listOf("a", "b", "c"), services.rotation.tasksOf(miner).map { it.template.id })
        assertTrue(services.fake.saved.isEmpty())
    }

    @Test
    fun `picks and saves the amount`() {
        val miner = quest(rules = rules(pool = options(*pool.toTypedArray()), taskAmount = 2))
        val services = TestServices(miner)
        val picked = services.rotation.tasksOf(miner)

        assertEquals(2, picked.map { it.template.id }.toSet().size)
        assertEquals(picked.map { "${it.template.id}:10" }, services.fake.saved[miner.keys])
    }

    @Test
    fun `saved choice is restored`() {
        val miner = quest(rules = rules(pool = options(*pool.toTypedArray()), taskAmount = 1))
        val services = TestServices(miner)
        services.fake.saved[miner.keys] = listOf("c:10")

        services.rotation.load(listOf(miner))

        assertEquals(listOf("c"), services.rotation.tasksOf(miner).map { it.template.id })
    }

    @Test
    fun `saved outside pool is redrawn`() {
        val miner = quest(rules = rules(pool = options(*pool.toTypedArray()), taskAmount = 1))
        val services = TestServices(miner)
        services.fake.saved[miner.keys] = listOf("c:99")

        services.rotation.load(listOf(miner))

        assertEquals("10", services.rotation.tasksOf(miner).single().xpExpression)
    }

    @Test
    fun `resettable keeps saved tasks`() {
        val miner = quest(rules = rules(pool = options(*pool.toTypedArray()), taskAmount = 1, resetTime = 60))
        val services = TestServices(miner)
        services.fake.saved[miner.keys] = listOf("broken", "c:99")

        services.rotation.load(listOf(miner))

        assertEquals("99", services.rotation.tasksOf(miner).single().xpExpression)
    }

    @Test
    fun `task of finds tasks in use`() {
        val miner = quest(rules = rules(pool = options(*pool.toTypedArray()), taskAmount = 1))
        val services = TestServices(miner)
        services.fake.saved[miner.keys] = listOf("b:10")
        services.rotation.load(listOf(miner))

        assertEquals("b", services.rotation.taskOf(miner, "b")?.run { template.id })
        assertNull(services.rotation.taskOf(miner, "a"))
        assertEquals(3, services.rotation.poolOf(miner).size)
    }

    @Test
    fun `release saves and empties`() {
        val miner = quest(rules = rules(pool = options(*pool.toTypedArray())))
        val services = TestServices(miner)

        services.rotation.release()

        assertTrue(services.rotation.tasksOf(miner).isEmpty())
        assertEquals(listOf("a:10", "b:10", "c:10"), services.fake.saved[miner.keys])
    }
}
