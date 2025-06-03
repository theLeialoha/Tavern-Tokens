package com.traverse.taverntokens.renderer;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.traverse.taverntokens.TavernTokens;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class MoneyBagModel<T extends LivingEntity> extends AgeableListModel<T> {
    public static final ModelLayerLocation BAG_LOCATION = new ModelLayerLocation(new ResourceLocation(TavernTokens.MOD_ID, "money_bag"), "main");
    public static final ModelLayerLocation KNOTS_LOCATION = new ModelLayerLocation(new ResourceLocation(TavernTokens.MOD_ID, "money_bag"), "knots");

    private final ModelPart money_bag;
    private final ModelPart base;
    private final ModelPart lid;
    private final ModelPart lock;

    private final ModelPart knots;
    private final ModelPart leftKnot;
    private final ModelPart rightKnot;

    public MoneyBagModel(ModelPart bagRoot, ModelPart knotsRoot) {
        this.money_bag = bagRoot.getChild("money_bag");
        this.base = this.money_bag.getChild("base");
        this.lid = this.base.getChild("lid");
        this.lock = this.lid.getChild("lock");

        this.knots = knotsRoot.getChild("knots");
        this.leftKnot = this.knots.getChild("left_knot");
        this.rightKnot = this.knots.getChild("right_knot");
    }

    public static LayerDefinition createBagLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition money_bag = partdefinition.addOrReplaceChild("money_bag", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition base = money_bag.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, 0.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));
        PartDefinition lid = base.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 5).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -3.0F, 0.0F, -0.2618F, 0.0F, 0.0F));
        PartDefinition lock = lid.addOrReplaceChild("lock", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 0.0F));
        lock.addOrReplaceChild("lock_nub", CubeListBuilder.create().texOffs(12, 0).addBox(-2.5F, -1.25F, 0.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 1.0F, 0.0F, 0.3927F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
    }

    public static LayerDefinition createKnotsLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition knots = partdefinition.addOrReplaceChild("knots", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition left_knot = knots.addOrReplaceChild("left_knot", CubeListBuilder.create(), PartPose.offset(-2.0F, -3.0F, 0.0F));
        left_knot.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(-4, 4).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(1.5F, -0.125F, 0.75F));
        PartDefinition right_knot = knots.addOrReplaceChild("right_knot", CubeListBuilder.create(), PartPose.offset(-2.0F, -3.0F, 0.0F));
        right_knot.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(-4, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.5F, -0.125F, 0.75F));

        return LayerDefinition.create(meshdefinition, 8, 8);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of( this.base, this.lid, this.lock, this.knots, this.rightKnot, this.leftKnot );
    }

    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.rightKnot.xScale = this.leftKnot.xScale = 2.0f / 3.0f;
        this.rightKnot.zScale = this.leftKnot.zScale = 3.0f / 4.0f;
        
        float yOffset = 10.0f;
        float zOffset = -6.0f;
        float xRot = 0.0F;
        
        if (entity.isCrouching()) {
            xRot += 25.0f;
            yOffset += 4.0F;
            zOffset += 5.0f;
        }

        ItemStack itemStack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (itemStack.getItem() instanceof ArmorItem armor) {
            if (armor.getType().equals(ArmorItem.Type.CHESTPLATE)) {
                zOffset -= 1.0F;
            }
        }

        float verticalMotion = (float) Math.min(entity.getDeltaMovement().y, 0);
        if (verticalMotion < -1.48f) verticalMotion = -1.48f;

        if (verticalMotion < this.leftKnot.zRot) this.leftKnot.zRot = verticalMotion;
        else this.leftKnot.zRot = (this.leftKnot.zRot * 0.9f) + (verticalMotion * 0.1f);

        this.lid.xRot = this.leftKnot.zRot * 2;

        this.knots.xRot = this.base.xRot = (float) Math.toRadians(xRot);
        this.knots.y = this.base.y = yOffset;
        this.knots.z = this.base.z = zOffset;

        this.rightKnot.zRot = -this.leftKnot.zRot;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        base.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public void renderToBufferAlt(boolean isLeft, PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.leftKnot.visible = isLeft;
        this.rightKnot.visible = !isLeft;

        this.knots.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

}