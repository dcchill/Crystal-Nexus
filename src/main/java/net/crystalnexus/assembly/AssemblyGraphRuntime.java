package net.crystalnexus.assembly;

import net.crystalnexus.block.entity.AssemblyLineControllerBlockEntity;
import net.crystalnexus.block.entity.IndustrialPlantBlockEntity;
import net.crystalnexus.block.entity.MultiblockFluidOutputBlockEntity;
import net.crystalnexus.util.MachineItemStorage;
import net.crystalnexus.recipe.IndustrialProcessRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

public final class AssemblyGraphRuntime {
    private AssemblyGraphRuntime() {}

    public static void tick(AssemblyLineControllerBlockEntity controller) {
        if (!controller.graphEnabled()) return;
        int workers = 0, blocked = 0;
        String bottleneck = "";
        for (AssemblyGraph.Node node : controller.graph().nodes) {
            if (node.machine == 0 || isPort(node)) continue;
            workers++;
            var worker = controller.machineAt(BlockPos.of(node.machine));
            if (worker == null) node.status = "Machine missing";
            else {
                routeInputs(controller, node, worker);
                routeFluidInputs(controller, node, worker);
                routeFluidOutputs(controller, node);
                routeOutputs(controller, node);
                node.status = machineStatus(controller, node, worker);
            }
            if (isBlocked(node.status)) {
                blocked++;
                if (bottleneck.isEmpty()) bottleneck = node.status;
            }
        }
        routeSinks(controller);
        routeFluidSinks(controller);
        for (AssemblyGraph.Node node : controller.graph().nodes) {
            if (isPort(node) && isBlocked(node.status)) {
                blocked++;
                if (bottleneck.isEmpty()) bottleneck = node.status;
            }
        }
        controller.updateGraphStatus("Graph: " + workers + " machines, " + blocked + " blocked"
            + (bottleneck.isEmpty() ? "" : " | " + bottleneck));
    }

    private static boolean isPort(AssemblyGraph.Node node) {
        return node.block.endsWith(":multiblock_item_input") || node.block.endsWith(":multiblock_item_output")
            || node.block.endsWith(":machine_fluid_input") || node.block.endsWith(":multiblock_fluid_output");
    }

    private static boolean isBlocked(String status) {
        String text = status.toLowerCase(java.util.Locale.ROOT);
        return text.contains("missing") || text.contains("waiting") || text.contains("full")
            || text.contains("insufficient") || text.contains("incomplete") || text.contains("unloaded") || text.contains("maintenance");
    }

    public static String machineStatus(AssemblyLineControllerBlockEntity controller, AssemblyGraph.Node node, AssemblyLineMachine worker) {
        if (net.crystalnexus.util.MachineMaintenance.due(worker.entity())) return "Maintenance required";
        if (worker.entity() instanceof IndustrialPlantBlockEntity plant) return plant.status();

        ResourceLocation recipeId = node.recipe.isEmpty() ? null : ResourceLocation.tryParse(node.recipe);
        var holder = recipeId == null ? null : controller.getLevel().getRecipeManager().byKey(recipeId).orElse(null);
        if (holder != null && worker.supports(holder)) {
            var ingredients = holder.value().getIngredients();
            int[] inputs = worker.inputs();
            for (int i = 0; i < Math.min(inputs.length, ingredients.size()); i++) {
                if (!ingredients.get(i).test(worker.inventory().getItem(inputs[i]))) return "Waiting for input " + (i + 1);
            }
            ItemStack result = holder.value().getResultItem(controller.getLevel().registryAccess());
            if (!result.isEmpty() && !MachineItemStorage.fits(worker.inventory(), worker.outputSlot(), result)) return "Item output full";
            if (worker.energy() != null && worker.energy().getEnergyStored() < worker.startingEnergy(holder)) return "Insufficient FE";
        } else if (worker.energy() != null && worker.energy().getEnergyStored() == 0) return "Waiting for FE";

        var output = worker.itemHandlerForExtract();
        if (output != null) for (int i = 0; i < node.outputSockets; i++) {
            if (fluidSocket(node.outputFluids, i)) continue;
            int slot = controller.outputSlot(worker, node, i);
            if (slot >= 0 && slot < output.getSlots()) {
                ItemStack stack = output.getStackInSlot(slot);
                if (!stack.isEmpty() && stack.getCount() >= output.getSlotLimit(slot)) return "Item output full";
            }
        }
        if (worker.progress() > 0) return "Processing";
        return node.recipe.isEmpty() ? "Ready" : "Awaiting cycle";
    }

