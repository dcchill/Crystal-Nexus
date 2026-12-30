package net.crystalnexus.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.crystalnexus.block.entity.SolarEngineControllerBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class SolarEngineRenderer implements BlockEntityRenderer<SolarEngineControllerBlockEntity> {
	private final ItemRenderer itemRenderer;

	public SolarEngineRenderer(BlockEntityRendererProvider.Context context) { itemRenderer = context.getItemRenderer(); }
	@Override public int getViewDistance() { return 192; }
	@Override public AABB getRenderBoundingBox(SolarEngineControllerBlockEntity controller) {
		Vec3 center = controller.getFormationCenter();
		return center == null ? new AABB(controller.getBlockPos()) : new AABB(center, center).inflate(4.0D);
	}

	@Override
	public void render(SolarEngineControllerBlockEntity controller, float partialTick, PoseStack poseStack,
			MultiBufferSource buffers, int packedLight, int packedOverlay) {
		Vec3 center = controller.getFormationCenter();
		ItemStack star = controller.getItem(0);
		if (!controller.isFormed() || center == null || star.isEmpty() || controller.getLevel() == null) return;
		float time = controller.getLevel().getGameTime() + partialTick;
		poseStack.pushPose();
		poseStack.translate(center.x - controller.getBlockPos().getX(), center.y - controller.getBlockPos().getY(),
			center.z - controller.getBlockPos().getZ());
		StellarEffects fx = new StellarEffects(buffers);
		int color = StellarEffects.color(star);
		Matrix4f origin = poseStack.last().pose();
		if (controller.isOperating()) {
			fx.corona(origin, time, 3.3F, color);
			float load = controller.getExtractionPercent() / 100F;
			float stress = (float) controller.getContainmentStress() / SolarEngineControllerBlockEntity.MAX_CONTAINMENT_STRESS;
			int field = net.minecraft.util.FastColor.ARGB32.lerp(Mth.clamp((stress - 0.55F) / 0.4F, 0, 1), color, 0xFF391A);
			Matrix4f plane = new Matrix4f();
			for (int side = -1; side <= 1; side += 2) {
				plane.set(origin).rotateZ(0.42F * side);
				for (int i = 0; i < 3; i++) {
					float start = time * 0.055F * side + i * Mth.TWO_PI / 3;
					float sweep = side * (0.6F + load * 1.35F);
					fx.arc(plane, 2.55F, start, sweep, 0.14F, field, 0, 55, 24);
					fx.arc(plane, 2.55F, start, sweep, 0.032F, field, 0, 220, 24);
				}
			}
		} else {
			fx.glow(origin, 2.5F, color, 90);
		}
		poseStack.mulPose(Axis.YP.rotationDegrees(time * 1.8F % 360.0F));
		poseStack.scale(2.5F, 2.5F, 2.5F);
		itemRenderer.renderStatic(star, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
			poseStack, buffers, controller.getLevel(), (int) controller.getBlockPos().asLong());
		poseStack.popPose();
	}

}
