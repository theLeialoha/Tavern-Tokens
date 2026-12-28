## Changelog

### Additions

- Added the tip jar. Anyone can right-click it with coins to put them in, one at a time, or with an empty hand to take a stack out. It shows the coins inside and holds up to 256
- Added the piggy bank. Anyone can put coins in, but the only way to get them out is to break it, and you don't get the piggy bank back. It holds up to 1024 coins
- Breaking a tip jar or piggy bank moves its coins to your wallet. Coins that don't fit are dropped, and so are all of them when something other than a player breaks it
- Added the settings `tip_jar_limit` and `piggy_bank_limit` to change how many coins fit in

### Changes

- The wallet kiosk now takes coins from your inventory first, then from money bags in your inventory, and then from your wallet
- A dispenser or dropper right below a wallet kiosk is now locked. Only the kiosk's owner and admins can open or break it, explosions don't break it, hoppers can't empty it, and only the kiosk can set it off
- The owner of a kiosk can now set how long its redstone signal stays on after a purchase, from 1 tick to 10 seconds. Use a longer one for doors
- Click the coin in the money bag's screen to choose from the coins in your wallet. The wallet kiosk's settings have the same button, with every coin
- Wallet kiosks can now only be priced in items with the tag `taverntokens:coins`, so Numismatics cards are no longer offered. Other mods and datapacks should add their coins to that tag
- The money bag's screen now lists the coins you put in the bag
- While you pull the coin press's arm, a spark shows where its end has to be to press the coins

---

_and thank you for using our mod!_
