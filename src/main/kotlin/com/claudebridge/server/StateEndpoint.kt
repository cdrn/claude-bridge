package com.claudebridge.server

import com.claudebridge.state.GameStateCache
import com.google.gson.Gson
import io.javalin.http.Context

object StateEndpoint {
    private val gson = Gson()

    fun handleGetState(ctx: Context, stateCache: GameStateCache) {
        val state = stateCache.getState()

        if (state == null) {
            ctx.status(503).json(mapOf(
                "error" to "Service unavailable",
                "message" to "Game state not available (not logged in or initializing)"
            ))
            return
        }

        ctx.status(200).json(state)
    }
}
