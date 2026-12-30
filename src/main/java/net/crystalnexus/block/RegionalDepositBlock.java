package net.crystalnexus.block;

import java.util.List;
import net.crystalnexus.block.entity.RegionalDepositBlockEntity;
import net.crystalnexus.extraction.DepositKind;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class RegionalDepositBlock extends Block implements EntityBlock {
    private final DepositKind kind;

    public RegionalDepositBlock(DepositKind kind) {
        super(BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(5, 12).requiresCorrectToolForDrops());
        this.kind = kind;
    }

    public DepositKind kind() { return kind; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RegionalDepositBlockEntity(pos, state);
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal(kind.label()));
        lines.add(Component.literal("Finite regional reserve · survey with an Ore Scanner"));
        if (kind.requiredHead() > 0)
            lines.add(Component.literal(kind.requiredHead() == 1 ? "Requires Azurine extraction head" : "Requires Ferrosteel extraction head"));
    }
}
