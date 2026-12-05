package nl.galaxymodz.elytrasgeyser;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Glide fix state, kept apart from GlideFix so nothing here needs packetevents. */
final class GlideState {
    static volatile boolean always = false;
    static final Set<UUID> AIRBORNE = ConcurrentHashMap.newKeySet();
    private GlideState() { }
}
