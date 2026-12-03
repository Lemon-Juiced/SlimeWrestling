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
| Stat | What it does | High | Low |
|---|---|---|---|
| **Size** | Physical size, collision box and mass | Pushes smaller slimes around | Harder to hit and easier to move |
| **Bounce** | Jumping power and how often it jumps | Jumps often and travels far, lands harder | Stays grounded and moves steadily |
| **Attack** | Damage dealt on impact, and knockback | Hits hard | Wins by outlasting the opponent |
| **Vitality** | Maximum health and natural durability | Takes a lot of punishment | Goes down fast |
| **Speed** | Horizontal movement speed | Chases opponents and dodges attacks | Slow, but can focus on powerful hits |

### Trade-offs
- Each slime has a limited pool of stat points spread across its five stats
- Putting more into one stat takes points away from the others
- A heavy hitter, a nimble dodger and a bouncing tank should all be viable builds

### Colors
- Use any vanilla dye on a slime to set its color and pick its team
- Slimes of the same color are allies and won't attack each other

### Heritage
- Every slime comes from one of three lines: **Slime**, **Magma Cube** or **Sulfur Cube**
- Heritage is chosen when a slime is created and never changes, and heritages can't be mixed
- Slimes, Magma Cubes and Sulfur Cubes each drop a new item, and that drop decides the heritage of the slime it's used to create
- Heritage doesn't affect stats, it only gives a slime a trait of its own
- **Slime:** slowly regenerates health once it's been out of combat for a while, and is the easiest heritage to get
- **Magma Cube:** immune to fire and lava
- **Sulfur Cube:** bursts like a firework when defeated, damaging nearby slimes without breaking any blocks. A last resort that can drag the opponent down with it and force a draw

## Planned
- Exact numbers for each stat and how much each point is worth
- The stat point system: how many points a slime has, and whether that grows over time
- A way to influence where points go (feeding, training or items)
- The names of the heritage drops, and the recipe or process for creating a slime
- How long a Slime heritage slime must stay out of combat before it starts healing, and how fast it heals
- How strong the Sulfur Cube's burst is

## License
Slime Wrestling is licensed under the [MIT License](LICENSE.md).
