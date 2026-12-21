package nl.galaxymodz.elytrasgeyser.extension;

import org.geysermc.event.subscribe.Subscribe;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineEntityPropertiesEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineResourcePacksEvent;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.pack.PackCodec;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.util.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Geyser side of the CustomizableElytrasGeyser plugin (beta).
 *
 * <p>Bedrock only glides with a vanilla elytra in the chest slot, and Geyser sends every worn glider as one.
 * This extension adds four number properties to {@code minecraft:player} and loads the "wings" pack, which
 * replaces the look of the vanilla elytra based on those numbers. The plugin on the server sets the numbers,
 * so gliding stays native and everyone, the wearer included, sees the custom wings or elytra chestplate.</p>
 */
public final class WingsExtension implements Extension {

    static final String PACK = "ElytrasGeyser_Wings.mcpack";
    private static final Identifier PLAYER = Identifier.of("minecraft:player");

    @Subscribe
    public void onDefineProperties(GeyserDefineEntityPropertiesEvent event) {
        // ranges leave room for new skins; the pack clamps to what it knows
        event.registerIntegerProperty(PLAYER, Identifier.of("galaxymodz:wing_skin"), 0, 255, 0);
        event.registerIntegerProperty(PLAYER, Identifier.of("galaxymodz:wing_trim"), 0, 1023, 0);
        event.registerIntegerProperty(PLAYER, Identifier.of("galaxymodz:chest"), 0, 63, 0);
        event.registerIntegerProperty(PLAYER, Identifier.of("galaxymodz:chest_trim"), 0, 1023, 0);
        logger().info("Registered the wing properties on minecraft:player.");
    }

    @Subscribe
    public void onDefinePacks(GeyserDefineResourcePacksEvent event) {
        try {
            Files.createDirectories(dataFolder());
            Path pack = dataFolder().resolve(PACK);
            try (InputStream in = WingsExtension.class.getResourceAsStream("/" + PACK)) {
                if (in == null) { logger().warning(PACK + " is missing from the extension jar."); return; }
                Files.copy(in, pack, StandardCopyOption.REPLACE_EXISTING);
            }
            event.register(ResourcePack.create(PackCodec.path(pack)));
            logger().info("Loaded " + PACK + ".");
        } catch (Throwable t) {
            logger().warning("Could not load " + PACK + ": " + t.getMessage());
        }
    }
}
