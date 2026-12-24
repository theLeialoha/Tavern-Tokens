package dev.leialoha.mods.taverntokens.mixin.client.models;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.leialoha.mods.taverntokens.renderer.MoneyBagLayer;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;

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
