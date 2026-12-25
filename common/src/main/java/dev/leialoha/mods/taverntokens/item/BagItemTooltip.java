package dev.leialoha.mods.taverntokens.item;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public record BagItemTooltip(ItemStack bag) implements TooltipComponent {}
