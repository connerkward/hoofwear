package io.github.connerkward.hoofwear;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Pure server-side wear rules. No client classes. */
public final class HoofWear {
    public static final TagKey<Block> HARD_GROUND = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(HoofWearMod.MODID, "hard_ground"));
    /** Per-tick horizontal movement above this is a teleport / lead snap / vehicle jump, not walking. */
    static final double MAX_STEP_PER_TICK = 8.0;
    private static final double MIN_STEP_PER_TICK = 0.005;

    /** True when Icy's reports a horseshoe in the horse's hooves gear slot (server-authoritative synced flag). */
    public static boolean isShod(AbstractHorse horse) {
        return horse instanceof IHorseData data && data.bh_hasGear(GearSlot.HOOVES);
    }

    public static boolean isShoeItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && id.toString().equals(HoofWearConfig.SHOE_ITEM.get());
    }

    /**
     * Last server-side position seen for each shod horse (runtime only, never saved). The mod keeps its own record instead of
     * trusting vanilla's xo/zo, which other code (teleports, /data merge, other mods) may rewrite.
     */
    private static final Map<AbstractHorse, double[]> LAST = new WeakHashMap<>();

    /**
     * Tracks the ItemStack instance last seen in GearSlot.HOOVES per horse (Empty when unshod). Distinguishes swapping in a
     * fresh untagged shoe (resets condition to 100) from loading a pre-1.3.1 horse save whose shoe wasn't tagged yet.
     */
    private static final Map<AbstractHorse, ItemStack> LAST_SHOE = new WeakHashMap<>();

    /** Forget the position record (horse unshod, unloaded or removed). */
    public static void forget(AbstractHorse horse) {
        LAST.remove(horse);
        LAST_SHOE.put(horse, ItemStack.EMPTY);
    }

    /** Syncs horse condition with the ItemStack in GearSlot.HOOVES when newly loaded or swapped. */
    public static void syncBeforeWear(AbstractHorse horse) {
        if (!(horse instanceof IHorseData data)) return;
        SimpleContainer gear = data.bh_getGearContainer();
        ItemStack shoe = gear.getItem(GearSlot.HOOVES.ordinal());
        if (!isShoeItem(shoe)) {
            LAST_SHOE.put(horse, ItemStack.EMPTY);
            return;
        }
        boolean seenBefore = LAST_SHOE.containsKey(horse);
        ItemStack prev = LAST_SHOE.get(horse);
        if (!seenBefore) {
            if (HoofCondition.hasItemCondition(shoe)) {
                HoofCondition.setHorseOnly(horse, HoofCondition.getItemCondition(shoe));
            } else {
                double c = HoofCondition.get(horse);
                if (c < HoofCondition.FULL - 0.05 && HoofCondition.setItemCondition(shoe, c)) {
                    gear.setChanged();
                }
            }
            LAST_SHOE.put(horse, shoe);
        } else if (prev != shoe) {
            if (HoofCondition.hasItemCondition(shoe)) {
                HoofCondition.setHorseOnly(horse, HoofCondition.getItemCondition(shoe));
            } else {
                HoofCondition.setHorseOnly(horse, HoofCondition.FULL);
                clearOwnEffect(horse);
            }
            LAST_SHOE.put(horse, shoe);
        }
    }

    /** Mirrors condition onto the fitted horseshoe ItemStack NBT so clients see the durability bar. */
    public static void syncShoeItem(AbstractHorse horse, double condition, boolean force) {
        if (!(horse instanceof IHorseData data)) return;
        SimpleContainer gear = data.bh_getGearContainer();
        ItemStack shoe = gear.getItem(GearSlot.HOOVES.ordinal());
        if (!isShoeItem(shoe)) return;
        if (!force) {
            double current = HoofCondition.getItemCondition(shoe);
            boolean crossingFull = current >= HoofCondition.FULL - 0.05 && condition < HoofCondition.FULL - 0.05;
            boolean crossingZero = current > 0.05 && condition <= 0.05;
            if (!crossingFull && !crossingZero && Math.abs(current - condition) < 0.1) return;
        }
        if (HoofCondition.setItemCondition(shoe, condition)) {
            gear.setChanged();
        }
    }

    /** Called every server tick for a shod horse. A step is horizontal distance moved since the previous tick this horse was shod and ticked. */
    public static void tickWear(AbstractHorse horse) {
        double x = horse.getX(), z = horse.getZ();
        double[] last = LAST.get(horse);
        if (last == null) {
            LAST.put(horse, new double[] {x, z, horse.tickCount});
            return;
        }
        double dx = x - last[0], dz = z - last[1];
        boolean consecutive = horse.tickCount - last[2] <= 2;
        last[0] = x; last[1] = z; last[2] = horse.tickCount;
        if (!consecutive) return;
        if (horse.isPassenger() || !horse.onGround() || horse.isInWater() || horse.isUnderWater() || horse.isInLava()) return;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < MIN_STEP_PER_TICK || dist > MAX_STEP_PER_TICK) return;
        BlockState ground = horse.level().getBlockState(horse.getOnPos());
        double mult = ground.is(HARD_GROUND) ? HoofWearConfig.HARD_GROUND_MULTIPLIER.get() : 1.0;
        if (isPullingCartOrWagon(horse)) mult *= HoofWearConfig.CART_WEAR_MULTIPLIER.get();
        double steps = dist / HoofWearConfig.BLOCKS_PER_STEP.get();
        double points = steps / HoofWearConfig.STEPS_PER_POINT.get() * mult;
        double before = HoofCondition.get(horse);
        if (before <= 0) return;
        double after = HoofCondition.clamp(before - points);
        HoofCondition.setHorseOnly(horse, after);
        syncShoeItem(horse, after, false);
    }

    public static boolean isPullingCartOrWagon(AbstractHorse horse) {
        return CartPulls.resolve(horse) != null;
    }

    /** civ-layer convoy entities (caravan wagons, draft mules, escorts) carry this tag; they never wear. */
    public static final String CONVOY_TAG = "civlayer.convoy";

    /**
     * The wear gate. With {@code wear.wearPlayerWagonsOnly} off this is the 1.5.1 rule ({@link #isPlayerOwnedMount}). With it on:
     * a non-player rider or a convoy tag means never; a player riding/leading the horse or sitting on the wagon it pulls means
     * wear; a horse pulling a wagon with no player in the rig never wears; a free horse wears only if a known player owns it.
     */
    public static boolean wears(AbstractHorse horse) {
        if (!HoofWearConfig.PLAYER_WAGONS_ONLY.get()) return isPlayerOwnedMount(horse);
        LivingEntity controller = horse.getControllingPassenger();
        if (controller != null && !(controller instanceof Player)) return false;
        Entity wagon = CartPulls.resolve(horse);
        if (horse.getTags().contains(CONVOY_TAG) || (wagon != null && wagon.getTags().contains(CONVOY_TAG))) return false;
        if (playerInRig(horse, wagon)) return true;
        if (wagon != null) return false;
        return ownedByKnownPlayer(horse);
    }

    /** A player rides or leads the horse, or rides the wagon it pulls (any seat, including stacked passengers). */
    public static boolean playerInRig(AbstractHorse horse, @javax.annotation.Nullable Entity wagon) {
        if (horse.getControllingPassenger() instanceof Player || horse.getLeashHolder() instanceof Player) return true;
        for (Entity e : horse.getPassengers()) if (e instanceof Player) return true;
        if (wagon != null) for (Entity e : wagon.getIndirectPassengers()) if (e instanceof Player) return true;
        return false;
    }

    /** Owner UUID (vanilla or Icy's) belongs to a player the server has seen (profile cache), not merely to "some entity". */
    static boolean ownedByKnownPlayer(AbstractHorse horse) {
        UUID owner = horse.getOwnerUUID();
        if (owner == null && horse instanceof IHorseData data) owner = data.bh_getOwner();
        if (owner == null || !(horse.level() instanceof ServerLevel sl)) return false;
        if (sl.getServer().getPlayerList().getPlayer(owner) != null) return true;
        var cache = sl.getServer().getProfileCache();
        return cache != null && cache.get(owner).isPresent();
    }

    /** Non-player-owned mounts (e.g. wild horses, NPC/Recruit cavalry) are exempt from hoof wear. */
    public static boolean isPlayerOwnedMount(AbstractHorse horse) {
        LivingEntity controller = horse.getControllingPassenger();
        if (controller != null && !(controller instanceof Player)) return false;
        if (controller instanceof Player || horse.getLeashHolder() instanceof Player) return true;
        UUID owner = horse.getOwnerUUID();
        if (owner == null && horse instanceof IHorseData data) owner = data.bh_getOwner();
        if (owner == null) return false;
        if (horse.level() instanceof ServerLevel sl) {
            Entity ownerEntity = sl.getEntity(owner);
            if (ownerEntity != null && !(ownerEntity instanceof Player)) return false;
        }
        return true;
    }

    /** Slowness I below warn, II below critical. Short ambient/invisible effect, refreshed while shod; expires by itself when the shoe comes off. */
    public static void applyEffects(AbstractHorse horse) {
        double c = HoofCondition.get(horse);
        int amp = c < HoofWearConfig.CRITICAL_THRESHOLD.get() ? 1 : c < HoofWearConfig.WARN_THRESHOLD.get() ? 0 : -1;
        if (amp >= 0) {
            horse.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, amp, true, false, false));
        }
    }

    /** Removes only our own marker effect (ambient, no particles, no icon), never someone else's Slowness. */
    public static void clearOwnEffect(AbstractHorse horse) {
        MobEffectInstance inst = horse.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (inst != null && inst.isAmbient() && !inst.isVisible() && !inst.showIcon()) {
            horse.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
    }

    public static String describe(double c) {
        String band = c < HoofWearConfig.CRITICAL_THRESHOLD.get() ? "critical" : c < HoofWearConfig.WARN_THRESHOLD.get() ? "worn" : "good";
        return String.format(java.util.Locale.ROOT, "%.1f%% (%s)", c, band);
    }

    private HoofWear() {}
}
