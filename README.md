# Duelbot (NeoForge 1.21.1)

Player-like sparring bots for PvP practice. Original code, not affiliated with VexBot.

## Build
Requires JDK 21.

    ./gradlew build

The jar is written to `build/libs/duelbot-1.0.0.jar`. Drop it in `mods/` on NeoForge 1.21.1.

## Use
    /duelbot spawn [kit] [difficulty] [count]
    /duelbot kits
    /duelbot clear

Kits: fists, stone, iron, diamond, netherite, axe. Difficulty: easy, normal, hard.
Needs operator permission (level 2). Bots also appear in the creative Spawn Eggs tab.
Bots ignore creative-mode players (vanilla targeting rule); test in survival.
