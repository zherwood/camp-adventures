# Xenos Toolbelt

A NeoForge 1.21.1 mod. Players carry a loadout of field gear: one ability tool and three passives. The loadout can only be changed at a camp (campfire + tent + a few comforts). The full design is in the design notes doc.

## Status

Build steps 1 and 2 of 6 are done:

- **Step 1:** gear definitions as data (19 pieces), the player's loadout (kept across death), starter gear on login, `/ability` and the `/toolbelt` debug commands.
- **Step 2:** camps. A tent block in 16 colours, the campfire-light flood fill that sizes a camp, making camp, the glowing camp edge, parties by scoreboard team, and the respawn prompt with its lock-out.

Not yet: the safe zone and stakes (step 3), the loadout menu and gear unlocks (step 4), the ability key and the tools themselves (step 5), the minimap (step 6). The tent menu only has *Rest* (refills ability charges), camp info and *Show the camp edge* for now. Sleeping in the tent is not done yet either.

## How a camp works

1. Light a campfire, place a tent (3 wool of one colour, 2 sticks, 1 string) and at least one more camp piece inside its light: a barrel, chest, crafting or cooking station, lantern, banner or bed. The list is the block tag `xenostoolbelt:camp_pieces`.
2. Sneak with an empty hand and use the campfire, then stand still for 10 seconds. The bar on the action bar fills, and the camp is made.
3. The camp is every block the fire's light reaches at level 8 or more (about a 7-block diamond in the open). A soul campfire gives a much smaller camp. Torches and lanterns don't enlarge it.
4. The camp ends if the fire goes out or breaks, or the tent or pieces are removed.
5. Party members (same scoreboard team: `/team add`, `/team join`) can add their own tents, up to 8 per camp. Each tent is its owner's respawn point.
6. After dying you respawn at your bed as usual, then a menu offers to return to camp. After returning, dying again within 60 seconds skips the offer.
7. Camps must be 32 blocks apart. One camp per player. Overworld only, unless `otherDimensions` is on (then a camp also needs a lodestone).

## Commands

| Command | Who | What it does |
| --- | --- | --- |
| `/ability` | anyone | Uses the equipped ability tool (checks charges and cooldown) |
| `/toolbelt list` | anyone | Lists the catalog: `[x]` equipped, `[o]` owned |
| `/toolbelt info` | anyone | Shows slots, charges and cooldowns |
| `/toolbelt camp info` | anyone | Describes the camp you are standing in |
| `/toolbelt camp show` | anyone | Makes the camp edge glow |
| `/toolbelt camp force` | op | Makes a camp at the nearest lit campfire without the wait (it must still be valid) |
| `/toolbelt camp end` | op | Ends your camp |
| `/toolbelt camp unlock` | op | Clears your respawn lock-out |
| `/toolbelt give <gear\|all>` | op | Grants gear |
| `/toolbelt take <gear\|all>` | op | Removes gear |
| `/toolbelt equip <gear>` | op | Equips owned gear, ignoring the camp rule |
| `/toolbelt unequip <gear>` | op | Unequips gear |
| `/toolbelt refill` | op | Refills all charges |
| `/toolbelt resetcooldowns` | op | Clears all cooldowns |

## Gear files

`tools/generate.py` writes the gear JSON, the tent models, recipes and loot tables, and the English names. Edit the table in it and re-run, or edit the JSON directly. A data pack can add or replace gear with the same layout. An `effect` field can point several pieces at one piece of code; it defaults to the file name.

## Config

`config/xenostoolbelt-common.toml`:

| Option | Default |
| --- | --- |
| `passiveSlots` | 3 |
| `abilitySlots` | 1 |
| `currencyItem` | `minecraft:emerald` |
| `lightThreshold` (camp size) | 8 |
| `extraPieces` | 1 |
| `makeCampSeconds` | 10 |
| `respawnLockoutSeconds` | 60 |
| `campSpacing` | 32 |
| `tentsPerCamp` | 8 |
| `otherDimensions` | false |

## Building

`./gradlew build` (Java 21). The jar is `build/libs/xenostoolbelt-<version>.jar`. On GitHub, each push builds it and attaches it to the run as the `xenostoolbelt-jar` artifact.

The license in `mods.toml` is "All Rights Reserved" as a placeholder. Change it to whatever you intend.
