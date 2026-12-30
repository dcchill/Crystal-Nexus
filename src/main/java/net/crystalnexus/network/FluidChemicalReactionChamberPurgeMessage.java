package net.crystalnexus.network;

import net.crystalnexus.CrystalnexusMod;
import net.crystalnexus.block.entity.FluidChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.RefineryBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public record FluidChemicalReactionChamberPurgeMessage(int tank, BlockPos pos) implements CustomPacketPayload {
    public static final Type<FluidChemicalReactionChamberPurgeMessage> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(CrystalnexusMod.MODID, "fluid_chemical_reaction_chamber_purge"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidChemicalReactionChamberPurgeMessage> STREAM_CODEC = StreamCodec.of(
        (buffer, message) -> { buffer.writeVarInt(message.tank); buffer.writeBlockPos(message.pos); },
        buffer -> new FluidChemicalReactionChamberPurgeMessage(buffer.readVarInt(), buffer.readBlockPos()));

    @Override public Type<FluidChemicalReactionChamberPurgeMessage> type() { return TYPE; }

    public static void handle(FluidChemicalReactionChamberPurgeMessage message, IPayloadContext context) {
        if (context.flow() != PacketFlow.SERVERBOUND) return;
        context.enqueueWork(() -> {
            if (message.tank < 0 || context.player().blockPosition().distSqr(message.pos) > 64) return;
            var blockEntity = context.player().level().getBlockEntity(message.pos);
            if (blockEntity instanceof FluidChemicalReactionChamberBlockEntity chamber && message.tank < 3) {
                if (chamber.getTank(message.tank).getFluid().is(net.crystalnexus.init.CrystalnexusModFluids.RADIOACTIVE_SLURRY.get()))
                    context.player().displayClientMessage(Component.literal("Radioactive slurry must be extracted or vitrified."), true);
                else chamber.purge(message.tank);
            }
            else if (blockEntity instanceof RefineryBlockEntity refinery && message.tank < 2) {
                if (refinery.getTank(message.tank).getFluid().is(net.crystalnexus.init.CrystalnexusModFluids.RADIOACTIVE_SLURRY.get()))
                    context.player().displayClientMessage(Component.literal("Radioactive slurry must be extracted or vitrified."), true);
                else refinery.purge(message.tank);
            }
        }).exceptionally(error -> {
            context.connection().disconnect(Component.literal(error.getMessage()));
            return null;
        });
    }

    @SubscribeEvent
    public static void register(FMLCommonSetupEvent event) {
        CrystalnexusMod.addNetworkMessage(TYPE, STREAM_CODEC, FluidChemicalReactionChamberPurgeMessage::handle);
    }
}
