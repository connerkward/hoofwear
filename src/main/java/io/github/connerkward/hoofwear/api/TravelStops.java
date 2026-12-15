package io.github.connerkward.hoofwear.api;

import io.github.connerkward.hoofwear.stops.StopRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Public, stable API of the travel stop registry (server side only; all methods return empty results when the registry is
 * disabled by config {@code [stops] registryEnabled} or called on a client). Hoofwear registers its own stables (Farrier
 * Station) and inns (Inn Counter); other mods (ports, civ-layer contracts, caravan-encounters) may register their own stop
 * types and query by type, distance, graph node or route. Changes post {@link TravelStopEvent}.
 */
public final class TravelStops {
    public static final String STABLE = "stable";
    public static final String INN = "inn";
    public static final String PORT = "port";

    public static final String SERVICE_FARRIER = "farrier";
    public static final String SERVICE_STABLING = "stabling";
    public static final String SERVICE_REST = "rest";
    public static final String SERVICE_SET_SPAWN = "set_spawn";
    public static final String SERVICE_FOOD = "food";

    private TravelStops() {}

    public static boolean isEnabled() { return StopRegistry.enabled(); }

    /** Registers a stop at {@code pos} (merged into an existing same-type stop within mergeRadius). {@code source} = your mod id. */
    public static Optional<TravelStop> register(ServerLevel level, BlockPos pos, String type, Set<String> services, String source) {
        return StopRegistry.register(level, pos, type, services, source);
    }

    /** Removes a stop by id. Returns false if it was not there. */
    public static boolean remove(ServerLevel level, String id) { return StopRegistry.remove(level, id); }

    public static Optional<TravelStop> get(MinecraftServer server, String id) { return StopRegistry.get(server, id); }

    public static List<TravelStop> all(MinecraftServer server) { return StopRegistry.all(server); }

    /** Nearest stop of {@code type} (null = any) within {@code radius} horizontal blocks (0 = unlimited) in {@code level}. */
    public static Optional<TravelStop> nearest(ServerLevel level, BlockPos pos, String type, double radius) {
        return StopRegistry.nearest(level, pos, type, radius);
    }

    /** Stops of {@code type} (null = any) within {@code radius}, nearest first. */
    public static List<TravelStop> within(ServerLevel level, BlockPos pos, String type, double radius) {
        return StopRegistry.within(level, pos, type, radius);
    }

    /** Stops owned by a Caravan Roads graph node. */
    public static List<TravelStop> byNode(MinecraftServer server, String nodeId) { return StopRegistry.byNode(server, nodeId); }

    /** Stops of {@code type} (null = any) within {@code corridor} blocks of the polyline {@code route}, in route order. */
    public static List<TravelStop> along(ServerLevel level, List<BlockPos> route, double corridor, String type) {
        return StopRegistry.along(level, route, corridor, type);
    }

    /**
     * Stops along the Caravan Roads route between two graph nodes (the route's node positions as the polyline), in route
     * order. Empty when caravanroads is not loaded or there is no route.
     */
    public static List<TravelStop> alongRoute(ServerLevel level, String fromNodeId, String toNodeId, double corridor, String type) {
        return StopRegistry.alongRoute(level, fromNodeId, toNodeId, corridor, type);
    }
}
