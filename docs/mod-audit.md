# Crystal Nexus industrial and nuclear design audit

**Repository snapshot** — `af37592b` (new machine parts and assembly), Minecraft 1.21.1 / NeoForge 21.1.190.

### Implementation progress

- **First milestone complete.** Iron Hammer, a standalone steam-power bootstrap, full-cost processing debits for core machines, and seven repaired progression recipes.
- **Second milestone complete.** Shared electrical network budget per tick, Crystal Ore Washer, native metal dusts, recoverable material-specific tailings, balanced slurry yields, acid leach byproducts and acid recovery.
- **Third milestone complete.** Three-tray oil fractionation tower, heavy oil and petroleum gas chemistry, fuel-fired industrial boiler, heat recovery, modular steam turbine with condensate recycling, JEI recipes and multiblock plans.
- **Fourth milestone complete.** Latched reactor shutdown, residual heat and localized core damage, optional heat recovery and irradiation outputs, fuel provenance, seven fuel-specific recycling recipes, waste vitrification, shielded storage, and loaded-chunk radiation sampling.
- **Fifth milestone complete.** Metal-conserving bulk plate pressing, printed/carbon/precision circuit substrates, tiered electronic assembly, multi-output physical production recipes, precision components exclusive to processing lines, and electronics progression advancements.
- **Sixth milestone complete.** Ferrosteel Industrial Centrifuge with three independently checked solid product slots, material-specific tailings separation, acid and radioactive residue recovery, stock quotas with saved refill thresholds, and graph-controlled factory routing with independent fluid imports and exports and machine bottleneck status.
- **Seventh milestone complete (cosmic integration).** Recipe-specific beam modes, magnet and ring requirements, exact distributed FE, separate coolant/reagent tanks and heat recovery, Argon-fed dark matter synthesis, reactor-flux-assisted Neutronic Redstone production, and full-tick Plasma Generator output backpressure. The powered transmutation economy now has recipe-specific energy and duration, saved FE installments and seed-based material manufacturing. The Gravitational Array uses staged stellar energy and Temporal Essence budgets, supports complete processing through actual ports, and displays formation bottlenecks. Zero Point commissioning consumes a Stellar Stabilizer fabricated with a fresh Blue Star, precision electronics, reactor irradiation and accelerator/plasma components. Existing operating units retain commissioning.
- **Eighth milestone complete.** Advanced machinery accumulates persistent wear from paid processing and pauses with its work intact until serviced. Petroleum-derived maintenance kits support manual servicing and programmable LUNA inspection and service jobs. Power hatches have upgradeable, shared transfer limits. Three directional transformer tiers isolate neighboring power grids, buffer energy and support step-up and step-down operation. Machine inspection, factory routing and machine screens expose maintenance condition and port ratings. Wrench recovery and ordinary block drops preserve industrial hardware condition and installed upgrades.
- **Ninth milestone complete.** Shared per-tick fluid-route budgets, material-specific pressure and corrosion ratings, 10,000 mB/t Ferrosteel pressure pipes, persistent in-transit fluid, safe rerouting and actual flow measurements. Azurine and Ferrosteel industrial pumps provide powered directional regulation, a comparator signal and redstone shutoff. Hydraulic research requires measured pressurized and corrosive fluid discharge and produces a manufacturing report for the higher-tier pump. LUNA can compare measured fluid throughput and adjust pump rates through linked destinations.
- **Tenth milestone complete.** Five finite regional deposits coexist with renewable nodes. Geological grade is deterministic per material and region, and biome-specific placement provides iron/sulfur, copper/gold, Azurine/clay, Blutonium/gangue and crude oil extraction. The Ore Scanner surveys grade, depth and reserve. Azurine and Ferrosteel extraction heads increase yield and speed, wear with completed work, and gate advanced deposits. The complete primary and secondary output batch must fit before FE, head durability or reserves are consumed. Radioactive gangue treatment feeds the existing slurry-recovery loop. Shielded Fluid Casks preserve radioactive liquids during storage and relocation, fluid buffers and containers contribute to actual radiation, and configurable Radiation Monitors provide alarm redstone and comparator outputs.
- **Eleventh milestone complete.** Advanced extraction heads support fresh and return drilling-fluid tanks, reduced wet-cycle FE and duration, and geological research earned from completed wet extraction. Used mud is centrifuged back into reusable drilling mud and cuttings. Blutonium extraction returns radioactive slurry and requires a contained fluid path.
- **Twelfth milestone complete.** A local Factory Monitor samples up to 16 linked machines, reports live operating faults, exposes a redstone alarm and counts faults through a comparator. Depot `plan` previews material demand, selected processing routes and estimated work without reserving stock. Depot `factory` lists connected equipment and production bottlenecks.
- **Thirteenth milestone complete.** Oxygen-assisted sulfuric acid production, Azurine concentration and refining, precision carbon charges, bulk Ferrosteel alloying, extraction-head recycling and ceramic production from cuttings. Metallurgical research ties geological surveying and chemical processing into higher-tier equipment.
- **Fourteenth milestone complete.** Configurable reactor safety interlock, automatic latched SCRAM, a separate emergency coolant reserve, controlled reset and measured safety commissioning. Neutron Shield blocks provide stronger radiation attenuation. Reactor waste backpressure retains excess radioactive material and stops fission while cooling continues.
- **Fifteenth milestone implemented.** Automated survival-resource crafting and coal-steam bootstrap, material-efficient production balancing, assembly enclosure validation, updated recipe and automation regressions, advancements and player-facing operating documentation. Long-duration survival-world playtesting remains a manual balance activity.

**Verification through milestone four.** The combined industrial and nuclear suite passed all 33 tests, followed by all eight nuclear tests after the dose-recovery correction. All six reactor unit tests passed. The broader 169-test server run had 25 failures, all reproduced on the original snapshot (26 failures across its 144 tests). The original material-yield regression now passes. The invalid Atmosphere Collector loot table was corrected, and the latest server resource load reported no recipe or loot parsing errors.

**Verification through milestone five.** The 77-test component, assembly, processing and industrial server suite passed 69 tests. Its eight failures were reproduced on the original 38-test processing, assembly and parts suite. All new component manufacturing tests passed, including expanded conveyor batches, precision circuit inputs, temporal essence, press progress and material conservation. Nine of the eleven selected unit tests passed, with the remaining two failures already present on the original checkout. All resource JSON parsed, and the server reported no recipe or loot parsing errors.

**Verification through milestone six.** All 42 focused industrial, component, bootstrap, plant, nuclear and heavy-industry GameTests passed. The broader 81-test regression suite passed 73 tests, with the same eight failures as the original processing, assembly and parts baseline. The new tests cover component-aware tailings, simultaneous solid/fluid output backpressure, exact FE cost, save/reload, radioactive waste recovery, stock replenishment hysteresis and duplicate-job prevention, and graph routing through actual ports. All 2,795 resource JSON files parsed.

