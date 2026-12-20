package nl.galaxymodz.elytrasgeyser;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowItems;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Packet tweaks for Bedrock players (Floodgate), so skins (and elytra chestplates) show and gliding works on
 * every Geyser version.
 *
 * Bedrock only lets you glide with a plain vanilla elytra in YOUR chest slot. Newer Geyser builds (Nov 2026+)
 * solve that by turning every item with the "glider" component in a chest slot into a plain elytra, for the
 * wearer and for everyone watching, which hides the skins.
 *
 * So for Bedrock players:
 *  - their own chest slot: while they can glide (in the air, or mode "always") they get a plain elytra,
 *    otherwise the real item without the glider component, so Geyser shows the skin.
 *  - other players' chest slot: always the real item without the glider component, so they see the skin.
 * Only elytras from Customizable Elytras and elytra chestplates from Elytra Chestplates are touched.
 * The real items on the server are never changed.
 */
final class GlideFix implements PacketListener {
    private static final int CHEST_SLOT = 6;   // player inventory window: 5 = head, 6 = chest, 7 = legs, 8 = feet
    static volatile boolean glideEnabled = true;

    static void register() {
        PacketEvents.getAPI().getEventManager().registerListener(new GlideFix(), PacketListenerPriority.HIGH);
    }

    @Override
    public void onPacketSend(PacketSendEvent e) {
        var type = e.getPacketType();
        if (type != PacketType.Play.Server.SET_SLOT && type != PacketType.Play.Server.WINDOW_ITEMS && type != PacketType.Play.Server.ENTITY_EQUIPMENT) return;
        if (e.getUser() == null || e.getUser().getUUID() == null) return;
        UUID viewer = e.getUser().getUUID();
        try { if (!FloodgateApi.getInstance().isFloodgatePlayer(viewer)) return; } catch (Throwable t) { return; }

        if (type == PacketType.Play.Server.ENTITY_EQUIPMENT) {
            WrapperPlayServerEntityEquipment w = new WrapperPlayServerEntityEquipment(e);
            if (w.getEquipment() == null) return;
            boolean changed = false;
            List<Equipment> list = new ArrayList<>(w.getEquipment());
            for (int i = 0; i < list.size(); i++) {
                Equipment eq = list.get(i);
                if (eq.getSlot() != EquipmentSlot.CHEST_PLATE) continue;
                var fixed = noGlider(eq.getItem());
                if (fixed != null) { list.set(i, new Equipment(eq.getSlot(), fixed)); changed = true; }
            }
            if (changed) { w.setEquipment(list); e.markForReEncode(true); }
            return;
        }

        boolean canGlide = glideEnabled && (GlideState.always || GlideState.AIRBORNE.contains(viewer));
        if (type == PacketType.Play.Server.SET_SLOT) {
            WrapperPlayServerSetSlot w = new WrapperPlayServerSetSlot(e);
            if (w.getWindowId() != 0 || w.getSlot() != CHEST_SLOT) return;
            var fixed = canGlide ? plain(w.getItem()) : noGlider(w.getItem());
            if (fixed != null) { w.setItem(fixed); e.markForReEncode(true); }
        } else {
            WrapperPlayServerWindowItems w = new WrapperPlayServerWindowItems(e);
            if (w.getWindowId() != 0 || w.getItems() == null || w.getItems().size() <= CHEST_SLOT) return;
            var item = w.getItems().get(CHEST_SLOT);
            var fixed = canGlide ? plain(item) : noGlider(item);
            if (fixed != null) {
                List<com.github.retrooper.packetevents.protocol.item.ItemStack> items = new ArrayList<>(w.getItems());
                items.set(CHEST_SLOT, fixed); w.setItems(items); e.markForReEncode(true);
            }
        }
    }

    /** The same item without the glider component, so newer Geyser builds don't swap it for a plain elytra. */
    private static com.github.retrooper.packetevents.protocol.item.ItemStack noGlider(com.github.retrooper.packetevents.protocol.item.ItemStack pe) {
        if (pe == null) return null;
        ItemStack real = SpigotConversionUtil.toBukkitItemStack(pe);
        if (!Components.handled(real)) return null;
        Object glider = Components.type("GLIDER");
        if (glider == null || !Components.has(real, glider)) return null;
        ItemStack out = real.clone();
        Components.unset(out, glider);
        return SpigotConversionUtil.fromBukkitItemStack(out);
    }

    private static com.github.retrooper.packetevents.protocol.item.ItemStack plain(com.github.retrooper.packetevents.protocol.item.ItemStack pe) {
        if (pe == null) return null;
        ItemStack real = SpigotConversionUtil.toBukkitItemStack(pe);
        if (!Components.handled(real)) return null;
        ItemStack out = new ItemStack(Material.ELYTRA, real.getAmount());
        ItemMeta from = real.getItemMeta(), to = out.getItemMeta();
        if (from instanceof Damageable d && to instanceof Damageable t) t.setDamage(elytraDamage(real, d.getDamage()));
        if (from != null && to != null && from.hasDisplayName()) to.setDisplayName(from.getDisplayName());
        out.setItemMeta(to);
        out.addUnsafeEnchantments(real.getEnchantments());
        return SpigotConversionUtil.fromBukkitItemStack(out);
    }

    /**
     * Damage for the plain elytra the wearer gets. An elytra chestplate has the durability of its chestplate,
     * so scale it to the elytra's durability: same percentage worn, and only "broken" (can't glide) when the
     * chestplate is broken too.
     */
    static int elytraDamage(ItemStack real, int damage) {
        int max = real.getType().getMaxDurability(), emax = Material.ELYTRA.getMaxDurability();
        if (real.getType() == Material.ELYTRA || max <= 0) return damage;
        if (damage >= max - 1) return emax - 1;
        return Math.min(emax - 2, Math.round((float) damage / max * emax));
    }
}
