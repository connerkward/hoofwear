package io.github.connerkward.hoofwear.api;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.neoforged.bus.api.Event;

/**
 * The cart-pull signal. Hoofwear is the single place that decides "this horse is pulling this wagon" (Icy's Horse Cart, or a
 * Trotting Wagons wagon that Icy's marked the horse as hitched to). Posted on the NeoForge game bus (NeoForge.EVENT_BUS), server
 * side only, at most once per tick per horse. Other mods subscribe instead of re-detecting, so they can never disagree with
 * hoofwear's own cart wear multiplier.
 *
 * <p>Fired for every pulling horse, shod or not. The wagon is the entity being pulled: an Icy's {@code HorseCartEntity}
 * (never a placed one) or a Trotting Wagons wagon.
 */
public abstract class CartPullEvent extends Event {
    private final AbstractHorse horse;
    private final Entity wagon;

    protected CartPullEvent(AbstractHorse horse, Entity wagon) {
        this.horse = horse;
        this.wagon = wagon;
    }

    public AbstractHorse getHorse() { return horse; }
    public Entity getWagon() { return wagon; }

    /** The horse has started pulling {@code wagon} (also fired when a horse is first seen already hitched, e.g. after a reload). */
    public static class Start extends CartPullEvent {
        public Start(AbstractHorse horse, Entity wagon) { super(horse, wagon); }
    }

    /** The horse stopped pulling {@code wagon}: unhitched, cart removed, horse unloaded or died. The wagon may already be removed. */
    public static class Stop extends CartPullEvent {
        public Stop(AbstractHorse horse, Entity wagon) { super(horse, wagon); }
    }

    /** One tick of travel while pulling: horizontal blocks the horse moved since the previous tick (jumps above 8 blocks are dropped as teleports). */
    public static class Distance extends CartPullEvent {
        private final double blocks;

        public Distance(AbstractHorse horse, Entity wagon, double blocks) {
            super(horse, wagon);
            this.blocks = blocks;
        }

        public double getBlocks() { return blocks; }
    }
}
