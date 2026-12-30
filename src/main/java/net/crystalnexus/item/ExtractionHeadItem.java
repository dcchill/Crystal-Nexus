package net.crystalnexus.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** One serviceable drilling and pumping assembly for the existing node machines. */
public final class ExtractionHeadItem extends Item {
    private final int tier;
    private final int yield;
    private final double speed;

    public ExtractionHeadItem(int tier, int yield, double speed, int durability) {
        super(new Item.Properties().durability(durability));
        this.tier = tier;
        this.yield = yield;
        this.speed = speed;
    }

    public int tier() { return tier; }
    public int yieldMultiplier() { return yield; }
    public double speedMultiplier() { return speed; }

    public static int tier(ItemStack stack) { return stack.getItem() instanceof ExtractionHeadItem head ? head.tier() : 0; }
    public static int yield(ItemStack stack) { return stack.getItem() instanceof ExtractionHeadItem head ? head.yieldMultiplier() : 1; }
    public static double speed(ItemStack stack) { return stack.getItem() instanceof ExtractionHeadItem head ? head.speedMultiplier() : 1; }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal("Node Miner / Node Extractor upgrade bay"));
        lines.add(Component.literal(String.format(java.util.Locale.ROOT, "%dx yield · %.1fx speed · %d work cycles remaining",
            yield, speed, Math.max(0, stack.getMaxDamage() - stack.getDamageValue()))));
        lines.add(Component.literal("One durability per successful extraction cycle"));
    }
}
