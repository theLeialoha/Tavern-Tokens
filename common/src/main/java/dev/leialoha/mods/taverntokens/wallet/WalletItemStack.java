package dev.leialoha.mods.taverntokens.wallet;

import java.util.List;
import java.util.Objects;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.interfaces.WalletItemStackInterface;
import dev.leialoha.mods.taverntokens.utils.Nbt;

//? if >=1.21 {
/*import com.mojang.serialization.Dynamic;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
*///?}
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.RegistryAccess.RegistryEntry;
import net.minecraft.resources.ResourceLocation;

public class WalletItemStack extends ItemStack implements WalletItemStackInterface {

    //? if >=1.21
    //private static final int LEGACY_DATA_VERSION = 3465;

    private final Item walletItem;
    private long count;
    public static final WalletItemStack EMPTY = new WalletItemStack(ItemStack.EMPTY);

    private WalletItemStack(ItemStack item) {
        this(item.getItem(), item.getCount());
        this.copyData(item);
    }

    public WalletItemStack(ItemLike item) {
        this(item, 1);
    }

    public WalletItemStack(RegistryEntry<Item> entry) {
        this((ItemLike) entry.value(), 1);
    }

    public WalletItemStack(RegistryEntry<Item> itemEntry, long count) {
        this((ItemLike) itemEntry.value(), count);
    }

    public WalletItemStack(ItemLike item, long count) {
        super(item, 1);
        this.walletItem = item.asItem();
        this.count = count;
    }

    private WalletItemStack(CompoundTag nbt, HolderLookup.Provider registries) {
        this(findItem(Nbt.getString(nbt, "id")), Nbt.getLong(nbt, "Count"));
        this.readData(nbt, registries);
        if (this.isDamageableItem()) {
            this.setDamageValue(this.getDamageValue());
        }
    }

    private static Item findItem(String id) {
        //? if >=26.1 {
        /*return BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(id));
        *///?} elif >=1.21 {
        /*return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        *///?} else {
        return BuiltInRegistries.ITEM.get(new ResourceLocation(id));
        //?}
    }

    //? if >=1.21 {
    /*private void readData(CompoundTag nbt, HolderLookup.Provider registries) {
        boolean legacy = nbt.contains("tag");
        if (!legacy && !nbt.contains("components")) return;

        CompoundTag stack = new CompoundTag();
        stack.putString("id", Nbt.getString(nbt, "id"));
        if (legacy) {
            stack.putByte("Count", (byte) 1);
            stack.put("tag", Nbt.getCompound(nbt, "tag").copy());
        } else {
            stack.putInt("count", 1);
            stack.put("components", Nbt.getCompound(nbt, "components").copy());
        }
        int version = legacy ? LEGACY_DATA_VERSION : Nbt.getInt(nbt, "DataVersion", currentDataVersion());
        Tag upgraded = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, stack), version, currentDataVersion()).getValue();
        if (!(upgraded instanceof CompoundTag compound) || !compound.contains("components")) return;
        DataComponentPatch.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), Nbt.getCompound(compound, "components"))
            .resultOrPartial(error -> TavernTokens.LOGGER.warn("Lost data of a stored item: {}", error))
            .ifPresent(this::applyComponents);
    }

    private static int currentDataVersion() {
        //? if >=26.1 {
        /^return SharedConstants.getCurrentVersion().dataVersion().version();
        ^///?} else {
        return SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        //?}
    }

    private void copyData(ItemStack other) {
        this.applyComponents(other.getComponentsPatch());
    }

    public static boolean hasData(ItemStack stack) {
        return !stack.getComponentsPatch().isEmpty();
    }

    public boolean hasSameData(ItemStack other) {
        return this.getComponentsPatch().equals(other.getComponentsPatch());
    }
    *///?} else {
    private void readData(CompoundTag nbt, HolderLookup.Provider registries) {
        if (nbt.contains("tag", (int) Tag.TAG_COMPOUND)) {
            this.setTag(nbt.getCompound("tag"));
            this.getItem().verifyTagAfterLoad(this.getTag());
        }
    }

