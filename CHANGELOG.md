# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.3] - 2026-10-16

### Added

- A sources jar, built alongside the mod jar

### Changed

- Create's coal, charcoal and sandstone milling recipes moved to the crushing wheels, with the same outputs
- Loads after Create, so Create's data never overrides these recipes
- Each build deletes the jars left over from older versions

### Fixed

- The millstone sometimes turning coal, charcoal or sandstone into dye or sand instead of Carbon Dust or Mineral Dust ([#1](https://github.com/aspctt/create-gunpowder/issues/1))
- The README link to DESCRIPTION.md

## [1.0.2] - 2026-08-27

No gameplay changes.

### Added

- NOTICE, covering the Minecraft and Create trademarks, the NeoForged MDK terms, and the licensing of NeoForge, Create and the libraries resolved alongside it
- LICENSE and NOTICE shipped inside the jar

### Changed

- Licensed All Rights Reserved instead of GPL-3.0-or-later, with an irrevocable grant covering datapacks, resource packs, scripts and configs, and modpack inclusion by reference rather than by bundling the JAR
- The mod metadata licence field reads All Rights Reserved
- Documentation split into a README for GitHub and a DESCRIPTION for the mod pages
- The mod list homepage button points at the Modrinth page
- The in-game description matches the mod page summary
- The build moved to Stonecutter, with a NeoForge 1.21.1 target, and a Fabric 1.21.1 target prepared but not declared until Create's Fabric port reaches 1.21.1
- The jar is named `CreateGunpowder-<version>+<minecraft version>-<loader>.jar`
- .gitattributes and .gitignore reworked for this project

### Fixed

- The documented production chain: flint is pressed rather than crushed, and both mixing steps take the intermediate items rather than raw flint, coal and sand

## [1.0.1] - 2026-01-06

No gameplay changes.

### Added

- Store gallery and the recipe path image

### Changed

- Licence changed from MIT to GPL-3.0-or-later
- Reworded mod description
- Gradle heap raised to 4G

## [1.0.0] - 2026-01-06

First release, for Minecraft 1.21.1 on NeoForge with Create 6.0.9.

### Added

- Flint Shard, Carbon Dust, Volatile Powder and Mineral Dust, in a Create: Gunpowder creative tab
- Pressing: Flint --> Flint Shard
- Milling: Coal or Charcoal --> 2x Carbon Dust
- Milling: Sand or Sandstone --> 2x Mineral Dust
- Mixing: Flint Shard + Carbon Dust --> Volatile Powder
- Heated mixing: Volatile Powder + Mineral Dust + 250mB Water --> 2x Gunpowder

[Unreleased]: https://github.com/aspctt/create-gunpowder/compare/1.0.3...HEAD
[1.0.3]: https://github.com/aspctt/create-gunpowder/compare/1.0.2...1.0.3
[1.0.2]: https://github.com/aspctt/create-gunpowder/compare/1.0.1...1.0.2
[1.0.1]: https://github.com/aspctt/create-gunpowder/compare/1.0.0...1.0.1
[1.0.0]: https://github.com/aspctt/create-gunpowder/releases/tag/1.0.0
