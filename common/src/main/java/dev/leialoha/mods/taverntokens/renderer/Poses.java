package dev.leialoha.mods.taverntokens.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.core.Direction;

final class Poses {

    private Poses() {}

    static void rotate(PoseStack poseStack, Axis axis, float degrees) {
        //? if >=26.3 {
        /*poseStack.rotateDegrees(axis, degrees);
        *///?} else {
        poseStack.mulPose(axis.rotationDegrees(degrees));
        //?}
    }

    static void turn(PoseStack poseStack, Direction facing) {
        poseStack.translate(0.5F, 0, 0.5F);
        rotate(poseStack, Axis.YP, 180 - facing.toYRot());
        poseStack.translate(-0.5F, 0, -0.5F);
    }
}
