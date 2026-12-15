package io.github.connerkward.hoofwear.inn;

import io.github.connerkward.hoofwear.HoofWearConfig;
import io.github.connerkward.hoofwear.HoofWearMod;
import io.github.connerkward.hoofwear.farrier.VillagePools;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Adds the Inn to the same village house pools as the Farrier Stable (built-in pool table + name guess), one of the five
 * vanilla-style inns per pool; one inn per village style in the farrier table (vanilla, CTOV, TnT, Epic, tidal, Chinese). OFF by default ({@code [inn] villageInnEnabled}).
 */
public final class InnPools {
    public static final Set<String> STYLES = Set.of("plains", "desert", "savanna", "snowy", "taiga");
    private static final Set<StructureTemplatePool> DONE = Collections.newSetFromMap(new IdentityHashMap<>());

    private InnPools() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        int weight = HoofWearConfig.VILLAGE_INN_WEIGHT.get();
        if (!HoofWearConfig.VILLAGE_INN_ENABLED.get() || weight <= 0) {
            HoofWearMod.LOGGER.info("Inn: village pool placement off (villageInnEnabled=false or weight 0)");
            return;
        }
        Registry<StructureTemplatePool> pools = event.getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        Set<String> styles = new HashSet<>(STYLES);
        Map<String, String> table = VillagePools.loadPoolMap(new HashSet<>());
        Set<String> exclude = new HashSet<>(HoofWearConfig.VILLAGE_STABLE_EXCLUDE.get());
        int added = 0;
        for (ResourceLocation id : new ArrayList<>(pools.keySet())) {
            String style = table.get(id.toString());
            if (style == null || exclude.contains(id.toString())) continue;
            String inn = style;   // an inn template exists for every style in the table (tools/gen_inn.py, from gen_stable.STYLES)
            StructureTemplatePool pool = pools.get(id);
            if (pool == null || !DONE.add(pool)) continue;
            try {
                StructurePoolElement el = StructurePoolElement.legacy(HoofWearMod.MODID + ":village/inn_" + inn)
                        .apply(StructureTemplatePool.Projection.RIGID);
                VillagePools.addElement(pool, el, weight);
                added++;
            } catch (ReflectiveOperationException | RuntimeException e) {
                DONE.remove(pool);
                HoofWearMod.LOGGER.error("Inn: could not add to {}: {}", id, e.toString());
            }
        }
        HoofWearMod.LOGGER.info("Inn: added to {} village house pools (weight {})", added, weight);
    }
}
