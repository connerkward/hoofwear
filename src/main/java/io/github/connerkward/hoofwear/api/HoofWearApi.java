package io.github.connerkward.hoofwear.api;

import io.github.connerkward.hoofwear.HoofCondition;
import io.github.connerkward.hoofwear.CartPulls;
import io.github.connerkward.hoofwear.HoofWear;
import io.github.connerkward.hoofwear.HoofWearMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.annotation.Nullable;

/**
 * Public, server-side-only API for other mods, KubeJS and datapack glue. Call on the logical server only.
 * KubeJS: {@code const Api = Java.loadClass('io.github.connerkward.hoofwear.api.HoofWearApi'); Api.restore(horse, player);}
 */
public final class HoofWearApi {
    private HoofWearApi() {}

    private static final List<FarrierService> FARRIER_SERVICES = new CopyOnWriteArrayList<>();

    /** The wagon (Icy's cart or Trotting Wagons wagon) this horse is pulling right now, or null. The same answer the {@link CartPullEvent}s are based on. */
    @Nullable
    public static Entity getPulledWagon(AbstractHorse horse) {
        return CartPulls.resolve(horse);
    }

    public static boolean isPulling(AbstractHorse horse) {
        return CartPulls.resolve(horse) != null;
    }

    /**
     * Adds a service to the Farrier Station menu. Safe to call from mod construction or common setup; a duplicate id is ignored.
     * The menu validates slots on the client too, so register on both sides (do not gate on the logical server).
     */
    public static void registerFarrierService(FarrierService service) {
        for (FarrierService s : FARRIER_SERVICES) if (s.id().equals(service.id())) return;
        FARRIER_SERVICES.add(service);
        HoofWearMod.LOGGER.info("Farrier Station: service registered: {}", service.id());
    }

    /** Registered services in registration order (snapshot). */
    public static List<FarrierService> farrierServices() {
        return List.copyOf(FARRIER_SERVICES);
    }

    /** Condition 0-100 (100 for a horse that has never worn). Valid whether or not the horse is currently shod. */
    public static double getCondition(AbstractHorse horse) {
        return HoofCondition.get(horse);
    }

    /** Sets condition (clamped to 0-100). No event is posted. */
    public static void setCondition(AbstractHorse horse, double value) {
        HoofCondition.set(horse, value);
    }

    /** True when Icy's reports a horseshoe in the horse's hooves gear slot. */
    public static boolean isShod(AbstractHorse horse) {
        return HoofWear.isShod(horse);
    }

    /** True when the stack is the configured shoe item (default icys-better-horses:horse_hooves_gear). */
    public static boolean isShoeItem(ItemStack stack) {
        return HoofWear.isShoeItem(stack);
    }

    /**
     * Restores condition to 100, clears this mod's own Slowness marker effect and posts {@link HoofRestoredEvent}.
     * Payment, item consumption and messaging are the caller's job.
     *
     * @return false (and does nothing) if the horse was already at 100
     */
    public static boolean restore(AbstractHorse horse, @Nullable Player by) {
        double before = HoofCondition.get(horse);
        if (before >= HoofCondition.FULL - 0.05) return false;
        HoofCondition.set(horse, HoofCondition.FULL);
        HoofWear.clearOwnEffect(horse);
        NeoForge.EVENT_BUS.post(new HoofRestoredEvent(horse, by, before));
        return true;
    }
}
