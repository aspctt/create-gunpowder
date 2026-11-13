# <p align=center style="text-align: center;"> Create: Gunpowder </p>

<p align="center" style="text-align: center;">
	<img alt="Available for" src="https://img.shields.io/badge/Available_for-1.21.1-blue">
	<img alt="Requires" src="https://img.shields.io/badge/Requires-Create_6.0.x-blueviolet">
	<img alt="License" src="https://img.shields.io/badge/License-All_Rights_Reserved-red">
</p>

<p align="center" style="text-align: center;">
	<img alt="Available for NeoForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg">
	<img alt="Won't support Forge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/unsupported/forge_vector.svg">
</p>

<p align="center" style="text-align: center;">
	<a alt="Buy Me a Coffee" href="https://buymeacoffee.com/aspctt"><img alt="Buy Me a Coffee" height="40" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/buymeacoffee-singular_vector.svg"></a>
</p>

<p align="center" style="text-align: center;">
	<a alt="Available on GitHub" href="https://github.com/aspctt/create-gunpowder"><img alt="Available on GitHub" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/github_vector.svg"></a>
	<a alt="Available on Modrinth" href="https://modrinth.com/mod/create-gunpowder"><img alt="Available on Modrinth" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/modrinth_vector.svg"></a>
	<a alt="Available on CurseForge" href="https://www.curseforge.com/minecraft/mc-mods/create-gunpowder-aspctt"><img alt="Available on CurseForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact-minimal/available/curseforge_vector.svg"></a>
</p>

## Description

Create: Gunpowder adds production chains to produce gunpowder, mainly for modpacks or worlds where creepers don’t exist or drop it. Instead of mob farms, gunpowder becomes a processed resource that fits naturally into Create’s progression.

The chain runs through the mechanical press, the millstone, and the mixer, and ends in a heated mix:

* Press Flint --> Flint Shard
* Mill Coal or Charcoal --> 2x Carbon Dust
* Mill Sand or Sandstone --> 2x Mineral Dust
* Mix Flint Shard + Carbon Dust --> Volatile Powder
* Mix Volatile Powder + Mineral Dust + Water + Heat --> 2x Gunpowder

Create's own millstone recipes for coal, charcoal and sandstone move to the crushing wheels with the same outputs, so the millstone always gives the dusts while the wheels keep making dye and sand.

<div align="center">

![Recipe Path](https://cdn.modrinth.com/data/cached_images/d6c9891031b95f3a67822b1bd91b00e74c499e22.png)

</div>

Every step is a generated datapack recipe, so a pack can retune, extend, or remove any of them. Version history is in [CHANGELOG.md](./CHANGELOG.md), and the text used on the mod pages is in [DESCRIPTION.md](./DESCRIPTION.md).

## Installation

Place the jar in the mods folder of your Minecraft instance, alongside NeoForge and Create.

**REMOVE ANY OLD VERSIONS BEFORE INSTALLING**.

## Dependencies

* Minecraft 1.21.1
* NeoForge 21.1.217 or newer
* Create 6.0.9 or newer, below 6.1.0

## Building

The build is organised with [Stonecutter](https://stonecutter.kikugie.dev/), which compiles one source tree for several targets. Each target is a subproject under `versions/`, named `<minecraft version>-<loader>`, declared in `settings.gradle.kts` and configured by its own `gradle.properties`. Each loader has its own build script, `build.neoforge.gradle.kts` and `build.fabric-remap.gradle.kts`, and `common.gradle.kts` holds what they share.

```
./gradlew build                          # build every declared target
./gradlew :1.21.1-neoforge:build         # build one
./gradlew :1.21.1-neoforge:runClient     # run one, sharing the root run/ directory
./gradlew :1.21.1-neoforge:runData       # regenerate the recipes, tags, and item models under src/generated
```

Each build writes the mod jar and a sources jar to `versions/<target>/build/libs`, and deletes any jars an earlier version left there.

| Target | Status |
|---|---|
| 1.21.1-neoforge | declared and released |
| 1.21.1-fabric | prepared, not declared: Create's Fabric port has no 1.21.1 build to compile against yet |

The Fabric target compiles only the `fabric` package, which holds its entry point. Everything else is written against NeoForge and Create's NeoForge build, and waits for a Create Fabric release on 1.21.1. Declaring the target is one line in `settings.gradle.kts`, and `//? if fabric` and `//? if neoforge` are available to the source for the places the two loaders differ.

### Releasing

`./gradlew publishMods` uploads every target with its sources jar to Modrinth and CurseForge, and creates one GitHub release for the version with the main jars attached, using [mod-publish-plugin](https://modmuss50.github.io/mod-publish-plugin/). Each platform gets the targets one at a time, in the order `settings.gradle.kts` declares them: oldest Minecraft version first, and NeoForge before Fabric on the same version. The notes come from the version's section of `CHANGELOG.md`, and the portals list each jar for the Minecraft versions in `release_minecraft_versions`. Only the NeoForge target publishes for now. The Fabric target gets its own `publishMods` block when it is declared, and is passed over until then.

Releases normally go out through the Release workflow in the Actions tab, started by hand with Run workflow. Push the version's tag first: the workflow refuses to run unless the tag exists and marks the commit it is building. Ticking "dry run" shows what would be uploaded without sending anything. It reads `MODRINTH_TOKEN`, a Modrinth personal access token that can create, read and write versions, and `CURSEFORGE_TOKEN`, a CurseForge API token, from the repository's Actions secrets, and uses the workflow's own token for GitHub.

To publish from a local machine instead, set those two tokens and a `GITHUB_TOKEN` that can write the repository's contents as environment variables, then run `./gradlew publishMods`. With any of the three missing the run is a dry run, which uploads nothing and writes what it would have sent under each project's `build/publishMods`.

## Licensing

Create: Gunpowder is **All Rights Reserved**. The full terms are in [LICENSE](./LICENSE). The short version:

* You may download it and play with it.
* **Pack content is yours.** Datapacks, resource packs, KubeJS or CraftTweaker scripts, and configs that add to, rebalance, override, or switch off the recipes are yours to create for any purpose including commercial ones, and to distribute and sell on any terms you choose. The project claims no ownership over your work, requires no attribution, and this grant is irrevocable: it cannot be withdrawn from pack content already published, and it survives any future change to the licence.
* Separate mods, tools, editors, and validators that interoperate through the registry entries and recipe definitions are equally permitted.
* Modpacks may include the mod **by reference**, the way a CurseForge manifest or a Modrinth index does, so the launcher fetches it from an official page. Re-hosting, bundling, or altering the JAR is not permitted.
* The mod's own source code and assets stay reserved.

Version 1.0.0 shipped with its licence field set to MIT, and 1.0.1 under GPL-3.0-or-later. Those builds stay available under those terms to anyone who already has them. The terms above cover every release from 1.0.2 onward.

Please note the copyrights and trademarks in [NOTICE](./NOTICE).

## Credits

### Core Team

* aspctt - code, recipes, textures, project lead

### Built against

* The Create Team - [Create](https://github.com/Creators-of-Create/Create), whose press, millstone, crushing wheels, and mixer this mod’s recipes run on
* NeoForged - [NeoForge](https://github.com/neoforged/NeoForge), and the MDK this project started from
* mezz - [Just Enough Items](https://github.com/mezz/JustEnoughItems), used in the development environment
