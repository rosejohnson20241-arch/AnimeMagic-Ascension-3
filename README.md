# Anime Magic: Ascension

An anime-inspired magic mod prototype for **Minecraft 1.21.1**, **NeoForge 21.1.172**, and **Java 21**.

## Current playable abilities

- **Astral Burst** — area magic damage with knockback, flash, and end-rod particles.
- **Void Step** — collision-checked forward blink with portal particles.
- **Crimson Arc** — forward slash with flame and sweep particles.
- **Celestial Guard** — temporary resistance, speed, and regeneration.

## Controls

- Right-click with the Arcane Focus to cast the selected spell.
- Sneak + right-click to cycle to the next spell.
- Find the Arcane Focus in the **Anime Magic** creative tab.

## Build

Requires JDK 21 and internet access on the first build so Gradle can download NeoForge.

- Windows: `gradlew.bat build`
- Linux/macOS: `./gradlew build`

The built JAR is written to `build/libs/`.

## Roadmap

The current repository is an early gameplay prototype. The planned expansion includes a custom legendary staff, a 30-spell roster, a dedicated on-screen spell-selection interface, cooldowns, and more elaborate spell effects. Those features are not yet implemented. The current abilities use vanilla particles and sounds; custom models, animation rigs, and audio still need to be added.

The God Wand is a gameplay-quality reference only; its proprietary code and assets are not included.
