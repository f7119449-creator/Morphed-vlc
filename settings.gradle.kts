rootProject.name = "morphe-vlc-patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("software.morphe.patches") version "2.3.1"
    // Resolves the Java toolchain the extension module compiles with,
    // downloading a matching JDK when none is installed exactly.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
