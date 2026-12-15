package io.github.connerkward.hoofwear.farrier;

import io.github.connerkward.hoofwear.Money;
import icy.betterhorses.net.IHorseData;
import io.github.connerkward.hoofwear.HoofWearConfig;
import io.github.connerkward.hoofwear.HoofWearTrades;
import io.github.connerkward.hoofwear.api.HoofWearApi;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.trading.ItemCost;
import java.util.Optional;

import java.util.Comparator;
import java.util.List;

public final class FarrierEvents {
    private FarrierEvents() {}

    @SubscribeEvent
    public static void onTrades(VillagerTradesEvent event) {
        if (event.getType() != HoofWearFarrier.FARRIER.get()) return;
        var trades = event.getTrades();
        // Level 1 (Novice): exactly two listings so both always appear.
        trades.get(1).add(HoofWearTrades.shoeListing(HoofWearConfig.FARRIER_SHOE_EMERALD_COST.get(), 8, 4));
        trades.get(1).add(buying(Items.COPPER_INGOT, 20, 16, 2));
        // Level 2 (Apprentice): leather buyback, hay blocks, cart wheels.
        trades.get(2).add(buying(Items.LEATHER, 6, 16, 5));
        trades.get(2).add(selling(Items.HAY_BLOCK, 3, 1, 12, 5));
        trades.get(2).add(sellingModItem("icys-better-horses", "wheel", 2, 2, 8, 6));
        // Level 3 (Journeyman): canister (gold+copper), horse cart, leads.
        trades.get(3).add(sellingModItem("icys-better-horses", "canister", 1, 6, 8, 10));
        trades.get(3).add(sellingModItem("icys-better-horses", "horse_cart_gear", 1, 7, 4, 12));
        trades.get(3).add(selling(Items.LEAD, 2, 3, 12, 8));
        // Level 4 (Expert): glidewing harness, horse medkit (regeneration + gold gated), saddle.
        trades.get(4).add(sellingModItem("icys-better-horses", "horse_stabilizer_gear", 1, 18, 4, 15));
        trades.get(4).add(sellingModItem("icys-better-horses", "horse_medkit_gear", 1, 18, 4, 15));
        trades.get(4).add(selling(Items.SADDLE, 1, 8, 6, 12));
        // Level 5 (Master): upgraded saddle (emeralds + saddle) & name tag (for horse bonding).
        trades.get(5).add(upgradeListing("icys-better-horses", "upgraded_saddle", Items.SADDLE, 24, 3, 30));
        trades.get(5).add(selling(Items.NAME_TAG, 1, 16, 4, 30));
    }

    private static VillagerTrades.ItemListing buying(Item item, int count, int maxUses, int xp) {
        return (trader, random) -> new MerchantOffer(new ItemCost(item, count), Money.unit(1), maxUses, xp, 0.05f);
    }

    private static VillagerTrades.ItemListing selling(Item item, int count, int emeralds, int maxUses, int xp) {
        return (trader, random) -> new MerchantOffer(Money.cost(emeralds), new ItemStack(item, count), maxUses, xp, 0.05f);
    }

    private static VillagerTrades.ItemListing sellingModItem(String ns, String path, int count, int emeralds, int maxUses, int xp) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ns, path);
        return (trader, random) -> {
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item == Items.AIR) return null;
            return new MerchantOffer(Money.cost(emeralds), new ItemStack(item, count), maxUses, xp, 0.05f);
        };
    }

    private static VillagerTrades.ItemListing upgradeListing(String ns, String path, Item baseItem, int emeralds, int maxUses, int xp) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ns, path);
        return (trader, random) -> {
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item == Items.AIR) return null;
            return new MerchantOffer(Money.cost(emeralds), Optional.of(new ItemCost(baseItem)), new ItemStack(item), maxUses, xp, 0.05f);
        };
    }

    /** Sneak + right-click a Farrier villager: restore your nearby horses, paid per horse. Plain right-click opens the trade screen. */
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide || !HoofWearConfig.SERVICE_ENABLED.get()) return;
        if (!(event.getTarget() instanceof Villager villager) || villager.getVillagerData().getProfession() != HoofWearFarrier.FARRIER.get()) return;
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;

        int radius = HoofWearConfig.SERVICE_RADIUS.get();
        List<AbstractHorse> mine = villager.level().getEntitiesOfClass(AbstractHorse.class, villager.getBoundingBox().inflate(radius),
                h -> belongsTo(h, player) && HoofWearApi.getCondition(h) < 99.95);
        if (mine.isEmpty()) {
            say(player, "Farrier: none of your horses nearby need shoeing.");
            return;
        }
        mine.sort(Comparator.comparingDouble(HoofWearApi::getCondition));
        int unit = HoofWearConfig.SERVICE_COST_PER_HORSE.get();
        boolean free = player.getAbilities().instabuild || unit == 0;
        long funds = free ? Long.MAX_VALUE : Money.count(player);
        int done = 0;
        for (AbstractHorse h : mine) {
            if (!free && funds < unit) break;
            if (HoofWearApi.restore(h, player)) {
                done++;
                if (!free) funds -= unit;
            }
        }
        if (!free && done > 0) Money.take(player, (long) done * unit);
        if (done == 0) say(player, "Farrier: that costs " + Money.format(unit) + " per horse.");
        else say(player, "Farrier: re-shod " + done + " horse(s)" + (free ? "." : " for " + Money.format((long) done * unit) + ".")
                + (done < mine.size() ? " Not enough payment for the rest." : ""));
    }

    private static boolean belongsTo(AbstractHorse h, Player p) {
        if (p.getVehicle() == h || h.getLeashHolder() == p || p.getUUID().equals(h.getOwnerUUID())) return true;
        return h instanceof IHorseData d && p.getUUID().equals(d.bh_getOwner());
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }
}
