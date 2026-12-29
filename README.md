# Minecraft Calendar (Fabric 26.3)

**Status:** the date rules were tested on their own. The full mod has NOT been compiled or run in Minecraft.

## Build
1. Install a Java 25 JDK.
2. Open a terminal in this folder. Windows: `gradlew.bat build`. Mac/Linux: `./gradlew build`
3. The mod is `build/libs/mccalendar-1.0.0.jar`.

## Install
Install Fabric Loader for 26.3, then put the mod jar and Fabric API (26.3) in your `mods` folder.

## How it works
- A new world starts on December 1, 1 BC. After December 31 comes January 1, AD 1 (there is no year 0).
- One Minecraft day is one date. It changes at Minecraft midnight. Years always have 365 days.
- Winter Dec 21 - Mar 20, Spring Mar 21 - May 31, Summer Jun 1 - Aug 31, Autumn Sep 1 - Dec 20.
- About 6 in 10 winter days have a blizzard, and December 21 always does.
- Snowdrifts pile up to 2 blocks deep near players, in every Overworld biome. Break them
  (a shovel is fastest) to clean up. They do not melt and drop nothing.

## Testing (cheats on, new world)
- `/time add 480000` jumps 20 days, to December 21 and the first blizzard.
- Set Particles to "All" in Video Settings for the full storm.
- An existing world shows a later date, based on how many days it has already played.

## Settings
Blizzard strength is at the top of `CalendarMod.java`.
