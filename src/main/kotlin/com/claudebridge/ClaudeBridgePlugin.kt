package com.claudebridge

import com.claudebridge.server.HttpServer
import com.claudebridge.state.GameStateCache
import com.claudebridge.state.StateCollector
import com.google.inject.Provides
import net.runelite.api.Client
import net.runelite.api.GameState
import net.runelite.api.events.GameStateChanged
import net.runelite.api.events.GameTick
import net.runelite.client.config.ConfigManager
import net.runelite.client.eventbus.Subscribe
import net.runelite.client.plugins.Plugin
import net.runelite.client.plugins.PluginDescriptor
import org.slf4j.LoggerFactory
import javax.inject.Inject

@PluginDescriptor(
    name = "Claude Bridge",
    description = "Exposes game state over HTTP for AI integration",
    tags = ["utility", "api", "http"]
)
class ClaudeBridgePlugin : Plugin() {

    @Inject
    private lateinit var client: Client

    @Inject
    private lateinit var config: ClaudeBridgeConfig

    private lateinit var httpServer: HttpServer
    private lateinit var stateCache: GameStateCache
    private lateinit var stateCollector: StateCollector

    companion object {
        private val log = LoggerFactory.getLogger(ClaudeBridgePlugin::class.java)
    }

    override fun startUp() {
        log.info("Claude Bridge starting up...")

        // Initialize components
        stateCache = GameStateCache()
        stateCollector = StateCollector(client)
        httpServer = HttpServer(config.port(), stateCache)

        // Start HTTP server
        try {
            httpServer.start()
            log.info("Claude Bridge HTTP server started on port {}", config.port())
        } catch (e: Exception) {
            log.error("Failed to start HTTP server", e)
        }
    }

    override fun shutDown() {
        log.info("Claude Bridge shutting down...")

        // Stop HTTP server
        try {
            httpServer.stop()
            log.info("Claude Bridge HTTP server stopped")
        } catch (e: Exception) {
            log.error("Failed to stop HTTP server", e)
        }
    }

    @Subscribe
    fun onGameTick(event: GameTick) {
        // Update cached state on every game tick (~600ms interval)
        try {
            val newState = stateCollector.collectState()
            stateCache.updateState(newState)
        } catch (e: Exception) {
            log.error("Failed to update game state", e)
        }
    }

    @Subscribe
    fun onGameStateChanged(event: GameStateChanged) {
        // Clear cache when logging out
        if (event.gameState != GameState.LOGGED_IN) {
            stateCache.clearState()
            log.info("Game state cleared (logged out)")
        }
    }

    @Provides
    fun provideConfig(configManager: ConfigManager): ClaudeBridgeConfig {
        return configManager.getConfig(ClaudeBridgeConfig::class.java)
    }
}
