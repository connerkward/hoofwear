package io.github.connerkward.hoofwear;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import io.github.connerkward.hoofwear.api.HoofWearApi;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Game-bus handlers. Every handler returns immediately on the logical client. */
public final class HoofWearEvents {
    private HoofWearEvents() {}

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractHorse horse) || horse.level().isClientSide) return;
        if (!HoofWear.isShod(horse) || !HoofWear.wears(horse)) { HoofWear.forget(horse); return; } // unshod or non-player rigs do not wear
        HoofWear.syncBeforeWear(horse);
        HoofWear.tickWear(horse);
        if (horse.tickCount % 10 == 0) HoofWear.applyEffects(horse);
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide || !(event.getTarget() instanceof AbstractHorse horse)) return;
        Player player = event.getEntity();
        ItemStack main = player.getMainHandItem();
        boolean sneaking = player.isShiftKeyDown();
        boolean farrier = HoofWearConfig.FARRIER_ENABLED.get() && !sneaking && HoofWear.isShoeItem(main);
        boolean inspect = HoofWearConfig.INSPECT_ENABLED.get() && sneaking && (main.isEmpty() || main.is(Items.BRUSH));
        if (!farrier && !inspect) return;

        // Swallow the click for BOTH hands (the client falls through to the off-hand pass when the main hand does not consume),
        // otherwise Icy's/vanilla would also mount the horse or open its inventory.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        double c = HoofCondition.get(horse);
        if (farrier) {
            if (HoofCondition.getItemCondition(main) < HoofCondition.FULL - 0.05) {
                say(player, "That horseshoe is already worn.");
                return;
            }
            if (c >= HoofCondition.FULL - 0.05) {
                say(player, "Hooves are already in perfect condition.");
                return;
            }
            if (!player.getAbilities().instabuild) main.shrink(1);
            HoofWearApi.restore(horse, player);
            say(player, "Farrier: hooves re-shod. Condition 100%.");
        } else {
            say(player, HoofWear.isShod(horse)
                    ? "Hooves: " + HoofWear.describe(c)
                    : "Hooves: no horseshoes fitted (stored condition " + HoofWear.describe(c) + ")");
        }
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        HoofRepair.Result res = HoofRepair.tryRepair(left, event.getRight());
        if (res == null) return;
        ItemStack out = res.output();
        String name = event.getName();
        int renameCost = 0;
        if (name != null && !name.isBlank()) {
            if (!name.equals(left.getHoverName().getString())) {
                out.set(DataComponents.CUSTOM_NAME, Component.literal(name));
                renameCost = 1;
            }
        } else if (left.has(DataComponents.CUSTOM_NAME)) {
            out.remove(DataComponents.CUSTOM_NAME);
            renameCost = 1;
        }
        event.setOutput(out);
        event.setCost(res.xpCost() + renameCost);
        event.setMaterialCost(res.materialCost());
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        // Selectors may match several horses, so datapack functions can e.g. restore every horse near a marker.
        event.getDispatcher().register(Commands.literal("tradewind_horseshoes").requires(s -> s.hasPermission(2))
                .then(Commands.literal("get").then(Commands.argument("horses", EntityArgument.entities()).executes(ctx -> {
                    int n = 0;
                    for (Entity e : EntityArgument.getEntities(ctx, "horses")) {
                        if (!(e instanceof AbstractHorse h)) continue;
                        double c = HoofCondition.get(h);
                        ctx.getSource().sendSuccess(() -> Component.literal(h.getName().getString() + " hooves: " + HoofWear.describe(c) + (HoofWear.isShod(h) ? ", shod" : ", NOT shod")), false);
                        n++;
                    }
                    return n;
                })))
                .then(Commands.literal("set").then(Commands.argument("horses", EntityArgument.entities())
                        .then(Commands.argument("condition", DoubleArgumentType.doubleArg(0, 100)).executes(ctx -> {
                            double v = DoubleArgumentType.getDouble(ctx, "condition");
                            int n = 0;
                            for (Entity e : EntityArgument.getEntities(ctx, "horses")) {
                                if (e instanceof AbstractHorse h) { HoofCondition.set(h, v); n++; }
                            }
                            int count = n;
                            ctx.getSource().sendSuccess(() -> Component.literal("Hooves set to " + HoofWear.describe(v) + " on " + count + " horse(s)"), true);
                            return n;
                        }))))
                .then(Commands.literal("pulling").then(Commands.argument("horses", EntityArgument.entities()).executes(ctx -> {
                    int n = 0;
                    for (Entity e : EntityArgument.getEntities(ctx, "horses")) {
                        if (!(e instanceof AbstractHorse h)) continue;
                        Entity wagon = HoofWearApi.getPulledWagon(h);
                        ctx.getSource().sendSuccess(() -> Component.literal(h.getName().getString() + (wagon == null ? " is not pulling" : " is pulling " + wagon.getType().builtInRegistryHolder().key().location() + " " + wagon.getUUID())), false);
                        if (wagon != null) n++;
                    }
                    return n;
                })))
                .then(Commands.literal("services").executes(ctx -> {
                    var services = HoofWearApi.farrierServices();
                    ctx.getSource().sendSuccess(() -> Component.literal("Farrier Station services: " + (services.isEmpty() ? "(none registered)" : services.stream().map(s -> s.id().toString()).collect(java.util.stream.Collectors.joining(", ")))), false);
                    return services.size();
                }))
                .then(Commands.literal("restore").then(Commands.argument("horses", EntityArgument.entities()).executes(ctx -> {
                    int n = 0;
                    for (Entity e : EntityArgument.getEntities(ctx, "horses")) {
                        if (e instanceof AbstractHorse h && HoofWearApi.restore(h, ctx.getSource().getPlayer())) n++;
                    }
                    int count = n;
                    ctx.getSource().sendSuccess(() -> Component.literal("Restored hooves on " + count + " horse(s)"), true);
                    return n;
                }))));
    }
}
