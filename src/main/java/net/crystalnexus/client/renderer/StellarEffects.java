package net.crystalnexus.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.crystalnexus.init.CrystalnexusModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/** Additive, depth-tested light. Never write depth over the machine or its contents. */
final class StellarEffects {
    private static final class Layer {
        private static final RenderType LIGHT = RenderType.create("crystalnexus_stellar_light",
            DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            RenderType.CompositeState.builder().setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setCullState(RenderStateShard.NO_CULL)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));
    }

    private final VertexConsumer vertices;

    StellarEffects(MultiBufferSource buffers) {
        this(buffers.getBuffer(Layer.LIGHT));
    }

    StellarEffects(VertexConsumer vertices) {
        this.vertices = vertices;
    }

    static int color(ItemStack star) {
        return star.is(CrystalnexusModItems.BLUE_STAR.get()) ? 0x62C8FF
            : star.is(CrystalnexusModItems.ZERO_STAR.get()) ? 0x62FFFF
            : star.is(CrystalnexusModItems.PINK_STAR.get()) ? 0xFF62D8
            : star.is(CrystalnexusModItems.ORANGE_STAR.get()) ? 0xFF8A32 : 0xFFE06A;
    }

    // Crossed strips keep the edge visible even when looking along the orbital plane.
    // Width and brightness increase from the tail to the head of a moving arc.
    void arc(Matrix4f plane, float radius, float start, float sweep, float width,
             int color, int tail, int head, int steps) {
        float x = Mth.cos(start), z = Mth.sin(start);
        float w = tail == 0 ? 0 : width;
        int alpha = tail;
        for (int i = 1; i <= steps; i++) {
            float t = (float) i / steps;
            float angle = start + sweep * t;
            float nx = Mth.cos(angle), nz = Mth.sin(angle);
            float nw = tail == 0 ? width * t : width;
            int next = (int) Mth.lerp(t, (float) tail, head);
            vertex(plane, x * (radius - w), 0, z * (radius - w), color, alpha);
            vertex(plane, x * (radius + w), 0, z * (radius + w), color, alpha);
            vertex(plane, nx * (radius + nw), 0, nz * (radius + nw), color, next);
            vertex(plane, nx * (radius - nw), 0, nz * (radius - nw), color, next);
            vertex(plane, x * radius, -w, z * radius, color, alpha);
            vertex(plane, x * radius, w, z * radius, color, alpha);
            vertex(plane, nx * radius, nw, nz * radius, color, next);
            vertex(plane, nx * radius, -nw, nz * radius, color, next);
            x = nx;
            z = nz;
            w = nw;
            alpha = next;
        }
    }

    void glow(Matrix4f origin, float radius, int color, int alpha) {
        Matrix4f face = new Matrix4f(origin).rotate(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        int steps = radius < 0.25F ? 6 : 32;
        for (int i = 0; i < steps; i++) {
            float a = i * Mth.TWO_PI / steps, b = (i + 1) * Mth.TWO_PI / steps;
            vertex(face, 0, 0, 0, color, alpha);
            vertex(face, radius * Mth.cos(a), radius * Mth.sin(a), 0, color, 0);
            vertex(face, radius * Mth.cos(b), radius * Mth.sin(b), 0, color, 0);
            vertex(face, 0, 0, 0, color, alpha);
        }
    }

    void corona(Matrix4f origin, float time, float radius, int color) {
        glow(origin, radius * (1 + 0.06F * Mth.sin(time * 0.16F)), color, 155);
        // Prominences loop out from the photosphere and subside at different times.
        Matrix4f plane = new Matrix4f();
        for (int i = 0; i < 7; i++) {
            float flare = 0.5F + 0.5F * Mth.sin(time * 0.075F + i * 4);
            plane.set(origin).rotateY(time * 0.014F + i * 2.4F).rotateZ(0.85F * Mth.sin(i * 2))
                .translate(radius * 0.31F, 0, 0).rotateX(i * 1.7F);
            float reach = radius * (0.16F + 0.22F * flare);
            arc(plane, reach, -2, 4, radius * 0.036F, color, 28, 28, 16);
            arc(plane, reach, -2, 4, radius * 0.009F, color, 75, 145, 16);
        }
    }

    private void vertex(Matrix4f matrix, float x, float y, float z, int rgb, int alpha) {
        vertices.addVertex(matrix, x, y, z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha);
    }
}
