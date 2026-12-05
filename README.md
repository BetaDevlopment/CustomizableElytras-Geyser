<p align="center">
  <img src="images/icon.png" alt="Customizable Elytras" width="160">
</p>

<h1 align="center">Customizable Elytras for Geyser</h1>

<p align="center">
  Bedrock support for PlanetNydro's Customizable Elytras. Java 1.21.4 - 26.3.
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
- A small companion plugin that gives Bedrock players a menu to apply skins and trims, since they can't use these smithing recipes
- A fix so Bedrock players can actually fly with a skinned or trimmed elytra (needs packetevents)
- An ItemsAdder version of the Java resource pack, if your server uses ItemsAdder

This is not an official release from PlanetNydro, all credit for the original goes to them.

## Screenshots

<p align="center"><img src="images/skins.png" alt="All skins"></p>
<p align="center"><sub>All skins and colours: 16 legacy colours, Agnes Race, Poisonous Polytra, dragon, phantom and vex wings, dyed and plain</sub></p>

<p align="center"><img src="images/wings.png" alt="Wings with trims"></p>
<p align="center"><sub>Wings on Bedrock with and without trims</sub></p>

<p align="center"><img src="images/trims.png" alt="Trim materials"></p>
<p align="center"><sub>Trimmed elytra icons, one per trim material</sub></p>

In total that's 24 skins (including dyed and plain), 18 trim patterns and 11 trim materials, which comes down to 4798 Bedrock items.

## Downloads

Everything is on the [latest release](../../releases/latest).

| File | What it is | Where it goes |
|---|---|---|
| `CustomizableElytrasGeyser-1.0.0.jar` | Companion plugin | `plugins/` |
| `CustomizableElytras_Geyser.mcpack` | Bedrock resource pack | `plugins/Geyser-Spigot/packs/` |
| `customizable_elytras.json` | Geyser item mappings | `plugins/Geyser-Spigot/custom_mappings/` |
| `CustomizableElytras-ItemsAdder.zip` | Java resource pack as an ItemsAdder contents folder (optional) | `plugins/ItemsAdder/contents/` |

You still need the original datapack (and the Java resource pack, unless you use the ItemsAdder version) from [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras).

## Requirements

- Paper 1.21.4 - 26.3 (or a fork of Paper)
- Java 21
- The Customizable Elytras datapack for your version
- Geyser with `enable-custom-content: true`
- Floodgate, for the Bedrock menu and the glide fix
- packetevents, optional, only needed for the glide fix

## Setup

1. Put the datapack in your world's `datapacks` folder. Set the Java resource pack as your server resource pack, or use the ItemsAdder version (see below).
2. Put the plugin jar in `plugins/`. If you want Bedrock players to be able to fly with skinned elytras, also install [packetevents](https://modrinth.com/plugin/packetevents).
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
- **Menu.** Bedrock can't use custom smithing ingredients ([GeyserMC/Geyser#4706](https://github.com/GeyserMC/Geyser/issues/4706)) and can't trim an elytra in the smithing table. So when a Bedrock player right-clicks a smithing table while holding an elytra (or types `/elytra`) they get a form instead. It reads the recipes from the datapack on your server, so the costs are the same as on Java.
- **Flying.** Bedrock only lets you glide if the item in your own chest slot is a plain vanilla elytra. With packetevents installed, the plugin sends each Bedrock player their own chest slot as a plain elytra (same durability, enchants and name). Other players still see the real skin and trim, and the actual item on the server is never touched.

## Commands

| Command | Description |
|---|---|
| `/elytra` (`/elytras`, `/elytraskin`) | Opens the skins and trims menu for Bedrock players. Hold the elytra in your main hand. |
| `/elytra reload` | Reloads the config. Permission `elytrasgeyser.reload` (op by default) |

Bedrock players can also right-click a smithing table while holding an elytra. Sneak + right-click opens the normal smithing table.

## Config

```yaml
trim-labels: true                 # writes the trim pattern on elytras for Bedrock
trim-label-prefix: 'elytratrim:'  # has to match the mappings
bedrock-menu:
  enabled: true                   # /elytra for Bedrock players
  smithing-table: true            # menu when right-clicking a smithing table with an elytra
glide-fix: true                   # needs Floodgate + packetevents
messages: ...                     # all the menu texts
```

## Java vs Bedrock

| | Java | Bedrock |
|---|---|---|
| Skins and colours | Yes | Yes |
| Broken look | Yes | Yes |
| Trims | Yes | Yes, with the plugin |
| Dyed elytras | Any colour | Default colour only |
| Applying skins and trims | Smithing table | `/elytra` or smithing table menu |
| Flying with a skinned elytra | Yes | Yes, with packetevents |
| Capes on a plain elytra | Yes | Yes |

## Troubleshooting

**Bedrock players see a normal elytra.** Check that `enable-custom-content` is on, the json is in `custom_mappings`, and that you did a full restart.

**Purple and black textures on Bedrock.** The `.mcpack` isn't in the `packs` folder, or the player declined the resource pack.

**Trims show on the icon but not on the wings.** The plugin isn't installed, or `trim-labels` is turned off.

**Bedrock players can't fly with a skinned elytra.** Install packetevents and Floodgate and keep `glide-fix: true`.

**The menu is empty.** The datapack isn't loaded, check `/datapack list`.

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
| `src/main/java/.../BedrockMenu.java` | Bedrock forms for skins and trims |
| `src/main/java/.../GlideFix.java` | Lets Bedrock players fly with skinned elytras |
| `src/main/java/.../Components.java` | Reflection bridge to Paper's data component API |
| `geyser/` | Bedrock pack and Geyser mappings |
| `itemsadder/` | Java resource pack as an ItemsAdder contents folder |
| `tools/generate.py` | Generates the Bedrock pack and mappings |
| `images/` | Images for this readme |

## Credits

- Original datapack, resource pack, textures and idea: [PlanetNydro](https://github.com/PlanetNydro) ([Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras), [GitHub](https://github.com/PlanetNydro/Customizable_Elytras_Datapack), [Planet Minecraft](https://www.planetminecraft.com/data-pack/customizable-elytras-1-21-4/))
- Race Suit (Agnes Race) skin: from the Eerie Mojang Office Party event server by Blockworks
- Bedrock port, plugin and ItemsAdder version: GalaxyModz

If you like the elytras, go support PlanetNydro on [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras).

Questions or problems? Open an issue, mail support@galaxymodz.com or find me on Discord (GalaxyModz).

## License

MIT, same as the original. See [LICENSE](LICENSE).

Not affiliated with Mojang, Microsoft, GeyserMC, Blockworks or PlanetNydro.
