package io.github.connerkward.hoofwear.api;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;

/**
 * Posted on {@code NeoForge.EVENT_BUS} (server side) when a travel stop is added to or removed from the registry.
 * Soft-dependent mods should subscribe from a class that is only loaded when {@code ModList.get().isLoaded("tradewind_horseshoes")}.
 */
public abstract class TravelStopEvent extends Event {
    private final ServerLevel level;
    private final TravelStop stop;

    protected TravelStopEvent(ServerLevel level, TravelStop stop) {
        this.level = level;
        this.stop = stop;
    }

    public ServerLevel getLevel() { return level; }

    public TravelStop getStop() { return stop; }

    /** A new stop was registered (a stable or inn found by chunk scan or placement, or a mod called TravelStops.register). */
    public static final class Registered extends TravelStopEvent {
        public Registered(ServerLevel level, TravelStop stop) { super(level, stop); }
    }

    /** A stop was removed (its block is gone, or a mod called TravelStops.remove). */
    public static final class Removed extends TravelStopEvent {
        public Removed(ServerLevel level, TravelStop stop) { super(level, stop); }
    }
}
