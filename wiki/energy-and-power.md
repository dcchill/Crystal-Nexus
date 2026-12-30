# Energy and Power

Crystal Nexus uses FE for most machines. Power can come from generators, reactors, steam, matter conversion, singularities, and late-game multiblocks.

## Energy Storage

### Battery Cell Block

The Battery Cell block stores FE for machine networks and can push FE to neighboring energy receivers.

- Capacity: 4,096,000 FE.
- Adjacent batteries combine their capacity.
- Adjacent Battery blocks balance energy toward an average, then push excess FE to non-battery neighbors.
- Energy receive/extract: up to 4,096,000 FE in the element definition.
- Use: place next to machines, cables, or other batteries to create larger buffers.

How to use it:

1. Place it next to an Energy Generator, cable, or powered machine.
2. Place more Battery Cells directly touching it if you want a larger shared buffer.
3. Put machines next to the battery or connect them with cables.
4. The battery will balance with adjacent Battery blocks and push FE to nearby receivers.

### Item Battery Cells

The mod includes several battery item tiers:

- Battery Cell
- Dense Battery Cell
- Carbon Battery Cell
- Dark Matter Battery Cell

These are important for portable powered tools. For example, the Mining Laser drains FE from energy-capable battery items in the player inventory and offhand.

### Battery Monitor

The Battery Monitor shows the current / max FE a battery system can hold.  Place it connected to a Battery multiblock.

## Energy Cables

### Energy cable tiers

Connected energy cables share a total transfer budget each game tick. The weakest cable in the connected network determines that budget. All sources, including generators pushing energy and cables pulling from batteries, use the same budget.

- Basic Energy Cable — 2,048 FE/t
- Energy Cable Mk 2 — 131,072 FE/t
- Hyper Energy Cable — 1,048,576 FE/t
- Zero Cable — up to 2,147,483,647 FE/t

Build independent cable networks or upgrade the entire connected cable network when a factory exceeds its transfer limit. Batteries can buffer power between separate networks. Values for conventional cables follow the server's cable configuration.
### Industrial transformers

Transformers isolate two cable networks so a lower-tier branch does not limit the entire high-capacity trunk. The back of the transformer accepts FE; the marked front supplies FE. Sneak-right-click with an empty hand to switch between step-down and step-up operation. Step-up accumulates power in the internal buffer and delivers it at the higher output rate when enough is stored. The transformation itself conserves FE.

| Transformer | Low-side limit | High-side limit | Internal buffer |
|---|---:|---:|---:|
| Crystal | 2,048 FE/t | 131,072 FE/t | 524,288 FE |
| Ferrosteel | 131,072 FE/t | 1,048,576 FE/t | 4,194,304 FE |
| Obsidrax | 1,048,576 FE/t | 8,388,608 FE/t | 33,554,432 FE |

This is a directional buffered FE connection. Each side has an independent total per-tick allowance. Connect only the rear and front, even if the other faces are adjacent to cables. Right-click the transformer or inspect it with a Crystal Wrench to see its mode, transfer ratings and charge.

### Rated multiblock power ports

Machine Energy Inputs and Outputs share a per-hatch total transfer allowance across their accessible faces. The rated hatch still uses the connected controller's available energy, capacity and transfer rules.

| Power port rating | Maximum transfer |
|---|---:|
| Standard | 131,072 FE/t |
| Ferrosteel | 1,048,576 FE/t |
| Obsidrax | 8,388,608 FE/t |

Right-click a formed or unbound power hatch with the next Power Port Upgrade in order. It remains the same hatch block for multiblock structure validation and retains the installed tier when dismantled and placed again. A family of several hatches can supply a large facility in parallel. Use higher-tier output hatches for Plasma Generators and Solar Engines when a standard hatch becomes the bottleneck.

### AOE Charger

The AOE Charger fills energy-capable items in nearby player inventories.

- Base range: 24 blocks.
- Range Upgrade: 48 blocks.
- Carbon Range Upgrade: 64 blocks.
- Base transfer: 512 FE/t before upgrade and SSD modifiers.
- Max transfer multiplier: 8x by default.

