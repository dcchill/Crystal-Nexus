# Processing Machines

Processing machines turn ores, dusts, fluids, plants, chemicals, and matter into more advanced materials. Most machines use FE and have GUI-bound inventories.

## Parts Assembler

The Parts Assembler forms metal ingots into standardized machine parts. Its GUI has one input slot, one output slot, an upgrade slot, energy and progress bars, and a selector for Plates, Rods, or Bolts.

- Plate mode supports Iron, Copper, Gold, and Titanium.
- Rod mode supports Iron, Copper, Gold, and Titanium.
- Bolt mode currently supports Iron.
- Base processing time is 100 ticks at 10 FE/t (1,000 FE per operation).
- Acceleration, FE Efficiency, and SSD upgrades are supported.
- Recipes use common NeoForge material tags and are shown in JEI.

Put an ingot in the input, choose the desired part with the selector, supply FE, and collect the result from the output.

The Azurine and Ferrosteel Plate Presses process storage blocks directly into nine plates. Pressing a nine-ingot block conserves metal and saves processing cycles. The matching Lathes turn rods into bolts, while the Parts Assembler keeps the ingot-to-part routes available.

## Ore and Dust Processing

Machine material tiers trade more energy for faster processing, doubling FE usage at every step: Iron uses 0.5x FE at 1.25x time, Crystal uses 1x FE at 1x time, Chlorophyte uses 2x FE at 0.75x time, Invertium uses 4x FE at 0.5x time, Azurine uses 8x FE at 0.4x time, Carbon uses 16x FE at 0.35x time, Ferrosteel uses 32x FE at 0.3x time, Obsidrax uses 64x FE at 0.25x time, and Hyper uses 128x FE at 0.2x time. For a 4,096 FE base operation, that is 2,048, 4,096, 8,192, 16,384, 32,768, 65,536, 131,072, 262,144, and 524,288 FE before FE-efficiency upgrades. Machines with missing intermediate variants use the multiplier assigned to the physical variant.

Machine frames follow one progression: Iron to Crystal to Chlorophyte to Invertium to Azurine to Carbon to Ferrosteel to Obsidrax to Hyper. Not every tier has a dedicated Crusher, Dust Separator, or Refinery; the legacy `invertium_*` processing machines fill the Azurine role, while Hyper remains the final physical variant and requires the Obsidrax-gated Hyper frame.

Custom material profiles and processing recipes use numeric minimum tiers: Crystal 1, Chlorophyte 2, Invertium 3, Azurine 4, Carbon 5, Ferrosteel 6, Obsidrax 7, and Hyper 8. Datapacks written for the former merged tiers must update levels 3 through 6 to preserve their intended gate.

### Material Slot Capacity

Normal input and output slots scale with the machine's available upgrade slots, without requiring installed upgrades:

| Machine tier | Items per material slot |
|---|---:|
| Iron / Crystal | 64 |
| Chlorophyte | 128 |
| Invertium / Azurine | 256 |
| Carbon / Ferrosteel | 512 |
| Obsidrax / Hyper | 1024 |

Upgrade slots, filter slots, and unstackable items retain their normal limits. Full material counts survive saving and loading; pickup and automation extract ordinary-sized stacks, while shift-click distributes items across available player slots. The capacity follows the physical machine's tier, including legacy variants mapped to another material tier.

### Crystal Ore Crusher

The Crystal Ore Crusher converts raw ores into dusts.

- Converts raw ores into dusts.
- Output: 2 dust per operation.
- Special case: Carbon Composite recipes output 4 regardless of the normal output amount.
- Energy cost: 4,096 FE per completed operation, reduced to 2,731 FE with an FE Efficiency Upgrade or 2,048 FE with a Carbon FE Efficiency Upgrade.
- Base processing time: 100 ticks, 75 with Acceleration Upgrade, 50 with Carbon Acceleration Upgrade.
- Inventory: input, output, and upgrade slots.
- Automation can insert raw ores and upgrades, and extract finished dust.
- Energy buffers expand with the machine's tier and parallel upgrade capacity. Each completed craft consumes its full tier-adjusted FE cost.
- Crystal-tier max input is 20,480 FE per transfer. The 2,048 FE external extraction limit does not limit internal processing costs.

