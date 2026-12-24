package app.vlc.patches.nags

import app.morphe.patcher.Fingerprint

/**
 * Matches [WhatsNewManager.launchIfNeeded], the entry point that decides whether
 * the "What's New" bottom sheet should be shown after an app update.
 *
 * VLC is not obfuscated, so class and method names in the APK are the same as in
 * the upstream source:
 * https://github.com/videolan/vlc-android/blob/master/application/vlc-android/src/org/videolan/vlc/util/WhatsNewManager.kt
 *
 * WhatsNewManager is a Kotlin `object` whose members are NOT @JvmStatic, so
 * `launchIfNeeded` compiles to a regular instance method invoked through
 * `WhatsNewManager.INSTANCE` (verified on the 3.x.x maintenance branch and
 * master, no @JvmStatic annotation on the member). Hence isStatic = false.
 * If a future VLC release renames or changes the method, this fingerprint fails
 * loudly (good) instead of patching the wrong method (bad).
 */
object WhatsNewManagerFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/util/WhatsNewManager;",
    name = "launchIfNeeded",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroidx/appcompat/app/AppCompatActivity;"),
)

/**
 * Matches [AutoUpdate.checkUpdate], the suspend function that performs the
 * nightly-update HTTP check. When an update is found, MainActivity shows
 * [org.videolan.vlc.gui.dialogs.UpdateDialog]. Returning null at the start of
 * checkUpdate prevents the network request and therefore the update prompt.
 *
 * AutoUpdate is a Kotlin `object` whose members are NOT @JvmStatic, so the
 * suspend function compiles to an instance method (receiver + trailing
 * Continuation parameter, return type java.lang.Object). Verified on the 3.x.x
 * maintenance branch and master.
 *
 * https://github.com/videolan/vlc-android/blob/master/application/vlc-android/src/org/videolan/vlc/util/AutoUpdate.kt
 */
object AutoUpdateCheckFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/util/AutoUpdate;",
    name = "checkUpdate",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Landroid/app/Application;",
        "Z", // skipChecks
        "Lkotlin/jvm/functions/Function2;", // listener: (String, Date) -> Unit
        "Lkotlin/coroutines/Continuation;",
    ),
)
