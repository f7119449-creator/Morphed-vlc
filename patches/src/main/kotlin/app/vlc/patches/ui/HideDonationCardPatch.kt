package app.vlc.patches.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * Hides the "Become a supporter" donation card by editing the compiled layout
 * XML directly, without decompiling resources.
 *
 * The card is defined in both res/layout/about.xml and
 * res/layout/more_fragment.xml (upstream source:
 * application/vlc-android/res/layout/). In VLC 3.6.x releases the card is
 * shown when Google Play Billing is available; newer builds already ship it as
 * `gone`, in which case this patch is a harmless no-op there.
 *
 * resourceXml edits the binary XML and the resource table directly, which is
 * much faster than decoding the whole APK. elementByAttributeOrNull matches the
 * android:id attribute as it decodes (`@id/donationsButton` - compiled ids do
 * not keep the `@+id/` source spelling), and a null element or a null document
 * (layout renamed/removed in a future VLC) is skipped instead of failing the
 * patch.
 */
@Suppress("unused")
val hideDonationCardPatch = patch(
    name = "Hide donation card",
    description = "Hides the 'Become a supporter' donation card from the About and More screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VLC)

    execute {
        listOf(
            "res/layout/about.xml",
            "res/layout/more_fragment.xml",
        ).forEach { path ->
            resourceXmlOrNull(path)?.use { layout ->
                layout.elementByAttributeOrNull("android:id", "@id/donationsButton")
                    ?.setAttribute("android:visibility", "gone")
            }
        }
    }
}
