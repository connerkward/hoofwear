package io.github.connerkward.hoofwear.farrier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import io.github.connerkward.hoofwear.HoofWearConfig;
import io.github.connerkward.hoofwear.HoofWearMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.bus.api.SubscribeEvent;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Adds a Farrier Stable (one per village style: vanilla, CTOV, Towns and Towers, plus a name-guess fallback for other mods)
 * to the village house pools at server start. Pool internals are reached by field TYPE, not name, for Mojang/SRG compat.
 */
public final class VillagePools {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<StructureTemplatePool> DONE = Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Pattern HOUSE_POOL = Pattern.compile("^village/(?:.+/)?houses?(?:/regular)?$");
    private static final Pattern NOT_A_TOWN = Pattern.compile("zombie|underground|piglin|nilotic|wandering|camp|/side/|outpost");

    /** Pool weight of the flavour stable (a common house is ~2). */
    private static final int MADNES_WEIGHT = 2;

    private VillagePools() {}

    public static Map<String, String> loadPoolMap(Set<String> styles) {
        Map<String, String> map = new HashMap<>();
        try (InputStream in = VillagePools.class.getResourceAsStream("/farrier_village_styles.json")) {
            if (in == null) throw new IOException("farrier_village_styles.json missing");
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("pools").entrySet()) map.put(e.getKey(), e.getValue().getAsString());
            root.getAsJsonArray("styles").forEach(j -> styles.add(j.getAsString()));
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Farrier stable: could not read style table: {}", e.toString());
        }
        return map;
    }

    public static String guessStyle(ResourceLocation id, Set<String> styles) {
        String p = id.getPath();
        String g = p.contains("desert") || p.contains("sand") || p.contains("mesa") || p.contains("badlands") ? "desert"
                : p.contains("savanna") ? "savanna"
                : p.contains("snow") || p.contains("ice") || p.contains("frozen") ? "snowy"
                : p.contains("taiga") || p.contains("spruce") ? "taiga" : "plains";
        return styles.contains(g) ? g : "plains";
    }

    /**
     * MM-D505: the stable templates are NO LONGER village house-pool elements. civ-layer's road-gate stable
     * placer puts exactly one farrier stable per village, beside it, in the village's own style (the flavour build is kept as
     * template data only). Kept as a registered no-op so the pool table helpers below (used by the inn pools) stay in one place.
     */
    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        LOGGER.info("Farrier stable: not added to village house pools (placed once per village by civ-layer's stable placer, MM-D505)");
    }

    @SuppressWarnings("unchecked")
    public static void addElement(StructureTemplatePool pool, StructurePoolElement element, int weight) throws ReflectiveOperationException {
        Field raw = null, flat = null;
        for (Field f : StructureTemplatePool.class.getDeclaredFields()) {
            String type = f.getGenericType().getTypeName();
            if (!List.class.isAssignableFrom(f.getType()) && !f.getType().getName().contains("ObjectArrayList")) continue;
            if (type.contains("Pair") && type.contains("StructurePoolElement")) raw = f;
            else if (type.contains("StructurePoolElement")) flat = f;
        }
        if (raw == null || flat == null) throw new NoSuchFieldException("StructureTemplatePool element lists not found");
        raw.setAccessible(true);
        flat.setAccessible(true);
        List<Pair<StructurePoolElement, Integer>> rawList = new ArrayList<>((List<Pair<StructurePoolElement, Integer>>) raw.get(pool));
        rawList.add(Pair.of(element, weight));
        raw.set(pool, rawList);
        List<StructurePoolElement> flatList = (List<StructurePoolElement>) flat.get(pool);
        for (int i = 0; i < weight; i++) flatList.add(element);
    }
}
