package dev.leialoha.mods.taverntokens.mixin.client.models;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.google.common.collect.ImmutableMap.Builder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.leialoha.mods.taverntokens.renderer.MoneyBagModel;

import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

@Mixin(LayerDefinitions.class)
public class LayerDefinitionsMixin {
    
    @WrapOperation(
        method = "createRoots",
        at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap;builder()Lcom/google/common/collect/ImmutableMap$Builder;")
    )
    private static Builder<ModelLayerLocation, LayerDefinition> createRoots$injectModLayers(Operation<Builder<ModelLayerLocation, LayerDefinition>> original) {
        Builder<ModelLayerLocation, LayerDefinition> builder = original.call();

        builder.put(MoneyBagModel.BAG_LOCATION, MoneyBagModel.createBagLayer());
        builder.put(MoneyBagModel.KNOTS_LOCATION, MoneyBagModel.createKnotsLayer());

        return builder;
    }

}
