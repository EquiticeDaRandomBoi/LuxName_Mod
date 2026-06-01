# LuxName

A Fabric mod that lets you rename items using `&` color and formatting codes directly from chat. No server mod needed — runs entirely on your client.

## Usage

Hold the item you want to rename in your main hand, then type in chat:

```
/rename &cRed Sword
/rename &6&lGold Bold Axe
/rename &b&oFrost Blade
```

To clear a rename:

```
/rename clear
```

## Color Codes

| Code | Color |
|------|-------|
| `&0` | Black |
| `&1` | Dark Blue |
| `&2` | Dark Green |
| `&3` | Dark Aqua |
| `&4` | Dark Red |
| `&5` | Dark Purple |
| `&6` | Gold |
| `&7` | Gray |
| `&8` | Dark Gray |
| `&9` | Blue |
| `&a` | Green |
| `&b` | Aqua |
| `&c` | Red |
| `&d` | Light Purple |
| `&e` | Yellow |
| `&f` | White |

## Formatting Codes

| Code | Effect |
|------|--------|
| `&k` | Obfuscated |
| `&l` | Bold |
| `&m` | Strikethrough |
| `&n` | Underline |
| `&o` | Italic |
| `&r` | Reset |

Use `&&` to write a literal ampersand.

## Notes

- Renames are visual only — other players without the mod see the original item name.
- Singleplayer renames are tied to the specific item (UUID-based) and persist across sessions.
- Multiplayer renames are tied to the item's inventory slot and persist across reconnects as long as the item stays in the same slot.

## Compatibility

| Minecraft | Loader |
|-----------|--------|
| 1.21 – 1.21.11 | Fabric |
| 26.1 – 26.1.2 | Fabric |

## Building

**1.21.x** (requires JDK 21):
```
cd v1.21
.\gradlew.bat build
```

**26.1.x** (requires JDK 25):
```
cd v26.1
.\gradlew.bat build
```
