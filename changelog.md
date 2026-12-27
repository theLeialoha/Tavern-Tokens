## Changelog

### Fixes

- The config button now works on every version, even without Cloth Config

### Changes

- Added the coin press. Put an ingot on its plate, hold Right Click on the arm and look down to press 4 coins
- Added pressing recipes for copper, iron, gold and netherite coins, which data packs can change
- Added a config option that limits the coin press to admins
- Added the wallet kiosk. It shows its price, and players click it to pay from their wallet. Its owner sneaks and clicks to set the price and collect the coins. Every purchase sends a redstone pulse out of the bottom
- Computers from CC: Tweaked can read the kiosk and see every sale. They can also change the price and pulse it, if its owner allows that
- Players can now exchange coins in their wallet. The new `coin_conversions` config option of the server sets which coins, at what ratio, and if it works in both directions
- Added the `conversion_reduction` config option, a percentage of coins that players lose when they exchange back to smaller coins
- The money bag can now be crafted. Use an empty one to fill it with coins from your wallet. Bags dropped on death still disappear after use
- The money bag on every player's belt is now a free cosmetic of LAPI. Pick it in the LAPI settings or on the website
- Removed the `/tavern cosmetics` command, which never did anything

---

_and thank you for using our mod!_