## Generators

### Piston Generator

The Piston Generator is an early or mid-game generator with its own GUI.

Use it when you need FE before more advanced steam or reactor infrastructure is online.

How to use it:

1. Place it near your first machines or a Battery Cell.
2. Add the required fuel/input from its GUI.
3. Route FE into cables, batteries, or nearby machines.

### Invertium Piston Generator

The Invertium Piston Generator is the higher-tier counterpart to the Piston Generator.

Use it after unlocking Invertium materials.

How to use it:

1. Replace or supplement early Piston Generators once you have Invertium.
2. Feed it the required generator input.
3. Buffer the output in batteries before sending it to larger machine lines.

### Gasoline Generator

Build a 3x3 Insulated Azurine Casing tube from `diesel_generator.nbt`: controller at one center end, then extend its centerline to 3-16 Gasoline Generator Driveshafts and cap the opposite end with casing. The all-casing structure is valid; optionally replace up to four casing blocks with Machine Fluid Inputs and up to two with Machine Energy Outputs. Output and fuel use scale linearly per driveshaft; Overfuel generates four times the FE at the same fuel rate.

### Steam Engine

The Steam Engine consumes Steam from its fluid tank and generates FE internally while its progress runs.

- Requires at least 1,000 mB Steam to run.
- Drains 1,000 mB Steam when a cycle completes.
- Generates 64 FE/t internally during the cycle before pushing stored FE to adjacent energy receivers.

How to use it:

1. Pipe Steam into the Steam Engine.
2. Keep at least 1,000 mB Steam available for each cycle.
3. Put a Battery Cell, cable, or machine next to it to receive FE.
4. Add FE Efficiency Upgrades if your setup supports them.

### High Pressure Steam Engine

This is the upgraded steam engine tier.

- Requires at least 1,000 mB Steam to run.
- Drains 1,000 mB Steam when a cycle completes.
- Generates 256 FE/t internally during the cycle before pushing stored FE to adjacent energy receivers.

How to use it:

1. Use it the same way as the normal Steam Engine.
2. Feed it a steady Steam supply.
3. Give it strong output storage or transfer, because it produces more FE per tick.

## Steam Chain

### Steam Collector

- Collects steam from radioactive material in water.
- Also collects steam from Steam Chambers placed under it.

How to use it:

1. Place it directly above a Steam Chamber for the cleanest setup.
2. Pipe Steam out of the collector into Steam Engines.
3. For radioactive-water collection, place the collector above water with radioactive material below it.

### Steam Chamber

- Requires a Steam Collector directly above it.
- Requires a water bucket in the water input.
- Requires an item tagged as `crystalnexus:steam_fuel` (coal, charcoal, or a Coal Singularity).
- Sets itself running while valid; the Steam Collector above fills itself with 25 mB Steam per tick while the chamber is running.
- Coal Singularity works as non-consumed steam fuel; other fuels are consumed when the chamber completes a cycle.

The normal setup is Steam Chamber below, Steam Collector above, then fluid pipes from the collector to Steam Engines.

How to use it:

1. Place the Steam Chamber.
2. Place a Steam Collector directly above it.
3. Put a water bucket in the water input.
4. Put steam fuel in the fuel input.
5. Pipe the collector into Steam Engines.

## Industrial steam power

### Industrial Boiler

An Azurine-tier, fuel-fired plant. Supply water and liquid fuel from the front, back, top, or bottom. Viewed from the front, the right-side fluid port exports High Pressure Steam and the left-side port exports Hot Coolant.

Each 20-tick batch takes 1,000 mB water and one of these fuel quantities.

| Fuel | Required per batch |
|---|---:|
| Heavy Oil | 50 mB |
| Gasoline | 50 mB |
| Petroleum Gas | 100 mB |
| Overfuel | 25 mB |

The outputs are 800 mB High Pressure Steam and 200 mB Hot Coolant. Both must have storage space before the cycle commits.

