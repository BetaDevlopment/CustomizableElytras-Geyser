package nl.galaxymodz.elytrasgeyser;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.SmithingRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bedrock can't use custom smithing recipes or trim elytras in the smithing table, so Bedrock players
 * get a form instead. It uses the recipes the datapack registered on this server, with the same costs.
 */
final class BedrockMenu implements Listener {
    private static final String NS = "nydros_colored_elytras";
    private static final Map<String, String> TRIM_MATERIALS = new LinkedHashMap<>();
    static {
        String[][] m = {{"quartz", "quartz"}, {"iron_ingot", "iron"}, {"netherite_ingot", "netherite"}, {"redstone", "redstone"},
                {"copper_ingot", "copper"}, {"gold_ingot", "gold"}, {"emerald", "emerald"}, {"diamond", "diamond"},
                {"lapis_lazuli", "lapis"}, {"amethyst_shard", "amethyst"}, {"resin_brick", "resin"}};
        for (String[] e : m) TRIM_MATERIALS.put(e[0], e[1]);
    }
    private final ElytrasGeyser plugin;
    private final TrimLabels labels;

    BedrockMenu(ElytrasGeyser plugin, TrimLabels labels) { this.plugin = plugin; this.labels = labels; }

    private static boolean bedrock(Player p) {
        try { return FloodgateApi.getInstance().isFloodgatePlayer(p.getUniqueId()); } catch (Throwable t) { return false; }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (!plugin.getConfig().getBoolean("bedrock-menu.smithing-table", true)) return;
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getHand() != EquipmentSlot.HAND) return;
        if (e.getClickedBlock() == null || e.getClickedBlock().getType() != Material.SMITHING_TABLE) return;
        Player p = e.getPlayer();
        if (!bedrock(p) || p.isSneaking()) return;                       // sneak = normal smithing table
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() != Material.ELYTRA) return;
        e.setCancelled(true);
        open(p);
    }

    // ---------------- main menu ----------------
    private record Option(String label, SmithingRecipe recipe) {}

    void open(Player p) {
        if (!bedrock(p)) { p.sendMessage(plugin.msg("bedrock-only")); return; }
        List<Option> opts = new ArrayList<>();
        for (Iterator<Recipe> it = Bukkit.recipeIterator(); it.hasNext(); ) {
            Recipe r = it.next();
            if (!(r instanceof SmithingTransformRecipe s) || !NS.equals(s.getKey().getNamespace())) continue;
            if (!s.getBase().test(new ItemStack(Material.ELYTRA))) continue;
            opts.add(new Option(label(s), s));
        }
        opts.sort((a, b) -> a.label().compareToIgnoreCase(b.label()));
        SimpleForm.Builder f = SimpleForm.builder().title(plugin.msg("menu-title")).content(plugin.msg("menu-content"));
        f.button(plugin.msg("button-trim"));
        for (Option o : opts) f.button(o.label());
        f.validResultHandler(r -> Bukkit.getScheduler().runTask(plugin, () -> {
            int id = r.clickedButtonId();
            if (id == 0) openTrim(p); else apply(p, opts.get(id - 1).recipe());
        }));
        FloodgateApi.getInstance().sendForm(p.getUniqueId(), f.build());
    }

    private String label(SmithingTransformRecipe s) {
        String k = s.getKey().getKey().replace("_smithing", "");
        String name;
        if (k.equals("reset_elytra")) name = plugin.msg("button-reset-skin");
        else if (k.equals("reset_elytra_trims")) name = plugin.msg("button-reset-trim");
        else name = title(k.replace("_elytra", "").replace("elytra_", ""));
        String cost = cost(s.getAddition());
        return cost == null ? name : name + "\n§8" + cost;
    }
    private static String title(String id) {
        StringBuilder b = new StringBuilder();
        for (String w : id.split("_")) if (!w.isEmpty()) b.append(b.length() > 0 ? " " : "").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        return b.toString();
    }
    private static String cost(RecipeChoice c) {
        if (c instanceof RecipeChoice.MaterialChoice m && !m.getChoices().isEmpty()) return title(m.getChoices().get(0).name().toLowerCase(Locale.ROOT));
        if (c instanceof RecipeChoice.ExactChoice e && !e.getChoices().isEmpty()) return title(e.getChoices().get(0).getType().name().toLowerCase(Locale.ROOT));
        return null;
    }

    private void apply(Player p, SmithingRecipe r) {
        PlayerInventory inv = p.getInventory();
        ItemStack hand = inv.getItemInMainHand();
        if (hand == null || hand.getType() != Material.ELYTRA) { p.sendMessage(plugin.msg("hold-elytra")); return; }
        RecipeChoice template = r instanceof SmithingTransformRecipe t ? t.getTemplate() : null;
        int ti = template == null ? -2 : find(inv, template), ai = r.getAddition() == null ? -2 : find(inv, r.getAddition());
        if (ti == -1 || ai == -1) { p.sendMessage(plugin.msg("missing-item")); return; }
        take(inv, ti); take(inv, ai);
        ItemStack out = hand.clone();
        Components.applyPatch(out, r.getResult());
        labels.fix(out);
        inv.setItemInMainHand(out);
        p.sendMessage(plugin.msg("applied"));
    }

    // ---------------- trims ----------------
    private void openTrim(Player p) {
        PlayerInventory inv = p.getInventory();
        Map<String, Integer> templates = new LinkedHashMap<>(), materials = new LinkedHashMap<>();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack it = inv.getItem(i);
            if (it == null || it.getType().isAir()) continue;
            String key = it.getType().name().toLowerCase(Locale.ROOT);
            if (key.endsWith("_armor_trim_smithing_template")) templates.putIfAbsent(key.replace("_armor_trim_smithing_template", ""), i);
            else if (TRIM_MATERIALS.containsKey(key)) materials.putIfAbsent(TRIM_MATERIALS.get(key), i);
        }
        if (templates.isEmpty() || materials.isEmpty()) { p.sendMessage(plugin.msg("trim-missing")); return; }
        List<String> tl = new ArrayList<>(templates.keySet());
        SimpleForm.Builder f = SimpleForm.builder().title(plugin.msg("trim-title")).content(plugin.msg("trim-pick-pattern"));
        for (String t : tl) f.button(title(t));
        f.validResultHandler(r -> Bukkit.getScheduler().runTask(plugin, () -> {
            String pattern = tl.get(r.clickedButtonId());
            List<String> ml = new ArrayList<>(materials.keySet());
            SimpleForm.Builder g = SimpleForm.builder().title(plugin.msg("trim-title")).content(plugin.msg("trim-pick-material"));
            for (String m : ml) g.button(title(m));
            g.validResultHandler(r2 -> Bukkit.getScheduler().runTask(plugin, () -> trim(p, pattern, ml.get(r2.clickedButtonId()), templates.get(pattern), materials.get(ml.get(r2.clickedButtonId())))));
            FloodgateApi.getInstance().sendForm(p.getUniqueId(), g.build());
        }));
        FloodgateApi.getInstance().sendForm(p.getUniqueId(), f.build());
    }

    private void trim(Player p, String pattern, String material, int templateSlot, int materialSlot) {
        PlayerInventory inv = p.getInventory();
        ItemStack hand = inv.getItemInMainHand();
        if (hand == null || hand.getType() != Material.ELYTRA) { p.sendMessage(plugin.msg("hold-elytra")); return; }
        ItemStack t = inv.getItem(templateSlot), m = inv.getItem(materialSlot);
        if (t == null || m == null || t.getType().isAir() || m.getType().isAir()) { p.sendMessage(plugin.msg("trim-missing")); return; }
        // vanilla command: the same component the smithing table writes, works from 1.21.4 to 26.x
        String cmd = "item modify entity " + p.getName() + " weapon.mainhand {\"function\":\"minecraft:set_components\",\"components\":{\"minecraft:trim\":{\"material\":\"minecraft:"
                + material + "\",\"pattern\":\"minecraft:" + pattern + "\"}}}";
        if (!Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd)) { p.sendMessage(plugin.msg("failed")); return; }
        take(inv, templateSlot); take(inv, materialSlot);
        ItemStack after = inv.getItemInMainHand();
        if (labels.fix(after)) inv.setItemInMainHand(after);
        p.sendMessage(plugin.msg("applied"));
    }

    // ---------------- helpers ----------------
    private static int find(PlayerInventory inv, RecipeChoice c) {
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack it = inv.getItem(i);
            if (it != null && !it.getType().isAir() && it.getType() != Material.ELYTRA && c.test(it)) return i;
        }
        return -1;
    }
    private static void take(PlayerInventory inv, int slot) {
        if (slot < 0) return;
        ItemStack it = inv.getItem(slot);
        if (it == null) return;
        if (it.getAmount() <= 1) inv.setItem(slot, null); else { it.setAmount(it.getAmount() - 1); inv.setItem(slot, it); }
    }
}
