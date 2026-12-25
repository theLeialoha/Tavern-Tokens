package dev.leialoha.mods.taverntokens.renderer;

import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
//? if >=26.1 {
/*import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
*///?} else {
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
//?}

//? if >=26.1 {
/*public class MoneyBagLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
*///?} else {
public class MoneyBagLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
//?}
    private static final ResourceLocation BAG_LOCATION = TavernTokens.id("textures/entity/money_bag.png");
    private static final ResourceLocation KNOTS_LOCATION = TavernTokens.id("textures/entity/draw_strings/");

    //? if >=26.1 {
    /*private final MoneyBagModel bag;
    private final MoneyBagModel knots;

    public MoneyBagLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet models) {
        super(parent);
        this.bag = new MoneyBagModel.Bag(models.bakeLayer(MoneyBagModel.BAG_LOCATION));
        this.knots = new MoneyBagModel.Knots(models.bakeLayer(MoneyBagModel.KNOTS_LOCATION));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state, float yRot, float xRot) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        submit(this.bag, BAG_LOCATION, poseStack, collector, packedLight, state);
        submit(this.knots, drawStringLocation(((MoneyBagRenderState) state).tavernTokens$getOwner()), poseStack, collector, packedLight, state);
        poseStack.popPose();
    }

    private static void submit(MoneyBagModel model, ResourceLocation texture, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state) {
        //? if >=26.3 {
        /^collector.submitModel(model, state, poseStack, model.renderType(texture), packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
        ^///?} else {
        collector.submitModel(model, state, poseStack, model.renderType(texture), packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        //?}
    }
    *///?} else {
    private final MoneyBagModel<T> moneyBagModel;

    public MoneyBagLayer(RenderLayerParent<T, M> parent, EntityModelSet models) {
        super(parent);
        this.moneyBagModel = new MoneyBagModel<>(models.bakeLayer(MoneyBagModel.BAG_LOCATION), models.bakeLayer(MoneyBagModel.KNOTS_LOCATION));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        this.getParentModel().copyPropertiesTo(this.moneyBagModel);
        this.moneyBagModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        VertexConsumer bag = buffers.getBuffer(RenderType.armorCutoutNoCull(BAG_LOCATION));
        //? if >=1.21 {
        /*this.moneyBagModel.renderToBuffer(poseStack, bag, packedLight, OverlayTexture.NO_OVERLAY, -1);
        *///?} else {
        this.moneyBagModel.renderToBuffer(poseStack, bag, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        //?}

        VertexConsumer knots = buffers.getBuffer(RenderType.armorCutoutNoCull(drawStringLocation(entity.getUUID())));
        this.moneyBagModel.renderKnots(poseStack, knots, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
    //?}

    private static ResourceLocation drawStringLocation(UUID owner) {
        int seed = (int) (owner.getLeastSignificantBits() >>> 32);
        return KNOTS_LOCATION.withSuffix(String.format("%02d.png", Math.abs(seed % 4) << 1));
    }
}
