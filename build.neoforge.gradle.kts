import me.modmuss50.mpp.ModPublishExtension

plugins {
    id("java-library")
    id("maven-publish")
    id("net.neoforged.moddev") version "2.0.137"
    id("idea")
    // No version: the root project declares it, for the reason given in stonecutter.gradle.kts
    id("me.modmuss50.mod-publish-plugin")
}

apply(from = rootProject.file("common.gradle.kts"))

fun prop(name: String): String = property(name) as String

repositories {
    // JEI, with ModMaven as a fallback mirror.
    maven("https://maven.blamejared.com/") { name = "Jared's maven" }
    maven("https://modmaven.dev") { name = "ModMaven" }
    // Create, Ponder and Flywheel.
    maven("https://maven.createmod.net") { name = "Create" }
    // Registrate.
    maven("https://maven.ithundxr.dev/snapshots") { name = "ithundxr" }
}

neoForge {
    version = prop("neo_version")

    parchment {
        mappingsVersion = prop("parchment_mappings_version")
        minecraftVersion = prop("parchment_minecraft_version")
    }

    // Access Transformers are automatically detected at
    // src/main/resources/META-INF/accesstransformer.cfg

    runs {
        create("client") {
            client()
            logLevel = org.slf4j.event.Level.DEBUG
            // One run directory shared by every target, so worlds and options survive switching between them.
            gameDirectory = rootProject.file("run")
        }
        create("server") {
            server()
            programArgument("--nogui")
            logLevel = org.slf4j.event.Level.DEBUG
            gameDirectory = rootProject.file("run-server")
        }
        // Writes the recipes, tags and item models into the shared tree rather than this target's directory,
        // so what is generated is what every target and the repository see.
        create("data") {
            data()
            gameDirectory = rootProject.file("run-data")
            programArguments.addAll(
                "--mod", prop("mod_id"), "--all",
                "--output", rootProject.file("src/generated/resources").absolutePath,
                "--existing", rootProject.file("src/main/resources").absolutePath,
            )
        }
    }

    mods {
        create(prop("mod_id")) {
            sourceSet(sourceSets.main.get())
        }
    }
}

// Generated resources sit outside src/main, which is the only tree Stonecutter wires into a target, so they
// are added by path. They are JSON that no target varies, so nothing is lost by skipping the preprocessor.
sourceSets.main.get().resources.srcDir(rootProject.file("src/generated/resources"))

// The other loader's entry point is the one file that cannot compile here. It lives in a package of its own
// so it can simply be left out.
sourceSets.main.get().java.exclude("**/fabric/**")

dependencies {
    // JEI: compile against the API only, and load the full mod in the development run.
    compileOnly("mezz.jei:jei-${prop("minecraft_version")}-neoforge-api:${prop("jei_version")}")
    runtimeOnly("mezz.jei:jei-${prop("minecraft_version")}-neoforge:${prop("jei_version")}")

    // Create, and the libraries its recipe and registration APIs are built on.
    implementation("com.simibubi.create:create-${prop("minecraft_version")}:${prop("create_version")}:slim") {
        isTransitive = false
    }
    implementation("net.createmod.ponder:ponder-neoforge:${prop("ponder_version")}+mc${prop("minecraft_version")}")
    compileOnly("dev.engine-room.flywheel:flywheel-neoforge-api-${prop("minecraft_version")}:${prop("flywheel_version")}")
    runtimeOnly("dev.engine-room.flywheel:flywheel-neoforge-${prop("minecraft_version")}:${prop("flywheel_version")}")
    implementation("com.tterrag.registrate:Registrate:${prop("registrate_version")}")
}

