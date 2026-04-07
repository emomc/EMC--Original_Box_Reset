package com.emc.originalboxreset.client;

import com.emc.originalboxreset.client.model.LegacyChestModelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OriginalChestItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static OriginalChestItemRenderer instance;

    private OriginalChestItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static OriginalChestItemRenderer getInstance() {
        if (instance == null) {
            instance = new OriginalChestItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        applyDisplayTransform(displayContext, poseStack);
        LegacyChestModelRenderer.render(poseStack, buffer, packedLight, packedOverlay, 0.0F, net.minecraft.core.Direction.NORTH);
        poseStack.popPose();
    }

    private void applyDisplayTransform(ItemDisplayContext displayContext, PoseStack poseStack) {
        switch (displayContext) {
            case GUI -> {
                poseStack.translate(0.5D, 0.08D, 0.5D);
                poseStack.mulPose(Axis.XP.rotationDegrees(25.0F));
                poseStack.mulPose(Axis.YP.rotationDegrees(-45.0F));
                poseStack.scale(0.85F, 0.85F, 0.85F);
                poseStack.translate(-0.5D, 0.0D, -0.5D);
            }
            case GROUND -> {
                poseStack.translate(0.5D, 0.02D, 0.5D);
                poseStack.scale(0.55F, 0.55F, 0.55F);
                poseStack.translate(-0.5D, 0.0D, -0.5D);
            }
            case FIXED -> {
                poseStack.translate(0.5D, 0.0D, 0.5D);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                poseStack.scale(0.8F, 0.8F, 0.8F);
                poseStack.translate(-0.5D, 0.0D, -0.5D);
            }
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> {
                poseStack.translate(0.55D, 0.1D, 0.55D);
                poseStack.mulPose(Axis.YP.rotationDegrees(-30.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(15.0F));
                poseStack.scale(0.75F, 0.75F, 0.75F);
                poseStack.translate(-0.5D, 0.0D, -0.5D);
            }
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
                poseStack.translate(0.5D, 0.12D, 0.5D);
                poseStack.mulPose(Axis.YP.rotationDegrees(-35.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(20.0F));
                poseStack.scale(0.7F, 0.7F, 0.7F);
                poseStack.translate(-0.5D, 0.0D, -0.5D);
            }
            default -> {
            }
        }
    }
}
