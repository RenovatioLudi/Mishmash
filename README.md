# Mishmash

Small quality of life features in one mod, for Minecraft 1.20.1 (Forge, Fabric) and 1.21.1, 26.1.2, 26.2, 26.3 and
26.4 (NeoForge, Fabric). Most come from [GTNewHorizons/Hodgepodge](https://github.com/GTNewHorizons/Hodgepodge).
Not affiliated with the GTNH team.

Nearly everything works on your side alone. Pickup into inventory also needs Mishmash on the server; players without it
can still join that server, and you can join servers without it.

## What it does
Defaults are what a GT New Horizons player sees.

- Picked-up items fill the main inventory before they fill empty hotbar slots. Turn it on or off with `/pickupinv`,
  in the config screen, or with a key you bind under Controls > Mishmash.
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
- G eats, V drinks a potion and C throws an ender pearl, wherever the item is in your inventory; see "Use keys"
  below.
- `/r <message>` replies to the last player who whispered to you, on servers and mods that have no `/r` of their own.
- In the multiplayer screen, the list over a server's player count shows each player's face. It is fetched from
  Mojang, so a player with a default skin or on an offline server has none.
- Colour and effect codes typed with `&` work as they do in GT New Horizons; see "Text codes" below.
- Before 26.4, the F3 screen is drawn as titled panels; see "F3 screen" below.
- Menu blur (off at first, 1.20.1 only): the world behind an open menu is blurred, with a lighter shade over it. Newer
  versions of the game blur menus themselves.

## Use keys
| Key | What it does |
|---|---|
| G, Eating Aid | Eats from your inventory. Press again to stop. |
| V, Potion Aid | Drinks a potion that fits your situation. Press again to stop. |
| C, Ender Pearl Aid | Throws an ender pearl. |
| Right click, Torch Aid | With a pickaxe, axe, shovel or empty hand, places a torch. |
| Not bound, Place Torch | Places one torch on the block you are looking at. |

Change the keys under Controls > Mishmash. They work in the world, not while a screen is open. On newer versions
Minecraft also uses G (Quick Actions) and C (Save Toolbar in creative). Rebind one side if that gets in the way.

The item is swapped into your hand, used, and swapped back. The keys look in the hotbar and main inventory; the ender
pearl key also throws one held in the off hand. The eating and drinking keys do nothing while you are using something
yourself, such as a shield or a bow.

Eating Aid does nothing when you are not hungry (unless PvP soup is on), in creative, or while you look at a block that
opens or switches on a right click. It picks the food that wastes the least hunger, or in basic mode the one with the
highest saturation for each point of hunger. Golden food and raw meat are left alone unless you allow them. After all
ordinary food come raw meat (if allowed), then rotten flesh, spider eyes, poisonous potatoes, pufferfish, chorus fruit
and suspicious stew, and golden food (if allowed) last. With hotbar food first, anything on the hotbar that may be
eaten goes before the main inventory, rotten flesh and allowed golden food included. With PvP soup on, mushroom stew
comes before other food, and is also used when you are not hungry but have lost health. With hotbar food first as
well, other food on the hotbar still goes before stew in the main inventory, so nothing happens then if you are not
hungry.

Potion Aid drinks, in this order: fire resistance if you are burning, healing or regeneration if you are hurt, then
swiftness, strength and invisibility if you do not already have them. It never touches splash or lingering potions.

Torch Aid keeps your tool's own right click: an axe still strips logs and a shovel still makes paths. It stays out of
the way when your off hand holds something a right click would use, such as a shield, food or a block.

Each aid can be turned off. The keys use ordinary inventory clicks, so the server needs nothing. Three limits:

- If the server rejects the swap click (a plugin, or a screen it opened that your game has not shown yet), the right
  click that follows acts on whatever is really in that hotbar slot.
- If you move the items by hand before they are swapped back, they stay where you put them or trade places.
- Quitting while eating or drinking leaves the two items swapped.

## Text codes
The codes work wherever the game shows formatted text, such as chat, item names and signs. A one-line text box, such as
the chat input, shows them as typed. The sign editor applies them as you type.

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

## F3 screen
On 1.20.1 to 26.3 the F3 text is sorted into panels (Position, Rendering, Memory, Looking At Block and so on), laid out
as Angelica does in GT New Horizons, which follows Minecraft 26.4's own screen. 26.4 already looks like that, so
nothing changes there.

1.20.1 and 1.21.1 also get what later versions have on F3 + F6: a list where each entry is off, shown with F3, or
always shown, and world overlays such as block light levels, the heightmap and collision boxes. F3 + B and F3 + G switch
hitboxes and chunk borders until you quit.

If the panels do not fit your window, lower the F3 text size: the `<` and `>` buttons in that list, `f3Scale` in the
settings, or from 26.3 the game's own debug GUI scale option.

If [F3-Backport](https://github.com/IanMods/F3-Backport) is installed, Mishmash leaves the F3 screen to it.

## Settings
Every feature can be turned off, and the numbers above can be changed. Use the "Config" button in the mod list
(NeoForge and Forge) or in [Mod Menu](https://modrinth.com/mod/modmenu) (Fabric), or edit
`config/mishmash.properties`, which is written on the first start with a comment on each setting. The file is read
when the game starts. The config screen is in English only.

A server reads the same file, and only the pickup settings matter there: `pickupIntoInventory` is the default for
players who haven't chosen, `allowPlayerOverride=false` puts it on everyone, and `allowHotbarWhenInventoryFull=false`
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

The use keys and Torch Aid do what those of [Zyin's HUD](https://github.com/Zyin055/zyinhud) by Zyin did in version
1.3.7 on Minecraft 1.7.10, written again with none of its code or assets. Differences: eating and drinking end when the
server says the item is used up, moving an item takes one click, scrolling away stops the meal and keeps the slot you
chose, Torch Aid leaves usable blocks alone, and the Place Torch key is new.

The question before closing follows the one in GT New Horizons' core mod
([NewHorizonsCoreMod](https://github.com/GTNewHorizons/NewHorizonsCoreMod)), written again for modern Minecraft.

The text codes, the F3 panels and the menu blur are based on
[Angelica](https://github.com/GTNewHorizons/Angelica) by the GT New Horizons Team (LGPL-3.0). The menu blur there is
based on [Blur](https://github.com/tterrag1098/Blur) by tterrag (MIT).

## Building
`tools/build.sh all` builds every version. The jars to test land in `dist/dev/`. `tools/build.sh 26.2` builds one.

## License
GPL-3.0. Parts come from projects under the LGPL-3.0 and MIT; see `THIRD_PARTY_NOTICES.md`. The Forge 1.20.1 jar
contains [MixinExtras](https://github.com/LlamaLad7/MixinExtras) (MIT).
