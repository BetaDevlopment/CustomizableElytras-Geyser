package nl.galaxymodz.elytrasgeyser;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * For glide-fix "airborne": keeps track of which Bedrock players with an elytra on are in the air.
 * In the air they get a plain elytra sent (so they can glide), after landing they see their own skin again.
 */
final class AirWatcher implements Runnable {
    private static final int LAND_TICKS = 6;   // wait a bit after landing so a bounce doesn't flicker
    private final Map<UUID, Integer> grounded = new HashMap<>();

    @Override
    public void run() {
        for (Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            ItemStack chest = p.getInventory().getChestplate();
            boolean wearing = chest != null && chest.getType() == Material.ELYTRA && SmithingMenu.bedrock(p);
            boolean wasAir = GlideFix.AIRBORNE.contains(id);
            if (!wearing) {
                grounded.remove(id);
                if (wasAir) GlideFix.AIRBORNE.remove(id);
                continue;
            }
            boolean air = p.isGliding() || !p.isOnGround();
            if (air) {
                grounded.put(id, 0);
                if (!wasAir) { GlideFix.AIRBORNE.add(id); p.updateInventory(); }
            } else if (wasAir) {
                int t = grounded.merge(id, 1, Integer::sum);
                if (t >= LAND_TICKS) { GlideFix.AIRBORNE.remove(id); grounded.remove(id); p.updateInventory(); }
            }
        }
        grounded.keySet().removeIf(id -> org.bukkit.Bukkit.getPlayer(id) == null);
        GlideFix.AIRBORNE.removeIf(id -> org.bukkit.Bukkit.getPlayer(id) == null);
    }
}
