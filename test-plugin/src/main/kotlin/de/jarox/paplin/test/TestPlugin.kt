package de.jarox.paplin.test

import de.jarox.paplin.PaplinPlugin
import java.io.File

class TestPlugin : PaplinPlugin() {
    override fun enable() {
        val tests =
            ServerTests(this).apply {
                commandTests()
                eventTests()
                schedulerTests()
                purpurTests()
                chatTests()
                dataTests()
                itemTests()
                guiTests()
                scoreboardTests()
                countdownTests()
                coroutineTests()
                configTests()
            }

        // Runs with the first tick, when the server is ready
        server.scheduler.runTask(
            this,
            Runnable {
                tests.run { results ->
                    File(System.getProperty("paplin.test.report")).writeText(results.joinToString("\n"))
                    server.shutdown()
                }
            },
        )
    }
}
