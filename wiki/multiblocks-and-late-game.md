# Multiblocks and Late Game

Crystal Nexus has several large systems that behave like multiblocks or require coordinated controller blocks.

## Distillation Tower and Industrial Steam Turbine

Both plants support the Multiblock Plans item. The plans contain the complete three-tray tower and a starter three-rotor turbine. Place the controller facing the desired front and use the plans to preview and construct the machine.

The distillation tower is a solid 3 × 3 footprint with five layers. Its controller replaces a middle block on a side of the bottom layer. The centers of the next three layers are Distillation Trays. The bottom and top center blocks are insulated casing. Replace casing on the bottom layer with fluid and energy inputs, and place at least one fluid output on the shell of each tray layer. The outputs are heavy oil on tray 1, gasoline on tray 2, and petroleum gas on tray 3.

The turbine is a 3 × 3 tube stretching horizontally behind the controller. The center of the first cross-section is the controller, the centers of the next one to eight sections are turbine rotors, and the final cross-section is a full casing cap. Replace shell blocks with steam input, condensate output and energy output hatches. The machine requires all three port types.

Both plants display their formation status, number of modules, fluid buffers and process progress. See [Processing Machines](processing-machines.md) and [Energy and Power](energy-and-power.md) for operating ratios.

## Reactor

Main blocks:

- Reactor Frame
- Reactor Computer
- Reactor Core
- Machine Energy Output
- Machine Fluid Input
- Reactor Waste Output
- Reactor Control Rod
- Carbon Moderator
- Neutron Reflector
- Coolant Channel
- Heat Conductor

Related items:

- Reactor Upgrade Chip
- Reactor Permafrost Upgrade Chip
- Blutonium Waste
- Blutonium Fuel Cell
- Spent Reactor Cell

The controller GUI pages through every Reactor Core and its three fuel cell slots, and tracks energy, coolant, and heat. The Energy Output block exports power, Fluid Input supplies the shared reactor coolant tank, and Waste Output collects Blutonium Waste. Multiblock Item Inputs load fuel cells into empty core slots; Multiblock Item Outputs collect spent cells when space is available.

Internal layout rules:

- Every Reactor Core column needs a Control Rod directly above it; right-click the rod to set its insertion and throttle that column.
- Carbon Moderators placed between two cores improve fuel efficiency and reduce heat. Neutron Reflectors beside a core increase its output.
- A Machine Fluid Input anywhere on the reactor shell supplies all Coolant Channels. Heat Conductors extend cooling from the core to connected channels up to four blocks away.

In the Reactor Multiblock Guide, wait for optimization to finish and click **Copy to Multiblock Plans**. Carry a blank plans item, or hold an existing plans item to overwrite it. Right-click a placed Reactor Computer once to preview the saved design and again to build it using materials from your inventory. The design rotates with the controller, restores the selected rod insertion, and remains on the plans item for reuse.

Important notes:

- Reactor Upgrade Chip increases energy produced by the reactor.
- Reactor Permafrost Upgrade Chip removes the need for coolant.
- The gamerule `disableMeltdowns` disables reactor meltdowns.
- Three Blutonium Fuel Cells give a core full output; fewer cells proportionally reduce FE and heat.
- Existing fuel left in the controller's former fuel slot is returned when its GUI is opened; it no longer powers the reactor.

## Reaction Chamber

Main blocks:

- Reaction Chamber Frame
- Reaction Chamber Core
- Reaction Chamber Computer
- Machine Energy Input

The Reaction Chamber Computer is the controller for the Reaction Chamber, and is where the EE-Matter is created.

How it works:

- Output slot accepts EE-Matter or empty space.
- One EE-Matter costs 10,240,000 FE.
- Base processing time is 50 ticks, 25 with Acceleration Upgrade, and 5 with Carbon Acceleration Upgrade.

## Particle Accelerator

The Ferrosteel Particle Accelerator Controller operates a straight beam line extending from its facing or a closed horizontal ring. Build a connected path of 5–256 Particle Accelerator Tubes and Electromagnets. A closed ring must have an unbranched path returning to the controller. The beam consumes its stated total FE each tick, divided across every magnet. Each additional magnet reduces base duration with diminishing returns, to a minimum of 25 ticks. All magnets must be able to pay their share before the beam advances.

