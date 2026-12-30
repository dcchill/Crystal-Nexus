package net.crystalnexus.factory;

import java.util.Locale;
import net.crystalnexus.block.entity.*;
import net.crystalnexus.extraction.NodeExtractionProcess;
import net.crystalnexus.util.MachineMaintenance;
import net.crystalnexus.util.MachineInspection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Read-only machine diagnostics shared by the Depot CLI and linked factory monitors. */
public final class FactoryTelemetry {
    private FactoryTelemetry() {}

    public enum Severity { READY, WAITING, WARNING, BLOCKED, UNAVAILABLE }
    public record Reading(BlockPos pos, String name, Severity severity, String detail) {
        public boolean fault() { return severity == Severity.BLOCKED || severity == Severity.UNAVAILABLE; }
        public String line() { return "[" + severity.name() + "] " + name + " (" + pos.toShortString() + ") · " + detail; }
    }

    public static Reading sample(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return new Reading(pos, "Unloaded machine", Severity.UNAVAILABLE, "Chunk unavailable");
        var machine = level.getBlockEntity(pos);
        String name = level.getBlockState(pos).getBlock().getName().getString();
        if (machine == null) return new Reading(pos, name, Severity.UNAVAILABLE, "Machine missing");
        String detail;
        if (machine instanceof IndustrialPlantBlockEntity plant) detail = plant.status();
        else if (machine instanceof AssemblyLineControllerBlockEntity assembly) detail = assembly.status();
        else if (machine instanceof NodeMinerBlockEntity miner)
            detail = NodeExtractionProcess.status(miner) + " · " + miner.drilling().status();
        else if (machine instanceof NodeExtractorBlockEntity extractor)
            detail = NodeExtractionProcess.status(extractor) + " · " + extractor.drilling().status();
        else if (machine instanceof ReactorComputerBlockEntity reactor) detail = String.format(Locale.ROOT, "%s · %.0f° · %,d mB coolant",
            reactor.isScrammed() ? "SCRAM" : reactor.getPersistentData().getString("reactorStatus"),
            reactor.getPersistentData().getDouble("heat"), reactor.availableCoolant());
        else if (machine instanceof IndustrialFluidPumpBlockEntity pump) detail = pump.status();
        else if (machine instanceof PipeStraightBlockEntity pipe) detail = pipe.flowStatus();
        else if (machine instanceof RadiationMonitorBlockEntity monitor) detail = monitor.status();
        else if (machine instanceof ReactorSafetyControllerBlockEntity safety) detail = safety.status();
        else {
            var inspection = MachineInspection.read(level, pos);
            if (inspection == null) return new Reading(pos, name, Severity.UNAVAILABLE, "No inspectable machine");
            var data = machine.getPersistentData();
            detail = data.getString("status");
            if (detail.isEmpty()) detail = inspection.progress() > 0
                ? String.format(Locale.ROOT, "Processing %.0f%%", inspection.progress() * 100)
                : "Idle";
            if (inspection.energy()) detail += String.format(Locale.ROOT, " · %,d / %,d FE", inspection.storedEnergy(), inspection.energyCapacity());
        }
        Severity severity = classify(detail);
        if (machine instanceof RadiationMonitorBlockEntity monitor) severity = monitor.alarm() ? Severity.BLOCKED : Severity.READY;
        if (machine instanceof ReactorComputerBlockEntity reactor && reactor.isScrammed()) severity = Severity.BLOCKED;
        if (machine instanceof ReactorSafetyControllerBlockEntity safety) severity = safety.alarm() ? Severity.BLOCKED : Severity.READY;
        if (MachineMaintenance.supports(machine) && MachineMaintenance.due(machine)) {
            severity = Severity.BLOCKED;
            detail += " · Maintenance required";
        } else if (MachineMaintenance.supports(machine) && MachineMaintenance.warning(machine)) {
            if (severity == Severity.READY || severity == Severity.WAITING) severity = Severity.WARNING;
            detail += " · Service due";
        }
        return new Reading(pos, name, severity, detail);
    }

    private static Severity classify(String value) {
        String status = value.toLowerCase(Locale.ROOT);
        // A graph may explicitly report zero blocked nodes.
        status = status.replaceAll("\\b0 blocked\\b", "");
        if (status.contains("blocked") || status.contains("scram") || status.contains("alarm") || status.contains("insufficient fe")
                || status.contains("no power") || status.contains("exhausted") || status.contains("head required")
                || status.contains("incomplete") || status.contains("no compatible deposit") || status.contains("wrong extraction"))
            return Severity.BLOCKED;
        if (status.contains("limited") || status.contains("service due") || status.contains("low coolant")) return Severity.WARNING;
        if (status.contains("missing") || status.contains("idle") || status.contains("awaiting") || status.contains("offline") || status.contains("redstone stopped"))
            return Severity.WAITING;
        return Severity.READY;
    }
}
