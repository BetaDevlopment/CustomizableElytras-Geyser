<p align="center">
  <img src="images/icon.png" alt="Customizable Elytras" width="160">
</p>

<h1 align="center">Customizable Elytras for Geyser</h1>

<p align="center">
  Bedrock support for PlanetNydro's Customizable Elytras. Releases for 1.21.4 and 26.x.
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/badge/Download-Latest%20release-2ea44f?style=for-the-badge&logo=github" alt="Download"></a>
  <a href="https://modrinth.com/datapack/nydro-customizable-elytras"><img src="https://img.shields.io/badge/Original%20datapack-Modrinth-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white" alt="Original datapack on Modrinth"></a>
  <a href="https://github.com/PlanetNydro/Customizable_Elytras_Datapack"><img src="https://img.shields.io/badge/Original%20source-GitHub-181717?style=for-the-badge&logo=github" alt="Original on GitHub"></a>
</p>

---

## About

[Customizable Elytras](https://modrinth.com/datapack/nydro-customizable-elytras) is a datapack and resource pack made by [PlanetNydro](https://github.com/PlanetNydro). It lets you put skins on your elytra, dye it like leather armor and add armor trims to it.

It only works on Java though, so I made this port to get it working for Bedrock players on Geyser servers too. It has:

- A Bedrock pack + Geyser mappings, so all skins, colours, trims and the broken look show up on Bedrock with the same textures
- A companion plugin that gives Bedrock players a working smithing table, since the real one on Bedrock refuses these recipes
- A fix so Bedrock players can actually fly with a skinned or trimmed elytra (needs packetevents)
- An ItemsAdder version of the Java resource pack, if your server uses ItemsAdder

This is not an official release from PlanetNydro, all credit for the original goes to them.

> **Also using Elytra Chestplates?** Since 1.3.0 the same plugin also handles [Elytra Chestplates](https://modrinth.com/datapack/elytra-chestplates) by Sammcb (an elytra on the back of a chestplate). The Bedrock pack and mappings for that one are in [ElytraChestplates-Geyser](https://github.com/BetaDevlopment/ElytraChestplates-Geyser). Use one plugin jar for both, don't install it twice.

## The datapack

Quick rundown of what the original datapack does, so you know what you're getting. Images on this part are from the [Modrinth page](https://modrinth.com/datapack/nydro-customizable-elytras/gallery) by PlanetNydro.

<p align="center"><img src="https://cdn.modrinth.com/data/aaufBgWC/images/f48be125e863afaaec4f1f97f6587a2237f904fa.png" alt="Elytra inventory textures" width="600"></p>

**Dyeing.** You can dye an elytra in a crafting table, the same way you dye leather armor. Mix dyes for any colour you want. Dye washes off in a cauldron.

**Skins.** Put an elytra in a smithing table with one of the items below to give it a skin. Unlike dye, a skin replaces your cape texture. No smithing template is needed.

**Trims.** Elytras can take armor trims like any other armor piece, and trims work on top of skins too. Some skins have their own design, so a trim might not line up perfectly on those.

**Legacy colours.** The 16 coloured elytras from the first version of the datapack are still there as skins. They're more vibrant than dyed elytras, and you don't need phantom membrane for them anymore.

<p align="center">
  <img src="https://cdn.modrinth.com/data/aaufBgWC/images/8d7014aeb7ae8a8752585a2b0d2eb0e29b0510eb_350.webp" alt="Legacy elytras" width="32%">
  <img src="https://cdn.modrinth.com/data/aaufBgWC/images/cb87d761acce1bf0ba4d50c97be814bcce3eff32_350.webp" alt="Dyed elytras" width="32%">
  <img src="https://cdn.modrinth.com/data/aaufBgWC/images/190710617498b26636f509ec6cfd376ddbe95e43_350.webp" alt="Elytra trims" width="32%">
</p>
<p align="center"><sub>Legacy colours, dyed elytras and trims</sub></p>

<p align="center"><img src="https://cdn.modrinth.com/data/aaufBgWC/images/93a89d9d8eedd0511dc5ef8b17cc19ae3558de65_350.webp" alt="Elytra skins" width="60%"></p>
<p align="center"><sub>The special skins</sub></p>

<p align="center"><img src="https://cdn.modrinth.com/data/aaufBgWC/images/0cbe49ca61f980221887c930e06a0ff2f6a51727.png" alt="Legacy vs dyed" width="600"></p>
<p align="center"><sub>Legacy skins vs dyed. Legacy is more vibrant, dye gives you way more freedom.</sub></p>

### Smithing recipes

Elytra + one of these items in a smithing table:

| Item | Result |
|---|---|
| Any of the 16 dyes | Legacy elytra in that colour |
| Sugar | Agnes Race (race suit) |
| Poisonous Potato | Poisonous Polytra |
| Dragon's Breath | Dragon wings |
| Phantom Membrane | Phantom wings |
| Iron Sword | Vex wings |
| Nothing | Removes the skin |
| Clock | Removes the trim |

<p align="center">
  <img src="https://cdn.modrinth.com/data/aaufBgWC/images/276e8343fd84e705170ee52c9537bee8108854cf.png" alt="Legacy colour recipes" width="49%">
  <img src="https://cdn.modrinth.com/data/aaufBgWC/images/09645a1591c2348731173169944cef78a8f6c767.png" alt="Skin recipes" width="49%">
</p>

On Bedrock it works the same way, with the same items, in the plugin's own smithing table (see below).

## Bedrock screenshots

<p align="center"><img src="images/skins.png" alt="All skins"></p>
<p align="center"><sub>All skins and colours: 16 legacy colours, Agnes Race, Poisonous Polytra, dragon, phantom and vex wings, dyed and plain</sub></p>

<p align="center"><img src="images/wings.png" alt="Wings with trims"></p>
<p align="center"><sub>Wings on Bedrock with and without trims</sub></p>

<p align="center"><img src="images/trims.png" alt="Trim materials"></p>
<p align="center"><sub>Trimmed elytra icons, one per trim material</sub></p>

In total that's 24 skins (including dyed and plain), 18 trim patterns and 11 trim materials, which comes down to 4798 Bedrock items.

## Downloads

There are two releases, pick the one for your server version:

| Release | For | Tested on |
|---|---|---|
| **1.21.4** | Paper 1.21.4 | 1.21.4 |
| **26.x** | Paper 26.1 and newer | 26.1.2 |

Both come from the [releases page](../../releases) and have the same files, only the datapack is different:

| File | What it is | Where it goes |
|---|---|---|
| `CustomizableElytrasGeyser-1.3.0.jar` | Companion plugin (same jar in both releases) | `plugins/` |
| `CustomizableElytras_Geyser.mcpack` | Bedrock resource pack | `plugins/Geyser-Spigot/packs/` |
| `customizable_elytras.json` | Geyser item mappings | `plugins/Geyser-Spigot/custom_mappings/` |
| `CustomizableElytras-ItemsAdder.zip` | Java resource pack as an ItemsAdder contents folder (optional) | `plugins/ItemsAdder/contents/` |
| `CustomizableElytras_datapack_1.21.4.zip` **or** `CustomizableElytras_datapack_26.x.zip` | The datapack for your version | `world/datapacks/` |

Don't mix them up: the 26.x datapack doesn't fully load on 1.21.4 (the Poisonous Polytra, dragon, phantom and vex wing recipes and dyeing fail), and the 1.21.4 one doesn't fully load on 26.x. The 1.21.4 version is the same datapack with only those parts changed: the item names use the 1.21.4 text format, and dyeing goes through the vanilla armor dye recipe (elytra is added to the `dyeable` tag). The 26.x one is the original datapack by PlanetNydro, unchanged.

If you don't use the ItemsAdder version, you also need the Java resource pack from [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras).

### Other versions

Need it for a version that isn't listed, or doesn't work on yours? [Open an issue](../../issues/new) with your server version (the `This server is running Paper version ...` line from your log) and I'll look at making a release for it.

## Requirements

- Paper 1.21.4 or 26.x (or a fork of Paper)
- Java 21
- The Customizable Elytras datapack for your version
- Geyser with `enable-custom-content: true`
- Floodgate, for the Bedrock smithing table and the glide fix
- packetevents, strongly recommended. Needed to fly with skinned elytras on Bedrock, and on Geyser builds from November 2026 and newer also needed to see worn skins at all (see How it works)

## Setup

1. Put the datapack for your version in your world's `datapacks` folder. Set the Java resource pack as your server resource pack, or use the ItemsAdder version (see below).
2. Put the plugin jar in `plugins/` and install [packetevents](https://modrinth.com/plugin/packetevents).
3. Put the `.mcpack` in `plugins/Geyser-Spigot/packs/`.
4. Put `customizable_elytras.json` in `plugins/Geyser-Spigot/custom_mappings/`.
5. Turn on custom content in Geyser's `config.yml` (on newer Geyser versions it's under `gameplay:`):
   ```yaml
   enable-custom-content: true
   ```
6. Restart the server fully. Geyser only loads mappings on startup, a reload is not enough.

### ItemsAdder

If you use ItemsAdder you don't need to host the Java resource pack yourself, ItemsAdder merges it into its own pack.

1. Unzip `CustomizableElytras-ItemsAdder.zip` and copy the `customizable_elytras` folder into `plugins/ItemsAdder/contents/`.
2. Run `/iazip`.

The files are the same as the original pack. The only thing added is `assets/minecraft/atlases/blocks.json`, because on 1.21.4 up to the later 1.21.x versions item textures still go through the blocks atlas. Without it the trim icons in your inventory would be purple and black on those versions. Newer versions just ignore it.

If another pack on your server also changes `minecraft/items/elytra.json` or `minecraft/equipment/elytra.json`, only one of them will load, so you'll have to merge them.

## How it works

On Java nothing changes. You use the datapack and the smithing table like normal.

For Bedrock:

- **Skins and colours.** The datapack gives each skin its own `item_model`. The mapping turns each of those into a Bedrock item with the same icon and the same wings texture.
- **Broken elytras** get the broken icon, same as Java.
- **Dyed elytras.** Geyser can see that an elytra is dyed, but not what colour. So Bedrock shows the dyed design in its default white.
- **Trims.** Geyser can read the trim material but not the pattern. The plugin writes the pattern on the item as a custom model data string (`elytratrim:<pattern>`) and the mapping checks for both, e.g. material gold + pattern bolt. Java doesn't use this string so it doesn't change anything there.
- **Smithing table.** The Bedrock client checks smithing ingredients itself and refuses anything it doesn't know ([GeyserMC/Geyser#4706](https://github.com/GeyserMC/Geyser/issues/4706)), so dyes, sugar, a clock etc. can't go in the real smithing table, and elytras can't be trimmed there. So when a Bedrock player right-clicks a smithing table, the plugin opens its own smithing table instead. Same slots (template, base, addition, result), you drag the items in yourself, the result shows up right away and taking it uses one of each, like vanilla. Shift-click works, and your items come back when you close it. The server works out the result with every smithing recipe it has: the elytra skins, trims, netherite upgrades and recipes from other plugins or datapacks. Java players keep the normal smithing table.
- **How it looks.** The Bedrock pack draws this menu as a smithing table, with the hammer icon, slot icons and arrow, on both the desktop and the touch layout. It only does that for this menu (the plugin puts an invisible marker in the title), every other chest looks normal. If the UI part doesn't load for some reason, players get the same menu as a small chest with the slots in the same spots, so it always works.
- **Flying.** Bedrock only lets you glide if the item in your own chest slot is a plain vanilla elytra. There's no way around that check, so with packetevents installed the plugin sends a Bedrock player their own chest slot as a plain elytra (same durability, enchants and name) while they're in the air. Once they land they see their own skin again. Other players always see the real skin and trim, and the actual item on the server is never touched. Set `glide-fix: always` if you'd rather have it plain all the time. This only touches elytras from Customizable Elytras: custom elytras from other plugins or packs (ItemsAdder and so on) are left alone, so they keep their own look.
- **Newer Geyser builds.** Since November 2026 Geyser shows every elytra (anything with the `glider` component) in a chest slot as a plain Bedrock elytra, for the wearer and for everyone watching, so Bedrock players can glide with custom gliders ([GeyserMC/Geyser#6862](https://github.com/GeyserMC/Geyser/pull/6862)). That hides the skins. With packetevents the plugin removes the `glider` component from the packets Bedrock players get, so Geyser shows the skin again, and only gives them a plain elytra when they're in the air. Without packetevents, worn skins look plain on those Geyser builds.

## Commands

| Command | Description |
|---|---|
| `/elytra` (`/elytras`, `/elytraskin`) | Opens the smithing table for Bedrock players, without needing a block |
| `/elytra reload` | Reloads the config. Permission `elytrasgeyser.reload` (op by default) |
| `/elytra debug [player]` | Shows what the plugin sees on a player's elytra (skin, trim, on ground, glide fix). Same permission |

Bedrock players get it when they right-click any smithing table. Sneak + right-click with an item in your hand places the item, like vanilla.

## Config

```yaml
trim-labels: true                 # writes the trim pattern on elytras for Bedrock
trim-label-prefix: 'elytratrim:'  # has to match the mappings
bedrock-smithing:
  enabled: true                   # Bedrock smithing table (needs Floodgate)
  smithing-table: true            # open it when right-clicking a smithing table (/elytra always works)
  title: 'Smithing Table'
glide-fix: airborne               # airborne, always or off. Needs Floodgate + packetevents
messages: ...                     # chat messages
```

## Java vs Bedrock

| | Java | Bedrock |
|---|---|---|
| Skins and colours | Yes | Yes |
| Broken look | Yes | Yes |
| Trims | Yes | Yes, with the plugin |
| Dyed elytras | Any colour | Default colour only |
| Applying skins and trims | Smithing table | Smithing table (plugin version) |
| Flying with a skinned elytra | Yes | Yes, with packetevents (your own wings look plain while flying) |
| Capes on a plain elytra | Yes | Yes |

## Native wings on Bedrock (beta)

> **Beta, on the `wings-beta` branch.** Not tested on a live server yet.

Bedrock can only glide with a vanilla elytra, so with the glide fix you see your own elytra as a plain one while flying. The beta fixes that with a small Geyser extension:

- Geyser already sends every worn elytra (and elytra chestplate) to Bedrock as a vanilla elytra, so gliding is native.
- The **ElytrasGeyser extension** (`ElytrasGeyserExtension-<version>.jar` in `plugins/Geyser-Spigot/extensions/`) adds four numbers to every Bedrock player: wing skin, wing trim, chestplate and chestplate trim. It also loads a small pack that draws the vanilla elytra according to those numbers.
- The plugin sets the numbers for everyone near each Bedrock player, the player themselves included.

So everyone, the wearer too, sees the real skin, trim or elytra chestplate, also while flying. When the extension is installed the glide fix isn't used (`bedrock-wings: auto` in the config). Needs Geyser-Spigot 2.12+ on the same server; Geyser on a proxy isn't supported yet.

The wings pack and its id table are made with `tools/generate_wings.py <vanilla 26.x textures> <output folder>` and committed in `geyser/`.

## Together with Elytra Chestplates

You can run both datapacks on one server. The plugin handles both, there's nothing to set up.

**Making an elytra chestplate:** in a smithing table put a **phantom membrane** in the template slot, a **chestplate** in the base slot (leather, chainmail, iron, gold, diamond, netherite, or copper from 1.21.9) and an **elytra** in the addition slot. You get the same chestplate, with its enchantments, trim and durability, plus the elytra on its back. The elytra is used up and can't be taken off again. Bedrock players do the same in the plugin's smithing table. More in the [Elytra Chestplates for Geyser README](https://github.com/BetaDevlopment/ElytraChestplates-Geyser#how-to-make-one).

On Java, both resource packs have files at `minecraft/textures/trims/entity/wings/`. In Elytra Chestplates those are empty (so trims don't show on the wings of an elytra chestplate), in Customizable Elytras they're the real trim textures. Put the **Customizable Elytras pack above Elytra Chestplates**, otherwise trims on elytras stop showing on Java. The only side effect is that a trimmed elytra chestplate then also shows the trim on its wings on Java.

## Troubleshooting

**Bedrock players see a normal elytra.** Check that `enable-custom-content` is on, the json is in `custom_mappings`, and that you did a full restart.

**Purple and black textures on Bedrock.** The `.mcpack` isn't in the `packs` folder, or the player declined the resource pack.

**Trims show on the icon but not on the wings.** The plugin isn't installed, or `trim-labels` is turned off.

**Worn elytras look plain on Bedrock (icon in the inventory is fine).** You're on a newer Geyser build. Install packetevents, the plugin fixes it (see How it works).

**Bedrock players can't fly with a skinned elytra.** Install packetevents and Floodgate and don't set `glide-fix` to `off`. If gliding sometimes doesn't start, try `glide-fix: always`.

**No result in the Bedrock smithing table.** Check the datapack is loaded with `/datapack list`. A red barrier in the middle means there's no recipe for those items.

**The Bedrock smithing table looks like a chest.** The UI part of the pack didn't load. Check the `.mcpack` is the newest one, and that no other pack on the server also changes `chest_screen.json` or `pocket_containers.json`. It still works like this, it just looks different.

**Trim icons are purple and black on Java with ItemsAdder.** Make sure `blocks.json` from the ItemsAdder folder made it into the generated pack.

## Building

The plugin builds with `gradle jar` (Java 21), the jar ends up in `build/libs/`. It's compiled against the 1.21.4 API and uses Paper's data component API through reflection, so the same jar works from 1.21.4 to 26.x. GitHub Actions also builds it on every push, you can grab it under Actions > Artifacts.

The Bedrock pack and mappings are made with `tools/generate.py`:

```bash
pip install pillow
python3 tools/generate.py <Customizable_Elytras_Datapack folder> <vanilla assets/minecraft/textures> <output folder>
```

Run it again if PlanetNydro adds new skins.

## Repo layout

| Path | |
|---|---|
| `src/main/java/.../ElytrasGeyser.java` | Startup, `/elytra`, config |
| `src/main/java/.../TrimLabels.java` | Writes the trim pattern on elytras for Geyser |
| `src/main/java/.../SmithingMenu.java` | Smithing table for Bedrock players |
| `src/main/java/.../AirWatcher.java` | Checks when Bedrock players are in the air, for the glide fix |
| `src/main/java/.../GlideFix.java` | Lets Bedrock players fly with skinned elytras |
| `src/main/java/.../Components.java` | Reflection bridge to Paper's data component API |
| `geyser/` | Bedrock pack and Geyser mappings |
| `itemsadder/` | Java resource pack as an ItemsAdder contents folder |
| `datapacks/1.21.4/` | The datapack, fixed for 1.21.4 |
| `datapacks/26.x/` | The original datapack for 26.x |
| `tools/generate.py` | Generates the Bedrock pack and mappings |
| `tools/bedrock_ui/` | Bedrock UI files that make the plugin's menu look like a smithing table |
| `images/` | Images for this readme |

## Credits

- Original datapack, resource pack, textures, Modrinth images and idea: [PlanetNydro](https://github.com/PlanetNydro) ([Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras), [GitHub](https://github.com/PlanetNydro/Customizable_Elytras_Datapack), [Planet Minecraft](https://www.planetminecraft.com/data-pack/customizable-elytras-1-21-4/))
- Race Suit (Agnes Race) skin: from the Eerie Mojang Office Party event server by Blockworks
- Bedrock port, plugin and ItemsAdder version: GalaxyModz

If you like the elytras, go support PlanetNydro on [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras).

Questions, problems or another version needed? [Open an issue](../../issues), mail support@galaxymodz.com or find me on Discord (GalaxyModz).

## License

MIT, same as the original. See [LICENSE](LICENSE).

Not affiliated with Mojang, Microsoft, GeyserMC, Blockworks or PlanetNydro.
