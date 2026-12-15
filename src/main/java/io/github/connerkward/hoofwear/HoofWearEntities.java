package io.github.connerkward.hoofwear;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HoofWearEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, HoofWearMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownHorseshoe>> THROWN_HORSESHOE = ENTITIES.register("thrown_horseshoe",
            () -> EntityType.Builder.<ThrownHorseshoe>of(ThrownHorseshoe::new, MobCategory.MISC)
                    .sized(0.35F, 0.1F).clientTrackingRange(4).updateInterval(10).build("thrown_horseshoe"));

    private HoofWearEntities() {}
}
