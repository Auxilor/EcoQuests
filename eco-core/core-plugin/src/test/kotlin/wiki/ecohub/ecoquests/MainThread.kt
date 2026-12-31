package wiki.ecohub.ecoquests

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext

/** Runs each test as if on the server thread, so events that check the thread can be made. */
class MainThread : BeforeEachCallback, AfterEachCallback {
    override fun beforeEach(context: ExtensionContext) {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    override fun afterEach(context: ExtensionContext) {
        unmockkStatic(Bukkit::class)
    }
}
