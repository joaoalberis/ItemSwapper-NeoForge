# ItemSwapper for NeoForge

An unofficial, native NeoForge port of [tr7zw's ItemSwapper](https://github.com/tr7zw/ItemSwapper) for **Minecraft Java 1.21.1**. Hold **R** to swap the item in your hand without opening your inventory.

This port is based on the [Fabric 0.10.1 release](https://modrinth.com/mod/itemswapper/version/YjWfYbvE), not the newer upstream beta series. It does not require Fabric API or Sinytra Connector.

## Features

- **Quick swaps:** Hold **R**, point to an item, and release to swap. Open it with an empty hand to browse your inventory.
- **Block palettes and item lists:** Switch between related blocks or scroll through tools, food, potions, and other items. Middle-click a palette entry to open a related group when available.
- **Shulker support:** Swap with items in carried shulker boxes and restock the selected stack when the server supports it.
- **Custom palettes:** Use your own resource packs or disable the built-in pack in Minecraft's resource pack screen. See the [upstream pack format guide](https://github.com/tr7zw/ItemSwapper/blob/3732caa3dc1922fa2318d5bc9ab4ecb0fff081e5/docs/1.%20Resource%20Pack%20Overview.md).
- **Optional integrations:** Controlify, MidnightControls, Vivecraft, and Forgematica. Shift, Ctrl, and Alt combinations use NeoForge's native key modifiers.

## In-game screenshots

The block palettes and scrolling item lists below were captured in Minecraft 1.21.1 with this NeoForge port.

| Block variants | Dyes | Redstone |
| --- | --- | --- |
| <img src="docs/screenshots/oak-palette.png" width="200" alt="Oak blocks and building variants in the ItemSwapper palette"> | <img src="docs/screenshots/dye-palette.png" width="200" alt="Colorful dyes in the ItemSwapper palette"> | <img src="docs/screenshots/redstone-palette.png" width="200" alt="Redstone dust, repeaters, pistons, and other redstone components in a palette"> |

| Wood types | Tools | Potions |
| --- | --- | --- |
| <img src="docs/screenshots/wood-variants.png" width="200" alt="Different wood planks in a single palette"> | <img src="docs/screenshots/tool-list.png" width="200" alt="Scrolling list of tools with the iron shovel selected"> | <img src="docs/screenshots/potion-list.png" width="200" alt="Scrolling list showing separate potion effects and durations"> |

## Requirements and setup

- Minecraft Java Edition **1.21.1**
- Java **21**
- NeoForge **21.1.268**, the tested version

1. Build the mod using the instructions below.
2. Copy the game JAR from `build/libs/` into your NeoForge profile's `mods/` folder. Do not copy the `-sources.jar`.
3. In Survival, hold oak planks and put oak stairs in the main inventory. Hold **R**, point to the stairs, and release **R**.
4. Change the key in Minecraft's Controls or adjust behavior in the mod's configuration screen.

## Multiplayer

| Server setup | What to expect |
| --- | --- |
| Vanilla 1.21.1 | Ordinary inventory swaps only, where allowed. No special shulker access. |
| NeoForge 1.21.1 with this port | Inventory swaps, shulker swaps, and restock. With a full inventory, **Clear Slot** can put the held stack into an eligible shulker with space. |
| Fabric 1.21.1 with ItemSwapper 0.10.1 | Ordinary swaps, shulker swaps, and restock were tested. |
| Paper 1.21.1 with ItemSwapperPlugin 0.2.1 | Ordinary swaps, shulker swaps, and restock were tested. |

For a NeoForge server, install the port on both client and server for shulker features. Server owners can disable shulker operations or disallow ItemSwapper through the server configuration.

## Development

```sh
./gradlew build
./gradlew runGameTestServer
```

On Windows, use `gradlew.bat` instead. The build creates the game JAR and the corresponding sources JAR in `build/libs/`. Use `./gradlew runClient` to open a development client.

The port was compared with Fabric 0.10.1 in real Minecraft clients, in single-player and on local dedicated servers. Controller and VR integrations were exercised with simulated input, not physical devices.

## Credits and license

- **tr7zw and contributors**: original ItemSwapper.
- **Xisumavoid**: original concept. **LizardOfOz**: design. **Stridey**: textures. **DnatorGames**: logo. **Ratty**: resource pack contributions.
- **João Albéris**: unofficial NeoForge port.

See [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md) for attribution, the upstream license, and bundled library notices.