### Crystal Dust Separator

The Crystal Dust Separator converts dusts into nuggets.

- Converts dusts into nuggets.
- Standard output is nine nuggets per dust, equal to one ingot. Specialized recipes may specify their own quantities.
- Energy cost: 4,096 FE per completed operation, reduced by FE Efficiency upgrades.
- Base processing time: 100 ticks, 75 with Acceleration Upgrade, 50 with Carbon Acceleration Upgrade.

Use it to produce small formed metal units for component crafting. Crushing and ore refining determine material recovery.

### Ore Washer

Craft the Crystal-tier Ore Washer from a Crystal frame, iron plates, copper pipes, a motor and a pump.

It processes raw iron, copper and gold or their ores using 250 mB water and 4,096 FE per operation. Each operation yields two dusts and 250 mB material-specific ore tailings. Pipe those tailings into a Refinery. Every 1,000 mB of matching tailings returns one additional dust and 750 mB water, giving nine dusts from four ores overall.

Keep tailings from different metals in separate tanks and pipes. Reuse the recovered water in the washer.

### Acid leaching

The Fluid Chemical Reaction Chamber can turn raw metal into identified Mineral Slurry. For iron, copper and gold, one raw ore and 100 mB sulfuric acid produce 1,000 mB slurry. Iron leaching also recovers one copper nugget, copper leaching has a 50% chance to produce sulfur dust, and gold leaching recovers one iron nugget.

The Refinery processes the full 1,000 mB batch into three dusts and returns 100 mB Acidic Slurry. The Fluid Chemical Reaction Chamber can recover 50 mB sulfuric acid from that residue with calcite. Store or process byproducts and residues to avoid blocking the machines.

The dry crusher consumes no fluid and yields two dusts. Washing provides a water-efficient improvement, and acid processing offers higher material recovery at the cost of reagents and waste handling. Iron, copper and gold dusts can be smelted or blasted into their corresponding ingots.

### Crystal Smelter

The Crystal Smelter is part of the Crystalized Alloy smelting line.

Use it for improved or specialized smelting once Crystal Machine Frames are available.

### Iron Smelter

The Iron Smelter is the lower-tier powered smelter.

Use it as a first FE-powered furnace replacement.

### Chlorophyte Smelter

The Chlorophyte Smelter is the Chlorophyte-tier smelting machine.

Use it in the Chlorophyte processing branch.

### Invertium Smelter

The Invertium Smelter is the Invertium-tier smelting machine and upgrades from the Chlorophyte Smelter.

Build it once Invertium production is established.

Smelter energy costs before FE-efficiency upgrades are 1,024 FE for Iron, 2,048 FE for Crystal, 4,096 FE for Chlorophyte, and 8,192 FE for Invertium.

Powered tiered smelter buffers hold enough FE for their maximum parallel upgrade batch: 8 crafts for Crystal, 16 for Chlorophyte, and 32 for Invertium. Input count, output space, and available energy can reduce the actual batch. Each completed craft consumes its full tier-adjusted FE cost, including crafts in parallel.

### Ultima Smelter

Now with four times the smelting.

The in-game multiblock guide notes that it can smelt four stacks at once and automatically combines nuggets into ingots. It belongs in late-game bulk processing.

## Purification

### Crystal Purifier

The Crystal Purifier creates Crystalized Alloy and Nitrile.

- One Ancient Crystal plus one Iron Ingot produces two Crystalized Alloy Ingots.
- One Bone Block produces one Nitrile.

## Extraction and Generation

### Extractinator

The Extractinator works like a sifter to find materials in substrate.

Use it as a material extraction machine for low-value blocks and special substrates.

### Node Miner

Place it directly above an ore node to start mining.

Nodes can be found underground around its corresponding ores would generate.

Compatible node blocks include:

