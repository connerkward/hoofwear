# Modrinth listing: Horseshoes for Icy's Better Horses

Field values for the project and version forms (the upload script reads `publish.json`). Slug recheck 2026-12-15 19:23 UTC: `GET https://api.modrinth.com/v2/project/hoofwear` returned 404 (free).
Describes the PUBLIC variant (`./gradlew build -Ppublish=true`): no village stable structures. Change if Conner picks an own-design stable.

## Project
- Title: Horseshoes for Icy's Better Horses
- Slug: `hoofwear`
- Summary: Horseshoe wear, Farrier villager and Farrier Station, throwable horseshoes and village inns for Icy's Better Horses. Unofficial add-on.
- Project type: mod; categories: equipment, game-mechanics (confirm tag ids at creation)
- Environment: client_side required, server_side required
- License: MIT (SPDX `MIT`)
- Source and issues: https://github.com/connerkward/hoofwear (proposed, not created), https://github.com/connerkward/hoofwear/issues
- Icon: `publish/icon-512.png`

## Version form
- Version `1.8.2`; name `Horseshoes for Icy's Better Horses 1.8.2`; type: beta
- Loader NeoForge; game version 1.21.1
- File: `tradewind_horseshoes-1.21.1-neoforge-1.8.2.jar` (public build)
- Dependencies: Icy's Better Horses (`icys-better-horses`) required; GeckoLib and Modonomicon come in through Icy's. Optional: Tradewind Currency (used when installed, emeralds otherwise), Improved Wagons for Icy (`wagonwear`, once published).
- Changelog: 1.8.2 section of `CHANGELOG.md`

## Description (markdown body)

**Horseshoes for Icy's Better Horses** is an unofficial add-on for **Icy's Better Horses**. Horseshoes wear down as your horse travels, a Farrier repairs them, and you can throw them.

**Requires Icy's Better Horses (2.1.0 or newer) on both client and server. Tradewind Currency is optional: prices use it when installed and emeralds otherwise.** Icy's needs GeckoLib and Modonomicon. Not affiliated with Icywhenhot; no Icy's code or assets are included.

### Horseshoe wear
- Every shod horse has a condition from 0 to 100, shown as a durability bar and tooltip on the fitted horseshoe. It wears while the horse moves on the ground with a player riding, leading, or sitting on the wagon it pulls. Hard ground (tag `tradewind_horseshoes:hard_ground`) wears faster, and pulling a cart wears more.
- Below 30: Slowness I. Below 10: Slowness II. Nothing else, and a horse is never hurt by wear.
- Right-click a horse with a fresh horseshoe to fit it. Sneak + right-click with an empty hand to read the condition.
- Repair at an Anvil or the Farrier Station: worn horseshoe + copper ingot (+35% each), or two worn horseshoes together. Frost Walker and custom names are kept.

### Farrier Station and Farrier villager
- **Farrier Station**: a repair table (no XP) and a villager job-site block. Craft it from 3 copper ingots, 2 iron ingots, an anvil and 3 planks.
- A villager that takes the job becomes a **Farrier** (five trade levels: horseshoes, hay, wheels, saddles, leads, name tags and more for emeralds). Sneak + right-click the Farrier to re-shoe all your nearby horses for a fee.
- Leatherworkers can also be set to sell a horseshoe (configurable).

### Throwable horseshoes
Right-click in the air with a horseshoe to throw it. It clinks off the ground and plinks off lightning rods, then drops where it lands. No scoring, just fun.

### Inns
**Inn Counter** (craft it) is the job block of the **Innkeeper** villager, who sells food. Right-click the counter to pay for a night's rest: full heal, respawn point, and it counts toward skipping the night. Village inn generation is off by default (`villageInnEnabled`).

### For mod authors
A server-side travel stop registry (Farrier Stations and Inn Counters register as stops), `/hoofwear stops ...` commands, a cart-pull event, and a Farrier Station service registry. See the API package `io.github.connerkward.hoofwear.api`.

### Config and commands
`config/tradewind_horseshoes-common.toml` covers wear rates, effect thresholds, the shoe trade, throwing, inns, and farrier service fees. Prices are in currency units: Tradewind Currency when installed, otherwise emeralds (`[money]` fallback item). Commands (op level 2): `/hoofwear get|set|restore|pulling|services`, `/hoofwear stops ...`.

### Notes
- Install on both client and server.
- This build adds no village stable structure; the Farrier Station is crafted and villagers take it as a job site.
- Source and issues: https://github.com/connerkward/hoofwear
