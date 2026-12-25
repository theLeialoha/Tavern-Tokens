package dev.leialoha.mods.taverntokens.press;

import dev.leialoha.mods.taverntokens.registry.ModBlocks;
import dev.leialoha.mods.taverntokens.registry.ModMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CoinPressMenu extends AbstractContainerMenu {

    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int INPUT_X = 80;
    public static final int OUTPUT_X = 144;
    public static final int PRESS_Y = 58;

    private static final int INVENTORY_START = 2;
    private static final int HOTBAR_START = INVENTORY_START + 27;
    private static final int HOTBAR_END = HOTBAR_START + 9;

    private final Container input = new PressContainer();
    private final Container output = new PressContainer();
    private final DataSlot ready = DataSlot.standalone();
    private final ContainerLevelAccess access;
    private boolean raised = true;

    public CoinPressMenu(int windowId, Inventory inventory) {
        this(windowId, inventory, ContainerLevelAccess.NULL);
    }

    public CoinPressMenu(int windowId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.COIN_PRESS.get(), windowId);
        this.access = access;

        //? if >=26.4 {
        /*addSlot(new Slot(input, 0, INPUT_X, PRESS_Y, Slot.Section.INPUT));
        *///?} else {
        addSlot(new Slot(input, 0, INPUT_X, PRESS_Y));
        //?}
        addSlot(new OutputSlot(output));
        for (int index = 0; index < 27; index++) {
            int x = 8 + index % 9 * 18;
            int y = 92 + index / 9 * 18;
            //? if >=26.4 {
            /*addSlot(new Slot(inventory, 9 + index, x, y, Slot.Section.INVENTORY));
            *///?} else {
            addSlot(new Slot(inventory, 9 + index, x, y));
            //?}
        }
        for (int index = 0; index < 9; index++) {
            //? if >=26.4 {
            /*addSlot(new Slot(inventory, index, 8 + index * 18, 150, Slot.Section.HOTBAR));
            *///?} else {
            addSlot(new Slot(inventory, index, 8 + index * 18, 150));
            //?}
        }
        addDataSlot(ready);
    }

    public boolean isReady() {
        return ready.get() != 0;
    }

    @Override
    public void slotsChanged(Container container) {
        access.execute((level, pos) -> ready.set(findCoins(level).isEmpty() ? 0 : 1));
        super.slotsChanged(container);
    }

    @Override
    public boolean clickMenuButton(Player player, int arm) {
        if (arm < 0 || arm > CoinPressBlock.ARM_DOWN) return false;
        access.execute((level, pos) -> moveArm(level, pos, arm));
        return true;
    }

    private void moveArm(Level level, BlockPos pos, int arm) {
        if (arm == 0) raised = true;
        if (arm == CoinPressBlock.ARM_DOWN && raised) {
            raised = false;
            press(level, pos);
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(ModBlocks.COIN_PRESS.get()) && state.getValue(CoinPressBlock.ARM) != arm)
            level.setBlock(pos, state.setValue(CoinPressBlock.ARM, arm), Block.UPDATE_CLIENTS);
    }

    private void press(Level level, BlockPos pos) {
        ItemStack coins = findCoins(level);
        if (coins.isEmpty()) return;

        ItemStack pressed = output.getItem(0);
        input.removeItem(0, 1);
        if (!pressed.isEmpty()) coins.grow(pressed.getCount());
        output.setItem(0, coins);
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1, 1);
    }

    private ItemStack findCoins(Level level) {
        ItemStack coins = CoinPressingRecipe.findCoins(level, input);
        ItemStack pressed = output.getItem(0);
        if (coins.isEmpty() || pressed.isEmpty()) return coins;
        boolean fits = ItemStack.isSameItemSameTags(coins, pressed) && pressed.getCount() + coins.getCount() <= pressed.getMaxStackSize();
        return fits ? coins : ItemStack.EMPTY;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index < INVENTORY_START) moved = moveItemStackTo(stack, INVENTORY_START, HOTBAR_END, true);
        else moved = moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)
            || (index < HOTBAR_START ? moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)
                : moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false));
        if (!moved) return ItemStack.EMPTY;

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return CoinPressBlock.isAllowed(player) && stillValid(access, player, ModBlocks.COIN_PRESS.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> {
            clearContainer(player, input);
            clearContainer(player, output);
            moveArm(level, pos, 0);
        });
    }

    private final class PressContainer extends SimpleContainer {
        private PressContainer() {
            super(1);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    }

    private static final class OutputSlot extends Slot {
        private OutputSlot(Container container) {
            //? if >=26.4 {
            /*super(container, 0, OUTPUT_X, PRESS_Y, Section.RESULT);
            *///?} else {
            super(container, 0, OUTPUT_X, PRESS_Y);
            //?}
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
