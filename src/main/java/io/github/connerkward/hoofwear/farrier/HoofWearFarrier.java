package io.github.connerkward.hoofwear.farrier;

import com.google.common.collect.ImmutableSet;
import io.github.connerkward.hoofwear.HoofWearMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Farrier Station block, repair menu, POI, and Farrier villager profession under the main hoofwear modid.
 * (The 1.20.1 build also remapped ids from the old split {@code hoofwear_farrier} prototype; 1.21.1 worlds never had it, so
 * that remap was dropped.)
 */
public final class HoofWearFarrier {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HoofWearMod.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HoofWearMod.MODID);
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, HoofWearMod.MODID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, HoofWearMod.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, HoofWearMod.MODID);

    public static final DeferredHolder<Block, FarrierStationBlock> FARRIER_STATION = BLOCKS.register("farrier_station", () -> new FarrierStationBlock());
    public static final DeferredHolder<Item, BlockItem> FARRIER_STATION_ITEM = ITEMS.registerSimpleBlockItem(FARRIER_STATION);
    public static final DeferredHolder<PoiType, PoiType> FARRIER_POI = POI_TYPES.register("farrier",
            () -> new PoiType(ImmutableSet.copyOf(FARRIER_STATION.get().getStateDefinition().getPossibleStates()), 1, 1));
    public static final DeferredHolder<VillagerProfession, VillagerProfession> FARRIER = PROFESSIONS.register("farrier",
            () -> new VillagerProfession("farrier",
                    holder -> holder.is(FARRIER_POI.getKey()), holder -> holder.is(FARRIER_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ANVIL_USE));
    public static final DeferredHolder<MenuType<?>, MenuType<FarrierStationMenu>> FARRIER_STATION_MENU = MENUS.register("farrier_station",
            () -> new MenuType<>(FarrierStationMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private HoofWearFarrier() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        POI_TYPES.register(bus);
        PROFESSIONS.register(bus);
        MENUS.register(bus);
    }

    public static void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(FARRIER_STATION_ITEM.get());
    }
}
