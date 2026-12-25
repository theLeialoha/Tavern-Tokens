package dev.leialoha.mods.taverntokens.renderer;

import java.util.UUID;

public interface MoneyBagRenderState {

    UUID tavernTokens$getOwner();

    float tavernTokens$getFallMotion();

    void tavernTokens$setMoneyBag(UUID owner, float fallMotion);
}
