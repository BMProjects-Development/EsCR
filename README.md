# Essential Craft: Reimagined (escr)

## What is it?

Essential Craft: Reimagined is a mod that created entirely from scratch by me (AlgorithmLX).

The original idea belongs to Essential Craft 3 and the developer Modbder.

The idea for 4-th part of version 1.12.2 belongs to TheLMiffy1111.

## Development setup

Use JDK 25 for both Gradle and IntelliJ IDEA. Open the repository as a Gradle project. The wrapper downloads Gradle automatically. On Windows, replace `./gradlew` with `.\gradlew.bat`.

- `./gradlew universalJar` builds `build/libs/ECR-1.0.0+mc26.3.jar` for Fabric and NeoForge. Each loader selects its own nested JAR. Architectury Loom uses the unobfuscated Minecraft 26.3 classes.
- `./gradlew odditiesJar` builds the optional `EsCR-Oddities` universal add-on. Install it alongside ECR.
- `./gradlew build` builds both mods and runs the checks.
- `./gradlew :bootstrap-fabric:runClient` or `./gradlew :bootstrap-neoforge:runClient` starts a development client. Use `runServer` for a dedicated server.

Edit YAML under `runtime/src/main/resources`. The `team.0mods.yaml2json` plugin generates JSON during resource processing. Use `#$json_flat` for dotted translation keys, `.` for the parent key, and `#$json_lowercase` to lowercase the generated keys.

## Authors

Original mod: Modbder, TheLMiffy1111.

Code: AlgorithmLX

Textures: IWaithI and DeadBlack1

## Copyright

All terms and licenses are outlined in [LICENSE.txt](./LICENSE.txt)

---

This project is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.
