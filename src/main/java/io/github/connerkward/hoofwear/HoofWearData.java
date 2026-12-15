package io.github.connerkward.hoofwear;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Where condition lives on 1.21.1: a NeoForge data attachment on the horse ({@code tradewind_horseshoes:condition}, saved under the entity's
 * {@code neoforge:attachments}) and an item data component on the fitted shoe ({@code tradewind_horseshoes:condition}, synced to clients
 * for the durability bar and tooltip).
 */
public final class HoofWearData {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, HoofWearMod.MODID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, HoofWearMod.MODID);

    /** Horse hoof condition 0-100. Absent = never worn (reads as 100). */
    public static final Supplier<AttachmentType<Double>> HORSE_CONDITION = ATTACHMENTS.register("condition",
            () -> AttachmentType.builder(() -> HoofCondition.FULL).serialize(Codec.DOUBLE).build());

    /** Condition carried by a worn horseshoe stack. Absent at full condition so fresh shoes stay stackable. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> SHOE_CONDITION = COMPONENTS.registerComponentType("condition",
            b -> b.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE));

    private HoofWearData() {}

    static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
        COMPONENTS.register(bus);
    }
}
