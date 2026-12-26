# Sable Ragdolls

This is an unofficial Fabric port of [Sable Ragdolls](https://github.com/Leo-T22/sable-player-ragdoll) for Minecraft 1.21.1.

Sable Ragdolls is a mod that adds player and mob ragdolls powered by Sable's physics system.
This project is still early and experimental. The goal is to keep the core mod small while giving addon developers enough hooks to trigger ragdolls from their own gameplay.

Documentation for the original NeoForge mod lives in the [project wiki](https://github.com/Leo-T22/sable-player-ragdoll/wiki).

## Requirements

- Minecraft 1.21.1 and Java 21
- Fabric Loader 0.18.4 or newer, and Fabric API
- Sable 2.0.3 or newer for Fabric

## Building

`./gradlew build` builds the mod and runs the game tests. The jar is written to `build/libs`.

## License

This port is licensed under the [GNU General Public License, version 3](LICENSE), with an additional permission to link with Minecraft and Sable that is set out in [NOTICE](NOTICE).

It is based on Sable Ragdolls by Leonardoinc22 and contributors, which is licensed under the [Apache License, Version 2.0](LICENSES/Apache-2.0.txt).
