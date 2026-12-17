# Witchery Villages (1.7.10)

An addon for **Witchery 0.24.1** that brings Witchery into villages, built to work with AstroTibs' **Village Names**.

Witchery already adds an apothecary (with its own villager and trades), a book shop, a witch hut, a keep, watchtowers,
village walls and guards to villages, and Village Names already gives villages names and biome-specific buildings. This
mod fills the gaps between them.

## Witchery buildings in each biome's materials (needs Village Names)

Village Names builds desert, taiga, savanna, snowy, jungle and swamp villages from the right materials, but buildings
that other mods add the vanilla way (Witchery's apothecary, book shop, witch hut, keep, watchtower and walls, Forestry's
bee house, and so on) stay oak and cobblestone. With this mod, every such building asks Village Names which block to
use for the village's biome, so a Witchery keep in a taiga village is built of spruce and one in a desert of sandstone.

This also applies to vanilla's legacy houses and to other mods' village buildings. Modded substitutes (for example Et
Futurum blocks) are never picked, so nothing new is introduced. Turn it off with `restyleVillageBuildings`.

## New village buildings

They appear in vanilla villages and in Village Names villages alike.

* **Herbalist's cottage:** a timber cottage with a kettle, a witch's oven, a distillery, bookshelves and a chest of
  ingredients, books and seeds. Behind it is a fenced garden of fully grown belladonna, mandrake, wolfsbane, wormwood and
  garlic around a water channel of artichokes. Witchery's apothecary lives there.
* **Hunter's lodge:** a log cabin with bunks, a silver sword and a stake on the wall, a garlic garland, and a chest of
  stakes, silver and holy bolts, silver dust, wolfsbane, garlic and sometimes hunter's clothes or a crossbow pistol. A
  Witchery village guard is stationed there.
* **Wayside shrine:** a small roofed shrine with a chalice on a pedestal, two candelabras and an offering chest, with
  wild Witchery plants growing around it.

Fully grown mandrakes behave as Witchery intends: breaking one at night can wake it.

## Config (`config/witcheryvillages.cfg`)

* `general.restyleVillageBuildings` (true)
* For each building (`herbalist`, `hunters_lodge`, `wayside_shrine`): `enabled`, `weight`, `min`, `max`
* `herbalist.apothecary` (true): an apothecary lives in the cottage; otherwise a vanilla priest
* `hunters_lodge.guards` (1): Witchery village guards at the lodge

### Choosing which village types get which buildings (Village Names)

Village Names' `Component Village Types` setting (in its village generator config) limits a modded building to some
village types. For example, to keep witchy buildings out of desert and savanna villages:

```
witcheryvillages.world.HerbalistCottage|plains taiga snowy jungle swamp
witcheryvillages.world.HuntersLodge|plains taiga snowy swamp
com.emoniph.witchery.worldgen.ComponentVillageWitchHut|swamp taiga
```

## Requirements

Forge 1.7.10 and Witchery 0.24.1. Village Names 4.4 is optional; without it, only the new buildings are added. Needed
on the server (and in single player); clients connecting to a server don't need it.

## Building

`./gradlew build` (Java 21 to run Gradle; the mod targets Java 8). Witchery and Village Names are compiled against from
CurseForge (through Curse Maven) and never included in the jar.

## License

MIT. Witchery is by Emoniph and Village Names by AstroTibs; neither is part of this project.
