package io.github.connerkward.hoofwear.inn;

import io.github.connerkward.hoofwear.Money;
import io.github.connerkward.hoofwear.HoofWearConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.GameRules;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A paid night at an inn: heals, resets the phantom timer (time since rest), sets the respawn point where the player
 * stands, and at night counts the player as asleep for playersSleepingPercentage. One paid rest per player per day.
 */
public final class InnRest {
    private static final Map<UUID, Long> RESTED_DAY = new ConcurrentHashMap<>();

    private InnRest() {}

    private static long day(ServerLevel level) { return level.getDayTime() / 24000L; }

    public static boolean restedTonight(ServerPlayer p) {
        Long d = RESTED_DAY.get(p.getUUID());
        return d != null && d == day(p.serverLevel());
    }

    public static void rest(ServerPlayer player, BlockPos at, String who) {
        if (!HoofWearConfig.INN_REST_ENABLED.get()) return;
        ServerLevel level = player.serverLevel();
        if (restedTonight(player)) {
            say(player, who + ": you already have a room for tonight.");
            return;
        }
        int cost = HoofWearConfig.INN_REST_COST.get();
        boolean free = cost == 0 || player.getAbilities().instabuild;
        if (!free && Money.count(player) < cost) {
            say(player, who + ": a night's rest costs " + Money.format(cost) + ".");
            return;
        }
        if (!free) Money.take(player, cost);
        RESTED_DAY.put(player.getUUID(), day(level));
        player.setHealth(player.getMaxHealth());
        player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        if (HoofWearConfig.INN_REST_SETS_SPAWN.get())
            player.setRespawnPosition(level.dimension(), player.blockPosition(), player.getYRot(), true, false);
        level.playSound(null, at, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.8f, 1.0f);
        String paid = free ? "" : " (" + Money.format(cost) + ")";
        boolean skipped = level.isNight() && HoofWearConfig.INN_REST_SKIPS_NIGHT.get() && trySkipNight(level);
        say(player, who + ": you rest well" + paid + "."
                + (HoofWearConfig.INN_REST_SETS_SPAWN.get() ? " You will wake here." : "")
                + (skipped ? " Morning comes." : level.isNight() && HoofWearConfig.INN_REST_SKIPS_NIGHT.get() ? " Others are still up." : ""));
    }

    /** Skips the night if sleepers + inn resters reach the game rule. */
    static boolean trySkipNight(ServerLevel level) {
        int active = 0, resting = 0;
        long d = day(level);
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            active++;
            Long r = RESTED_DAY.get(p.getUUID());
            if (p.isSleeping() || (r != null && r == d)) resting++;
        }
        int percent = level.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
        if (!InnRules.nightSkips(active, resting, percent)) return false;
        if (level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) level.setDayTime(InnRules.nextMorning(level.getDayTime()));
        if (level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE) && level.isRaining()) level.setWeatherParameters(0, 0, false, false);
        for (ServerPlayer p : level.players()) if (p.isSleeping()) p.stopSleepInBed(false, false);
        return true;
    }

    private static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }
}
