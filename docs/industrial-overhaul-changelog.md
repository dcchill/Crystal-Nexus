# Crystal Nexus Industrial & Nuclear Overhaul

The industrial overhaul introduces a deeper technology progression inspired by GregTech and HBM's Nuclear Tech Mod. Factories now involve resource surveying, material processing, chemical production, tiered power and fluid infrastructure, automated manufacturing, equipment maintenance and nuclear waste management.

## Early game and industrial power

- Added an Iron Hammer for manual component fabrication and a coal-fired steam bootstrap, allowing players to manufacture their first Crystalized Alloy using survival resources.
- Added a multiblock Distillation Tower, fuel-fired Industrial Boiler, Heat Exchanger and modular Industrial Steam Turbine. Oil refining produces useful petroleum fractions, and turbine condensate can be recycled into the steam system.
- Added Crystal, Ferrosteel and Obsidrax Transformers with buffered step-up and step-down operation, shared cable transfer budgets and upgradeable multiblock power ports.

## Mining, metallurgy and chemistry

- Added the Crystal Ore Washer, native metal dusts, recoverable ore tailings, acid leaching and Industrial Centrifuge. Recover secondary materials, water, acid and useful residues from processing waste.
- Added five finite regional deposits for iron and sulfur, copper and gold, Azurine and clay, Blutonium and radioactive gangue, and crude oil. Deposits have regional grades, depths and reserves that can be surveyed using the Ore Scanner.
- Added Azurine and Ferrosteel Extraction Heads with higher yields, faster extraction and limited durability. Wet drilling reduces processing time by 25% and energy cost by 20%, with drilling mud recovery and radioactive returns from Blutonium extraction.
- Expanded chemical manufacturing with heavy oil and petroleum gas derivatives, drilling mud, sulfur dioxide, oxygen-assisted sulfuric acid, Azurine concentrates, precision carbon charges, bulk Ferrosteel alloying, drill-head recycling and ceramics made from cuttings.
- Added Hydraulic Calibration, Geotechnical Research, Metallurgical Research and Nuclear Safety reports earned through actual equipment operation. These materials unlock higher-tier infrastructure.

## Factory automation and manufacturing

- Expanded assembly lines with material-efficient bulk pressing, tiered circuit substrates, precision electronics, dedicated component manufacturing and multi-output recipes.
- Advanced machinery accumulates wear from completed work. Petroleum-derived maintenance kits restore equipment, and LUNA drones can inspect and service linked machines.
- Added Azurine and Ferrosteel Industrial Fluid Pumps, pressure and corrosion ratings, measured throughput, redstone controls and high-capacity Ferrosteel pipes rated for up to 10,000 mB/t. Fluid in transit is preserved during rerouting and recovery.
- Expanded factory routing with independent fluid imports and exports, bottleneck reporting and automatic Depot stock replenishment.
- Added the Factory Monitor for up to 16 linked machines, with live fault reports, a comparator and redstone alarm. Depot CLI commands `plan` and `factory` allow players to preview production requirements and inspect connected machines.

## Nuclear engineering and radiation

- Expanded reactor operation with latched SCRAM, residual heat, localized core damage, coolant recovery and neutron flux production. Waste output backpressure halts fission while cooling continues, preserving excess waste.
- Added fuel-specific spent-cell cooling and recycling, radioactive slurry processing, waste vitrification, Shielded Waste Drums and Shielded Fluid Casks.
- Radiation now accounts for radioactive materials in deposits, fluid networks, storage and portable inventories. Radiation Monitors provide configurable alarms, and Neutron Shield blocks provide enhanced protection.
- Added the Reactor Safety Controller with selectable trip temperatures, emergency shutdown, an independent 32,000 mB coolant reserve, automatic coolant delivery and a controlled manual reset. Successfully commissioned systems produce Nuclear Safety Reports.

## Endgame and progression

- Expanded Particle Accelerator and Plasma Generator mechanics with beam modes, magnet and ring requirements, separate coolant and reagent tanks, precise energy costs, heat recovery and output backpressure.
- Connected nuclear engineering to late-game production through argon-fed Dark Matter synthesis and neutron-flux-assisted Neutronic Redstone manufacturing.
- Expanded powered matter transmutation with recipe-specific costs, staged energy consumption and seed-based manufacturing. The Gravitational Array has staged energy and Temporal Essence requirements for stellar fabrication. Zero Point commissioning introduces the Stellar Stabilizer.
- Added progression advancements, JEI recipe coverage, multiblock plans, machine inspection information, balance adjustments and fixes to recipe yields, assembly validation and automation.

## Development status

All 15 implementation milestones are complete. The final focused GameTest suite passed all 176 tests. The broader suite passed 289 of 309 tests, resolving seven historical failures without introducing new failures. All 2,957 resource JSON files validated. Extended manual survival playtesting and the 20 existing broad-suite failures remain outstanding.

For detailed implementation notes, see the [industrial and nuclear design audit](mod-audit.md). Player operating instructions are available in the [wiki](../wiki/README.md).
