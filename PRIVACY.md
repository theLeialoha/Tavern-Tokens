# Privacy Policy

_Last updated: December 27, 2026_

This policy covers Tavern Tokens, the LAPI mod that comes inside it, and the player page at [leialoha.dev/player](https://leialoha.dev/player). LAPI also comes with other mods by Leialoha and works the same way there. "I" and "me" mean Leialoha, who makes these mods and runs the website.

**In short:**

- While you play, LAPI contacts `leialoha.dev` to count active players, check for updates, show cosmetics and log you in.
- The player count doesn't include who you are.
- An account is optional. The mods work without one.
- I don't sell your data, show ads or use analytics services.

## What the mods send

LAPI runs on players' computers, not on Minecraft servers. It sends the following to `leialoha.dev`.

### The ping

LAPI sends a ping 30 seconds after the game starts, and every 5 minutes after that. It contains the ids and versions of the installed mods that use LAPI, such as `taverntokens 1.2.0`. It contains no name, player id or login.

I use it to count how many people are playing and to tell you about updates and announcements. The website keeps:

- the time of each recent ping and the mods in it, for about 5 minutes, or until the next ping from anyone
- the highest number of players for each mod and day, with no end date

You can't turn the ping off while LAPI is installed.

If the website answers that one of these mods is out of date, LAPI asks my update server at `update.leialoha.dev` for the newest versions and changelogs of all of them, about once an hour. These requests contain the ids of the mods and your mod loader, such as Fabric. They contain no name, player id or login, and aren't stored. The changelogs are saved on your computer, so that you hear about each version only once.

### Cosmetics

To show cosmetics, LAPI sends the Minecraft ids (UUIDs) of you and the players near you, and the website answers with what they wear. The ids are checked again while you play. LAPI also keeps a connection to the website open, so that you see right away when one of those players changes what they wear. The website uses the ids only for this, and forgets them when the connection ends. Players on offline-mode servers are left out.

LAPI asks for the list of cosmetics when the game starts and every few minutes, to tell you about new ones. With that it sends your game's language, to get their names in it. It contains no name or player id. The pictures of the cosmetics come from my server at `assets.leialoha.dev`.

If you are logged in, LAPI also sends your Minecraft version, such as `26.4`. Some cosmetics are only for players of a new version. The version isn't stored, only which cosmetics you claimed.

To stop LAPI from asking about the players near you, set `hide_cosmetics_of_all_players=true` in `config/leialoha-backend.properties` and restart the game. You then won't see any cosmetics on players. LAPI still gets the list of cosmetics and, if you are logged in, asks about your own.

### Logging in

When you join a world, LAPI checks whether you have an account. For this it sends your Minecraft username and a one-time code to the website, which asks Mojang if the login is real. If you have no account, nothing about you is stored.

Your Minecraft password and access token are never sent to me. Your game only uses the token with Mojang, as it does when you join a server.

### What stays in your world

Tavern Tokens saves what is in each player's wallet, and the Minecraft name and id of whoever owns a kiosk, in the world you play in. On a Minecraft server, that is with the people who run it. None of this is sent to me.

## What an account stores

You get an account only if you choose to log in. It stores:

| What | How long |
|---|---|
| Your Minecraft id and username, and when you made the account | Until you delete your account |
| The cosmetics you picked and claimed, when you claimed them, and how high you moved them | Until you delete your account |
| Your login on each device, as a hash that can't be turned back into the login | It stops working after 24 hours, or when you log out on the website |
| Your Discord id and username, and whether you are in my Discord server, if you link Discord | Until you unlink it or delete your account |

If you open the player page while logged in, the website gets your skin from Mojang and keeps a copy of the picture. The copy isn't linked to your account, so it stays when you delete that. Ask me if you want it removed too.

One-time codes work for 10 minutes at most. Expired codes and logins are removed when someone next uses the same feature.

**What others can see:** anyone who knows your Minecraft id can ask the website which cosmetics you wear. That is how other players see them. Your Discord account isn't shown to other players.

## The website

- **Cookies:** the player page uses one to keep you logged in for up to 24 hours, and one for up to 10 minutes while you log in with Discord. There are no tracking or advertising cookies.
- **Browser storage:** the website remembers a few things about your visit in your browser, such as whether you have seen the intro. These aren't sent to me.
- **Discord:** if you link Discord, the website reads your Discord id and username, and checks if you are in my server. If you log in with Discord, it reads your id and username to find your account, and stores nothing but the new login. It doesn't keep access to your Discord account.
- **Short links:** for links on `leia.best`, the website counts how often each one is opened, but not by whom.
- **Pictures:** some project pictures on the main page come straight from Modrinth, CurseForge or GitHub, which can see your IP address when they load.

## Who else handles data

As with any website, your IP address is visible when your game or browser connects. My servers use it to limit how many connections one address can open, and to notice the visitors described below. For that, they only keep it in memory for a while. I don't save it in the website's database, with one exception.

**Blocked addresses:** anyone who looks for files that only attackers want, such as `/.env`, or for many pages that don't exist, is blocked on all my sites for 24 hours. Whoever looks for such a file again within two days of being blocked is blocked permanently. For that I save the IP address (only the first half of an IPv6 address), what it asked for last, on which site, and when. It also shows up in the server's log and in a channel on my Discord server, where I can end the block or make it permanent. The website's database deletes this a week after the block ends, so a permanent block stays. Playing with my mods or visiting the website normally never leads to this.

The services that carry the traffic may keep logs of their own:

- [Railway](https://railway.com/legal/privacy) hosts the website and its database.
- [Cloudflare](https://www.cloudflare.com/privacypolicy/) passes on the traffic to it.
- [Mojang and Microsoft](https://www.microsoft.com/privacy/privacystatement) confirm Minecraft logins and provide skins.
- [Discord](https://discord.com/privacy) confirms Discord logins, if you use them, and has the messages about blocked addresses.

These companies may handle data in countries other than yours. I don't share your data with anyone else, unless the law requires it.

## Your choices

- **Delete your account:** use "Delete my account" on the [player page](https://leialoha.dev/player). It takes effect right away and can't be undone. If you can't log in, ask me.
- **See or correct your data:** ask me, using the contacts below. I may ask you to prove that the Minecraft account is yours.
- **Unlink Discord:** use the button on the [player page](https://leialoha.dev/player).
- **Log out of the website:** use the button on the player page. The game has no log out button, and logs you in again when you join a world.
- **Stop all of it:** remove the mods that contain LAPI. This doesn't delete an account you already have, so delete that first.

Depending on where you live, you may have more rights by law, such as complaining to a data protection authority.

## Children

An account needs no age, email address or real name. If you are a parent and want your child's account deleted, use the button on the player page or contact me.

## Changes

If this policy changes, I'll update this file and the date at the top. Earlier versions stay in the file's history on GitHub.

## Contact

- **Discord:** join [my server](https://discord.gg/ucQxdr6Kce) and send Leialoha a message.
- **GitHub:** open an [issue](https://github.com/theLeialoha/Tavern-Tokens/issues). Issues are public, so don't put private details in them.
