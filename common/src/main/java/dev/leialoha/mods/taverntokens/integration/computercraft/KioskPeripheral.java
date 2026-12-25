package dev.leialoha.mods.taverntokens.integration.computercraft;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.leialoha.mods.taverntokens.kiosk.KioskBlockEntity;
import dev.leialoha.mods.taverntokens.kiosk.SaleListener;
import dev.leialoha.mods.taverntokens.wallet.Currencies;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.AttachedComputerSet;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.world.item.Item;

public final class KioskPeripheral implements IPeripheral, SaleListener {

    public static final String SALE_EVENT = "wallet_kiosk_sale";

    private final KioskBlockEntity kiosk;
    private final AttachedComputerSet computers = new AttachedComputerSet();

    public KioskPeripheral(KioskBlockEntity kiosk) {
        this.kiosk = kiosk;
    }

    @Override
    public String getType() {
        return "wallet_kiosk";
    }

    @Override
    public Object getTarget() {
        return kiosk;
    }

    @Override
    public boolean equals(IPeripheral other) {
        return other instanceof KioskPeripheral peripheral && peripheral.kiosk == kiosk;
    }

    @Override
    public synchronized void attach(IComputerAccess computer) {
        computers.add(computer);
        kiosk.addListener(this);
    }

    @Override
    public synchronized void detach(IComputerAccess computer) {
        computers.remove(computer);
        if (!computers.hasComputers()) kiosk.removeListener(this);
    }

    @Override
    public void onSale(String buyer, Item coin, long amount) {
        computers.forEach(computer -> computer.queueEvent(SALE_EVENT, computer.getAttachmentName(), buyer, Currencies.id(coin), amount));
    }

    @LuaFunction(mainThread = true)
    public final String getOwner() {
        return kiosk.ownerName();
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Object> getPrice() {
        return kiosk.priceCoin() == null ? null : Map.of("name", Currencies.id(kiosk.priceCoin()), "count", kiosk.price());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Long> getCoins() {
        Map<String, Long> coins = new LinkedHashMap<>();
        kiosk.coins().forEach((coin, amount) -> coins.put(Currencies.id(coin), amount));
        return coins;
    }

    @LuaFunction(mainThread = true)
    public final boolean isControlAllowed() {
        return kiosk.areComputersAllowed();
    }

    @LuaFunction(mainThread = true)
    public final void setPrice(String name, long amount) throws LuaException {
        requireControl();
        Item coin = Currencies.find(name);
        if (coin == null || !Currencies.isCurrency(coin)) throw new LuaException("Unknown currency " + name);
        if (amount < 0) throw new LuaException("The price cannot be below 0");
        kiosk.setPrice(coin, amount);
    }

    @LuaFunction(mainThread = true)
    public final void pulse() throws LuaException {
        requireControl();
        kiosk.pulse();
    }

    private void requireControl() throws LuaException {
        if (!kiosk.areComputersAllowed()) throw new LuaException("The owner has not allowed computers to control this kiosk");
    }
}
