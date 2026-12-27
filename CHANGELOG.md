# Changelog

All notable changes to **Sawayaka** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.1.1] - 2026-12-27

### Changed

- Changed the text in Discord links, donation links, and others.

## [1.1.0] - 2026-12-25

### Added

- Portal sparkle attraction for Ender Eyes, ready End portals, and active Nether portals (glow only, no smoke).
- Looping glow sparks on dropped items until pickup.
- Global smooth particle fade-out so ambient effects do not disappear instantly.
- Stronger default density for landing dust, slime trails, and related impact effects.
- Modrinth update checker via Mod Menu.
- Built-in Indonesian language pack (`id_id`) with a Language option in Settings (default remains English).
- About tab actions for Donate, Discord, and Report a Bug.
- Built-in UI click sound for Settings interactions.

### Changed

- Settings UI now uses rounded cards, bold gradient titles, tab bounce on switch, and smooth scrolling.
- Settings open and close transitions use short fade and scale motion.
- Sliders follow drag input smoothly.
- Particle presentation is tuned for clearer readability at normal play distance while keeping culling and render distance controls.

## [1.0.0] - 2026-12-24

### Added

- Particle culling and configurable particle render distance.
- Per-feature toggles with intensity, density, threshold, and volume controls where relevant.
- Sparks on fire, campfires, candles, torches, and related fire blocks.
- Soft dust emission from glowstone and redstone blocks.
- Updated smoke treatment aligned with a softer campfire-style look.
- Sleeping Z particles and optional snore for players and villagers.
- Slime movement trails.
- Magic particles around Allay and Vex.
- Fluff burst when shearing sheep.
- Extra sparks, smoke, and flame detail on burning entities.
- Running dust clouds for sprinting players and selected mobs.
- Landing dust clouds on falls past a configurable height.
- Heartbeat feedback at three hearts or below.
- Occasional stomach growl at three hunger or below.
- Spectator-style shader while wearing a creeper head, or an Enderman head when Supplementaries is present.
- Built-in ambient sounds packaged in the JAR.
- Optional resource-pack overrides under the `sawayaka` namespace.
- Volume controls for ambient sound categories.
- Custom in-game Settings UI with glass-blur presentation and tabbed categories.
- Settings categories for General, Blocks, Entities, Player, Visual, Sounds, and About.
- Live apply for most toggles and sliders.
- Mod Menu integration to open the custom settings screen.
- Fabric-only, client-side support for Minecraft 26.3.

---

Developed with ❤️ by XzeelArcadia.  
GitHub : https://github.com/Xzeel  
Instagram : @xzeelarcadia.id
