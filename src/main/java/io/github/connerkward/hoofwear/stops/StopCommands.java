package io.github.connerkward.hoofwear.stops;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.connerkward.hoofwear.api.TravelStop;
import io.github.connerkward.hoofwear.api.TravelStops;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;
import java.util.Optional;

/** {@code /hoofwear stops list|near|along|node|rescan} (op level 2). */
public final class StopCommands {
    private StopCommands() {}

    private static String line(TravelStop s, BlockPos from) {
        String d = from == null ? "" : String.format(" %.0fm", Math.sqrt(s.pos().distSqr(from)));
        return s.type() + " " + s.pos().toShortString() + d + " node=" + s.nodeId().orElse("-")
                + s.settlement().map(n -> " (" + n + ")").orElse("") + " services=" + String.join(",", s.services()) + " id=" + s.id();
    }

    private static int print(CommandContext<CommandSourceStack> ctx, String head, List<TravelStop> stops, BlockPos from) {
        ctx.getSource().sendSuccess(() -> Component.literal(head + ": " + stops.size()), false);
        int n = 0;
        for (TravelStop s : stops) {
            if (n++ >= 30) { ctx.getSource().sendSuccess(() -> Component.literal("..."), false); break; }
            ctx.getSource().sendSuccess(() -> Component.literal(" " + line(s, from)), false);
        }
        return stops.size();
    }

    private static String type(CommandContext<CommandSourceStack> ctx) {
        try {
            String t = StringArgumentType.getString(ctx, "type");
            return "any".equals(t) ? null : t;
        } catch (IllegalArgumentException e) { return null; }
    }

    private static int near(CommandContext<CommandSourceStack> ctx, double radius) {
        ServerLevel level = ctx.getSource().getLevel();
        BlockPos p = BlockPos.containing(ctx.getSource().getPosition());
        String t = type(ctx);
        Optional<TravelStop> best = TravelStops.nearest(level, p, t, radius);
        ctx.getSource().sendSuccess(() -> Component.literal("Nearest " + (t == null ? "stop" : t) + ": "
                + best.map(s -> line(s, p)).orElse("none within " + (radius <= 0 ? "any distance" : (int) radius + " blocks"))), false);
        return best.isPresent() ? 1 : 0;
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tradewind_horseshoes").requires(s -> s.hasPermission(2))
                .then(Commands.literal("stops")
                        .then(Commands.literal("list").executes(ctx -> print(ctx, "Travel stops", TravelStops.all(ctx.getSource().getServer()), null))
                                .then(Commands.argument("type", StringArgumentType.word()).executes(ctx -> print(ctx, "Travel stops",
                                        TravelStops.all(ctx.getSource().getServer()).stream().filter(s -> type(ctx) == null || s.type().equals(type(ctx))).toList(), null))))
                        .then(Commands.literal("near").executes(ctx -> near(ctx, 0))
                                .then(Commands.argument("type", StringArgumentType.word()).executes(ctx -> near(ctx, 0))
                                        .then(Commands.argument("radius", DoubleArgumentType.doubleArg(0)).executes(ctx ->
                                                near(ctx, DoubleArgumentType.getDouble(ctx, "radius"))))))
                        .then(Commands.literal("node").then(Commands.argument("nodeId", StringArgumentType.string()).executes(ctx ->
                                print(ctx, "Stops of node", TravelStops.byNode(ctx.getSource().getServer(), StringArgumentType.getString(ctx, "nodeId")), null))))
                        .then(Commands.literal("along").then(Commands.argument("from", StringArgumentType.string())
                                .then(Commands.argument("to", StringArgumentType.string())
                                        .executes(ctx -> along(ctx, 64))
                                        .then(Commands.argument("corridor", DoubleArgumentType.doubleArg(1)).executes(ctx ->
                                                along(ctx, DoubleArgumentType.getDouble(ctx, "corridor")))))))
                        .then(Commands.literal("rescan").executes(ctx -> {
                            ServerLevel level = ctx.getSource().getLevel();
                            ChunkPos c = new ChunkPos(BlockPos.containing(ctx.getSource().getPosition()));
                            int r = 8, n = 0;
                            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                                var ch = level.getChunkSource().getChunkNow(c.x + x, c.z + z);
                                if (ch != null) { StopScanner.scan(level, ch); n++; }
                            }
                            int linked = StopRegistry.relink(level);
                            int chunks = n;
                            ctx.getSource().sendSuccess(() -> Component.literal("Rescanned " + chunks + " loaded chunks; " + linked + " stop(s) newly linked to a graph node; "
                                    + TravelStops.all(ctx.getSource().getServer()).size() + " stops total"), true);
                            return chunks;
                        }))));
    }

    private static int along(CommandContext<CommandSourceStack> ctx, double corridor) {
        String from = StringArgumentType.getString(ctx, "from"), to = StringArgumentType.getString(ctx, "to");
        if (!StopRegistry.caravanLoaded()) {
            ctx.getSource().sendFailure(Component.literal("caravanroads is not loaded: no graph routes"));
            return 0;
        }
        return print(ctx, "Stops along " + from + " -> " + to + " (corridor " + (int) corridor + ")",
                TravelStops.alongRoute(ctx.getSource().getLevel(), from, to, corridor, null), null);
    }
}
