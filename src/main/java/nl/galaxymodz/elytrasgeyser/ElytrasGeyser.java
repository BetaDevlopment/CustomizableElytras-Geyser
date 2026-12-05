package nl.galaxymodz.elytrasgeyser;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Customizable Elytras - Geyser companion.
 * Original datapack + resource pack: Customizable Elytras by PlanetNydro (MIT).
 * Bedrock / Geyser port and this plugin: GalaxyModz.
 */
public final class ElytrasGeyser extends JavaPlugin implements Listener {

    private TrimLabels labels;
    private Object menu;      // SmithingMenu, only when Floodgate is installed

    @Override
    public void onEnable() {
        saveDefaultConfig();
        labels = new TrimLabels(getConfig().getString("trim-label-prefix", "elytratrim:"));
        Components.labelPrefix = getConfig().getString("trim-label-prefix", "elytratrim:");
        if (!Components.available()) getLogger().warning("Paper data component API not found - trims on Bedrock wings and the Bedrock smithing table are disabled.");

        long every = Math.max(5, getConfig().getInt("trim-label-interval-ticks", 20));
        if (getConfig().getBoolean("trim-labels", true) && Components.available())
            Bukkit.getScheduler().runTaskTimer(this, () -> { for (Player p : Bukkit.getOnlinePlayers()) labels.sync(p); }, every, every);

        boolean floodgate = Bukkit.getPluginManager().isPluginEnabled("floodgate");
        if (floodgate && getConfig().getBoolean("bedrock-smithing.enabled", true) && Components.available()) {
            SmithingMenu m = new SmithingMenu(this, labels); menu = m;
            getServer().getPluginManager().registerEvents(m, this);
            getLogger().info("Floodgate found: Bedrock players get their own smithing table (right-click a smithing table or /elytra).");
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
                + " plainForSelf=" + (glideOn() && (GlideState.always || GlideState.AIRBORNE.contains(t.getUniqueId())) && chest != null && Components.ours(chest)) + " mode=" + (GlideState.always ? "always" : "airborne"));
        to.sendMessage("§eChest: §f" + describe(chest));
        to.sendMessage("§eHand: §f" + describe(hand));
    }

    private static String describe(org.bukkit.inventory.ItemStack i) {
        if (i == null || i.getType().isAir()) return "empty";
        StringBuilder b = new StringBuilder(i.getType().name());
        Object model = Components.get(i, Components.type("ITEM_MODEL"));
        b.append(" item_model=").append(Components.keyString(model));
        b.append(" fromThisPack=").append(i.getType() == org.bukkit.Material.ELYTRA && Components.ours(i));
        b.append(" trim=").append(Components.trimPattern(i));
        b.append(" dyed=").append(Components.has(i, Components.type("DYED_COLOR")));
        try {
            org.bukkit.inventory.meta.ItemMeta m = i.getItemMeta();
            b.append(" cmd=").append(m != null && m.hasCustomModelData() ? m.getCustomModelDataComponent().getStrings() : "[]");
        } catch (Throwable ignored) { }
        return b.toString();
    }

    private boolean glideOn() { return getConfig().getString("glide-fix", "airborne").matches("(?i)airborne|always|true"); }

    String msg(String key) { return ChatColor.translateAlternateColorCodes('&', getConfig().getString("messages." + key, key)); }
}
