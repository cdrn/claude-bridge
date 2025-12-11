package com.claudebridge.state

import com.claudebridge.state.models.GameState
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

class GameStateCache {
    private val lock = ReentrantReadWriteLock()
    private var cachedState: GameState? = null

    fun updateState(newState: GameState?) {
        lock.write {
            cachedState = newState
        }
    }

    fun getState(): GameState? {
        return lock.read {
            cachedState
        }
    }

    fun clearState() {
        lock.write {
            cachedState = null
        }
    }
}