    private static boolean fluidSocket(String[] sockets, int index) {
        return sockets != null && index >= 0 && index < sockets.length
            && sockets[index] != null && !sockets[index].isEmpty();
    }

    private static void routeFluidSinks(AssemblyLineControllerBlockEntity controller) {
        for (AssemblyGraph.Node sink : controller.graph().nodes) {
            if (!sink.block.endsWith(":multiblock_fluid_output")) continue;
            var be = controller.getLevel().getBlockEntity(BlockPos.of(sink.machine));
            if (!(be instanceof MultiblockFluidOutputBlockEntity port) || !port.isBoundTo(controller.getBlockPos())) continue;
            boolean blocked = false;
            for (AssemblyGraph.Edge edge : controller.graph().edges) {
                if (edge.to() != sink.id || edge.input() < 0 || edge.input() >= sink.inputSockets) continue;
                FluidStack offered = controller.takeGraphFluid(edge.from(), edge.output(), 1000, SIMULATE);
                if (offered.isEmpty()) continue;
                if (!controller.exportGraphFluid(offered, true)) {
                    blocked = true;
                    continue;
                }
                FluidStack moved = controller.takeGraphFluid(edge.from(), edge.output(), offered.getAmount(), EXECUTE);
                if (!moved.isEmpty() && !controller.exportGraphFluid(moved)) controller.returnGraphFluid(edge.from(), edge.output(), moved);
            }
            sink.status = blocked ? "Fluid output full" : "Receives graph fluids";
        }
    }

    private static void routeSinks(AssemblyLineControllerBlockEntity controller) {
        for (AssemblyGraph.Node sink : controller.graph().nodes) {
            if (!sink.block.endsWith(":multiblock_item_output")) continue;
            boolean blocked = false;
            for (AssemblyGraph.Edge edge : controller.graph().edges) {
                if (edge.to() != sink.id || edge.input() < 0 || edge.input() >= sink.inputSockets) continue;
                ItemStack offered = controller.takeGraphItem(edge.from(), edge.output(), 64, true);
                if (offered.isEmpty()) continue;
                if (!controller.insertGraphSink(sink.id, edge.input(), offered, true)) {
                    offered = offered.copyWithCount(1);
                    if (!controller.insertGraphSink(sink.id, edge.input(), offered, true)) {
                        blocked = true;
                        continue;
                    }
                }
                ItemStack moved = controller.takeGraphItem(edge.from(), edge.output(), offered.getCount());
                if (!moved.isEmpty() && !controller.insertGraphSink(sink.id, edge.input(), moved))
                    controller.returnGraphItem(edge.from(), edge.output(), moved);
            }
            sink.status = blocked ? "Item output full" : "Receives graph outputs";
        }
    }

    private static void routeFluidInputs(AssemblyLineControllerBlockEntity controller, AssemblyGraph.Node node, AssemblyLineMachine worker) {
        var handler = worker.fluidHandler();
        if (handler == null) return;
        ResourceLocation recipeId = ResourceLocation.tryParse(node.recipe);
        var selected = recipeId == null ? null : controller.getLevel().getRecipeManager().byKey(recipeId).orElse(null);
        IndustrialProcessRecipe industrial = selected != null && selected.value() instanceof IndustrialProcessRecipe process ? process : null;
        for (AssemblyGraph.Edge edge : controller.graph().edges) {
            if (edge.to() != node.id || edge.input() < 0 || edge.input() >= node.inputSockets) continue;
            if (edge.input() < node.inputItems.length && node.inputItems[edge.input()] != null
                && !node.inputItems[edge.input()].isEmpty() && !fluidSocket(node.inputFluids, edge.input())) continue;
            FluidStack offered = controller.takeGraphFluid(edge.from(), edge.output(), 1000, SIMULATE);
            if (offered.isEmpty()) continue;
            if (industrial != null && (edge.input() >= industrial.inputs().size()
                    || !industrial.inputs().get(edge.input()).matches(offered))) continue;
            if (fluidSocket(node.inputFluids, edge.input())
                    && !BuiltInRegistries.FLUID.getKey(offered.getFluid()).toString().equals(node.inputFluids[edge.input()])) continue;
            int accepted = handler.fill(offered, SIMULATE);
            if (accepted <= 0) continue;
            FluidStack moved = controller.takeGraphFluid(edge.from(), edge.output(), accepted, EXECUTE);
            if (moved.isEmpty()) continue;
            int filled = handler.fill(moved, EXECUTE);
            if (filled < moved.getAmount()) controller.returnGraphFluid(edge.from(), edge.output(), moved.copyWithAmount(moved.getAmount() - filled));
        }
    }

