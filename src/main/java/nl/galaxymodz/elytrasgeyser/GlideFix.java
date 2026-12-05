package nl.galaxymodz.elytrasgeyser;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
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
 * Bedrock only lets you glide when the item in YOUR chest slot is a plain vanilla elytra.
 * For Bedrock players we send their own chest slot as a plain elytra (same durability, enchantments and name).
 * Everyone else still gets the real item, so they see the skin and trim. The real item on the server is never changed.
 *
 * Mode "airborne": only while the player is in the air. On the ground they see their own skin again.
 * Mode "always": always plain for the player themselves.
 */
final class GlideFix implements PacketListener {
    private static final int CHEST_SLOT = 6;   // player inventory window: 5 = head, 6 = chest, 7 = legs, 8 = feet
    static volatile boolean always = false;
    static final Set<UUID> AIRBORNE = ConcurrentHashMap.newKeySet();

    static void register() {
        PacketEvents.getAPI().getEventManager().registerListener(new GlideFix(), PacketListenerPriority.HIGH);
    }

    @Override
    public void onPacketSend(PacketSendEvent e) {
        if (e.getPacketType() != PacketType.Play.Server.SET_SLOT && e.getPacketType() != PacketType.Play.Server.WINDOW_ITEMS) return;
        if (e.getUser() == null || e.getUser().getUUID() == null) return;
        if (!always && !AIRBORNE.contains(e.getUser().getUUID())) return;
        try { if (!FloodgateApi.getInstance().isFloodgatePlayer(e.getUser().getUUID())) return; } catch (Throwable t) { return; }

        if (e.getPacketType() == PacketType.Play.Server.SET_SLOT) {
            WrapperPlayServerSetSlot w = new WrapperPlayServerSetSlot(e);
            if (w.getWindowId() != 0 || w.getSlot() != CHEST_SLOT) return;
            var plain = plain(w.getItem());
            if (plain != null) { w.setItem(plain); e.markForReEncode(true); }
        } else {
            WrapperPlayServerWindowItems w = new WrapperPlayServerWindowItems(e);
            if (w.getWindowId() != 0 || w.getItems() == null || w.getItems().size() <= CHEST_SLOT) return;
            var plain = plain(w.getItems().get(CHEST_SLOT));
            if (plain != null) {
                List<com.github.retrooper.packetevents.protocol.item.ItemStack> items = new ArrayList<>(w.getItems());
                items.set(CHEST_SLOT, plain); w.setItems(items); e.markForReEncode(true);
            }
        }
    }

    private static com.github.retrooper.packetevents.protocol.item.ItemStack plain(com.github.retrooper.packetevents.protocol.item.ItemStack pe) {
        if (pe == null) return null;
        ItemStack real = SpigotConversionUtil.toBukkitItemStack(pe);
        if (real == null || real.getType() != Material.ELYTRA) return null;
        ItemStack out = new ItemStack(Material.ELYTRA, real.getAmount());
        ItemMeta from = real.getItemMeta(), to = out.getItemMeta();
        if (from instanceof Damageable d && to instanceof Damageable t) t.setDamage(d.getDamage());
        if (from != null && to != null && from.hasDisplayName()) to.setDisplayName(from.getDisplayName());
        out.setItemMeta(to);
        out.addUnsafeEnchantments(real.getEnchantments());
        return SpigotConversionUtil.fromBukkitItemStack(out);
    }
}
