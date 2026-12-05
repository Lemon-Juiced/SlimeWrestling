![Slime Wrestling](src/main/resources/slime_wrestling_banner.png)

# Slime Wrestling
***Raise your own slimes, shape their strengths, and throw them into the ring, for Minecraft 26.3+***

## Requirements
- [NeoForge](https://neoforged.net/) for Minecraft 26.3+

## Overview
- Keep **slimes** as companions that you can set loose to **wrestle** each other
- Every slime has a set of **stats** that decide how it fights
- Stats are a trade-off: raising one lowers the others, so no slime can be great at everything
- Give your slimes a **color** to pick their team
- Slimes live in your inventory as an item that never leaves it: deploy one to send it out, and if it loses it comes back to you instead of dying for good

## Features
### Slimes
- Kept as a **Wrestling Slime** item that stays in your inventory the whole time
- **Right Click** a block to deploy the slime, **Shift + Right Click** to recall it from anywhere
- Each slime can only be out once at a time, with a short cooldown between deploying and recalling
- A slime is only out while you're online and its item is in your inventory: logging out, dying, dropping the item or putting it in a container recalls the slime first
- Slimes that aren't deployed can be stored and traded like any other item
- Attack any slime of a different color on sight, but never slimes of their own color
- Behave like pets otherwise: neutral until provoked, they fight back when hurt, turn on anything that hurts you, join in on whatever you attack, and never attack you
- Loosely follow you around, hopping back over when they stray too far
- When a slime is defeated it goes back into its item, keeping its stats and color, ready to be deployed again

### Stats
| Stat | What it does | At 0 | At 5 | At 10 |
|---|---|---|---|---|
| **Size** | How big the slime is | Half size | Normal size | 1.5x size |
| **Bounce** | How high it jumps | About 1.25 blocks | About 2.2 blocks | About 3.3 blocks |
| **Speed** | How fast it moves | Slow | A medium slime's speed | Fast |
| **Vitality** | Maximum health | 5 hearts | 10 hearts | 15 hearts |
| **Attack** | How hard it hits | Half a heart | 1.5 hearts | 2.5 hearts |

### Trade-offs
- Every stat goes from 0 to 10, and every slime starts at 5 in all of them
- Feed a deployed slime a **Jelly** to move a point from one stat to another, so the total never changes
- A Jelly isn't used up if it would push a stat past 10 or below 0, and only a slime's owner can feed it
- A heavy hitter, a nimble dodger and a bouncing tank should all be viable builds

| Jelly | Raises | Lowers | Recipe |
|---|---|---|---|
| **Heavy Jelly** | Size | Speed | Slimeball + Iron Ingot |
| **Fizzy Jelly** | Speed | Vitality | Slimeball + Sugar |
| **Hearty Jelly** | Vitality | Bounce | Slimeball + Apple |
| **Springy Jelly** | Bounce | Attack | Slimeball + Feather |
| **Sharp Jelly** | Attack | Size | Slimeball + Flint |
| **Puffy Jelly** | Size | Vitality | Slimeball + any Wool |
| **Mellow Jelly** | Vitality | Attack | Slimeball + Honey Bottle |
| **Rocky Jelly** | Attack | Speed | Slimeball + Cobblestone |
| **Slick Jelly** | Speed | Bounce | Slimeball + Kelp |
| **Airy Jelly** | Bounce | Size | Slimeball + String |

### Racing
- Feed a deployed slime a **Saddle Jelly** (Slimeball + Saddle) to turn it into a **Racing Slime**, which wears goggles and a saddle
- Racing Slimes don't fight, and other slimes leave them alone
- **Right Click** your Racing Slime to ride it: steer with where you look and WASD, it hops along as you move, and holding **Space** charges a bigger jump like a horse
- Speed sets how fast it goes and Bounce how high it jumps, and Racing Slimes (and their riders) take no fall damage
- Use **Shears** on it to take the saddle off and get the Saddle Jelly back

### Breeding
- Feed two slimes of the same color a **Love Jelly** (Slimeball + Sweet Berries) each, and they breed when they're near each other
- The baby has its parents' color, their stats averaged (rounded down, with any rounded off points handed back out so it still has 25 in total), and their heritage, or a random one of the two if they differ
- Every slime has a **generation**: crafted slimes are generation 1, and a bred slime is one generation after its older parent
- A slime has to wait 5 minutes after breeding before it can breed again
- A newborn slime has no item yet. Use a **Slime Linker** (Slimeball + Lead) on it to turn it into a Wrestling Slime item, and if it's defeated before then it drops as one
- Hold a **Slime Lens** (Slimeball + Glass Pane + Copper Ingot) and look at any slime to see its color, heritage, generation and stats, handy for deciding whether a newborn is worth keeping

### Colors
- Use any vanilla dye on a slime to set its color and pick its team
- Slimes of the same color are allies and won't attack each other

### Heritage
- Every slime comes from one of three lines: **Slime**, **Magma Cube** or **Sulfur Cube**
- Heritage is chosen when a slime is created and never changes, and heritages can't be mixed
- Slimes, Magma Cubes and Sulfur Cubes drop a **Slime Soul**, **Magma Soul** or **Sulfur Soul**
- Craft a soul surrounded by 8 Slimeballs to make a Wrestling Slime of its heritage
- Souls only drop from fully grown cubes killed by a player, with a 20% chance (more with Looting)
- Heritage doesn't affect stats, it only gives a slime a trait of its own
- **Slime:** once it's been out of combat for 15 seconds, heals half a heart every 3 seconds, and is the easiest heritage to get
- **Magma Cube:** immune to fire and lava
- **Sulfur Cube:** bursts like a firework in its own color when defeated, without breaking any blocks. The burst hits its opponent and slimes of other colors nearby for twice its Attack damage (less toward the edge) and reaches further the bigger it is. A last resort that can drag the opponent down with it and force a draw

## License
Slime Wrestling is licensed under the [MIT License](LICENSE.md).
