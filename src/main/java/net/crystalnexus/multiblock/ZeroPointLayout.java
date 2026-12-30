package net.crystalnexus.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** The centered template is also used by the guide, JEI and automated construction. */
public final class ZeroPointLayout {
    public static final String TEMPLATE = "zero_point_v2";
    public static final String PREVIEW = "zeropoint_multiblock_v2";
    public static final int RADIUS = 24;

    private ZeroPointLayout() {}

    public record Entry(BlockPos offset, BlockState state) {}

    private static final class TemplateHolder {
        private static final List<Entry> BLOCKS = load();
    }

    public static List<Entry> blocks() {
        return TemplateHolder.BLOCKS;
    }

    private static List<Entry> load() {
        String path = "/data/crystalnexus/structures/" + TEMPLATE + ".nbt";
        try (var stream = ZeroPointLayout.class.getResourceAsStream(path)) {
            if (stream == null) throw new IOException("Missing " + path);
            var root = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
            var paletteTag = root.getList("palette", Tag.TAG_COMPOUND);
            List<BlockState> palette = new ArrayList<>();
            for (int i = 0; i < paletteTag.size(); i++) {
                var id = ResourceLocation.parse(paletteTag.getCompound(i).getString("Name"));
                if (!BuiltInRegistries.BLOCK.containsKey(id)) throw new IOException("Unknown block " + id);
                palette.add(BuiltInRegistries.BLOCK.get(id).defaultBlockState());
            }
            var blocks = root.getList("blocks", Tag.TAG_COMPOUND);
            List<Entry> result = new ArrayList<>(blocks.size());
            for (int i = 0; i < blocks.size(); i++) {
                var entry = blocks.getCompound(i);
                var pos = entry.getList("pos", Tag.TAG_INT);
                result.add(new Entry(new BlockPos(pos.getInt(0) - RADIUS, pos.getInt(1) - RADIUS, pos.getInt(2) - RADIUS),
                    palette.get(entry.getInt("state"))));
            }
            return List.copyOf(result);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load Zero Point containment layout", e);
        }
    }
}
