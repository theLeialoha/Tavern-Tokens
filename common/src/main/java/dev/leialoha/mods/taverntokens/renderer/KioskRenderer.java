package dev.leialoha.mods.taverntokens.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.client.gui.Font;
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
*///?} else {
import net.minecraft.client.renderer.entity.ItemRenderer;
//?}
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
//? if >=26.1
//import net.minecraft.world.phys.Vec3;

//? if >=26.1 {
/*public class KioskRenderer implements BlockEntityRenderer<KioskBlockEntity, KioskRenderer.State> {
*///?} else {
public class KioskRenderer implements BlockEntityRenderer<KioskBlockEntity> {
//?}

    private static final Component CLOSED = Component.translatable("block.taverntokens.wallet_kiosk.no_price");
    private static final int GLOWING = 0xF000F0;
    private static final int GOLD = 0xFFF6CD5C;
    private static final float SCREEN_Y = 11 / 16F;
    private static final float IN_FRONT = -0.002F;
    private static final float COIN_X = 11 / 16F;
    private static final float COIN_SIZE = 4 / 16F;
    private static final float PRICE_X = 6.25F / 16;
    private static final float PRICE_WIDTH = 5.5F / 16;
    private static final float CLOSED_X = 0.5F;
    private static final float CLOSED_WIDTH = 8 / 16F;
    private static final float LARGEST_TEXT = 0.36F / 16;
    private static final float FLAT = 0.01F;

    private static boolean isOpen(KioskBlockEntity kiosk) {
        return kiosk.price() > 0 && kiosk.priceCoin() != null;
    }

    private static Component text(KioskBlockEntity kiosk) {
        return isOpen(kiosk) ? Component.literal(Currencies.exact(kiosk.price())) : CLOSED;
    }

    private static ItemStack coin(KioskBlockEntity kiosk) {
        return isOpen(kiosk) ? new ItemStack(kiosk.priceCoin()) : ItemStack.EMPTY;
    }

    private static void placeCoin(PoseStack poseStack) {
        poseStack.translate(COIN_X, SCREEN_Y, IN_FRONT);
        poseStack.scale(COIN_SIZE, COIN_SIZE, FLAT);
    }

    private static void placeText(PoseStack poseStack, boolean open, int width) {
        float size = Math.min(LARGEST_TEXT, (open ? PRICE_WIDTH : CLOSED_WIDTH) / width);
        poseStack.translate(open ? PRICE_X : CLOSED_X, SCREEN_Y, IN_FRONT);
        Poses.rotate(poseStack, Axis.YP, 180);
        poseStack.scale(size, -size, size);
    }

    //? if >=26.1 {
    /*private final ItemModelResolver items;
    private final Font font;

    public KioskRenderer(BlockEntityRendererProvider.Context context) {
        items = context.itemModelResolver();
        font = context.font();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(KioskBlockEntity kiosk, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(kiosk, state, partialTick, camera, breaking);
        state.facing = kiosk.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        state.open = isOpen(kiosk);
        state.text = text(kiosk);
        items.updateForTopItem(state.coin, coin(kiosk), ItemDisplayContext.FIXED, kiosk.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        Poses.turn(poseStack, state.facing);
        if (state.open) {
            poseStack.pushPose();
            placeCoin(poseStack);
            state.coin.submit(poseStack, collector, GLOWING, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
        int width = font.width(state.text);
        placeText(poseStack, state.open, width);
        collector.submitText(poseStack, -width / 2F, -font.lineHeight / 2F + 1, state.text.getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, GLOWING, GOLD, 0, 0);
        poseStack.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        private final ItemStackRenderState coin = new ItemStackRenderState();
        private Direction facing = Direction.NORTH;
        private Component text = CLOSED;
        private boolean open;
    }
    *///?} else {
    private final ItemRenderer items;
    private final Font font;

    public KioskRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
        font = context.getFont();
    }

    @Override
    public void render(KioskBlockEntity kiosk, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        boolean open = isOpen(kiosk);
        Component text = text(kiosk);
        poseStack.pushPose();
        Poses.turn(poseStack, kiosk.getBlockState().getValue(HorizontalDirectionalBlock.FACING));
        if (open) {
            poseStack.pushPose();
            placeCoin(poseStack);
            items.renderStatic(coin(kiosk), ItemDisplayContext.FIXED, GLOWING, OverlayTexture.NO_OVERLAY, poseStack, buffers, kiosk.getLevel(), 0);
            poseStack.popPose();
        }
        int width = font.width(text);
        placeText(poseStack, open, width);
        font.drawInBatch(text, -width / 2F, -font.lineHeight / 2F + 1, GOLD, false, poseStack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, GLOWING);
        poseStack.popPose();
    }
    //?}
}
