# TFC Ore Outline

[English](README.md) | [简体中文](readme-zh.md)

TFC Ore Outline is a client-only prospecting helper for Minecraft 1.21.1,
NeoForge, and TerraFirmaCraft 4.2.x.

Holding the trigger item in the main hand and right-clicking a block scans a
loaded-chunk sphere around that block. TFC ore blocks are shown through walls
as outlines for ten seconds; the HUD also shows an aggregated resource summary
above the experience bar.

## Controls

- Right-click with the trigger item: scan.
- Shift + mouse wheel with the trigger item: change detection radius.

The trigger item, timings, colors, line width, and scan radius can be configured
in-game from the mod list: **Mods > TFC Ore Outline > Config**. The same values
are stored in `config/tfc_ore_outline-client.toml`. Configuration changes made
while the client is running are picked up without restarting; changing the
trigger item clears the previous scan result.

## Development

```bash
./gradlew build
./gradlew runClient
```

The project targets Java 21. `runClient` also installs Patchouli as a runtime
dependency because TFC requires it.

## Implementation decisions

- The scan is a Euclidean sphere centered on the clicked block.
- Only the main hand triggers a scan.
- Scanning runs only on the logical client and sends no network packets.
- Scan results are validated again against the current client level before
  rendering. Broken or replaced blocks disappear immediately.
- Sneaking does not trigger by default, preserving TFC's Shift + right-click
  ingot-pile interaction.
- A successful scan starts the vanilla hotbar cooldown overlay. The overlay is
  visual only: mod cooldown checks do not suppress the trigger item's original
  use behavior.
- Small ore groundcover and surface deposits are excluded by default; both have
  separate opt-in toggles.
- Third-party blocks in `#c:ores` are excluded by default.
- The summary is sorted by count and limited to five categories by default.
- The first version targets the vanilla NeoForge renderer and does not claim
  compatibility with shader packs or all third-party HUD mods.
- Rendering uses a dedicated no-depth line render type with color-only writes;
  terrain depth is never modified.
