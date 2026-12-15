package io.github.connerkward.hoofwear.api;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * A repair/replacement recipe other mods can add to the Farrier Station's two-slot menu (left slot + right slot -> result, no XP).
 * Register with {@link HoofWearApi#registerFarrierService}. Hoofwear's own horseshoe repair always has first claim on a slot pair;
 * registered services are asked in registration order.
 */
public interface FarrierService {
    /** Unique id, e.g. {@code tradewind_wagons:wheel_repair}. Shown in the log and by /hoofwear services. */
    ResourceLocation id();

    /** May this stack be placed in the left slot? Called on both sides. */
    boolean acceptsLeft(ItemStack stack);

    /** May this stack be placed in the right slot? Called on both sides. */
    boolean acceptsRight(ItemStack stack);

    /**
     * @return the result for these inputs, or null if this service does not apply. Must not mutate the inputs. One item is
     * consumed from the left slot; {@code materialCost} items are taken from the right slot.
     */
    @Nullable
    Result tryService(ItemStack left, ItemStack right);

    record Result(ItemStack output, int materialCost) {}
}
