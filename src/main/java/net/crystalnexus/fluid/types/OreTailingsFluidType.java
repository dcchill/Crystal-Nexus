package net.crystalnexus.fluid.types;

import net.crystalnexus.init.CrystalnexusModFluidTypes;
import net.crystalnexus.processing.MaterialProcessingCatalog;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OreTailingsFluidType extends FluidType {
    public OreTailingsFluidType() {
        super(Properties.create().density(1400).viscosity(1400));
    }

    @Override public Component getDescription(FluidStack stack) {
        return MaterialProcessingCatalog.tailingsMaterial(stack)
            .map(material -> Component.translatable("fluid.crystalnexus.ore_tailings.material",
                MineralSlurryFluidType.displayName(material)))
            .orElseGet(() -> Component.translatable("fluid.crystalnexus.ore_tailings"));
    }

    @SubscribeEvent
    public static void registerClientExtension(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.parse("crystalnexus:block/acidic_slurry_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.parse("crystalnexus:block/acidic_slurry_flowing");
            }
            @Override public int getTintColor() { return 0xff8e8475; }
            @Override public int getTintColor(FluidStack stack) {
                return net.crystalnexus.client.MineralSlurryColors.tint(stack);
            }
        }, CrystalnexusModFluidTypes.ORE_TAILINGS_TYPE.get());
    }
}
