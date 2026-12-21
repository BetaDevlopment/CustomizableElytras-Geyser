package nl.galaxymodz.elytrasgeyser;

import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Method;

/**
 * Small reflection bridge to Paper's data component API (io.papermc.paper.datacomponent).
 * Reflection keeps one jar working from 1.21.4 up to 26.x, where the API is still marked experimental.
 */
final class Components {
    private static Class<?> TYPES, VALUED, NONVALUED, TYPE;
    private static Method GET, HAS, SET, SET_FLAG, UNSET, OVERRIDDEN;
    static {
        try {
            TYPES = Class.forName("io.papermc.paper.datacomponent.DataComponentTypes");
            TYPE = Class.forName("io.papermc.paper.datacomponent.DataComponentType");
            VALUED = Class.forName("io.papermc.paper.datacomponent.DataComponentType$Valued");
            NONVALUED = Class.forName("io.papermc.paper.datacomponent.DataComponentType$NonValued");
            GET = ItemStack.class.getMethod("getData", VALUED);
            HAS = ItemStack.class.getMethod("hasData", TYPE);
            SET = ItemStack.class.getMethod("setData", VALUED, Object.class);
            SET_FLAG = ItemStack.class.getMethod("setData", NONVALUED);
            UNSET = ItemStack.class.getMethod("unsetData", TYPE);
        } catch (Throwable t) { TYPES = null; }
        // optional: not on every Paper build, overridden() falls back to comparing with a fresh item
        try { OVERRIDDEN = ItemStack.class.getMethod("isDataOverridden", TYPE); } catch (Throwable t) { OVERRIDDEN = null; }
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
        if (type == null) return false;
        if (OVERRIDDEN != null) {
            try { return (boolean) OVERRIDDEN.invoke(i, type); } catch (Throwable ignored) { }
        }
        ItemStack fresh = new ItemStack(i.getType());
        boolean a = has(i, type), b = has(fresh, type);
        if (a != b) return true;
        return a && VALUED.isInstance(type) && !java.util.Objects.equals(get(i, type), get(fresh, type));
    }
    /** Sets a component; works for valued components and for flag components like minecraft:glider. */
    static void set(ItemStack i, Object type, Object value) {
        try {
            if (VALUED.isInstance(type)) SET.invoke(i, type, value);
            else if (NONVALUED.isInstance(type)) SET_FLAG.invoke(i, type);
        } catch (Throwable ignored) { }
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

    /** Trim material of an item as "namespace:path", or null. */
    static String trimMaterial(ItemStack item) {
        Object data = get(item, type("TRIM"));
        if (data == null) return null;
        try {
            Object trim = data.getClass().getMethod("armorTrim").invoke(data);
            Object material = trim.getClass().getMethod("getMaterial").invoke(trim);
            return keyOf(material);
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
        for (String f : new String[]{"ITEM_MODEL", "EQUIPPABLE", "DYED_COLOR", "TRIM", "ITEM_NAME", "CUSTOM_MODEL_DATA", "GLIDER", "LORE"}) {
            Object t = type(f);
            if (t == null || !overridden(result, t)) continue;
            if (!has(result, t)) unset(base, t);
            else if (VALUED.isInstance(t)) { Object v = get(result, t); if (v != null) set(base, t, v); }
            else set(base, t, null);   // flag component (glider)
        }
    }

    static volatile String labelPrefix = "elytratrim:";

    /** Namespace of the item models from the Elytra Chestplates datapack by Sammcb. */
    static final String CHESTPLATE_NS = "elytrachestplates:";

    /** An elytra chestplate from Elytra Chestplates (a chestplate with an elytra on its back). */
    static boolean chestplate(ItemStack i) {
        if (i == null || i.getType().isAir()) return false;
        String model = keyString(get(i, type("ITEM_MODEL")));
        return model != null && model.startsWith(CHESTPLATE_NS);
    }

    /** Every item this plugin looks after: elytras from Customizable Elytras and elytra chestplates. */
    static boolean handled(ItemStack i) {
        if (i == null) return false;
        if (i.getType() == org.bukkit.Material.ELYTRA) return ours(i);
        return chestplate(i);
    }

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
