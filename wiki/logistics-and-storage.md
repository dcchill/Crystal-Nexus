# Logistics and Storage

Crystal Nexus includes blocks for moving items, storing inventory, routing energy, transporting fluids, and automating crafting.

## Item Collection and Movement

### Item Collector

- Works like a black hole and a hopper.
- Redstone signal disables this block.

How it works:

- Pulls item entities toward itself.
- Stores collected items.
- Has an optional item filter; if empty, any item type can be collected.
- Accepts a Range Upgrade.
- The base range is 12; Range Upgrade sets it to 25.
- A redstone signal disables the collector.

Use it to collect drops from farms, mob farms, or beam-breaking setups. Add redstone control when you need to pause collection.

### Conveyor Belts

Conveyor blocks:

- Conveyor Belt
- Input Conveyor Belt
- Output Conveyor Belt

Use belts to move items between machines where direct inventory transfer is not enough.

- Normal belts move items forward.
- Output belts pull up to 32 items from the attached inventory.
- Input belts insert items into the attached inventory.

### Item Elevator

Item Elevator blocks move items vertically.

- Item Elevator
- Downward Item Elevator
- GUI button: Toggle Direction

### Smart Splitter

The Smart Splitter has a simple filter layout:

- Input
- Overflow
- Filter slots
- Empty filter slots act as open lanes for unmatched items.

How it works:

- One slot is input.
- Colored slots are filters for left, forward, and right.
- Another slot is the overflow buffer.
- The splitter moves one item per tick.
- Filter priority is left, then forward, then right.
- If no filter matches, empty filter lanes act as "any unmatched item" lanes.
- If no route accepts the item, it tries to store it in the overflow buffer.
- Automation inserts input from the back, inserts filters from the top, and extracts overflow from the bottom.

## Storage

### Container

Works like a shulker box.

Use it as portable or compact inventory storage.

### Dimensional Depot

Depot-related items and blocks:

- Dimensional Depot Uplink
- Dimensional Depot Uploader
- Depot Downloader
- Depot Storage Upgrade

The depot system works like cloud storage for items. The uploader and downloader imply input/output endpoints, while the uplink and storage upgrade manage access and capacity.

## Automated Crafting

### Crafting Factory

- Automatically crafts based on the filtered item.
- Treats all recipes as shapeless/stackless.
- Energy per craft follows the machine material: Iron 256 FE, Crystal 512 FE, and Titanium 2,048 FE before FE-efficiency upgrades.

How it works:

- The crafting grid holds recipe ingredients.
- The output slot holds crafted items.
- The output filter slot tells the machine which normal crafting recipe result to search for.
- Ingredient matching is shape-agnostic and item-type based.
- Each successful craft costs 256 FE when the block has an energy capability.

Use it for recipes where you want a steady automated output without building a full external crafting network. Feed ingredients through belts, collectors, or depots.

How to use it:

1. Put the desired output item in the output filter slot.
2. Feed ingredients into the crafting grid.
3. Supply FE.
4. Pull crafted items from the output slot.
5. Remember that it treats recipes as shape-agnostic, so it only cares about having enough matching ingredients.

## Fluid Logistics

### Fluid pipes

| Pipe | Shared segment capacity | Fluid compatibility |
| --- | ---: | --- |
| Copper Fluid Pipe | 1,250 mB/t | Low pressure and non-corrosive fluids |
| Pipe Straight (Crystal) | 5,000 mB/t | Sealed for pressurized and corrosive fluids |
| Ferrosteel Pressure Pipe | 10,000 mB/t | Sealed for pressurized and corrosive fluids |

Pipe segments connect in all six directions. A route's capacity is limited by its weakest segment, and simultaneous sources share each segment's transfer allowance. Fluid takes one tick per pipe to arrive. Copper rejects high-pressure steam, neutron flux, sulfuric acid, acidic slurry and radioactive slurry. These classifications are defined by fluid tags and can be extended by data packs. An incompatible or disconnected route holds back fluid safely. Accepted in-transit fluid survives saving, rerouting and ordinary block recovery.

When loading older worlds, a copper pipe with incompatible fluid already in its saved buffer can flush that residue into a compatible route. It rejects additional incompatible fluid.

Use a Crystal Wrench on the appropriate arm to configure automatic, input or output mode. Wrench inspection displays actual transfer over the last twenty ticks in mB/s, maximum segment capacity and buffered fluid.

### Pipe Junction

The junction is a 6,000 mB buffer tank. Use connected pipe segments for corners or branches, and a junction when you need intermediate storage.

### Industrial fluid pumps

