package app.vlc.patches.ui

import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * Opt-in stub for modern video player UI work. It demonstrates the discovery
 * workflow you need before touching the player, and prints the player layout
 * files found in the APK being patched.
 *
 * Recommended workflow to turn this stub into a real patch:
 *
 * 1. Enable this patch and run Morphe Desktop on your VLC APK. Note the
 *    printed layout paths (res/layout/player.xml, res/layout/player_control.xml,
 *    res/layout/player_overlay_*.xml, ... - names vary per VLC version).
 * 2. Pick the view you want to restyle or hide, find its android:id either in
 *    the upstream layout source
 *    (https://github.com/videolan/vlc-android/tree/master/application/vlc-android/res/layout)
 *    or by dumping the layout with `document(path)`.
 * 3. Edit it with the same resourceXml pattern used by HideDonationCardPatch,
 *    e.g. (compiled ids decode as `@id/...`, and OrNull skips missing views):
 *
 *        resourceXmlOrNull("res/layout/player_control.xml")?.use { layout ->
 *            layout.elementByAttributeOrNull("android:id", "@id/playlist_toggle")
 *                ?.setAttribute("android:visibility", "gone")
 *        }
 *
 * 4. For genuinely new UI (custom controls, M3E motion, new screens), write the
 *    code in the extensions module of the patches template, build it into an
 *    .mpe DEX, and merge it with extendWith("extensions/extension.mpe"), then
 *    hook it into the player activity with a fingerprint + addInstructions, as
 *    shown in the template's ExamplePatch. Complex behavior belongs in the
 *    extension, not in smali strings.
 *
 * Keep this patch disabled in releases until it does something you have tested.
 */
@Suppress("unused")
val videoPlayerUiStubPatch = patch(
    name = "Video player UI toolkit (stub)",
    description = "Experimental stub that lists the player layout resources as a starting point for modern player UI patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    execute {
        val playerLayouts = listDecodableFiles("res/layout/player*")
        playerLayouts.forEach { path -> println("[VideoPlayerUiStub] found player layout: $path") }

        // Example edit site. Deliberately left as a no-op; see the docs above.
        playerLayouts.firstOrNull()?.let { path ->
            resourceXmlOrNull(path)?.use { layout ->
                // TODO: layout.elementByAttributeOrNull("android:id", "@id/some_view")
                //           .setAttribute("android:visibility", "gone")
            }
        }
    }
}
