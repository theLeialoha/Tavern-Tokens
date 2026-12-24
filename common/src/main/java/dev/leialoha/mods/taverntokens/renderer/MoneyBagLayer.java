package dev.leialoha.mods.taverntokens.renderer;

import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class MoneyBagLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation BAG_LOCATION = new ResourceLocation(TavernTokens.MOD_ID, "textures/entity/money_bag.png");
    private static final ResourceLocation KNOTS_LOCATION = new ResourceLocation(TavernTokens.MOD_ID, "textures/entity/draw_strings/");
    private final MoneyBagModel<T> moneyBagModel;

    public MoneyBagLayer(RenderLayerParent<T, M> renderLayerParent, EntityModelSet entityModelSet) {
        super(renderLayerParent);

        ModelPart BAG_MODEL_PART = entityModelSet.bakeLayer(MoneyBagModel.BAG_LOCATION);
        ModelPart KNOTS_MODEL_PART = entityModelSet.bakeLayer(MoneyBagModel.KNOTS_LOCATION);

        this.moneyBagModel = new MoneyBagModel<T>(BAG_MODEL_PART, KNOTS_MODEL_PART);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        // ItemStack itemStack = entity.getItemBySlot(EquipmentSlot.CHEST);
        // if (itemStack.is(Items.ELYTRA)) {

        boolean applyGlint = false;

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        this.getParentModel().copyPropertiesTo(this.moneyBagModel);
        this.moneyBagModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        VertexConsumer vertexConsumerBase = ItemRenderer.getArmorFoilBuffer(multiBufferSource, RenderType.armorCutoutNoCull(BAG_LOCATION), false, applyGlint);
        this.moneyBagModel.renderToBuffer(poseStack, vertexConsumerBase, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        renderDrawString(poseStack, multiBufferSource, packedLight, entity, applyGlint, true);
        renderDrawString(poseStack, multiBufferSource, packedLight, entity, applyGlint, false);

        poseStack.popPose();
        // }
    }

    private void renderDrawString(PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, T entity, boolean applyGlint, boolean isLeft) {
        ResourceLocation location = drawStringLocation(entity, true);
        VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(multiBufferSource, RenderType.armorCutoutNoCull(location), false, applyGlint);
        this.moneyBagModel.renderToBufferAlt(isLeft, poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    public ResourceLocation drawStringLocation(T entity, boolean left) {
        UUID uuid = entity.getUUID();

        long least = uuid.getLeastSignificantBits();
        // long most = uuid.getMostSignificantBits();

        int value1 = (int) (least >>> 32);
        int value2 = (int) least;
        // int value3 = (int) (most >>> 32);
        // int value4 = (int) most;


        int out = Math.abs((left ? value1 : value2) % 4) << 1;
        String id = String.format("%02d.png", out);

        return KNOTS_LOCATION.withSuffix(id);

        // entity.getUUID()
    }

}
