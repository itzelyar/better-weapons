# Better Weapons

A Minecraft **Forge 26.2** mod with more shields, knives, and tridents that stab like a spear.

## Shields

| Shield | Durability | Special | How to make it |
|---|---|---|---|
| Copper | 250 | Lightning can't hurt you while you block | Normal shield + 6 copper ingots |
| Golden | 180 | Ready again after 1 second when an axe hits it (others: 5 seconds) | Normal shield + 6 gold ingots |
| Iron | 500 | Pushes enemies back | Normal shield + 6 iron ingots |
| Diamond | 1000 | 10% chance that an axe can't turn it off | Normal shield + 6 diamonds |
| Netherite | 1500 | Like diamond, and blocks fire and lava | Smithing table: diamond shield + upgrade template + netherite ingot |
| Spike | 450 | Hurts whoever hits it | Iron shield, 4 pointed dripstone on the sides, 4 iron nuggets in the corners |
| Ender | 600 | Sends arrows back to the shooter | Iron shield, 4 ender pearls on the sides, 4 obsidian in the corners |

The first four use this pattern (M = ingot or diamond, S = normal shield):

```
M S M
M M M
  M
```

## Knives

Material on top of a stick. Attack speed 2.3, range 2.5 blocks, **double damage from behind**.

| Wooden | Stone | Copper | Iron | Golden | Diamond | Netherite |
|---|---|---|---|---|---|---|
| 2 | 2.5 | 2.5 | 3 | 2 | 3.5 | 4 |

The netherite knife is made in a smithing table.

## Tridents

Left-click does 8 damage and stabs like a spear: it reaches 4.5 blocks and goes through all enemies in a line. No blind spot, so it also hits enemies right in front of you. Throwing is the same as always.

Change the numbers in `config/betterweapons-common.toml`.

## Get the jar

**Actions** tab, newest green build, download **betterweapons-jar** at the bottom, unzip it, and put the jar into your `mods` folder.