### Heat Exchanger

Connect Hot Coolant from the boiler and additional water to the heat exchanger. A 20-tick batch consumes 200 mB Hot Coolant, 200 mB water and 512 FE. It produces 200 mB High Pressure Steam on the right and 200 mB cooled water on the left, viewed from the front.

### Industrial Steam Turbine

The turbine is a 3 × 3 horizontal multiblock with one to eight rotors behind its controller. Build its shell and end cap with Insulated Azurine Casing. Include at least one Machine Fluid Input, Multiblock Fluid Output and Machine Energy Output.

Each rotor can process 20 mB steam per tick.

| Steam grade | FE/t per rotor | FE/t with eight rotors |
|---|---:|---:|
| Steam | 320 | 2,560 |
| High Pressure Steam | 2,000 | 16,000 |

Every processed mB becomes one mB of condensate water. The turbine scales its work to the available steam, condensate storage and FE buffer space. It stops if the structure is broken or a required output cannot accept another batch.

A complete heat recovery cycle uses 1,200 mB circulating water. The boiler makes 800 mB high pressure steam and 200 mB hot coolant, and the exchanger recovers another 200 mB steam and 200 mB water. The turbine produces 100,000 FE from 1,000 mB high pressure steam and returns 1,000 mB water. The exchanger returns the remaining 200 mB water. Subtract the exchanger's 512 FE operating cost and any fuel-refining cost to calculate the plant's net energy.

## Reactor Power

The reactor system uses a multiblock-like set of blocks:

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
- Reactor Upgrade Chip
- Reactor Permafrost Upgrade Chip

Each Reactor Core holds three fuel cells. Combine a Reactor Fuel Cell housing with Blutonium or another supported fissile material. The controller GUI pages through all cores and lets you insert or remove their cells; connected Multiblock Item Inputs also load empty slots. One loaded cell produces one third of a fully loaded core's FE and heat. Cells wear down as the reactor runs, and connected Multiblock Item Outputs collect spent cells. Fuel left in an old controller is returned when its GUI opens.

The GUI also displays stored energy, coolant, temperature, and reactor status. Each Reactor Core column needs a Control Rod above it, which can be inserted to throttle that column. Carbon Moderators between cores improve fuel efficiency and reduce heat, while adjacent Neutron Reflectors increase output. A Fluid Input anywhere on the reactor shell supplies all Coolant Channels; Heat Conductors can link core heat to those channels from up to four blocks away. The Permafrost Upgrade reduces coolant demand, while the Reactor Upgrade increases energy produced.

### Shutdown and coolant recovery

The Reactor Computer has **SCRAM** and **Reset** buttons. Reaching 1,100 °C automatically trips the reactor and inserts every control rod. A trip stops new FE and neutron flux generation and persists across world reloads. Stored FE remains available for cooling equipment. Residual heat continues to build until it decays, so maintain coolant flow after a shutdown.

Reset is available once the reactor is valid, at or below 500 °C, and every control rod is fully inserted. After resetting, withdraw the rods deliberately to restore power. If a tripped reactor remains at 1,200 °C or hotter for 100 ticks, a core can become radioactive debris. The `disableMeltdowns` gamerule prevents this damage.

Optional Multiblock Fluid Output hatches have two functions depending on placement.

- On the roof, the hatch exports Neutron Flux. Each mB consumes 1,024 FE of the reactor's generated power (half the standalone Neutron Flux Chamber cost), with throughput limited by its active fuel rods. Pipe this into chemical reactors to make fissile Azurine, fissile Chlorophyte and Neutronic Redstone.
- On the sides or floor, the hatch exports Hot Coolant. Each mB of water used to cool the reactor becomes one mB of Hot Coolant. A full 64,000 mB output tank prevents further water cooling. Route it into a Heat Exchanger and recycle the water through a turbine loop. Nitrogen continues to work as a consumable coolant.

Both ports are optional. Existing reactor builds continue to work without them.

### Spent fuel recovery

