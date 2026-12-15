package io.github.connerkward.hoofwear.stops;

import io.github.connerkward.hoofwear.HoofWearConfig;
import io.github.connerkward.hoofwear.api.TravelStops;
import io.github.connerkward.hoofwear.farrier.HoofWearFarrier;
import io.github.connerkward.hoofwear.inn.HoofWearInn;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Finds stop blocks: every loaded chunk is checked once (block palette first, so chunks without a Farrier Station or
 * Inn Counter cost almost nothing), and placing or breaking one re-checks its chunk. A stop registered from a block whose
 * block is gone is removed when its chunk is checked again.
 */
public final class StopScanner {
    public static final String SOURCE_BLOCK = "block";
    private static final Map<ResourceKey<Level>, Set<Long>> QUEUE = new ConcurrentHashMap<>();

    private StopScanner() {}

    /** Stop type for a block, or null. */
    public static String typeOf(BlockState s) {
        if (s.is(HoofWearFarrier.FARRIER_STATION.get())) return TravelStops.STABLE;
        if (s.is(HoofWearInn.INN_COUNTER.get())) return TravelStops.INN;
        return null;
    }

    public static Set<String> servicesOf(String type) {
        if (TravelStops.STABLE.equals(type)) return Set.of(TravelStops.SERVICE_FARRIER, TravelStops.SERVICE_STABLING);
        if (TravelStops.INN.equals(type)) return Set.of(TravelStops.SERVICE_REST, TravelStops.SERVICE_SET_SPAWN, TravelStops.SERVICE_FOOD);
        return Set.of();
    }

    private static boolean isStopBlock(BlockState s) {
        Block b = s.getBlock();
        return b == HoofWearFarrier.FARRIER_STATION.get() || b == HoofWearInn.INN_COUNTER.get();
    }

    public static void enqueue(ServerLevel level, ChunkPos pos) {
        QUEUE.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(pos.toLong());
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk && StopRegistry.enabled())
            enqueue(level, event.getChunk().getPos());
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level && typeOf(event.getPlacedBlock()) != null && StopRegistry.enabled())
            enqueue(level, new ChunkPos(event.getPos()));
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && typeOf(event.getState()) != null && StopRegistry.enabled())
            enqueue(level, new ChunkPos(event.getPos()));
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Set<Long> q = QUEUE.get(level.dimension());
        if (q == null || q.isEmpty() || !StopRegistry.enabled()) return;
        int budget = HoofWearConfig.STOPS_SCAN_PER_TICK.get();
        var it = q.iterator();
        List<Long> batch = new ArrayList<>();
        while (it.hasNext() && batch.size() < budget) { batch.add(it.next()); it.remove(); }
        for (long l : batch) {
            ChunkPos cp = new ChunkPos(l);
            LevelChunk chunk = level.getChunkSource().getChunkNow(cp.x, cp.z);
            if (chunk != null) scan(level, chunk);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) { QUEUE.clear(); }

    /** Registers every stop block in the chunk and drops block-sourced stops of this chunk whose block is gone. */
    public static int scan(ServerLevel level, LevelChunk chunk) {
        Set<BlockPos> found = new LinkedHashSet<>();
        LevelChunkSection[] sections = chunk.getSections();
        int minY = chunk.getMinBuildHeight();
        ChunkPos cp = chunk.getPos();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection sec = sections[i];
            if (sec == null || sec.hasOnlyAir() || !sec.maybeHas(StopScanner::isStopBlock)) continue;
            int baseY = minY + (i << 4);
            for (int y = 0; y < 16; y++)
                for (int z = 0; z < 16; z++)
                    for (int x = 0; x < 16; x++)
                        if (isStopBlock(sec.getBlockState(x, y, z))) found.add(new BlockPos(cp.getMinBlockX() + x, baseY + y, cp.getMinBlockZ() + z));
        }
        // stale block-sourced stops in this chunk
        StopIndex idx = StopRegistry.index(level.getServer());
        for (StopIndex.Entry e : idx.inChunk(StopRegistry.dim(level), cp.x, cp.z)) {
            if (!SOURCE_BLOCK.equals(e.source())) continue;
            BlockPos p = new BlockPos(e.x(), e.y(), e.z());
            if (!e.type().equals(typeOf(chunk.getBlockState(p)))) StopRegistry.remove(level, e.id());
            else if (e.nodeId() == null) {
                StopIndex.Entry l = StopRegistry.link(level, e);
                if (l != e) { idx.update(l); StopRegistry.dirty(level.getServer()); }
            }
        }
        int added = 0;
        for (BlockPos p : found) {
            String type = typeOf(chunk.getBlockState(p));
            int before = idx.size();
            StopRegistry.register(level, p, type, servicesOf(type), SOURCE_BLOCK);
            if (idx.size() > before) added++;
        }
        return added;
    }
}
