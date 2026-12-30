# Automation Notes

Use these notes when you start wiring machines into full factory lines.

## Basic FE Machine Line

A compact early processing line can be:

1. Energy Generator creates FE.
2. A Battery Cell is optional, but useful as a buffer.
3. Energy cables power the Crystal Ore Crusher.
4. Crusher outputs into Crystal Dust Separator using conveyor belts.
5. Separator outputs into Smelter using conveyor belts.
6. Conveyor Belts move outputs to storage.

Add FE Efficiency Upgrades to supported machines to reduce the FE consumed per operation without changing their output quantity.

## Ore Doubling and Beyond

The standard visible chain is:

- Raw ore to dust in Crystal Ore Crusher.
- Dust to nuggets in Crystal Dust Separator.
- Nuggets to ingots by crafting, smelting line, or late-game automatic combining.

The Ultima Smelter automatically combines nuggets into ingots, making it valuable for bulk ore processing.

## Power Layout Tips

- Put Battery Cells next to each other when you want a larger shared buffer.
- Use the appropriate cable tier for the required FE throughput.
- Use Tesseracts for long-distance FE transfer. The input Tesseract reads the linked coordinates from its Link Card slot and sends up to 81,920 FE/t to a linked Tesseract Output.

## Item Routing Tips

- Use Item Collectors for loose drops. They pull item entities toward the block, store items in the main slot, use the secondary slot as an optional filter, and stop while redstone-powered.
- Use Smart Splitters for one-item-at-a-time routing. Items enter from the back, filters are left/forward/right, and unmatched items try empty filter lanes before going to the overflow buffer.
- Leave a Smart Splitter lane filter empty when that lane should accept non-filtered items.
- Use the Conveyor Belt Output to pull up to 32 items from the inventory behind them, and the Conveyor Belt Input to insert belt items into the connected inventory.
- Use stacked Item Elevators for vertical item movement. Upward elevators move one item per tick into the matching elevator above; downward elevators do the same downward.

## Fluid Automation Tips

- Use Node Extractors on Oil Nodes or Lava Nodes.
- Store fluid in Fluid Tanks.
- Use connected pipe segments for directional routes. Copper supports 1,250 mB/t per segment, Crystal 5,000 mB/t, and Ferrosteel 10,000 mB/t.
- Use a Crystal Wrench on a pipe arm to cycle automatic, input and output modes. Use sealed Crystal or Ferrosteel pipes for corrosive fluids and high-pressure steam.
- Use Pipe Junctions as small buffer tanks. The neighboring pipe handles the transfer.
- For regulated feeds, install an Industrial Fluid Pump with its rear facing the source and its front facing the destination. Sneak-use changes its flow rate, and redstone stops its transfer.
- Use Fluid Packager to fill Fluid Cells automatically.

