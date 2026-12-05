# <p align=center style="text-align: center;"> <img alt="Banner" src="https://cdn.jsdelivr.net/gh/aspctt/create-gunpowder@main/assets/title.png"> </p>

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

Create: Gunpowder lets you make gunpowder with Create's machines instead of a mob farm. It is meant for modpacks and worlds where creepers never spawn or never drop it, and it makes gunpowder one more processed resource in Create's progression. Creepers are welcome to keep theirs.

The chain runs through the mechanical press, the millstone and the mixer, and turns two flint, one coal, one sand and half a bucket of water into four gunpowder:

* Press Flint --> Flint Shard
* Mill Coal or Charcoal --> 2x Carbon Dust
* Mill Sand or Sandstone --> 2x Mineral Dust
* Mix Flint Shard + Carbon Dust --> Volatile Powder
* Mix Volatile Powder + Mineral Dust + Water + Heat --> 2x Gunpowder

Create's own millstone recipes for coal, charcoal and sandstone move to the crushing wheels with the same outputs. The millstone always gives the dusts, while the wheels keep making dye and sand.

<div align="center">

![Recipe Path](https://cdn.jsdelivr.net/gh/aspctt/create-gunpowder@main/assets/recipe-path-transparent.png)

</div>

Every step is a datapack recipe, so you can retune, extend or remove any of them in your pack. Version history is in [CHANGELOG.md](./CHANGELOG.md), and the text for the mod pages is in [DESCRIPTION.md](./DESCRIPTION.md).

## Installation

Place the jar in the mods folder of your Minecraft instance, alongside NeoForge and Create. **Remove any older version of Create: Gunpowder from that folder first.**

## Dependencies

* Minecraft 1.21.1
* NeoForge 21.1.217 or newer
* Create 6.0.9 or newer, below 6.1.0

## Building

The build uses [Stonecutter](https://stonecutter.kikugie.dev/), which compiles one source tree for several targets:

```
./gradlew build                          # build every declared target
./gradlew :1.21.1-neoforge:build         # build one
./gradlew :1.21.1-neoforge:runClient     # run one, sharing the root run/ directory
./gradlew :1.21.1-neoforge:runData       # regenerate the recipes, tags and item models under src/generated
```

Each build writes the mod jar and a sources jar to `versions/<target>/build/libs`, and deletes any jars an earlier version left there.

Each target is a subproject under `versions/`, named `<minecraft version>-<loader>`, declared in `settings.gradle.kts` and configured by its own `gradle.properties`. The loaders have their own build scripts, `build.neoforge.gradle.kts` and `build.fabric-remap.gradle.kts`, while `common.gradle.kts` holds what they share.

| Target | Status |
|---|---|
| 1.21.1-neoforge | declared and released |
| 1.21.1-fabric | prepared but not declared, since Create's Fabric port has no 1.21.1 build to compile against yet |

The Fabric target compiles only the `fabric` package, which holds its entry point. Everything else is written against NeoForge and Create's NeoForge build, and waits for a Create Fabric release on 1.21.1. Declaring the target is one line in `settings.gradle.kts`. Where the two loaders differ, the source can use `//? if fabric` and `//? if neoforge`.

### Releasing

`./gradlew publishMods` uploads every target to Modrinth and CurseForge with its sources jar, and attaches the main jars to one GitHub release for the version. The uploads go through [mod-publish-plugin](https://modmuss50.github.io/mod-publish-plugin/). Each platform gets the targets one at a time in the order `settings.gradle.kts` declares them, which is oldest Minecraft version first and NeoForge before Fabric on the same version. The notes come from the version's section of `CHANGELOG.md`, and each target's `release_minecraft_versions` sets the Minecraft versions the portals list its jar for. Only the NeoForge target publishes for now. The Fabric target gets its own `publishMods` block once it is declared, and is skipped until then.

Releases normally go out through the Release workflow, which you start by hand from the Actions tab with Run workflow. Push the version's tag first, since the workflow refuses to run unless the tag exists and marks the commit it is building. Ticking the dry run box shows what would be uploaded without sending anything. The tokens come from the repository's Actions secrets. `MODRINTH_TOKEN` is a Modrinth personal access token that can create, read and write versions, and `CURSEFORGE_TOKEN` is a CurseForge API token. GitHub gets the workflow's own token.

To publish from your own machine, set those two tokens as environment variables along with a `GITHUB_TOKEN` that can write the repository's contents, then run `./gradlew publishMods`. If any of the three is missing, the run is a dry run. It uploads nothing and writes what it would have sent under each project's `build/publishMods`.

## Licensing

Create: Gunpowder is **All Rights Reserved**. The full terms are in [LICENSE](./LICENSE), and this is the short version:

* You may download it and play with it.
* **Pack content is yours.** Datapacks, resource packs, KubeJS or CraftTweaker scripts and configs that add to, rebalance, override or switch off the recipes are yours to make for any purpose, commercial ones included. You can distribute and sell them on any terms you choose. The project claims no ownership over your work and requires no attribution. This grant is irrevocable, so it cannot be withdrawn from pack content already published, and it survives any future change to the licence.
* Separate mods, tools, editors and validators that work with the mod through its registry entries and recipe definitions are allowed too.
* Modpacks may include the mod **by reference**, the way a CurseForge manifest or a Modrinth index does, so the launcher fetches it from an official page. Re-hosting, bundling or altering the JAR is not permitted.
* The mod's own source code and assets stay reserved.

Version 1.0.0 shipped with its licence field set to MIT, and 1.0.1 under GPL-3.0-or-later. Those builds stay available under those terms to anyone who already has them. The terms above cover every release from 1.0.2 onward.

Trademarks, third-party licences and the origin of the textures are covered in [NOTICE](./NOTICE).

## Credits

### Core Team

* aspctt leads the project and made the code, recipes and textures.

### Built against

* [Create](https://github.com/Creators-of-Create/Create) by the Create Team, whose press, millstone, crushing wheels and mixer the recipes run on
* [NeoForge](https://github.com/neoforged/NeoForge) by NeoForged, along with the MDK this project started from
* [Just Enough Items](https://github.com/mezz/JustEnoughItems) by mezz, used in the development environment