**Verification of the first cosmic integration work.** All 56 focused cosmic, plasma, heavy industry, component, bootstrap, plant and nuclear tests passed. The accelerator item-handler automation test also passed in the earlier broader run, resolving an original baseline failure. Two remaining unrelated automation failures in that run were already present in the original parts suite. Plasma tests now check the current injector throughput, passive cooling, a physically achievable high-flow rupture, and full-tick FE backpressure. All 2,796 resource JSON files parsed.

**Verification of the completed cosmic integration.** The final 76-test cosmic, transmutation, plasma, heavy industry, nuclear, assembly-parts, components, bootstrap, plant and industrial regression run passed 75 tests. All 64 focused progression and stellar tests passed. The single failure, `inputtanksacceptingredientsbutneverexportthem`, was reproduced on the original parts baseline. The previously failing accelerator and Energy Extractor item automation tests now pass. The new tests verify exact matter creation/extraction FE, paid transmutation progress over reloads, actual rotated stellar port formation and full star fabrication, Solar Simulator port formation, and one-time Zero Point commissioning and legacy migration. All 2,799 resource JSON files parsed without recipe or loot load errors.

**Verification through milestone eight.** All 69 focused factory and progression tests passed before the final regression run. The final 162-test factory, cosmic, plasma, industrial, assembly, processing, parts, drone and Heavenshatter suite passed 156 tests, including all five new factory infrastructure tests. Its six failures were present on the original processing, assembly and parts baseline. New coverage verifies directional transformer networks and shared transfer budgets, power-port upgrades and portable state, wear and manual service, actual LUNA service jobs, and maintenance-kit production from heavy oil. All 2,822 resource JSON files parsed.

**Verification through milestone nine.** The broader 301-test run passed 274 tests. All 27 failures match the original reactor, processing and assembly baselines. The final 77-test fluid logistics and industrial progression suite passed in full, including all seven new tests. These verify pressure and chemical compatibility along mixed-material routes, shared segment budgets, saved and portable in-transit fluid, migration of old copper-pipe contents, powered regulation and redstone shutoff, research report production, and LUNA flow sensing and rate adjustment. The accelerated starter steam plant and Celestial Gear Forge tests were adapted to exercise the new shared per-tick limits. All 2,849 resource JSON files parsed.

**Verification through milestone ten.** All 75 focused extraction, fluid logistics, nuclear and industrial progression tests passed, including the seven regional extraction and containment tests. The independent 167-test source-snapshot regression passed 161 tests, and its six failures match the original processing and assembly baseline. The tests verify deterministic regional grading, loaded world-generation definitions, paid scanner surveys, combined ore/byproduct backpressure, finite reserves across machine replacement and saves, advanced drill gating and wear, exact oil extraction, legacy renewable nodes, gangue leaching, portable radioactive fluids and casks, and the live radiation alarm. The final wider run used an isolated build directory because concurrent Zero Point work was recompiling the shared workspace. All 2,914 resource JSON files parsed. Regional deposit distribution and rates still need a survival-world balance pass.

**Verification through milestone fifteen.** All 176 focused GameTests passed, spanning extraction, chemistry, fluid logistics, factory controls, nuclear lifecycle, steam bootstrap, assembly, processing, parts, drones, Heavenshatter and cosmic industry. All nine new research, factory and nuclear tests passed. The broader 309-test run passed 289 tests, with 20 failures reproduced in the earlier baselines. Seven of the 27 failures in the milestone-nine wide run are now resolved. The final focused run also verifies that dismantling a reactor releases both stored and pending waste. The survival bootstrap uses actual crafting recipes to construct its steam plant from survival-accessible ingredients, then produces the first Crystalized Alloy using coal and water. All 2,957 resource JSON files parsed successfully. Sustained manual survival-world sessions and the remaining historical broad-suite failures are outstanding.

The following findings describe the original repository snapshot. The current [energy](../wiki/energy-and-power.md) and [processing](../wiki/processing-machines.md) guides describe the implemented changes.

## Executive assessment

Crystal Nexus already has the ingredients of a substantial industrial-tech mod. Its nine material tiers, physical production lines, fluid transport, programmable depot and drones, modular reactor, particle accelerator, plasma generator and stellar engineering form a distinctive progression. The biggest opportunity is to connect these systems into a coherent industrial economy.

GregTech is a useful reference for staged technological unlocks, material forms, production ratios, power distribution and increasing automation. HBM's Nuclear Tech Mod is a useful reference for hazardous materials, petrochemical infrastructure, reactor engineering, fuel diversity, radioactive byproducts and cleanup. Crystal Nexus's fictional materials, spatial machines and cosmic endgame give these ideas a natural home.

The first development priority should be fixing the existing progression and energy accounting, followed by expanded chemical and nuclear loops. Recipe complexity should purchase a meaningful improvement in efficiency, scale, automation, safety or access to new processes.

### Audit scope

Reviewed the source tree, registries, 665 recipe JSON files (389 shaped/shapeless crafting, 251 Crystal Nexus-specific recipes, 25 other recipes), material definitions and tags, configuration, world-generation definitions, existing tests, player wiki and representative machine textures. The repository contains 1,425 Java source files and 44 Java unit-test source files. JSON syntax validation across the resource tree succeeded with UTF-8 BOM handling. Generated recipes and external mod recipes can extend these counts at runtime.

This is a static design and implementation audit. An offline Gradle test attempt was blocked by a read-only Gradle wrapper lock in the user cache. Runtime balance, structure formation and dedicated server behavior therefore remain unverified. Gameplay proposals and example numerical targets below are design suggestions.

## 1. Priority findings

| Priority | Finding | Impact | Proposed resolution |
|---|---|---|---|
| P0 | Apparent circular standalone survival bootstrap | First machine and power generation may be unreachable from a fresh world | Add a mundane hammer and fuel-fired early power route. Verify a fresh-world recipe closure. |
| P0 | FE extraction limits undercut intended processing costs | Higher-tier crushing, separation and refining can operate far cheaper than their tier model promises | Separate internal process energy consumption from external extraction and require the full cost before committing output. |
| P0 | SCRAM lacks a persistent shutdown state | Reactor risk and recovery behavior are incomplete | Introduce latched shutdown, residual heat, damage and an explicit reset. |
| P1 | Generated ore slurry has high yield and secondary outputs are unused | Ore multiplication and chemistry lack an intentional balance | Define complete material mass balances and activate material-specific byproducts. |
| P1 | Assembly alternatives often duplicate existing crafting outputs | Building production lines can be optional even deep in progression | Make automation routes substantially cheaper and reserve advanced components for industrial manufacture. |
| P1 | Cable capacity appears enforced per routing call | Parallel sources may bypass intended electrical infrastructure limits | Meter aggregate per-tick transfer using the existing cached network manager. |
| P1 | Nuclear irradiation can be supplied entirely by FE, and spent fuel is generic | Reactors have limited integration with broader resource progression | Give fission valuable exclusive materials, staged fuel recovery and an irradiation interface. |
| P1 | Radiation is proximity/effect driven with expensive volume scans | Shielding, containment and monitoring lack consistent gameplay | Unify radiation sources, persistent dose, shielding and a spatial index. |
| P2 | Tier names, machine coverage and recipe tier conventions differ | Confusing upgrades and unintended progression routes | Publish one tier table and standardize recipe gating across all machine families. |
| P2 | Oil, steam, air separation and exotic power have limited feedback loops | Generation can outpace the industrial infrastructure needed to sustain it | Expand fluid products, thermal cycles and power budgets. |
| P2 | Wiki and advancement progression lag behind code | Players have difficulty discovering newer systems | Bring the guide, JEI and advancements into alignment with live recipes. |

