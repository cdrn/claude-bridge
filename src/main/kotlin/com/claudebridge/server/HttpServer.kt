package com.claudebridge.server

import com.claudebridge.state.GameStateCache
import io.javalin.Javalin

class HttpServer(
    private val port: Int,
    private val stateCache: GameStateCache
) {
    private var app: Javalin? = null

    fun start() {
        app = Javalin.create { config ->
            config.showJavalinBanner = false
            config.http.defaultContentType = "application/json"
        }.apply {
            // GET /state - returns current game state
            get("/state") { ctx -> StateEndpoint.handleGetState(ctx, stateCache) }

            // GET /health - health check endpoint
            get("/health") { ctx ->
                ctx.json(mapOf("status" to "ok", "timestamp" to System.currentTimeMillis()))
            }

            // Exception handling
            exception(Exception::class.java) { e, ctx ->
                ctx.status(500).json(mapOf(
                    "error" to "Internal server error",
                    "message" to (e.message ?: "Unknown error")
                ))
            }
        }

        app?.start(port)
    }

    fun stop() {
        app?.stop()
        app = null
    }
}
