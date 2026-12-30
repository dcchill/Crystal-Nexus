package net.crystalnexus.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.crystalnexus.block.entity.GravitationalArrayControllerBlockEntity;
import net.crystalnexus.recipe.GravitationalArrayRecipe;
import net.minecraft.util.FastColor;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class GravitationalArrayRenderer implements BlockEntityRenderer<GravitationalArrayControllerBlockEntity> {
    private final ItemRenderer itemRenderer;

    public GravitationalArrayRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(GravitationalArrayControllerBlockEntity controller) {
        Vec3 center = controller.getFormationRenderCenter();
        return center == null ? new AABB(controller.getBlockPos()) : new AABB(
            Math.min(controller.getBlockPos().getX(), center.x) - 4,
            Math.min(controller.getBlockPos().getY(), center.y) - 4,
            Math.min(controller.getBlockPos().getZ(), center.z) - 4,
            Math.max(controller.getBlockPos().getX() + 1, center.x) + 4,
            Math.max(controller.getBlockPos().getY() + 1, center.y) + 4,
            Math.max(controller.getBlockPos().getZ() + 1, center.z) + 4);
    }

    @Override
    public void render(GravitationalArrayControllerBlockEntity controller, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Vec3 center = controller.getFormationRenderCenter();
        GravitationalArrayRecipe recipe = controller.getActiveRecipeForRender().orElse(null);
        if (center == null || recipe == null || controller.getActiveDuration() <= 0 || controller.getLevel() == null) return;

        float fraction = Mth.clamp(controller.getProgress() / (float) controller.getActiveDuration(), 0.0F, 1.0F);
        float smooth = fraction * fraction * (3.0F - 2.0F * fraction);
        float recipeScale = recipe.visuals().map(GravitationalArrayRecipe.Visuals::scale).orElse(1.0F);
        float time = controller.getLevel().getGameTime() + partialTick;
        float pulse = 1.0F + Mth.sin(time * 0.18F) * (0.04F + fraction * 0.05F);
        float scale = (0.45F + smooth * 2.35F) * recipeScale * pulse;

        poseStack.pushPose();
        poseStack.translate(center.x - controller.getBlockPos().getX(),
            center.y - controller.getBlockPos().getY(), center.z - controller.getBlockPos().getZ());

        renderField(poseStack.last().pose(), new StellarEffects(buffers), scale, time, fraction, recipe);

        poseStack.scale(scale, scale, scale);
        itemRenderer.renderStatic(recipe.output(), ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY, poseStack, buffers, controller.getLevel(),
            (int) controller.getBlockPos().asLong());
        poseStack.popPose();
    }

    private static void renderField(Matrix4f origin, StellarEffects fx, float scale, float time,
                                    float fraction, GravitationalArrayRecipe recipe) {
        GravitationalArrayRecipe.Visuals visuals = recipe.visuals()
            .orElse(new GravitationalArrayRecipe.Visuals(1.0F, 0.85F, 0.25F, 1.0F));
        int star = FastColor.ARGB32.color(255, channel(visuals.red()), channel(visuals.green()), channel(visuals.blue()));
        float ignition = Mth.clamp((fraction - 0.75F) * 4, 0, 1);
        int color = FastColor.ARGB32.lerp(ignition, 0xFFA640E6, star);
        fx.glow(origin, scale * 1.24F, color, 160);
        Matrix4f plane = new Matrix4f();
        // Three streams collapse toward the growing star, flattening into a disk at ignition.
        for (int i = 0; i < 3; i++) {
            plane.set(origin).rotateY(i * Mth.TWO_PI / 3).rotateX(0.22F + (1 - ignition) * 0.85F);
            for (int j = 0; j < 3; j++) {
                float age = (time / 90 + j / 3F + i * 0.11F) % 1;
                float radius = Mth.lerp(age, 3.65F, Math.min(3, scale * 0.55F));
                float end = time * 0.052F + age * age * 4;
                int intensity = (int) (Mth.sin(age * Mth.PI) * 210);
                fx.arc(plane, radius, end - 1.65F, 1.65F, 0.115F, color, 0, intensity / 4, 18);
                fx.arc(plane, radius, end - 1.65F, 1.65F, 0.028F, color, 0, intensity, 18);
            }
        }
    }

    private static int channel(float value) {
        return (int) (Mth.clamp(value, 0, 1) * 255);
    }
}
