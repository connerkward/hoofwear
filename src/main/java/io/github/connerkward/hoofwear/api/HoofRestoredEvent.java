package io.github.connerkward.hoofwear.api;

import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;

import javax.annotation.Nullable;

/** Posted on the NeoForge game bus (server side) after a horse's hoof condition has been restored to 100 via {@link HoofWearApi#restore}. */
public class HoofRestoredEvent extends Event {
    private final AbstractHorse horse;
    @Nullable private final Player restoredBy;
    private final double previousCondition;

    public HoofRestoredEvent(AbstractHorse horse, @Nullable Player restoredBy, double previousCondition) {
        this.horse = horse;
        this.restoredBy = restoredBy;
        this.previousCondition = previousCondition;
    }

    public AbstractHorse getHorse() { return horse; }
    /** The player who paid for / performed the restore, or null for commands and scripts. */
    @Nullable public Player getRestoredBy() { return restoredBy; }
    public double getPreviousCondition() { return previousCondition; }
}
