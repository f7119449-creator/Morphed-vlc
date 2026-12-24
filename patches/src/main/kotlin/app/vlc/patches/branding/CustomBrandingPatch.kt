package app.vlc.patches.branding

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * Changes the VLC app name, following the pattern of Morphe's own
 * "Custom branding" patches for YouTube, YouTube Music and Reddit
 * (app.morphe.patches.shared.layout.branding.BaseCustomBrandingPatch).
 *
 * Patch options are editable in Morphe Manager before patching; leave both
 * options empty to keep the original names.
 *
 * Targets, verified in the upstream source (application/resources/src/main/res/
 * values/strings.xml and application/vlc-android/AndroidManifest.xml):
 *
 * - app_name      "VLC"              (translatable=false, launcher label of
 *                 MainActivity, searchable settings label, toolbar title,
 *                 recommendations service)
 * - app_name_full "VLC for Android"  (About screen heading)
 *
 * The manifest references @string/app_name, so the launcher label, the system
 * app list and the About screen all follow the resources automatically - no
 * manifest edits are needed for a plain rename.
 */
@Suppress("unused")
val customBrandingPatch = patch(
    name = "Custom branding (app name)",
    description = "Changes the VLC app name shown in the launcher, the system app list "
        + "and on the About screen. Set at least one option.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    val appName by stringOption(
        key = "appName",
        title = "App name",
        description = "Replaces the short app name (currently 'VLC') used by the "
            + "launcher and the system app list. Leave empty to keep it.",
    )

    val appNameFull by stringOption(
        key = "appNameFull",
        title = "Full app name",
        description = "Replaces the long name on the About screen (currently "
            + "'VLC for Android'). Leave empty to keep it.",
    )

    execute {
        val newName = appName?.trim()?.takeIf { it.isNotEmpty() }
        val newNameFull = appNameFull?.trim()?.takeIf { it.isNotEmpty() }

        if (newName == null && newNameFull == null) {
            throw PatchException(
                "Set the 'App name' or 'Full app name' option, or disable this patch.",
            )
        }

        newName?.let { setAppNameResource("app_name", it, removeLocalized = false) }
        newNameFull?.let { setAppNameResource("app_name_full", it, removeLocalized = true) }
    }
}

/**
 * Sets a string resource in the default res/values/strings.xml, using the same
 * approach as Morphe's shared branding patch: every strings.xml of every values
 * folder (the default and all localized ones) is visited, the default value is
 * replaced, and localized overrides are removed when asked.
 *
 * For app_name_full, VLC ships translations in many localized strings.xml files
 * ("VLC për Android", "VLC priekš Android", ...). A launcher resolves the app
 * name using the device locale, so a leftover localized value would win over
 * the patched default in every language that has a translation - hence the
 * overrides are removed instead of overwritten.
 *
 * The text is written into the compiled resource table directly (resourceXml
 * edits binary XML and resources.arsc without a full decompile). Values are
 * stored verbatim, so names with apostrophes or quotes work without manual
 * escaping.
 */
private fun setAppNameResource(resourceName: String, newName: String, removeLocalized: Boolean) {
    listDecodableFiles("res/values*/strings.xml").forEach { path ->
        resourceXml(path).use { strings ->
            if (removeLocalized && path != "res/values/strings.xml") {
                strings.resourceOrNull(resourceName)?.remove()
                return@use
            }

            val element = strings.resourceOrNull(resourceName)
                ?: strings.root.appendChild("string") { setAttribute("name", resourceName) }
            element.text = newName
        }
    }
}
