package dev.leialoha.mods.taverntokens.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.leialoha.mods.taverntokens.press.CoinPressBlockEntity;

//? if <26.1
import net.minecraft.client.renderer.MultiBufferSource;
//? if >=26.1
//import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
//? if >=26.1 {
/*import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
*///?} else {
import net.minecraft.client.renderer.entity.ItemRenderer;
//?}
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
//? if >=26.1
//import net.minecraft.world.phys.Vec3;

//? if >=26.1 {
/*public class CoinPressRenderer implements BlockEntityRenderer<CoinPressBlockEntity, CoinPressRenderer.State> {
*///?} else {
public class CoinPressRenderer implements BlockEntityRenderer<CoinPressBlockEntity> {
//?}

    private static final float INGOT_HEIGHT = 3 / 16F;
    private static final float INGOT_DEPTH = 0.5F;
    private static final float INGOT_SIZE = 0.25F;
    private static final float COIN_HEIGHT = 2 / 16F;
    private static final float COIN_DEPTH = 4 / 16F;
    private static final float COIN_SIZE = 0.25F;
    private static final float ITEM_THICKNESS = 1 / 16F;
    private static final int ITEMS_PER_LAYER = 16;

    private static int layers(ItemStack stack) {
        return (stack.getCount() + ITEMS_PER_LAYER - 1) / ITEMS_PER_LAYER;
    }

    private static void rotate(PoseStack poseStack, Axis axis, float degrees) {
        //? if >=26.3 {
        /*poseStack.rotateDegrees(axis, degrees);
        *///?} else {
        poseStack.mulPose(axis.rotationDegrees(degrees));
        //?}
    }

    private static void turn(PoseStack poseStack, Direction facing) {
        poseStack.translate(0.5F, 0, 0.5F);
        rotate(poseStack, Axis.YP, 180 - facing.toYRot());
        poseStack.translate(-0.5F, 0, -0.5F);
    }

    private static void layFlat(PoseStack poseStack, float height, float depth, float size, int layer) {
        poseStack.translate(0.5F, height + (layer + 0.5F) * ITEM_THICKNESS * size, depth);
        rotate(poseStack, Axis.YP, 180 + layer * 20);
        rotate(poseStack, Axis.XP, 90);
        poseStack.scale(size, size, size);
    }

    //? if >=26.1 {
    /*private final ItemModelResolver items;

    public CoinPressRenderer(BlockEntityRendererProvider.Context context) {
        items = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CoinPressBlockEntity press, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(press, state, partialTick, camera, breaking);
        state.facing = press.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        state.ingotLayers = layers(press.ingots());
        state.coinLayers = layers(press.coins());
        items.updateForTopItem(state.ingots, press.ingots(), ItemDisplayContext.FIXED, press.getLevel(), null, 0);
        items.updateForTopItem(state.coins, press.coins(), ItemDisplayContext.FIXED, press.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        turn(poseStack, state.facing);
        submit(state.ingots, state.ingotLayers, INGOT_HEIGHT, INGOT_DEPTH, INGOT_SIZE, poseStack, collector, state.lightCoords);
        submit(state.coins, state.coinLayers, COIN_HEIGHT, COIN_DEPTH, COIN_SIZE, poseStack, collector, state.lightCoords);
        poseStack.popPose();
    }

    private static void submit(ItemStackRenderState item, int layers, float height, float depth, float size, PoseStack poseStack, SubmitNodeCollector collector, int light) {
        for (int layer = 0; layer < layers; layer++) {
            poseStack.pushPose();
            layFlat(poseStack, height, depth, size, layer);
            item.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    public static final class State extends BlockEntityRenderState {
        private final ItemStackRenderState ingots = new ItemStackRenderState();
        private final ItemStackRenderState coins = new ItemStackRenderState();
        private Direction facing = Direction.NORTH;
        private int ingotLayers;
        private int coinLayers;
    }
    *///?} else {
    private final ItemRenderer items;

    public CoinPressRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
    }

    @Override
    public void render(CoinPressBlockEntity press, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        turn(poseStack, press.getBlockState().getValue(HorizontalDirectionalBlock.FACING));
        render(press, press.ingots(), INGOT_HEIGHT, INGOT_DEPTH, INGOT_SIZE, poseStack, buffers, light, overlay);
        render(press, press.coins(), COIN_HEIGHT, COIN_DEPTH, COIN_SIZE, poseStack, buffers, light, overlay);
        poseStack.popPose();
    }

    private void render(CoinPressBlockEntity press, ItemStack stack, float height, float depth, float size, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        for (int layer = 0; layer < layers(stack); layer++) {
            poseStack.pushPose();
            layFlat(poseStack, height, depth, size, layer);
            items.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, buffers, press.getLevel(), 0);
            poseStack.popPose();
        }
    }
    //?}
}
