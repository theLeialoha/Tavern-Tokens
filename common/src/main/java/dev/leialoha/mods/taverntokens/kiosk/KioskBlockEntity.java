package dev.leialoha.mods.taverntokens.kiosk;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.item.BagItem;
import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;
import dev.leialoha.mods.taverntokens.registry.ModItems;
import dev.leialoha.mods.taverntokens.utils.Nbt;
import dev.leialoha.mods.taverntokens.utils.Players;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import net.minecraft.core.BlockPos;
//? if >=26.4 {
/*import net.minecraft.core.HolderGetter;
*///?} elif >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}

public class KioskBlockEntity extends BlockEntity {

    public static final int PRICE_CHANGE_TICKS = 20;
    public static final int CLICK_TICKS = 6;
    private static final String DATA = "Kiosk";

    private final Map<Item, Long> coins = new LinkedHashMap<>();
    private final Set<SaleListener> listeners = new CopyOnWriteArraySet<>();
    private final Map<Player, Long> lastUses = new WeakHashMap<>();
    private String owner = "";
    private String ownerName = "";
    private Item priceCoin;
    private long price;
    private boolean computersAllowed;
    private int pulses;
    private long lockedUntil;

    public KioskBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WALLET_KIOSK.get(), pos, state);
    }

    public Component title() {
        return ownerName.isEmpty() ? Component.translatable("block.taverntokens.wallet_kiosk")
            : Component.translatable("screen.taverntokens.wallet_kiosk", ownerName);
    }

    public String ownerName() {
        return ownerName;
    }

    public void setOwner(Player player) {
        owner = player.getStringUUID();
        ownerName = player.getName().getString();
        setChanged();
    }

    public boolean isOwner(Player player) {
        return player.getStringUUID().equals(owner);
    }

    public boolean isManagedBy(Player player) {
        return isOwner(player) || Players.isAdmin(player);
    }

    public Item priceCoin() {
        return priceCoin;
    }

    public long price() {
        return price;
    }

    public void setPrice(Item coin, long amount) {
        Item newCoin = amount > 0 ? coin : null;
        long newPrice = newCoin == null ? 0 : amount;
        if (newCoin == priceCoin && newPrice == price) return;
        priceCoin = newCoin;
        price = newPrice;
        setChanged();
        if (level == null) return;
        lockedUntil = level.getGameTime() + PRICE_CHANGE_TICKS;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public boolean areComputersAllowed() {
        return computersAllowed;
    }

    public void setComputersAllowed(boolean allowed) {
        computersAllowed = allowed;
        setChanged();
    }

    public Map<Item, Long> coins() {
        return Collections.unmodifiableMap(coins);
    }

    public void addListener(SaleListener listener) {
        listeners.add(listener);
    }

    public void removeListener(SaleListener listener) {
        listeners.remove(listener);
    }

    public boolean isPriceNew() {
        return level != null && level.getGameTime() < lockedUntil;
    }

    public void use(ServerPlayer player) {
        if (player.isSecondaryUseActive() && isManagedBy(player)) {
            player.openMenu(new SimpleMenuProvider((windowId, inventory, user) -> new KioskMenu(windowId, inventory, this), title()));
            return;
        }
        Long lastUse = lastUses.put(player, level.getGameTime());
        if (lastUse == null || level.getGameTime() - lastUse > CLICK_TICKS) Players.notify(player, buy(player));
    }

    private Component buy(ServerPlayer buyer) {
        if (price <= 0) return message(isManagedBy(buyer) ? "set_price" : "closed");
        if (isPriceNew()) return message("price_changed");
        Component coin = new ItemStack(priceCoin).getHoverName();
        if (sell(buyer)) return message("paid", Currencies.exact(price), coin);
        return message("too_expensive", Currencies.exact(price), coin, Currencies.exact(Wallet.of(buyer).count(priceCoin)));
    }

    private static Component message(String name, Object... values) {
        return Component.translatable("block.taverntokens.wallet_kiosk." + name, values);
    }

    public boolean sell(ServerPlayer buyer) {
        if (price <= 0 || isPriceNew()) return false;
        long stored = coins.getOrDefault(priceCoin, 0L);
        if (stored > Long.MAX_VALUE - price || !Wallet.of(buyer).withdraw(priceCoin, price)) return false;
        coins.put(priceCoin, stored + price);
        pulse();
        level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5F, 1.2F);
        listeners.forEach(listener -> listener.onSale(buyer.getName().getString(), priceCoin, price));
        return true;
    }

    public void collect(ServerPlayer player) {
        Wallet wallet = Wallet.of(player);
        coins.replaceAll((coin, amount) -> amount - wallet.deposit(coin, amount));
        coins.values().removeIf(amount -> amount <= 0);
        setChanged();
    }

    public void pulse() {
        pulses++;
        setChanged();
        Block block = getBlockState().getBlock();
        if (!level.getBlockTicks().hasScheduledTick(worldPosition, block)) level.scheduleTick(worldPosition, block, 1);
    }

    public boolean hasPulses() {
        return pulses > 0;
    }

    public boolean takePulse() {
        if (pulses <= 0) return false;
        pulses--;
        setChanged();
        return true;
    }

    public void dropCoins() {
        if (level == null || level.isClientSide() || coins.isEmpty()) return;
        ItemStack bag = newBag();
        for (Map.Entry<Item, Long> entry : coins.entrySet()) {
            if (!BagItem.fits(bag, entry.getKey(), entry.getValue(), level.registryAccess())) {
                Block.popResource(level, worldPosition, bag);
                bag = newBag();
            }
            BagItem.fill(bag, entry.getKey(), entry.getValue(), level.registryAccess());
        }
        Block.popResource(level, worldPosition, bag);
        coins.clear();
    }

    private static ItemStack newBag() {
        ItemStack bag = new ItemStack(ModItems.MONEY_BAG.get());
        BagItem.makeShadowed(bag, true);
        return bag;
    }

    private CompoundTag writeShown() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Owner", owner);
        tag.putString("OwnerName", ownerName);
        if (priceCoin != null) tag.putString("PriceCoin", Currencies.id(priceCoin));
        tag.putLong("Price", price);
        return tag;
    }

    private CompoundTag write() {
        CompoundTag tag = writeShown();
        tag.putInt("ComputersAllowed", computersAllowed ? 1 : 0);
        tag.putInt("Pulses", pulses);
        ListTag stored = new ListTag();
        coins.forEach((coin, amount) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("id", Currencies.id(coin));
            entry.putLong("Count", amount);
            stored.add(entry);
        });
        tag.put("Coins", stored);
        return tag;
    }

    private void read(CompoundTag tag) {
        owner = Nbt.getString(tag, "Owner");
        ownerName = Nbt.getString(tag, "OwnerName");
        priceCoin = Currencies.find(Nbt.getString(tag, "PriceCoin"));
        price = priceCoin == null ? 0 : Math.max(0, Nbt.getLong(tag, "Price"));
        computersAllowed = Nbt.getInt(tag, "ComputersAllowed", 0) != 0;
        pulses = Nbt.getInt(tag, "Pulses", 0);
        coins.clear();
        ListTag stored = Nbt.getList(tag, "Coins");
        for (int index = 0; index < stored.size(); index++) {
            CompoundTag entry = Nbt.getCompound(stored, index);
            Item coin = Currencies.find(Nbt.getString(entry, "id"));
            long amount = Nbt.getLong(entry, "Count");
            if (coin != null && amount > 0) coins.put(coin, amount);
        }
    }

    //? if >=26.1 {
    /*@Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(DATA, CompoundTag.CODEC, write());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read(DATA, CompoundTag.CODEC).ifPresent(this::read);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropCoins();
        super.preRemoveSideEffects(pos, state);
    }
    *///?} elif >=1.21 {
    /*@Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(DATA, write());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        read(Nbt.getCompound(tag, DATA));
    }
    *///?} else {
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put(DATA, write());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        read(Nbt.getCompound(tag, DATA));
    }
    //?}

    @Override
    //? if >=26.4 {
    /*public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
    *///?} elif >=1.21 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    *///?} else {
    public CompoundTag getUpdateTag() {
    //?}
        CompoundTag tag = new CompoundTag();
        tag.put(DATA, writeShown());
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
