# Tools, Equipment, and Utility Items

Crystal Nexus includes many handheld tools and armor pieces. Some are regular equipment tiers, while others are powered utility items.

## Mining and Building Tools

### Crystal Alloy Hammer

The Crystal Alloy Hammer converts common stone types into useful building materials and has a small chance to uncover an infinite resource node.

Crafting:

- Arrange 3 Crystalized Alloy Blocks across the top of a crafting grid.
- Place 2 sticks below the center block, like a pickaxe recipe.

Controls and results:

- Right-click Stone to make Cobblestone, with a 5% chance to make an Oil Node instead.
- Right-click Deepslate to make Cobbled Deepslate, with a 5% chance to make a random Copper, Iron, or Gold Node instead.
- Right-click Blackstone to make Tarrock, with a 1% chance to make an Ancient Debris Node instead.
- Right-click Netherrack to make a Nether Wart Block, with a 5% chance to make a Lava Node instead.
- Each successful smash uses 4 of the hammer's 256 durability, for up to 64 smashes.
- Smashing a block produces stone-breaking sounds and particles.

### Crystal Wrench

The Crystal Wrench rotates blocks, changes Depot Cable modes, and safely dismantles machines and cables.

Crafting:

- Craft it from 1 Ancient Crystal and 2 Iron Ingots arranged diagonally.

Controls:

- Right-click a rotatable block to rotate it clockwise.
- Right-click a Depot Cable to cycle its operating mode.
- Sneak + right-click a machine, block with stored data, or cable to dismantle it and drop it as an item.
- Dismantled blocks preserve their block-entity data, including stored contents where supported.

### Mining Laser

The Mining Laser is a powered mining tool.

How it works:

- Range defaults to 32 blocks, with actual range read from config.
- Hold use to fire continuously.
- It drains 16 FE/t from battery items in the player inventory by default.
- It drains 256 FE per mined block by default.
- It mines at a configurable interval.
- It cannot mine air, unbreakable blocks, or blocks with block entities.
- It respects player build permission and world interaction checks.
- Creative mode bypasses energy use.
- If no battery power is available, it stops and displays "Out of battery power."

Controls:

- Hold right-click/use to fire.
- Keep a charged battery item in your inventory.
- Let go of right-click/use to stop firing.
- If the laser says "Out of battery power," recharge or swap your battery item.

### Build Gun

The Build Gun uses saved blueprints/schematics.

Related blocks:

- Blu-print Base
- Blu-print Frame
- Blu-print Controller

Build a frame, place the controller near the base, enter a name, and save the schematic. Everything built inside the volume becomes usable by the Build Gun.

Controls:

- Use the Buildgun Schematic Menu keybind to choose saved schematics.
- Save schematics with the Blu-print Controller before trying to build them.
- Keep the needed blocks available before placing a schematic.

### Ore Scanner

The Ore Scanner is a utility item for finding ore. Use it before mining or setting up a quarry.

Controls:

- Right-click/use to scan loaded terrain within 32 blocks for ores, renewable nodes and regional deposits.
- Each area scan costs 5,120 FE from the scanner's internal charge. The nearest discovered regional deposit is reported with its grade and reserve.
- Sneak-right-click while looking at an ore or node within six blocks to set its material as the scanner filter. Sneak-right-click elsewhere clears the filter.
- Right-click a regional deposit directly to survey its composition, elevation, grade, remaining reserve and minimum extraction head for 256 FE.

### Florathane Wand

A wand that grows plants using science!

How to use:

- Hold right-click/use to activate it.
- Aim at a growable plants.
- It applies a bonemeal-style growth effect to plants in a radius.

## Combat and Utility Weapons

### Paint Gun

Uses paintballs as ammo and fires colored paintball projectiles.

Controls:

- Put paintballs in your offhand.
- Hold the Paint Gun and right-click/use to fire.
- Each shot fires 7 paintball projectiles.
- The Paintball Projectiles dye colorable blocks the color of the paintball.

### Flamethrower

Shoots fireballs while fueled. Refuel it from lava before use.

Controls:

- Hold right-click/use to fire.
- It only shoots while the item is in its usable/blocking state.
- Each firing tick spawns flame particles and 3 small fireballs.
- Sneak + right-click/use while looking at a lava source within about 5 blocks to refuel.
- Refueling consumes the lava source and resets the Flamethrower's fuel/damage bar.

### Gravity Gun

The Gravity Gun grabs entities and blocks, holds them in front of you, and can throw them.

Controls:

- Right-click/use an entity or targeted block to grab it.
- Right-click/use again to release what you are holding.
- Left-click/attack while holding something to throw it.
- Scroll the mouse wheel while holding something to move it closer or farther away.

### Orbital Strike Remote

Late-game remote weapon or utility. Use carefully.

Controls:
- Right-click to set target and fire.

## Mobility Equipment

### Titanium Jetpack

Uses the Jetpack Jump keybind and its stored fuel.

Uses Gasoline fuel cells as fuel.

Controls:

- Equip it in the chest slot.
- Hold the Jetpack Jump keybind while airborne to fly.
- Sprinting changes the thrust: sprint flight pushes you forward more, while normal flight gives stronger upward lift.
- It consumes fuel while active.

### Hover Pack

Use it for controlled flight-like movement and building.

Controls:

- Equip it in the chest slot.
- Press Hoverpack Toggle [R] to enable or disable the pack.
- Jump or step off a ledge; the pack only holds you while airborne.
- Hold [Space] to climb.
- Use Forward, Backward, Left, and Right to move horizontally.
- Hold sprint while using it for faster movement and faster climbing.
- Sneaking disables active hover until you stop sneaking.
- It drains FE from battery items in your inventory or offhand: 4 FE/t to hover, +8 FE/t while rising, and +12 FE/t while sprint-boosting.

## Armor and Tool Sets

### Chlorophyte Tools

Tools:

- Chlorophyte Pickaxe
- Chlorophyte Axe
- Chlorophyte Greatsword
- Chlorophyte Shovel
- Chlorophyte Hoe

### Crystalized Tools

Tools:

- Crystalized Pickaxe
- Crystalized Axe
- Crystalized Rapier
- Crystalized Shovel
- Crystalized Hoe


### Invertium Tools

Tools:

- Invertium Pickaxe
- Invertium Axe
- Invertium Sword
- Invertium Shovel
- Invertium Hoe

### Titanium Tools

Tools:

- Titanium Pickaxe
- Titanium Axe
- Titanium Sword
- Titanium Shovel
- Titanium Hoe

### Compound Tools

Items:

- Compound Paxel
- Compound Sword

They drain FE from carried battery items.

- Compound Paxel: 200 FE per mined block by default.
- Compound Sword: 500 FE per hit by default.

### Carbon Armor

Armor pieces:

- Carbon Helmet
- Carbon Chestplate
- Carbon Leggings
- Carbon Boots

Carbon armor belongs to the advanced Carbon Fiber branch.

## Safety and Detection

### Geiger Counter

A powered counter reports local radiation intensity, accumulated dose and a compass pointer toward the strongest nearby source. It detects radioactive blocks, dropped material and stored fuel, waste and slurry. Reinforced Concrete and reactor shielding reduce the reading, and Shielded Waste Drums reduce emissions from their contents. Hazmat protection prevents new sickness damage and helps dose recover.

### Hazmat Enchantment

Negates the radioactive effect from radioactive Blutonium materials.
