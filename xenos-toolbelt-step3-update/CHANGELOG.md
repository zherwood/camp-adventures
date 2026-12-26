# Changelog

## 0.3.0
- Safe zone: hostile mobs are nudged out of camps, lose interest in protected players, and can't damage them
- Protection covers the owner and party; attacking a mob from inside drops it for 10 seconds
- Exempt mobs: bosses and the `camp_exempt` entity tag
- Stakes block: hurts and slows hostile mobs, wears through four stages, crafted from sticks and flint
- Config: `protectionDropSeconds`, `stakeDamage`, `stakeDurability`, `stakesHurtPlayers`

## 0.2.0
- Tent block in 16 dye colours (stepped A-frame model from vanilla wool and stick textures), with recipe and loot table
- Camps: size from a flood fill of the campfire's light, camp pieces by block tag, making camp by standing still at the fire
- Camp edge particles, camp saved data per dimension, parties by scoreboard team
- Tent menu: rest (refills charges), camp info, show the edge
- Respawn prompt "Return to camp?", with a 60 second lock-out and countdown
- `/toolbelt camp` debug commands
- Config for all of the above

## 0.1.0
- Gear definitions loaded from data packs, 19 pieces
- Player loadout (owned and equipped gear, charges, cooldowns), kept across death
- Starter gear on login
- `/ability` and `/toolbelt` debug commands