    private void copyData(ItemStack other) {
        if (other.getTag() != null) this.setTag(other.getTag().copy());
    }

    public static boolean hasData(ItemStack stack) {
        return stack.hasTag();
    }

    public boolean hasSameData(ItemStack other) {
        return Objects.equals(this.getTag(), other.getTag());
    }
    //?}

    public boolean hasData() {
        return hasData(this);
    }

    public WalletItemStack withoutData() {
        return new WalletItemStack(this.getItem(), this.getLongCount());
    }

    @Override
    public boolean isEmpty() {
        return this == EMPTY || this.walletItem == null || this.walletItem == Items.AIR || this.count <= 0;
    }

    @Deprecated
    @Override
    public ItemStack split(int amount) {
        long i = Math.min(Math.min(amount, this.getLongCount()), 64);
        WalletItemStack itemStack = this.copyWithCount(i);
        this.shrink(i);
        return itemStack.toItemStack();
    }

    public WalletItemStack split(long amount) {
        long i = Math.min(amount, this.getLongCount());
        WalletItemStack itemStack = this.copyWithCount(i);
        this.shrink(i);
        return itemStack;
    }

    public static WalletItemStack fromVanillaItemStack(ItemStack itemStack) {
        return new WalletItemStack(itemStack);
    }

    public static WalletItemStack fromTag(CompoundTag nbt, HolderLookup.Provider registries) {
        try {
            return new WalletItemStack(nbt, registries);
        } catch (RuntimeException runtimeException) {
            TavernTokens.LOGGER.debug("Tried to load invalid item: {}", (Object) nbt, (Object) runtimeException);
            return EMPTY;
        }
    }

    //? if >=1.21 {
    /*@Override
    public CompoundTag write(HolderLookup.Provider registries) {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("id", BuiltInRegistries.ITEM.getKey(this.getItem()).toString());
        nbt.putLong("Count", this.count);
        if (this.hasData()) {
            DataComponentPatch.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.getComponentsPatch())
                .resultOrPartial(error -> TavernTokens.LOGGER.warn("Could not save all data of {}: {}", this.getItem(), error))
                .ifPresent(components -> {
                    nbt.put("components", components);
                    nbt.putInt("DataVersion", currentDataVersion());
                });
        }
        return nbt;
    }
    *///?} else {
    @Override
    public CompoundTag write(HolderLookup.Provider registries) {
        return this.save(new CompoundTag());
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        ResourceLocation resourceLocation = BuiltInRegistries.ITEM.getKey(this.getItem());
        nbt.putString("id", resourceLocation == null ? "minecraft:air" : resourceLocation.toString());
        nbt.putLong("Count", this.count);
        if (this.getTag() != null) {
            nbt.put("tag", (Tag) this.getTag().copy());
        }
        return nbt;
    }
    //?}

    public long getMaxLongStackSize() {
        if (hasData())
            return TavernTokens.CONFIG.maxHeldAmountNBT.get();
        return TavernTokens.CONFIG.maxHeldAmount.get();
    }

    public boolean isStackable() {
        return getMaxLongStackSize() > 1 && (!this.isDamageableItem() || !this.isDamaged());
    }

    @Override
    public WalletItemStack copy() {
        if (this.isEmpty())
            return EMPTY;
        WalletItemStack itemStack = new WalletItemStack((ItemLike) this.getItem(), this.count);
        itemStack.setPopTime(this.getPopTime());
        itemStack.copyData(this);
        return itemStack;
    }

    @Deprecated
    @Override
    public ItemStack copyWithCount(int count) {
        return copyWithCount((long) count);
    }

    public WalletItemStack copyWithCount(long count) {
        if (this.isEmpty()) {
            return EMPTY;
        }
        WalletItemStack itemStack = this.copy();
        itemStack.setCount(count);
        return itemStack;
    }

    @Deprecated
    public static boolean areEqual(ItemStack left, ItemStack right) {
        return areEqual(WalletItemStack.fromVanillaItemStack(left), WalletItemStack.fromVanillaItemStack(right));
    }

