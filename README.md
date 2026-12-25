# Touch Ups

Small vanilla tweaks, each on its own switch. Every tweak can be turned off in
`config/touchups.json`, or in the settings screen when Cloth Config is installed, and a tweak that
is off leaves that part of the game as it is in vanilla.

| | |
|---|---|
| Minecraft | 26.4 and 26.4.1 |
| Loaders | NeoForge, Fabric |
| Environment | Server and client. Install it on both |
| Requires | Fabric API on Fabric. Cloth Config is optional and adds a settings screen (Mod Menu adds the button on Fabric) |
| Licence | All Rights Reserved. Modpacks may include an unmodified build without asking, see `LICENSE` |

## The tweaks

| Tweak | What it does |
|---|---|
| Craftable Gunpowder | A grindstone grinds a Bone into 3 Bone Powder, and Charcoal, Sulfur or a Magma Block into one powder each. 6 Bone Powder, 2 Charcoal Powder and 1 Sulfur Powder craft 6 Gunpowder; with Magma Powder, 3 |
| End Portal Frame Recipe | The Ender Dragon drops two Dragon Eyes on every kill. 5 Eyes of Ender, a Dragon Eye and 3 End Stone Bricks craft 6 End Portal Frames |
| End Portal Frames Face the Portal | When twelve frames complete a ring around a 3x3 space they all turn to face the middle, so the portal lights wherever they were placed from |
| Campfire Leather | Rotten Flesh cooks into Leather: 30 seconds on a campfire, 15 on a soul campfire |
| Craftable Glow Ink | An Ink Sac and Glowstone Dust craft a Glow Ink Sac |
| More Blasting | The blast furnace takes the 39 non-food furnace recipes it lacks: glass, stone, bricks, terracotta, charcoal and more |
| Blast Recycling | Iron, gold, copper, chainmail and diamond tools, weapons, armor, horse armor and nautilus armor melt back into ingots or diamonds in a blast furnace. The return is the item's material count times the durability left, rounded down, never less than one. Rails melt down too. While this is on, gear no longer smelts into nuggets |
| Leather Recycling | Leather armor, leather horse armor or a saddle alone in a crafting grid gives back its leather, scaled by durability, never less than one. An unused saddle also returns its iron ingot, left in the grid |
| Stackables | Potions, soups and stews, boats and minecarts, saddles and harnesses, beds, horse armor, music discs, banner patterns, enchanted books and cake stack to 16; snowballs and eggs to 64. Each group's size is a setting |
| Split Oversized Stacks | After a stack size is lowered, oversized stacks are split when their inventory or container opens: the extra goes to free slots, then the player's inventory, then drops. Nothing is deleted |
| Saddle Durability | Saddles have 400 durability, lose one point per 50 blocks ridden and are repaired with leather in an anvil. Saddles stop stacking while this is on |
| Stack Refill | Using the last item in a hand (placing, eating, drinking, throwing) moves the same item in from the inventory. A broken tool is replaced by another of the same kind |
| Bottled Air | An empty bottle used at open air, out of water, fills with air. Drinking it gives back about three bubbles |
| Bottled Milk | An empty bottle on a grown cow, mooshroom or goat gives a Bottle of Milk, which clears all effects. Gunpowder brews a splash bottle and dragon's breath a lingering one, which tips arrows |
| Milk Cooldown | Cows, mooshrooms and goats give one bucket or three bottles of milk, then need 5 minutes to make more. Both numbers are settings. It covers vanilla milk buckets too, and Jade shows the time left |
| Aquatic Torch | A Glow Ink Sac over a Stick crafts 4 torches that work underwater as well as on land, on floors and walls. Light level 15 |
| Inventory Totem | A Totem of Undying anywhere in the inventory saves the player when neither hand holds one |
| Rain-Fed Crops | Crops that rain falls on grow about twice as fast. The list is the block tag `touchups:rain_fed_crops` |
| Universal Bone Meal | Bone meal grows Sugar Cane and Cactus by one block, up to 3 tall, and Nether Wart by one stage |
| Sneak to Finish with Bone Meal | Sneaking while using bone meal on a plant that grows in stages keeps applying it until the plant is grown or the stack runs out, at the usual cost |
| Bone Meal Grass | Bone Meal turns dirt into a grass block when the block above lets light through. Dispensers do it too |
| Jungle Saplings | Jungle leaves drop saplings at the same rate as other leaves: 1 in 20 instead of 1 in 40, with the usual Fortune bonus |
| Glowing Torchflower | Torchflowers give light (4 and 7 while growing, 10 grown or potted) and the flower head glows. The glow is a built-in resource pack, on while this is on at startup |
| Double Doors | Opening a door, trapdoor or fence gate by hand also opens the matching one beside it. Sneak to open one |
| Healing Campfire | A lit campfire gives Regeneration I to players and passive mobs within 6 blocks; a lit soul campfire gives Fire Resistance |
| Cycle Paintings | Right-clicking a painting with an empty hand changes it to the next painting of the same size; sneak to go back |
| XP Orb Merging | Experience orbs of any value within 2 blocks of each other glide together and merge when they touch. The merged orb gives its whole value at once |
| Silk Touch: Budding Amethyst | Mined with a golden pickaxe with Silk Touch |
| Silk Touch: Spawner | Mined with a diamond or netherite pickaxe with Silk Touch. It drops empty; a spawn egg sets its mob |
| Silk Touch: Trial Spawner | Mined with a netherite pickaxe with Silk Touch, keeping its mob, which the item's tooltip names |
| Silk Touch: End Portal Frame | A netherite pickaxe breaks a frame and switches its portal off; Silk Touch keeps the frame. Stronghold frames stay unbreakable unless a setting allows them |
| Spawn Egg Drops | A mob killed by a player has a 1% chance (plus 0.5% per Looting level) to drop its spawn egg. Mobs from spawners never do. While this is on, spawn eggs do not change a trial spawner's mob outside creative |
| Dismount Mobs | Sneak and right-click a boat, minecart or other ride to make the mobs on it get off. Players are never moved |
| Info HUD | A clock, a compass line and your position in the other dimension (off by default), each with its own switch and corner, without carrying the items. Coordinates follow the reducedDebugInfo game rule |
| /portalcoords | `/portalcoords [x y z]` in the Overworld tells where a position is in the Nether, and the other way round, for lining up Nether portals. With no coordinates it uses where you stand |
| Trial Spawner Timer | A trial spawner that is cooling down shows the time left above it |
| World Play Time | The world list shows the time played in each world |
| Deep Dark Subtitles | Subtitles turn on in the Deep Dark and off again on leaving once the last ones have faded, unless they were on already |

Recipe and drop changes apply after `/reload` or rejoining a world. Stack sizes, Saddle Durability
and Glowing Torchflower apply after a restart. The rest apply at once.

## Layout

```
shared/resources/   the icon, textures, item models and lang file every band ships
shared/gradle/      the script that adds the narrower shared folders to each band
26.x/               the Gradle build for Minecraft 26.x; versions/<band>.properties picks the band
26.x/tools/         gen_data.py writes the band's recipes, advancements and tags; gen_assets.py
                    writes the Glowing Torchflower pack and the milk overlay from the Minecraft jar
```

Build: `./gradlew build -Pmc=26.4` from `26.x/` with JDK 25. The jars land in
`26.x/fabric/build/libs` and `26.x/neoforge/build/libs`.
