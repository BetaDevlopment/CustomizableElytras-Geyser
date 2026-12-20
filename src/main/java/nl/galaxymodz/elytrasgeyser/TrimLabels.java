package nl.galaxymodz.elytrasgeyser;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Geyser can see the trim material of an item but not the trim pattern. This puts the pattern
 * in the item's custom_model_data strings (index 0, e.g. "elytratrim:bolt") so the Geyser mapping
 * can pick the right wing texture (Customizable Elytras) or chestplate texture (Elytra Chestplates).
 * Java ignores it, so nothing changes for Java players.
 */
final class TrimLabels {
    private final String prefix;
    TrimLabels(String prefix) { this.prefix = prefix; }

    void sync(Player p) {
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack it = inv.getItem(i);
            if (it == null || it.getType().isAir()) continue;
            if (fix(it)) inv.setItem(i, it);
        }
    }

    /** @return true when the item was changed */
    boolean fix(ItemStack item) {
        if (!Components.handled(item)) return false;   // only our elytras and elytra chestplates, leave other items alone
        String pattern = Components.trimPattern(item);
        String want = pattern == null ? null : prefix + pattern.substring(pattern.indexOf(':') + 1);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        boolean had = meta.hasCustomModelData();
        CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
        List<String> s = new ArrayList<>(cmd.getStrings());
        String cur = null; int at = -1;
        for (int i = 0; i < s.size(); i++) if (s.get(i).startsWith(prefix)) { cur = s.get(i); at = i; break; }
        if (want == null ? cur == null : want.equals(cur) && at == 0) return false;
        if (at >= 0) s.remove(at);
        if (want != null) s.add(0, want);
        if (s.isEmpty() && had && !hasOtherCmd(cmd)) meta.setCustomModelData(null);
        else { cmd.setStrings(s); meta.setCustomModelDataComponent(cmd); }
        item.setItemMeta(meta);
        return true;
    }
    private static boolean hasOtherCmd(CustomModelDataComponent c) {
        try {
            for (String m : new String[]{"getFloats", "getFlags", "getColors"})
                if (!((java.util.List<?>) c.getClass().getMethod(m).invoke(c)).isEmpty()) return true;
        } catch (Throwable ignored) { return true; }
        return false;
    }
}