Basic separation and transformation recipes use 5,120 FE/t with a base duration of 875 ticks. Advanced beam recipes additionally require cooling water, a particular geometry or reactor flux and other industrial fluids.

| Process | Minimum magnets | Geometry | Base duration | FE/t | Fluid inputs per batch |
|---|---:|---|---:|---:|---|
| Obsidrax Dust | 2 | Linear or ring | 1,000 ticks | 8,192 | 250 mB Water |
| Nether Star | 3 | Closed ring | 1,000 ticks | 10,240 | 500 mB Water |
| Dark Matter | 4 | Closed ring | 1,400 ticks | 16,384 | 1,000 mB Water, 250 mB Argon |
| 2 Neutronic Redstone | 3 | Closed ring | 640 ticks | 8,192 | 500 mB Water, 350 mB Neutron Flux |

The accelerator has independent 16,000 mB water, beam reagent and hot coolant tanks. Supply either input from the front, back, top or bottom. Viewed from the front, hot coolant exits on the right, and unused reagent can be recovered from the left. Each batch returns the same volume of hot coolant as its cooling water input. Route this into the Industrial Heat Exchanger to recover heat and water. Argon comes from processing Nitrogen in the Cryogenic Flash Freezer. Neutron Flux can be recovered from a reactor's irradiation output or the Neutron Flux Chamber. The irradiation route uses two Redstone Dust and yields two Neutronic Redstone.

All solid and thermal outputs must fit before work proceeds. A stalled beam preserves its progress while its recipe and geometry remain the same. Changing the target recipe or the magnet layout starts a new batch. JEI shows every recipe's mode, minimum magnet requirement, FE/t, and fluid quantities. The controller shows actual progress, stored fluids, energy demand and its current bottleneck.

## Matter and Singularity Systems

### Matter Transmutation Table

The Matter Transmutation Table is an eight-position powered synthesis machine. JEI shows the required items, counts, empty positions, total FE and minimum processing duration. Existing automation can deliver identical ingredients in pooled stacks; the table arranges complete batches into their recipe positions. Incomplete batches remain in storage.

Energy is paid in installments, so high-energy recipes can run even when the buffer is smaller than their total budget. The table waits for FE and output space, and remembers paid energy across reloads. Changing to another recipe or changing the effective processing cost starts a new batch. Existing upgraded speed and efficiency modifiers apply. The server configuration's process energy setting is the minimum base recipe cost.

Bulk EE-Matter transformations now require the table and a seed material. Representative recipes are listed below.

| Input | Output | Base FE | Minimum ticks |
|---|---|---:|---:|
| 1 EE-Matter + 1 Cobblestone | 16 Stone | 32,768 | 80 |
| 2 EE-Matter + 1 Gravel | 16 Sand | 65,536 | 100 |
| 2 EE-Matter + 1 Charcoal | 8 Coal | 65,536 | 100 |
| 3 EE-Matter + 1 Quartz | 8 Quartz | 131,072 | 120 |
| 3 EE-Matter + 1 Raw Copper | 4 Copper Blocks | 262,144 | 160 |
| 3 EE-Matter + 1 Ancient Crystal | 12 Crystallized Alloy | 262,144 | 160 |
| 4 EE-Matter + 4 Gold Ingots | 1 Diamond | 1,048,576 | 160 |
| Eight material singularities | 1 Zero Point Core | 64,000,000 | 400 |
| 12 Zero Point Cores + 256 Hyper Machine Frames | 1 Zero Point | 256,000,000 | 800 |

The default table FE buffer is 2,048,000 FE, with an input rate suitable for advanced cable networks. Existing server configurations keep their specified transfer limits.

The Comet Forge produces resource comets from raw-material and gem singularities. Iron, gold, and copper singularities produce raw-metal comets. Gem comets include diamond, emerald, quartz, amethyst, and tagged modded gems; ingot comets cannot be crafted.

