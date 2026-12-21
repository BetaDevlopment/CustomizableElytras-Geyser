package nl.galaxymodz.elytrasgeyser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The id table of the wings pack (wings.json, made by tools/generate_wings.py together with the pack).
 * Turns a worn chest item into the four numbers the pack reads: wing skin, wing trim, chestplate, chestplate trim.
 */
final class WingTable {
    static final int[] NONE = {0, 0, 0, 0};

    final String[] properties = new String[4];
    private final Map<String, Integer> skins = new HashMap<>();
    private final Map<String, Integer> chests = new HashMap<>();
    private final Map<String, String> chestDark = new HashMap<>();
    private final List<String> patterns = new ArrayList<>();
    private final List<String> materials = new ArrayList<>();
    private final List<String> dark = new ArrayList<>();

    static WingTable load() {
        try (InputStream in = WingTable.class.getResourceAsStream("/wings.json")) {
            if (in == null) return null;
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            WingTable t = new WingTable();
            JsonObject p = o.getAsJsonObject("properties");
            t.properties[0] = p.get("skin").getAsString();
            t.properties[1] = p.get("wing_trim").getAsString();
            t.properties[2] = p.get("chest").getAsString();
            t.properties[3] = p.get("chest_trim").getAsString();
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("skins").entrySet()) t.skins.put(e.getKey(), e.getValue().getAsInt());
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("chests").entrySet()) t.chests.put(e.getKey(), e.getValue().getAsInt());
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("chest_dark").entrySet()) t.chestDark.put(e.getKey(), e.getValue().getAsString());
            list(o.getAsJsonArray("patterns"), t.patterns);
            list(o.getAsJsonArray("materials"), t.materials);
            list(o.getAsJsonArray("dark_materials"), t.dark);
            return t;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void list(JsonArray a, List<String> into) { for (JsonElement e : a) into.add(e.getAsString()); }

    /** The four numbers for a worn chest item: {wing skin, wing trim, chestplate, chestplate trim}. */
    int[] values(ItemStack item) {
        if (item == null || item.getType().isAir()) return NONE;
        String model = Components.keyString(Components.get(item, Components.type("ITEM_MODEL")));
        if (item.getType() == Material.ELYTRA && Components.ours(item)) {
            int skin;
            if (model == null || model.equals("minecraft:elytra"))
                skin = Components.has(item, Components.type("DYED_COLOR")) ? skins.getOrDefault("#dyed", 0) : 0;
            else skin = skins.getOrDefault(model, 0);
            int trim = 0;
            int pi = patterns.indexOf(path(Components.trimPattern(item))), mi = materials.indexOf(path(Components.trimMaterial(item)));
            if (pi >= 0 && mi >= 0) trim = 1 + pi * materials.size() + mi;
            return new int[]{skin, trim, 0, 0};
        }
        if (model != null && Components.chestplate(item)) {
            int chest = chests.getOrDefault(model, 0);
            if (chest == 0) return NONE;
            int trim = 0;
            String pat = path(Components.trimPattern(item)), mat = path(Components.trimMaterial(item));
            int pi = patterns.indexOf(pat), mi = materials.indexOf(mat);
            if (pi >= 0 && mi >= 0) {
                int di = dark.indexOf(mat);
                // like Java: a trim in the chestplate's own material uses the darker palette
                if (di >= 0 && mat.equals(chestDark.get(model)))
                    trim = 1 + patterns.size() * materials.size() + pi * dark.size() + di;
                else trim = 1 + pi * materials.size() + mi;
            }
            return new int[]{0, 0, chest, trim};
        }
        return NONE;
    }

    private static String path(String key) { return key == null ? null : key.substring(key.indexOf(':') + 1); }
}
