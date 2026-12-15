package io.github.connerkward.hoofwear.stops;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Pure-Java core of the travel stop registry (no Minecraft classes, unit-tested). Holds every stop of every dimension,
 * keyed by id. Positions are block coordinates; distances are horizontal (x/z) because stops are compared along roads.
 */
public final class StopIndex {

    /** One travel stop. {@code nodeId} and {@code settlement} may be null. {@code services} is an immutable set. */
    public record Entry(String id, String type, String dimension, int x, int y, int z, String nodeId, String settlement,
                        Set<String> services, String source) {
        public Entry {
            services = Collections.unmodifiableSet(new LinkedHashSet<>(services == null ? Set.of() : services));
        }

        public double distSq(int px, int pz) {
            double dx = x - px, dz = z - pz;
            return dx * dx + dz * dz;
        }

        public Entry withNode(String node, String name) {
            return new Entry(id, type, dimension, x, y, z, node, name, services, source);
        }
    }

    /** A hit of {@link #along}: the stop, how far along the route its foot point is, and how far it is off the route. */
    public record AlongHit(Entry stop, double distanceAlong, double offRoute) {}

    public static String idFor(String type, String dimension, int x, int y, int z) {
        return type + "@" + dimension + "/" + x + "," + y + "," + z;
    }

    private final Map<String, Entry> byId = new LinkedHashMap<>();

    public int size() { return byId.size(); }

    public Collection<Entry> all() { return Collections.unmodifiableCollection(byId.values()); }

    public Optional<Entry> get(String id) { return Optional.ofNullable(byId.get(id)); }

    /**
     * Adds a stop unless a stop of the same type and dimension already sits within {@code mergeRadius} blocks (one building
     * = one stop, even if it holds two job blocks). Returns the stop that now represents this place and whether it is new.
     */
    public Result add(Entry e, double mergeRadius) {
        Entry same = byId.get(e.id());
        if (same != null) return new Result(same, false);
        if (mergeRadius > 0) {
            Optional<Entry> near = nearest(e.dimension(), e.x(), e.z(), e.type(), mergeRadius, s -> true);
            if (near.isPresent() && Math.abs(near.get().y() - e.y()) <= mergeRadius) return new Result(near.get(), false);
        }
        byId.put(e.id(), e);
        return new Result(e, true);
    }

    public record Result(Entry stop, boolean added) {}

    /** Replaces an existing entry (same id). Returns false if the id is unknown. */
    public boolean update(Entry e) {
        if (!byId.containsKey(e.id())) return false;
        byId.put(e.id(), e);
        return true;
    }

    public Optional<Entry> remove(String id) { return Optional.ofNullable(byId.remove(id)); }

    /** Stops of {@code type} (null = any type) in {@code dimension} whose position is within {@code radius} of x/z. */
    public Optional<Entry> nearest(String dimension, int x, int z, String type, double radius, Predicate<Entry> filter) {
        double r2 = radius <= 0 ? Double.MAX_VALUE : radius * radius;
        Entry best = null;
        double bestD = Double.MAX_VALUE;
        for (Entry e : byId.values()) {
            if (!e.dimension().equals(dimension) || (type != null && !type.equals(e.type())) || !filter.test(e)) continue;
            double d = e.distSq(x, z);
            if (d <= r2 && d < bestD) { best = e; bestD = d; }
        }
        return Optional.ofNullable(best);
    }

    /** All stops (type null = any) within {@code radius} of x/z, nearest first. */
    public List<Entry> within(String dimension, int x, int z, String type, double radius) {
        double r2 = radius * radius;
        List<Entry> out = new ArrayList<>();
        for (Entry e : byId.values())
            if (e.dimension().equals(dimension) && (type == null || type.equals(e.type())) && e.distSq(x, z) <= r2) out.add(e);
        out.sort(Comparator.comparingDouble(e -> e.distSq(x, z)));
        return out;
    }

    public List<Entry> byNode(String nodeId) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : byId.values()) if (nodeId.equals(e.nodeId())) out.add(e);
        return out;
    }

    /**
     * Stops (type null = any) within {@code corridor} blocks of the polyline {@code pts} (each {x, z}), ordered by
     * distance along the route from its first point. A stop near two segments counts once, at its closest foot point.
     */
    public List<AlongHit> along(String dimension, List<int[]> pts, double corridor, String type) {
        List<AlongHit> out = new ArrayList<>();
        if (pts.isEmpty()) return out;
        for (Entry e : byId.values()) {
            if (!e.dimension().equals(dimension) || (type != null && !type.equals(e.type()))) continue;
            double bestOff = Double.MAX_VALUE, bestAlong = 0, run = 0;
            if (pts.size() == 1) {
                bestOff = Math.sqrt(e.distSq(pts.get(0)[0], pts.get(0)[1]));
            }
            for (int i = 0; i + 1 < pts.size(); i++) {
                double ax = pts.get(i)[0], az = pts.get(i)[1], bx = pts.get(i + 1)[0], bz = pts.get(i + 1)[1];
                double vx = bx - ax, vz = bz - az, len2 = vx * vx + vz * vz, len = Math.sqrt(len2);
                double t = len2 == 0 ? 0 : Math.max(0, Math.min(1, ((e.x() - ax) * vx + (e.z() - az) * vz) / len2));
                double fx = ax + t * vx, fz = az + t * vz;
                double off = Math.hypot(e.x() - fx, e.z() - fz);
                if (off < bestOff) { bestOff = off; bestAlong = run + t * len; }
                run += len;
            }
            if (bestOff <= corridor) out.add(new AlongHit(e, bestAlong, bestOff));
        }
        out.sort(Comparator.comparingDouble(AlongHit::distanceAlong));
        return out;
    }

    /** Stops whose position lies in the chunk (cx, cz) of {@code dimension}. */
    public List<Entry> inChunk(String dimension, int cx, int cz) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : byId.values())
            if (e.dimension().equals(dimension) && (e.x() >> 4) == cx && (e.z() >> 4) == cz) out.add(e);
        return out;
    }

    // ---- flat serialisation (SavedData turns these maps into NBT; tests round-trip them) ----

    public List<Map<String, String>> toRows() {
        List<Map<String, String>> rows = new ArrayList<>();
        for (Entry e : byId.values()) {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("id", e.id()); m.put("type", e.type()); m.put("dim", e.dimension());
            m.put("x", Integer.toString(e.x())); m.put("y", Integer.toString(e.y())); m.put("z", Integer.toString(e.z()));
            if (e.nodeId() != null) m.put("node", e.nodeId());
            if (e.settlement() != null) m.put("settlement", e.settlement());
            m.put("services", String.join(",", e.services()));
            m.put("source", e.source() == null ? "" : e.source());
            rows.add(m);
        }
        return rows;
    }

    public static StopIndex fromRows(List<Map<String, String>> rows) {
        StopIndex idx = new StopIndex();
        for (Map<String, String> m : rows) {
            try {
                String svc = m.getOrDefault("services", "");
                Set<String> services = new LinkedHashSet<>();
                for (String s : svc.split(",")) if (!s.isBlank()) services.add(s.trim());
                Entry e = new Entry(m.get("id"), m.get("type"), m.get("dim"), Integer.parseInt(m.get("x")),
                        Integer.parseInt(m.get("y")), Integer.parseInt(m.get("z")), m.get("node"), m.get("settlement"),
                        services, m.getOrDefault("source", ""));
                if (e.id() != null && e.type() != null && e.dimension() != null) idx.byId.put(e.id(), e);
            } catch (RuntimeException ignored) {
                // a malformed row is dropped, the rest load
            }
        }
        return idx;
    }
}