The Azurine Industrial Fluid Pump accepts fluid through its rear and discharges it through its marked front. It stores 32,000 mB and 64,000 FE, and spends 1 FE per 10 mB discharged (rounded up per transfer). Both active transfers and external capability calls share the selected rate. Sneak-right-click with an empty hand to cycle 250, 1,250 and 5,000 mB/t. The Ferrosteel Industrial Fluid Pump also supports 10,000 mB/t. Its comparator output reflects the buffer fill level, and a redstone signal disables both intake and discharge.

Right-click to inspect the rate, charge, fluid buffer and measured throughput. The pump can connect two separately routed pipe networks for regulation. Upstream machinery can fill its inlet while the downstream side is blocked until the buffer is full.

### Hydraulic research

Build an Azurine Industrial Fluid Pump using an Azurine Impeller Pump, machine frame, rubber, pipe segments and Carbon Chip. Discharge at least 16,000 mB of pressurized fluid and 16,000 mB of corrosive fluid through the pump. For example, use high-pressure steam from an industrial boiler and sulfuric acid from chemical processing. Inspection displays accumulated test volumes, which persist across saves.

Once both volumes are measured, right-click the pump with paper to produce a Hydraulic Calibration Report. The report is consumed in manufacturing a Ferrosteel Industrial Fluid Pump, together with a Carbon Impeller Pump, Ferrosteel frame, pressure pipes, rubber and Omega Chip. Repeat the calibration to manufacture additional reports. The test fluids remain available in your downstream storage.

## Teleport and Linking

### Tesseract

The Tesseract exists in input and output forms.

- Input endpoint: sends energy to the linked output.
- Output endpoint: receives linked energy, then pushes to adjacent receivers.
- Related item: Link Card.

Use Link Cards to bind or configure linked transfer endpoints. The input Tesseract reads linked coordinates from its Link Card slot, requires the target position to be a Tesseract Output, and transfers up to 81,920 FE/t. The output endpoint then pushes stored FE to adjacent energy receivers.

### Warp Pad

Only works when bound to another Warp Pad.

Use paired Warp Pads for entities to step on them to activate.

## Factory Controllers

Factory blocks:

- Factory Energy Controller
- Factory Item Controller
- Factory Output Controller

These blocks use Link Cards to move energy or items between a central controller and up to five linked machines. Right-click a machine or inventory with a Link Card to store its coordinates, then put that card in one of the controller's link slots.

### Factory Energy Controller

Use this as a shared FE buffer for several machines.

How it works:

- Stores up to 65,536 FE.
- Accepts and exposes FE through its energy capability.
- The Link Card row targets up to five linked blocks.
- Each linked target can receive up to 16,038 FE/t from the controller.
- Energy is inserted into the linked block from its bottom side.

How to use it:

1. Charge the Factory Energy Controller with cables, batteries, or another FE source.
2. Link cards to the machines you want to power.
3. Put those cards in the Link Card row.
4. Make sure the linked machines can receive FE on the bottom side or through a general energy capability.

### Factory Item Controller

Use this to push items from the controller into linked machines.

How it works:

- The Link Card row targets up to five linked inventories.
- The item input row pairs one-for-one with the Link Card row.
- Each item input sends to the linked target above it.
- Each pair moves one item per tick into the first target slot that accepts it.
- Side automation can insert into the paired item inputs from the top, back, right, front, and left sides.

How to use it:

1. Link cards to the machines or inventories that should receive items.
2. Put those cards in the Link Card row.
3. Feed matching input items into the paired item input row.
4. The controller will drip-feed one item per tick from each filled input slot to its linked target.

### Factory Output Controller

Use this to pull finished items back from linked machines into one central block.

How it works:

- The Link Card row targets up to five linked inventories.
- The output buffer row pairs one-for-one with the Link Card row.
- Each output buffer receives from the linked target above it.
- Each pair pulls one item per tick when the paired buffer slot can accept it.
- If the linked block has sided inventory rules, the controller pulls from its bottom output side first.

How to use it:

1. Link cards to machines that produce outputs.
2. Put those cards in the Link Card row.
3. Pull collected items from the output buffer row with hoppers, belts, pipes, or other automation.


## Factory monitoring and production planning

Use a Link Card to select a loaded machine, then use the card on a Factory Monitor. It tracks up to 16 machines in the same dimension within 128 blocks. Sneak-use the linked card to remove its link. Interact with the monitor to see operating status and fault counts. Its redstone signal indicates a fault, and its comparator indicates the number of faulted links up to 15. Unloaded machines are reported as unavailable. The monitor refreshes once a second.

The Depot CLI Terminal supports `plan <item> <amount>` for a read-only preview of recipe routes, stock demand and estimated production work. Use `factory` to inspect machines connected to the Depot network, or `factory blocked` to filter the list to equipment reporting faults. See the [Depot CLI guide](../docs/depot_cli.md) for command details.
