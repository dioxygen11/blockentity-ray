# Development status

Last updated 31 December 2026.

**Status:** Working, but the 1.20.1 build has no record of being tested in game.

## Testing

- Earlier code loaded a world on 1.21.11 and 26.1.2
- The current code builds in Docker (checked 31 December 2026)
- "Loaded a world" means the game started with the mod and entered a world. Each feature was not retested one by one

## Next steps

1. Test the 1.20.1 build in game
2. Rename the language key `key.category.blockentity-ray.controls` to `key.categories.blockentity-ray` so the Controls screen shows the category name
3. Replace the template description in `fabric.mod.json`

## Building

You need JDK 17. To build without installing Java, use Docker:

```bash
docker run --rm -v "$PWD":/project -w /project eclipse-temurin:17-jdk sh gradlew build --no-daemon
```

The mod is written to `build/libs/`. Files ending in `-sources.jar` are not for the `mods` folder.

The Minecraft, loader, Fabric API and mod versions are set in `gradle.properties`. Keep `depends` in `src/main/resources/fabric.mod.json` in line with them.
