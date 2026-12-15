package io.github.connerkward.hoofwear;

import io.github.connerkward.hoofwear.Money;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/** Option A: sell the shoe item through a configurable villager profession. Pure trade data, no registry entries, server-side only. */
public final class HoofWearTrades {
    private HoofWearTrades() {}

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (!HoofWearConfig.SHOE_TRADE_ENABLED.get()) return;
        VillagerProfession type = event.getType();
        ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(type);
        if (!id.toString().equals(HoofWearConfig.SHOE_TRADE_PROFESSION.get())) return;
        event.getTrades().get(HoofWearConfig.SHOE_TRADE_LEVEL.get().intValue()).add(shoeListing(HoofWearConfig.SHOE_TRADE_EMERALDS.get(), HoofWearConfig.SHOE_TRADE_MAX_USES.get(), 5));
    }

    /** Emeralds for one shoe item; returns null (no offer) if the shoe item is not registered, e.g. Icy's missing. */
    public static VillagerTrades.ItemListing shoeListing(int emeralds, int maxUses, int xp) {
        return (trader, random) -> {
            ResourceLocation id = ResourceLocation.tryParse(HoofWearConfig.SHOE_ITEM.get());
            var item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
            if (item == Items.AIR) return null;
            return new MerchantOffer(Money.cost(emeralds), new ItemStack(item), maxUses, xp, 0.05f);
        };
    }
}
