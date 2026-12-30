package net.crystalnexus.block;

import net.crystalnexus.block.entity.IndustrialTransformerBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.processing.TieredMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public final class IndustrialTransformerBlock extends Block implements EntityBlock, TieredMachineBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    public enum Rating {
        CRYSTAL(2_048, 131_072, 524_288, MachineTier.CRYSTAL),
        FERROSTEEL(131_072, 1_048_576, 4_194_304, MachineTier.TITANIUM_CARBIDE),
        OBSIDRAX(1_048_576, 8_388_608, 33_554_432, MachineTier.TUNGSTEN);
        public final int low, high, capacity;
        private final MachineTier tier;
        Rating(int low, int high, int capacity, MachineTier tier) { this.low = low; this.high = high; this.capacity = capacity; this.tier = tier; }
    }
    private final Rating rating;

    public IndustrialTransformerBlock(Rating rating) {
        super(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(4, 8).requiresCorrectToolForDrops());
        this.rating = rating;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }
    public Rating rating() { return rating; }
    @Override public MachineTier machineTier() { return rating.tier; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
    @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) { return rotate(state, mirror.getRotation(state.getValue(FACING))); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new IndustrialTransformerBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != CrystalnexusModBlockEntities.INDUSTRIAL_TRANSFORMER.get()) return null;
        return (world, pos, block, entity) -> ((IndustrialTransformerBlockEntity) entity).serverTick();
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof IndustrialTransformerBlockEntity transformer) {
            if (player.isShiftKeyDown()) transformer.toggleMode();
            player.displayClientMessage(Component.literal(transformer.status()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal(String.format(java.util.Locale.ROOT, "%,d ↔ %,d FE/t", rating.low, rating.high)));
        lines.add(Component.literal("Rear input · front output · sneak-use to change ratio"));
    }
}