### P0 — bootstrap and progression reachability

The bundled iron sheet and rod crafting recipes require the `c:hammers` tag. Its four supplied hammer choices begin at Crystalized Alloy. The Crystal Alloy Hammer itself requires three alloy blocks (27 ingots), and the purifier that creates alloy needs an Iron Machine Frame made from iron plates and bolts. Bolts also require plates and rods. The powered Parts Assembler requires a Crystal frame, metal parts and a motor, reinforcing the cycle.

The independent power route also needs attention. The Piston Generator requires a Crystal frame and pump, the Steam Chamber requires Azurine, the Steam Engine requires alloy, and the turbine requires an Iron frame. The purifier consumes FE. The bundled recipes examined do not expose an independent low-tier hammer and power source. Another mod supplying these items may make the chain reachable, and world-generation loot could affect it. Validate with a standalone survival test.

**Fix:** craft a basic iron or stone hammer from vanilla resources. Add a rudimentary solid-fuel generator or a coal-fired boiler and starter steam dynamo, all constructible from manually formed iron parts. The first powered press should use a cheaper one-ingot plate recipe, followed by powered lathe and purifier. This establishes a genuine manual-to-automated transition. Keep the Crystal Alloy Hammer as a durable upgrade.

Evidence: [iron sheet](../src/main/resources/data/crystalnexus/recipe/iron_sheet_recipe.json), [hammer tag](../src/main/resources/data/c/tags/item/hammers.json), [alloy hammer](../src/main/resources/data/crystalnexus/recipe/crystalalloy_hammer_recipe.json), [purifier](../src/main/resources/data/crystalnexus/recipe/purifier_recipe.json), [iron frame](../src/main/resources/data/crystalnexus/recipe/iron_machine_frame_recipe.json), [parts assembler](../src/main/resources/data/crystalnexus/recipe/parts_assembler_recipe.json), [purifier energy](../src/main/java/net/crystalnexus/procedures/CrystalPurifierOnTickUpdateProcedure.java).

### P0 — real versus intended FE economics

The current `MachineTier` progression doubles energy per operation and reduces processing time at each material tier. A base 4,096 FE operation should cost 2,048 FE at Iron, 4,096 at Crystal and 524,288 at Hyper.

However, normal crusher, dust separator and refinery processing compare stored energy against the lesser of the intended cost and the configured storage extraction cap. Their storage implementations pass extraction through ordinary NeoForge EnergyStorage, and the completion paths call extractEnergy once without checking for a full debit. At default caps, the crusher and separator can extract at most 2,048 FE per call, and the refinery at most 10,240 FE per call. For an unupgraded Hyper crusher operation, the nominal 524,288 FE cost can thus be capped to 2,048 FE, a potential 256-fold discrepancy. The assigned assembly crusher path handles energy differently.

Correct this before changing any generator or tier balance. Use full-cost internal debits (the arc furnace already exposes consumeEnergy) or per-tick process debits, with external capability limits applied only to external transfers. Parallel crafts should reserve the sum of their costs and output space. Define consistent behavior for stalling, reload, recipe/input changes and automation. Compare the energy shown in JEI and the machine GUI against actual buffer changes.

Evidence: [MachineTier](../src/main/java/net/crystalnexus/processing/MachineTier.java), [crusher processing](../src/main/java/net/crystalnexus/procedures/CrystalCrusherOnTickUpdateProcedure.java), [crusher storage](../src/main/java/net/crystalnexus/block/entity/CrystalCrusherBlockEntity.java), [separator processing](../src/main/java/net/crystalnexus/procedures/DustSeparatorOnTickUpdateProcedure.java), [refinery processing](../src/main/java/net/crystalnexus/procedures/RefineryOnTickUpdateProcedure.java), [refinery storage](../src/main/java/net/crystalnexus/block/entity/RefineryBlockEntity.java), [machine configuration](../src/main/java/net/crystalnexus/config/CrystalnexusConfig.java).

### P0 — reactor shutdown and failure

The existing balance has a SCRAM threshold of 1,100 and a maximum temperature of 1,200. Simulation sets a SCRAM status and returns when the threshold is crossed. The status change can play a failure sound, controlled by the meltdown gamerule. The simulation does not persist a trip latch or move rods, and the identified gamerule path does not cause structural meltdown damage. Heat is based on an aggregate controller temperature and reactor load. Thus an operator sees the warning, but engineering a shutdown system has little value.

Use a persistent reactor state machine (offline, starting, running, tripped, cooling, damaged). A trip immediately inhibits generation and inserts rods. Decay heat continues to require cooling. Make severe damage a separate, configurable result of continuing unsafe temperature or insufficient containment. A reset should require safe heat, coolant and intact structure. Preserve the existing reactor planner and add safety margins to its optimization.

Evidence: [ReactorSimulation](../src/main/java/net/crystalnexus/reactor/ReactorSimulation.java), [ReactorBalance](../src/main/java/net/crystalnexus/reactor/ReactorBalance.java), [reactor cooling tests](../src/main/java/net/crystalnexus/gametest/ReactorCoolingGameTests.java).

## 2. Progression architecture

Use the existing materials and their internal numeric levels as the backbone. The legacy names Titanium, Titanium Carbide and Tungsten map to Azurine, Ferrosteel and Obsidrax respectively. Player-facing names should follow the actual material identity.

| Level | Era | Required capability | Reward and defining infrastructure |
|---|---|---|---|
| 0 Iron | Manual / steam | Vanilla metals, hand tools, solid-fuel heat | Hand forming, boiler, low-rate machines, basic belts |
| 1 Crystal | First electric factory | Purified Ancient Crystal, early circuits | Reliable FE, motors, crushers, presses, node surveys |
| 2 Chlorophyte | Chemical industry | Chlorophyte, oil, rubber and acid | Automated washing, basic refining, circuit press, improved logistics |
| 3 Invertium | Advanced chemistry | Inversion and stabilized Blutonium | Fluid chemistry, advanced reagents, corrosion-resistant transport |
| 4 Azurine | Heavy industry | Azurine extraction and high-temperature metallurgy | Lathe, precision parts, combustion plant, heat exchangers, basic research reactor |
| 5 Carbon | Composite industry | Resin, carbon fibers, engineered ceramics | Pressure vessels, high-capacity pipes, neutron science, programmable factory |
| 6 Ferrosteel | Nuclear industry | Alloy production, advanced components, irradiation | Modular fission plant, fuel reprocessing, precision electronics, plasma generation |
| 7 Obsidrax | Extreme engineering | Accelerator products, arc furnace, cryogenic treatment | High-performance assemblies, robust containment, megafactory-scale processing |
| 8 Hyper | Cosmic industry | Exotic alloys and massive industrial output | Singularities, stellar systems, comet manufacturing, Zero Point |