### Singularity Compressor

The Singularity Compressor creates singularities from raw materials and gems at a cost of 10,240 items. Ingots, nuggets, and processed materials cannot be compressed. Existing coal, redstone, wood, stone, dirt, and EE Matter recipes remain available. Generated singularities accept the common raw-material and gem tags.

Singularities include:

- Iron
- Diamond
- Gold
- Copper
- Redstone
- Quartz
- Coal
- Energy

### EE-Matter economy

A formed Reaction Chamber synthesizes one to four EE-Matter per batch depending on its interior volume, with an exact cost of 10,240,000 FE per item. The Energy Extractor converts each EE-Matter into 4,096,000 FE and one Unstable EE-Matter. This returns 40% of the creation energy. Compressing nine items into one EE-Matter Block and unpacking that block remains reversible.

An Energy Singularity requires 10,240 EE-Matter, representing 104,857,600,000 FE of creation energy before manufacturing overhead. Resource conversion and star fabrication therefore benefit from upgraded mining, automated chemical processing, and substantial reactor or plasma power.

## Gravitational Array and stellar fabrication

Use the current Obsidrax and Carbon structure from the multiblock plan. Replace Obsidrax Block positions with at least one Machine Energy Input and one Machine Fluid Input. The array draws FE and Temporal Essence in installments and processes the required singularities or stars. It reports missing materials, output space, FE and Temporal Essence.

| Star | Temporal Essence | Total FE | Minimum ticks |
|---|---:|---:|---:|
| Yellow Dwarf | 250,000 mB | 50,000,000 | 1,200 |
| Orange | 350,000 mB | 100,000,000 | 1,600 |
| Blue | 500,000 mB | 200,000,000 | 2,000 |
| Pink | 750,000 mB | 400,000,000 | 2,400 |
| Zero | 1,000,000 mB | 800,000,000 | 3,200 |

Yellow Dwarf stars consume Iron, Gold, Coal and Energy singularities. Each successive recipe uses the appropriate additional singularity and two stars from the prior tier. The Zero Star uses two Pink Stars and two Zero Point Cores. Stars fuel the Solar Engine and can be used in stellar manufacturing.

## Zero Point

The Zero Point is a 49 × 49 × 49 containment facility with three intersecting rings, four stellar stabilization assemblies and a suspended central controller. The 2,424-block layout is available in JEI and the Multiblock Research Station with a rotatable, layer-by-layer preview. Sneak-right-click the controller to reopen the world hologram. Right-click with a Multiblock Plans item to load the layout, then right-click again to place blocks from your inventory. Bring more materials and repeat until the facility is complete.

| Required block | Count |
|---|---:|
| Carbon Block | 696 |
| Carbon Glass | 474 |
| Obsidrax Block | 512 |
| Hyper Machine Frame | 316 |
| Carbon Machine Frame | 239 |
| Electromagnet | 144 |
| Zero Point Field Coil | 32 |
| Stellar Stabilizer Assembly | 4 |
| Machine Energy Input | 2 |
| Machine Energy Output | 4 |
| Zero Point Controller | 1 |

Craft each Field Coil with four Obsidrax Sheets, two Dark Matter, one Precision Circuit Board, one Induction Coil and one Hyper Machine Frame. Each Stellar Stabilizer Assembly uses four Obsidrax Blocks, two Precision Circuit Boards, two Hyper Machine Frames and one Stellar Stabilizer. The existing Stellar Stabilizer transmutation recipe consumes a fresh Blue Star, four Precision Circuit Boards, four Neutronic Redstone, one Dark Matter, one Induction Coil, four Obsidrax Sheets and one Ferrosteel Electric Motor for 128,000,000 FE and at least 800 ticks.

Complete the facility, install a fresh Zero Star in the controller, and supply 4,000,000,000 FE through the two vertical input terminals. Charge is retained in two installments of 2 billion FE. After receiving the full charge, the rings synchronize for 200 ticks (10 seconds), consuming the star once commissioning finishes. Right-click the controller to view structure completion, charge and synchronization. Damage or unloaded containment chunks interrupt operation and synchronization. A commissioned controller resumes generation after repair without consuming another star or charge.