Inspect pipes and pumps with a Crystal Wrench for the measured mB transferred during the last 20 ticks, rated capacity and buffered fluid. See [Fluid Logistics](logistics-and-storage.md#fluid-logistics) for pressure ratings, pump research and control.

## Safe Reactor Practices

- Keep coolant/fluid supply stable unless using a Reactor Permafrost Upgrade Chip.
- Add Reactor Waste Output before running long-term fuel loops.
- Feed Blutonium Fuel Cells through a Multiblock Item Input and collect spent cells through a Multiblock Item Output.
- Keep Geiger Counter and the Hazmat enchantment available around Blutonium.
- Use the `disableMeltdowns` gamerule only if the pack/server wants reactors without meltdown risk.

## Mining Automation

### Node Miner Setup

1. Find an ore node.
2. Place the Node Miner directly above the node.
3. Provide FE.
4. Route outputs with belts or storage.

### Node Extractor Setup

1. Find a fluid node.
2. Place the Node Extractor directly above the node.
3. Provide FE.
4. Pipe the fluid into a Fluid Tank or machine.

For higher throughput, survey finite regional deposits using the Ore Scanner. Install a compatible Azurine or Ferrosteel Extraction Head in the machine's upgrade bay. Grade determines reserve size and yield, while head durability is spent only on a successful cycle. Use shielded storage and the Radiation Monitor redstone alarm when extracting Blutonium or processing radioactive gangue.

### Quarry Setup

The Laser Quarry mines the chunk it is placed in, scanning from one block below itself downward. It costs 1,024 FE per block, stops while redstone-powered, ignores fluids, unbreakable blocks, air, and block entities, and tries to send drops into an inventory above it before using its internal output slots. Pair it with:

- Battery buffer.
- High-tier energy transfer.
- Large storage.
- Inventory or depot storage above the quarry.
- Smart Splitter overflow route.
- Item Collector or depot system for output management.

## Component and circuit lines

The powered conveyor modules can manufacture printed boards, blank chips and carbon chips at improved yields. Use independent material feeds for each consecutive assembly arm. Ferrosteel motors now require a Carbon Chip, and Carbon impeller pumps require a synthetic rubber seal. See the [processing guide](processing-machines.md#powered-component-manufacturing) for input quantities and fabrication sequences.

## Heavy industry and factory monitoring

Use an Industrial Centrifuge to recycle ore washer water and recover extra material from tailings, or recover acid from chemical residues. Keep recovered fluid and solid products flowing through separate ports.

In a graph-controlled Assembly Line, select the centrifuge node and use the JEI recipe transfer button to configure individual solid and fluid sockets. Tailings recipes route only the selected material from the fluid input hatch. Connect feed fluid to a fluid input hatch and route every output to a compatible machine or the appropriate export hatch. Assembly Line fluid imports and exports use independent buffers. Transfers wait for downstream storage to become available. Machine nodes show conditions such as missing inputs, insufficient FE, running and blocked outputs. The controller summarizes blocked nodes.

Set lower and upper item limits at the Depot CLI using `stock set <item> <low> <high> [craft|process]`. This automates replenishment through the existing crafting job planner. See the [Depot CLI guide](../docs/depot_cli.md#automatic-stock-replenishment) for command examples and limits.

## Industrial maintenance and LUNA service jobs

Advanced processing machines and industrial plants accumulate wear from completed powered work. A charged but idle machine does not wear. Condition is visible in the machine header or Crystal Wrench inspection. At 20% remaining condition a machine is due for preventive service; when condition reaches zero, it pauses processing and retains its materials and stored FE. This includes the industrial plants, accelerator, plasma generator, reaction chamber, Matter Transmutation Table, Gravitational Array and supported Ferrosteel-and-higher processing machines.

For FE-driven operations a full service interval represents 1,024,000,000 FE of paid work. Fuel-driven industrial plants accrue equivalent work from batch duration and rotor count, while the Plasma Generator accrues wear from active injector ticks. The thresholds are intended for long-running factories.

Produce four Maintenance Kits by reacting 250 mB Heavy Oil with an Azurine Bearing and Synthetic Rubber in a Fluid Chemical Reaction Chamber. Right-click a worn machine with a kit to restore full condition. A healthy machine consumes no kit. Condition and power-port upgrades persist when machines are packed for relocation.

In a LUNA Transport or Builder program, install a linked destination card for the machine. Use **Machine Needs Service** to check condition and branch to **Service Machine** when service is due. Keep Maintenance Kits in drone cargo. A successful service consumes one kit and 256 FE. The drone respects access protection, navigates to the destination, and reports missing kits, insufficient battery or an invalid target through its existing failure output.

Use **Fluid Flow** with a destination card linked to an industrial pump or pipe to branch on measured mB/s. In Fluid Transport mode, **Set Pump Rate** can adjust an industrial pump to 250, 1,250, 5,000 or (Ferrosteel only) 10,000 mB/t. Each actual rate change costs the drone 20 FE.
