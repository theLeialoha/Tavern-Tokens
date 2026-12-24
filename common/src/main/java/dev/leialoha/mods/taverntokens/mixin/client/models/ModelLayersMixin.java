package dev.leialoha.mods.taverntokens.mixin.client.models;

import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.leialoha.mods.taverntokens.renderer.MoneyBagModel;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;

@Mixin(ModelLayers.class)
public class ModelLayersMixin {

    @Shadow @Final
    private static Set<ModelLayerLocation> ALL_MODELS;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void clinit$injectModLayers(CallbackInfo ci) {
        registerLocation(MoneyBagModel.BAG_LOCATION);
        registerLocation(MoneyBagModel.KNOTS_LOCATION);
    }

    @Unique
    private static ModelLayerLocation registerLocation(ModelLayerLocation location) {
        if (ALL_MODELS.add(location)) return location;
        throw new IllegalStateException("Duplicate registration for " + location);
    }

}