- Iron Node: outputs Raw Iron and costs 1,024 FE per operation.
- Copper Node: outputs Raw Copper and costs 1,024 FE per operation.
- Gold Node: outputs Raw Gold and costs 2,048 FE per operation.
- Ancient Debris Node: outputs Carbon Composite and costs 8,192 FE per operation.

The miner has three output slots and an upgrade slot. Base processing time is 250 ticks, 200 with Acceleration Upgrade, and 75 with Carbon Acceleration Upgrade.

How to use it:

1. Place the Node Miner directly above an ore node.
2. Supply FE.
3. Put an optional upgrade in the upgrade slot.
4. Pull outputs from the three output slots with conveyor belts.

### Node Extractor

Place it directly above a fluid node to start extracting.

Compatible fluid node blocks include:

- Oil Node: fills the internal tank with Crude Oil.
- Lava Node: fills the internal tank with Lava.

Each completed cycle fills 100 mB of fluid and consumes 2,048 FE. Base processing time is 25 ticks, 20 with Acceleration Upgrade, and 10 with Carbon Acceleration Upgrade. A full tank or incompatible fluid type stalls the current cycle without spending FE.

How to use it:

1. Place the Node Extractor directly above an Oil Node or Lava Node.
2. Supply FE.
3. Add an optional upgrade.
4. Extract fluid with pipes.

### Regional deposits and extraction heads

The original iron, copper, gold, ancient debris, oil and lava nodes remain renewable. Newly generated regional deposits provide larger, finite reserves. Use an Ore Scanner to survey their grade, depth, composition and remaining resources. Deposits of the same material within an eight-by-eight-chunk region share a grade.

| Deposit | Lean reserve | Associated product | Minimum extraction head |
|---|---:|---|---|
| Iron-Sulfur Deposit | 256 raw iron | Sulfur Dust every 8 iron | Standard |
| Copper-Gold Deposit | 256 raw copper | Raw Gold every 8 copper | Standard |
| Azurine Deposit | 192 raw Azurine | Clay every 6 Azurine | Azurine |
| Blutonium Deposit | 128 raw Blutonium | Radioactive Gangue every 4 Blutonium | Ferrosteel |
| Regional Oil Reservoir | 96,000 mB crude oil | — | Standard |

Standard and Rich deposits hold two and three times the Lean reserve respectively. Each cycle yields one, two or three primary units (100, 200 or 300 mB for oil), before extraction head multipliers. Richer deposits produce more material for the same base energy cost. Finite deposits retain their reserves across saves and machine changes. Breaking a deposit destroys the remaining reserve.

Install an **Azurine Extraction Head** or **Ferrosteel Extraction Head** in the existing upgrade bay of either node machine. Azurine doubles batch size, increases speed by 1.5× and lasts 512 completed cycles. Ferrosteel triples batch size, doubles speed and lasts 1,024 completed cycles. Base batch FE scales with the head's yield multiplier. A partially exhausted deposit charges a proportionally smaller cost for its final batch. Head durability is consumed only after all outputs, energy and reserve have been committed. The ordinary machine upgrades are still useful for the renewable nodes.

Ferrosteel extraction heads require a Hydraulic Calibration Report and a precision Carbon Impeller Pump. Oil and lava extraction have no associated mineral products. Keep all three Node Miner output slots available, especially for the occasional secondary item. Use a shielded waste drum for radioactive gangue and a Shielded Fluid Cask for radioactive slurry. Four gangue and 250 mB sulfuric acid react to produce 250 mB radioactive slurry, which can be processed by the existing Industrial Centrifuge.

### Wet drilling and industrial research

Supply either node machine with Drilling Mud while an Azurine or Ferrosteel Extraction Head is installed. The independent fresh and return tanks each hold 8,000 mB. A wet cycle uses 50 mB per head yield multiplier, reduces the FE cost by 20% and reduces processing time by 25%. Spent Drilling Mud is returned after successful ordinary extraction. Blutonium extraction returns radioactive slurry. The top connection prioritizes return fluid. If the mud supply or return capacity is insufficient, extraction can continue dry.

