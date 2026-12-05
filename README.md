<p align="center">
  <img src="images/icon.png" alt="Customizable Elytras" width="160">
</p>

<h1 align="center">Customizable Elytras — Geyser</h1>

<p align="center">
  <b>Java 1.21.4 → 26.3 &nbsp;•&nbsp; Bedrock via Geyser &nbsp;•&nbsp; Unofficial port by GalaxyModz</b>
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/badge/Download-Latest%20release-2ea44f?style=for-the-badge&logo=github" alt="Download"></a>
  <a href="https://modrinth.com/datapack/nydro-customizable-elytras"><img src="https://img.shields.io/badge/Original%20datapack-Modrinth-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white" alt="Original datapack on Modrinth"></a>
  <a href="https://github.com/PlanetNydro/Customizable_Elytras_Datapack"><img src="https://img.shields.io/badge/Original%20source-GitHub-181717?style=for-the-badge&logo=github" alt="Original on GitHub"></a>
  <img src="https://img.shields.io/badge/Bedrock-Geyser-blue?style=for-the-badge" alt="Bedrock via Geyser">
</p>

---

## 🪽 What is it?

<img src="images/icon.png" alt="icon" width="96" align="right">

**[Customizable Elytras](https://modrinth.com/datapack/nydro-customizable-elytras)** is a datapack + resource pack by **[PlanetNydro](https://github.com/PlanetNydro)** that lets you give your elytra a **skin**, **dye** it like leather armor and put **armor trims** on it.

This is an **unofficial port** by **GalaxyModz** that brings all of that to **Bedrock players on Geyser servers**:

- 🎨 Every skin, colour, trim and broken look also shows up for Bedrock players, with the same textures
- 🧰 Bedrock players get a **menu** to apply skins and trims (Bedrock can't use these smithing recipes)
- 🕊️ Bedrock players can still **fly** with a skinned or trimmed elytra (with packetevents)
- ☕ Works with every Java version of the datapack, **1.21.4 → 26.3**

## 📸 What's included

<p align="center"><img src="images/skins.png" alt="All skins"></p>
<p align="center"><sub>All skins and colours: 16 legacy colours, Agnes Race, Poisonous Polytra, dragon, phantom and vex wings, dyed, and plain</sub></p>

<p align="center"><img src="images/wings.png" alt="Wings with trims"></p>
<p align="center"><sub>Worn wings on Bedrock, with and without trims (every pattern × every material)</sub></p>

<p align="center"><img src="images/trims.png" alt="Trim materials"></p>
<p align="center"><sub>Trimmed elytra icons, one for each trim material</sub></p>

| | Count |
|---|---|
| Skins & colours | 24 (incl. dyed and plain) |
| Trim patterns × materials | 18 × 11 |
| Bedrock items generated | 4 798 |

## ⚙️ How does it work?

**On Java** nothing changes. You still use the original datapack and resource pack from [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras), and the smithing table works exactly as before.

**On Bedrock (Geyser)**
- **Skins & colours:** the datapack gives every skin its own `item_model`. The Geyser mapping turns each one into a Bedrock item with the same icon and a wings attachable with the same texture.
- **Broken elytras** get the broken icon, like on Java.
- **Dyed elytras:** Geyser can see *that* an elytra is dyed but not *which* colour, so Bedrock shows the dyed design in its default (white) colour.
- **Trims:** Geyser can see the trim **material** but not the **pattern**. The companion plugin writes the pattern on the item as a hidden custom-model-data string (`elytratrim:<pattern>`), so the mapping can pick the right wings, for example `material = gold` **and** `pattern = bolt`. Java ignores this string.
- **Menu:** Bedrock can't use custom smithing ingredients ([GeyserMC/Geyser#4706](https://github.com/GeyserMC/Geyser/issues/4706)) and can't trim elytras in the smithing table. So Bedrock players holding an elytra get a **form** when they right-click a smithing table (or type `/elytra`). It reads the datapack's own recipes on your server, so costs are always the same as on Java.
- **Flying:** Bedrock only lets you glide with a plain vanilla elytra in your **own** chest slot. With packetevents installed, the plugin sends each Bedrock player their own chest slot as a plain elytra (same durability, enchantments and name). Everyone else still sees the real skin and trim. The real item on the server is never changed.

## 📥 Download

Get the files from the **[latest release](../../releases/latest)**:

| File | What it is | Where it goes |
|---|---|---|
| `CustomizableElytrasGeyser-1.0.0.jar` | Companion plugin (trim labels, Bedrock menu, glide fix) | `plugins/` |
| `CustomizableElytras_Geyser.mcpack` | Bedrock resource pack | Geyser's `packs` folder |
| `customizable_elytras.json` | Geyser item mappings | Geyser's `custom_mappings` folder |

You also need the **original datapack + resource pack** for your Minecraft version from [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras).

## 📋 Requirements

| | |
|---|---|
| **Server** | Paper **1.21.4 → 26.3** (or a Paper fork) |
| **Datapack** | Customizable Elytras for your version ([Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras)) |
| **Geyser** | With custom item mappings v2, `enable-custom-content: true` |
| **Floodgate** | For the Bedrock menu and the glide fix |
| **packetevents** | Optional: only for the glide fix (flying with skinned / trimmed elytras on Bedrock) |
| **Java** | 21 or newer |

## 🌉 Server setup

1. Install the **datapack** in your world's `datapacks` folder and set the **Java resource pack** as your server resource pack (both from Modrinth).
2. Put `CustomizableElytrasGeyser-1.0.0.jar` in `plugins/`. For the glide fix, also install **[packetevents](https://modrinth.com/plugin/packetevents)**.
3. Put `CustomizableElytras_Geyser.mcpack` in `plugins/Geyser-Spigot/packs/`.
4. Put `customizable_elytras.json` in `plugins/Geyser-Spigot/custom_mappings/`.
5. In Geyser's `config.yml`, make sure this is on:
   ```yaml
   enable-custom-content: true
   ```
   On newer Geyser versions this setting is under `gameplay:`.
6. **Fully restart** the server. Geyser only reads mappings at start-up.

## 🎮 Commands & config

| Command | What it does |
|---|---|
| `/elytra` (or `/elytras`, `/elytraskin`) | Bedrock: open the skins & trims menu (hold your elytra in your main hand) |
| `/elytra reload` | Reload the config (`elytrasgeyser.reload`, op) |

Bedrock players can also **right-click a smithing table** while holding an elytra. Sneak + right-click opens the normal smithing table.

```yaml
trim-labels: true                 # put the trim pattern on elytras for Bedrock (Java ignores it)
trim-label-prefix: 'elytratrim:'  # must match the mappings
bedrock-menu:
  enabled: true                   # /elytra for Bedrock players
  smithing-table: true            # right-click a smithing table with an elytra
glide-fix: true                   # needs Floodgate + packetevents
messages: …                       # every text in the menu
```

## 🔍 Java vs. Bedrock (Geyser)

| | Java | Bedrock via Geyser |
|---|---|---|
| All skins & colours | ✅ | ✅ |
| Broken look | ✅ | ✅ |
| Trims (pattern + material) | ✅ | ✅ with the companion plugin |
| Dyed elytras | ✅ any colour | ⚠️ dyed design in its default colour |
| Applying skins / trims | Smithing table | Menu (`/elytra` or smithing table) |
| Flying with a skinned / trimmed elytra | ✅ | ✅ with packetevents |
| Your own cape on a plain elytra | ✅ | ✅ (plain elytras stay vanilla) |

## ❓ Troubleshooting

| Problem | Fix |
|---|---|
| Bedrock players see a normal elytra | Check `enable-custom-content: true`, check the `.json` is in `custom_mappings`, and fully restart |
| Purple and black textures | The `.mcpack` is missing from `packs`, or the player declined the resource pack |
| Trims show on the icon but not the wings | The companion plugin isn't installed, or `trim-labels` is off |
| Bedrock players can't fly with a skinned elytra | Install packetevents (and Floodgate), keep `glide-fix: true` |
| The menu is empty | The datapack isn't loaded in your world (`/datapack list`) |

## 🛠️ Building it yourself

- **Plugin:** `gradle jar` → `build/libs/CustomizableElytrasGeyser-1.0.0.jar` (Java 21). It's built against the 1.21.4 API and uses Paper's data component API through reflection, so one jar runs from 1.21.4 to 26.x. GitHub Actions builds it on every push (*Actions → Artifacts*).
- **Bedrock pack + mappings:** `tools/generate.py` rebuilds them from the original datapack and the vanilla trim palettes:
  ```bash
  pip install pillow
  python3 tools/generate.py <Customizable_Elytras_Datapack folder> <vanilla assets/minecraft/textures> <output folder>
  ```
  Run it again when PlanetNydro adds new skins.

## 📁 What's in this repo

| Path | What it is |
|---|---|
| `src/main/java/…/ElytrasGeyser.java` | Start-up, `/elytra`, config |
| `src/main/java/…/TrimLabels.java` | Writes the trim pattern on elytras for Geyser |
| `src/main/java/…/BedrockMenu.java` | Bedrock forms for skins and trims, using the datapack's recipes |
| `src/main/java/…/GlideFix.java` | Lets Bedrock players fly with skinned / trimmed elytras (packetevents) |
| `src/main/java/…/Components.java` | Bridge to Paper's data component API (works on every version) |
| `geyser/CustomizableElytras_Geyser.mcpack` | Bedrock resource pack |
| `geyser/customizable_elytras.json` | Geyser item mappings |
| `tools/generate.py` | Generator for the Bedrock pack and mappings |
| `images/` | Pictures for this page |

## 🙏 Credits

- **Original datapack, resource pack, textures & idea:** **[PlanetNydro](https://github.com/PlanetNydro)** — [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras) · [GitHub](https://github.com/PlanetNydro/Customizable_Elytras_Datapack) · [Planet Minecraft](https://www.planetminecraft.com/data-pack/customizable-elytras-1-21-4/)
- **Race Suit (Agnes Race) skin:** from the Eerie Mojang Office Party event server by **Blockworks**
- **Bedrock / Geyser port, companion plugin & generator:** **GalaxyModz**
  - 📧 support@galaxymodz.com
  - 💬 Discord: GalaxyModz
  - 🐙 GitHub: [BetaDevlopment](https://github.com/BetaDevlopment)

Please support the original creator on [Modrinth](https://modrinth.com/datapack/nydro-customizable-elytras)!

## 📄 License

The original Customizable Elytras is MIT; this port is MIT too. See [LICENSE](LICENSE).

*Not affiliated with Mojang, Microsoft, GeyserMC, Blockworks or the original creator.*
