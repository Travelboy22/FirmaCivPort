# Firma: Civilization (Unofficial Port) 1.0.2 for Minecraft 1.21.1 (NeoForge)

## Fixed
- The sloop's anchor windlass can be worked by clicking its crank. Its click box was a 0.8 block cube at the hawse,
  forward of and outboard of the windlass the model draws, so the spool and the crank lever were outside it.
  `WindlassHitboxMixin` stretches the box aft and inboard over the spool and the crank's full swing and turns it with
  the boat. The switch itself stays where it was, so the anchor still drops from the same place.
- An open large vessel in a rowboat no longer shows the seat plank through its open top. Rowboat compartments sit on
  the seats and the vessel's floor was below the plank; `LargeVesselCompartmentRenderer` draws the open vessel's floor
  again just above the seat. Sealed vessels and vessels in other boats look as before.

# Firma: Civilization (Unofficial Port) 1.0.1 for Minecraft 1.21.1 (NeoForge)

## Fixed
- Sneaking and using a block with an empty hand works again everywhere, for example taking a pot off a TFC fire pit.
  aleki's Nifty Ships ran its hull assembly check on every such click, showed "The hull is not finished yet" and
  cancelled the click. `AssemblyClickMixin` now limits that check to blocks that can be part of a hull: shipwright's
  scaffolding (`FrameBlock`), oarlocks and cleats (`AbstractHullSideBlock`). Assembling a hull by sneak-clicking it with
  an empty hand works as before. Reported on CurseForge by commando_donut.
- New GameTests (`AssemblyClickTests`) cover both cases.

# Firma: Civilization (Unofficial Port) 1.0.0 for Minecraft 1.21.1 (NeoForge)

First release. An unofficial port by Travelboy22 of Firma: Civilization 1.0.9 (alekiponi) to NeoForge 1.21.1 and
TerraFirmaCraft 4.2, starting from izharus' port (izharus/FirmaCiv `port/1.21.1`, commit 3c763ff1, the full-feature
state with sloop, cannon, sails and navigation tools).

## Identity
- Mod id `firmacivport`, Java package `dev.travelboy.firmacivport`. Every `firmaciv:` id is now `firmacivport:`
  (item and block paths are unchanged). Declares the official mod id `firmaciv` incompatible.
- Requires NeoForge 21.1.234 or newer and TerraFirmaCraft `[4.2.15,4.3)`. Tested with TerraFirmaCraft 4.2.16.
- Bundles aleki's Nifty Ships 2.0.0 (mod id `alekiships`), built unmodified from `dev/1.21` commit e85245038bee, as
  jar-in-jar with range `[2.0.0,2.1)`. No public 1.21.1 build of the library exists.

## Fixed (new in this port, all as mixins in this mod)
- `HullClickForwardMixin`: a click on a boat hull that isn't a repair, paint or oar use goes to the compartment
  closest to the point the view ray enters the hull. Seats sit inside the hull's box, so most clicks hit the hull and
  did nothing (boarding, placing and opening cargo).
- `BoatMovementMixin` (changed): the pilot's own client always runs `tickControlBoat`. The sloop hands control to the
  server after `SloopEntity.NO_INPUT_THRESHOLD` (200) idle ticks and only that tick resets the counter, so with the
  previous gate a pilot who sat still for 10 s lost sheet and rudder control for good.
- `CannonMountMixin`: `firmacivport:cannon` can be placed on a ship's cannon slot and spawns `firmacivport:cannon`
  (ammunition `firmacivport:cannon`: gunpowder, unrefined paper, cannonball). Nifty Ships only accepted its own item.
- `SeatPassengerHeightMixin`: `EmptyCompartmentEntity.positionRider` used `getPassengerRidingPosition(p).y`, a world
  height, as a local offset. Non-player passengers (animals, cannons, armor stands) were placed one world height up.
- `MooringKnotMixin`, `MultiCleatMooringKnotMixin`: cleat pull now accepts any `BlockAttachedEntity` holder. In 1.21
  the fence knot is no longer a `HangingEntity`, so moored boats drifted until the lead snapped at 10 blocks.
