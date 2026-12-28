package dev.leialoha.mods.taverntokens.renderer;

//? if >=26.1 {
/*import java.util.HashMap;
import java.util.Map;
*///?}
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.leialoha.mods.taverntokens.jar.CoinJarBlock;
import dev.leialoha.mods.taverntokens.jar.CoinJarBlockEntity;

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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
//? if >=26.1
//import net.minecraft.world.phys.Vec3;

//? if >=26.1 {
/*public class CoinJarRenderer implements BlockEntityRenderer<CoinJarBlockEntity, CoinJarRenderer.State> {
*///?} else {
public class CoinJarRenderer implements BlockEntityRenderer<CoinJarBlockEntity> {
//?}

    private static final float FLOOR = 1.05F;
    private static final float SIZE = 0.34F;
    private static final float RADIUS = 1.35F;
    private static final List<CoinPile.Resting> RESTING = CoinPile.settle(CoinJarBlockEntity.MAX_SHOWN, RADIUS, SIZE);

    private static List<Item> pile(CoinJarBlockEntity jar) {
        return jar.getBlockState().getBlock() instanceof CoinJarBlock block && block.givesBack() ? jar.pile() : List.of();
    }

    private static void place(PoseStack poseStack, int index) {
        CoinPile.Resting coin = RESTING.get(index % RESTING.size());
        poseStack.translate(0.5F + coin.x() / 16, (FLOOR + coin.y()) / 16, 0.5F + coin.z() / 16);
        Poses.rotate(poseStack, Axis.YP, -coin.direction());
        Poses.rotate(poseStack, Axis.ZP, coin.tilt());
        Poses.rotate(poseStack, Axis.YP, index * 137);
        Poses.rotate(poseStack, Axis.XP, 90);
        poseStack.scale(SIZE, SIZE, SIZE);
    }

    //? if >=26.1 {
    /*private final ItemModelResolver items;

    public CoinJarRenderer(BlockEntityRendererProvider.Context context) {
        items = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CoinJarBlockEntity jar, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(jar, state, partialTick, camera, breaking);
        state.pile = pile(jar);
        state.models.clear();
        for (Item coin : state.pile) {
            if (state.models.containsKey(coin)) continue;
            ItemStackRenderState model = new ItemStackRenderState();
            items.updateForTopItem(model, new ItemStack(coin), ItemDisplayContext.FIXED, jar.getLevel(), null, 0);
            state.models.put(coin, model);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int index = 0; index < state.pile.size(); index++) {
            poseStack.pushPose();
            place(poseStack, index);
            state.models.get(state.pile.get(index)).submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    public static final class State extends BlockEntityRenderState {
        private final Map<Item, ItemStackRenderState> models = new HashMap<>();
        private List<Item> pile = List.of();
    }
    *///?} else {
    private final ItemRenderer items;

    public CoinJarRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
    }

    @Override
    public void render(CoinJarBlockEntity jar, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        List<Item> pile = pile(jar);
        for (int index = 0; index < pile.size(); index++) {
            poseStack.pushPose();
            place(poseStack, index);
            items.renderStatic(new ItemStack(pile.get(index)), ItemDisplayContext.FIXED, light, overlay, poseStack, buffers, jar.getLevel(), 0);
            poseStack.popPose();
        }
    }
    //?}
}
