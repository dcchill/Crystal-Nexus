package net.crystalnexus.fluid.types;

import net.crystalnexus.init.CrystalnexusModFluidTypes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class IndustrialProcessFluidType extends FluidType {
    public IndustrialProcessFluidType(int density, int viscosity) {
        super(Properties.create().density(density).viscosity(viscosity));
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        register(event, CrystalnexusModFluidTypes.HEAVY_OIL_TYPE.get(), "acidic_slurry", 0xff6a4830);
        register(event, CrystalnexusModFluidTypes.PETROLEUM_GAS_TYPE.get(), "steam", 0xffd8be87);
        register(event, CrystalnexusModFluidTypes.HIGH_PRESSURE_STEAM_TYPE.get(), "steam", 0xffd9f5ff);
        register(event, CrystalnexusModFluidTypes.HOT_COOLANT_TYPE.get(), "acidic_slurry", 0xffe5a159);
        register(event, CrystalnexusModFluidTypes.RADIOACTIVE_SLURRY_TYPE.get(), "acidic_slurry", 0xff9bb52d);
        register(event, CrystalnexusModFluidTypes.DRILLING_MUD_TYPE.get(), "acidic_slurry", 0xff9b806b);
        register(event, CrystalnexusModFluidTypes.SPENT_DRILLING_MUD_TYPE.get(), "acidic_slurry", 0xff5f5043);
        register(event, CrystalnexusModFluidTypes.SULFUR_DIOXIDE_TYPE.get(), "steam", 0xffe9daa2);
    }

    private static void register(RegisterClientExtensionsEvent event, FluidType type, String texture, int tint) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath("crystalnexus", "block/" + texture + "_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.fromNamespaceAndPath("crystalnexus", "block/" + texture + "_flowing");
            }
            @Override public int getTintColor() { return tint; }
        }, type);
    }
}
