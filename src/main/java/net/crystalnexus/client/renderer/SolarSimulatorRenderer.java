package net.crystalnexus.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.crystalnexus.block.entity.SolarSimulatorControllerBlockEntity;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.recipe.DysonOutput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.Random;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@EventBusSubscriber(modid = "crystalnexus", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class SolarSimulatorRenderer implements BlockEntityRenderer<SolarSimulatorControllerBlockEntity> {
    private static final SolarSphere SKY = new SolarSphere(40);
    private static final int DYSON_FRAME_COLOR = 0xFF9DDFFF;
    private static final int DYSON_FRAME_SIDE_COLOR = 0xFF6BBDEB;
    private static final float[][] BACKGROUND_STARS = createBackgroundStars();
    private static final List<Vec3[]> DYSON_CELLS = createDysonCells();
    private static final List<PendingDyson> PENDING_DYSON = new ArrayList<>();
    private static final RenderType VOID_RENDER_TYPE = RenderType.create(
        "crystalnexus_solar_simulator_void",
        DefaultVertexFormat.POSITION_COLOR,
        VertexFormat.Mode.QUADS,
        8192,
        false,
        false,
        RenderType.CompositeState.builder()
            .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
            .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
            .setCullState(RenderStateShard.NO_CULL)
            .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
            .createCompositeState(false)
    );
    private static final RenderType DYSON_RENDER_TYPE = RenderType.create(
        "crystalnexus_solar_simulator_dyson", DefaultVertexFormat.POSITION_COLOR,
        VertexFormat.Mode.TRIANGLES, 8192, false, true,
        RenderType.CompositeState.builder()
            .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
            .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
            .setCullState(RenderStateShard.NO_CULL)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .createCompositeState(false));
    
    private final ItemRenderer itemRenderer;

    public SolarSimulatorRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override public boolean shouldRenderOffScreen(SolarSimulatorControllerBlockEntity controller) { return true; }
    @Override public int getViewDistance() { return 192; }

    @Override public AABB getRenderBoundingBox(SolarSimulatorControllerBlockEntity controller) {
        Vec3 center = controller.getFormationCenter();
        return center == null ? new AABB(controller.getBlockPos()) : new AABB(center, center).inflate(11.0D);
    }

    @Override
    public void render(SolarSimulatorControllerBlockEntity controller, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Vec3 center = controller.getFormationCenter();
        if (!controller.isFormed() || center == null || controller.getLevel() == null
            || !controller.isDysonMode() && !controller.isRenderActive()) return;

        double time = (double) controller.getLevel().getGameTime() + partialTick;
        poseStack.pushPose();
        poseStack.translate(center.x - controller.getBlockPos().getX(),
            center.y - controller.getBlockPos().getY(), center.z - controller.getBlockPos().getZ());

        Vec3 cameraOffset = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
            .subtract(center);
        ItemStack star = controller.getItem(4);
        Matrix4f origin = poseStack.last().pose();
        if (!controller.isDysonMode()) {
            VertexConsumer opaque = buffers.getBuffer(VOID_RENDER_TYPE);
            float drift = (float) (time * 0.0018 % Math.TAU);
            Matrix4f sky = new Matrix4f(origin).rotateY(drift);
            Vec3 eye = cameraOffset.yRot(-drift);
            SKY.sky(sky, opaque, 9, eye);
            drawBackgroundStars(sky, opaque, 8.94F, eye, time);
        }

        if (!star.isEmpty()) {
            new StellarEffects(buffers).glow(origin, 3.8F, StellarEffects.color(star), 135);
            renderBody(star, poseStack, buffers, (float) (time * 0.8D % 360.0D), 2.8F, controller);
        }

        if (controller.isDysonMode()) {
            if (!star.isEmpty() && controller.getDysonStructures() > 0)
                PENDING_DYSON.add(new PendingDyson(new Matrix4f(poseStack.last().pose()),
                    controller.getDysonStructures(), controller.getDysonCarbonSheets(), controller.getDysonSolarSheets(), cameraOffset));
            poseStack.popPose();
            return;
        }

        for (int slot = 0; slot < 4; slot++) {
            ItemStack planet = controller.getItem(slot);
            if (planet.isEmpty()) continue;
            float radius = 3.55F + slot * 1.34F;
            double speed = 0.032 * Math.pow(3.55 / radius, 1.5);
            float angle = (float) (time * speed % Math.TAU) + slot * Mth.HALF_PI;
            int tint = planetColor(planet);
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotation(slot * 1.18F));
            poseStack.mulPose(Axis.XP.rotation(0.24F + slot * 0.11F));
            Matrix4f orbit = poseStack.last().pose();
            StellarEffects fx = new StellarEffects(buffers);
            fx.arc(orbit, radius, 0, Mth.TWO_PI, 0.015F, tint, 74, 74, 96);
            fx.arc(orbit, radius, angle - 2.4F, 2.4F, 0.085F, tint, 0, 105, 40);
            fx.arc(orbit, radius, angle - 1.8F, 1.8F, 0.032F, 0xEBFAFF, 0, 240, 32);
            poseStack.translate(Mth.cos(angle) * radius, 0, Mth.sin(angle) * radius);
            if (planet.is(CrystalnexusModItems.CAELUS.get()) || planet.is(CrystalnexusModItems.BOREAS.get())) {
                Matrix4f rings = new Matrix4f(poseStack.last().pose()).rotateZ(0.56F);
                fx.arc(rings, 0.83F, 0, Mth.TWO_PI, 0.073F, tint, 155, 155, 48);
                fx.arc(rings, 0.97F, 0, Mth.TWO_PI, 0.018F, tint, 210, 210, 48);
            }
            renderBody(planet, poseStack, buffers,
                (float) (-time * (1.2D + slot * 0.2D) % 360.0D), 1.25F, controller);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    @SubscribeEvent
    public static void renderDysonAfterTranslucentBlocks(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (PENDING_DYSON.isEmpty()) return;
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(DYSON_RENDER_TYPE);
        for (PendingDyson shell : PENDING_DYSON)
            drawDysonShell(shell.matrix(), consumer, shell.structures(), shell.carbon(), shell.solar(), shell.cameraOffset());
        PENDING_DYSON.clear();
        buffers.endBatch(DYSON_RENDER_TYPE);
    }

    private static void drawDysonShell(Matrix4f matrix, VertexConsumer consumer, int structures, int carbonSheets,
                                       int solarSheets, Vec3 cameraOffset) {
        int built = Math.min(DYSON_CELLS.size(), (int) Math.ceil(DYSON_CELLS.size()
            * Math.min(1.0, structures / 512.0)));
        int carbon = Math.min(built, (int) Math.ceil(DYSON_CELLS.size()
            * carbonSheets / (DysonOutput.CARBON_SHEETS_PER_STRUCTURE * (double) Math.max(1, structures))));
        int solar = Math.min(built - carbon, (int) Math.ceil(DYSON_CELLS.size()
            * solarSheets / (DysonOutput.SOLAR_SHEETS_PER_STRUCTURE * (double) Math.max(1, structures))));
        Vec3 viewDirection = cameraOffset.normalize();
        List<VisibleDysonCell> orderedCells = new ArrayList<>(built);
        for (int i = 0; i < built; i++) {
            Vec3 center = Vec3.ZERO;
            for (Vec3 point : DYSON_CELLS.get(i)) center = center.add(point);
            center = center.scale(1.0 / DYSON_CELLS.get(i).length).normalize();
            orderedCells.add(new VisibleDysonCell(i, center, center.dot(viewDirection)));
        }
        orderedCells.sort(Comparator.comparingDouble(VisibleDysonCell::depth));
        for (VisibleDysonCell visibleCell : orderedCells) {
            int i = visibleCell.index();
            Vec3[] cell = DYSON_CELLS.get(i);
            Vec3 center = visibleCell.center().scale(5.5);
            int panel = i < carbon ? 0x66313131 : i < carbon + solar ? 0x665BBEFF : 0;
            for (int edge = 0; edge < cell.length; edge++) {
                Vec3 start = cell[edge].scale(5.5);
                Vec3 end = cell[(edge + 1) % cell.length].scale(5.5);
                if (panel != 0) triangle(consumer, matrix, center, start, end, panel);
                
                Vec3 innerStart = start.lerp(center, 0.15).normalize().scale(5.57);
                Vec3 innerEnd = end.lerp(center, 0.15).normalize().scale(5.57);
                Vec3 outerStart = start.normalize().scale(5.57);
                Vec3 outerEnd = end.normalize().scale(5.57);
                triangle(consumer, matrix, outerStart, outerEnd, innerEnd, DYSON_FRAME_COLOR);
                triangle(consumer, matrix, outerStart, innerEnd, innerStart, DYSON_FRAME_COLOR);
                triangle(consumer, matrix, outerStart, start.normalize().scale(5.42), end.normalize().scale(5.42), DYSON_FRAME_SIDE_COLOR);
                triangle(consumer, matrix, outerStart, end.normalize().scale(5.42), outerEnd, DYSON_FRAME_SIDE_COLOR);
            }
        }
    }

    private record VisibleDysonCell(int index, Vec3 center, double depth) { }
    private record PendingDyson(Matrix4f matrix, int structures, int carbon, int solar, Vec3 cameraOffset) { }

    private static void triangle(VertexConsumer consumer, Matrix4f matrix, Vec3 a, Vec3 b, Vec3 c, int argb) {
        for (Vec3 point : new Vec3[] { a, b, c }) consumer.addVertex(matrix, (float) point.x, (float) point.y, (float) point.z)
            .setColor(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
    }

    
    private static List<Vec3[]> createDysonCells() {
        double t = (1.0 + Math.sqrt(5.0)) / 2.0;
        Vec3[] vertices = {
            new Vec3(-1,t,0), new Vec3(1,t,0), new Vec3(-1,-t,0), new Vec3(1,-t,0),
            new Vec3(0,-1,t), new Vec3(0,1,t), new Vec3(0,-1,-t), new Vec3(0,1,-t),
            new Vec3(t,0,-1), new Vec3(t,0,1), new Vec3(-t,0,-1), new Vec3(-t,0,1)
        };
        int[][] faces = {
            {0,11,5},{0,5,1},{0,1,7},{0,7,10},{0,10,11},
            {1,5,9},{5,11,4},{11,10,2},{10,7,6},{7,1,8},
            {3,9,4},{3,4,2},{3,2,6},{3,6,8},{3,8,9},
            {4,9,5},{2,4,11},{6,2,10},{8,6,7},{9,8,1}
        };
        List<Vec3> nodes = new ArrayList<>();
        List<List<Vec3>> adjacent = new ArrayList<>();
        for (int[] face : faces) {
            int[][] indices = new int[4][4];
            for (int a = 0; a <= 3; a++) for (int b = 0; b <= 3 - a; b++) {
                Vec3 point = vertices[face[0]].scale((3 - a - b) / 3.0)
                    .add(vertices[face[1]].scale(a / 3.0)).add(vertices[face[2]].scale(b / 3.0)).normalize();
                int index = -1;
                for (int i = 0; i < nodes.size(); i++) if (nodes.get(i).distanceToSqr(point) < 1.0e-8) { index = i; break; }
                if (index < 0) { index = nodes.size(); nodes.add(point); adjacent.add(new ArrayList<>()); }
                indices[a][b] = index;
            }
            for (int a = 0; a < 3; a++) for (int b = 0; b < 3 - a; b++) {
                addDysonTriangle(indices[a][b], indices[a+1][b], indices[a][b+1], nodes, adjacent);
                if (a + b < 2) addDysonTriangle(indices[a+1][b], indices[a+1][b+1], indices[a][b+1], nodes, adjacent);
            }
        }
        List<Vec3[]> cells = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) {
            Vec3 normal = nodes.get(i);
            Vec3 tangent = normal.cross(new Vec3(0, 1, 0));
            if (tangent.lengthSqr() < 0.01) tangent = normal.cross(new Vec3(1, 0, 0));
            tangent = tangent.normalize();
            Vec3 bitangent = normal.cross(tangent);
            Vec3 x = tangent, y = bitangent;
            adjacent.get(i).sort(Comparator.comparingDouble(p -> Math.atan2(p.dot(y), p.dot(x))));
            cells.add(adjacent.get(i).toArray(Vec3[]::new));
        }
        return cells;
    }

    private static void addDysonTriangle(int a, int b, int c, List<Vec3> nodes, List<List<Vec3>> adjacent) {
        Vec3 center = nodes.get(a).add(nodes.get(b)).add(nodes.get(c)).normalize();
        adjacent.get(a).add(center);
        adjacent.get(b).add(center);
        adjacent.get(c).add(center);
    }

    private void renderBody(ItemStack stack, PoseStack poseStack, MultiBufferSource buffers, float rotation,
                            float scale, SolarSimulatorControllerBlockEntity controller) {
        if (stack.isEmpty()) return;
        if (stack.getItem() instanceof net.crystalnexus.item.MeteorDataDiskItem)
            stack = new ItemStack(CrystalnexusModItems.METEOR.get());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.scale(scale, scale, scale);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY, poseStack, buffers, controller.getLevel(),
            (int) (controller.getBlockPos().asLong() + stack.getItem().hashCode()));
        poseStack.popPose();
    }

    private static int planetColor(ItemStack planet) {
        if (planet.is(CrystalnexusModItems.TERRA.get())) return 0x56FFD0;
        if (planet.is(CrystalnexusModItems.BOREAS.get())) return 0x88DFFF;
        if (planet.is(CrystalnexusModItems.CAELUS.get())) return 0xFFE0A3;
        if (planet.is(CrystalnexusModItems.NOX.get())) return 0xD892FF;
        return 0xFF8854;
    }

    private static void drawBackgroundStars(Matrix4f matrix, VertexConsumer consumer, float radius,
                                            Vec3 cameraOffset, double time) {
        for (float[] star : BACKGROUND_STARS) {
            float phi = star[0];
            float theta = star[1];
            float cosPhi = Mth.cos(phi);
            double facing = Mth.cos(theta) * cosPhi * cameraOffset.x + Mth.sin(phi) * cameraOffset.y
                + Mth.sin(theta) * cosPhi * cameraOffset.z - radius;
            if (facing >= 0.0D) continue;

            float size = star[2];
            int brightness = (int) (star[3] * (0.82 + 0.18 * Math.sin(time * 0.06 + theta * 31)));
            starVertex(consumer, matrix, radius, phi - size, theta - size, brightness);
            starVertex(consumer, matrix, radius, phi + size, theta - size, brightness);
            starVertex(consumer, matrix, radius, phi + size, theta + size, brightness);
            starVertex(consumer, matrix, radius, phi - size, theta + size, brightness);
        }
    }

    private static float[][] createBackgroundStars() {
        Random random = new Random(0x534F4C41524CL);
        float[][] stars = new float[420][4];
        for (float[] star : stars) {
            star[0] = (float) Math.asin(random.nextDouble() * 2.0D - 1.0D);
            star[1] = random.nextFloat() * Mth.TWO_PI;
            star[2] = 0.003F + random.nextFloat() * random.nextFloat() * 0.012F;
            star[3] = 175 + random.nextInt(81);
        }
        return stars;
    }

    private static void starVertex(VertexConsumer consumer, Matrix4f matrix, float radius, float phi,
                                   float theta, int brightness) {
        float cosPhi = Mth.cos(phi);
        consumer.addVertex(matrix, Mth.cos(theta) * cosPhi * radius, Mth.sin(phi) * radius,
            Mth.sin(theta) * cosPhi * radius).setColor(brightness, brightness, 255, 255);
    }
}
