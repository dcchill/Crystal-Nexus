package net.crystalnexus.network;

import net.crystalnexus.client.gui.FieldGuideScreen;
import net.crystalnexus.guide.GuideMachine;
import net.crystalnexus.guide.Milestone;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.EnumSet;

public record OpenFieldGuide(EnumSet<Milestone> discovered, EnumSet<GuideMachine> machines) implements CustomPacketPayload {
    public static final Type<OpenFieldGuide> TYPE = new Type<>(ResourceLocation.parse("crystalnexus:open_field_guide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenFieldGuide> STREAM_CODEC = StreamCodec.of(
        (buffer, message) -> {
            buffer.writeEnumSet(message.discovered(), Milestone.class);
            buffer.writeEnumSet(message.machines(), GuideMachine.class);
        },
        buffer -> new OpenFieldGuide(buffer.readEnumSet(Milestone.class), buffer.readEnumSet(GuideMachine.class)));

    @Override public Type<OpenFieldGuide> type() { return TYPE; }

    public static void handle(OpenFieldGuide message, IPayloadContext context) {
        context.enqueueWork(() -> FieldGuideScreen.open(message.discovered(), message.machines()));
    }
}