    private static void routeFluidOutputs(AssemblyLineControllerBlockEntity controller, AssemblyGraph.Node node) {
        for (int socket = 0; socket < node.outputSockets; socket++) {
            if (!fluidSocket(node.outputFluids, socket)) continue;
            final int output = socket;
            boolean connected = controller.graph().edges.stream().anyMatch(e -> e.from() == node.id && e.output() == output);
            boolean export = node.outputExport != null && socket < node.outputExport.length && node.outputExport[socket];
            if (connected || !export) continue;
            FluidStack offered = controller.takeGraphFluid(node.id, socket, 1000, SIMULATE);
            if (offered.isEmpty() || !controller.exportGraphFluid(offered, true)) continue;
            FluidStack moved = controller.takeGraphFluid(node.id, socket, offered.getAmount(), EXECUTE);
            if (!moved.isEmpty() && !controller.exportGraphFluid(moved)) controller.returnGraphFluid(node.id, socket, moved);
        }
    }

    private static void routeInputs(AssemblyLineControllerBlockEntity controller, AssemblyGraph.Node node, AssemblyLineMachine worker) {
        var target = worker.itemHandlerForInsert();
        if (target == null) return;
        for (int socket = 0; socket < node.inputSockets; socket++) {
            if (fluidSocket(node.inputFluids, socket)) continue;
            int slot = socket < node.inputSlots.length ? node.inputSlots[socket] : socket;
            if (worker.kind() == AssemblyLineMachine.Kind.GENERIC && socket < target.getSlots()) slot = socket;
            if (slot < 0 || slot >= target.getSlots()) continue;
            for (AssemblyGraph.Edge edge : controller.graph().edges) {
                if (edge.to() != node.id || edge.input() != socket) continue;
                ItemStack offered = controller.takeGraphItem(edge.from(), edge.output(), 1, true);
                if (offered.isEmpty()) continue;
                ItemStack simulated = worker.kind() == AssemblyLineMachine.Kind.GENERIC
                    ? worker.insertItem(slot, offered, true) : target.insertItem(slot, offered, true);
                int accepted = offered.getCount() - simulated.getCount();
                if (accepted <= 0) continue;
                ItemStack moved = controller.takeGraphItem(edge.from(), edge.output(), accepted);
                if (moved.isEmpty()) continue;
                ItemStack leftover = worker.kind() == AssemblyLineMachine.Kind.GENERIC
                    ? worker.insertItem(slot, moved, false) : target.insertItem(slot, moved, false);
                if (!leftover.isEmpty()) controller.returnGraphItem(edge.from(), edge.output(), leftover);
                return;
            }
        }
    }

    private static void routeOutputs(AssemblyLineControllerBlockEntity controller, AssemblyGraph.Node node) {
        if (node.outputSlots == null) return;
        for (int socket = 0; socket < Math.min(node.outputSockets, node.outputSlots.length); socket++) {
            if (fluidSocket(node.outputFluids, socket)) continue;
            final int output = socket;
            boolean connected = controller.graph().edges.stream().anyMatch(e -> e.from() == node.id && e.output() == output);
            boolean export = node.outputExport != null && socket < node.outputExport.length && node.outputExport[socket];
            if (connected || !export) continue;
            ItemStack offered = controller.takeGraphItem(node.id, socket, 64, true);
            if (offered.isEmpty() || !controller.exportGraphItem(node.id, socket, offered, true)) continue;
            ItemStack moved = controller.takeGraphItem(node.id, socket, offered.getCount());
            if (!moved.isEmpty() && !controller.exportGraphItem(node.id, socket, moved))
                controller.returnGraphItem(node.id, socket, moved);
        }
    }
}
