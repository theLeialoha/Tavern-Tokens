package dev.leialoha.mods.taverntokens.mixin.client.models;

//? if >=26.1 {
/*import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import dev.leialoha.mods.taverntokens.renderer.MoneyBagRenderState;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Util;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements MoneyBagRenderState {

    @Unique
    private UUID tavernTokens$owner = Util.NIL_UUID;

    @Unique
    private float tavernTokens$fallMotion;

    @Override
    public UUID tavernTokens$getOwner() {
        return this.tavernTokens$owner;
    }

    @Override
    public float tavernTokens$getFallMotion() {
        return this.tavernTokens$fallMotion;
    }

    @Override
    public void tavernTokens$setMoneyBag(UUID owner, float fallMotion) {
        this.tavernTokens$owner = owner;
        this.tavernTokens$fallMotion = fallMotion;
    }
}
*///?}
