extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.vlc.extension"

    // The extension is merged into the app as-is; shrinking it adds nothing
    // for a few classes and breaks this build on some Gradle setups.
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    // The plugin defaults to compileSdk 37; a plain android-37 platform is
    // not published (Android 37 ships as android-37.0), so pin the SDK this
    // build compiles against.
    compileSdk = 36
}

// The extension runs inside VLC, which ships every androidx and kotlin class
// it needs, so nothing here is bundled into the merged APK. Pin versions
// VLC 3.6.x itself builds with, so no API newer than the host is used.
dependencies {
    compileOnly("androidx.annotation:annotation:1.7.1")
    compileOnly("androidx.appcompat:appcompat:1.6.1")
    compileOnly("androidx.core:core:1.12.0")
    compileOnly("androidx.fragment:fragment:1.6.2")
    compileOnly("androidx.activity:activity:1.8.2")
    compileOnly("androidx.preference:preference:1.2.1")
}

// The plugin shades the runtime classpath of the module into the merged
// extension DEX. The extension is pure Java and the app already ships the
// Kotlin standard library (androidx.preferences pulls it in transitively),
// so keep it out of the bundle.
configurations.all {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk7")
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib-jdk8")
}
