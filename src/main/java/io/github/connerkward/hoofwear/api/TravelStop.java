package io.github.connerkward.hoofwear.api;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.Set;

/**
 * One travel stop (a stable, an inn, later a port) as other mods see it. Immutable snapshot; read it again from
 * {@link TravelStops} after a {@link TravelStopEvent}.
 *
 * @param id         stable id, {@code <type>@<dimension>/<x>,<y>,<z>} of the block that first registered it
 * @param type       {@link TravelStops#STABLE}, {@link TravelStops#INN}, {@link TravelStops#PORT} or a custom type
 * @param dimension  dimension id, e.g. {@code minecraft:overworld}
 * @param pos        the stop's anchor block (the Farrier Station / Inn Counter, or what the registering mod passed)
 * @param nodeId     owning Caravan Roads graph node (nearest node within {@code graphNodeRadius}), if any
 * @param settlement that node's display name, if any
 * @param services   service ids ({@link TravelStops#SERVICE_FARRIER} etc.)
 * @param source     who registered it: {@code block} (found by chunk scan / placement) or the registering mod's id
 */
public record TravelStop(String id, String type, ResourceLocation dimension, BlockPos pos, Optional<String> nodeId,
                         Optional<String> settlement, Set<String> services, String source) {
    public boolean offers(String service) {
        return services.contains(service);
    }
}
