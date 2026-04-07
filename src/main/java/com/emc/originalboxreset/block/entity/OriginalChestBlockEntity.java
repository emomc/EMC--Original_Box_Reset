package com.emc.originalboxreset.block.entity;

import com.emc.originalboxreset.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class OriginalChestBlockEntity extends ChestBlockEntity {
    public static final int SLOT_COUNT = 12;

    private boolean open = false;
    private float openness = 0.0F;
    private float oldOpenness = 0.0F;

    public OriginalChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ORIGINAL_CHEST_BLOCK_ENTITY.get(), pos, state);
        setItems(NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY));
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OriginalChestBlockEntity blockEntity) {
        blockEntity.oldOpenness = blockEntity.openness;
        float target = blockEntity.open ? 1.0F : 0.0F;
        if (blockEntity.openness < target) {
            blockEntity.openness = Math.min(target, blockEntity.openness + 0.12F);
        } else if (blockEntity.openness > target) {
            blockEntity.openness = Math.max(target, blockEntity.openness - 0.12F);
        }
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        if (this.open == open) {
            return;
        }

        this.open = open;
        if (level != null && !level.isClientSide) {
            level.playSound(null, worldPosition,
                    open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE,
                    SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
        }
        markUpdated();
    }

    public ItemStack getDisplayStack(int slot) {
        return getItem(slot);
    }

    public boolean interactSlot(Player player, int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return false;
        }

        ItemStack heldItem = player.getMainHandItem();
        ItemStack slotStack = getItem(slot);
        boolean single = player.isShiftKeyDown();

        if (heldItem.isEmpty()) {
            return extractToPlayer(player, slot, single ? 1 : slotStack.getCount());
        }

        if (slotStack.isEmpty() || ItemStack.isSameItemSameTags(slotStack, heldItem)) {
            int amount = single ? 1 : heldItem.getCount();
            return insertFromPlayer(player, slot, amount);
        }

        return extractToPlayer(player, slot, single ? 1 : slotStack.getCount());
    }

    private boolean insertFromPlayer(Player player, int slot, int amount) {
        ItemStack heldItem = player.getMainHandItem();
        if (heldItem.isEmpty() || amount <= 0) {
            return false;
        }

        ItemStack slotStack = getItem(slot);
        int maxStackSize = Math.min(heldItem.getMaxStackSize(), getMaxStackSize());
        int amountToMove;

        if (slotStack.isEmpty()) {
            amountToMove = Math.min(amount, maxStackSize);
            ItemStack inserted = heldItem.copy();
            inserted.setCount(amountToMove);
            setItem(slot, inserted);
        } else if (ItemStack.isSameItemSameTags(slotStack, heldItem)) {
            int room = maxStackSize - slotStack.getCount();
            if (room <= 0) {
                return false;
            }
            amountToMove = Math.min(amount, room);
            slotStack.grow(amountToMove);
            setItem(slot, slotStack);
        } else {
            return false;
        }

        heldItem.shrink(amountToMove);
        if (heldItem.isEmpty()) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        markUpdated();
        return true;
    }

    private boolean extractToPlayer(Player player, int slot, int amount) {
        ItemStack slotStack = getItem(slot);
        if (slotStack.isEmpty() || amount <= 0) {
            return false;
        }

        int amountToExtract = Math.min(amount, slotStack.getCount());
        ItemStack extracted = slotStack.split(amountToExtract);
        if (slotStack.isEmpty()) {
            setItem(slot, ItemStack.EMPTY);
        } else {
            setItem(slot, slotStack);
        }
        giveToPlayer(player, extracted);
        markUpdated();
        return true;
    }

    private void giveToPlayer(Player player, ItemStack stack) {
        ItemStack heldItem = player.getMainHandItem();
        if (heldItem.isEmpty()) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            return;
        }

        if (ItemStack.isSameItemSameTags(heldItem, stack) && heldItem.getCount() < heldItem.getMaxStackSize()) {
            int transferable = Math.min(stack.getCount(), heldItem.getMaxStackSize() - heldItem.getCount());
            heldItem.grow(transferable);
            stack.shrink(transferable);
            if (stack.isEmpty()) {
                return;
            }
        }

        if (!player.addItem(stack)) {
            player.drop(stack, false);
        }
    }

    private void markUpdated() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public float getOpenNess(float partialTick) {
        return Mth.lerp(partialTick, oldOpenness, openness);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        open = tag.getBoolean("Open");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Open", open);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
