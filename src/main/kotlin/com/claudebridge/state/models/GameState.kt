package com.claudebridge.state.models

data class GameState(
    val timestamp: Long,
    val player: PlayerState,
    val inventory: List<ItemState>
)