This is a proposed design ordering. Current machines and recipes overlap these eras. For example, the bundled Fluid Chemical Reaction Chamber requires Invertium, while most frame recipes consume the base Iron Machine Frame directly. Define which processes may be bypassed deliberately. Require the previous era's industrial capabilities to enter the next era. Use reusable manufacturing processes for factory expansion.

### Electrical infrastructure

The cached `EnergyCableNetworkManager` provides a strong foundation. It discovers components and endpoints and computes the component bottleneck from the weakest cable. However, its routing budget is currently capped anew per invocation, and multiple sources can call it per tick. There is also no explicit voltage-domain or distance-loss model in the inspected routing logic.

Recommended design:

- Continue to expose conventional FE capabilities for mod interoperability. Internally, add Crystal Nexus power ratings and machine input demand.
- Treat higher-tier cable networks, transformer blocks and power hatches as industrial infrastructure. Give cables explicit throughput, circuit breakers and distribution limits. Use a shared per-tick budget first, then consider path-specific limits to allow independent parallel branches.
- Machines should accept energy up to their rated input and accumulate a valid process budget. A weak supply slows or stalls work. An optional hard-mode overload setting can damage an incompatible grid, with clear warnings and breakers.
- Make recipe minimum tier, normal FE/t, duration, parallel capacity and total FE visible everywhere. Overclocking should be an informed choice. For example, a nominal Crystal recipe costing 4,096 FE over 100 ticks averages about 41 FE/t, while its Hyper counterpart nominally costs 524,288 FE over 20 ticks (26,214 FE/t). Test those demands against actual generation and distribution.
- Give multiblock energy hatches rated tier and throughput, using existing port binding. Add parallel production through multiblocks or capacity upgrades with explicit resources and full per-craft payment.
- Keep random SSD quality as an optimization layer with deterministic base technologies. Cap combined efficiency so that upgrades cannot invalidate energy progression.

