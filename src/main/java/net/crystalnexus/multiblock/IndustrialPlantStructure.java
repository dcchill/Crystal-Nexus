package net.crystalnexus.multiblock;

import net.crystalnexus.block.entity.MachineEnergyInputBlockEntity;
import net.crystalnexus.block.entity.MachineEnergyOutputBlockEntity;
import net.crystalnexus.block.entity.MachineFluidInputBlockEntity;
import net.crystalnexus.block.entity.MultiblockFluidOutputBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.processing.IndustrialPlantKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Validates the plant's casing and identifies physically separate fraction/condensate hatches. */
public final class IndustrialPlantStructure {
    public static final int DISTILLATION_TRAYS = 3;
    public static final int MAX_ROTORS = 8;

    private IndustrialPlantStructure() {}

    public record Layout(boolean formed, String status, int sections, Set<BlockPos> fluidInputs,
                         Map<BlockPos, Integer> fluidOutputs, Set<BlockPos> energyInputs, Set<BlockPos> energyOutputs) {
        public static Layout invalid(String status) {
            return new Layout(false, status, 0, Set.of(), Map.of(), Set.of(), Set.of());
        }
        public static Layout singleBlock() {
            return new Layout(true, "Ready", 1, Set.of(), Map.of(), Set.of(), Set.of());
        }
        public boolean accepts(BlockPos pos) {
            return formed && (fluidInputs.contains(pos) || fluidOutputs.containsKey(pos)
                || energyInputs.contains(pos) || energyOutputs.contains(pos));
        }
    }

    public static Layout validate(ServerLevel level, BlockPos controller, Direction facing, IndustrialPlantKind kind) {
        if (!kind.multiblock()) return Layout.singleBlock();
        return kind == IndustrialPlantKind.DISTILLATION
            ? tower(level, controller, facing) : turbine(level, controller, facing);
    }

