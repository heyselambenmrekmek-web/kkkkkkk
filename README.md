# Bread Motion 0.1.0

Original client-side first-person hand and held-item animation mod for Minecraft Java 26.3 + Fabric.

## What is included in this first source build

- A first-person render hook targeting Minecraft 26.3's `FirstPersonHandsAndItemsRenderer`.
- Procedural idle breathing and walk sway with separate left/right-hand phase.
- Separate pose profiles for placeable blocks, food, drinks, pickaxes, shovels, hoes, brushes, buckets, maps, fishing rods, shears and spyglasses.
- Jump/fall and landing response, plus item-switch transition with a short ease-out motion.
- Use motions for eating, drinking, brushing and looking through a spyglass.
- Editable config at `config/breadmotion.properties`.

This is an original implementation. It does not bundle or copy code, assets, scripts, models or animation packs from Punchy, Hold My Items or Locomotion. It uses the general design ideas of per-item poses, procedural movement and easing, implemented independently.

The initial release intentionally focuses on everyday and utility items. Items outside the resolver keep Minecraft's vanilla first-person rendering. Important limitation: this prototype applies transforms to the vanilla arm-and-item render pose as a unit. It gives each supported item category a different overall hold pose, but does not yet move the held model independently from the arm, animate individual fingers, or provide custom hand meshes. Those features need a deeper hook into the 26.3 render pipeline and still require in-game validation.

## Requirements

- Minecraft Java 26.3
- Fabric Loader 0.20.1 or newer (metadata minimum: 0.19.5)
- Java Development Kit 25
- Gradle 9.x compatible with Fabric Loom 1.19-SNAPSHOT (use a current Gradle 9 release)

The build follows the official Fabric 26.3 project structure and uses the non-remapping `net.fabricmc.fabric-loom` plugin. Minecraft 26.x uses Mojang's built-in class names, so this project does not declare Yarn mappings.

## Build on Windows

1. Install a JDK 25 and make sure `java -version` reports 25.
2. Install a current Gradle 9.x release compatible with Fabric Loom 1.19-SNAPSHOT and make sure `gradle --version` works.
3. Open Command Prompt in this folder.
4. Run `build.bat` or run `gradle build`.
5. The mod JAR will be created in `build/libs/`.

## Build on Linux/macOS

Install JDK 25 and a current Gradle 9.x release, then run:

```bash
gradle build
```

The mod JAR will be in `build/libs/`.

## Configuration

After the first launch, edit `config/breadmotion.properties`:

```properties
enabled=true
walkingMotion=true
idleMotion=true
itemPoses=true
useMotion=true
intensity=1.0
```

`intensity` accepts values from `0.0` to `1.5`. Restart the game after editing.

## Current verification status

The source structure, metadata JSON, mixin descriptor and animation math have been checked. Java source was also compiled with `javac --release 21` against lightweight temporary API stubs; this only checks Java syntax and the assumed method/field shapes, not linkage against the real game. A real Minecraft/Gradle build and in-game launch were not possible in the file-generation environment because it only has Java 21, no Gradle installation, and no network access to fetch JDK 25 or Loom dependencies. No JAR is included because a fabricated or unverified JAR would be misleading. Build it with the requirements above and test it in a disposable 26.3 profile before using it with a regular world.
