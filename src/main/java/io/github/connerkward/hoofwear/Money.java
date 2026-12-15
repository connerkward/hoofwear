package io.github.connerkward.hoofwear;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.neoforged.fml.ModList;

/**
 * Money seam for hoofwear. With tradewind_currency installed everything delegates to its Currency; otherwise a
 * configurable fallback item is used ([money] in tradewind_horseshoes-common.toml, default minecraft:emerald, 1 unit = 1 item).
 */
public final class Money {
    private Money() {}

    private static Boolean present;

    public static boolean currencyMod() {
        if (present == null) {
            ModList ml = ModList.get();
            if (ml == null) return false;
            present = ml.isLoaded("tradewind_currency");
        }
        return present;
    }

    private static Item item() {
        ResourceLocation id = ResourceLocation.tryParse(HoofWearConfig.MONEY_ITEM.get());
        Item it = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        if (it == Items.AIR) {
            ResourceLocation def = ResourceLocation.parse("minecraft:emerald");
            it = BuiltInRegistries.ITEM.get(def);
        }
        return it;
    }

    private static int per() { return HoofWearConfig.MONEY_ITEMS_PER_UNIT.get(); }

    /** Trade input worth n units. */
    public static ItemCost cost(long n) {
        if (currencyMod()) return MoneyCurrency.cost(n);
        return new ItemCost(item(), (int) Math.min(99, MoneyMath.itemsFor(n, per())));
    }

    /** Trade output worth n units. */
    public static ItemStack unit(long n) {
        if (currencyMod()) return MoneyCurrency.unit(n);
        return new ItemStack(item(), (int) Math.min(99, MoneyMath.itemsFor(n, per())));
    }

    /** Units the player is carrying (main inventory + offhand). */
    public static long count(Player p) {
        if (currencyMod()) return MoneyCurrency.count(p);
        Item it = item();
        long items = 0;
        Inventory inv = p.getInventory();
        for (ItemStack s : inv.items) if (s.is(it)) items += s.getCount();
        for (ItemStack s : inv.offhand) if (s.is(it)) items += s.getCount();
        return MoneyMath.unitsOf(items, per());
    }

    /** Remove n units from the player; false (nothing removed) if they cannot cover it. */
    public static boolean take(Player p, long n) {
        if (currencyMod()) return MoneyCurrency.take(p, n);
        if (count(p) < n) return false;
        Item it = item();
        long left = MoneyMath.itemsFor(n, per());
        Inventory inv = p.getInventory();
        for (var list : java.util.List.of(inv.items, inv.offhand)) {
            for (ItemStack s : list) {
                if (left <= 0) break;
                if (!s.is(it)) continue;
                int t = (int) Math.min(left, s.getCount());
                s.shrink(t);
                left -= t;
            }
        }
        return true;
    }

    public static String format(long n) {
        if (currencyMod()) return MoneyCurrency.format(n);
        return MoneyMath.format(n, item().getDescription().getString());
    }
}
