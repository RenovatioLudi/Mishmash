# Mishmash

Small quality of life features in one mod, for Minecraft 1.20.1 (Forge, Fabric) and 1.21.1, 26.1.2, 26.2, 26.3 and
26.4 (NeoForge, Fabric). Most come from [GTNewHorizons/Hodgepodge](https://github.com/GTNewHorizons/Hodgepodge).
Client only: nothing is needed on a server. Not affiliated with the GTNH team.

## What it does
Defaults are what a GT New Horizons player sees.

- Sent chat and commands are still there after a restart, kept separately for each world and server. The last 50 are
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

## Settings
Every feature can be turned off, and the numbers above can be changed. Use the "Config" button in the mod list
(NeoForge and Forge) or in [Mod Menu](https://modrinth.com/mod/modmenu) (Fabric), or edit
`config/mishmash.properties`, which is written on the first start with a comment on each setting. The file is read
when the game starts. The config screen is in English only.

## Good to know
- History files have the same names as Hodgepodge's on 1.7.10, so you can copy `localdata/command_history/` across.
  The exception is a server still called "Minecraft Server", such as a direct connect: its history goes by name and
  address, so that what you type on one server does not show up on another.
- On 1.21.1 and newer, chat shows the history of the world or server you are in, in place of the game's own list of
  recent commands.
- Fast block placing places blocks faster than the game normally does. Check a server's rules before using it there.

## Credits
Based on [Hodgepodge](https://github.com/GTNewHorizons/Hodgepodge) by mitchej123 and the GT New Horizons Team. The
first eleven features above, their setting names, their translations and the history file naming come from it.
Changed in December 2026: rewritten for Minecraft 1.20.1 and newer.

The question before closing follows the one in GT New Horizons' core mod
([NewHorizonsCoreMod](https://github.com/GTNewHorizons/NewHorizonsCoreMod)), written again for modern Minecraft.

## Building
`tools/build.sh all` builds every version. The jars to test land in `dist/dev/`. `tools/build.sh 26.2` builds one.

## License
LGPL-3.0, like Hodgepodge, which this mod is ported from. See `LICENSE` and `COPYING`. The Forge 1.20.1 jar contains
[MixinExtras](https://github.com/LlamaLad7/MixinExtras) (MIT).
