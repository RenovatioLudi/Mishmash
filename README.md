# Mishmash

[![CurseForge downloads](https://cf.way2muchnoise.eu/1899623.svg)](https://www.curseforge.com/minecraft/mc-mods/mishmash)

Small quality of life features in one mod, for Minecraft 1.20.1 (Forge, Fabric) and 1.21.1, 26.1.2, 26.2, 26.3 and
26.4 (NeoForge, Fabric). Most come from [Hodgepodge](https://github.com/GTNewHorizons/Hodgepodge).
Not affiliated with the GTNH team.

The Fabric jars need Fabric API.

Nearly everything works on your side alone. Pickup into inventory also needs Mishmash on the server; players without it
can still join that server, and you can join servers without it.

## What it does
The defaults follow the original mods.

- Picked-up items fill the main inventory before they fill empty hotbar slots. Turn it on or off with `/pickupinv`,
  in the config screen, or with a key you bind under Controls > Mishmash.
- Sent chat and commands are still there after a restart, kept separately for each world and server (servers are told apart by
  their name in the server list). The last 50 are
  kept, in `localdata/command_history/` in the game folder.
- Chat keeps 8191 lines instead of 100.
- While chat is closed, the lines have no dark box behind them.
- Options > Music & Sounds has a "Refresh Sounds" button that restarts the sound system, for when sound stops
  working or a headset was plugged in.
- The Master Volume slider follows a squared curve, so half way sounds clearly quieter. The other sliders are as
  before.
- No crosshair while a screen is open (the chat screen still has it).
- The particles of your own potion effects are not drawn.
- The next music track comes 5 seconds to 5 minutes after the last one, instead of 10 to 20 minutes. Menu, credits and
  Ender Dragon music are unchanged, and on 26.x it applies while Music Frequency is "Default".
- Open to LAN uses port 25565 when it is free.
- Fast block placing (off at first): while you hold use, a block is placed as soon as you aim at another one, without
  the usual wait. Holding still places just one. Bind a key under Controls > Mishmash to switch it on and off.
- F1 keeps the hand (off at first): F1 then goes from everything shown, to no HUD with the held item, to no HUD and
  no item, and back.
- Closing the game, from the window or with "Quit Game", asks first. "Don't Show Again!" quits and stops asking.
- `/r <message>` replies to the last player who whispered to you, on servers and mods that have no `/r` of their own.
- In the multiplayer screen, the list over a server's player count shows each player's face. It is fetched from
  Mojang, so a player with a default skin or on an offline server has none.
- Colour and effect codes typed with `&` work as they do in Angelica; see "Text codes" below.
- Your status effects are listed on screen with their names and time left; see "Status effect list" below.
- With Xaero's Minimap or JourneyMap installed, coordinates in chat are clickable. A click opens that mod's screen for
  a new waypoint with the numbers filled in. It works on `x: 100, z: -200` and on three plain numbers like
  `100 64 -200`.

## Text codes
The codes work wherever the game shows formatted text, such as chat, item names and signs. The sign editor and one-line
text boxes, such as the chat input and the anvil's name field, show the result while you type.

| Code | Effect |
|---|---|
| `&0` to `&f`, `&k` to `&o`, `&r` | The game's own colours and styles |
| `&#FF8800` | Any colour |
| `&g&#FF0000&#0000FF` | A gradient from the first colour to the second |
| `&q` | Rainbow |
| `&z` | Wave |
| `&v` | Upside down |
| `&u`, `&u&#00FF00` | Text shadow, or a shadow in that colour |

Write `\&` for a plain `&` that would otherwise be read as a code, as in `R\&D`. Each effect has its own setting. Other
players see the effects only if they have Mishmash too; without it they see the codes.

## Status effect list
The list works like bspkrs' Status Effect HUD does on 1.7.10. It sits at the middle of the right edge. The time
blinks during the last 10 seconds, and on the right side of the screen the icon does too. Effects that lasted 20 seconds or less don't blink. In the config screen you can
move it to any of nine positions, add the inventory's effect box behind each row, change the colours and the blink time,
or turn it off.

While the list is on, the effect icons in the top right corner and the effect list beside the inventory are hidden.
Each has its own setting.

Dashboard and InGame Info XML show your effects themselves, so with either one
installed the list stays off unless you turn on "Show with other HUD mods".

## Settings
Every feature can be turned off, and the numbers above can be changed. Use the "Config" button in the mod list
(NeoForge and Forge) or in [Mod Menu](https://modrinth.com/mod/modmenu) (Fabric), or edit
`config/mishmash.properties`, which is written on the first start with comments explaining the
settings. The file is read
when the game starts. The config screen is in English only.

A server reads the same file, and only the pickup settings matter there. Players with Mishmash bring their own choice,
so `pickupIntoInventory` covers players without it who haven't chosen, and anyone who picks `/pickupinv server`.
`allowPlayerOverride=false` puts it on everyone, and `allowHotbarWhenInventoryFull=false`
leaves items on the ground once the main inventory is full.

## Good to know
- History files have the same names as Hodgepodge's on 1.7.10, so you can copy `localdata/command_history/` across.
  The exception is a server still called "Minecraft Server", such as a direct connect: its history goes by name and
  address, so that what you type on one server does not show up on another.
- On 1.21.1 and newer, chat shows the history of the world or server you are in, in place of the game's own list of
  recent commands.
- Fast block placing places blocks faster than the game normally does. Check a server's rules before using it there.

## Credits
Based on [Hodgepodge](https://github.com/GTNewHorizons/Hodgepodge) by mitchej123 and the GT New Horizons Team. The
features from kept chat history down to F1 keeping the hand come from it, with their setting names, their translations
and the history file naming. Changed in December 2026: rewritten for Minecraft 1.20.1 and newer.

Pickup into inventory is a port of [Pickup Into Inventory](https://github.com/mikkerlo/PickupIntoInventory) by
greatkorn (mikkerlo), MIT.

The faces in the server list are a port of that part of TabFaces by jack (LGPL-3.0).

The question before closing follows the one in GT New Horizons' core mod
([NewHorizonsCoreMod](https://github.com/GTNewHorizons/NewHorizonsCoreMod)), written again for modern Minecraft.

The status effect list behaves like [Status Effect HUD](https://github.com/bspkrs/StatusEffectHUD) by bspkrs. It has
its own code and uses nothing from that mod.

The text codes are based on [Angelica](https://github.com/GTNewHorizons/Angelica) by the GT New Horizons Team
(LGPL-3.0).

## Building
You need Python 3, bash, git and JDKs 17, 21 and 25; Gradle downloads everything else it needs.
`tools/build.sh all` builds every version and `tools/build.sh 26.2` builds one. The jars land in `dist/dev/`.

## License
LGPL-3.0; see `LICENSE` and `COPYING`. The pickup code comes from an MIT project, and its notice is in
`THIRD_PARTY_NOTICES.md`. The Forge 1.20.1 jar
contains [MixinExtras](https://github.com/LlamaLad7/MixinExtras) (MIT).
