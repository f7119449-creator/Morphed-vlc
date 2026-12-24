package app.vlc.patches.misc.settings

import app.morphe.patcher.patch.PatchException

/**
 * The preference declarations of the Morphe settings screens, and the strings,
 * arrays and preference XML files they serialize into.
 *
 * <p>This is a small VLC-flavored port of the shared settings framework the
 * official Morphe patches use for YouTube and other apps. Instead of hosting
 * the settings in a spare activity, VLC's own settings activity hosts the
 * Morphe screens: the settings patch adds a "Morphe" entry to VLC's root
 * preferences screen and hooks VLC's click handler to open these fragments.
 *
 * <p>Patches add their preferences in their execute block with
 * [addScreen]/[addPreferences], and the settings patch serializes everything
 * in its finalization block, once every patch has run.
 */
object MorphePreferenceRegistry {

    internal class Screen(
        val key: String,
        val title: String,
        val summary: String,
        val preferences: MutableList<MorphePreference> = mutableListOf(),
    )

    /**
     * The screens in the order they were added, so the root screen shows them
     * in the order the patches ran.
     */
    internal val screens = LinkedHashMap<String, Screen>()

    /**
     * Extra strings the extension code looks up by name, such as the
     * messages of the gesture overlay and the file pickers.
     */
    private val extraStrings = mutableMapOf<String, String>()

    /**
     * Adds a string the extension code shows. The name is the resource name
     * without the morphe_vlc_ prefix convention, pass it in full.
     */
    fun addString(name: String, value: String) {
        if (extraStrings.containsKey(name) && extraStrings[name] != value) {
            throw PatchException("Two different strings for $name: '${extraStrings[name]}' and '$value'")
        }
        extraStrings[name] = value
    }

    /**
     * Strings to add to the app, resource name to value. Collected lazily at
     * serialization time from every preference.
     */
    internal fun strings(): Map<String, String> {
        val strings = mutableMapOf<String, String>()

        fun put(name: String, value: String) {
            if (strings.containsKey(name) && strings[name] != value) {
                throw PatchException("Two different strings for $name: '${strings[name]}' and '$value'")
            }
            strings[name] = value
        }

        // The strings of the preferences, including the ones grouped in a
        // category of the screen.
        fun collect(preference: MorphePreference) {
            if (preference is MorphePreferenceCategory) {
                preference.preferences.forEach(::collect)
            }
            preference.collectStrings().forEach { (name, value) -> put(name, value) }
        }

        for (screen in screens.values) {
            put("morphe_vlc_screen_${screen.key}_title", screen.title)
            put("morphe_vlc_screen_${screen.key}_summary", screen.summary)
            screen.preferences.forEach(::collect)
        }
        extraStrings.forEach { (name, value) -> put(name, value) }
        return strings
    }



    /**
     * Declares a screen of the Morphe settings. The first patch that declares
     * a screen sets its title and summary.
     */
    fun addScreen(key: String, title: String, summary: String, vararg preferences: MorphePreference) {
        screens.getOrPut(key) { Screen(key, title, summary) }.preferences.addAll(preferences)
    }

    /**
     * Adds preferences to an already declared screen.
     */
    fun addPreferences(screenKey: String, vararg preferences: MorphePreference) {
        val screen = screens[screenKey]
            ?: throw PatchException("Screen $screenKey is not declared, declare it first with addScreen()")
        screen.preferences.addAll(preferences)
    }

    /**
     * Every preference of every screen, with the ones grouped in a category
     * flattened into that category's own preferences.
     */
    internal fun flattened(): List<MorphePreference> =
        screens.values.flatMap { screen -> screen.preferences.flatMap { preference ->
            if (preference is MorphePreferenceCategory) preference.preferences.toList() else listOf(preference)
        } }
}

/**
 * A single preference of a Morphe settings screen.
 */
sealed class MorphePreference {
    internal abstract val tag: String
    internal abstract val key: String?
    internal open val attributes: Map<String, String> = emptyMap()

    internal open fun collectStrings(): Map<String, String> = emptyMap()

    internal open fun serialize(parent: StringBuilder, indent: String) {
        val name = key?.let { " android:key=\"$it\"" } ?: ""
        val attrs = attributes.entries.joinToString("") { " ${it.key}=\"${it.value}\"" }
        parent.append("$indent<$tag$name$attrs />\n")
    }
}

