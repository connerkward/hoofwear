package io.github.connerkward.hoofwear;

import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;

/**
 * Shoe condition (0-100) stored on the horse as the {@code tradewind_horseshoes:condition} data attachment and mirrored onto the fitted
 * horseshoe ItemStack as the {@code tradewind_horseshoes:condition} data component, so durability bars and tooltips follow the item.
 */
public final class HoofCondition {
    public static final double FULL = 100.0;

    public static double get(AbstractHorse horse) {
        return horse.hasData(HoofWearData.HORSE_CONDITION) ? clamp(horse.getData(HoofWearData.HORSE_CONDITION)) : FULL;
    }

    public static void set(AbstractHorse horse, double value) {
        double c = clamp(value);
        setHorseOnly(horse, c);
        HoofWear.syncShoeItem(horse, c, true);
    }

    /** Writes only the horse attachment (used when syncing from item or ticking wear with throttled item sync). */
    public static void setHorseOnly(AbstractHorse horse, double value) {
        horse.setData(HoofWearData.HORSE_CONDITION, clamp(value));
    }

    public static boolean has(AbstractHorse horse) {
        return horse.hasData(HoofWearData.HORSE_CONDITION);
    }

    public static boolean hasItemCondition(ItemStack stack) {
        return stack.has(HoofWearData.SHOE_CONDITION);
    }

    public static double getItemCondition(ItemStack stack) {
        Double c = stack.get(HoofWearData.SHOE_CONDITION);
        return c == null ? FULL : clamp(c);
    }

    /** Writes condition to the stack's component, or removes it at full condition so fresh/restored shoes stay stackable. */
    public static boolean setItemCondition(ItemStack stack, double value) {
        if (stack.isEmpty()) return false;
        double c = clamp(value);
        if (c >= FULL - 0.05) {
            if (!hasItemCondition(stack)) return false;
            stack.remove(HoofWearData.SHOE_CONDITION);
            return true;
        }
        Double cur = stack.get(HoofWearData.SHOE_CONDITION);
        if (cur != null && Math.abs(cur - c) < 1e-6) return false;
        stack.set(HoofWearData.SHOE_CONDITION, c);
        return true;
    }

    public static double clamp(double v) {
        return v < 0 ? 0 : Math.min(v, FULL);
    }

    private HoofCondition() {}
}
