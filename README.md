<p align="center">
  <img src=".github/assets/sawayaka.png" width="256" alt="Sawayaka Logo">
</p>

<h1 align="center">Sawayaka</h1>
<p align="center"><em>Immersive ambient effects sparks, dust, magic, snores, heartbeats and more.</em></p>

<p align="center">
  <a href="https://github.com/Xzeel/Sawayaka/releases"><img src="https://shieldcn.dev/github/Xzeel/Sawayaka/release.svg?label=Release&color=5EEAD4" alt="Releases"></a>
  <img src="https://shieldcn.dev/github/Xzeel/Sawayaka/downloads.svg?label=Downloads&color=5EEAD4" alt="Downloads">
  <img src="https://shieldcn.dev/github/Xzeel/Sawayaka/stars.svg?label=Stars&color=5EEAD4" alt="Stars">
  <img src="https://shieldcn.dev/github/Xzeel/Sawayaka/license.svg?label=License&color=5EEAD4" alt="License">
  <img src="https://shieldcn.dev/badge/Loader-Fabric.svg?color=5EEAD4" alt="Loader">
</p>

<div align="center">

**Sawayaka** is a client-side Fabric mod for Minecraft 26.3 that layers small ambient details onto ordinary moments in the world. Fire throws soft sparks. Sleeping players and villagers show quiet Z particles. Slimes leave a visible trail. Dropped items keep a looping glow until someone picks them up. Portals pull sparkle inward without smoke. Low health and low hunger add restrained audio cues. The goal is a world that feels slightly more alive, without changing gameplay rules or requiring a server install.

The mod ships with built-in sounds, a custom glass-blur settings UI, and English plus Indonesian strings you can switch from the config panel.

The name **Sawayaka** (**さわやか**) comes from **Japanese** and means “fresh”, “refreshing”, or “crisp”. reflecting the mod philosophy of light, clean, and pleasant ambient details.

</div>

## What it adds

**Environment and Blocks**
- Sparks on fire, campfires, candles, and torches
- Soft dust from glowstone and redstone blocks
- Updated smoke treatment closer to modern campfire style
- Portal sparkle on ready End portals and active Nether portals, drawn toward the center
- Ender eye related sparkle near portal frames

**Entities and Items**
- Slime trails that read clearly at normal play distance
- Magic particles around Allay and Vex
- Fluff when a sheep is sheared
- Extra sparks, smoke, and flame detail on burning entities
- Running dust under sprinting players and selected mobs
- Larger landing dust clouds on hard falls
- Looping glow sparks on dropped items until pickup

**Player status**
- Heartbeat when health is at three hearts or below
- Occasional stomach growl when hunger is at three or below
- Sleep Z particles and optional snore for players and villagers
- Spectator-style shader while wearing a creeper head, or an Enderman head when Supplementaries is present

**Presentation rules**
- Particle culling and configurable render distance
- Smooth fade-out on Sawayaka particles so effects do not pop off
- Every major effect can be toggled; many expose intensity, density, or volume controls

## Settings UI

Open the in-game panel from Mod Menu or the bound key. The layout uses rounded cards, a bold gradient title, horizontal tabs with a short bounce on switch, and smooth scrolling. Sliders track continuously while dragged. Clicks play a built-in UI sound from the jar.

Tabs cover general performance, blocks, entities, player status, visual extras, sounds, and about. The about tab includes links for donate, Discord, and bug reports. Language can be set to English or Indonesian and applies live to mod UI and feedback text.

## Compatibility

- Minecraft 26.3
- Fabric Loader and Fabric API for that version
- Client-side only; safe to omit on a dedicated server
- Soft support for Supplementaries (Enderman head shader), Iris and other shader packs, resource pack overrides, and Mod Menu
- Modrinth update notice appears in Mod Menu when a newer version is available

Not supported : Forge, NeoForge, and Minecraft versions other than 26.3.

## Performance

Effects respect culling and distance limits. Environment particles are rate-limited. Item spark loops and portal sparkle scale down when many sources are visible at once. UI motion stays short so the panel feels responsive rather than heavy.

## Authors and license

Authors : **XzeelArcadia** and **Lumistra Labs**  
License : [**GNU General Public License v3.0 (GPL-3.0)**](LICENSE)

Inspired by Subtle Effects and Aurae, built as a focused Fabric-only alternative for 26.3 with a custom settings surface and built-in audio.
