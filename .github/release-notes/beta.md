**Beta — not tested on a live server yet.** Try it on a test server first. For a stable version, use [1.3.0](https://github.com/BetaDevlopment/CustomizableElytras-Geyser/releases/tag/v1.3.0-26.x).

## beta.3

- The Bedrock smithing table now also gets its smithing-table look when a server strips the invisible title marker: any chest titled with "Smithing Table" uses it. If it still looks like a chest, another pack on the server overrides `chest_screen.json` / `pocket_containers.json`.
- Bedrock pack version bumped, so clients download the new UI.
- Shift-click in the Bedrock smithing table now puts an item in the slot that fits with what's already there. Before, an elytra could land in the base slot, so an elytra chestplate (phantom membrane + chestplate + elytra) had no result.

## beta.2

- Fixed: `UUID id cannot be null` spam in the console while a Bedrock player is still logging in (WingSync now skips connections without a Java UUID yet)

## What's new: native wings on Bedrock

Until now, Bedrock players saw their own elytra as a plain one while flying, because Bedrock can only glide with a vanilla elytra. This beta fixes that.

Geyser already sends every worn elytra to Bedrock as a vanilla one, so gliding works. The new **ElytrasGeyser extension** adds a few numbers to every Bedrock player and loads a small pack that draws that vanilla elytra with the right skin, trim, chestplate and chestplate trim. The plugin sets those numbers. So:

- **Everyone sees the real look, the wearer included**, also while flying and in third person
- **Gliding is 100% native**, no packet tricks and no packetevents needed for it
- Works for **Customizable Elytras** (skins, dyed, trims) and **[Elytra Chestplates](https://github.com/BetaDevlopment/ElytraChestplates-Geyser)** (chestplate + wings, trims, darker trims like Java)

Without the extension, the plugin works exactly like 1.3.0 (glide fix with packetevents).

## Files

| File | Where it goes |
|---|---|
| `CustomizableElytrasGeyser-2.0.0-beta.3.jar` | `plugins/` |
| `ElytrasGeyserExtension-2.0.0-beta.3.jar` | `plugins/Geyser-Spigot/extensions/` (new) |
| `CustomizableElytras_Geyser.mcpack` | `plugins/Geyser-Spigot/packs/` |
| `customizable_elytras.json` | `plugins/Geyser-Spigot/custom_mappings/` |
| `CustomizableElytras_datapack_26.x.zip` or `_1.21.4.zip` | `world/datapacks/` |
| `CustomizableElytras-ItemsAdder.zip` | `plugins/ItemsAdder/contents/` (optional) |

The extension loads its own wings pack, there's no extra `.mcpack` to install.

## Requirements

- Paper 1.21.4 to 26.x, Java 21+
- **Geyser-Spigot 2.12+ on the same server** (Geyser on a proxy isn't supported yet) and Floodgate
- A Geyser build that sends worn gliders as a vanilla elytra (November 2026 or newer)

## Known limits

- In your **own** chest slot the icon is a plain elytra (that's the item Bedrock gets, so it can glide). In the rest of the inventory, in your hand and on others it shows the real item.
- Only one pack can change the vanilla elytra's look. Other packs that do this too (for example KaizerHUD's elytras) will clash with it.
- Capes on a plain elytra: not tested yet with the new pack.

`/elytra debug <player>` shows the numbers the plugin sends for that player. Please report what you see!
