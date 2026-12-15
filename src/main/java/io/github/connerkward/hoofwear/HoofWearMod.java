package io.github.connerkward.hoofwear;

import com.mojang.logging.LogUtils;
import io.github.connerkward.hoofwear.farrier.FarrierEvents;
import io.github.connerkward.hoofwear.farrier.HoofWearFarrier;
import io.github.connerkward.hoofwear.farrier.VillagePools;
import io.github.connerkward.hoofwear.inn.HoofWearInn;
import io.github.connerkward.hoofwear.inn.InnEvents;
import io.github.connerkward.hoofwear.inn.InnPools;
import io.github.connerkward.hoofwear.stops.StopCommands;
import io.github.connerkward.hoofwear.stops.StopScanner;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Hoof wear + farrier companion for Icy's Better Horses.
 * Required on both server and clients (registers thrown_horseshoe entity/renderer, Farrier Station block/GUI, Farrier villager,
 * and the tradewind_horseshoes:condition item component).
 */
@Mod(HoofWearMod.MODID)
public class HoofWearMod {
    public static final String MODID = "tradewind_horseshoes";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HoofWearMod(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, HoofWearConfig.SPEC, "tradewind_horseshoes-common.toml");
        HoofWearData.register(bus);
        HoofWearEntities.ENTITIES.register(bus);
        HoofWearFarrier.register(bus);
        bus.addListener(HoofWearFarrier::onCreativeTab);
        HoofWearInn.register(bus);
        bus.addListener(HoofWearInn::onCreativeTab);
        NeoForge.EVENT_BUS.register(HoofWearEvents.class);
        NeoForge.EVENT_BUS.register(CartPulls.class);
        NeoForge.EVENT_BUS.register(HoofWearTrades.class);
        NeoForge.EVENT_BUS.register(HoofWearPitching.class);
        NeoForge.EVENT_BUS.register(FarrierEvents.class);
        NeoForge.EVENT_BUS.register(VillagePools.class);
        NeoForge.EVENT_BUS.register(InnEvents.class);
        NeoForge.EVENT_BUS.register(InnPools.class);
        NeoForge.EVENT_BUS.register(StopScanner.class);
        NeoForge.EVENT_BUS.register(StopCommands.class);
        LOGGER.info("Hoof Wear loaded (server-side step counting, Farrier Station & villager; stamina intentionally not implemented)");
    }
}