After 16 successful wet cycles, use paper on the node machine to obtain a Geotechnical Research Report. A Factory Monitor requires this report. Produce a Metallurgical Research Report in a Fluid Chemical Reaction Chamber with another geological report, a Ferrosteel sheet and 250 mB sulfuric acid. Recover the resulting acidic slurry in a centrifuge. Use the metallurgical report and hydraulic calibration to manufacture the Reactor Safety Controller.

### Laser Quarry

The quarry mines within its current chunk, starting below the quarry and scanning downward from the outer ring inward. It costs 1,024 FE per mined block, mines one block per work step, and pauses while redstone-powered. It skips air, fluids, unbreakable blocks, and block entities. Drops are inserted into an inventory above the quarry first, then into its internal output slots.

How to use it:

1. Place the quarry in the chunk you want to mine.
2. Put a storage block directly above it if you want drops exported automatically.
3. Supply FE and it will start right away.

### Quantum Miner

The Quantum Miner creates resources from a weighted resource table instead of mining a real chunk.

- Costs 40,960 FE per completed cycle by default.
- Base cycle time is 20 ticks, 12 with an Acceleration Upgrade, and 6 with a Carbon Acceleration Upgrade.
- Output is weighted toward common resources such as raw iron, raw copper, coal, redstone, and lapis.
- Rare results such as diamonds and emeralds are possible, but much less common.
- It does not output ancient debris, Blutonium, Invertium, or other progression-gated late-game materials.
- It only spends FE when it can place the result into its output inventory.

## Circuit and Computation Processing

### Chlorophyte Circuit Press

The Chlorophyte Circuit Press costs 4,096 FE per craft and takes 75 ticks. The Ferrosteel Circuit Press costs 65,536 FE per standard craft, takes 30 ticks, and processes up to eight standard crafts per batch when energy, materials and output space allow. Specialized Ferrosteel recipes pay 65,536 FE per declared batch, including their fluid requirements. Upgrades reduce these costs or times.

Electronics progress through three board families. The early silicon and redstone recipe remains available to bootstrap the first controls.

| Process | Inputs | Output |
|---|---|---|
| Early blank chip | Silicon + redstone | 1 blank chip |
| Printed circuit board (Fluid Chemical Reaction Chamber) | Copper plate + redstone + 100 mB resin | 2 printed boards |
| Efficient blank chip | Silicon + printed board | 2 blank chips |
| Carbon circuit board | Blank chip + carbon composite | 1 carbon board |
| Carbon chip | Energized silicon + carbon board | 1 carbon chip |
| Precision board (Ferrosteel) | 8 conductive alloy + 4 gold plates + 250 mB nitrogen | 4 precision boards |
| Omega chip (Ferrosteel) | 4 carbon chips + 4 precision boards + 250 mB nitrogen | 4 Omega chips |
| Parallelization Chip (Ferrosteel) | Carbon chip + silicon wafer + 50 mB nitrogen | 1 parallelization chip |
| Zero Chip (Ferrosteel) | Parallelization Chip + Zero Point Core + 500 mB temporal essence | 1 Zero Chip |

Supply nitrogen or temporal essence through the Ferrosteel press's fluid input. Basic recipes never consume the fluid tank. Changing to another recipe resets the timed operation, and blocked outputs or missing ingredients pause it before the craft commits.

### Powered component manufacturing

Build conveyor lines with presses, drills, engravers, welders, automated assembly modules, fluid applicators and nanofabricators. JEI lists the required sequence, each step's consumed item or fluid, duration, FE/t and total FE per input. Multi-output recipes split larger inputs into stack-safe batches automatically.

| Manufacturing line | Efficiency |
|---|---|
| Printed circuit boards | Copper plate + 100 mB resin + redstone yields 3 boards |
| Blank chips | Silicon + printed board yields 3 chips with a press and engraver |
| Carbon chips | Energized silicon + carbon board yields 2 chips with a press, engraver and welder |
| Omega chips | Precision board + carbon chip yields 2 chips with a press, engraver and nanofabricator |
| Iron and Azurine bearings, stators, motors and pumps | More economical material use than the bootstrap crafting route |
| Ferrosteel bearings and impellers | Made at the powered drill and press modules |
| Ferrosteel electric motor | Five assembly steps combine a bearing, rod, stator, ferrosteel plate, EE-Matter and carbon chip |
| Carbon impeller pump | Three assembly steps combine a Ferrosteel impeller, Ferrosteel motor, carbon fiber and synthetic rubber |