// Expand the declared properties into the mod metadata template. The shared keys come from
// common.gradle.kts; the ones below exist only in neoforge.mods.toml.
@Suppress("UNCHECKED_CAST")
val commonMetadataProperties = extra["commonMetadataProperties"] as Map<String, String>

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = commonMetadataProperties + mapOf(
        "neo_version" to prop("neo_version"),
        "neo_version_range" to prop("neo_version_range"),
        "create_version_range" to prop("create_version_range"),
    )
    inputs.properties(replaceProperties)
    expand(replaceProperties)
    from(rootProject.file("src/main/templates/neoforge"))
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.main.get().resources.srcDir(generateModMetadata)
neoForge.ideSyncTask(generateModMetadata)

// Releasing: this target's uploads. The root project holds the shared settings, the changelog and the GitHub
// release these jars are attached to, all in stonecutter.gradle.kts. The block lives in this script rather
// than in common.gradle.kts because a script applied with apply(from) compiles without the plugin's classes.
publishMods {
    // Locals rather than script-level values, so the changelog lambda captures a string rather than the
    // script object, which the configuration cache cannot store.
    val modVersion = prop("mod_version")
    val releaseVersion = project.version.toString()

    // The Minecraft versions this jar is listed for on Modrinth and CurseForge. Spelled out rather than taken
    // from minecraft_version_range, which is a Maven range neither portal can read.
    val releaseMinecraftVersions = prop("release_minecraft_versions").split(",").map { it.trim() }

    // "1.21-1.21.1" for a jar covering several versions, which is how a title shows a range
    val releaseMinecraftLabel = if (releaseMinecraftVersions.size == 1) {
        releaseMinecraftVersions.single()
    } else {
        "${releaseMinecraftVersions.first()}-${releaseMinecraftVersions.last()}"
    }

    val rootPublishMods = rootProject.the<ModPublishExtension>()

    file = tasks.jar.flatMap { it.archiveFile }
    // The portals show no release title above the notes, so they get the version as a heading
    changelog = rootPublishMods.changelog.map { "## $modVersion\n\n$it" }
    type = STABLE
    // The version the jar and the mods list carry, such as 1.0.3+1.21.1-neoforge, which is how every earlier
    // Modrinth version and CurseForge file was numbered. The loader stays in it even while NeoForge is the
    // only target, since the jar name and the mod metadata carry it too.
    version = releaseVersion
    modLoaders.add("neoforge")
    dryRun = rootPublishMods.dryRun

    modrinth {
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        projectId = "qHEtfznL"
        // "Create: Gunpowder 1.0.3 for NeoForge 1.21.1", as the earlier versions are titled
        displayName = "${prop("mod_name")} $modVersion for NeoForge $releaseMinecraftLabel"
        minecraftVersions.addAll(releaseMinecraftVersions)
        additionalFile(tasks.named("sourcesJar")) {
            type = SOURCES_JAR
        }
        // Required in neoforge.mods.toml, and on every earlier Modrinth version
        requires("create")
    }

    curseforge {
        accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        projectId = "1422148"
        // Titled with the same version number as on Modrinth, such as "1.0.3+1.21.1-neoforge"
        displayName = releaseVersion
        minecraftVersions.addAll(releaseMinecraftVersions)
        // The project page lists the mod for Client & Server
        client = true
        server = true
        changelogType = "markdown"
        // Required, as neoforge.mods.toml declares it. The earlier files listed Create and Create Fabric as
        // optional, which the metadata never said.
        requires("create")
        // CurseForge files an additional file under the main one it was uploaded with
        additionalFile(tasks.named("sourcesJar")) {
            name = "$releaseVersion-sources"
        }
    }

    // Only the main jar goes on GitHub, as with the earlier releases. The root project orders these uploads
    // by target.
    val githubPlatform = github {
        accessToken = providers.environmentVariable("GITHUB_TOKEN")
    }

    // parent() attaches this jar to the root project's release. It creates the root's GitHub task on the
    // spot, and that task fixes its dry run flag as it is created, which reads all three tokens. Called while
    // configuring, it made the tokens inputs of every build's configuration cache, so it waits until this
    // target's own GitHub task is created, which only a build that publishes does.
    tasks.named("publishGithub") {
        githubPlatform.get().parent(rootProject.tasks.named("publishGithub"))
    }
}
