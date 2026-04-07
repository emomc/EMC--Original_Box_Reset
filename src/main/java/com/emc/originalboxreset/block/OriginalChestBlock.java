package com.emc.originalboxreset.block;

import com.emc.originalboxreset.block.entity.OriginalChestBlockEntity;
import com.emc.originalboxreset.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.OptionalInt;

public class OriginalChestBlock extends AbstractChestBlock<OriginalChestBlockEntity> {
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.4D, 16.0D);

    public OriginalChestBlock() {
        super(Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion(),
                () -> ModBlockEntities.ORIGINAL_CHEST_BLOCK_ENTITY.get());
        registerDefaultState(this.stateDefinition.any().setValue(ChestBlock.FACING, Direction.NORTH));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(ChestBlock.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ChestBlock.FACING, rotation.rotate(state.getValue(ChestBlock.FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(ChestBlock.FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ChestBlock.FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OriginalChestBlockEntity(pos, state);
    }

    @Override
    public DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combine(BlockState state, Level level, BlockPos pos, boolean override) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof OriginalChestBlockEntity chestBlockEntity) {
            return new DoubleBlockCombiner.NeighborCombineResult<ChestBlockEntity>() {
                @Override
                public <T> T apply(DoubleBlockCombiner.Combiner<? super ChestBlockEntity, T> combiner) {
                    return combiner.acceptSingle(chestBlockEntity);
                }
            };
        }
        return new DoubleBlockCombiner.NeighborCombineResult<ChestBlockEntity>() {
            @Override
            public <T> T apply(DoubleBlockCombiner.Combiner<? super ChestBlockEntity, T> combiner) {
                return combiner.acceptNone();
            }
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, ModBlockEntities.ORIGINAL_CHEST_BLOCK_ENTITY.get(), OriginalChestBlockEntity::tick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof OriginalChestBlockEntity chestBlockEntity)) {
            return InteractionResult.PASS;
        }

        if (!chestBlockEntity.isOpen()) {
            if (!level.isClientSide) {
                chestBlockEntity.setOpen(true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        OptionalInt slot = getSlotAtHit(state, pos, hitResult);
        if (!level.isClientSide) {
            if (slot.isPresent()) {
                chestBlockEntity.interactSlot(player, slot.getAsInt());
            } else {
                chestBlockEntity.setOpen(false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private OptionalInt getSlotAtHit(BlockState state, BlockPos pos, BlockHitResult hitResult) {
        Vec3 location = hitResult.getLocation();
        double localX = location.x - pos.getX();
        double localY = location.y - pos.getY();
        double localZ = location.z - pos.getZ();

        if (localY < 0.45D) {
            return OptionalInt.empty();
        }

        double[] rotated = rotateToNorth(localX, localZ, state.getValue(ChestBlock.FACING));
        double gridX = rotated[0];
        double gridZ = rotated[1];

        if (gridX < 0.1D || gridX >= 0.9D || gridZ < 0.1D || gridZ > 1.0D) {
            return OptionalInt.empty();
        }

        int column = Mth.clamp((int) ((gridX - 0.1D) / 0.2D), 0, 3);
        int row = Mth.clamp((int) ((gridZ - 0.1D) / 0.3D), 0, 2);
        return OptionalInt.of(row * 4 + column);
    }

    private double[] rotateToNorth(double localX, double localZ, Direction facing) {
        return switch (facing) {
            case SOUTH -> new double[]{1.0D - localX, 1.0D - localZ};
            case WEST -> new double[]{localZ, 1.0D - localX};
            case EAST -> new double[]{1.0D - localZ, localX};
            default -> new double[]{localX, localZ};
        };
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof OriginalChestBlockEntity chestBlockEntity) {
                Containers.dropContents(level, pos, chestBlockEntity);
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof OriginalChestBlockEntity chestBlockEntity) {
            return AbstractContainerMenu.getRedstoneSignalFromContainer(chestBlockEntity);
        }
        return 0;
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.level.pathfinder.PathComputationType pathComputationType) {
        return false;
    }
}
