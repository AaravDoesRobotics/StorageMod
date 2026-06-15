# Hypixel Storage Mod — 1.21.11 Forge

Opens your Hypixel Skyblock **Ender Chest** and **Backpacks** in a custom GUI
that mimics the `/storage` command layout.

---

## Features

| Feature | Detail |
|---|---|
| Keybind | `` ` `` (backtick/tilde key) — rebindable in Controls |
| Ender Chest | Pages 1–3, navigable with `<` / `>` arrows and numbered tabs |
| Backpacks | Slots 1–6 shown in a 3×2 grid below the Ender Chest |
| Item tooltips | Hover over any slot for the full item tooltip |
| Server-synced | Sends `/storage` to Hypixel when you open the GUI so items populate |

---

## Requirements

- **Minecraft 1.21.11** (Java Edition)
- **Forge 51.0.33+** for 1.21.11
- Java 21

---

## Building from Source

```bash
# 1. Clone / download the project folder
cd HypixelStorageMod

# 2. Generate IDE run configs (optional)
./gradlew genIntellijRuns   # or genEclipseRuns

# 3. Build the mod jar
./gradlew build

# Output: build/libs/HypixelStorageMod-1.0.0.jar
```

---

## Installation

1. Install **Minecraft Forge 1.21.11** from https://files.minecraftforge.net
2. Copy `HypixelStorageMod-1.0.0.jar` into your `.minecraft/mods/` folder
3. Launch the game with the Forge profile
4. Join Hypixel (`mc.hypixel.net`) and start Skyblock

---

## Usage

| Action | How |
|---|---|
| Open Storage GUI | Press `` ` `` (backtick) — or rebind in **Options → Controls** |
| Switch EC page | Click `<` / `>` arrows, or click the numbered page tabs |
| View item info | Hover over any slot |
| Close GUI | Press `Escape` |

The mod automatically sends `/storage` to Hypixel when you open the GUI,
so item data loads from the server just like it would normally.

---

## How It Works

```
[Keybind pressed]
      │
      ▼
ClientEventHandler.onClientTick()
      │
      ├─ Opens StorageGui  (custom Screen with EC pages + backpack grid)
      │
      └─ Sends /storage to Hypixel server
             │
             ▼
      Server opens a chest container
             │
             ▼
      ChatMixin intercepts ClientboundOpenScreenPacket
             │
             └─ Cancels vanilla chest screen (our GUI is already open)
```

Item stacks from the server container are read each render frame via
`Minecraft.getInstance().player.containerMenu`, so the GUI stays live.

---

## Customisation

| What | Where |
|---|---|
| Default keybind | `KeyBindings.java` → `GLFW.GLFW_KEY_GRAVE_ACCENT` |
| Panel colours | `StorageGui.java` → `drawPanel()` / `drawSlot()` hex constants |
| Number of EC pages | `StorageGui.java` → `EC_PAGES` constant |
| Number of backpacks | `StorageGui.java` → `BP_COUNT` constant |

---

## Project Structure

```
src/main/java/com/storagemod/
├── StorageMod.java                  ← Mod entry point
├── client/
│   ├── KeyBindings.java             ← Keybind registration
│   └── gui/
│       └── StorageGui.java          ← Main GUI screen
├── events/
│   └── ClientEventHandler.java      ← Tick handler + chat listener
└── mixin/
    └── ChatMixin.java               ← Packet intercept to prevent double-open
```

---

## License

MIT — free to use, modify, and redistribute.
