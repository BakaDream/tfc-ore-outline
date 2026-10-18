plugins {
    id("net.neoforged.moddev") version "2.0.107"
}

val minecraftVersionName = "1.21.1"
val neoForgeVersion = "21.1.234"
val tfcVersion = "4.2.6"
val patchouliVersion = "1.21.1-93-neoforge"
val modId = "tfc_ore_outline"
val modVersion = System.getenv("VERSION") ?: "0.1.0"
val modJavaVersion = "21"

base {
    archivesName.set("tfc-ore-outline")
    group = "dev.dream.tfcoreoutline"
    version = modVersion
}

sourceSets {
    main {
        resources {
            srcDir("src/main/templates")
        }
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(modJavaVersion))
}

repositories {
    mavenCentral()
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
    exclusiveContent {
        forRepository { maven("https://cursemaven.com") }
        filter { includeGroup("curse.maven") }
    }
}

neoForge {
    version = neoForgeVersion

    parchment {
        minecraftVersion.set(minecraftVersionName)
        mappingsVersion.set("2024.11.17")
    }

    runs {
        register("client") {
            client()
            gameDirectory = file("run/client")
        }
        register("server") {
            server()
            gameDirectory = file("run/server")
            programArgument("--nogui")
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }

    unitTest {
        enable()
        testedMod = mods[modId]
    }
}

dependencies {
    implementation("maven.modrinth:terrafirmacraft:${tfcVersion}")
    runtimeOnly("maven.modrinth:patchouli:${patchouliVersion}")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.3")
}

tasks.processResources {
    val replacements = mapOf(
        "modId" to modId,
        "modVersion" to modVersion,
        "minecraftVersion" to minecraftVersionName,
        "neoForgeVersion" to neoForgeVersion,
        "tfcVersion" to tfcVersion
    )
    inputs.properties(replacements)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(replacements)
    }
}

tasks.jar {
    manifest {
        attributes["Implementation-Version"] = project.version
    }
}

tasks.test {
    useJUnitPlatform()
}