Hand-crafted Iron and Azurine motors and pumps remain available for commissioning the first assembly modules. Ferrosteel bearings, impellers, motors and Carbon impeller pumps are dedicated manufacturing-line products. These can be automated with the existing modules and conveyor network.

### Arc Furnace

The standard Arc Furnace is an Obsidrax-tier machine. Its 4,096 FE base operation costs 262,144 FE and takes 25 ticks before upgrades. The Azurine variant costs 32,768 FE and takes 40 ticks for recipes within its lower furnace tier.

Tier-two Arc Furnace recipes support bulk Ferrosteel manufacture. Four Azurine ingots and one Precision Carbon Charge produce four Ferrosteel ingots. Make the charge from four Carbon Composites, 100 mB heavy oil and 100 mB nitrogen. The Arc Furnace also recycles worn advanced extraction heads.

### Computation Cluster

The Computation Cluster researches or decrypts SSDs.

Related items:

- Computation Node
- Encrypted SSD
- SSD
- Rare SSD
- Epic SSD

Research SSDs at the Computation Cluster. Encrypted SSDs can be decrypted there too.

How to use it:

1. Place Computation Nodes as needed for the setup.
2. Put an Encrypted SSD into the cluster.
3. Supply FE if the cluster asks for it.
4. Let the research/decryption finish, then take the resulting Common, Rare, or Epic SSD.

### SSD

Decrypted SSDs provide randomized speed and FE-efficiency modifiers. Higher tiers have a better chance of faster processing and lower FE costs, with Epic SSDs having a chance of a god roll. FE efficiency never changes recipe output quantity.

## Chemical and Biological Machines

### Chemical Reaction Chamber

Important machine used for chemical recipes and materials such as Conductive Alloy, Fertilizer, Nitrile/Base Compound, and Synthetic Rubber.

### Fluid Chemical Reaction Chamber

Combines fluid and item inputs for fluid-based chemical processing. Use JEI to check the required inputs and outputs for each reaction.

| Process | Inputs | Outputs |
|---|---|---|
| Drilling mud | 750 mB water, 250 mB heavy oil, 1 clay ball | 1,000 mB drilling mud |
| Sulfur oxidation | 2 sulfur dust, 250 mB oxygen | 250 mB sulfur dioxide |
| Acid synthesis | 250 mB sulfur dioxide, 250 mB water | 250 mB sulfuric acid |
| Azurine concentration | 4 Azurine dust, 100 mB sulfur dioxide, 200 mB water | 1 Azurine concentrate |
| Precision carbon charge | 4 Carbon Composite, 100 mB heavy oil, 100 mB nitrogen | 1 Precision Carbon Charge |

Refine Azurine concentrate with four iron ingots and 100 mB sulfuric acid to obtain four Azurine ingots and 400 mB oxygen. Sulfur dioxide requires chemically compatible pipes.

### Refinery Tiers

The Crystal, Chlorophyte, Invertium, and Hyper Refineries provide progressively faster refinery processing as you advance through the machine tiers.

### Distillation Tower

The Azurine-tier Distillation Tower separates crude oil into three useful fractions. Its three trays have independent fluid output hatches and buffers. A batch only completes when all three outputs have room.

| Input | Per-batch output |
|---|---|
| 1,000 mB Crude Oil | 350 mB Heavy Oil (bottom tray), 450 mB Gasoline (middle tray), 200 mB Petroleum Gas (top tray) |

The batch takes 100 ticks and consumes 8,192 FE. Build the 3 × 3 × 5 tower using Insulated Azurine Casing, three Distillation Trays, and the controller. The base needs at least one fluid input and one energy input. Every tray layer needs at least one Multiblock Fluid Output. A multiblock plan is available for the entire tower.

