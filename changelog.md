## Changelog

### Additions

- Added the tip jar. Anyone can right-click it with coins to put them in, one at a time, or with an empty hand to take a stack out. It shows the coins inside and holds up to 256
- Added the piggy bank. Anyone can put coins in, but the only way to get them out is to break it, and you don't get the piggy bank back. It holds up to 1024 coins
- Breaking a tip jar or piggy bank moves its coins to your wallet. Coins that don't fit are dropped, and so are all of them when something other than a player breaks it
- Added the settings `tip_jar_limit` and `piggy_bank_limit` to change how many coins fit in
- Other mods can now register their own coins and items with `TavernTokensApi`, and choose whether the wallet keeps or removes the NBT of each one. The README explains how
- Other mods can now add exchanges to the exchange screen, and change or remove the ones of each other. Your own `coin_conversions` replace them for the same two coins, and the new setting `allow_mod_exchanges` turns them off

### Changes

- The wallet kiosk now takes coins from your inventory first, then from money bags in your inventory, and then from your wallet
- A dispenser or dropper right below a wallet kiosk is now locked. Only the kiosk's owner and admins can open or break it, explosions don't break it, hoppers can't empty it, and only the kiosk can set it off
- The owner of a kiosk can now set how long its redstone signal stays on after a purchase, from 1 tick to 10 seconds. Use a longer one for doors
- Click the coin in the money bag's screen to choose from the coins in your wallet. The wallet kiosk's settings have the same button, with every coin
- Wallet kiosks can now only be priced in items with the tag `taverntokens:coins`, so Numismatics cards are no longer offered. Other mods and datapacks should add their coins to that tag
- The money bag's screen now lists the coins you put in the bag
- Exchanging coins back now has its own "Exchange Back" tab in the exchange screen, instead of being mixed into the list. It replaces the `<->` button between the coins
- While you pull the coin press's arm, a spark shows where its end has to be to press the coins
- Updated LAPI to 1.3:
  - The options screen now has a button that opens the wardrobe
  - Click a cosmetic that can move, such as glasses, on the player in the wardrobe and drag it up or down. The dial on its tile does the same
  - Cosmetics you don't have yet show a lock. Hover over them to see how to get them
  - Cosmetics can now have particles, follow the time of the world and change the player's body
  - You now see right away when players near you change what they wear
  - LAPI tells you once about each new version of a mod. `/lapi changelog` shows what changed
  - `/lapi account login` now makes an account if you don't have one, so `/lapi account register` is gone
  - `/lapi account browser` now logs you in first, and asks if you want an account when you don't have one

### Fixes

- Coins and cards with different NBT are no longer merged in a money bag, such as the one dropped when you die, so they keep their NBT
- Putting an item into a full wallet no longer replaces the last item when the wallet holds the same item with other NBT

---

_and thank you for using our mod!_
