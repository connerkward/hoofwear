package io.github.connerkward.hoofwear;

import io.github.connerkward.currency.Currency;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;

/** Tradewind Currency delegate. Only ever classloaded by {@link Money} when tradewind_currency is present. */
final class MoneyCurrency {
    private MoneyCurrency() {}

    static ItemCost cost(long n) { return Currency.cost(n); }
    static ItemStack unit(long n) { return Currency.unit(n); }
    static long count(Player p) { return Currency.count(p); }
    static boolean take(Player p, long n) { return Currency.take(p, n); }
    static String format(long n) { return Currency.format(n); }
}
