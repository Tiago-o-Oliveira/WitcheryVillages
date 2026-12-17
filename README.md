# Lootr for 1.7.10 (unofficial backport)

Per-player loot chests for Minecraft 1.7.10 / Forge 10.13.4.1614.
Every player gets their own loot from world-generated chests, so the first person to find a dungeon doesn't take everything.

Original mod: [Lootr](https://github.com/LootrMinecraft/Lootr) by noobanidus and contributors (MIT). This port is based on the 1.12.2 branch.

## Requirements
- Forge 1.7.10 (10.13.4.1614)
- **UniMixins** (already in GTNH and most GTNH-based packs)

## How it works on 1.7.10
1.7.10 has no loot tables: structures fill chests immediately via Forge's `ChestGenHooks`.
Lootr mixes into `ChestGenHooks.getItems` and `WeightedRandomChestContent.generateChestContents` to learn which
category filled each world-gen chest, then at the end of the tick swaps the chest for a Lootr chest that remembers the category.
Every player who opens it gets an independent roll of that category, stored per world in `data/lootr/`.

Some mods build their own private `ChestGenHooks` instead of a registered category (Runic Dungeons does this). Looking
that category up later would give an empty chest, so Lootr copies the mod's loot pool onto the chest and rolls that copy
for every player.

Chests filled by hand (mods that don't use `ChestGenHooks`, such as Roguelike Dungeons) are converted too, but since they
can't be re-rolled, each player gets their own copy of the original contents (toggle: `convertUntaggedChests`). Lootr
watches every chest placed while a chunk is being populated, so chests that a large structure puts into neighbouring,
already generated chunks are caught as well.

Every converted chest also keeps a copy of its original contents as a fallback, used if its category can no longer be
rolled (for example after a MineTweaker script empties it).

Compatibility written for (checked against their code, not yet in game): Runic Dungeons 1.1.7b, Roguelike Dungeons 1.7.0-GTNH, and the YUNG-style structure ports.

Lootr chests are not `IInventory`, so hoppers, pipes and AE2/GT machines can't extract from or insert into them.

## Features
- Loot chest and trapped loot chest, with the "opened" texture shown only to players who already looted that chest
- Sneak + right-click to show a chest as unopened again (cosmetic)
- Breaking requires sneaking (or can be disabled entirely); fake players blocked by default
- Config: category blacklist (bonus chest by default), dimension white/blacklist, blast resistance, comparator output
- `/lootr chest [category]`, `/lootr trapped [category]`, `/lootr clear <player|uuid>`, `/lootr categories`, `/lootr info`

## Not ported (yet)
- Mineshaft minecart chests (1.7.10 mineshafts use chest minecarts, not chest blocks)
- Decay / refresh timers, shulker boxes, advancements (don't exist in 1.7.10)

## Building
GTNH ExampleMod template / RetroFuturaGradle: `./gradlew build` → `build/libs/lootr-<version>.jar`