    public static boolean areEqual(WalletItemStack left, WalletItemStack right) {
        if (left == right)
            return true;
        if (left.getLongCount() != right.getLongCount())
            return false;
        return WalletItemStack.canCombine(left, right);
    }

    @Deprecated
    public static boolean areItemsEqual(ItemStack left, ItemStack right) {
        return left.is(right.getItem());
    }

    public static boolean areItemsEqual(WalletItemStack left, WalletItemStack right) {
        return left.is(right.getItem());
    }

    public boolean isFull() {
        return getMaxLongStackSize() <= getLongCount();
    }

    @Deprecated
    public static boolean canCombine(ItemStack stack, ItemStack otherStack) {
        return WalletItemStack.canCombine(WalletItemStack.fromVanillaItemStack(stack),
                WalletItemStack.fromVanillaItemStack(otherStack));
    }

    public static boolean canCombine(WalletItemStack stack, WalletItemStack otherStack) {
        if (otherStack.isEmpty())
            return false;
        if (stack.isEmpty())
            return true;

        long stackSize = stack.getLongCount();
        long maxStackSize = stack.getMaxLongStackSize();
        long amountToMax = maxStackSize - stackSize;

        if (amountToMax <= 0)
            return false;

        if (!TavernTokens.CONFIG.allowStripItemsWithNBT.get())
            if (stack.hasData() && otherStack.hasData())
                if (!stack.hasSameData(otherStack))
                    return false;
            else if (stack.hasData() || otherStack.hasData())
                return false;

        if (!stack.is(otherStack.getItem()))
            return false;
        return true;
    }

    public boolean canCombine(ItemStack stack) {
        return this.canCombine(WalletItemStack.fromVanillaItemStack(stack));
    }

    public boolean canCombine(WalletItemStack stack) {
        return WalletItemStack.canCombine(this, stack);
    }

    public static WalletItemStack of(CompoundTag compoundTag, HolderLookup.Provider registries) {
        try {
            return new WalletItemStack(compoundTag, registries);
        } catch (RuntimeException var2) {
            // LOGGER.debug("Tried to load invalid item: {}", compoundTag, var2);
            return EMPTY;
        }
    }

    @Deprecated
    @Override
    public int getCount() {
        return (int) Math.min(getLongCount(), 64);
    }

    public long getLongCount() {
        return this.isEmpty() ? 0 : this.count;
    }

    public String getItemCountShort() {
        List<String> numAbbrv = List.of("", "K", "M", "B", "T", "Qa", "Qi");
        for (int i = 0; i < numAbbrv.size(); i++) {
            double c = Math.floor(this.count / Math.pow(1000L, i));
            if (c < 1000)
                return ((int) c) + numAbbrv.get(i);
        }
        return null;
    }

    @Deprecated
    @Override
    public void setCount(int count) {
        this.count = count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    @Deprecated
    @Override
    public void grow(int amount) {
        this.setCount(this.getLongCount() + amount);
    }

    public void grow(long amount) {
        this.setCount(this.getLongCount() + amount);
    }

    @Deprecated
    @Override
    public void shrink(int amount) {
        this.grow(-amount);
    }

    public void shrink(long amount) {
        this.grow(-amount);
    }

    public ItemStack toItemStack() {
        int count = (int) Math.min(this.getLongCount(), 64);
        ItemStack stack = new ItemStack(this.getItem(), count);
        //? if >=1.21 {
        /*stack.applyComponents(this.getComponentsPatch());
        *///?} else {
        stack.setTag(this.getTag());
        //?}
        return stack;
    }

    @Override
    //? if >=1.21 {
    /*public List<Component> getTooltipLines(Item.TooltipContext context, Player player, TooltipFlag tooltipFlag) {
        List<Component> tooltip = super.getTooltipLines(context, player, tooltipFlag);
    *///?} else {
    public List<Component> getTooltipLines(Player player, TooltipFlag tooltipFlag) {
        List<Component> tooltip = super.getTooltipLines(player, tooltipFlag);
    //?}

        tooltip.add(Component.translatable("tooltip." + TavernTokens.MOD_ID + ".count", getLongCount())
                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xf5d69d)).withItalic(true)));

        return tooltip;
    }
}
