plugins {
    java
}

group = "dev.dackoro"
version = "1.2.1"

// JDK 27 compiles: the 0.9 server jar is made of Java 27 class files, which javac 25 can't read. The output stays
// Java 25 bytecode (release 25), so the jar still runs on 0.8 servers (Java 25) and 0.9 servers (Java 27).
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(27))
}
tasks.withType<JavaCompile>().configureEach { options.release.set(25) }

repositories {
    mavenCentral()
    maven {
        name = "hytale"
        url = uri("https://maven.hytale.com/release")
    }
}

// Compile against a local HytaleServer.jar (e.g. the pre-release patchline) with
// -PhytaleServerJar=<path>; otherwise use the release artifact from Maven.
val hytaleServerJar = providers.gradleProperty("hytaleServerJar").orNull

dependencies {
    if (hytaleServerJar != null) {
        compileOnly(files(hytaleServerJar))
    } else {
        compileOnly("com.hypixel.hytale:Server:+")
    }
}

// One jar for 0.7, 0.8 and 0.9. The few calls whose API differs between 0.7 and 0.8 (NPC data moved from NPCEntity
// to NPCComponent in 0.8, Model's long constructor, entity visibility) live in two small source sets, each compiled
// against its own server, and the mod picks one at startup (Compat, Visibility). Since the release patchline moved to
// 0.8 and the pre-release to 0.9 (2026-12), the local installs no longer match those versions, so the defaults are
// the Maven artifacts 0.7.7 and 0.8.3; override with -Phytale07Jar=... / -Phytale08Jar=... . 0.9-only APIs are
// reached by reflection from main (SkinParts) and checked by checkCompile09 against the local pre-release install.
val appData = System.getenv("APPDATA") ?: ""
fun serverClasspath(property: String, maven: String): FileCollection =
    providers.gradleProperty(property).orNull?.let { files(it) }
        ?: files(configurations.detachedConfiguration(dependencies.create(maven)))
val jar07 = serverClasspath("hytale07Jar", "com.hypixel.hytale:Server:0.7.7")
val jar08 = serverClasspath("hytale08Jar", "com.hypixel.hytale:Server:0.8.3")
val jar09 = files(providers.gradleProperty("hytale09Jar").orNull
    ?: "$appData/Hytale/install/pre-release/package/game/latest/Server/HytaleServer.jar")

val mainSet = sourceSets["main"]
val compat07 = sourceSets.create("compat07") { compileClasspath += mainSet.output }
val compat08 = sourceSets.create("compat08") { compileClasspath += mainSet.output }
dependencies {
    "compat07CompileOnly"(jar07)
    "compat08CompileOnly"(jar08)
}

// The main code must compile against every server version: anything that exists in only one of them belongs in
// the compat source sets (or behind reflection). These compiles only check that (their classes are thrown away).
// The 0.9 check also compiles the 0.8 compat set, which is what runs there.
fun checkCompile(name: String, cp: FileCollection, vararg extra: SourceSet) = tasks.register<JavaCompile>(name) {
    description = "Compiles the main sources against another server version to catch APIs missing there."
    source = mainSet.java + extra.fold(files().asFileTree) { t, set -> t + set.java }
    classpath = cp
    destinationDirectory.set(layout.buildDirectory.dir("tmp/$name"))
    javaCompiler.set(javaToolchains.compilerFor { languageVersion.set(JavaLanguageVersion.of(27)) })
    onlyIf { cp.files.all { it.exists() } }
}
val checkCompile07 = checkCompile("checkCompile07", jar07)
val checkCompile08 = checkCompile("checkCompile08", jar08)
val checkCompile09 = checkCompile("checkCompile09", jar09, compat08)
tasks.check { dependsOn(checkCompile07, checkCompile08, checkCompile09) }

// -PcodeOnly: jar without Common/ and Server/ (deploy.ps1 -Dev). The assets then come from the
// "Mob Battle Assets DEV" folder pack, which links to this repo and hot-reloads in game.
val codeOnly = providers.gradleProperty("codeOnly").isPresent

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    archiveBaseName.set("MobBattle")
    inputs.property("codeOnly", codeOnly)
    from(compat07.output)
    from(compat08.output)
    from(".") {
        include("manifest.json")
        include("README.md")
        include("LICENSE")
        include("icon-256.png")
        if (!codeOnly) {
            include("Common/**")
            include("Server/**")
        }
    }
}
