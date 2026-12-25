package dev.leialoha.mods.taverntokens.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.registry.ModKeybinds;

import net.minecraft.client.Minecraft;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "handleKeybinds", at = @At(value = "TAIL"))
    private void handleKeybinds$injectModKeybinds(CallbackInfo ci) {
        while (ModKeybinds.OPEN_WALLET.consumeClick()) {
            PacketHandler.requestWallet();
        }
    }

}