    private static Layout tower(ServerLevel level, BlockPos controller, Direction facing) {
        BlockPos center = controller.relative(facing.getOpposite());
        Ports ports = new Ports(level, controller);
        for (int y = 0; y <= DISTILLATION_TRAYS + 1; y++) {
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                BlockPos pos = center.offset(x, y, z);
                if (pos.equals(controller)) continue;
                if (!level.hasChunkAt(pos)) return Layout.invalid("Structure chunk unloaded");
                BlockState state = level.getBlockState(pos);
                if (x == 0 && z == 0 && y >= 1 && y <= DISTILLATION_TRAYS) {
                    if (!state.is(CrystalnexusModBlocks.DISTILLATION_TRAY.get()))
                        return Layout.invalid("Missing distillation tray at " + pos.toShortString());
                } else if (x == 0 && z == 0 || y == DISTILLATION_TRAYS + 1) {
                    if (!casing(state)) return missingCasing(pos);
                } else if (y == 0 && state.is(CrystalnexusModBlocks.MACHINE_FLUID_INPUT.get())) {
                    if (!ports.fluidInput(pos)) return unavailablePort(pos);
                } else if (y == 0 && state.is(CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get())) {
                    if (!ports.energyInput(pos)) return unavailablePort(pos);
                } else if (y >= 1 && state.is(CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get())) {
                    if (!ports.fluidOutput(pos, y - 1)) return unavailablePort(pos);
                } else if (!casing(state)) return missingCasing(pos);
            }
        }
        if (ports.inputs.isEmpty() || ports.energyInputs.isEmpty())
            return Layout.invalid("Base requires fluid and energy inputs");
        for (int tray = 0; tray < DISTILLATION_TRAYS; tray++) {
            if (!ports.outputs.containsValue(tray)) return Layout.invalid("Tray " + (tray + 1) + " requires a fluid output");
        }
        return ports.layout(DISTILLATION_TRAYS);
    }

    private static Layout turbine(ServerLevel level, BlockPos controller, Direction facing) {
        Direction rear = facing.getOpposite();
        int rotors = 0;
        for (int offset = 1; offset <= MAX_ROTORS + 1; offset++) {
            BlockPos pos = controller.relative(rear, offset);
            if (!level.hasChunkAt(pos)) return Layout.invalid("Structure chunk unloaded");
            if (!level.getBlockState(pos).is(CrystalnexusModBlocks.INDUSTRIAL_TURBINE_ROTOR.get())) break;
            rotors++;
        }
        if (rotors < 1 || rotors > MAX_ROTORS)
            return Layout.invalid("Requires 1–" + MAX_ROTORS + " turbine rotors behind controller");
        Ports ports = new Ports(level, controller);
        Direction cross = rear.getClockWise();
        for (int depth = 0; depth <= rotors + 1; depth++) {
            BlockPos center = controller.relative(rear, depth);
            for (int y = -1; y <= 1; y++) for (int side = -1; side <= 1; side++) {
                BlockPos pos = center.relative(cross, side).above(y);
                if (pos.equals(controller)) continue;
                if (!level.hasChunkAt(pos)) return Layout.invalid("Structure chunk unloaded");
                BlockState state = level.getBlockState(pos);
                if (y == 0 && side == 0) {
                    if (depth <= rotors) {
                        if (!state.is(CrystalnexusModBlocks.INDUSTRIAL_TURBINE_ROTOR.get()))
                            return Layout.invalid("Missing turbine rotor at " + pos.toShortString());
                    } else if (!casing(state)) return missingCasing(pos);
                } else if (state.is(CrystalnexusModBlocks.MACHINE_FLUID_INPUT.get())) {
                    if (!ports.fluidInput(pos)) return unavailablePort(pos);
                } else if (state.is(CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get())) {
                    if (!ports.fluidOutput(pos, 0)) return unavailablePort(pos);
                } else if (state.is(CrystalnexusModBlocks.MACHINE_ENERGY_OUTPUT.get())) {
                    if (!ports.energyOutput(pos)) return unavailablePort(pos);
                } else if (!casing(state)) return missingCasing(pos);
            }
        }
        if (ports.inputs.isEmpty() || ports.outputs.isEmpty() || ports.energyOutputs.isEmpty())
            return Layout.invalid("Requires steam input, condensate output and energy output");
        return ports.layout(rotors);
    }

    private static boolean casing(BlockState state) {
        return state.is(CrystalnexusModBlocks.INSULATED_TITANIUM_CASING.get());
    }

    private static Layout missingCasing(BlockPos pos) {
        return Layout.invalid("Expected Insulated Azurine Casing at " + pos.toShortString());
    }

    private static Layout unavailablePort(BlockPos pos) {
        return Layout.invalid("Port unavailable at " + pos.toShortString());
    }

    private static final class Ports {
        private final ServerLevel level;
        private final BlockPos controller;
        private final Set<BlockPos> inputs = new HashSet<>();
        private final Map<BlockPos, Integer> outputs = new HashMap<>();
        private final Set<BlockPos> energyInputs = new HashSet<>();
        private final Set<BlockPos> energyOutputs = new HashSet<>();

        private Ports(ServerLevel level, BlockPos controller) {
            this.level = level;
            this.controller = controller;
        }

        private boolean available(BlockPos owner, BlockPos port) {
            if (owner == null || owner.equals(controller)) return true;
            return level.hasChunkAt(owner)
                && (!(level.getBlockEntity(owner) instanceof MultiblockPortTarget target)
                    || !target.acceptsMultiblockPort(port));
        }

        private boolean fluidInput(BlockPos pos) {
            return level.getBlockEntity(pos) instanceof MachineFluidInputBlockEntity input
                && available(input.controllerPos(), pos) && inputs.add(pos.immutable());
        }

        private boolean fluidOutput(BlockPos pos, int tank) {
            if (!(level.getBlockEntity(pos) instanceof MultiblockFluidOutputBlockEntity output)
                || !available(output.controllerPos(), pos)) return false;
            outputs.put(pos.immutable(), tank);
            return true;
        }

        private boolean energyInput(BlockPos pos) {
            return level.getBlockEntity(pos) instanceof MachineEnergyInputBlockEntity input
                && available(input.controllerPos(), pos) && energyInputs.add(pos.immutable());
        }

        private boolean energyOutput(BlockPos pos) {
            return level.getBlockEntity(pos) instanceof MachineEnergyOutputBlockEntity output
                && available(output.controllerPos(), pos) && energyOutputs.add(pos.immutable());
        }

        private Layout layout(int sections) {
            return new Layout(true, "Ready", sections, Set.copyOf(inputs), Map.copyOf(outputs),
                Set.copyOf(energyInputs), Set.copyOf(energyOutputs));
        }
    }
}