/**
 * A preference that groups others under a title, like
 * androidx.preference.PreferenceCategory.
 */
class MorphePreferenceCategory(
    title: String,
    vararg val preferences: MorphePreference,
) : MorphePreference() {
    override val tag = "PreferenceCategory"
    override val key: String? = null
    private val titleKey = "morphe_vlc_category_${title.lowercase().replace(' ', '_')}_title"
    private val titleValue = title

    override fun collectStrings() = mapOf(titleKey to titleValue)

    override fun serialize(parent: StringBuilder, indent: String) {
        parent.append("$indent<$tag android:title=\"@string/$titleKey\">\n")
        preferences.forEach { it.serialize(parent, "$indent    ") }
        parent.append("$indent</$tag>\n")
    }
}

/**
 * A switch preference, androidx.preference.SwitchPreferenceCompat.
 */
class MorpheSwitchPreference(
    override val key: String,
    private val title: String,
    private val summary: String?,
    private val default: Boolean = false,
) : MorphePreference() {
    override val tag = "SwitchPreferenceCompat"

    override val attributes
        get() = buildMap {
            put("android:defaultValue", default.toString())
        }

    override fun collectStrings() = buildMap {
        put("${key}_title", title)
        if (summary != null) put("${key}_summary", summary)
    }
}

/**
 * A slider preference, androidx.preference.SeekBarPreference, for a number
 * from [min] to [max] with a step of 1.
 */
class MorpheSeekbarPreference(
    override val key: String,
    private val title: String,
    private val summary: String?,
    private val default: Int,
    private val min: Int,
    private val max: Int,
) : MorphePreference() {
    override val tag = "SeekBarPreference"

    override val attributes
        get() = buildMap {
            put("android:defaultValue", default.toString())
            put("app:min", min.toString())
            put("android:max", max.toString())
            put("app:showSeekBarValue", "true")
        }

    override fun collectStrings() = buildMap {
        put("${key}_title", title)
        if (summary != null) put("${key}_summary", summary)
    }
}

/**
 * A list preference, androidx.preference.ListPreference, whose entries are
 * written as string arrays next to the other values.
 */
class MorpheListPreference(
    override val key: String,
    private val title: String,
    private val summary: String?,
    private val default: String,
    private val entries: List<Pair<String, String>>, // value to label
) : MorphePreference() {
    override val tag = "ListPreference"

    override val attributes
        get() = buildMap {
            put("android:defaultValue", default)
            put("android:entries", "@array/${key}_entries")
            put("android:entryValues", "@array/${key}_entry_values")
        }

    override fun collectStrings() = buildMap {
        put("${key}_title", title)
        if (summary != null) put("${key}_summary", summary)
    }

    internal fun labels() = entries.map { it.second }
    internal fun values() = entries.map { it.first }
    internal fun entriesArrayName() = "${key}_entries"
    internal fun entryValuesArrayName() = "${key}_entry_values"
}

/**
 * A preference implemented by an extension class, such as the font and the
 * thumb file pickers.
 */
class MorpheCustomPreference(
    override val key: String,
    private val title: String,
    private val summary: String?,
    override val tag: String,
    additionalAttributes: Map<String, String> = emptyMap(),
) : MorphePreference() {

    override val attributes = additionalAttributes

    override fun collectStrings() = buildMap {
        put("${key}_title", title)
        if (summary != null) put("${key}_summary", summary)
    }
}

/**
 * An entry of the root Morphe screen that opens a sub-screen. Written to the
 * root screen only, where the key "morphe_nav_<screen>" is what the fragment
 * of the settings screens navigates by.
 */
class MorpheScreenEntry(
    screenKey: String,
    icon: String? = null,
) : MorphePreference() {
    override val tag = "Preference"
    override val key = "morphe_nav_$screenKey"
    private val entryIcon = icon

    override val attributes
        get() = buildMap {
            put("android:title", "@string/morphe_vlc_screen_${screenKey()}_title")
            put("android:summary", "@string/morphe_vlc_screen_${screenKey()}_summary")
            entryIcon?.let { put("android:icon", "@drawable/$it") }
        }

    private fun screenKey() = key.removePrefix("morphe_nav_")
}