The Fluid Chemical Reaction Chamber or Mega Chemical Reaction Chamber can cool and recycle all seven fuel-cell variants. Use item output hatches to evacuate hot spent cells into shielded storage or an automated chemical line.

| Process | Input | Output |
|---|---|---|
| Cool spent fuel | 1 hot spent cell + 250 mB water | 1 cooled cell of the same fuel type + 250 mB hot coolant |
| Reprocess | 3 matching cooled cells + 750 mB sulfuric acid | 1 recovered fuel material + 750 mB radioactive slurry |
| Dark Matter recovery | 12 cooled Dark Matter cells + 3,000 mB sulfuric acid | 1 Dark Matter + 3,000 mB radioactive slurry |
| Vitrify slurry | 250 mB radioactive slurry + 1 glass | 1 vitrified nuclear waste |
| Vitrify solid waste | 1 Blutonium Waste + 1 glass + 100 mB water | 1 vitrified nuclear waste |

The recovered material depends on the original fuel: Blutonium, Pure Blutonium, Overtonium, fissile Azurine, fissile Chlorophyte, Dark Matter or Neutronic Redstone. Legacy component-less spent cells recycle through the Blutonium route. Radioactive slurry cannot be purged from the chemical chamber. Move it to a shielded cask or vitrify it.

Shielded Waste Drums hold 27 stacks and support item pipes and hoppers. Reinforced Concrete, Ferrosteel and reactor casing blocks attenuate radiation through walls. Hot spent fuel and radioactive slurry emit more radiation than cooled or vitrified waste. Use a powered Geiger Counter to monitor the surrounding field and accumulated dose before handling spent fuel.

### Industrial radiation containment

The Shielded Fluid Cask holds 64,000 mB and limits its contents' radiation emission to 0.01% of the unshielded amount. It connects to ordinary fluid capabilities, supports containers and exposes a comparator output for fill level. Casks retain their actual liquid and shielding when recovered as an item.

Radioactive slurry in ordinary pipe buffers, pumps and junctions contributes to ambient radiation, including when those unshielded fluid inventories are packed and transported. Blutonium deposits and their associated radioactive gangue also contribute to the surrounding dose. Use sealed fluid paths, shielding walls and casks near fuel reprocessing or ore treatment.

The Radiation Monitor samples the local field every 20 ticks. It provides a redstone alarm when its selected threshold is reached. Sneak-use cycles thresholds 6, 20 and 50; right-click reads the current radiation and threshold. A comparator reports the measured field at one signal level per five radiation units (up to 15). Connect the alarm to pumps or other redstone-controlled machinery to stop fluid transfer during elevated radiation.

### Reactor safety controller

Craft the Reactor Safety Controller using metallurgical and hydraulic research reports. Link it to a Reactor Computer within 64 blocks using a Link Card. Place it adjacent to a fluid input hatch bound to that reactor, then supply its separate 32,000 mB emergency reserve with water or nitrogen.

Sneak-use the controller to select a trip temperature of 850, 950 or 1,050. It latches SCRAM at the selected temperature, after 40 ticks of sustained coolant limitation, when hot containment becomes invalid, or when it receives a redstone stop signal from below. The latch provides an alarm signal and delivers reserve coolant through the adjacent hatch at up to 1,000 mB per tick. The comparator measures reserve fill. Reset the latch with sneak-use once the reactor is cold, already SCRAMmed and the external stop signal is clear. Restart the reactor separately at its computer.

Use paper on the safety controller after at least 4,000 mB of reserve coolant has been delivered and the reactor is cold and SCRAMmed. The resulting Nuclear Safety Report unlocks Neutron Shield blocks, which transmit 2% of radiation through each block. Excess solid reactor waste is retained internally until the output has space. Fission pauses under this waste backpressure while cooling and residual heat processing continue.

## Late-Game Power

### Solar Engine

The Solar Engine generates FE from a contained star. Stars lose durability while the engine operates: the current containment-stress percentage is also the chance each tick to consume one durability. When durability runs out, the installed star becomes a Dead Star.

