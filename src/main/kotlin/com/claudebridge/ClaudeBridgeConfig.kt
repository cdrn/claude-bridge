package com.claudebridge

import net.runelite.client.config.Config
import net.runelite.client.config.ConfigGroup
import net.runelite.client.config.ConfigItem

@ConfigGroup("claudebridge")
interface ClaudeBridgeConfig : Config {

    @ConfigItem(
        keyName = "port",
        name = "Server Port",
        description = "HTTP server port number"
    )
    fun port(): Int = 8080

    @ConfigItem(
        keyName = "enableCors",
        name = "Enable CORS",
        description = "Allow cross-origin requests (for web UIs)"
    )
    fun enableCors(): Boolean = true
}