Route each fraction independently:

- Heavy Oil fuels an Industrial Boiler, or crack 250 mB Heavy Oil with 100 mB Oxygen in a Fluid Chemical Reaction Chamber to obtain 150 mB Gasoline and one Sulfur Dust.
- Gasoline fuels existing Piston and Gasoline Generators, or an Industrial Boiler. It can also become Overfuel.
- Petroleum Gas fuels an Industrial Boiler, or use 200 mB plus slime to make Resin and 100 mB plus Nitrile to make two Synthetic Rubber.

Direct chemical oil refining remains available before building a tower. It uses 100 mB crude oil and 25 mB sulfuric acid to make 50 mB gasoline. The tower recovers useful products from the entire oil batch.


### Industrial Centrifuge

The Ferrosteel-tier Industrial Centrifuge separates ore washer tailings and chemical residues into solid materials and reusable fluids. It has one 16,000 mB feed tank, one 16,000 mB output tank and three solid product slots. Extract recovered fluid from the right side when viewed from the front, and feed on another side. Solid output and FE use standard machine capabilities.

| 1,000 mB input | Recovered fluid | Solid products | Time | FE |
|---|---|---|---:|---:|
| Iron tailings | 900 mB Water | 1 Iron Dust, 2 Copper Nuggets | 80 ticks | 8,192 |
| Copper tailings | 900 mB Water | 1 Copper Dust, 2 Gold Nuggets | 80 ticks | 8,192 |
| Gold tailings | 900 mB Water | 1 Gold Dust, 2 Iron Nuggets | 80 ticks | 8,192 |
| Acidic Slurry | 500 mB Sulfuric Acid | 1 Sulfur Dust, 2 Clay Balls | 100 ticks | 16,384 |
| Radioactive Slurry | 250 mB Sulfuric Acid | 2 Blutonium Waste, 1 Sulfur Dust | 120 ticks | 32,768 |
| Spent Drilling Mud | 750 mB Drilling Mud | 1 Drill Cuttings | 100 ticks | 8,192 |

Keep tailings from different ores separate. Both the recovered fluid and every solid output require free capacity before a batch can complete. The machine reports which output is full or whether more power or feedstock is required. Recycle water or acid into upstream processing, and send Blutonium Waste to shielded storage or vitrification. Radioactive feedstock and waste contribute to radiation exposure. All six recipes appear in JEI. Combine drill cuttings with quartz to produce ceramic materials.

### Biomatic Composter

Uses plant mass inputs such as crops, flowers, leaves, saplings, and seaweed to produce biomass.

### Biomatic Constructor

The Biomatic Constructor turns Biomass into copies of a selected plant item. It is useful when you already have one sample plant and want to grow that item into a steady supply.

How to use it:

1. Put Biomass in the main material input.
2. Put the plant you want to duplicate in the sample/template input.
3. Supply FE.
4. Pull the duplicated plant items from the output.

Good uses:

- Turning one rare sapling into many saplings.
- Making more crop seeds for farms.
- Supplying the Biomatic Simulator with repeatable biological inputs.

### Biomatic Simulator

Simulates biological outputs.

How to use it:

1. Choose the plant/tree/mushroom simulation recipe you want.
2. Insert the required biomass.
3. Supply FE.

## Fluid Machines

### Fluid Tank

Stores fluids. Use tanks between Node Extractors, pipes, packagers, and generators.

### Fluid Packager

Use the Fluid Packager to fill Fluid Cells automatically.

How to use it:

1. Pipe Crude Oil or Gasoline into the machine.
2. Put Empty Fuel Cells in the container input.
3. Put an optional Acceleration Upgrade or Carbon Acceleration Upgrade in the upgrade slot.
4. Supply FE.

Machine FE input limits are 10 times their configured `maxReceive` base values, including existing configs. Actual input is limited by free buffer space and available power.

Hyper-tier processing machines and the Hyper Laser Quarry receive an additional 2x input multiplier (20x the original base input), bounded by free buffer space.
