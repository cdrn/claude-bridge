package com.claudebridge.state

import com.claudebridge.state.models.GameState
import com.claudebridge.state.models.ItemState
import com.claudebridge.state.models.PlayerState
import net.runelite.api.Client
import net.runelite.api.InventoryID
import net.runelite.api.Player

class StateCollector(private val client: Client) {

    fun collectState(): GameState? {
        val player = client.localPlayer ?: return null

        // Collect player state
        val playerState = collectPlayerState(player)

        // Collect inventory
        val inventory = collectInventory()

        return GameState(
            timestamp = System.currentTimeMillis(),
            player = playerState,
            inventory = inventory
        )
    }

    private fun collectPlayerState(player: Player): PlayerState {
        val location = player.worldLocation

        return PlayerState(
            x = location.x,
            y = location.y,
            plane = location.plane,
            animation = player.animation,
            health = player.healthRatio,
            healthScale = player.healthScale,
            status = when {
                player.isInteracting -> "interacting"
                player.animation != -1 -> "animating"
                player.poseAnimation != player.idlePoseAnimation -> "moving"
                else -> "idle"
            }
        )
    }

    private fun collectInventory(): List<ItemState> {
        val container = client.getItemContainer(InventoryID.INVENTORY)
            ?: return emptyList()

        return container.items.mapIndexedNotNull { index, item ->
            if (item.id == -1) {
                null // Empty slot
            } else {
                ItemState(
                    id = item.id,
                    name = client.getItemDefinition(item.id)?.name ?: "Unknown",
                    quantity = item.quantity,
                    slot = index
                )
            }
        }
    }
}
