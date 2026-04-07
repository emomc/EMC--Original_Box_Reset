package com.emc.originalboxreset.client.model;

import com.emc.originalboxreset.EmcOriginalBoxResetMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;

public final class LegacyChestModelRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(EmcOriginalBoxResetMod.MODID, "textures/block/original_chest_planks.png");
    private static final ResourceLocation BASE_MODEL = new ResourceLocation(EmcOriginalBoxResetMod.MODID, "models/block/chest.obj");
    private static final ResourceLocation LID_MODEL = new ResourceLocation(EmcOriginalBoxResetMod.MODID, "models/block/chestlid.obj");

    private static LegacyObjModel baseModel;
    private static LegacyObjModel lidModel;

    private LegacyChestModelRenderer() {
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, float openness, Direction facing) {
        ensureModelsLoaded();

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotationForFacing(facing)));
        poseStack.translate(-0.5D, 0.0D, -0.5D);

        baseModel.render(poseStack, vertexConsumer, packedLight, packedOverlay);

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.9D, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-60.0F * openness));
        lidModel.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void ensureModelsLoaded() {
        if (baseModel != null && lidModel != null) {
            return;
        }

        try {
            baseModel = LegacyObjModel.load(Minecraft.getInstance().getResourceManager(), BASE_MODEL);
            lidModel = LegacyObjModel.load(Minecraft.getInstance().getResourceManager(), LID_MODEL);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load legacy chest model", e);
        }
    }

    private static float rotationForFacing(Direction direction) {
        return switch (direction) {
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            case EAST -> 90.0F;
            default -> 0.0F;
        };
    }
}
