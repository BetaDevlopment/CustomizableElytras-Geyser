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
        if (!glide.equals("false") && !glide.equals("off")) {
            if (!floodgate) getLogger().info("Glide fix off: Floodgate is not installed.");
            else if (!Bukkit.getPluginManager().isPluginEnabled("packetevents")) getLogger().info("Glide fix off: install packetevents to let Bedrock players fly with skinned or trimmed elytras.");
            else {
                GlideFix.always = glide.equals("always");
                GlideFix.register();
                if (!GlideFix.always) Bukkit.getScheduler().runTaskTimer(this, new AirWatcher(), 1, 1);
                getLogger().info("packetevents found: glide fix on for Bedrock players (" + (GlideFix.always ? "always" : "airborne") + ").");
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("elytrasgeyser.reload")) { sender.sendMessage(msg("no-permission")); return true; }
            reloadConfig(); sender.sendMessage(msg("reloaded")); return true;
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

    String msg(String key) { return ChatColor.translateAlternateColorCodes('&', getConfig().getString("messages." + key, key)); }
}
