package io.github.connerkward.hoofwear.stops;

import dev.connerward.caravanroads.api.CaravanCore;
import dev.connerward.caravanroads.api.GraphNode;
import dev.connerward.caravanroads.api.RoadGraphView;
import dev.connerward.caravanroads.api.Route;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Soft link to Caravan Roads. Only loaded after StopRegistry has checked ModList for "tradewind_caravan_roads". */
final class CaravanLink {
    private CaravanLink() {}

    /** [nodeId, name-or-null] of the nearest graph node within radius, or null. */
    static String[] nearestNode(ServerLevel level, BlockPos pos, double radius) {
        RoadGraphView g = CaravanCore.graph(level);
        if (g == null) return null;
        Optional<GraphNode> n = g.nearest(pos, radius);
        if (n.isEmpty()) return null;
        String name = n.get().name().orElse(g.destinationName(n.get().id()).orElse(null));
        return new String[]{n.get().id(), name};
    }

    /** Node positions of the route between two nodes, or empty. */
    static List<BlockPos> routePolyline(ServerLevel level, String from, String to) {
        List<BlockPos> out = new ArrayList<>();
        RoadGraphView g = CaravanCore.graph(level);
        if (g == null) return out;
        Route r = g.route(from, to);
        if (r == null || r.nodeIds().isEmpty()) {
            if (from.equals(to)) g.node(from).ifPresent(n -> out.add(n.pos()));
            return out;
        }
        for (String id : r.nodeIds()) g.node(id).ifPresent(n -> out.add(n.pos()));
        return out;
    }
}
