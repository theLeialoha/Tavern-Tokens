package dev.leialoha.mods.taverntokens.mixin.client.models;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.leialoha.mods.taverntokens.renderer.MoneyBagLayer;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
//? if >=26.1 {
/*import dev.leialoha.mods.taverntokens.renderer.MoneyBagRenderState;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

@Mixin(AvatarRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, AvatarRenderState, PlayerModel> {

    public PlayerRendererMixin(Context context, PlayerModel model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void addMoneyBag(Context context, boolean slim, CallbackInfo ci) {
        addLayer(new MoneyBagLayer(this, context.getModelSet()));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void extractMoneyBag(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        float fallMotion = (float) Math.max(-1.48, Math.min(avatar.getDeltaMovement().y, 0));
        ((MoneyBagRenderState) state).tavernTokens$setMoneyBag(avatar.getUUID(), fallMotion);
    }
}
*///?} else {
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public PlayerRendererMixin(Context context, PlayerModel<AbstractClientPlayer> entityModel, float f) {
        super(context, entityModel, f);
    }

    @SuppressWarnings({ "rawtypes" })
    @Inject(method = "<init>", at = @At("TAIL"))
    private void playerRenderer$injectModRenderers(Context context, boolean bl, CallbackInfo ci) {
        PlayerRenderer that = (PlayerRenderer) (Object) this;

        addLayer(new MoneyBagLayer(that, context.getModelSet()));
    }

}
//?}
