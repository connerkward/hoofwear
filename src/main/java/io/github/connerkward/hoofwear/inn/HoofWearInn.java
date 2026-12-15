package io.github.connerkward.hoofwear.inn;

import com.google.common.collect.ImmutableSet;
import io.github.connerkward.hoofwear.HoofWearMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Inn Counter block (Innkeeper's job block, the inn's stop anchor), its POI and the Innkeeper profession. */
public final class HoofWearInn {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HoofWearMod.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HoofWearMod.MODID);
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, HoofWearMod.MODID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, HoofWearMod.MODID);

    public static final DeferredHolder<Block, InnCounterBlock> INN_COUNTER = BLOCKS.register("inn_counter", InnCounterBlock::new);
    public static final DeferredHolder<Item, BlockItem> INN_COUNTER_ITEM = ITEMS.registerSimpleBlockItem(INN_COUNTER);
    public static final DeferredHolder<PoiType, PoiType> INNKEEPER_POI = POI_TYPES.register("innkeeper",
            () -> new PoiType(ImmutableSet.copyOf(INN_COUNTER.get().getStateDefinition().getPossibleStates()), 1, 1));
    public static final DeferredHolder<VillagerProfession, VillagerProfession> INNKEEPER = PROFESSIONS.register("innkeeper",
            () -> new VillagerProfession("innkeeper",
                    holder -> holder.is(INNKEEPER_POI.getKey()), holder -> holder.is(INNKEEPER_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.BARREL_OPEN));

    private HoofWearInn() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        POI_TYPES.register(bus);
        PROFESSIONS.register(bus);
    }

    public static void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(INN_COUNTER_ITEM.get());
    }
}
