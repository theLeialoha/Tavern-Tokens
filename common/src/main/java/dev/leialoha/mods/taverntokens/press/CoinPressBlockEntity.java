package dev.leialoha.mods.taverntokens.press;

import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.registry.ModBlockEntities;
import dev.leialoha.mods.taverntokens.utils.Players;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=26.4 {
/*import net.minecraft.core.HolderGetter;
*///?} elif >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
//? if >=26.1 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}

public class CoinPressBlockEntity extends BlockEntity {

    public static final int HOLD_TICKS = 8;
    public static final int CLICK_TICKS = 5;
    private static final double MAX_DISTANCE = 8;
    private static final String INGOTS = "Ingots";
    private static final String COINS = "Coins";
    private static final Component HINT = Component.translatable("block." + TavernTokens.MOD_ID + ".coin_press.hint");

    private ItemStack ingots = ItemStack.EMPTY;
    private ItemStack coins = ItemStack.EMPTY;

    private Player holder;
    private long heldUntil;
    private boolean raised = true;
    private Player lastUser;
    private long lastUse;

    public CoinPressBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COIN_PRESS.get(), pos, state);
    }

    public ItemStack ingots() {
        return ingots;
    }

    public ItemStack coins() {
        return coins;
    }

    public boolean holdArm(Player player, boolean onArm) {
        if (holder == null && onArm) holder = player;
        if (holder != player) return false;
        heldUntil = level.getGameTime() + HOLD_TICKS;
        scheduleTick();
        return true;
    }

    public void moveArm(BlockState state, ServerLevel level) {
        if (holder != null && !isHeld()) holder = null;
        int arm = state.getValue(CoinPressBlock.ARM);
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        int target = holder == null ? 0 : CoinPressBlock.armLookedAt(worldPosition, facing, holder);
        int next = arm + Integer.signum(target - arm);
        if (next != arm) level.setBlock(worldPosition, state.setValue(CoinPressBlock.ARM, next), Block.UPDATE_CLIENTS);
        if (next == 0) raised = true;
        if (next == CoinPressBlock.ARM_DOWN && raised) {
            raised = false;
            press(level);
        }
        if (holder instanceof ServerPlayer player && player.connection != null && canPress()) showTarget(level, player, CoinPressBlock.handle(worldPosition, facing, CoinPressBlock.ARM_DOWN));
        if (holder != null || next > 0) scheduleTick();
    }

    public boolean canPress() {
        if (!raised) return false;
        ItemStack pressed = findCoins(ingots);
        return !pressed.isEmpty() && fits(pressed);
    }

    private static void showTarget(ServerLevel level, ServerPlayer player, Vec3 target) {
        //? if >=26.1 {
        /*level.sendParticles(player, ParticleTypes.ELECTRIC_SPARK, true, true, target.x, target.y, target.z, 1, 0, 0, 0, 0);
        *///?} else {
        level.sendParticles(player, ParticleTypes.ELECTRIC_SPARK, true, target.x, target.y, target.z, 1, 0, 0, 0, 0);
        //?}
    }

    private boolean isHeld() {
        return level.getGameTime() <= heldUntil && holder.isAlive() && !holder.isRemoved() && CoinPressBlock.isAllowed(holder)
            && holder.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= MAX_DISTANCE * MAX_DISTANCE;
    }

    private void scheduleTick() {
        Block block = getBlockState().getBlock();
        if (!level.getBlockTicks().hasScheduledTick(worldPosition, block)) level.scheduleTick(worldPosition, block, 1);
    }

    private void press(ServerLevel level) {
        ItemStack pressed = findCoins(ingots);
        if (pressed.isEmpty() || !fits(pressed)) {
            playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0.4F, 1.4F);
            return;
        }
        ingots.shrink(1);
        pressed.grow(coins.getCount());
        coins = pressed;
        changed();
        playSound(SoundEvents.SMITHING_TABLE_USE, 1, 1);
        level.sendParticles(ParticleTypes.CRIT, worldPosition.getX() + 0.5, worldPosition.getY() + 0.25, worldPosition.getZ() + 0.5, 8, 0.15, 0.02, 0.15, 0.1);
    }

    private ItemStack findCoins(ItemStack stack) {
        return CoinPressingRecipe.findCoins(level, new SimpleContainer(stack));
    }

    private boolean fits(ItemStack pressed) {
        return coins.isEmpty() || ItemStack.isSameItemSameTags(coins, pressed) && coins.getCount() + pressed.getCount() <= coins.getMaxStackSize();
    }

    public void usePlate(Player player) {
        boolean stillClicking = player == lastUser && level.getGameTime() - lastUse <= CLICK_TICKS;
        lastUser = player;
        lastUse = level.getGameTime();
        if (stillClicking || insert(player.getMainHandItem()) || take(player)) return;
        Players.notify(player, HINT);
    }

    private boolean insert(ItemStack held) {
        if (held.isEmpty() || findCoins(held).isEmpty()) return false;
        if (!ingots.isEmpty() && !ItemStack.isSameItemSameTags(ingots, held)) return false;
        int moved = Math.min(held.getCount(), held.getMaxStackSize() - ingots.getCount());
        if (moved <= 0) return false;
        ItemStack added = held.split(moved);
        added.grow(ingots.getCount());
        ingots = added;
        changed();
        playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, 1, 1);
        return true;
    }

    private boolean take(Player player) {
        ItemStack taken = coins.isEmpty() ? ingots : coins;
        if (taken.isEmpty()) return false;
        if (coins.isEmpty()) ingots = ItemStack.EMPTY;
        else coins = ItemStack.EMPTY;
        changed();
        player.getInventory().add(taken);
        drop(taken);
        playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1, 1);
        return true;
    }

    public void dropItems() {
        if (level == null || level.isClientSide()) return;
        drop(ingots);
        drop(coins);
        ingots = ItemStack.EMPTY;
        coins = ItemStack.EMPTY;
    }

    private void drop(ItemStack stack) {
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
    }

    private void playSound(SoundEvent sound, float volume, float pitch) {
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, pitch);
    }

    private void changed() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    //? if >=26.1 {
    /*@Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(INGOTS, ItemStack.OPTIONAL_CODEC, ingots);
        output.store(COINS, ItemStack.OPTIONAL_CODEC, coins);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ingots = input.read(INGOTS, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        coins = input.read(COINS, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropItems();
        super.preRemoveSideEffects(pos, state);
    }
    *///?} elif >=1.21 {
    /*@Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(INGOTS, ingots.saveOptional(registries));
        tag.put(COINS, coins.saveOptional(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ingots = ItemStack.parseOptional(registries, tag.getCompound(INGOTS));
        coins = ItemStack.parseOptional(registries, tag.getCompound(COINS));
    }
    *///?} else {
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put(INGOTS, ingots.save(new CompoundTag()));
        tag.put(COINS, coins.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ingots = ItemStack.of(tag.getCompound(INGOTS));
        coins = ItemStack.of(tag.getCompound(COINS));
    }
    //?}

    @Override
    //? if >=26.4 {
    /*public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }
    *///?} elif >=1.21 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
    *///?} else {
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
    //?}

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
