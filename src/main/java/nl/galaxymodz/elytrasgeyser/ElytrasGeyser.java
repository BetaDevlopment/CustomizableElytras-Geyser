package nl.galaxymodz.elytrasgeyser;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Geyser companion for two elytra datapacks:
 *  - Customizable Elytras by PlanetNydro (MIT): skins, dyes and trims on elytras.
 *  - Elytra Chestplates by Sammcb (MIT): an elytra on the back of a chestplate.
 * Each part only does something when that datapack's items exist on the server.
 * Bedrock / Geyser ports and this plugin: GalaxyModz.
 */
public final class ElytrasGeyser extends JavaPlugin implements Listener {

    private TrimLabels labels;
    private Object menu;      // SmithingMenu, only when Floodgate is installed
    private Object wings;     // WingSync, only with Geyser-Spigot + the ElytrasGeyser extension

    @Override
    public void onEnable() {
        saveDefaultConfig();
        labels = new TrimLabels(getConfig().getString("trim-label-prefix", "elytratrim:"));
        Components.labelPrefix = getConfig().getString("trim-label-prefix", "elytratrim:");
        if (!Components.available()) getLogger().warning("Paper data component API not found - trims on Bedrock wings and the Bedrock smithing table are disabled.");

        long every = Math.max(5, getConfig().getInt("trim-label-interval-ticks", 20));
        if (getConfig().getBoolean("trim-labels", true) && Components.available())
            Bukkit.getScheduler().runTaskTimer(this, () -> { for (Player p : Bukkit.getOnlinePlayers()) labels.sync(p); }, every, every);

        Bukkit.getScheduler().runTask(this, this::logPacks);   // after the datapacks are loaded

        boolean floodgate = Bukkit.getPluginManager().isPluginEnabled("floodgate");
        if (floodgate && getConfig().getBoolean("bedrock-smithing.enabled", true) && Components.available()) {
            SmithingMenu m = new SmithingMenu(this, labels); menu = m;
            getServer().getPluginManager().registerEvents(m, this);
            getLogger().info("Floodgate found: Bedrock players get their own smithing table (right-click a smithing table or /elytra).");
        }
        // Beta: native custom wings (Geyser extension + wings pack). Replaces the glide fix when it's active.
        String wingsMode = getConfig().getString("bedrock-wings", "auto").toLowerCase(java.util.Locale.ROOT);
        if (!wingsMode.equals("off") && Bukkit.getPluginManager().isPluginEnabled("Geyser-Spigot")) {
            try {
                if (WingSync.extensionLoaded()) {
                    WingTable table = WingTable.load();
                    if (table == null) getLogger().warning("wings.json is missing from the plugin jar, native wings are off.");
                    else {
                        wings = new WingSync(table);
                        Bukkit.getScheduler().runTaskTimer(this, (Runnable) wings, 20, 10);
                        getLogger().info("ElytrasGeyser extension found: native Bedrock wings on (beta). The glide fix is not needed and stays off.");
                        return;
                    }
                } else if (wingsMode.equals("on")) {
                    getLogger().warning("bedrock-wings is on, but the ElytrasGeyser extension is not in Geyser's extensions folder.");
                }
            } catch (Throwable t) {
                getLogger().warning("Native wings could not start (" + t + "), using the glide fix instead.");
                wings = null;
            }
        } else if (wingsMode.equals("on")) {
            getLogger().warning("bedrock-wings is on, but Geyser-Spigot is not on this server (Geyser on a proxy is not supported yet).");
        }

        String glide = getConfig().getString("glide-fix", "airborne").toLowerCase(java.util.Locale.ROOT);
        if (glide.equals("true")) glide = "airborne";
        boolean glideOn = !glide.equals("false") && !glide.equals("off");
        if (!floodgate) getLogger().info("Floodgate is not installed: no Bedrock glide fix or skin fix.");
        else if (!Bukkit.getPluginManager().isPluginEnabled("packetevents"))
            getLogger().warning("packetevents is not installed: Bedrock players can't fly with skinned elytras, and on newer Geyser builds worn skins show as a plain elytra. Install packetevents to fix both.");
        else {
            GlideState.always = glide.equals("always");
            GlideFix.glideEnabled = glideOn;
            GlideFix.register();
            if (glideOn && !GlideState.always) Bukkit.getScheduler().runTaskTimer(this, new AirWatcher(), 1, 1);
            getLogger().info("packetevents found: Bedrock skin fix on, glide fix " + (glideOn ? (GlideState.always ? "always" : "airborne") : "off") + ".");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("elytrasgeyser.reload")) { sender.sendMessage(msg("no-permission")); return true; }
            reloadConfig(); sender.sendMessage(msg("reloaded")); return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("debug")) {
            if (!sender.hasPermission("elytrasgeyser.reload")) { sender.sendMessage(msg("no-permission")); return true; }
            Player t = args.length >= 2 ? Bukkit.getPlayerExact(args[1]) : (sender instanceof Player sp ? sp : null);
            if (t == null) { sender.sendMessage("Player not found."); return true; }
            debug(sender, t); return true;
        }
        if (!(sender instanceof Player p)) { sender.sendMessage(msg("player-only")); return true; }
        if (menu == null) { p.sendMessage(msg("menu-unavailable")); return true; }
        if (!SmithingMenu.bedrock(p)) { p.sendMessage(msg("bedrock-only")); return true; }
        ((SmithingMenu) menu).open(p);
        return true;
    }

    @Override
    public void onDisable() {
        if (menu != null) ((SmithingMenu) menu).closeAll();
    }

    private void debug(CommandSender to, Player t) {
        org.bukkit.inventory.ItemStack chest = t.getInventory().getChestplate();
        org.bukkit.inventory.ItemStack hand = t.getInventory().getItemInMainHand();
        to.sendMessage("§6[ElytrasGeyser debug] §f" + t.getName() + " bedrock=" + SmithingMenu.bedrock(t)
                + " onGround=" + t.isOnGround() + " gliding=" + t.isGliding()
                + " plainForSelf=" + (glideOn() && (GlideState.always || GlideState.AIRBORNE.contains(t.getUniqueId())) && Components.handled(chest)) + " mode=" + (GlideState.always ? "always" : "airborne"));
        if (wings != null) to.sendMessage("§eNative wings (beta): §f" + java.util.Arrays.toString(((WingSync) wings).valuesFor(t))
                + " §7(skin, wing trim, chestplate, chestplate trim)");
        else to.sendMessage("§eNative wings (beta): §foff");
        to.sendMessage("§eChest: §f" + describe(chest));
        to.sendMessage("§eHand: §f" + describe(hand));
    }

    private static String describe(org.bukkit.inventory.ItemStack i) {
        if (i == null || i.getType().isAir()) return "empty";
        StringBuilder b = new StringBuilder(i.getType().name());
        Object model = Components.get(i, Components.type("ITEM_MODEL"));
        b.append(" item_model=").append(Components.keyString(model));
        b.append(" pack=").append(Components.chestplate(i) ? "elytra-chestplates" : Components.handled(i) ? "customizable-elytras" : "none");
        b.append(" trim=").append(Components.trimPattern(i));
        b.append(" dyed=").append(Components.has(i, Components.type("DYED_COLOR")));
        try {
            org.bukkit.inventory.meta.ItemMeta m = i.getItemMeta();
            b.append(" cmd=").append(m != null && m.hasCustomModelData() ? m.getCustomModelDataComponent().getStrings() : "[]");
        } catch (Throwable ignored) { }
        return b.toString();
    }

    private void logPacks() {
        boolean ce = Bukkit.getRecipe(new org.bukkit.NamespacedKey("nydros_colored_elytras", "black_elytra_smithing")) != null;
        boolean ec = Bukkit.getRecipe(new org.bukkit.NamespacedKey("elytrachestplates", "elytra_iron_chestplate_smithing")) != null;
        getLogger().info("Datapacks: Customizable Elytras " + (ce ? "found" : "not found") + ", Elytra Chestplates " + (ec ? "found" : "not found") + ".");
    }

    private boolean glideOn() { return getConfig().getString("glide-fix", "airborne").matches("(?i)airborne|always|true"); }

    String msg(String key) { return ChatColor.translateAlternateColorCodes('&', getConfig().getString("messages." + key, key)); }
}
