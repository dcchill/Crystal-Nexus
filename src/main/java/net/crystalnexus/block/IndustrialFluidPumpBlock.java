package net.crystalnexus.block;

import java.util.List;
import net.crystalnexus.block.entity.IndustrialFluidPumpBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.processing.TieredMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A powered, redstone-controlled directional fluid regulator. */
public final class IndustrialFluidPumpBlock extends Block implements EntityBlock, TieredMachineBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final boolean advanced;

    public IndustrialFluidPumpBlock(boolean advanced) {
        super(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(4, 8).requiresCorrectToolForDrops());
        this.advanced = advanced;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    public int maxRate() { return advanced ? 10_000 : 5_000; }
    @Override public MachineTier machineTier() { return advanced ? MachineTier.TITANIUM_CARBIDE : MachineTier.TITANIUM; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
    @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) { return rotate(state, mirror.getRotation(state.getValue(FACING))); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new IndustrialFluidPumpBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != CrystalnexusModBlockEntities.INDUSTRIAL_FLUID_PUMP.get()) return null;
        return (world, pos, block, entity) -> ((IndustrialFluidPumpBlockEntity) entity).serverTick();
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof IndustrialFluidPumpBlockEntity pump) {
            if (player.isShiftKeyDown()) pump.cycleRate();
            player.displayClientMessage(Component.literal(pump.status()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.PAPER)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof IndustrialFluidPumpBlockEntity pump) {
            if (pump.claimCalibration()) {
                stack.consume(1, player);
                ItemStack report = new ItemStack(CrystalnexusModItems.HYDRAULIC_CALIBRATION_REPORT.get());
                if (!player.addItem(report)) player.drop(report, false);
                player.displayClientMessage(Component.literal("Hydraulic calibration report recorded"), true);
            } else {
                player.displayClientMessage(Component.literal(pump.researchStatus()), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof IndustrialFluidPumpBlockEntity pump ? pump.comparatorSignal() : 0;
    }

    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal(String.format(java.util.Locale.ROOT, "%,d mB/t maximum · 1 FE / 10 mB", maxRate())));
        lines.add(Component.literal("Rear inlet · front outlet · sneak-use changes rate"));
        lines.add(Component.literal("Redstone shutoff · comparator reads buffer"));
        lines.add(Component.literal("Test pressurized and corrosive fluids to calibrate"));
    }
}
