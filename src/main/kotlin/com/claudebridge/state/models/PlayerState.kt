package com.claudebridge.state.models

data class PlayerState(
    val x: Int,
    val y: Int,
    val plane: Int,
    val animation: Int,
    val health: Int,
    val healthScale: Int,
    val status: String  // "idle", "moving", "animating", "interacting"
)
