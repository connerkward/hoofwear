# Manual release checklist: hoofwear 1.8.2 (NeoForge 1.21.1)

Version comes from `build.gradle` (`version = '1.8.2'`). Build the PUBLIC jar with JDK 21:
`./gradlew build -Ppublish=true` -> `build/libs/tradewind_horseshoes-1.21.1-neoforge-1.8.2.jar` (overwrites the pack jar of the same name: rebuild without the flag for the pack).
Needs `libs/` (`tools/fetch_icy.sh`), `../tradewind-currency/build/libs/tradewind-currency-neoforge-1.21.1-0.1.0.jar` and `../caravan-roads/build/libs/caravanroads-api.jar` (compile-only).

## Before upload (Conner's OK per mod first)
1. Conner picks the stable option (own-design / none / private). This checklist is for "none".
2. Tradewind Currency is an optional dependency (done in 1.8.3).
3. `python3 tools/publish/export.py hoofwear-mod` and `python3 tools/publish/publish.py hoofwear-mod --dry-run` clean.
4. Public jar: `unzip -Z1 <jar> | grep -iE 'farrier_stable|madnes|caravan_hub|NOTICE|vr_struct'` prints nothing; LICENSE present.
5. Lean server + client boot (Icy's, GeckoLib, Modonomicon, tradewind-currency, hoofwear), log clean. NOT done yet.
6. Public repo `connerkward/hoofwear` exists (sanitized export, squashed).
7. Gallery shots in place (audit report, shot list).
8. Slug recheck: `GET https://api.modrinth.com/v2/project/hoofwear` must be 404; CurseForge page by browser.

## Modrinth / CurseForge
Field values in `MODRINTH.md` / `CURSEFORGE.md`. Required on both sides (adds blocks, villager professions, entity).

## After publish
Put live URLs in README and `neoforge.mods.toml` displayURL; pin in the pack if used; add hoofwear as optional dependency in wagonwear's listing.

## Risks
- Name contains "Icy" (BML-1.0 section 8 allows descriptive use that does not suggest official status; keep the "Unofficial add-on" line).
- tradewind_currency is optional (emerald fallback).
