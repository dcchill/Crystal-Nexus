package net.crystalnexus.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.crystalnexus.block.entity.ZeroPointBlockEntity;
import net.crystalnexus.multiblock.ZeroPointLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class ZeroPointRenderer implements BlockEntityRenderer<ZeroPointBlockEntity> {
    private static final int CYAN = 0x44EFFF;
    private static final int VIOLET = 0x926AFF;

    public ZeroPointRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 256; }

    @Override public AABB getRenderBoundingBox(ZeroPointBlockEntity machine) {
        return new AABB(machine.getBlockPos()).inflate(ZeroPointLayout.RADIUS);
    }

    @Override public void render(ZeroPointBlockEntity machine, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (machine.getLevel() == null || machine.isLegacy() || !machine.isFormed()) return;
        boolean online = machine.isCommissioned();
        if (!online && !ZeroPointBlockEntity.isFreshStar(machine.getItem(0))) return;
        float charge = online ? 1 : (float) machine.startupEnergy() / ZeroPointBlockEntity.STARTUP_COST;
        float sync = online ? 1 : (float) machine.synchronization() / ZeroPointBlockEntity.SYNC_TICKS;
        double ticks = (double) machine.getLevel().getGameTime() + partialTick;
        float phase = (float) (ticks * Mth.TWO_PI / 240 % Mth.TWO_PI);
        boolean close = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
            .distanceToSqr(machine.getBlockPos().getCenter()) < 96 * 96;
        StellarEffects fx = new StellarEffects(buffers);
        Matrix4f center = new Matrix4f(pose.last().pose()).translate(0.5F, 0.5F, 0.5F);
        Matrix4f plane = new Matrix4f();
        fx.glow(center, 2.6F + sync * 3, CYAN, 75 + (int) (100 * charge));
        for (int axis = 0; axis < 3; axis++) {
            plane.set(center);
            if (axis == 1) plane.rotateX(Mth.HALF_PI);
            if (axis == 2) plane.rotateZ(Mth.HALF_PI);
            int color = axis == 1 ? VIOLET : CYAN;
            // Offsets converge as the three rings lock into phase.
            float angle = phase + axis * (1 - sync) * 0.52F;
            float sweep = Mth.HALF_PI * (0.08F + charge * 0.45F + sync * 0.38F);
            for (int arm = 0; arm < 4; arm++) {
                float end = angle + arm * Mth.HALF_PI;
                fx.arc(plane, 21.4F, end - sweep, sweep, 0.12F, color, 0, 90 + (int) (140 * charge), close ? 24 : 12);
                if (close) fx.arc(plane, 21.4F, end - sweep, sweep, 0.46F, color, 0, 40, 24);
                if (sync > 0) fx.arc(plane, 20.8F, -end + 0.36F, -0.36F, 0.065F, 0xEEFFFF, 0, (int) (190 * sync), 8);
            }
            plane.rotateY(-phase * 2).rotateX(0.37F);
            fx.arc(plane, 1.3F + charge * 0.7F, 0, Mth.TWO_PI, 0.045F, color, 155, 155, 40);
        }
        if (!close || charge == 0) return;
        // The four horizontal arms terminate at the stabilizers, 17 blocks from center.
        // During startup the field flows inward. Online it carries power outward.
        for (int arm = 0; arm < 4; arm++) {
            for (int pulse = 0; pulse < 2; pulse++) {
                float t = (float) ((ticks / 80 + pulse * 0.5) % 1);
                float distance = Mth.lerp(online ? t : 1 - t, 3, 17);
                plane.set(center).rotateY(arm * Mth.HALF_PI).translate(distance, 0, 0).rotateZ(Mth.HALF_PI);
                int intensity = (int) (210 * charge * Mth.sin(t * Mth.PI));
                fx.arc(plane, 1.85F, 0, Mth.TWO_PI, 0.07F, CYAN, intensity, intensity, 24);
            }
        }
    }
}
