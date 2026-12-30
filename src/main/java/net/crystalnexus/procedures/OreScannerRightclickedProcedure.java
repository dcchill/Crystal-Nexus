package net.crystalnexus.procedures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.crystalnexus.network.payload.S2C_OreScanResult;
import net.crystalnexus.util.OreTags;
import net.crystalnexus.block.RegionalDepositBlock;
import net.crystalnexus.block.entity.RegionalDepositBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.network.PacketDistributor;

public class OreScannerRightclickedProcedure {

	private static final int RADIUS = 32;
	private static final int MAX_FOUND = 1200;
	private static final int DURATION_TICKS = 100;

	private static final int FE_COST = 5120;

	private static final String FILTER_TAG = "crystalnexus_ore_scanner_filter";

	public static void execute(LevelAccessor world, Entity entity, ItemStack scanner) {
		if (entity == null) return;
		if (!(world instanceof Level level)) return;
		if (level.isClientSide) return;
		if (!(entity instanceof ServerPlayer sp)) return;

		if (sp.isShiftKeyDown()) {
			handleFilterPick(level, sp);
			return;
		}

		if (!net.crystalnexus.item.ToolEnergy.consume(sp, scanner, FE_COST, false)) {
			sp.displayClientMessage(Component.literal("Not enough FE (" + FE_COST + ")"), true);
			level.playSound(null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6f, 0.5f);
			return;
		}

		String filter = sp.getPersistentData().getString(FILTER_TAG);

		List<BlockPos> found = scanForOresSphereNearestFirst(level, sp.blockPosition(), RADIUS, MAX_FOUND, filter);

		PacketDistributor.sendToPlayer(sp, new S2C_OreScanResult(found, DURATION_TICKS));
        for (BlockPos pos : found) {
            if (level.getBlockEntity(pos) instanceof RegionalDepositBlockEntity deposit) {
                sp.displayClientMessage(Component.literal(String.format(java.util.Locale.ROOT, "Nearest deposit · %.0f blocks · %s",
                    Math.sqrt(pos.distSqr(sp.blockPosition())), deposit.survey())), true);
                break;
            }
        }
		level.playSound(null, sp.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 1.2f);
	}


	
	
	
	private static void handleFilterPick(Level level, ServerPlayer sp) {
		HitResult hit = rayTrace(level, sp, 6.0);

		if (hit.getType() != HitResult.Type.BLOCK) {
			sp.getPersistentData().remove(FILTER_TAG);
			sp.displayClientMessage(Component.literal("Ore Scanner filter: ALL"), true);
			level.playSound(null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6f, 1.2f);
			return;
		}

		BlockPos pos = ((BlockHitResult) hit).getBlockPos();
		BlockState state = level.getBlockState(pos);

		if (!isOreBlock(state)) {
			sp.getPersistentData().remove(FILTER_TAG);
			sp.displayClientMessage(Component.literal("Ore Scanner filter: ALL (not an ore)"), true);
			level.playSound(null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6f, 0.9f);
			return;
		}

		String token = oreTokenFromState(state);
		if (token.isEmpty()) {
			sp.getPersistentData().remove(FILTER_TAG);
			sp.displayClientMessage(Component.literal("Ore Scanner filter: ALL"), true);
		} else {
			sp.getPersistentData().putString(FILTER_TAG, token);
			sp.displayClientMessage(Component.literal("Ore Scanner filter: " + token), true);
		}

		level.playSound(null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6f, 1.1f);
	}

	private static HitResult rayTrace(Level level, ServerPlayer sp, double distance) {
		Vec3 eye = sp.getEyePosition();
		Vec3 look = sp.getLookAngle();
		Vec3 end = eye.add(look.x * distance, look.y * distance, look.z * distance);

		ClipContext ctx = new ClipContext(
				eye, end,
				ClipContext.Block.OUTLINE,
				ClipContext.Fluid.NONE,
				sp
		);
		return level.clip(ctx);
	}


	private static List<BlockPos> scanForOresSphereNearestFirst(Level level, BlockPos center, int radius, int maxFound, String filter) {
		final int r2 = radius * radius;

		int minX = center.getX() - radius;
		int minY = Math.max(level.getMinBuildHeight(), center.getY() - radius);
		int minZ = center.getZ() - radius;

		int maxX = center.getX() + radius;
		int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + radius);
		int maxZ = center.getZ() + radius;

		List<PosWithDist> candidates = new ArrayList<>(Math.min(maxFound * 2, 4096));
		BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();

		for (int y = minY; y <= maxY; y++) {
			int dy = y - center.getY();
			int dy2 = dy * dy;

			for (int x = minX; x <= maxX; x++) {
				int dx = x - center.getX();
				int dx2 = dx * dx;

				int base = dx2 + dy2;
				if (base > r2) continue;

				for (int z = minZ; z <= maxZ; z++) {
					int dz = z - center.getZ();
					int dist2 = base + (dz * dz);
					if (dist2 > r2) continue; 

					mp.set(x, y, z);
                    if (!level.hasChunkAt(mp)) continue;
					BlockState state = level.getBlockState(mp);
					if (state.isAir()) continue;

					if (!isOreBlock(state)) continue;
					if (!matchesFilter(state, filter)) continue;

					candidates.add(new PosWithDist(mp.immutable(), dist2));

					
					if (candidates.size() >= maxFound * 6) break;
				}
			}
		}

		candidates.sort(Comparator.comparingInt(p -> p.dist2));

		List<BlockPos> out = new ArrayList<>(Math.min(maxFound, candidates.size()));
		for (int i = 0; i < candidates.size() && out.size() < maxFound; i++) {
			out.add(candidates.get(i).pos);
		}
		return out;
	}

	private static boolean isOreBlock(BlockState state) {
        if (state.getBlock() instanceof RegionalDepositBlock) return true;
		if (state.is(OreTags.C_ORES)) return true;
		var key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (key != null && key.getNamespace().equals("crystalnexus") && key.getPath().endsWith("_node")) return true;
		return key != null && isOrePath(key.getPath());
	}

	static boolean isOrePath(String path) {
		return path.equals("ore") || path.startsWith("ore_")
				|| path.endsWith("_ore") || path.contains("_ore_");
	}

	private static boolean matchesFilter(BlockState state, String filter) {
		if (filter == null || filter.isEmpty()) return true;
		return oreTokenFromState(state).equals(filter);
	}

	
	
	
	
	private static String oreTokenFromState(BlockState state) {
		var key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		if (key == null) return "";

		String path = key.getPath(); 
        if (key.getNamespace().equals("crystalnexus")) {
            for (String suffix : List.of("_deposit", "_reservoir", "_node")) {
                if (path.endsWith(suffix)) return path.substring(0, path.length() - suffix.length());
            }
        }
		if (!isOrePath(path)) return "";

		path = path.replace("deepslate_", "");
		path = path.replace("nether_", "");
		path = path.replace("end_", "");

		if (path.endsWith("_ore")) {
			return path.substring(0, path.length() - 4); 
		}

		int idx = path.indexOf("_ore");
		if (idx > 0) return path.substring(0, idx);

		return "";
	}

	private static class PosWithDist {
		final BlockPos pos;
		final int dist2;
		PosWithDist(BlockPos pos, int dist2) { this.pos = pos; this.dist2 = dist2; }
	}
}
