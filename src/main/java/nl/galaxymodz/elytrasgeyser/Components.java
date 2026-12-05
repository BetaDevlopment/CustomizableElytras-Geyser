package nl.galaxymodz.elytrasgeyser;

import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Method;

/**
 * Small reflection bridge to Paper's data component API (io.papermc.paper.datacomponent).
 * Reflection keeps one jar working from 1.21.4 up to 26.x, where the API is still marked experimental.
 */
final class Components {
    private static Class<?> TYPES, VALUED, TYPE;
    private static Method GET, HAS, SET, UNSET, OVERRIDDEN;
    static {
        try {
            TYPES = Class.forName("io.papermc.paper.datacomponent.DataComponentTypes");
            TYPE = Class.forName("io.papermc.paper.datacomponent.DataComponentType");
            VALUED = Class.forName("io.papermc.paper.datacomponent.DataComponentType$Valued");
            GET = ItemStack.class.getMethod("getData", VALUED);
            HAS = ItemStack.class.getMethod("hasData", TYPE);
            SET = ItemStack.class.getMethod("setData", VALUED, Object.class);
            UNSET = ItemStack.class.getMethod("unsetData", TYPE);
            OVERRIDDEN = ItemStack.class.getMethod("isDataOverridden", TYPE);
        } catch (Throwable t) { TYPES = null; }
    }
    static boolean available() { return TYPES != null; }

    static Object type(String field) {
        try { return TYPES.getField(field).get(null); } catch (Throwable t) { return null; }
    }
    static Object get(ItemStack i, Object type) {
        try { return type != null && VALUED.isInstance(type) ? GET.invoke(i, type) : null; } catch (Throwable t) { return null; }
    }
    static boolean has(ItemStack i, Object type) {
        try { return type != null && (boolean) HAS.invoke(i, type); } catch (Throwable t) { return false; }
    }
    static boolean overridden(ItemStack i, Object type) {
        try { return type != null && (boolean) OVERRIDDEN.invoke(i, type); } catch (Throwable t) { return false; }
    }
    static void set(ItemStack i, Object type, Object value) {
        try { SET.invoke(i, type, value); } catch (Throwable ignored) { }
    }
    static void unset(ItemStack i, Object type) {
        try { UNSET.invoke(i, type); } catch (Throwable ignored) { }
    }

    /** Trim pattern of an item as "namespace:path", or null. */
    static String trimPattern(ItemStack item) {
        Object data = get(item, type("TRIM"));
        if (data == null) return null;
        try {
            Object trim = data.getClass().getMethod("armorTrim").invoke(data);
            Object pattern = trim.getClass().getMethod("getPattern").invoke(trim);
            return keyOf(pattern);
        } catch (Throwable t) { return null; }
    }

    /** "namespace:path" of a Key / NamespacedKey value, or null. */
    static String keyString(Object key) {
        if (key == null) return null;
        try { return (String) key.getClass().getMethod("asString").invoke(key); } catch (Throwable ignored) { }
        return key.toString();
    }

    static String keyOf(Object keyed) {
        for (String m : new String[]{"key", "getKey"}) {
            try {
                Object k = keyed.getClass().getMethod(m).invoke(keyed);
                if (k != null) {
                    try { return (String) k.getClass().getMethod("asString").invoke(k); } catch (Throwable ignored) { return k.toString(); }
                }
            } catch (Throwable ignored) { }
        }
        return null;
    }

    /** Apply a recipe result like a smithing transform: only the components the result changes are copied. */
    static void applyPatch(ItemStack base, ItemStack result) {
        for (String f : new String[]{"ITEM_MODEL", "EQUIPPABLE", "DYED_COLOR", "TRIM", "ITEM_NAME", "CUSTOM_MODEL_DATA"}) {
            Object t = type(f);
            if (t == null || !overridden(result, t)) continue;
            if (has(result, t)) { Object v = get(result, t); if (v != null) set(base, t, v); }
            else unset(base, t);
        }
    }

    static volatile String labelPrefix = "elytratrim:";

    /**
     * Only elytras from Customizable Elytras (plain, dyed, trimmed or with one of its skins).
     * Custom elytras from other plugins or packs (ItemsAdder etc.) keep their own look.
     */
    static boolean ours(ItemStack i) {
        String model = Components.keyString(Components.get(i, Components.type("ITEM_MODEL")));
        if (model != null && !model.equals("minecraft:elytra")) return model.startsWith("nydros_colored_elytras:");
        org.bukkit.inventory.meta.ItemMeta meta = i.getItemMeta();
        if (meta == null || !meta.hasCustomModelData()) return true;
        try {
            var cmd = meta.getCustomModelDataComponent();
            for (String m : new String[]{"getFloats", "getFlags", "getColors"})
                if (!((java.util.List<?>) cmd.getClass().getMethod(m).invoke(cmd)).isEmpty()) return false;
            for (String str : cmd.getStrings()) if (!str.startsWith(labelPrefix)) return false;
            return true;
        } catch (Throwable t) { return false; }
    }

}
