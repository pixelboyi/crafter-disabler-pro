# Crafter Slot Disabler — Minecraft Java 26.2 (Fabric)

Adds two buttons to the Crafter GUI:

- **Fill** — disables all 9 slots at once (the dark X state, same as right-clicking each one manually)
- **Clear** — re-enables all 9 slots at once

This is identical to right-clicking every empty slot one by one — just one click instead of nine.

## Build

Requires JDK 21.

```bash
unzip crafter-slot-disabler.zip
cd crafter-autofill
./gradlew build        # Mac/Linux
gradlew.bat build      # Windows
```

Jar: `build/libs/crafter-slot-disabler-1.0.0.jar`

## Install

1. Fabric Loader ≥ 0.16.0 for Minecraft 26.2
2. Fabric API for 26.2
3. Drop the jar into `.minecraft/mods/`