Evidence: [EnergyCableNetworkManager](../src/main/java/net/crystalnexus/block/entity/EnergyCableNetworkManager.java), [MachineUpgradeHelper](../src/main/java/net/crystalnexus/util/MachineUpgradeHelper.java), [MultiblockPortTarget](../src/main/java/net/crystalnexus/multiblock/MultiblockPortTarget.java). Reference: [GregTech electric machines](https://gregtechceu.github.io/GregTech-Modern/1.21/Gameplay/Electricity/Machines/).

## 3. Materials, mining and ore processing

### Existing strengths and gaps

Crystal Nexus already has common material tags, generated crushing, slurry and refining recipes, automatic parts recipes, datapack material profiles and explicit tier gates for several high-value materials. There are four bundled profiles (Blutonium, Chlorophyte, Invertium and Lapis). Extend these systems into a shared material and processing foundation.

The normal generated chain makes two dust per ore/raw input. The advanced route creates 1,000 mB slurry from one source and 100 mB reagent by default, then refines each 500 mB into three dust, yielding six dust in total. Standard generated separation converts dust into 11 nuggets (about 1.22 ingots). Combining both advanced operations can nominally yield 66 nuggets (7.33 ingots) per source before exceptions. These ratios should be treated as a deliberate design choice and documented. A `secondary_output` field is parsed and synchronized, but is not consumed in the generated processing results examined.

Define a richer profile for each material with primary outputs, optional byproducts, reagent costs, ore-stage tier, heat requirements, tailings and an explicit conversion ratio. Keep specialized powder, mineral and exotic routes opt-in where generic ore doubling would circumvent progression. The raw Blutonium and ore vanilla-smelting recipes presently allow access to the metal without respecting the advanced crushing tier listed in its profile. Decide whether that is an intended emergency yield or a gate bypass.

Evidence: [MaterialProcessingCatalog](../src/main/java/net/crystalnexus/processing/MaterialProcessingCatalog.java), [refinery runtime](../src/main/java/net/crystalnexus/procedures/RefineryOnTickUpdateProcedure.java), [material profiles](../src/main/resources/data/crystalnexus/crystalnexus/material_processing/), [Blutonium smelting](../src/main/resources/data/crystalnexus/recipe/blutonium_ingot_smelt.json).

### Recommended processing ladder

| Route | Illustrative product per raw input | Purpose |
|---|---|---|
| Furnace | 1 ingot | Emergency availability for ordinary metals |
| Crusher and furnace | 2 dust, then 2 ingots | First electric ore processing |
| Crusher, water wash, separator | 2.5 ingot-equivalent plus recoverable side material | Water supply and byproduct farming |
| Acid leach, filter, refinery | 3–4 ingot-equivalent plus residue | Better recovery at higher chemical cost |
| Advanced metallurgy | Material-specific output and purified additives | High-quality alloy production and rare byproducts |

These are sample targets to calibrate in playtesting. Ore bonuses should apply to ore/raw feedstock only. Conversions of ingots, plates, dusts, nuggets and recycled components must be bounded by their material value.

**New processing capabilities in order of usefulness**

1. **Ore washer** — crushed feed plus water produces washed material, tailings and trace byproduct.
2. **Centrifuge / industrial separator** — separates mixed dust, refining residue and exhausted fuel streams.
3. **Electrolyzer** — uses FE and electrolyte to recover materials from processed feed or produce useful industrial gases.
4. **Heated alloy furnace** — build on the Azurine blast furnace and arc furnace, giving coils, oxygen supply, temperature and ingot quality a gameplay role.
5. **Chemical crystallizer** — processes purified crystal solutions and produces crystal grades for electronics and rare catalysts.

Prefer expanded datapack definitions and existing recipe serializers where they fit. Fix the generated dust/separation paths and add byproduct-aware output slots before introducing new processing families.

### Resource geography

Existing ore, oil deposits, nodes and resource meteors are ideal for building distributed factories. Develop regional ore associations, e.g. iron and sulfur deposits, copper/gold deposits, Blutonium pockets with radioactive gangue, and Azurine with ceramic-related minerals. Improve scanners to report composition, richness, depth and extraction readiness. Add richer well/node grades, and make advanced drill heads, pumping rate and drilling fluid affect throughput. Keep low-yield sustainable nodes useful and add richer deposits that deplete or require servicing. Gate mass mining and Quantum Miner output by the industrial era and resources already discovered.

Use the existing vanilla ore features and node systems as the starting point. New large deposits should generate in unexplored chunks. Reference: [GregTech ore generation](https://gregtechceu.github.io/GregTech-Modern/1.21/Gameplay/Ore-Generation/), [materials system](https://gregtechceu.github.io/GregTech-Modern/1.21/Modpacks/Materials-and-Elements/).

## 4. Component manufacturing and automation

The latest release has a particularly strong feature: `ProcessingLineRecipe` supports physical press, drill, engrave, weld, assemble, fluid application and nanofabrication steps. The Assembly Line graph, Depot programs, belts, filters and LUNA drones can provide industrial automation at several scales.

Many new line recipes coexist with crafting recipes: iron bearing, copper impeller, stator, electric motor, pump, Azurine and Ferrosteel variants, reactor fuel-cell shell and meteorite sheet. Alternatives can create meaningful efficiency upgrades, but progression should eventually require the machinery. For instance, the reactor shell's crafting recipe uses two Azurine plates plus an empty cell, while its line uses a single plate and two operations, giving the line a material incentive.

### Component standard

| Component | Engineering role | Manufacturing path |
|---|---|---|
| Plates, rods, bolts, tubes | Basic structural and mechanical parts | Hand hammer, then press/lathe |
| Wires, insulated cables, coils | Electrical infrastructure | Wire-forming and rubber insulation |
| Bearings, shafts, gears, stators | Motion, pressure and power | Drill, lathe and physical assembly |
| Motors, pumps, conveyors, pistons | Automation and fluid movement | Part assembly, motor or pump tiers |
| Board, wafer, connector and chip | Controls and computation | Chemical treatment, press, engrave, assemble |
| Seals, filters and lined vessels | Hot/corrosive/radioactive fluid control | Polymer, ceramic, advanced alloy manufacturing |
| Rotor and pressure-control assembly | Large turbine and process equipment | Heavy machining and balancing |

Use standardized parts and tagged forms for compatibility. Keep low-tier hand crafting as a workable bootstrap and poor-yield alternative. From Azurine onward, give industrial recipes a clear efficiency advantage, with Ferrosteel and higher precision components requiring a line or specialized multiblock. Avoid adding multiple decorative intermediates with only one use.

An example motor and pump line would drill pressed iron into a bearing, form a stator from copper wire and an iron core, and combine the bearing, shaft, stator and conductor into a motor. The pump then combines the motor, impeller, body and seal. Advanced pumps offer flow, pressure and chemical compatibility in addition to speed.

**Electronics:** expand the existing Silicon → Blank Circuit → Carbon Chip → Omega Chip branch into board manufacture, silicon wafers, conductive traces, chip packaging and assembly. Carbon/Omega should be associated with improved machine control and throughput, research and parallelization. Retain the existing processing modules for these operations and add a small number of missing operations only when justified.

Evidence: [ProcessingLineRecipe](../src/main/java/net/crystalnexus/recipe/ProcessingLineRecipe.java), [parts defaults](../src/main/java/net/crystalnexus/processing/PartsAssemblingDefaults.java), [motor line](../src/main/resources/data/crystalnexus/recipe/processing_assembled_electric_motor.json), [AssemblyGraphRuntime](../src/main/java/net/crystalnexus/assembly/AssemblyGraphRuntime.java), [depot automation](depot_cli.md), [drone automation](drones.md).

## 5. Petrochemicals, steam and power plants

### Oil refining

Oil nodes, crude oil, gasoline, overfuel, resin, nitrile, rubber and sulfuric acid already connect to machines and power. The current fluid gasoline recipe combines 50 mB crude oil and 50 mB sulfuric acid into 100 mB gasoline. Overfuel uses gasoline and coal blocks, while resin uses crude oil and slime. A single refinery recipe can make synthetic rubber using oil and slime. The existing alternative fuel-cell chemical recipes and fluid recipes need common economics.

A small multi-output petroleum system would have a large effect on factory planning:

| Facility | Feed | Useful products |
|---|---|---|
| Settler | Crude oil | Clean crude, contaminated water |
| Distillation tower | Clean crude and heat | Light fuel, heavy oil, petroleum gas, tar |
| Fuel upgrader | Fuel fraction and catalyst | Gasoline, diesel-grade fuel, overfuel feedstock |
| Chemical reactor | Gas/oil fraction and other reagents | Resin, synthetic rubber, plastic precursor, solvent |
| Sulfur recovery and acid production | Sulfur-bearing residue | Sulfur, reusable reagent |
| Waste treatment | Contaminated water, acid residue, tailings | Recovered water/reagent, stabilized waste |

Balance every route in mB and FE, with limited output tank capacity and explicit byproduct handling. Give players shutters/vents, filters, tanks, routing valves and a choice to burn, reuse or treat secondary streams. An atmospheric separation line should retain useful output for oxygen (metallurgy), nitrogen (cooling/cryogenics) and argon (plasma), with FE and compressor demand.

Start by enhancing the existing Refinery and Mega Chemical Reaction Chamber. The current single-fluid-output/single-item-output recipe schema will need multi-output handling for real fractionation. The existing gas generator already has a configurable-length driveshaft structure (3–16 shafts), and this is a natural consumer of the upgraded fuel network.

Evidence: [gasoline reaction](../src/main/resources/data/crystalnexus/recipe/fluid_chemical_reaction_gasoline.json), [overfuel reaction](../src/main/resources/data/crystalnexus/recipe/fluid_chemical_reaction_overfuel.json), [rubber refining](../src/main/resources/data/crystalnexus/recipe/synthetic_rubber_from_oil_refining.json), [gasoline generator](../src/main/java/net/crystalnexus/block/entity/GasolineGeneratorControllerBlockEntity.java). Reference: [HBM petroleum processing](https://nucleartech.wiki/wiki/Guide%3A_Petroleum_Processing).

### Steam and heat

Steam currently has a collector, chamber, turbine and two engine tiers. Turn this into a real plant-scale thermal loop:

- Fuel-fired boilers produce low-pressure steam. High-pressure boilers, nuclear heat exchangers and heat recovery create more valuable steam.
- Turbines consume a steam stream, produce FE and output condensate or exhaust. Cooling towers return water, industrial pumps circulate coolant, and a reserve tank buffers supply.
- A large modular turbine with rotor tiers unlocks high-throughput thermal generation. Rotor wear and turbine efficiency reward metallurgy.
- Steam ports and automated shutdown make fuel, power and water shortages visible. Give low-tech generators a smaller footprint and reliable startup.

The current legacy Turbine procedure generates from a dropped radioactive item with output proportional to the stack count yet consumes one item per generating tick. Splitting versus merging the same fuel can alter its effective energy yield. Replace that with a fixed value per item or a proper radioactive heat source. This also removes the need for awkward dropped-item fuel automation. Review the collector and conventional generator cycles for charging fuel once across partial/full buffers and preventing excess generation on interrupted cycles.

Evidence: [TurbineEnergyProcedure](../src/main/java/net/crystalnexus/procedures/TurbineEnergyProcedure.java), [steam collection](../src/main/java/net/crystalnexus/procedures/SteamCollectionProcedure.java). Reference: [GregTech steam machines](https://gregtechceu.github.io/GregTech-Modern/1.21/Gameplay/Steam/Steam-Usage/).

### Generator balance

The gasoline multiblock's unupgraded theoretical range is 6,144–32,768 FE/t, or 24,576–131,072 FE/t with overfuel. Existing reactor output varies by layout, coolant, cells and temperature. The plasma wiki documents a stable 5.12 million FE/t design from 64 mB argon/t, while Zero Point advertises 1.024 million FE/t per side by default with no fuel. These figures make clear why energy-accounting fixes need to precede late-tier generation tuning.

Give each generator a long-term purpose: boilers bootstrap, combustion consumes industrial byproducts, fission yields rare material, plasma delivers very high throughput, stellar/Zero Point provides the cosmic payoff. Test net energy including fuel manufacturing, gas separation, cooling, pumping, throughput caps and waste handling. Make storage and cable capacity meaningful as power output rises.

## 6. Nuclear engineering

### Existing implementation

The modular reactor is one of the mod's best features. It has shaped layout validation, per-column rods, three cell slots per core, moderators, reflectors, coolant channels, heat conductors, automated fuel/waste handling, temperature/output graphs and an optimizer. Seven active fuel variants already offer different behavior. The current base cell registrations give the following intrinsic multipliers before layout, temperature, control insertion, upgrades and other special behavior:

| Fuel cell | Durability | FE multiplier | Heat multiplier | Suggested role |
|---|---:|---:|---:|---|
| Blutonium | 6,000 | 1 | 1.5 | Entry-level reliable fuel |
| Pure Blutonium | 6,000 | 1 | 0.75 | Lower heat / efficient recycle route |
| Overtonium | 6,000 | 3 | 5 | High-output thermal plant fuel |
| Azurine | 9,000 | 3 | 13 | Longer-life, severe cooling demand |
| Chlorophyte | 9,000 | 2.5 | 12 | Specialized irradiation and byproducts |
| Dark Matter | 6,000 | 0.05 × installed dark matter cell count | 13 | High-investment resonance reactor |
| Neutronic Redstone | 6,000 | 1, doubled when isolated in the core slots | 1.5, doubled when isolated | Small high-flux experimental layouts |

Dark matter resonance increases output with every installed dark matter cell. This produces approximately quadratic scaling in an otherwise comparable all-dark-matter layout while heat scales more nearly linearly. Bound or apply diminishing returns based on local coupling, cooling and containment. The reactor's global waste counter currently produces the same Blutonium Waste regardless of cell chemistry, and depleted cells turn into the same spent item. Preserve fuel origin and burnup when cells are discharged.

Evidence: [fuel registrations](../src/main/java/net/crystalnexus/init/CrystalnexusModItems.java), [ReactorCoreBlockEntity](../src/main/java/net/crystalnexus/block/entity/ReactorCoreBlockEntity.java), [reactor layout](../src/main/java/net/crystalnexus/reactor/ReactorLayout.java), [reactor simulation](../src/main/java/net/crystalnexus/reactor/ReactorSimulation.java), [reactor planner](../src/main/java/net/crystalnexus/reactor/ReactorPlanner.java).

### Reactor progression proposal

1. **Small research reactor.** Azurine-era shielded vessel uses modest, game-fictional Blutonium fuel quantities to produce irradiation capacity and research samples. Its conservative heat/output behavior teaches coolant, handling and rods.
2. **Industrial fission reactor.** Evolve the current modular reactor as the Ferrosteel-era plant. Provide two operating modes: direct electrical conversion for compact legacy layouts, and thermal extraction using steam/heat equipment for efficient utility-scale designs.
3. **Breeding and irradiation channels.** A special internal target or irradiation hatch converts flux into advanced material products. Existing `NeutronFluxChamberHatchBlockEntity` produces one mB flux per tick for 2,048 FE, so a 250 mB fissile-material recipe requires at least 512,000 FE in the chamber. Keep the electrically driven route expensive and useful for experiments, while rewarding reactor operation with a cheaper rate or exclusive materials.
4. **Advanced spectrum / resonance reactor.** Exotic cells require precise moderator and reflector placement, tighter thermal margins and stronger materials.
5. **Plasma plant.** The existing component-grid injection, induction and cooling system already rewards layout optimization. Add preheating/startup power, cooling infrastructure and scale limits informed by gas availability. Its existing rupture mechanic provides a useful failure model for reactor development.

Use game-fictional heat units and local reactivity rules. A per-core thermal field, neighbor coupling, moderator/absorber types and localized coolant connections would create distinct reactor layouts. Compute local updates in cached arrays and let the existing planner evaluate the same simulation model. Start with an aggregate thermal model plus local hotspots if performance becomes a concern.

### Fuel economy and radioactive products

Build a loop where operating a reactor advances other technologies:

```
Blutonium ore → purified fuel powder → fuel pellet → cladded cell
     ↓                                                ↓
tailings treatment           moderator + coolant → reactor
                                                      ↓
irradiated target → special alloy       hot spent cell + residue
                                                      ↓
                                           spent-fuel cooling pool
                                                      ↓
                                             shielded reprocessor
                                         ↙          ↓          ↘
                                 recovered fuel   catalysts   long-lived waste
                                      ↓             ↓               ↓
                                fuel fabrication   precision       sealed casks
                                                  chemistry       and storage
```

This creates a reason to operate a reactor even after obtaining abundant solar or plasma power. Define fictional byproducts by fuel type (e.g. stabilized Blutonium, flux-treated silicon, resonant carbon, irradiated Azurine, inert slag). Reprocessing can reduce resource demand, but should consume energy/reagents and produce waste. Low-tier fuel recycling may recover material at a lower yield. Later facilities yield more valuable products. Spent cells should carry fuel kind, burnup, heat and aging via data components, supported by automation and JEI.

Existing pure Blutonium is obtained from three Blutonium Waste plus nitrile using the accelerator. Preserve the accelerator as a unique route to high-grade material, while adding cooling and front-end reprocessing for larger plants.

Evidence: [neutron flux chamber](../src/main/java/net/crystalnexus/block/entity/NeutronFluxChamberHatchBlockEntity.java), [pure Blutonium](../src/main/resources/data/crystalnexus/recipe/pure_blutonium_recipe.json), [fissile Azurine reaction](../src/main/resources/data/crystalnexus/recipe/fluid_chemical_reaction_fissile_azurine.json). References: [HBM modular reactor](https://nucleartech.wiki/wiki/RBMK), [HBM spent-fuel recycling](https://nucleartech.wiki/wiki/Guide%3A_Recycling_Depleted_Fuel).

### Radiation, contamination and recovery

The Geiger Counter is already an effective starting point. The current container scan detects only Blutonium Waste when at least 64 items occur in a handler. Container radiation uses a radius and effect amplifier, and Geiger detection separately queries blocks, containers and distance. Its scan bounds cover up to 97 × 49 × 97 = 461,041 block positions per held-counter tick before distance filtering, and the periodic container scan covers 49 × 17 × 49 = 40,817 positions per player. Rich industrial radiation mechanics need a cheaper approach.

- Unify item, entity, machine, block and contaminated-chunk radiation into one server-owned index. Register source changes by chunk, use sparse queries and avoid loading chunks during scans.
- Give each fuel, waste and radioactive material a data-defined emission strength. Smaller quantities emit proportionally. Include all new cell variants consistently. The existing radioactive and reactor-fuel tags omit several current cell/advanced fuel variants.
- Store a persistent player dose, environmental contamination and decay state, with clear units and thresholds for gameplay. Make the Geiger Counter show local rate, and a dosimeter display accumulated exposure. Provide visual and audible warnings.
- Add concrete, reinforced ceramic, dense metal/Crystal Nexus composite shielding and sealed waste casks. Compute meaningful attenuation using coarse source-to-target checks for strong sources or room/chunk shielding metrics.
- Add hazmat equipment, powered protective suits, filter durability, remote handling, shielded transport, decontamination and a waste repository. Let the current drone system collect or transport dangerous materials and build facilities in hazardous areas.
- Add localized, configurable reactor accidents: contaminated coolant, damaged channel or casing, persistent radioactive debris and repair/recovery tasks. Reuse the existing Blu TNT contamination precedent for world effects. Tie the scale of an accident to stored reactor heat and inventory so a small research reactor and a massive reactor have appropriately different consequences.

The desired experience is constructing reliable equipment, managing a controlled worksite, diagnosing faults and restoring the plant. Difficulty options should govern destructive consequences, and the same safety systems should matter in every profile.

Evidence: [RadiationEvents](../src/main/java/net/crystalnexus/radiation/RadiationEvents.java), [RadiationScan](../src/main/java/net/crystalnexus/radiation/RadiationScan.java), [RadiationLogic](../src/main/java/net/crystalnexus/radiation/RadiationLogic.java), [radiation manager](../src/main/java/net/crystalnexus/radiation/RadiationManager.java), [radioactive tag](../src/main/resources/data/crystalnexus/tags/item/radioactive.json), [reactor fuel tag](../src/main/resources/data/crystalnexus/tags/item/reactor_fuel.json). Reference: [HBM radiation](https://nucleartech.wiki/wiki/Radiation).

## 7. Multiblocks, logistics and advanced factory control

**Multiblocks:** reuse the template validator, shared port interface, blueprint plans and structure previews. Prioritize large Steam Boiler, Distillation Tower, Industrial Turbine, Cooling Tower, Ore Washer/Centrifuge and Fuel Reprocessor. Formed-state validation should explain the missing block, hatch, tier or structure dimensions, and show actual available power and fluid throughput. Give parallel capacity and batch sizes a structural cost.

**Fluid logistics:** existing copper and advanced pipes already have different nominal transfer limits (1,250 and 5,000 mB respectively) and travel timing. Extend them with pressure ratings, corrosion compatibility, pumps, check valves, filter routing, flow meters, overflow/return ports and optional rupture. Ordinary water transport should remain approachable at Iron.

**Item logistics:** make early belts and routers important. Allow filters, splitters and sensors to create automatic output sorting. Let Depot and graph-controlled Assembly Lines become the higher-tier factory control layer. Add a universal recipe lock, bin-full/empty signal, circuit-style recipe selector, import/export quotas, and hysteresis for maintaining stock. Show predicted item and fluid demand per minute, current bottleneck and missing ingredients. Support direct external automation through the current capability APIs.

**LUNA drones:** surveying deposits, delivering spare parts, emergency coolant delivery, waste removal, and building remote mining/chemical outposts are distinctive industrial applications. Extend existing drone software and Depot programs with industrial work jobs that have inventory and power costs. Remote control should expose alerts and let the player shut down connected facilities. Make dangerous jobs require appropriate drone equipment.

Evidence: [StructureNbtValidator](../src/main/java/net/crystalnexus/multiblock/StructureNbtValidator.java), [port target](../src/main/java/net/crystalnexus/multiblock/MultiblockPortTarget.java), [pipe transport](../src/main/java/net/crystalnexus/block/entity/PipeStraightBlockEntity.java), [assembly structure](../src/main/java/net/crystalnexus/assembly/AssemblyLineStructure.java), [logistics wiki](../wiki/logistics-and-storage.md).

## 8. The exotic and cosmic endgame

Crystal Nexus's own strongest identity comes from inversion, particle acceleration, singularities, gravity manipulation, plasma, stellar engineering, comets, Zero Point and celestial equipment. Make these the culmination of earlier industrial branches.

- **Particle accelerator**: add differentiated operating modes for material transformation, precision research and production of specialized irradiation products. Give magnet tiers, target consumption, cooling and FE rates consequences. The existing loop geometry and diminishing-returns magnets are good foundations.
- **Matter matrix and transmutation**: audit material value tags, conversion cycles and external recipe inclusion. Current EE-Matter creation and extraction constants are 10.24 million FE and 4.096 million FE, respectively, a 40% energy round trip before other costs. Ensure item-to-matter value, renewable minerals and recycling routes cannot undermine every previous material gate.
- **Singularities and comets**: keep the mass-production target. The compressor's raw-material/gem restrictions already encourage mining infrastructure. The current 10,240-item compression should be balanced against upgraded nodes, quarry throughput and manufacturing/storage scale.
- **Zero Point**: retain its spectacular, high-cost payoff. Introduce a rare fabricated stabilization component, engineering research or a commissioning challenge requiring a working stellar/plasma/nuclear industrial base. Consider an optional ongoing maintenance or containment requirement for a hard industrial mode.
- **Advanced gear and weapons**: use powered tools, laser weapons, fictional black-hole weapons and existing celestial systems as factories' final manufactured products. Give high-tier consumables, repair modules, cooling, energy and material manufacturing a role. Add radiation-resistant exploration and recovery equipment first. These are fictional gameplay systems.
- **Biomatic and Hemolyzer systems**: connect biomass to useful resin, biofuel, fertilizer and chemical reagents. Gate replication by energy and material input so it can supplement industrial networks while keeping progression resources valuable.

Evidence: [EE-Matter economy](../src/main/java/net/crystalnexus/util/EeMatterEconomy.java), [Zero Point recipe](../src/main/resources/data/crystalnexus/recipe/matter_transmutation_zero_point.json), [late-game wiki](../wiki/multiblocks-and-late-game.md).

## 9. Visual design, audio and onboarding

Representative source textures show coherent grey machinery, colored material frames, active/inactive fronts, symbolic processor faces, a retro green reactor computer and varied structural casings. The tier colors establish a useful visual language. Crushers, refineries, presses and lathes have similar front-panel silhouettes, and higher variants vary mainly in accent color.

Prioritize a visual industrial pass that preserves the existing pixel-art language.

| Area | Direction |
|---|---|
| Crushers/presses/lathes | Distinct mechanical openings, rollers, tooling and visible movement |
| Chemical equipment | Pipe manifolds, valves, vessel seams, gauges and small level indicators |
| Nuclear | Reinforced casing, original hazard markings, glowing core elements, shutter/control mechanisms |
| Multiblocks | External tanks, structural braces, ducts, cooling towers and clearly identified access hatches |
| Power network | Color-coded ratings, breaker state, directional connections and live load indicators |
| Operator GUI | Telemetry with units, rate graphs, clear status, actual versus rated values and alarm history |
| Sound | Original mechanical hums, compressor pulses, turbine spool, warning horn and radiation clicks responsive to machine state |

The machine family should be identifiable by silhouette or symbol even without tier color. Use the existing 16-pixel art direction and tier palettes, with material-specific wear and casing details, then introduce expanded models for high-impact multiblocks. Add contextual audio and effects only when useful to the operator.

### Player guidance

The existing wiki has substantial content, but some entries are materially outdated. It describes an early Energy Generator, older fuel cell recipes, earlier processing yields, old tier nomenclature, and differing Permafrost behavior. Current code specifies a 75% coolant offset, while one wiki section states that it removes coolant demand. It lists 12 nuggets per separated dust, while the generated default is 11. Update these values and automatically derive numerical tooltips from the same balance data as runtime.

The resource tree has 53 advancement JSONs, including 38 recipe advancement files. Expand the actual progression tree around commissioning equipment and completing production milestones (first manual plates, first powered press, first purified alloy, first automated motor, continuous oil refining, coolant circulation, first controlled reactor run, safe spent fuel, first irradiation, stabilized plasma, first singularity). Use the Crystal Guide and JEI to connect every milestone to exact recipe paths and show tiers, process duration, energy, outputs, byproducts and operating requirements.

Evidence: [wiki getting started](../wiki/getting-started.md), [wiki processing](../wiki/processing-machines.md), [wiki energy](../wiki/energy-and-power.md), [wiki multiblocks](../wiki/multiblocks-and-late-game.md), [machine tooltip handler](../src/main/java/net/crystalnexus/events/TooltipInfoHandler.java).

## 10. Delivery roadmap

| Phase | Work package | Completion criteria |
|---|---|---|
| 0 — Correctness | Manual bootstrap, starter energy, exact energy debits, aggregate cable limits, tier mapping, fuel/waste tags | First Crystal factory reachable in standalone survival, with measured FE matching declared FE |
| 1 — Industry | Material profiles, ore washer/secondary products, metal forming, tiers for coils/components, precision electronics and processing lines | Players have a meaningful choice between low-cost startup and efficient automation |
| 2 — Process plants | Oil fractionation, sulfur/acid recovery, fluid multi-outputs, boiler, thermal loop and turbine | Oil refinery and a closed-cycle thermal plant can run with automated byproduct handling |
| 3 — Nuclear lifecycle | Stored dose, shielding and waste drums, fuel-origin data, latched safety, heat exchanger, irradiation and cooling/reprocessing | Distinct reactor fuels produce distinct valuable products, shutdown and recovery work, and waste handling is required |
| 4 — Heavy industry | Industrial centrifuge, higher-tier ports, research/advanced assembly, maintenance, plant-wide monitoring and drones | Factories can scale to Ferrosteel/Obsidrax with clear bottlenecks and power planning |
| 5 — Cosmic integration | Accelerator/plasma budget, exotic materials, stellar commissioning, high-tier automation and Zero Point | Endgame benefits from established material, chemical and nuclear infrastructure |
| Across phases | Asset pass, recipe/guide consistency, localization and performance | Every new process is discoverable in JEI, inspectable in-world and covered by relevant verification |

### Highest-value new content to build in this order

1. Basic manual hammer and solid-fuel generator / starter boiler.
2. Ore washing and expanded separator byproducts.
3. Tiered electrical distribution and rated transformers.
4. Multi-output refinery/distillation tower plus chemical recovery.
5. Heat exchangers, condenser and modular turbine.
6. Shielded waste barrel, concrete shielding and dosimeter.
7. Reactor safety controller, sensors and latched emergency shutdown.
8. Small irradiation/research reactor and modular reactor target hatch.
9. Spent fuel cooling and reprocessing plant.
10. Industrial electronics and multiblock assembly.

Avoid parallel content sets for basic motors, chemical processing, cables or logistics. The existing implementations should be extended first.

### Engineering and compatibility verification

- Maintain registry IDs and existing saved machine blocks while cleaning up display names. Introduce additional recipe fields with backward-compatible defaults.
- Use recipe-graph reachability with the required machine and fuel dependencies, and check for circular bootstrap, unsupported tier routes, material conversion cycles and external tag compatibility.
- Verify full recipe energy across each physical tier, bare machines, upgrades and parallel batches. Measure generation and consumption per tick and test multiple sources on one network.
- Validate refinery multi-output handling, fluid components (including material-tagged slurry), output-full stalls, missing fluid, pipe transfers and storage across save/load.
- Test reactor insertion, fuel consumption, output-full handling, coolant starvation, safe trip, residual heat, reset, structure invalidation, mixing fuel types and waste evacuation. Verify optimizer/runtime agreement.
- Profile multi-player radiation monitoring, dense cable networks, large reactor cores and long processing lines in loaded chunks using representative factories.
- Check JEI, recipes, guide and advancements for consistent units, displayed costs and tier unlocks. Test standalone and with common tagged materials from external mods.
- Introduce configurable balance and accident changes with sensible defaults. Existing worlds retain stored energy, parts, fuels and valid structures where feasible. Document progression recipe changes for upgrades.

## Design reference reading

- [GregTech Modern — electric machines and overclocking](https://gregtechceu.github.io/GregTech-Modern/1.21/Gameplay/Electricity/Machines/)
- [GregTech Modern — steam era](https://gregtechceu.github.io/GregTech-Modern/1.21/Gameplay/Steam/Steam-Usage/)
- [GregTech Modern — material system and forms](https://gregtechceu.github.io/GregTech-Modern/1.21/Modpacks/Materials-and-Elements/)
- [HBM Nuclear Tech — petroleum processing](https://nucleartech.wiki/wiki/Guide%3A_Petroleum_Processing)
- [HBM Nuclear Tech — reactor design](https://nucleartech.wiki/wiki/Guide%3A_Designing_an_RBMK_Reactor)
- [HBM Nuclear Tech — spent fuel](https://nucleartech.wiki/wiki/Guide%3A_Recycling_Depleted_Fuel)
- [HBM Nuclear Tech — radiation](https://nucleartech.wiki/wiki/Radiation)

The proposed mechanics are original Crystal Nexus gameplay designs reflecting these broader industrial and nuclear technology concepts.
