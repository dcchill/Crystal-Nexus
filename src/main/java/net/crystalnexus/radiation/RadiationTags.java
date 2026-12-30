package net.crystalnexus.radiation;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public class RadiationTags {

    public static final TagKey<Fluid> RADIOACTIVE_FLUIDS = TagKey.create(Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath("crystalnexus", "radioactive_fluids"));

    public static final TagKey<Block> SHIELDING = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath("crystalnexus", "radiation_shielding"));
    public static final TagKey<Block> HEAVY_SHIELDING = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath("crystalnexus", "heavy_radiation_shielding"));

    public static final TagKey<Block> RADIOACTIVE_BLOCKS =
            TagKey.create(
                    Registries.BLOCK,
                    ResourceLocation.fromNamespaceAndPath("crystalnexus", "radioactive_blocks")
            );
}
