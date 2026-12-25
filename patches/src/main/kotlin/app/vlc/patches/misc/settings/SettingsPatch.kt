package app.vlc.patches.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * Adds in-app settings for the Morphe patches to VLC, the way the Morphe
 * patches for YouTube have their own settings in the app.
 *
 * <p>VLC's settings are androidx preference screens hosted by
 * org.videolan.vlc.gui.preferences.PreferencesActivity, and every screen is
 * a fragment that the root screen opens. This patch follows that exact
 * pattern, instead of hijacking a spare activity the way the YouTube patches
 * have to:
 *
 * <ul>
 * <li>a "Morphe" category with a "Morphe settings" entry is appended to
 *     VLC's root preferences screen (res/xml/preferences.xml);</li>
 * <li>the click handler of VLC's root settings fragment
 *     (PreferencesFragment.onPreferenceTreeClick) first asks the extension
 *     whether the click was on the Morphe entry, which opens the Morphe root
 *     fragment inside VLC's own settings activity, styled by VLC's
 *     theme;</li>
 * <li>every patch adds its preferences to the registry, and the finalization
 *     block serializes them into preference screens (res/xml/
 *     morphe_vlc_prefs_*.xml), their strings (res/values/strings.xml) and
 *     their arrays (res/values/arrays.xml).</li>
 * </ul>
 *
 * <p>The extension side of the settings lives in
 * app.vlc.extension.settings (MorpheSettingsFragment, MorpheScreenFragment
 * and the MorpheSettings preference store).
 */
@Suppress("unused")
val morpheSettingsPatch = patch(
    name = "Morphe in-app settings",
    description = "Adds the Morphe settings screens to VLC's own settings, so " +
            "every included patch can be configured in the app instead of only " +
            "at patch time.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    extendWith("extensions/extension.mpe")

    execute {
        // Hook the click handler of VLC's root settings fragment.
        PreferencesFragmentOnPreferenceTreeClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, Lapp/vlc/extension/settings/MorpheSettingsFragment;->openFromVlcSettings(Landroidx/preference/Preference;)Z
                move-result t0
                if-eqz t0, :morphe_settings_not_ours
                const/4 t1, 0x1
                return t1
                :morphe_settings_not_ours
                nop
            """,
        )

        // Add the "Morphe" category with the settings entry to VLC's root
        // preferences screen.
        resourceXml("res/xml/preferences.xml").use { preferences ->
            val screen = preferences.elements("PreferenceScreen").firstOrNull()
                ?: throw PatchException("VLC's root preferences screen was not found.")

            val category = screen.appendChild("PreferenceCategory") {
                setAttribute("android:key", "morphe_category")
                setAttribute("android:title", "@string/morphe_vlc_settings_title")
            }
            category.appendChild("Preference") {
                setAttribute("android:key", "morphe_settings")
                setAttribute("android:title", "@string/morphe_vlc_settings_title")
                setAttribute("android:summary", "@string/morphe_vlc_settings_summary")
                setAttribute("android:icon", "@drawable/morphe_vlc_ic_settings")
            }
        }
    }

    finalize {
        if (MorphePreferenceRegistry.screens.isEmpty()) {
            // Still patch the entry in, so the user sees where the settings
            // would be. Should not happen, the setting screens declare their
            // own preferences before this finalization runs.
        }

        // The strings of the screens and of every preference.
        val strings = MorphePreferenceRegistry.strings() + mapOf(
            "morphe_vlc_settings_title" to "Morphe",
            "morphe_vlc_settings_summary" to "Settings of the Morphe patches",
        )

        resourceXml("res/values/strings.xml").use { values ->
            strings.forEach { (name, value) ->
                values.root.appendChild("string") {
                    setAttribute("name", name)
                    text = value
                }
            }
        }

        // The list entries of the list preferences.
        val listPreferences = MorphePreferenceRegistry.flattened()
            .filterIsInstance<MorpheListPreference>()

        if (listPreferences.isNotEmpty()) {
            val arrays = resourceXml("res/values/arrays.xml", copy = false)
            arrays.use { values ->
                for (list in listPreferences) {
                    values.root.appendChild("string-array") {
                        setAttribute("name", list.entriesArrayName())
                        list.labels().forEach { label ->
                            appendChild("item") { text = label }
                        }
                    }
                    values.root.appendChild("string-array") {
                        setAttribute("name", list.entryValuesArrayName())
                        list.values().forEach { value ->
                            appendChild("item") { text = value }
                        }
                    }
                }
            }
        }

        // The root screen with one entry per declared screen.
        resourceFile("res/xml/morphe_vlc_prefs_root.xml", false).apply {
            parentFile.mkdirs()
            writeText(
                buildString {
                    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
                    append("<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n")
                    append("    android:title=\"@string/morphe_vlc_settings_title\">\n")
                    for (screen in MorphePreferenceRegistry.screens.values) {
                        MorpheScreenEntry(screen.key).serialize(this, "    ")
                    }
                    append("</PreferenceScreen>\n")
                },
            )
        }

        // One screen per declared set of preferences.
        for (screen in MorphePreferenceRegistry.screens.values) {
            resourceFile("res/xml/morphe_vlc_prefs_${screen.key}.xml", false).apply {
                parentFile.mkdirs()
                writeText(
                    buildString {
                        append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
                        append("<PreferenceScreen xmlns:android=\"http://schemas.android.com/apk/res/android\"\n")
                        append("    xmlns:app=\"http://schemas.android.com/apk/res-auto\"\n")
                        append("    android:key=\"morphe_vlc_screen_${screen.key}\"\n")
                        append("    android:title=\"@string/morphe_vlc_screen_${screen.key}_title\">\n")
                        for (preference in screen.preferences) {
                            preference.serialize(this, "    ")
                        }
                        append("</PreferenceScreen>\n")
                    },
                )
            }
        }
    }
}
