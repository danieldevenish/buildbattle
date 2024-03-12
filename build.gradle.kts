import net.minecrell.pluginyml.bukkit.BukkitPluginDescription

plugins {
    kotlin("jvm") version libs.versions.kotlin.get()
    alias(libs.plugins.shadow)
    alias(libs.plugins.userdev)
    alias(libs.plugins.pluginyml)
    alias(libs.plugins.runtask)
}

group = "wtf.nucker"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    paperweight.paperDevBundle(libs.versions.minecraft)

    implementation(libs.configurate.yaml)
    implementation(libs.configurate.gson)
    implementation(libs.configurate.kotlin)

    implementation(libs.fsmchamp)
    implementation(libs.inventoryframework)

    implementation(libs.lamp.common)
    implementation(libs.lamp.bukkit)
    implementation(libs.lamp.brigadier)
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    assemble {
        dependsOn(reobfJar)
    }
    compileKotlin {
        kotlinOptions.jvmTarget = "17"
        compilerOptions {
            javaParameters = true
        }
    }
    compileJava {
        options.compilerArgs.add("-parameters")
    }
    javadoc {
        options.encoding = Charsets.UTF_8.name()
    }
    processResources {
        filteringCharset = Charsets.UTF_8.name()
    }
}

bukkit {
    load = BukkitPluginDescription.PluginLoadOrder.POSTWORLD
    main = "wtf.nucker.buildbattle.BuildBattle"
    apiVersion = "1.20"

    name = "BuildBattle"
    description = "Dev Room Trial Plugin"
    authors = listOf("Nucker")
    website = "nucker.me"
    prefix = name
}