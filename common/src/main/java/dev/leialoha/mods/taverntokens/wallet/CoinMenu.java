package dev.leialoha.mods.taverntokens.wallet;

import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public abstract class CoinMenu extends AbstractContainerMenu {

    public static final int CLEAR_AMOUNT = 10;
    protected static final int FIRST_ACTION = 11;

    public static final int SLOT_SIZE = 18;
    public static final int COLUMNS = 8;
    public static final int CHOICES = 3 * COLUMNS;
    private static final int GRID_X = 17;

    private final Container display;
    private long typedAmount;

    protected CoinMenu(MenuType<?> type, int windowId, int displays) {
        super(type, windowId);
        this.display = new SimpleContainer(displays);
    }

    public static int gridX(int index) {
        return GRID_X + index % COLUMNS * SLOT_SIZE;
    }

    public static int gridY(int top, int index) {
        return top + index / COLUMNS * SLOT_SIZE;
    }

    protected abstract void refresh();

    protected abstract boolean perform(Player player, int action);

    protected final void addDisplay(int index, int x, int y, BooleanSupplier visible) {
        addSlot(new DisplaySlot(display, index, x, y, visible, () -> true, null));
    }

    protected final void addButtonDisplay(int index, int x, int y) {
        addSlot(new DisplaySlot(display, index, x, y, () -> !display.getItem(index).isEmpty(), () -> false, null));
    }

    protected final void addAmountDisplay(int index, int x, int y, LongSupplier amount, BooleanSupplier highlightable) {
        addSlot(new DisplaySlot(display, index, x, y, () -> !display.getItem(index).isEmpty(), highlightable, amount));
    }

    protected final void show(int index, ItemStack stack) {
        if (!ItemStack.matches(display.getItem(index), stack)) display.setItem(index, stack);
    }

    protected final void show(int index, Item item) {
        show(index, item == null ? ItemStack.EMPTY : new ItemStack(item));
    }

    protected final LongSupplier sync(LongSupplier source) {
        long[] received = new long[1];
        LongSupplier value = source == null ? () -> received[0] : source;
        for (int bits = 0; bits < Long.SIZE; bits += Short.SIZE) {
            int shift = bits;
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return (int) (value.getAsLong() >>> shift & 0xFFFF);
                }

                @Override
                public void set(int part) {
                    received[0] = received[0] & ~(0xFFFFL << shift) | (part & 0xFFFFL) << shift;
                }
            });
        }
        return value;
    }

    protected final long takeTypedAmount() {
        long amount = typedAmount;
        typedAmount = 0;
        return amount;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button < 0) return false;
        if (button < CLEAR_AMOUNT) {
            typedAmount = typedAmount > (Long.MAX_VALUE - button) / 10 ? Long.MAX_VALUE : typedAmount * 10 + button;
            return true;
        }
        if (button == CLEAR_AMOUNT) {
            typedAmount = 0;
            return true;
        }
        return perform(player, button);
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    private static final class DisplaySlot extends Slot {

        private final BooleanSupplier visible;
        private final BooleanSupplier highlightable;
        private final LongSupplier amount;

        private DisplaySlot(Container container, int index, int x, int y, BooleanSupplier visible, BooleanSupplier highlightable, LongSupplier amount) {
            //? if >=26.4 {
            /*super(container, index, x, y, Section.CONTAINER);
            *///?} else {
            super(container, index, x, y);
            //?}
            this.visible = visible;
            this.highlightable = highlightable;
            this.amount = amount;
        }

        @Override
        public ItemStack getItem() {
            ItemStack stack = super.getItem();
            return amount == null || stack.isEmpty() || amount.getAsLong() <= 0 ? stack : new WalletItemStack(stack.getItem(), amount.getAsLong());
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean isActive() {
            return visible.getAsBoolean();
        }

        @Override
        public boolean isHighlightable() {
            return highlightable.getAsBoolean();
        }
    }
}
