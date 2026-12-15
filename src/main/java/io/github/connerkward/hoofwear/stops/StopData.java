package io.github.connerkward.hoofwear.stops;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** World save of the stop registry: {@code <world>/data/hoofwear_travel_stops.dat}, on the overworld, all dimensions. */
public final class StopData extends SavedData {
    public static final String NAME = "hoofwear_travel_stops";
    final StopIndex index;

    private StopData(StopIndex index) { this.index = index; }

    public static StopData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(() -> new StopData(new StopIndex()), StopData::load, null), NAME);
    }

    private static StopData load(CompoundTag tag, HolderLookup.Provider lookup) {
        List<Map<String, String>> rows = new ArrayList<>();
        ListTag list = tag.getList("stops", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            Map<String, String> m = new LinkedHashMap<>();
            for (String k : c.getAllKeys()) m.put(k, c.getString(k));
            rows.add(m);
        }
        return new StopData(StopIndex.fromRows(rows));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        ListTag list = new ListTag();
        for (Map<String, String> m : index.toRows()) {
            CompoundTag c = new CompoundTag();
            m.forEach(c::putString);
            list.add(c);
        }
        tag.put("stops", list);
        tag.putInt("version", 1);
        return tag;
    }
}
