package io.github.connerkward.hoofwear.inn;

import io.github.connerkward.hoofwear.Money;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/** Innkeeper trades (food for money, crops bought back) and sneak + right-click an Innkeeper to rest. */
public final class InnEvents {
    private InnEvents() {}

    private static VillagerTrades.ItemListing sells(Item item, int count, long price, int maxUses, int xp) {
        return (trader, random) -> new MerchantOffer(Money.cost(price), new ItemStack(item, count), maxUses, xp, 0.05f);
    }

    private static VillagerTrades.ItemListing buys(Item item, int count, int maxUses, int xp) {
        return (trader, random) -> new MerchantOffer(new ItemCost(item, count), Money.unit(1), maxUses, xp, 0.05f);
    }

    @SubscribeEvent
    public static void onTrades(VillagerTradesEvent event) {
        if (event.getType() != HoofWearInn.INNKEEPER.get()) return;
        var t = event.getTrades();
        t.get(1).add(sells(Items.BREAD, 4, 1, 16, 2));
        t.get(1).add(buys(Items.WHEAT, 20, 16, 2));
        t.get(2).add(sells(Items.MUSHROOM_STEW, 1, 1, 12, 5));
        t.get(2).add(sells(Items.COOKED_MUTTON, 3, 2, 12, 5));
        t.get(2).add(buys(Items.POTATO, 26, 16, 5));
        t.get(3).add(sells(Items.BAKED_POTATO, 6, 1, 12, 10));
        t.get(3).add(sells(Items.PUMPKIN_PIE, 2, 1, 12, 10));
        t.get(4).add(sells(Items.HONEY_BOTTLE, 2, 2, 12, 15));
        t.get(4).add(sells(Items.RABBIT_STEW, 1, 2, 12, 15));
        t.get(5).add(sells(Items.CAKE, 1, 3, 6, 30));
        t.get(5).add(sells(Items.GOLDEN_CARROT, 3, 4, 8, 30));
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getTarget() instanceof Villager v) || v.getVillagerData().getProfession() != HoofWearInn.INNKEEPER.get()) return;
        if (!event.getEntity().isShiftKeyDown()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer sp)) return;
        InnRest.rest(sp, v.blockPosition(), "Innkeeper");
    }
}
