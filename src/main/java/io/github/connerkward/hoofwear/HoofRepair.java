package io.github.connerkward.hoofwear;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import javax.annotation.Nullable;

/** Shared horseshoe repair rules used by both the vanilla Anvil and the Farrier Station table. */
public final class HoofRepair {
    public static final double COPPER_REPAIR_PER_INGOT = 35.0;
    public static final double COMBINE_BONUS = 10.0;

    public record Result(ItemStack output, int materialCost, int xpCost) {}

    private HoofRepair() {}

    @Nullable
    public static Result tryRepair(ItemStack left, ItemStack right) {
        if (!HoofWear.isShoeItem(left) || right.isEmpty()) return null;

        if (right.is(Items.COPPER_INGOT)) {
            double cond = HoofCondition.getItemCondition(left);
            if (cond >= HoofCondition.FULL - 0.05) return null;
            double needed = HoofCondition.FULL - cond;
            int used = Math.min(right.getCount(), Math.max(1, (int) Math.ceil(needed / COPPER_REPAIR_PER_INGOT)));
            ItemStack out = left.copyWithCount(1);
            HoofCondition.setItemCondition(out, Math.min(HoofCondition.FULL, cond + used * COPPER_REPAIR_PER_INGOT));
            return new Result(out, used, 1);
        }

        if (HoofWear.isShoeItem(right)) {
            double condL = HoofCondition.getItemCondition(left);
            double condR = HoofCondition.getItemCondition(right);
            ItemEnchantments.Mutable merged = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(left));
            int addedLevels = 0;
            for (Object2IntMap.Entry<Holder<Enchantment>> e : EnchantmentHelper.getEnchantmentsForCrafting(right).entrySet()) {
                Holder<Enchantment> ench = e.getKey();
                boolean compatible = true;
                for (Holder<Enchantment> existing : merged.keySet()) {
                    if (!existing.equals(ench) && !Enchantment.areCompatible(ench, existing)) {
                        compatible = false;
                        break;
                    }
                }
                if (!compatible) continue;
                int cur = merged.getLevel(ench);
                int lvl = e.getIntValue();
                int next = (cur == lvl) ? Math.min(lvl + 1, ench.value().getMaxLevel()) : Math.max(cur, lvl);
                if (next > cur) {
                    merged.set(ench, next);
                    addedLevels += next;
                }
            }
            boolean needsDurability = condL < HoofCondition.FULL - 0.05 || condR < HoofCondition.FULL - 0.05;
            if (!needsDurability && addedLevels == 0) return null;
            double combined = Math.min(HoofCondition.FULL, condL + condR + COMBINE_BONUS);
            ItemStack out = left.copyWithCount(1);
            EnchantmentHelper.setEnchantments(out, merged.toImmutable());
            HoofCondition.setItemCondition(out, combined);
            return new Result(out, 1, Math.max(1, 1 + addedLevels));
        }

        return null;
    }
}
