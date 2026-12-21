package nl.galaxymodz.elytrasgeyser;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.SmithingRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.inventory.SmithingTrimRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.geysermc.floodgate.api.FloodgateApi;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Smithing table for Bedrock players.
 * The Bedrock client checks smithing ingredients itself and refuses anything it doesn't know, so custom
 * smithing recipes (like the elytra skins) can't be used in the real smithing table on Bedrock.
 * Instead Bedrock players get a chest with the same slots. The server works out the result with every
 * smithing recipe it has, so it behaves the same as on Java.
 * The Bedrock pack has a UI change that draws this chest as a smithing table. Without it, it's a normal chest.
 */
final class SmithingMenu implements Listener {
    /** Bedrock color codes, invisible in the title. The Bedrock UI looks for this to draw the smithing table. */
    static final String MARKER = "§1§2§3§r";
    static final int TEMPLATE = 10, BASE = 11, ADDITION = 12, ARROW = 14, RESULT = 16;
    private static final int[] INPUTS = {TEMPLATE, BASE, ADDITION};

    private static final Map<String, String> TRIM_MATERIALS = new HashMap<>();
    static {
        String[][] m = {{"quartz", "quartz"}, {"iron_ingot", "iron"}, {"netherite_ingot", "netherite"}, {"redstone", "redstone"},
                {"copper_ingot", "copper"}, {"gold_ingot", "gold"}, {"emerald", "emerald"}, {"diamond", "diamond"},
                {"lapis_lazuli", "lapis"}, {"amethyst_shard", "amethyst"}, {"resin_brick", "resin"}};
        for (String[] e : m) TRIM_MATERIALS.put(e[0], e[1]);
    }

    private final ElytrasGeyser plugin;
    private final TrimLabels labels;

    SmithingMenu(ElytrasGeyser plugin, TrimLabels labels) { this.plugin = plugin; this.labels = labels; }

    static final class Holder implements InventoryHolder {
        Inventory inv;
        SmithingRecipe match;
        @Override public Inventory getInventory() { return inv; }
    }

    static boolean bedrock(Player p) {
        try { return FloodgateApi.getInstance().isFloodgatePlayer(p.getUniqueId()); } catch (Throwable t) { return false; }
    }

