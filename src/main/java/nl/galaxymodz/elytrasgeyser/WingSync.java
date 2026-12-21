package nl.galaxymodz.elytrasgeyser;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.connection.GeyserConnection;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserIntEntityProperty;
import org.geysermc.geyser.api.entity.type.GeyserEntity;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Beta: native custom wings for Bedrock.
 *
 * <p>Geyser sends every worn glider to Bedrock as a vanilla elytra, so gliding works. The ElytrasGeyser
 * extension adds four number properties to the Bedrock player, and the wings pack draws the vanilla elytra
 * according to them. Every 10 ticks this sends each Bedrock player the numbers for everyone near them,
 * themselves included, so the wearer sees their own wings too. Needs Geyser on this server (not on a proxy).</p>
 */
final class WingSync implements Runnable {
    private static final double RANGE_SQ = 128.0 * 128.0;
    private static final int RESEND_EVERY = 10;   // runs; 10 x 10 ticks = every 5 s, in case a client lost a value

    private final WingTable table;
    private final Map<UUID, Map<UUID, int[]>> sent = new HashMap<>();   // viewer -> wearer -> last values sent
    private int runs;

    WingSync(WingTable table) { this.table = table; }

    /** True when the ElytrasGeyser extension is loaded in Geyser on this server. */
    static boolean extensionLoaded() {
        try { return GeyserApi.api().extensionManager().extension("elytrasgeyser") != null; } catch (Throwable t) { return false; }
    }

    int[] valuesFor(Player p) { return table.values(p.getInventory().getChestplate()); }

    @Override
    public void run() {
        boolean resend = ++runs % RESEND_EVERY == 0;
        Map<UUID, int[]> now = new HashMap<>();
        for (Player p : Bukkit.getOnlinePlayers()) now.put(p.getUniqueId(), valuesFor(p));
        for (GeyserConnection conn : GeyserApi.api().onlineConnections()) {
            UUID javaId;
            try { javaId = conn.javaUuid(); } catch (Throwable t) { javaId = null; }
            if (javaId == null) continue;   // still logging in: no Java UUID yet
            Player viewer = Bukkit.getPlayer(javaId);
            if (viewer == null) continue;
            Map<UUID, int[]> mine = sent.computeIfAbsent(viewer.getUniqueId(), k -> new HashMap<>());
            for (Player wearer : viewer.getWorld().getPlayers()) {
                boolean self = wearer.equals(viewer);
                if (!self && wearer.getLocation().distanceSquared(viewer.getLocation()) > RANGE_SQ) { mine.remove(wearer.getUniqueId()); continue; }
                int[] v = now.get(wearer.getUniqueId());
                if (v == null) continue;
                if (!resend && Arrays.equals(v, mine.get(wearer.getUniqueId()))) continue;
                GeyserEntity e;
                try { e = self ? conn.playerEntity() : conn.entities().byUuid(wearer.getUniqueId()); } catch (Throwable t) { e = null; }
                if (e == null) { mine.remove(wearer.getUniqueId()); continue; }   // not spawned for this viewer yet, try again later
                if (push(e, v)) mine.put(wearer.getUniqueId(), v.clone());
            }
            mine.keySet().removeIf(u -> Bukkit.getPlayer(u) == null);
        }
        sent.keySet().removeIf(u -> Bukkit.getPlayer(u) == null);
    }

    private boolean push(GeyserEntity e, int[] v) {
        GeyserIntEntityProperty[] props = new GeyserIntEntityProperty[4];
        try {
            for (GeyserEntityProperty<?> p : e.definition().properties()) {
                String id = p.identifier().toString();
                for (int i = 0; i < 4; i++) if (id.equals(table.properties[i]) && p instanceof GeyserIntEntityProperty ip) props[i] = ip;
            }
            for (GeyserIntEntityProperty p : props) if (p == null) return false;
            e.updatePropertiesBatched(u -> { for (int i = 0; i < 4; i++) u.update(props[i], v[i]); }, false);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