- Yellow Dwarf Star: 1,024 durability
- Orange Star: 2,048 durability
- Blue Star: 4,096 durability
- Pink Star: 8,192 durability

Star durability cannot be enchanted or repaired by combining stars in a crafting grid or an anvil. Lower extraction and sufficient water cooling reduce containment stress and extend star lifetime.

### Zero Point

Zero Point is ultimate endgame energy. Its three intersecting containment rings occupy a 49 × 49 × 49 build volume with 2,424 required blocks. Four Stellar Stabilizer Assemblies, a fresh Zero Star and 4 billion FE commission the controller. After synchronization, the four external energy output ports share a default generation budget of 16,384,000 FE/t without ongoing fuel or coolant.

Upgrade the ports and connect suitable independent power networks for maximum throughput. The controller displays formation, startup charge and synchronization status. See the [stellar fabrication guide](multiblocks-and-late-game.md#zero-point) for the complete material bill, recipes and commissioning sequence.

## Plasma Generator component grid

The formed Plasma Generator uses a 5 by 9 GUI grid. Each slot holds one Plasma Injector, Ferrosteel Heatsink, or Induction Coil. Injectors and Coils affect four directly touching slots; Heatsinks affect all eight neighbors, including diagonals. Components can be rearranged while running; their slots retain heat even after removal.

- **Plasma Injector:** uses half its calculated Argon throughput: 4.5 mB/t base, plus 1.5 per adjacent Injector and minus 0.5 per adjacent Coil. Fractional Argon use averages across ticks. It produces one plasma unit per mB and heat equal to throughput times (1 + adjacent Injector count).
- **Ferrosteel Heatsink:** provides up to 12 heat/t cooling to each Injector in all eight neighboring slots; multiple Heatsinks stack. Each Heatsink within those eight slots of a Coil reduces its FE conversion efficiency by 20%, down to a minimum of zero.
- **Induction Coil:** receives an equal share of plasma from each adjacent Injector and processes at most 16 plasma/t. Each Coil adjacent to an Injector adds one extraction stack for that Injector, multiplying its processed plasma's 80,000 FE/unit conversion before Heatsink interference. Extra Coils add backpressure but also increase extraction; excess plasma is wasted.

While generating, Injectors also gain 1 heat per 10,000 FE/t they produce. Passive cooling removes 1 heat/t plus 1% of the slot's current heat, so operating temperature settles according to FE output and Heatsink cooling. High output or insufficient cooling can still reach the 10,000-heat rupture limit. Cooling continues while idle. Rupture vents Argon, destroys heating cores, releases plasma, and resets heat. Released plasma rises through connected air, including downward detours through bottom breaches when they lead to a higher space. It disappears upon reaching the top buildable block; below that limit, it settles and stops moving when no higher space is reachable. Installed components and stored FE remain. Breaking a running controller also releases its plasma and drops its components. Normal shutdown removes the contained plasma trail.

The Argon buffer holds 10,000 mB. Injection pauses when there is insufficient Argon or free internal FE capacity for a complete grid tick. Unconnected Injectors still consume fuel and generate heat.

Eight isolated Heatsink-Injector-Coil groups produce 2,560,000 FE/t at 32 mB Argon/t. High Flow Plasma Injectors double the group’s throughput, fuel use and output, reaching 5,120,000 FE/t at 64 mB Argon/t for eight groups. Use alternating rows with `H I C C I H H I C`, then an empty row, the same full row, another empty row, and `H I C C I H . . .` (H = Heatsink, I = Injector, C = Coil). Alternating group orientation keeps Coils away from Heatsinks. Clustering Injectors increases throughput and heat, while adding Coils reduces throughput and adding Heatsinks near Coils reduces efficiency. The GUI reports actual output, demand, local heat, and component interactions. Hover a component to highlight its affected slots in green; holding a component over a grid slot previews its placement range.

Existing generators keep their fuel and FE but start with an empty component grid. Install components before operating them.
