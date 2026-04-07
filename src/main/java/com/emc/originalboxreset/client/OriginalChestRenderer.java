package com.emc.originalboxreset.client;

import com.emc.originalboxreset.block.entity.OriginalChestBlockEntity;
import com.emc.originalboxreset.client.model.LegacyChestModelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OriginalChestRenderer implements BlockEntityRenderer<OriginalChestBlockEntity> {
    private final ItemRenderer itemRenderer;

    public OriginalChestRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(OriginalChestBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        LegacyChestModelRenderer.render(
                poseStack,
                buffer,
                packedLight,
                packedOverlay,
                blockEntity.getOpenNess(partialTick),
                blockEntity.getBlockState().getValue(ChestBlock.FACING)
        );
        renderItems(blockEntity, partialTick, poseStack, buffer, packedLight);
    }

    private void renderItems(OriginalChestBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (blockEntity.getLevel() == null || blockEntity.getOpenNess(partialTick) < 0.2F) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotationForFacing(blockEntity.getBlockState().getValue(ChestBlock.FACING))));
        poseStack.translate(-0.5D, 0.0D, -0.5D);

        for (int slot = 0; slot < OriginalChestBlockEntity.SLOT_COUNT; slot++) {
            ItemStack stack = blockEntity.getDisplayStack(slot);
            if (stack.isEmpty()) {
                continue;
            }

            int column = slot % 4;
            int row = slot / 4;

            poseStack.pushPose();
            poseStack.translate(0.20D + column * 0.19D, 0.64D, 0.22D + row * 0.22D);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.26F, 0.26F, 0.26F);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, blockEntity.getLevel(), slot);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private float rotationForFacing(net.minecraft.core.Direction direction) {
        return switch (direction) {
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            case EAST -> 90.0F;
            default -> 0.0F;
        };
    }
}
