package dev.leialoha.mods.taverntokens.renderer;

import dev.leialoha.mods.taverntokens.TavernTokens;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
//? if >=26.1 {
/*import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.tags.ItemTags;
*///?} else {
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
//?}

//? if >=26.1 {
/*public abstract class MoneyBagModel extends EntityModel<AvatarRenderState> {
*///?} else {
public class MoneyBagModel<T extends LivingEntity> extends AgeableListModel<T> {
//?}
    public static final ModelLayerLocation BAG_LOCATION = new ModelLayerLocation(TavernTokens.id("money_bag"), "main");
    public static final ModelLayerLocation KNOTS_LOCATION = new ModelLayerLocation(TavernTokens.id("money_bag"), "knots");

    public static LayerDefinition createBagLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition money_bag = partdefinition.addOrReplaceChild("money_bag", CubeListBuilder.create(), PartPose.offset(2.0F, 24.0F, -1.0F));
        PartDefinition base = money_bag.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, -3.0F, 0.0F));
        PartDefinition lid = base.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 5).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, -0.2618F, 0.0F, 0.0F));
        lid.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(12, 0).addBox(-2.5F, -1.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 2.75F, 0.75F, 0.2618F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
    }

    public static LayerDefinition createKnotsLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition knots = partdefinition.addOrReplaceChild("knots", CubeListBuilder.create(), PartPose.offset(-6.0F, 20.975F, -1.0F));
        knots.addOrReplaceChild("right_knot", CubeListBuilder.create().texOffs(-4, 0).addBox(-3.0F, 0.0F, -2.5F, 3.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, 0.0F, 1.0F));
        knots.addOrReplaceChild("left_knot", CubeListBuilder.create().texOffs(-4, 4).addBox(0.0F, 0.0F, -2.5F, 3.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, 0.0F, 1.0F));

        return LayerDefinition.create(meshdefinition, 8, 8);
    }

    //? if >=26.1 {
    /*private MoneyBagModel(ModelPart root) {
        super(root, RenderTypes::armorCutoutNoCull);
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        float zOffset = -6.0F;
        if (state.isCrouching) zOffset += 3.0F;
        if (state.chestEquipment.is(ItemTags.CHEST_ARMOR) || state.legsEquipment.is(ItemTags.LEG_ARMOR)) zOffset -= 1.0F;

        this.root.y = state.isCrouching ? 12.0F : 8.0F;
        this.root.z = zOffset;
        this.root.xRot = state.isCrouching ? (float) Math.toRadians(15.0) : 0.0F;
    }

    private static float swing(float current, AvatarRenderState state) {
        float motion = ((MoneyBagRenderState) state).tavernTokens$getFallMotion();
        return motion < current ? motion : current * 0.9F + motion * 0.1F;
    }

    public static final class Bag extends MoneyBagModel {
        private final ModelPart lid;

        public Bag(ModelPart bagRoot) {
            super(bagRoot.getChild("money_bag").getChild("base"));
            this.lid = this.root.getChild("lid");
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            super.setupAnim(state);
            this.lid.xRot = swing(this.lid.xRot / 2, state) * 2;
        }
    }

    public static final class Knots extends MoneyBagModel {
        private final ModelPart left;
        private final ModelPart right;

        public Knots(ModelPart knotsRoot) {
            super(knotsRoot.getChild("knots"));
            this.left = this.root.getChild("left_knot");
            this.right = this.root.getChild("right_knot");
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            super.setupAnim(state);
            this.root.xScale = 2.0F / 3.0F;
            this.root.zScale = 3.0F / 4.0F;
            this.left.zRot = swing(this.left.zRot, state);
            this.right.zRot = -this.left.zRot;
        }
    }
    *///?} else {
    private final ModelPart money_bag;
    private final ModelPart base;
    private final ModelPart lid;

    private final ModelPart knots;
    private final ModelPart leftKnot;
    private final ModelPart rightKnot;

    public MoneyBagModel(ModelPart bagRoot, ModelPart knotsRoot) {
        this.money_bag = bagRoot.getChild("money_bag");
        this.base = this.money_bag.getChild("base");
        this.lid = this.base.getChild("lid");

        this.knots = knotsRoot.getChild("knots");
        this.leftKnot = this.knots.getChild("left_knot");
        this.rightKnot = this.knots.getChild("right_knot");
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of( this.base, this.knots );
    }

    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.knots.xScale = 2.0f / 3.0f;
        this.knots.zScale = 3.0f / 4.0f;
        
        float yOffset = 8.0f;
        float zOffset = -6.0f;
        float xRot = 0.0F;
        
        if (entity.isCrouching()) {
            xRot += 15.0f;
            yOffset += 4.0F;
            zOffset += 3.0f;
        }

        ItemStack chestItemStack = entity.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack legsItemStack = entity.getItemBySlot(EquipmentSlot.LEGS);

        if (chestItemStack.getItem() instanceof ArmorItem chestArmor
            && chestArmor.getType().equals(ArmorItem.Type.CHESTPLATE)) {
                zOffset -= 1.0F;
        } else if (legsItemStack.getItem() instanceof ArmorItem legsArmor
            && legsArmor.getType().equals(ArmorItem.Type.LEGGINGS)) {
                zOffset -= 1.0F;
        }

        float verticalMotion = (float) Math.min(entity.getDeltaMovement().y, 0);
        if (verticalMotion < -1.48f) verticalMotion = -1.48f;

        if (verticalMotion < this.leftKnot.zRot) this.leftKnot.zRot = verticalMotion;
        else this.leftKnot.zRot = (this.leftKnot.zRot * 0.9f) + (verticalMotion * 0.1f);

        this.rightKnot.zRot = -this.leftKnot.zRot;
        this.lid.xRot = this.leftKnot.zRot * 2;

        this.knots.xRot = this.base.xRot = (float) Math.toRadians(xRot);

        this.knots.y = this.base.y = yOffset;
        this.knots.z = this.base.z = zOffset;
    }

    //? if >=1.21 {
    /*@Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        base.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    public void renderKnots(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay) {
        knots.render(poseStack, vertexConsumer, packedLight, packedOverlay, -1);
    }
    *///?} else {
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        base.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public void renderKnots(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay) {
        knots.render(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }
    //?}
    //?}
}
