package net.crystalnexus.util;

import net.crystalnexus.block.entity.IndustrialTransformerBlockEntity;
import net.crystalnexus.block.entity.PipeStraightBlockEntity;
import net.crystalnexus.block.entity.IndustrialFluidPumpBlockEntity;
import net.crystalnexus.block.entity.ShieldedFluidCaskBlockEntity;
import net.crystalnexus.block.entity.NodeMinerBlockEntity;
import net.crystalnexus.block.entity.NodeExtractorBlockEntity;
import net.crystalnexus.block.entity.ReactorSafetyControllerBlockEntity;
import net.crystalnexus.energy.PowerPortTier;
import net.crystalnexus.energy.RatedPowerPort;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Pack only portable condition and hardware settings, never linked controller coordinates or work inventories. */
public final class IndustrialHardwareState {
    private IndustrialHardwareState() {}

    public static void preserve(BlockEntity machine, ItemStack item) {
        if (machine == null || item.isEmpty() || !item.is(machine.getBlockState().getBlock().asItem())) return;
        CompoundTag data = new CompoundTag();
        long work = MachineMaintenance.work(machine);
        if (work > 0) {
            CompoundTag persistent = new CompoundTag();
            persistent.putLong(MachineMaintenance.WORK_TAG, work);
            data.put("NeoForgeData", persistent);
        }
        if (machine instanceof RatedPowerPort port && port.powerTier() != PowerPortTier.STANDARD)
            data.putString(RatedPowerPort.TIER_TAG, port.powerTier().name());
        if (machine instanceof IndustrialTransformerBlockEntity transformer) {
            data.putInt("transformerEnergy", transformer.storedEnergy());
            data.putBoolean("transformerStepUp", transformer.stepUp());
        }
        if (machine.getLevel() != null) {
            if (machine instanceof PipeStraightBlockEntity pipe)
                pipe.savePortableState(data, machine.getLevel().registryAccess());
            if (machine instanceof IndustrialFluidPumpBlockEntity pump)
                pump.savePortableState(data, machine.getLevel().registryAccess());
            if (machine instanceof ShieldedFluidCaskBlockEntity cask)
                cask.savePortableState(data, machine.getLevel().registryAccess());
            if (machine instanceof ReactorSafetyControllerBlockEntity safety)
                safety.savePortableState(data, machine.getLevel().registryAccess());
            if (machine instanceof NodeMinerBlockEntity miner)
                miner.drilling().save(data, machine.getLevel().registryAccess());
            if (machine instanceof NodeExtractorBlockEntity extractor) {
                extractor.drilling().save(data, machine.getLevel().registryAccess());
                if (!extractor.getFluidTank().isEmpty()) data.put("fluidTank",
                    extractor.getFluidTank().writeToNBT(machine.getLevel().registryAccess(), new CompoundTag()));
            }
        }
        if (data.isEmpty()) return;
        data.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(machine.getType()).toString());
        item.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(data));
    }
}