    // opening

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (!plugin.getConfig().getBoolean("bedrock-smithing.smithing-table", true)) return;
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getHand() != EquipmentSlot.HAND) return;
        if (e.getClickedBlock() == null || e.getClickedBlock().getType() != Material.SMITHING_TABLE) return;
        Player p = e.getPlayer();
        if (!bedrock(p)) return;
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (p.isSneaking() && hand != null && !hand.getType().isAir()) return;   // sneaking with an item places it, like vanilla
        e.setCancelled(true);
        open(p);
    }

    void open(Player p) {
        Holder h = new Holder();
        String title = plugin.getConfig().getString("bedrock-smithing.title", "Smithing Table");
        h.inv = Bukkit.createInventory(h, 27, Component.text(MARKER + title));
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) h.inv.setItem(i, filler);
        for (int i : INPUTS) h.inv.setItem(i, null);
        h.inv.setItem(RESULT, null);
        h.inv.setItem(ARROW, named(Material.ARROW, " "));
        p.openInventory(h.inv);
    }

    private static ItemStack named(Material m, String name) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) { meta.setDisplayName(name); it.setItemMeta(meta); }
        return it;
    }

    // clicks

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder h) || !(e.getWhoClicked() instanceof Player p)) return;
        int raw = e.getRawSlot();
        boolean top = raw >= 0 && raw < h.inv.getSize();

        if (e.getAction() == InventoryAction.COLLECT_TO_CURSOR) { e.setCancelled(true); return; }

        if (!top) {
            if (e.isShiftClick()) { e.setCancelled(true); shiftIn(h, p, e.getCurrentItem(), e.getSlot()); }
            return;   // normal clicks in your own inventory
        }
        if (raw == RESULT) { e.setCancelled(true); take(h, p, e.isShiftClick()); return; }
        if (!isInput(raw)) { e.setCancelled(true); return; }
        later(h);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder h)) return;
        for (int raw : e.getRawSlots()) if (raw < h.inv.getSize() && !isInput(raw)) { e.setCancelled(true); return; }
        later(h);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder h)) return;
        HumanEntity who = e.getPlayer();
        for (int i : INPUTS) {
            ItemStack it = h.inv.getItem(i);
            if (it == null || it.getType().isAir()) continue;
            h.inv.setItem(i, null);
            for (ItemStack left : who.getInventory().addItem(it).values()) who.getWorld().dropItem(who.getLocation(), left);
        }
        h.inv.setItem(RESULT, null);
    }

    void closeAll() {
        for (Player p : Bukkit.getOnlinePlayers())
            if (p.getOpenInventory().getTopInventory().getHolder() instanceof Holder) p.closeInventory();
    }

    private static boolean isInput(int slot) { return slot == TEMPLATE || slot == BASE || slot == ADDITION; }

    private void later(Holder h) { Bukkit.getScheduler().runTask(plugin, () -> update(h)); }

    /** Shift-click from your inventory: put the stack in the slot it belongs in, like the real smithing table. */
    private void shiftIn(Holder h, Player p, ItemStack item, int playerSlot) {
        if (item == null || item.getType().isAir()) return;
        List<SmithingRecipe> recipes = recipes();
        // First choice: a slot where some recipe takes this item AND everything already in the other slots,
        // so an elytra goes to the addition slot when a chestplate is already in the base slot (Elytra Chestplates).
        int target = -1;
        for (int slot : INPUTS) {
            if (!empty(h.inv.getItem(slot))) continue;
            if (recipes.stream().anyMatch(r -> fits(h, r, slot, item))) { target = slot; break; }
        }
        if (target == -1) {   // nothing fits with what's there yet: first slot any recipe takes it in
            if (empty(h.inv.getItem(TEMPLATE)) && recipes.stream().anyMatch(r -> accepts(template(r), item))) target = TEMPLATE;
            else if (empty(h.inv.getItem(BASE)) && recipes.stream().anyMatch(r -> accepts(r.getBase(), item))) target = BASE;
            else if (empty(h.inv.getItem(ADDITION)) && recipes.stream().anyMatch(r -> accepts(r.getAddition(), item))) target = ADDITION;
        }
        if (target == -1) return;
        h.inv.setItem(target, item.clone());
        p.getInventory().setItem(playerSlot, null);
        update(h);
    }

    private void take(Holder h, Player p, boolean shift) {
        update(h);
        ItemStack result = h.inv.getItem(RESULT);
        if (h.match == null || empty(result)) return;
        if (shift) {
            if (p.getInventory().firstEmpty() == -1) return;
            p.getInventory().addItem(result.clone());
        } else {
            ItemStack cursor = p.getItemOnCursor();
            if (empty(cursor)) p.setItemOnCursor(result.clone());
            else if (cursor.isSimilar(result) && cursor.getAmount() + result.getAmount() <= cursor.getMaxStackSize()) {
                cursor.setAmount(cursor.getAmount() + result.getAmount()); p.setItemOnCursor(cursor);
            } else return;
        }
        if (!isEmptyChoice(template(h.match))) consume(h, TEMPLATE);
        consume(h, BASE);
        if (!isEmptyChoice(h.match.getAddition())) consume(h, ADDITION);
        p.playSound(p.getLocation(), "minecraft:block.smithing_table.use", 1f, 1f);
        update(h);
        p.updateInventory();
    }

    private static void consume(Holder h, int slot) {
        ItemStack it = h.inv.getItem(slot);
        if (empty(it)) return;
        if (it.getAmount() <= 1) h.inv.setItem(slot, null);
        else { it.setAmount(it.getAmount() - 1); h.inv.setItem(slot, it); }
    }

    // recipes

    void update(Holder h) {
        ItemStack t = h.inv.getItem(TEMPLATE), b = h.inv.getItem(BASE), a = h.inv.getItem(ADDITION);
        h.match = null;
        ItemStack out = null;
        if (!empty(b)) {
            for (SmithingRecipe r : recipes()) {
                if (!accepts(template(r), t) || !accepts(r.getBase(), b) || !accepts(r.getAddition(), a)) continue;
                ItemStack res = result(r, t, b, a);
                if (res == null) continue;
                h.match = r; out = res; break;
            }
        }
        h.inv.setItem(RESULT, out);
        h.inv.setItem(ARROW, named(out == null && !empty(b) ? Material.BARRIER : Material.ARROW, " "));
    }

    private static List<SmithingRecipe> recipes() {
        List<SmithingRecipe> list = new ArrayList<>();
        for (Iterator<Recipe> it = Bukkit.recipeIterator(); it.hasNext(); ) {
            Recipe r = it.next();
            if (r instanceof SmithingRecipe s) list.add(s);
        }
        return list;
    }

    private static RecipeChoice choice(SmithingRecipe r, int slot) {
        return slot == TEMPLATE ? template(r) : slot == BASE ? r.getBase() : r.getAddition();
    }

    /** True when recipe r takes item in slot, and takes every item already in the other input slots. */
    private static boolean fits(Holder h, SmithingRecipe r, int slot, ItemStack item) {
        RecipeChoice c = choice(r, slot);
        if (isEmptyChoice(c) || !accepts(c, item)) return false;
        for (int other : INPUTS) {
            if (other == slot) continue;
            ItemStack in = h.inv.getItem(other);
            if (!empty(in) && !accepts(choice(r, other), in)) return false;
        }
        return true;
    }

    private static RecipeChoice template(SmithingRecipe r) {
        if (r instanceof SmithingTransformRecipe t) return t.getTemplate();
        if (r instanceof SmithingTrimRecipe t) return t.getTemplate();
        return null;
    }

    private static boolean empty(ItemStack i) { return i == null || i.getType().isAir(); }

    static boolean isEmptyChoice(RecipeChoice c) { return c == null || c.getClass().getSimpleName().contains("Empty"); }

    /** An empty choice means the slot has to be empty. */
    private static boolean accepts(RecipeChoice c, ItemStack item) {
        if (isEmptyChoice(c)) return empty(item);
        if (empty(item)) return false;
        try { return c.test(item); } catch (Throwable t) { return false; }
    }

    private ItemStack result(SmithingRecipe r, ItemStack t, ItemStack b, ItemStack a) {
        ItemStack out;
        if (r instanceof SmithingTrimRecipe) {
            String pattern = trimPattern(t), material = trimMaterial(a);
            if (pattern == null || material == null) return null;
            try {
                ItemStack trimmed = Bukkit.getItemFactory().createItemStack(b.getType().getKey().toString()
                        + "[minecraft:trim={material:\"minecraft:" + material + "\",pattern:\"minecraft:" + pattern + "\"}]");
                out = b.clone(); out.setAmount(1);
                Components.applyPatch(out, trimmed);
            } catch (Throwable ex) { return null; }
        } else {
            ItemStack res = r.getResult();
            if (empty(res)) return null;
            out = res.getType() == b.getType() ? b.clone() : withType(b, res.getType());
            out.setAmount(res.getAmount());
            copyOverridden(out, res);
            Components.applyPatch(out, res);
        }
        labels.fix(out);
        return out;
    }

    /** Vanilla trim templates are named <pattern>_armor_trim_smithing_template. */
    private static String trimPattern(ItemStack template) {
        if (empty(template)) return null;
        String k = template.getType().getKey().getKey();
        return k.endsWith("_armor_trim_smithing_template") ? k.substring(0, k.length() - "_armor_trim_smithing_template".length()) : null;
    }
    private static String trimMaterial(ItemStack addition) {
        if (empty(addition)) return null;
        return TRIM_MATERIALS.get(addition.getType().getKey().getKey().toLowerCase(Locale.ROOT));
    }

    private static ItemStack withType(ItemStack base, Material type) {
        try {
            Method m = ItemStack.class.getMethod("withType", Material.class);
            return (ItemStack) m.invoke(base, type);
        } catch (Throwable ignored) { }
        ItemStack out = new ItemStack(type, base.getAmount());
        if (base.hasItemMeta()) out.setItemMeta(base.getItemMeta());
        return out;
    }

    /** Copies every component the recipe result sets (Paper 1.21.5+). Older versions use Components.applyPatch only. */
    private static void copyOverridden(ItemStack out, ItemStack res) {
        try {
            Class<?> type = Class.forName("io.papermc.paper.datacomponent.DataComponentType");
            Method over = ItemStack.class.getMethod("isDataOverridden", type);
            Method copy = ItemStack.class.getMethod("copyDataFrom", ItemStack.class, Predicate.class);
            Predicate<Object> filter = t -> { try { return (boolean) over.invoke(res, t); } catch (Throwable x) { return false; } };
            copy.invoke(out, res, filter);
        } catch (Throwable ignored) { }
    }
}