- `EmptySeatSaveMixin`, `CompartmentAccessor`, `CompartmentLifespanMixin`: empty seats write `Lifespan` and
  `notRidingTicks` (the save method called `readAdditionalSaveData`); seats saved without them get the default 6000.
- Data map `data/alekiships/data_maps/dimension_type/wind_model.json` sets `minecraft:overworld` to `firmacivport:tfc`
  (TFC's `Climate.getWind`). Boats reset their wind model from this map when they change dimension.
- Canoe end pieces are sent to clients when the row is formed (block flag 2 instead of 4).
- Canoe carving skips simulated `BlockToolModificationEvent`s and checks the item in the hand actually used.
- `TFCWindModel`: the angle is now `atan2(-x, z)` of TFC's wind vector. Nifty Ships reads `Wind.angle` as a yaw
  (blowing toward `(-sin a, cos a)`); the old `atan2(z, x)` turned the wind boats feel 90 degrees away from TFC's wind.
- Canals (`Helper`, used by `FlowingFluidMixin`): the second side is checked with the counter-clockwise direction and
  the block below is read correctly, as in vanilla `FlowingFluid`.
- Sextant: `getUseDuration(ItemStack, LivingEntity)` (1.21 signature) restores the spyglass-style sighting.
- Canoe burning: the block entity ticks on the server only and sends its state changes to clients (flag 3).
- `StartFireEvent` handler no longer needs a player (fires started by other means no longer crash).
- Large vessel compartment shift-click uses the vessel's 9 slots instead of the barrel's 3.
- Field guide: shorter headings where they ran off the page at GUI scale 3 ("Sloped Scaffolding", "Anchors"), the
  anchor's anvil recipe added to the end of the sloop entry, and the Chinese rowboat entry points at the right oar recipe.
- Lang overrides for `alekiships.entityMultiblock.assembled` and `matchFail`: plain text instead of recipe ids.

## Kept from izharus' port
`BoatWindMixin` (calm wind), `EntityInputMixin` (stack handling when loading a cannon or building a sloop),
`VehicleWaterMixin` (TFC waters for buoyancy and fall damage), `BoatMovementMixin` (lerp for remote boats, float yaw
sync), `DeckMovementMixin` (players carried on decks), `CompartmentPlacementMixin` (server-side placement, creative
use), `CleatLeashMixin` and `LeashableMixin` (vanilla lead moorings and their save data), `VehiclePartAttachmentMixin`
(1.21 attachment points), `FlowingFluidMixin` and `FluidHelpersMixin` (canals). TFC chest, barrel and large vessel
compartments, JEI and Jade integration, field guide, GameTests.

## Config
Server (`firmacivport-server.toml`): `canoeWoodRestriction`, `shipWoodRestriction`, `forceReducedDebugInfo`,
`disableVanillaBoatFunctionality`, `changeLatitudeLongitudeBasedOnClimateConfig`,
`enableParallelSourceCreationAtSeaLevel` (all default true). Nifty Ships adds `alekiships-server.toml` and
`alekiships-client.toml`.

## Data-driven files
- Hull layouts: `data/firmacivport/recipe/entity_multiblock/{rowboat,construction_sloop}/<wood>.json`
  (`alekiships:entity_multiblock_recipe`).
- Sloop stages: `data/firmacivport/alekiships/construction/sloop/<wood>.json`.
- Boat materials, variants and drops: `data/firmacivport/alekiships/{boat_material,boat_variant,construction_variant}/`.
- Cannon ammunition: `data/firmacivport/alekiships/entity_input/cannon.json`.
- Seat containers: data map `alekiships:item/compartment_placeable`. Wind: data map `alekiships:dimension_type/wind_model`.
- Tags: `firmacivport:can_make_canoe`, `firmacivport:can_make_canoe_unrestricted`, `firmacivport:saws`,
  `firmacivport:axes`.
- No KubeJS plugin: all recipe types load through `event.custom`, and boat definitions are datapack registries.

## Removed
Unused 1.20.1 resource generator (`resgen`), three unreferenced textures, the never-registered `NavToolkitItem` and
its item model and lang entry (its texture stays as the field guide icon).

## Known limits
- Towing a sloop with a rowboat is not included.
- 1.20.1 worlds can't be carried over.
