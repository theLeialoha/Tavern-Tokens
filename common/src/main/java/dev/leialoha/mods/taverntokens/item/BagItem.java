package dev.leialoha.mods.taverntokens.item;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.utils.Nbt;
import dev.leialoha.mods.taverntokens.wallet.Currencies;
import dev.leialoha.mods.taverntokens.wallet.WalletInventory;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
//? if >=1.21
//import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
//? if >=26.1 {
/*import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.TooltipDisplay;
*///?} else {
import net.minecraft.world.InteractionResultHolder;
//?}
//? if >=1.21
//import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class BagItem extends Item {

    // Amount of inventory in the wallet
    private static final int MAX_INSERT_AMOUNT = 6 * 4;

    public BagItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    //? if >=26.1 {
    /*public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (isFillable(itemStack) && !hasContents(itemStack)) {
            openMenu(player, interactionHand);
            return InteractionResult.SUCCESS;
        }
        if (!openContents(itemStack, player)) return InteractionResult.FAIL;
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
    *///?} else {
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);

        if (isFillable(itemStack) && !hasContents(itemStack)) {
            openMenu(player, interactionHand);
            return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
        }

        if (openContents(itemStack, player)) {
            // this.playDropContentsSound(player);
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
        } else {
            return InteractionResultHolder.fail(itemStack);
        }
    }
    //?}

    private static void openMenu(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer owner)
            owner.openMenu(new SimpleMenuProvider((windowId, inventory, user) -> new BagMenu(windowId, owner, hand), owner.getItemInHand(hand).getHoverName()));
    }

    private static CompoundTag readData(ItemStack itemStack) {
        //? if >=1.21 {
        /*return itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        *///?} else {
        return itemStack.getTag() == null ? new CompoundTag() : itemStack.getTag().copy();
        //?}
    }

    private static void writeData(ItemStack itemStack, CompoundTag data) {
        //? if >=1.21 {
        /*CustomData.set(DataComponents.CUSTOM_DATA, itemStack, data);
        *///?} else {
        itemStack.setTag(data.isEmpty() ? null : data);
        //?}
    }

    private static boolean openContents(ItemStack itemStack, Player player) {
        WalletInventory inv = ((PlayerWithBagInventory) player).getWalletInventory();
        CompoundTag compoundTag = readData(itemStack);
        if (!compoundTag.contains("Items")) return false;
        if (!(player instanceof ServerPlayer)) return true;

        HolderLookup.Provider registries = player.level().registryAccess();
        List<WalletItemStack> contents = getContents(itemStack, registries);
        contents.forEach(inv::addWalletStack);
        inv.setChanged();
        writeContents(itemStack, contents, registries);
        return true;
    }

    private static void writeContents(ItemStack itemStack, List<WalletItemStack> contents, HolderLookup.Provider registries) {
        ListTag items = new ListTag();
        for (WalletItemStack stack : contents) {
            if (!stack.isEmpty()) items.add(stack.write(registries));
        }
        CompoundTag compoundTag = readData(itemStack);
        if (items.isEmpty()) compoundTag.remove("Items");
        else compoundTag.put("Items", items);
        writeData(itemStack, compoundTag);

        if (compoundTag.contains("shadowed") && items.isEmpty()) itemStack.setCount(0);
    }

    public static long count(ItemStack itemStack, Item coin, HolderLookup.Provider registries) {
        if (!(itemStack.getItem() instanceof BagItem)) return 0;
        long total = 0;
        for (WalletItemStack stack : getContents(itemStack, registries)) {
            if (isPlain(stack, coin)) total += Math.min(Long.MAX_VALUE - total, stack.getLongCount());
        }
        return total;
    }

    public static long take(ItemStack itemStack, Item coin, long amount, HolderLookup.Provider registries) {
        if (amount <= 0 || count(itemStack, coin, registries) == 0) return 0;
        List<WalletItemStack> contents = getContents(itemStack, registries);
        long remaining = amount;
        for (WalletItemStack stack : contents) {
            if (!isPlain(stack, coin)) continue;
            long moved = Math.min(remaining, stack.getLongCount());
            stack.shrink(moved);
            remaining -= moved;
        }
        writeContents(itemStack, contents, registries);
        return amount - remaining;
    }

    private static boolean isPlain(WalletItemStack stack, Item coin) {
        return !stack.isEmpty() && stack.is(coin) && !stack.hasData();
    }

    public static void makeShadowed(ItemStack itemStack, boolean shadow) {
        if (itemStack.isEmpty())
            return;
        if (!(itemStack.getItem() instanceof BagItem))
            return;

        CompoundTag compoundTag = readData(itemStack);
        compoundTag.putByte("shadowed", (byte) (shadow ? 1 : 0));
        writeData(itemStack, compoundTag);
    }

    public static byte isShadowed(ItemStack itemStack) {
        return (byte) Nbt.getInt(readData(itemStack), "shadowed", 0);
    }

    public static boolean isFillable(ItemStack itemStack) {
        return itemStack.getItem() instanceof BagItem && !readData(itemStack).contains("shadowed");
    }

    public static boolean fits(ItemStack itemStack, Item coin, long amount, HolderLookup.Provider registries) {
        NonNullList<WalletItemStack> contents = getContents(itemStack, registries);
        WalletItemStack added = new WalletItemStack(coin, amount);
        for (WalletItemStack current : contents) {
            if (current.is(coin) && current.canCombine(added)) return current.getLongCount() <= Long.MAX_VALUE - amount;
        }
        return contents.size() < MAX_INSERT_AMOUNT;
    }

    public static void fill(ItemStack itemStack, Item coin, long amount, HolderLookup.Provider registries) {
        addWalletItemStack(itemStack, new WalletItemStack(coin, amount), registries);
    }

    public static boolean hasContents(ItemStack itemStack) {
        return !Nbt.getList(readData(itemStack), "Items").isEmpty();
    }

    public static boolean addWalletItemStack(ItemStack itemStack, WalletItemStack itemToInsert, HolderLookup.Provider registries) {
        if (itemStack.isEmpty())
            return false;
        if (!(itemStack.getItem() instanceof BagItem))
            return false;
        if (itemToInsert.isEmpty())
            return false;
        if (!Currencies.isCurrency(itemToInsert.getItem()))
            return false;

        long prevStackSize = itemToInsert.getLongCount();
        NonNullList<WalletItemStack> contents = getContents(itemStack, registries);

        for (WalletItemStack current : contents) {
            if (itemToInsert.isEmpty()) break;
            if (!current.is(itemToInsert.getItem()) || !current.canCombine(itemToInsert)) continue;
            long amountToMove = Math.min(Long.MAX_VALUE - current.getLongCount(), itemToInsert.getLongCount());
            current.grow(amountToMove);
            itemToInsert.shrink(amountToMove);
        }

        if (!itemToInsert.isEmpty() && contents.size() < MAX_INSERT_AMOUNT) contents.add(itemToInsert.copy());

        ListTag items = new ListTag();
        for (WalletItemStack stack : contents) items.add(stack.write(registries));
        CompoundTag compoundTag = readData(itemStack);
        compoundTag.put("Items", items);
        writeData(itemStack, compoundTag);

        return itemToInsert.isEmpty() || prevStackSize < itemToInsert.getLongCount();
    }

    public static NonNullList<WalletItemStack> getContents(ItemStack itemStack, HolderLookup.Provider registries) {
        NonNullList<WalletItemStack> contents = NonNullList.create();
        ListTag items = Nbt.getList(readData(itemStack), "Items");
        for (int i = 0; i < items.size(); i++) contents.add(WalletItemStack.of(Nbt.getCompound(items, i), registries));
        return contents;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack itemStack) {
        return Optional.of(new BagItemTooltip(itemStack));
    }

    @Override
    //? if >=26.1 {
    /*public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag tooltipFlag) {
    *///?} elif >=1.21 {
    /*public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> list, TooltipFlag tooltipFlag) {
        Consumer<Component> lines = list::add;
    *///?} else {
    public void appendHoverText(ItemStack itemStack, Level level, List<Component> list, TooltipFlag tooltipFlag) {
        Consumer<Component> lines = list::add;
    //?}
        String hint = hasContents(itemStack) ? "consume" : isFillable(itemStack) ? "fill" : null;
        if (hint != null)
            lines.accept(Component.translatable(TavernTokens.getTranslationKey("item", "money_bag", hint))
                    .withStyle(ChatFormatting.GRAY));
    }

    private void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private void playDropContentsSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }
}
