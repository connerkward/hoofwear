package io.github.connerkward.hoofwear.stops;

import io.github.connerkward.hoofwear.inn.InnRules;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StopIndexTest {
    static final String OW = "minecraft:overworld", NE = "minecraft:the_nether";

    static StopIndex.Entry e(String type, String dim, int x, int y, int z) {
        return new StopIndex.Entry(StopIndex.idFor(type, dim, x, y, z), type, dim, x, y, z, null, null, Set.of("rest"), "block");
    }

    @Test void addAndMergeWithinRadius() {
        StopIndex idx = new StopIndex();
        assertTrue(idx.add(e("inn", OW, 0, 64, 0), 12).added());
        StopIndex.Result r = idx.add(e("inn", OW, 5, 64, 5), 12);
        assertFalse(r.added());
        assertEquals(StopIndex.idFor("inn", OW, 0, 64, 0), r.stop().id());
        assertTrue(idx.add(e("stable", OW, 5, 64, 5), 12).added(), "other type is its own stop");
        assertTrue(idx.add(e("inn", OW, 50, 64, 0), 12).added(), "beyond merge radius");
        assertTrue(idx.add(e("inn", NE, 0, 64, 0), 12).added(), "other dimension");
        assertTrue(idx.add(e("inn", OW, 2, 120, 0), 12).added(), "far above is not the same building");
        assertFalse(idx.add(e("inn", OW, 0, 64, 0), 12).added(), "same id twice");
        assertEquals(5, idx.size());
    }

    @Test void nearestByTypeAndRadius() {
        StopIndex idx = new StopIndex();
        idx.add(e("inn", OW, 100, 64, 0), 0);
        idx.add(e("inn", OW, -30, 64, 0), 0);
        idx.add(e("stable", OW, 1, 64, 1), 0);
        idx.add(e("inn", NE, 0, 64, 0), 0);
        assertEquals(-30, idx.nearest(OW, 0, 0, "inn", 0, s -> true).orElseThrow().x());
        assertEquals("stable", idx.nearest(OW, 0, 0, null, 0, s -> true).orElseThrow().type());
        assertTrue(idx.nearest(OW, 0, 0, "inn", 20, s -> true).isEmpty());
        assertTrue(idx.nearest(OW, 0, 0, "port", 0, s -> true).isEmpty());
        List<StopIndex.Entry> w = idx.within(OW, 0, 0, "inn", 200);
        assertEquals(List.of(-30, 100), w.stream().map(StopIndex.Entry::x).toList());
    }

    @Test void alongOrdersByDistanceAndRespectsCorridor() {
        StopIndex idx = new StopIndex();
        idx.add(e("inn", OW, 500, 64, 10), 0);   // on leg 1, 10 off
        idx.add(e("stable", OW, 100, 64, -5), 0); // on leg 1, near start
        idx.add(e("inn", OW, 1000, 64, 300), 0);  // on leg 2 (1000,0)->(1000,1000)
        idx.add(e("inn", OW, 400, 64, 200), 0);   // too far off
        idx.add(e("inn", NE, 500, 64, 0), 0);     // other dim
        List<int[]> route = List.of(new int[]{0, 0}, new int[]{1000, 0}, new int[]{1000, 1000});
        List<StopIndex.AlongHit> hits = idx.along(OW, route, 64, null);
        assertEquals(List.of(100, 500, 1000), hits.stream().map(h -> h.stop().x()).toList());
        assertEquals(1300, hits.get(2).distanceAlong(), 1e-6);
        assertEquals(10, hits.get(1).offRoute(), 1e-6);
        assertEquals(2, idx.along(OW, route, 64, "inn").size());
        assertTrue(idx.along(OW, List.of(), 64, null).isEmpty());
    }

    @Test void byNodeInChunkRemoveUpdate() {
        StopIndex idx = new StopIndex();
        StopIndex.Entry a = e("inn", OW, 17, 64, -1);
        idx.add(a, 0);
        assertTrue(idx.update(a.withNode("village:abc", "Oakford")));
        assertEquals(1, idx.byNode("village:abc").size());
        assertEquals(1, idx.inChunk(OW, 1, -1).size());
        assertTrue(idx.inChunk(OW, 0, 0).isEmpty());
        assertTrue(idx.remove(a.id()).isPresent());
        assertEquals(0, idx.size());
        assertFalse(idx.update(a));
    }

    @Test void rowsRoundTripAndBadRowsDropped() {
        StopIndex idx = new StopIndex();
        idx.add(e("inn", OW, 1, 2, 3).withNode("n1", "Town"), 0);
        idx.add(new StopIndex.Entry("port@x/0,0,0", "port", OW, 0, 0, 0, null, null, Set.of(), "ports"), 0);
        List<Map<String, String>> rows = new java.util.ArrayList<>(idx.toRows());
        rows.add(Map.of("id", "broken", "type", "inn", "dim", OW, "x", "NaN"));
        StopIndex back = StopIndex.fromRows(rows);
        assertEquals(2, back.size());
        StopIndex.Entry inn = back.get(StopIndex.idFor("inn", OW, 1, 2, 3)).orElseThrow();
        assertEquals("n1", inn.nodeId());
        assertEquals("Town", inn.settlement());
        assertEquals(Set.of("rest"), inn.services());
        StopIndex.Entry port = back.get("port@x/0,0,0").orElseThrow();
        assertNull(port.nodeId());
        assertTrue(port.services().isEmpty());
        assertEquals("ports", port.source());
    }

    @Test void innRestRules() {
        assertEquals(1, InnRules.needed(1, 100));
        assertEquals(1, InnRules.needed(4, 0));
        assertEquals(2, InnRules.needed(4, 50));
        assertEquals(3, InnRules.needed(5, 50));
        assertTrue(InnRules.nightSkips(1, 1, 100));
        assertFalse(InnRules.nightSkips(3, 2, 100));
        assertFalse(InnRules.nightSkips(3, 3, 101));
        assertFalse(InnRules.nightSkips(0, 0, 100));
        assertEquals(24000L, InnRules.nextMorning(13000L));
        assertEquals(48000L, InnRules.nextMorning(24000L + 18000L));
    }
}
