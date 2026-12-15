package io.github.connerkward.hoofwear;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** config/tradewind_horseshoes-common.toml */
public final class HoofWearConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue STEPS_PER_POINT;
    public static final ModConfigSpec.DoubleValue HARD_GROUND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue CART_WEAR_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue BLOCKS_PER_STEP;
    public static final ModConfigSpec.BooleanValue PLAYER_WAGONS_ONLY;
    public static final ModConfigSpec.IntValue WARN_THRESHOLD;
    public static final ModConfigSpec.IntValue CRITICAL_THRESHOLD;
    public static final ModConfigSpec.ConfigValue<String> SHOE_ITEM;
    public static final ModConfigSpec.BooleanValue FARRIER_ENABLED;
    public static final ModConfigSpec.BooleanValue INSPECT_ENABLED;
    public static final ModConfigSpec.BooleanValue SHOE_TRADE_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> SHOE_TRADE_PROFESSION;
    public static final ModConfigSpec.IntValue SHOE_TRADE_LEVEL;
    public static final ModConfigSpec.IntValue SHOE_TRADE_EMERALDS;
    public static final ModConfigSpec.IntValue SHOE_TRADE_MAX_USES;
    public static final ModConfigSpec.BooleanValue PITCH_ENABLED;
    public static final ModConfigSpec.DoubleValue PITCH_SPEED;
    public static final ModConfigSpec.BooleanValue PITCH_DROP_ITEM;

    public static final ModConfigSpec.BooleanValue SERVICE_ENABLED;
    public static final ModConfigSpec.IntValue SERVICE_COST_PER_HORSE;
    public static final ModConfigSpec.IntValue SERVICE_RADIUS;
    public static final ModConfigSpec.IntValue FARRIER_SHOE_EMERALD_COST;
    public static final ModConfigSpec.BooleanValue VILLAGE_STABLE_ENABLED;
    public static final ModConfigSpec.IntValue VILLAGE_STABLE_WEIGHT;
    public static final ModConfigSpec.BooleanValue VILLAGE_STABLE_AUTODETECT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> VILLAGE_STABLE_EXCLUDE;
    public static final ModConfigSpec.BooleanValue STOPS_ENABLED;
    public static final ModConfigSpec.IntValue STOPS_MERGE_RADIUS;
    public static final ModConfigSpec.IntValue STOPS_NODE_RADIUS;
    public static final ModConfigSpec.IntValue STOPS_SCAN_PER_TICK;
    public static final ModConfigSpec.BooleanValue INN_REST_ENABLED;
    public static final ModConfigSpec.IntValue INN_REST_COST;
    public static final ModConfigSpec.BooleanValue INN_REST_SETS_SPAWN;
    public static final ModConfigSpec.BooleanValue INN_REST_SKIPS_NIGHT;
    public static final ModConfigSpec.BooleanValue VILLAGE_INN_ENABLED;
    public static final ModConfigSpec.IntValue VILLAGE_INN_WEIGHT;
    public static final ModConfigSpec.ConfigValue<String> MONEY_ITEM;
    public static final ModConfigSpec.IntValue MONEY_ITEMS_PER_UNIT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("wear");
        STEPS_PER_POINT = b.comment("Steps that cost 1 condition point on soft ground (prototype: 400).")
                .defineInRange("stepsPerPoint", 400, 1, 10_000_000);
        HARD_GROUND_MULTIPLIER = b.comment("Wear multiplier on hard ground (block tag tradewind_horseshoes:hard_ground). Prototype: 2.")
                .defineInRange("hardGroundMultiplier", 2.0, 0.0, 1000.0);
        CART_WEAR_MULTIPLIER = b.comment("Extra wear multiplier while pulling an Icy's Horse Cart or Trotting Wagons wagon. Default 1.5.")
                .defineInRange("cartWearMultiplier", 1.5, 0.0, 1000.0);
        BLOCKS_PER_STEP = b.comment("Horizontal blocks travelled that count as one step (server-side position delta; Icy's own hoof-fall event is client-only). Default 1.0.")
                .defineInRange("blocksPerStep", 1.0, 0.01, 1000.0);
        // Conner D5 (2026-12-07): NPC/caravan rigs (civ-layer convoys, villager or mod wagons) must never wear; only players pay upkeep.
        PLAYER_WAGONS_ONLY = b.comment("Only player rigs wear. A horse wears while a player rides or leads it, or while it pulls a wagon a player sits on;",
                        "a horse pulling a wagon with no player aboard does not wear, and a free horse wears only if its owner is a known player",
                        "(server profile cache, not just 'some UUID'). Entities tagged civlayer.convoy never wear. false = 1.5.1 behaviour.")
                .define("wearPlayerWagonsOnly", true);
        b.pop();
        b.push("effects");
        WARN_THRESHOLD = b.comment("Below this condition: Slowness I (prototype: 30).")
                .defineInRange("warnThreshold", 30, 0, 100);
        CRITICAL_THRESHOLD = b.comment("Below this condition: Slowness II (prototype: 10).")
                .defineInRange("criticalThreshold", 10, 0, 100);
        b.pop();
        b.push("interaction");
        SHOE_ITEM = b.comment("Item that counts as a fresh shoe for the farrier. Must match Icy's horseshoe for the wear gate to make sense.")
                .define("shoeItem", "icys-better-horses:horse_hooves_gear");
        FARRIER_ENABLED = b.comment("Right-click a horse with a shoe item: consume it, restore condition to 100.")
                .define("farrierEnabled", true);
        INSPECT_ENABLED = b.comment("Sneak + right-click a horse with an empty hand (or a brush): show hoof condition on the action bar. NOTE: this shadows vanilla's sneak+right-click inventory gesture on horses.")
                .define("inspectEnabled", true);
        b.pop();
        b.push("shoeTrade");
        SHOE_TRADE_ENABLED = b.comment("Add a trade selling the shoe item to a vanilla villager profession below.")
                .define("enabled", true);
        SHOE_TRADE_PROFESSION = b.comment("Vanilla villager profession id that also sells shoes. Vanilla offers a random subset of its level's trades, so not every villager has it.")
                .define("profession", "minecraft:leatherworker");
        SHOE_TRADE_LEVEL = b.comment("Villager level (1 novice .. 5 master) whose trade pool gets the shoe.")
                .defineInRange("level", 2, 1, 5);
        SHOE_TRADE_EMERALDS = b.defineInRange("emeraldCost", 4, 1, 64);
        SHOE_TRADE_MAX_USES = b.defineInRange("maxUses", 6, 1, 64);
        b.pop();
        b.push("pitching");
        PITCH_ENABLED = b.comment("Right-click with the shoe item in the air to throw it.")
                .define("enabled", true);
        PITCH_SPEED = b.comment("Throw velocity (snowball is 1.5).").defineInRange("speed", 1.2, 0.2, 3.0);
        PITCH_DROP_ITEM = b.comment("The shoe drops where it lands so it can be picked up again.")
                .define("dropItemOnLanding", true);
        b.pop();
        b.push("farrier");
        SERVICE_ENABLED = b.comment("Sneak + right-click a Farrier villager: restore the hooves of your horses standing near it, for payment.")
                .define("serviceEnabled", true);
        SERVICE_COST_PER_HORSE = b.comment("Money (currency units, data/tradewind/currency/currency.json) charged per horse restored (horses already at 100 are free and skipped).")
                .defineInRange("serviceCostPerHorse", 2, 0, 64);
        SERVICE_RADIUS = b.comment("Horses within this many blocks of the villager count as 'standing near'.")
                .defineInRange("serviceRadius", 10, 1, 64);
        FARRIER_SHOE_EMERALD_COST = b.comment("Emeralds the Farrier charges for one shoe item.")
                .defineInRange("shoeEmeraldCost", 4, 1, 64);
        VILLAGE_STABLE_ENABLED = b.comment("Add a Farrier Stable (one per village style: vanilla, CTOV, Towns and Towers) to the village house pools at server start. Only affects villages generated AFTER this; existing villages are not changed.")
                .define("villageStableEnabled", true);
        VILLAGE_STABLE_WEIGHT = b.comment("Pool weight of the stable. Vanilla houses are weight 1-5 (sum ~85 in plains); vanilla's own stable is 2. 0 disables.")
                .defineInRange("villageStableWeight", 1, 0, 100);
        VILLAGE_STABLE_AUTODETECT = b.comment("Also add a stable to village house pools from other mods that are not in the built-in table (any pool named village/**/house or village/**/houses).")
                .define("villageStableAutoDetect", true);
        VILLAGE_STABLE_EXCLUDE = b.comment("Template pool ids that never get a stable, e.g. [\"ctov:village/underground/house\"].")
                .defineListAllowEmpty("villageStableExcludePools", List.of(), o -> o instanceof String);
        b.pop();
        b.push("stops");
        STOPS_ENABLED = b.comment("Travel stop registry: stables (Farrier Station) and inns (Inn Counter) register themselves as stops when their chunk loads or the block is placed; other mods read them through io.github.connerkward.hoofwear.api.TravelStops. Saved per world in data/hoofwear_travel_stops.dat.")
                .define("registryEnabled", true);
        STOPS_MERGE_RADIUS = b.comment("Two stop blocks of the same type closer than this (blocks) are one stop (one building).")
                .defineInRange("mergeRadius", 12, 0, 128);
        STOPS_NODE_RADIUS = b.comment("A stop is owned by the nearest Caravan Roads graph node within this many blocks (when caravanroads is loaded).")
                .defineInRange("graphNodeRadius", 192, 0, 2048);
        STOPS_SCAN_PER_TICK = b.comment("Loaded chunks checked for stop blocks per server tick per dimension (palette check first, so cheap).")
                .defineInRange("chunkScansPerTick", 64, 1, 4096);
        b.pop();
        b.push("inn");
        INN_REST_ENABLED = b.comment("Right-click an Inn Counter, or sneak + right-click an Innkeeper, to pay for a night's rest.")
                .define("restEnabled", true);
        INN_REST_COST = b.comment("Money (currency units, data/tradewind/currency/currency.json) for one night's rest. 0 = free.")
                .defineInRange("restCost", 3, 0, 64);
        INN_REST_SETS_SPAWN = b.comment("Resting sets your respawn point at the inn.")
                .define("restSetsSpawn", true);
        INN_REST_SKIPS_NIGHT = b.comment("At night a resting player counts as asleep for the playersSleepingPercentage game rule; when enough players sleep or rest, the night is skipped as with beds.")
                .define("restSkipsNight", true);
        VILLAGE_INN_ENABLED = b.comment("Add an Inn (Innkeeper + Inn Counter + beds) to the village house pools at server start. OFF until reviewed. Only affects villages generated after this.")
                .define("villageInnEnabled", false);
        VILLAGE_INN_WEIGHT = b.comment("Pool weight of the inn (vanilla houses are 1-5). 0 disables.")
                .defineInRange("villageInnWeight", 1, 0, 100);
        b.pop();
        b.push("money");
        MONEY_ITEM = b.comment("Fallback money, used ONLY when the Tradewind Currency mod is not installed (with it, its currency.json decides).")
                .define("fallbackItem", "minecraft:emerald");
        MONEY_ITEMS_PER_UNIT = b.comment("Fallback money: items that make up 1 price unit (prices in this config are units). Default 1.")
                .defineInRange("fallbackItemsPerUnit", 1, 1, 64);
        b.pop();
        SPEC = b.build();
    }

    private HoofWearConfig() {}
}
