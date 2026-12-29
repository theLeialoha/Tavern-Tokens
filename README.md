<p align="center">
  <img src="https://raw.githubusercontent.com/theLeialoha/Tavern-Tokens/assets/banner.png">
</p>

# Tavern Tokens

Tavern Tokens is a mod that adds a unique currency system to the game based on tangible items. It introduces a custom wallet designed to offer players a convenient way to store large sums of coins. The limit, you may ask? The Java Long Limit or about 9 quintillion items. This wallet is saved to the player's data, so they can easily access it whenever they want. 

One of the best things about this mod is that it empowers modders and developers to create their own custom currency that can be stored in the wallet. This mod includes a custom item tag to simplify adding new currencies to the wallet.

### Quick note for our mod and modpack developers.
If you wish to create your own currency, make sure to add the tag `taverntokens:valid_currency` to any items you like to be placed in the wallet. Wallet kiosks only list items with the tag `taverntokens:coins`, which are also allowed in the wallet. Mods can also [register them in code](#adding-coins-and-items-from-your-mod). Also note that any currency that is placed in the wallet will be stripped of all other NBT tags, unless the server turns that off or the mod registered the item to keep them. This means if you want to create an item with a custom lore or display **YOU MUST** mod that within your item.

### Tip jars and piggy banks
Anyone can right-click a tip jar with coins to put them in, or with an empty hand to take them out. A piggy bank only takes coins in, and has to be broken to get them back. Breaking either one moves its coins to the wallet of the player who broke it.

A tip jar holds 256 coins and a piggy bank 1024. Change that with `tip_jar_limit` and `piggy_bank_limit` in `config/taverntokens/taverntokens.properties` or in the config screen. On a server, only the server's own config counts.

### Letting players exchange coins
Players can turn coins into others from their wallet, once there is something to exchange. Set `coin_conversions` in `config/taverntokens/taverntokens.properties`, or use "Coin Conversions" in the config screen for a singleplayer or LAN world:

```properties
coin_conversions=9 copper_coin <-> 1 iron_coin, 9 iron_coin -> 1 gold_coin
```

Each conversion has a count and a coin on both sides. `->` only works from left to right, and `<->` allows the reverse too. Coins of other mods need their full ID, such as `othermod:silver_coin`, and have to be allowed in the wallet, by the tag `taverntokens:valid_currency` or by their mod. It's empty by default, so players can only use the exchanges that other mods add. Dedicated servers read the file when they start, and what players set in their own config doesn't count there.

Set `conversion_reduction` to a percentage to make players lose some coins when they go back to the smaller ones. With `conversion_reduction=10` and the example above, 10 iron coins give 81 copper coins instead of 90. It only affects `<->` conversions, in the direction that gives more coins than it takes. The result is rounded down, so a single iron coin gives 8. It's 0 by default, and 100 turns that direction off.

Other mods can add exchanges too. A conversion in `coin_conversions` replaces all of theirs between the same two coins, and `allow_mod_exchanges=false` turns them all off.

In the wallet, players pick an exchange from the list. The way back of `<->` conversions is on the "Exchange Back" tab.

### Using the wallet from your mod
Mods can read, fill and charge a player's wallet with the `Wallet` class. Get the mod from Modrinth's Maven, with the version of the [release](https://modrinth.com/project/tavern-tokens) you want:

```groovy
repositories {
    maven { url = 'https://api.modrinth.com/maven' }
}

dependencies {
    modImplementation 'maven.modrinth:tavern-tokens:<version>'
}
```

```java
import dev.leialoha.mods.taverntokens.api.Wallet;

Wallet wallet = Wallet.of(serverPlayer);
if (wallet.withdraw(coin, 100)) {
    giveReward(serverPlayer);
}
```

| Call | What it does |
|---|---|
| `accepts(item)` | Whether the wallet can hold this item. |
| `count(item)` | How many the player has. |
| `contents()` | Every currency in the wallet, with its amount. |
| `deposit(item, amount)` | Adds as many as fit, and returns how many that was. |
| `withdraw(item, amount)` | Takes exactly this many and returns `true`, or takes nothing and returns `false`. |

Use it on the server's main thread, and get a new `Wallet` each time, since players change when they respawn. Items with custom NBT are never counted or taken. Only the `dev.leialoha.mods.taverntokens.api` package is meant for other mods, anything else can change.

### Adding coins and items from your mod
Register your coins and items while your mod starts, on both the client and the server:

```java
import dev.leialoha.mods.taverntokens.api.ItemData;
import dev.leialoha.mods.taverntokens.api.TavernTokensApi;

TavernTokensApi.registerCoin(() -> MyItems.RUBY_COIN.get());
TavernTokensApi.registerItem(() -> MyItems.GIFT_CARD.get(), ItemData.STORE);
```

| Call | What it does |
|---|---|
| `registerCoin(item)` | Allows the item in wallets, money bags, wallet kiosks, tip jars and piggy banks. |
| `registerItem(item)` | Only allows the item in wallets and money bags. |

Items are passed as suppliers, so they don't have to exist yet when you register them. The tags `taverntokens:coins` and `taverntokens:valid_currency` still work without any code. If an item is registered more than once, the last one counts.

Both calls take an `ItemData` that decides what happens to the NBT of an item when it goes into the wallet:

| Value | What it does |
|---|---|
| `SERVER_CONFIG` | Follows the server's `allow_strip_with_nbt`. This is the default. |
| `STORE` | Keeps the NBT, even if the server strips it from other items. A slot holds up to `max_held_amount_nbt` of them. |
| `STRIP` | Always removes the NBT. |

A server that sets `allow_items_with_nbt` to `false` still refuses to put items with NBT in the wallet, unless they have the tag `taverntokens:bypass_checks`. Kiosks, jars, exchanges and the money bag's screen only use items without NBT.

### Adding exchanges from your mod
Exchanges have an ID, so other mods can change or remove them. `ResourceLocation` is called `Identifier` in Minecraft 26.1 and later:

```java
import dev.leialoha.mods.taverntokens.api.Exchange;
import dev.leialoha.mods.taverntokens.api.TavernTokensApi;

ResourceLocation id = ResourceLocation.tryParse("mymod:ruby");
TavernTokensApi.registerExchange(id, Exchange.bothWays(10, MyItems.RUBY_COIN, 1, MyItems.DIAMOND_COIN));
```

| Call | What it does |
|---|---|
| `registerExchange(id, exchange)` | Adds an exchange. An ID can only be registered once. |
| `replaceExchange(id, exchange)` | Changes an exchange of any mod. |
| `removeExchange(id)` | Removes an exchange of any mod. `replaceExchange` brings it back. |

`Exchange.oneWay` only works from left to right, and `Exchange.bothWays` allows the reverse too. Both take a count and an item supplier for each side. Only items that are allowed in the wallet can be exchanged.

It doesn't matter which mod loads first: changes and removals also count for exchanges that are registered later, and the last change wins. Changing an ID that nobody registers does nothing. Only the server's exchanges count, and you can change them while it runs.

The server has the last word. Its `coin_conversions`, `conversion_reduction` and `allow_mod_exchanges` settings also apply to your exchanges.

### Using the wallet kiosk with ComputerCraft
With [CC: Tweaked](https://modrinth.com/mod/cc-tweaked) installed, a computer next to a wallet kiosk (or connected to it with wired modems) can use it as a `wallet_kiosk` peripheral:

```lua
local kiosk = peripheral.find("wallet_kiosk")
while true do
    local _, side, buyer, coin, count = os.pullEvent("wallet_kiosk_sale")
    print(buyer .. " paid " .. count .. " " .. coin)
end
```

| Call | What it does |
|---|---|
| `getOwner()` | The name of the kiosk's owner. |
| `getPrice()` | A table with the coin's `name` and the `count`, or `nil` when the kiosk is closed. |
| `getCoins()` | The stored coins, as a table from coin to amount. |
| `isControlAllowed()` | Whether the owner lets computers control the kiosk. |
| `setPrice(coin, count)` | Changes the price, `0` closes the kiosk. |
| `pulse()` | Sends a redstone pulse out of the bottom. |

`setPrice` and `pulse` only work after the owner turned on "Computer control" in the kiosk.

<!-- ## Requirements

Tavern Tokens requires the **Fabric API** to work. As for right now, this mod is only made for fabric. This means that **Forge** will _not_ work. -->

## Requirements
Players need [LAPI](https://modrinth.com/mod/lapi), which adds cosmetics and update messages. Most launchers install it together with Tavern Tokens. Forge and NeoForge servers don't need it. The [privacy policy](https://leialoha.dev/privacy) says what LAPI sends.

On Fabric, both players and servers need LAPI and the [Fabric API](https://modrinth.com/mod/fabric-api).

## Download
You can find the downloads for each version with their release notes in the [releases page](https://github.com/theLeialoha/Tavern-Tokens/releases). Or alternatively, you can also download it from [Modrinth](https://modrinth.com/project/tavern-tokens) or [CurseForge](https://curseforge.com/minecraft/mc-mods/tavern-tokens).


## Compiling

Tavern Tokens uses Gradle when compiling. If you would like to build your own version, here's how to do so:
```bash
./gradlew clean build # on UNIX-based systems (mac, linux)
gradlew clean build # on Windows
```
You can get source code from the [releases page](https://github.com/theLeialoha/Tavern-Tokens/releases). You may also clone this repository, but that code may or may not be stable.