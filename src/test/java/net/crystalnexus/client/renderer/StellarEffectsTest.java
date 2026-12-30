package net.crystalnexus.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StellarEffectsTest {
    private final List<Vector3f> points = new ArrayList<>();
    private final List<Integer> opacity = new ArrayList<>();
    private final List<Integer> colors = new ArrayList<>();
    private final VertexConsumer vertices = new VertexConsumer() {
        @Override public VertexConsumer addVertex(float x, float y, float z) {
            points.add(new Vector3f(x, y, z));
            return this;
        }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) {
            colors.add(r << 16 | g << 8 | b);
            opacity.add(a);
            return this;
        }
        @Override public VertexConsumer setUv(float u, float v) { throw new AssertionError(); }
        @Override public VertexConsumer setUv1(int u, int v) { throw new AssertionError(); }
        @Override public VertexConsumer setUv2(int u, int v) { throw new AssertionError(); }
        @Override public VertexConsumer setNormal(float x, float y, float z) { throw new AssertionError(); }
    };
    private final StellarEffects effects = new StellarEffects(vertices);

    @Test void skyOpensTowardTheCameraAndKeepsTheFarSide() {
        SolarSphere sky = new SolarSphere(16);
        sky.sky(new Matrix4f(), vertices, 9, new Vec3(0, 0, 20));
        assertTrue(points.stream().anyMatch(point -> point.z < -8.9F));
        assertTrue(points.stream().noneMatch(point -> point.z > 6));
        assertTrue(colors.stream().distinct().count() > 32);
    }

    @Test void reversedArcTapersFromTransparentTailToBrightHead() {
        effects.arc(new Matrix4f().translate(2, 3, 4), 2, 0, (float) -Math.PI / 2, 0.1F, 0xFFFFFF, 0, 210, 12);
        assertEquals(12 * 8, points.size());
        assertEquals(points.size(), opacity.size());
        assertEquals(0, opacity.getFirst());
        assertEquals(210, opacity.getLast());
        assertEquals(new Vector3f(4, 3, 4), points.getFirst());
        assertTrue(points.getLast().equals(new Vector3f(2, 2.9F, 2), 0.001F));
    }

    @Test void verticalContainmentRingClosesBothStrips() {
        effects.arc(new Matrix4f().rotateX((float) Math.PI / 2), 21.4F, 0, (float) Math.TAU,
            0.12F, 0x44EFFF, 155, 155, 48);
        for (int i : new int[]{0, 1, 4, 5}) {
            assertTrue(points.get(i).equals(points.get(points.size() - 8 + (i ^ 3)), 0.005F));
        }
        assertTrue(points.stream().allMatch(point -> point.isFinite() && Math.abs(point.z) < 0.13F));
        assertTrue(opacity.stream().allMatch(alpha -> alpha == 155));
    }
}
