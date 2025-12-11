# Claude Bridge

A RuneLite plugin that exposes Old School RuneScape game state over HTTP, enabling AI agents (like Claude) to observe and eventually interact with the game.

## Overview

Claude Bridge serves as an interface between OSRS and external AI agents, providing real-time game state information through a simple HTTP API. This allows AI systems to "see" what's happening in the game and make decisions based on that information.

**Current Status**: Phase 1 - Read-only observation of player position and inventory

## Features

- **Real-time State Updates**: Game state refreshed every game tick (~600ms)
- **Thread-Safe**: Safely bridges RuneLite's game thread and HTTP request threads
- **Simple JSON API**: Easy to consume from any programming language
- **Lightweight**: Minimal performance impact on game client
- **Configurable**: Adjust server port via RuneLite settings

## API Endpoints

### GET /state

Returns current game state including player position and inventory.

**Response (200 OK)**:
```json
{
  "timestamp": 1702345678901,
  "player": {
    "x": 3222,
    "y": 3218,
    "plane": 0,
    "animation": -1,
    "health": 30,
    "healthScale": 30,
    "status": "idle"
  },
  "inventory": [
    {
      "id": 995,
      "name": "Coins",
      "quantity": 10000,
      "slot": 0
    },
    {
      "id": 1323,
      "name": "Iron scimitar",
      "quantity": 1,
      "slot": 1
    }
  ]
}
```

**Response (503 Service Unavailable)** - When not logged in:
```json
{
  "error": "Service unavailable",
  "message": "Game state not available (not logged in or initializing)"
}
```

### GET /health

Health check endpoint.

**Response**:
```json
{
  "status": "ok",
  "timestamp": 1702345678901
}
```

## Installation

### Prerequisites

- Java 11 or higher
- Gradle (wrapper included)
- RuneLite client

### Building

```bash
cd claude-bridge
./gradlew plugin
```

### Installing the Plugin

```bash
# Copy the built JAR to RuneLite plugins directory
cp build/libs/claude-bridge-1.0.0.jar ~/.runelite/plugins/

# Restart RuneLite and enable the plugin in the settings
```

### Development Installation

For active development, create a symlink:
```bash
ln -s $(pwd)/build/libs/claude-bridge-1.0.0.jar ~/.runelite/plugins/
```

Then rebuild and restart RuneLite after each change.

## Configuration

Configure the plugin via RuneLite's plugin settings:

- **Server Port**: HTTP server port (default: 8080)
- **Enable CORS**: Allow cross-origin requests for web UIs (default: true)

## Usage Example

```bash
# Test the API
curl http://localhost:8080/health
curl http://localhost:8080/state

# Use with Claude or other AI agents
# The AI can now observe game state and make decisions
```

## Architecture

### Components

- **ClaudeBridgePlugin**: Main plugin class, handles lifecycle and event subscriptions
- **StateCollector**: Extracts game state from RuneLite Client API
- **GameStateCache**: Thread-safe cache bridging game thread and HTTP threads
- **HttpServer**: Javalin-based HTTP server
- **StateEndpoint**: Handles /state endpoint requests

### Thread Safety

- **Game Thread** (single writer): Updates cache via `onGameTick` event
- **HTTP Threads** (multiple readers): Read from cache on requests
- **Solution**: `ReentrantReadWriteLock` for safe concurrent access

### State Update Strategy

State is updated every game tick (~600ms) because:
- OSRS game state only changes on ticks
- Higher frequency polling adds no value
- Balances freshness with performance

## Future Roadmap

### Phase 2: Extended Observation
- Skills (levels, XP, boosted levels)
- Nearby NPCs (name, position, health)
- Game objects (trees, rocks, doors, etc.)
- Equipment
- Prayer points and active prayers
- Combat stats

### Phase 3: Action API
- POST endpoints for game actions
- Click simulation
- Item usage
- Chat messages
- Authentication & rate limiting

### Phase 4: Full Autonomy
- WebSocket support for real-time streaming
- Event-driven updates
- Complete action API
- AI agent decision framework

## Technical Details

### Dependencies

- **Kotlin**: 1.9.22
- **Javalin**: 5.6.3 (HTTP server)
- **Gson**: 2.10.1 (JSON serialization)
- **RuneLite Client**: latest.release

### Build Configuration

- **Java Target**: 11
- **Kotlin JVM Target**: 11
- **Build Tool**: Gradle with Kotlin DSL

## Contributing

Contributions welcome! This is an experimental project exploring AI agents playing OSRS.

### Development Setup

1. Clone the repository
2. Open in IntelliJ IDEA
3. Gradle will automatically download dependencies
4. Build with `./gradlew build`
5. Test in RuneLite

## License

MIT License - See LICENSE file for details

## Disclaimer

This plugin is for educational and research purposes. Users are responsible for complying with RuneLite and OSRS terms of service.

## Credits

Built with [RuneLite](https://runelite.net/) - the open-source OSRS client

---

**Project Goal**: Enable AI agents (like Claude) to observe and eventually play Old School RuneScape autonomously.
