# Firma: Civilization (Unofficial Port)

An **unofficial** port of [Firma: Civilization](https://gitlab.com/alekiponi1/FirmaCiv) by alekiponi to
**Minecraft 1.21.1, NeoForge and TerraFirmaCraft 4.2**, made by Travelboy22.

Firma: Civilization adds the boats of a TerraFirmaCraft world: dugout canoes carved from logs and burnt out, kayaks,
rowboats and sloops built on shipwright's scaffolding, sails driven by TFC's own wind, anchors, cleats for mooring and
towing, ship's cannons, and navigation instruments that stand in for the coordinates TFC hides.

All the credit for the mod belongs to its authors:

- **Firma: Civilization** by alekiponi, with Traister101 and EERussianGuy ([GitLab](https://gitlab.com/alekiponi1/FirmaCiv)).
- **aleki's Nifty Ships**, the ship library it is built on, by alekiponi and Traister101
  ([GitLab](https://gitlab.com/alekiponi1/alekiships)).
- The first 1.21.1 port of Firma: Civilization by **izharus** ([GitHub](https://github.com/izharus/FirmaCiv/tree/port/1.21.1)),
  which this port starts from.

This port is not made or supported by the original authors. Please report problems with it here, not to them.
If Firma: Civilization ever gets an official 1.21.1 release, use that instead: this port has its own mod id
(`firmacivport`) so the two can never be mixed up, and it refuses to load next to the official mod.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.234 or newer |
| [TerraFirmaCraft](https://www.curseforge.com/minecraft/mc-mods/terrafirmacraft) | 4.2.15 or newer 4.2.x |
| [Patchouli](https://www.curseforge.com/minecraft/mc-mods/patchouli) | required by TFC (the field guide) |

aleki's Nifty Ships 2.0.0 is **included** in the jar (see "Why Nifty Ships is bundled" below); do not install it
separately. JEI and Jade are supported but optional.

## Features

### Dugout canoe (copper age)
1. Place three stripped softwood logs in a horizontal row (Douglas fir, pine, palm, spruce, sequoia, kapok, mangrove,
   white cedar, willow).
2. Use a **saw** on each log until it is roughed out, then an **axe** until the inside is carved.
3. Light it with a **firestarter**. It smoulders for as long as a TFC pit kiln takes, then becomes a canoe.

Two seats; the rear one steers. A canoe paddle in hand speeds it up, two paddlers more so. Repair it with lumber.

### Kayak
Crafted as an item (waterproofed hide, lumber and string) and placed on water like a boat. One seat, the fastest boat
for one person with a kayak paddle. Breaking it gives the item back, so you can carry it overland.

### Rowboat (iron age)
1. Lay six **sloped shipwright's scaffolding** in a 2 by 3 ring, all sloping inward (the field guide shows the layout).
2. Add four **planks** of a hardwood to each frame (acacia, ash, aspen, birch, blackwood, chestnut, hickory, maple, oak,
   rosewood, sycamore).
3. Hold a **hammer** in the off hand and add four **copper bolts** to each frame.
4. Place two **oarlocks** in the middle. The frames become a rowboat.

Fit up to two **oars** by using them on the boat. Three seats; the rower sits facing backwards. Seats can hold animals,
or a chest, barrel, large vessel or other container instead.

### Sloop (steel age)
1. Build the larger hull of flat and sloped scaffolding shown in the field guide, finish every frame with planks and
   bolts, and place four **cleats** on it. The hull becomes a sloop under construction.
2. Use the blue hammer marker with each material in turn: keel (stripped logs), deck (planks), bowsprit, mast and boom
   (stripped logs), mainsail (medium sail), jib (small sail), stern and bow railings (lumber), anchor, rigging (jute rope).

The sloop has a walkable deck, a hold for blocks, six cannon ports, four cleats, an anchor and two sails.
Walk to the mast and use the sail icons to raise or lower the sails, then take the helm at the stern:
forward and back let the main sheet out and haul it in, left and right turn the rudder.
The wind is TerraFirmaCraft's, so it changes with the place and the weather; a gauge on screen shows it.
The windlass at the bow lowers and raises the anchor.

### Cannon
Crafted from three cannon barrels, lumber and wrought iron rods. Place it on one of a sloop's cannon ports (or on the
ground). Load it with gunpowder, unrefined paper as wadding and a cannonball, then fire it with flint and steel.

### Mooring and towing
Use a lead on a boat's cleat, then on a fence post to moor it, or keep holding it to tow the boat. Two cleats tied to
two posts make a dock.

### Navigation
TerraFirmaCraft worlds have no coordinates on the debug screen by default (see `forceReducedDebugInfo`). Instead:
- **Sextant**: your latitude (north and south).
- **Navigator's Timepiece**: your longitude (east and west), and the time at the prime meridian on its dial.
- **Barometer**: your height above or below sea level.

Readings have a small error and appear in chat; click a reading to copy it. 90 degrees is one TFC climate band
(20,000 blocks with the default climate scale).

### Building blocks
Thatch roofing (angled, stairs and slab) and wooden roofing for every TFC wood. Shipwright's scaffolding (sloped and
flat). Canals: water sources can form side by side at sea level, so a dug channel fills.

## Items and blocks
Canoe paddle, kayak paddle, kayak, oar, oarlock, cleat, anchor, copper bolt, jute rope, small and medium sail,
large waterproof hide, cannon barrel, cannon, cannonball, sextant, navigator's timepiece, barometer, compass (points
to true north), sloped and flat shipwright's scaffolding, thatch roofing, wooden roofing.
Recipes are in JEI and the TFC field guide's Firma: Civilization category. Vanilla boats and TFC's own boats are
disabled by default.

## Config

`firmacivport-server.toml` (a server config: it lives in each world's `serverconfig` folder, and a copy in
`defaultconfigs` applies to new worlds):

| Option | Default | What it does |
|---|---|---|
| `canoeWoodRestriction` | true | Only softwoods can be carved into canoes. False allows any log. |
| `shipWoodRestriction` | true | Only hardwoods make rowboats and sloops. False allows any wood. |
| `forceReducedDebugInfo` | true | Forces the reducedDebugInfo game rule, hiding coordinates. False gives them back. |
| `disableVanillaBoatFunctionality` | true | Vanilla and TFC boats can't be used. |
| `changeLatitudeLongitudeBasedOnClimateConfig` | true | Navigation readings follow the world's TFC climate scale. |
| `enableParallelSourceCreationAtSeaLevel` | true | Lets water sources form side by side at sea level, for canals. |

aleki's Nifty Ships adds `alekiships-server.toml` (`windAffectsBoatsWithNoAnchor`, `eagerEntityMultiblockValidation`)
and `alekiships-client.toml` (`tillerControlScheme`, `debugDisplayUnits`).

## For modpack makers

Almost everything is data. Override any of these from a datapack (or KubeJS `ServerEvents.recipes` with
`event.custom(...)`, which accepts every recipe type below as plain JSON):

| What | Where |
|---|---|
| Hull layouts that turn frames into a rowboat or a sloop under construction | `data/firmacivport/recipe/entity_multiblock/{rowboat,construction_sloop}/<wood>.json` (type `alekiships:entity_multiblock_recipe`) |
| Sloop construction stages and their materials | `data/firmacivport/alekiships/construction/sloop/<wood>.json` |
| Boat woods, repair materials, textures and drops | `data/firmacivport/alekiships/{boat_material,boat_variant,construction_variant}/` and `loot_table/entities/` |
| Cannon ammunition | `data/firmacivport/alekiships/entity_input/cannon.json` |
| Which items can be placed in a boat seat as a container | data map `data/alekiships/data_maps/item/compartment_placeable.json` |
| Wind model per dimension | data map `data/alekiships/data_maps/dimension_type/wind_model.json` (`firmacivport:tfc` is TFC's wind) |
| Which logs make canoes | block tags `firmacivport:can_make_canoe` and `firmacivport:can_make_canoe_unrestricted` |
| Saws and axes for carving | item tags `firmacivport:saws`, `firmacivport:axes` |
| Anvil, barrel, heating and crafting recipes | `data/firmacivport/recipe/` (TFC recipe types) |

Example KubeJS script, a cheaper cannon recipe (cannon ammunition itself is a datapack file, see the table):

```js
ServerEvents.recipes(event => {
  event.remove({ output: 'firmacivport:cannon' })
  event.shaped('firmacivport:cannon', ['BBB', 'LRL'], {
    B: 'firmacivport:cannon_barrel', L: '#tfc:lumber', R: '#c:rods/wrought_iron'
  })
})
```

This port has no KubeJS plugin of its own: every recipe type above already works with `event.custom`, and the boat
definitions are datapack registries that KubeJS can ship as data files.

## Compatibility notes
- **Not compatible with the official Firma: Civilization** (mod id `firmaciv`): NeoForge stops with a clear message if
  both are installed.
- **aleki's Nifty Ships**: bundled. If a pack also has a separate Nifty Ships jar, NeoForge loads only one; this port is
  tested with the bundled 2.0.0 build and declares `[2.0.0,2.1)`.
- Worlds from the 1.20.1 mod can't be converted: Minecraft has no 1.20.1 to 1.21.1 world upgrade for modded entities,
  and the ids are different.
- Towing a sloop with a rowboat (planned by izharus) is not included.

## Why Nifty Ships is bundled
Nifty Ships 2.0.0 for 1.21.1 has never been released: it only exists as unfinished source on its `dev/1.21` branch.
There is nothing on CurseForge or Modrinth to depend on, and uploading someone else's library as a separate project
would muddy who maintains it. The port also fixes several bugs in that exact development build (see below), so it
must ship with the build it was tested against. The library is built from its unmodified source (commit
`e85245038bee`) and included inside this jar with NeoForge's jar-in-jar; its mod id stays `alekiships`.

## Fixes over the source ports
Kept from izharus' port: TFC salt, fresh and spring water count as water for buoyancy and fall damage; smooth movement
of other players' boats and precise turning; players standing on a moving deck are carried; containers are placed on
the server; cannon and sloop construction no longer eat the whole stack; calm wind no longer crashes; chest sounds;
mooring with vanilla leads.

New in this port:
- Using a boat's hull now reaches the seat or container you are pointing at. Before, most clicks hit the hull and did
  nothing, because seats sit inside the hull's box.
- Moored boats are held by the lead. Before, the wind carried them off until the lead snapped (the fence knot changed
  type in 1.21).
- The sloop's helmsman keeps control after sitting still for ten seconds. Before, the sails could no longer be trimmed.
- Firma: Civilization's cannon can be mounted on a sloop.
- Animals, cannons and armor stands on a seat sit at the right height (they were placed far above the boat).
- Empty seats keep their timers when the world saves.
- Boats feel TFC's wind in the right direction (it was turned 90 degrees), everywhere, also after a boat changes
  dimension.
- Canals fill correctly on both sides; the sextant shows its sighting view again; a large vessel's shift-click uses
  all nine slots; burning canoes update for every player.
- Canoe end pieces show correctly while carving; carving works with the saw or axe in either hand.
- Plain messages when a hull is assembled or not yet finished.
- Sneak-using a block with an empty hand (for example taking a pot off a TFC fire pit) is no longer taken over by the
  hull assembly check, which now only runs on scaffolding, oarlocks and cleats.

## Building from source
Java 21. The bundled library is built from `alekiships/` automatically:

```
./gradlew build
```

The jar is `build/libs/firmacivport-<version>+1.21.1.jar`. `./gradlew runClient` starts a dev client and
`./gradlew runGameTestServer` runs the GameTests.

## Branches
`1.21.1` only. For Minecraft 1.20.1 use the original Firma: Civilization.

## License
MIT, as the originals. See `LICENSE.txt` and `THIRD_PARTY_NOTICES.md`. Firma: Civilization and aleki's Nifty Ships are
Copyright (c) 2022 Hyper Dash (alekiponi). Port changes by izharus and Travelboy22 are released under the same license.