The four external output terminals share a default generation budget of 16,384,000 FE/t. Upgrade power ports to Obsidrax and use independent high-capacity cable or transformer networks to deliver the full output. Generation requires no ongoing fuel or coolant. Commissioned legacy controllers retain their original three-layer ring and per-side output. Breaking and replacing the controller requires the new containment facility and commissioning.

## Ultima Smelter

The Ultima Smelter is an advanced smelting system.

Guide text indicates:

- Smelts four stacks at once.
- Automatically combines nuggets into ingots.
- Combines crushing and smelting style processing.

## Blueprint Creator

Blocks:

- Blu-print Base
- Blu-print Frame
- Blu-print Controller

Build steps from the guide:

1. Build a full floor from Blu-print Base.
2. Add Blu-print Frame pillars on each corner.
3. Connect the pillars across the top.
4. Place the controller near the base.
5. Enter a name and press Save.
6. Everything inside the volume is saved as a schematic usable by the Build Gun.

## Plasma Generator component grid

The formed Plasma Generator uses a 5 by 9 GUI grid. Each slot holds one Plasma Injector, Ferrosteel Heatsink, or Induction Coil. Injectors and Coils affect four directly touching slots; Heatsinks affect all eight neighbors, including diagonals. Components can be rearranged while running; their slots retain heat even after removal.

- **Plasma Injector:** uses half its calculated Argon throughput: 4.5 mB/t base, plus 1.5 per adjacent Injector and minus 0.5 per adjacent Coil. Fractional Argon use averages across ticks. It produces one plasma unit per mB and heat equal to throughput times (1 + adjacent Injector count).
- **Ferrosteel Heatsink:** provides up to 12 heat/t cooling to each Injector in all eight neighboring slots; multiple Heatsinks stack. Each Heatsink within those eight slots of a Coil reduces its FE conversion efficiency by 20%, down to a minimum of zero.
- **Induction Coil:** receives an equal share of plasma from each adjacent Injector and processes at most 16 plasma/t. Each Coil adjacent to an Injector adds one extraction stack for that Injector, multiplying its processed plasma's 80,000 FE/unit conversion before Heatsink interference. Extra Coils add backpressure but also increase extraction; excess plasma is wasted.

While generating, Injectors also gain 1 heat per 10,000 FE/t they produce. Passive cooling removes 1 heat/t plus 1% of the slot's current heat, so operating temperature settles according to FE output and Heatsink cooling. High output or insufficient cooling can still reach the 10,000-heat rupture limit. Cooling continues while idle. Rupture vents Argon, destroys heating cores, releases plasma, and resets heat. Released plasma rises through connected air, including downward detours through bottom breaches when they lead to a higher space. It disappears upon reaching the top buildable block; below that limit, it settles and stops moving when no higher space is reachable. Installed components and stored FE remain. Breaking a running controller also releases its plasma and drops its components. Normal shutdown removes the contained plasma trail.

The Argon buffer holds 10,000 mB. Injection pauses when there is insufficient Argon or free internal FE capacity for a complete grid tick. Unconnected Injectors still consume fuel and generate heat.

Eight isolated Heatsink-Injector-Coil groups produce 2,560,000 FE/t at 32 mB Argon/t. High Flow Plasma Injectors double the group’s throughput, fuel use and output, reaching 5,120,000 FE/t at 64 mB Argon/t for eight groups. Use alternating rows with `H I C C I H H I C`, then an empty row, the same full row, another empty row, and `H I C C I H . . .` (H = Heatsink, I = Injector, C = Coil). Alternating group orientation keeps Coils away from Heatsinks. Clustering Injectors increases throughput and heat, while adding Coils reduces throughput and adding Heatsinks near Coils reduces efficiency. The GUI reports actual output, demand, local heat, and component interactions. Hover a component to highlight its affected slots in green; holding a component over a grid slot previews its placement range.

Existing generators keep their fuel and FE but start with an empty component grid. Install components before operating them.
