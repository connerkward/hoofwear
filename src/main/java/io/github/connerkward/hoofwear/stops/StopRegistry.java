package io.github.connerkward.hoofwear.stops;

import io.github.connerkward.hoofwear.HoofWearConfig;
import io.github.connerkward.hoofwear.HoofWearMod;
import io.github.connerkward.hoofwear.api.TravelStop;
import io.github.connerkward.hoofwear.api.TravelStopEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Server-side implementation behind {@link io.github.connerkward.hoofwear.api.TravelStops}. */
public final class StopRegistry {
    private static Boolean caravan;

    private StopRegistry() {}

    public static boolean enabled() {
        try { return HoofWearConfig.STOPS_ENABLED.get(); } catch (IllegalStateException e) { return false; }
    }

    static boolean caravanLoaded() {
        if (caravan == null) caravan = ModList.get() != null && ModList.get().isLoaded("tradewind_caravan_roads");
        return caravan;
    }

    static StopIndex index(MinecraftServer server) { return StopData.get(server).index; }

    static void dirty(MinecraftServer server) { StopData.get(server).setDirty(); }

    static String dim(ServerLevel level) { return level.dimension().location().toString(); }

    public static TravelStop view(StopIndex.Entry e) {
        return new TravelStop(e.id(), e.type(), ResourceLocation.parse(e.dimension()), new BlockPos(e.x(), e.y(), e.z()),
                Optional.ofNullable(e.nodeId()), Optional.ofNullable(e.settlement()), e.services(), e.source());
    }

    private static List<TravelStop> views(List<StopIndex.Entry> es) {
        List<TravelStop> out = new ArrayList<>(es.size());
        for (StopIndex.Entry e : es) out.add(view(e));
        return out;
    }

    /** Fills in the owning graph node if Caravan Roads knows one near the stop. Returns the (possibly new) entry. */
    static StopIndex.Entry link(ServerLevel level, StopIndex.Entry e) {
        if (e.nodeId() != null || !caravanLoaded()) return e;
        try {
            String[] n = CaravanLink.nearestNode(level, new BlockPos(e.x(), e.y(), e.z()), HoofWearConfig.STOPS_NODE_RADIUS.get());
            return n == null ? e : e.withNode(n[0], n[1]);
        } catch (Throwable t) {
            HoofWearMod.LOGGER.debug("Travel stops: graph lookup failed: {}", t.toString());
            return e;
        }
    }

    public static Optional<TravelStop> register(ServerLevel level, BlockPos pos, String type, Set<String> services, String source) {
        if (!enabled() || level == null || type == null || type.isBlank()) return Optional.empty();
        MinecraftServer server = level.getServer();
        String d = dim(level);
        StopIndex.Entry e = new StopIndex.Entry(StopIndex.idFor(type, d, pos.getX(), pos.getY(), pos.getZ()), type, d,
                pos.getX(), pos.getY(), pos.getZ(), null, null, services, source);
        StopIndex.Result r = index(server).add(e, HoofWearConfig.STOPS_MERGE_RADIUS.get());
        if (!r.added()) return Optional.of(view(r.stop()));
        StopIndex.Entry linked = link(level, r.stop());
        if (linked != r.stop()) index(server).update(linked);
        dirty(server);
        TravelStop v = view(linked);
        HoofWearMod.LOGGER.info("Travel stop registered: {} {} at {} (node {})", type, v.id(), pos.toShortString(), linked.nodeId());
        NeoForge.EVENT_BUS.post(new TravelStopEvent.Registered(level, v));
        return Optional.of(v);
    }

    public static boolean remove(ServerLevel level, String id) {
        if (!enabled() || level == null) return false;
        Optional<StopIndex.Entry> gone = index(level.getServer()).remove(id);
        if (gone.isEmpty()) return false;
        dirty(level.getServer());
        HoofWearMod.LOGGER.info("Travel stop removed: {}", id);
        NeoForge.EVENT_BUS.post(new TravelStopEvent.Removed(level, view(gone.get())));
        return true;
    }

    public static Optional<TravelStop> get(MinecraftServer server, String id) {
        if (!enabled() || server == null) return Optional.empty();
        return index(server).get(id).map(StopRegistry::view);
    }

    public static List<TravelStop> all(MinecraftServer server) {
        if (!enabled() || server == null) return List.of();
        return views(new ArrayList<>(index(server).all()));
    }

    public static Optional<TravelStop> nearest(ServerLevel level, BlockPos pos, String type, double radius) {
        if (!enabled() || level == null) return Optional.empty();
        return index(level.getServer()).nearest(dim(level), pos.getX(), pos.getZ(), type, radius, s -> true).map(StopRegistry::view);
    }

    public static List<TravelStop> within(ServerLevel level, BlockPos pos, String type, double radius) {
        if (!enabled() || level == null) return List.of();
        return views(index(level.getServer()).within(dim(level), pos.getX(), pos.getZ(), type, radius));
    }

    public static List<TravelStop> byNode(MinecraftServer server, String nodeId) {
        if (!enabled() || server == null || nodeId == null) return List.of();
        return views(index(server).byNode(nodeId));
    }

    public static List<TravelStop> along(ServerLevel level, List<BlockPos> route, double corridor, String type) {
        if (!enabled() || level == null || route == null) return List.of();
        List<int[]> pts = new ArrayList<>(route.size());
        for (BlockPos p : route) pts.add(new int[]{p.getX(), p.getZ()});
        List<TravelStop> out = new ArrayList<>();
        for (StopIndex.AlongHit h : index(level.getServer()).along(dim(level), pts, corridor, type)) out.add(view(h.stop()));
        return out;
    }

    public static List<TravelStop> alongRoute(ServerLevel level, String from, String to, double corridor, String type) {
        if (!enabled() || level == null || !caravanLoaded()) return List.of();
        try {
            return along(level, CaravanLink.routePolyline(level, from, to), corridor, type);
        } catch (Throwable t) {
            HoofWearMod.LOGGER.debug("Travel stops: route lookup failed: {}", t.toString());
            return List.of();
        }
    }

    /** Re-tries the graph link of every unlinked stop in a level. Returns how many gained a node. */
    public static int relink(ServerLevel level) {
        if (!enabled() || !caravanLoaded()) return 0;
        StopIndex idx = index(level.getServer());
        int n = 0;
        for (StopIndex.Entry e : new ArrayList<>(idx.all())) {
            if (!e.dimension().equals(dim(level)) || e.nodeId() != null) continue;
            StopIndex.Entry l = link(level, e);
            if (l != e) { idx.update(l); n++; }
        }
        if (n > 0) dirty(level.getServer());
        return n;
    }
}
