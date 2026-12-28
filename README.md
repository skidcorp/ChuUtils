# chuutils

One mod for **PikaNetwork** BedWars, Minecraft 1.8.9 (Ornithe), that combines:

- **chubws** - BedWars quality-of-life features. They stay off on every other server.
- **ChuStatsu** - player statistics in TAB, a HUD and nametags.

chubws is a fork of [HyBedWars](https://github.com/TomekoYT/HyBedWars) by Tomeko, rebuilt for PikaNetwork.

## Installation

You need:

- Minecraft 1.8.9 with [Ornithe](https://ornithemc.net) (Fabric Loader 0.20.1 or newer), or a 1.8.9 Ornithe instance in [OneClient](https://github.com/Polyfrost/OneClient)
- Java 25 or newer to run the game
- [Ornithe Standard Libraries (OSL)](https://modrinth.com/mod/osl) 0.22.2 or newer
- [OneConfig](https://modrinth.com/mod/oneconfig) 1.9.0 or newer, with the dependencies listed on its page

Download `chuutils-<version>-1.8.9_ornithe.jar` from this repository's Releases page and put it in the instance's `mods` folder together with OSL and OneConfig. Remove the standalone chubws and ChuStatsu JARs first; the game refuses to start with either next to chuutils. Settings from both are kept.

## Configuration

The menus are in the OneConfig mod list, each marked (ChuUtils): chubws, ChuStatsu, ChuStatsu TAB and ChuStatsu HUD. Settings that TAB and the HUD share are in ChuStatsu. `/chubws` and `/chustatsu` open them directly; Mod Menu opens chubws. The HUDs are added, moved and configured through **Edit HUD** in the top left corner of the OneConfig screen.

## ChuStatsu

- Statistics tables in TAB and a movable HUD, with configurable columns, sorting, fonts, backgrounds and animations, plus one statistic on nametags.
- Switch **TAB theme** in ChuStatsu TAB between Modern and Vanilla. Vanilla looks like Minecraft's own player list, with the server's footer below the statistics. Turn on **Server header** to show the server's text above them too.
- Double-tap TAB to lock the TAB table open, and double-tap again to close it. Turn this off or change the speed in ChuStatsu TAB.
- `/stats <player>` looks up a player.
- `/chustats reload` loads all statistics from the API again.
- Denicking is optional and experimental. It shows the real name and statistics behind a nick when the server reveals them while the player joins, so it cannot find every nick.
- Statistics need a PikaNetwork API key. It is fetched automatically by default; otherwise run `/apikey`, then `/setapikey <key>`.
- Pick the Minecraft or Poppins font for each table in **Edit HUD**, or turn on **Use custom TTF** in ChuStatsu.
- Custom images go in `config/chustatsu/backgrounds/` and fonts in `config/chustatsu/fonts/`.

## chubws features

| Feature | What it does | Where to configure it |
| --- | --- | --- |
| Middle-click shop | Buys what you click without picking it up onto the cursor; never buys on its own | Resources |
| Resource display | Iron, gold, diamonds and emeralds in your inventory and Ender Chest | HUD |
| Upgrades & traps | Team upgrades and traps bought this game | HUD |
| Teammate HUD | Teammates' health and who is dead; `?` when the health is unknown | HUD |
| Teammate indicator | An arrow with name and distance above each teammate, visible through blocks; off in solo | Teammates |
| Teammate death sound | Plays the sound you choose when a teammate dies | Teammates |
| Autoplay | Joins another game of the same mode (`/bw1` to `/bw4`) after a delay you set, when the match ends or your team is out; off by default | Autoplay |
| Block notifier | Plays the sound you choose when your blocks run low, and again when the last one is gone | Location |
| Height limit, map and mode | One text HUD each | HUD |
| Mining Fatigue notification | Notifies you when you get Mining Fatigue | Potion Effects |
| Height overlay | Darkens blocks at the build limit | Restylers |
| Colored beds | Beds in their team's color | Restylers |
| Bed status HUD | Every team, and whether its bed still stands (✔), is gone (✘, with the players left in brackets) or the team is out | HUD |
| Hardcore hearts | Hardcore hearts once your bed is gone | Restylers |
| Hide armor | Hides leather armor | Restylers |

## Known limitations

PikaNetwork has no public mod API, so chubws reads what the server sends to every client. What is detected, how, and what could not be confirmed is in [docs/PIKA_PROTOCOL.md](docs/PIKA_PROTOCOL.md).

- The server doesn't publish the build limit. Set **Build Limit Y** under Restylers to use the height overlay and the Height Limit HUD.
- Teammates' health comes from the tab list or the number below their name, because the anticheat sends false health for the players themselves. The HUD shows `?` while the server sends neither.
- Ender Chest amounts are from the last time you opened the chest or quick deposited into it.
- Whether the shop accepts a middle click as a purchase is not confirmed. If clicks stop buying, turn off **Use Middle Click in Shop**.
- Bed colors are worked out from the shopkeepers, wool and players near each bed. A bed that can't be told apart keeps the vanilla look.
- Upgrades bought before you joined or rejoined a match are not known.

## Building

With JDK 25 installed:

```sh
./gradlew build
```

This also runs the tests. The mod is written to `build/libs/chuutils-<version>-1.8.9_ornithe.jar`; the `-sources` JAR next to it is not a mod. The first build takes several minutes because it sets up Minecraft. Override the version with `-Pmod_version=1.2.3`.

## Releasing

Push a version tag. GitHub Actions builds the JAR with that version and attaches it to a new GitHub Release:

```sh
git tag v1.2.3
git push origin v1.2.3
```

## Credits

ChuStatsu is by [liwwyy](https://github.com/liwwyy/ChuStatsu). Its Vanilla TAB theme is adapted from [Stattings](https://github.com/liwwyy/stattings) (GPL-3.0), a fork of Mellow.

chubws is built on [HyBedWars](https://github.com/TomekoYT/HyBedWars) by [Tomeko](https://github.com/TomekoYT) and its contributors:

- [Wyvest](https://github.com/Wyvest) - Block Notifier, Colored Beds, Mining Fatigue Notifier, Config descriptions improvements
- [ooTruffle](https://github.com/ooTruffle) - Height Limit, Map Name, Game Mode and Upgrades HUDs
- [ArtixBTW](https://github.com/ArtixBTW) - HUD improvements, Config improvements, Hide Armor
- [raconmeow](https://github.com/raconmeow) - Middle Click in Shop improvements
- [Sammi Deftu](https://github.com/Deftu) - OneConfig 1.9.0 migration
- [Luna](https://github.com/lunaynx) - OneConfig mod toggle support
- [kimoVoid](https://github.com/kimoVoid) - Session Tracker HUD

## License

[GPL-3.0](LICENSE), the same as HyBedWars.
