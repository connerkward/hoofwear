# Modrinth listing: Better Horseshoes for Icy's Better Horses

Field values for the project and version forms (the upload script reads `publish.json`). Slug recheck 2026-12-15 19:23 UTC: `GET https://api.modrinth.com/v2/project/hoofwear` returned 404 (free).
Describes the PUBLIC variant (`./gradlew build -Ppublish=true`): no village stable structures. Change if Conner picks an own-design stable.

## Project
- Title: Better Horseshoes for Icy's Better Horses
- Slug: `hoofwear`
- Summary: Horseshoe wear, Farrier villager and Farrier Station, throwable horseshoes and village inns for Icy's Better Horses. Unofficial add-on.
- Project type: mod; categories: equipment, game-mechanics (confirm tag ids at creation)
- Environment: client_side required, server_side required
- License: MIT (SPDX `MIT`)
- Source and issues: https://github.com/connerkward/hoofwear (proposed, not created), https://github.com/connerkward/hoofwear/issues
- Icon: `publish/icon.png`

## Version form
- Version `1.8.2`; name `Horseshoes for Icy's Better Horses 1.8.2`; type: beta
- Loader NeoForge; game version 1.21.1
- File: `tradewind_horseshoes-1.21.1-neoforge-1.8.2.jar` (public build)
- Dependencies: Icy's Better Horses (`icys-better-horses`) required; GeckoLib and Modonomicon come in through Icy's. Optional: Tradewind Currency (used when installed, emeralds otherwise), Improved Wagons for Icy (`wagonwear`, once published).
- Changelog: 1.8.2 section of `CHANGELOG.md`

## Description (markdown body)

Horses that travel need shoes, and shoes wear out.

**Better Horseshoes for Icy's Better Horses** gives your horse a set of horseshoes that wear down with the miles. Look after them and your horse keeps its pace. Neglect them and it slows. A new village trade, the Farrier, keeps your stable on the road, and the roadside inn has a bed for the night.

<!-- gallery -->

## What it adds
- **Shoes that wear.** Riding, leading and pulling a cart wear a horse's shoes, and hard ground and heavy loads wear them faster. Worn shoes slow the horse, but wear never hurts it.
- **The Farrier.** A new villager job with its own Farrier Station. Trade for horseshoes, hay, saddles and wheels, or pay him to re-shoe every horse you brought.
- **Mend your own.** Repair worn shoes at an anvil or a Farrier Station with a little copper.
- **Roadside inns.** Build an Inn Counter and an Innkeeper moves in. Buy a meal, or pay for a night's rest that heals you and sets your respawn.
- **Throw them.** Toss a horseshoe and listen for the clink.

## Getting started
Craft a horseshoe and right-click your horse to fit it. Craft a Farrier Station and a villager will take the job. Prices, wear and inns are adjustable in the config.

## Works with
- **Better Wagons for Icy's Better Horses:** the Farrier mends wagon wheels too.
- **Tradewind Lib:** prices use the shared currency. Without it, emeralds.

## Requirements
Minecraft 1.21.1 and NeoForge, plus [Icy's Better Horses](https://modrinth.com/mod/icys-better-horses) and what it needs. Install on both the client and the server. An unofficial add-on, not affiliated with Icy's Better Horses.
