package dev.leialoha.mods.taverntokens.jar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.api.Wallet;
import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;
import dev.leialoha.mods.taverntokens.utils.Nbt;
import dev.leialoha.mods.taverntokens.utils.Players;
import dev.leialoha.mods.taverntokens.wallet.Currencies;
import dev.leialoha.mods.taverntokens.wallet.StoredCoins;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;

import net.minecraft.core.BlockPos;
//? if >=26.4 {
/*import net.minecraft.core.HolderGetter;
*///?} elif >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

public class CoinJarBlockEntity extends BlockEntity {

    public static final int CLICK_TICKS = 6;
    public static final int MAX_SHOWN = 32;
    private static final String DATA = "Coins";

    private final Map<Item, Long> coins = new LinkedHashMap<>();
    private Player lastUser;
    private long lastUse;
    private boolean lastAdded;

    public CoinJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COIN_JAR.get(), pos, state);
    }

    public Map<Item, Long> coins() {
        return Collections.unmodifiableMap(coins);
    }

    private boolean givesBack() {
        return getBlockState().getBlock() instanceof CoinJarBlock jar && jar.givesBack();
    }

    public long limit() {
        return givesBack() ? TavernTokens.CONFIG.tipJarLimit.get() : TavernTokens.CONFIG.piggyBankLimit.get();
    }

    private boolean isFull() {
        long room = limit();
        for (long amount : coins.values()) {
            if (amount >= room) return true;
            room -= amount;
        }
        return false;
    }

    public void use(Player player) {
        ItemStack held = player.getMainHandItem();
        boolean adds = Currencies.isCoin(held.getItem()) && !WalletItemStack.hasData(held);
        boolean stillClicking = player == lastUser && level.getGameTime() - lastUse <= CLICK_TICKS;
        boolean ignored = stillClicking && !(lastAdded && adds);
        lastUser = player;
        lastUse = level.getGameTime();
        if (ignored) return;
        lastAdded = adds;
        if (adds) {
            if (isFull()) Players.notify(player, Component.translatable("block.taverntokens.coin_jar.full", limit()));
            else add(held);
            return;
        }
        if (held.isEmpty() && givesBack() && take(player)) return;
        Players.notify(player, Component.translatable(getBlockState().getBlock().getDescriptionId() + ".hint"));
    }

    private void add(ItemStack held) {
        long stored = coins.getOrDefault(held.getItem(), 0L);
        coins.remove(held.getItem());
        coins.put(held.getItem(), stored + 1);
        held.shrink(1);
        changed(1.6F);
    }

    private boolean take(Player player) {
        if (coins.isEmpty()) return false;
        Item coin = List.copyOf(coins.keySet()).get(coins.size() - 1);
        ItemStack taken = new ItemStack(coin);
        long stored = coins.get(coin);
        taken.setCount((int) Math.min(stored, taken.getMaxStackSize()));
        if (stored > taken.getCount()) coins.put(coin, stored - taken.getCount());
        else coins.remove(coin);
        player.getInventory().add(taken);
        if (!taken.isEmpty()) Block.popResource(level, worldPosition, taken);
        changed(1.2F);
        return true;
    }

    private void changed(float pitch) {
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.3F, pitch);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public void collect(ServerPlayer player) {
        if (coins.isEmpty() || level.getServer().getPlayerList().getPlayer(player.getUUID()) != player) return;
        long collected = 0;
        for (Map.Entry<Item, Long> entry : new LinkedHashMap<>(coins).entrySet()) {
            long moved = Wallet.of(player).deposit(entry.getKey(), entry.getValue());
            collected += moved;
            if (moved == entry.getValue()) coins.remove(entry.getKey());
            else coins.put(entry.getKey(), entry.getValue() - moved);
        }
        if (collected == 0) return;
        changed(1.2F);
        Players.notify(player, Component.translatable("block.taverntokens.coin_jar.collected", collected));
    }

    public void dropCoins() {
        if (level != null && !level.isClientSide()) StoredCoins.drop(level, worldPosition, coins);
    }

    public List<Item> pile() {
        double total = coins.values().stream().mapToDouble(Long::doubleValue).sum();
        int shown = (int) Math.min(MAX_SHOWN, total);
        List<Item> pile = new ArrayList<>();
        double passed = 0;
        for (Map.Entry<Item, Long> entry : coins.entrySet()) {
            passed += entry.getValue();
            while (pile.size() < shown && (pile.size() + 0.5) * total / shown < passed) pile.add(entry.getKey());
        }
        return pile;
    }

    private void read(CompoundTag tag) {
        StoredCoins.read(coins, Nbt.getList(tag, DATA));
    }

    private CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.put(DATA, StoredCoins.write(coins));
        return tag;
    }

    //? if >=26.1 {
    /*@Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Jar", CompoundTag.CODEC, write());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read("Jar", CompoundTag.CODEC).ifPresent(this::read);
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
        tag.put("Jar", write());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        read(Nbt.getCompound(tag, "Jar"));
    }
    *///?} else {
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Jar", write());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        read(Nbt.getCompound(tag, "Jar"));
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
        if (givesBack()) tag.put("Jar", write());
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return givesBack() ? ClientboundBlockEntityDataPacket.create(this) : null;
    }
}
