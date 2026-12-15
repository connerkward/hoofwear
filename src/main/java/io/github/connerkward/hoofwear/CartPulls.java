package io.github.connerkward.hoofwear;

import icy.betterhorses.net.BhWagonHitch;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.HorseCartEntity;
import io.github.connerkward.hoofwear.api.CartPullEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The one definition of "this horse is pulling that wagon", and the publisher of {@link CartPullEvent}. The wear code in
 * {@link HoofWear} uses the same {@link #resolve}, so the cart multiplier and the published signal cannot disagree.
 * Pulling is independent of horseshoes: an unshod horse still publishes.
 */
public final class CartPulls {
    /** Icy's marks a horse hitched to a non-Icy's wagon with the entity tag {@code icys-better-horses:wagon=<uuid>}. */
    private static final String WAGON_TAG_PREFIX = "icys-better-horses:wagon=";
    private static final double MAX_STEP_PER_TICK = 8.0;
    private static final double MIN_STEP_PER_TICK = 0.001;

    private static final class State {
        final Entity wagon;
        double x, z;
        int tick;

        State(Entity wagon, double x, double z, int tick) {
            this.wagon = wagon;
            this.x = x;
            this.z = z;
            this.tick = tick;
        }
    }

    private static final Map<AbstractHorse, State> ACTIVE = new WeakHashMap<>();

    private CartPulls() {}

    /** The wagon this horse is pulling, or null. Server side only. */
    @Nullable
    public static Entity resolve(AbstractHorse horse) {
        if (!(horse.level() instanceof ServerLevel level)) return null;
        if (horse instanceof IHorseData data && data.bh_hasCartGear()) {
            HorseCartEntity cart = data.bh_getCartEntity();
            if (cart != null && !cart.isRemoved() && !cart.isPlaced()) return cart;
        }
        if (BhWagonHitch.hitched(horse)) {
            for (String tag : horse.getTags()) {
                if (!tag.startsWith(WAGON_TAG_PREFIX)) continue;
                try {
                    Entity wagon = level.getEntity(UUID.fromString(tag.substring(WAGON_TAG_PREFIX.length())));
                    if (wagon != null && !wagon.isRemoved()) return wagon;
                } catch (IllegalArgumentException malformed) {
                    // malformed tag: treat as not pulling
                }
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractHorse horse) || horse.level().isClientSide) return;
        Entity wagon = resolve(horse);
        State s = ACTIVE.get(horse);
        if (s != null && s.wagon != wagon) {
            ACTIVE.remove(horse);
            NeoForge.EVENT_BUS.post(new CartPullEvent.Stop(horse, s.wagon));
            s = null;
        }
        if (wagon == null) return;
        if (s == null) {
            ACTIVE.put(horse, new State(wagon, horse.getX(), horse.getZ(), horse.tickCount));
            NeoForge.EVENT_BUS.post(new CartPullEvent.Start(horse, wagon));
            return;
        }
        double dx = horse.getX() - s.x, dz = horse.getZ() - s.z;
        boolean consecutive = horse.tickCount - s.tick <= 2;
        s.x = horse.getX();
        s.z = horse.getZ();
        s.tick = horse.tickCount;
        if (!consecutive) return;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < MIN_STEP_PER_TICK || dist > MAX_STEP_PER_TICK) return;
        NeoForge.EVENT_BUS.post(new CartPullEvent.Distance(horse, wagon, dist));
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof AbstractHorse horse) || event.getLevel().isClientSide) return;
        State s = ACTIVE.remove(horse);
        if (s != null) NeoForge.EVENT_BUS.post(new CartPullEvent.Stop(horse, s.wagon));
    }
}
