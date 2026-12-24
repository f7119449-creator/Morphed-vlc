package app.vlc.patches.player.icons

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.vlc.patches.misc.settings.MorpheListPreference
import app.vlc.patches.misc.settings.MorphePreferenceCategory
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addScreen
import app.vlc.patches.misc.settings.morpheSettingsPatch
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC
import app.vlc.patches.shared.invokeRegisters
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "Lapp/vlc/extension/playericons/PlayerIcons;"

/**
 * The VLC icons of the player the patch bundles style variants of, by the
 * base name of the drawable of VLC.
 */
private val styledIcons = listOf(
    "ic_play_player",
    "ic_pause_player",
    "ic_player_previous",
    "ic_player_next",
    "ic_player_rewind_10",
    "ic_player_forward_10",
    "ic_player_ratio",
    "ic_player_more",
    "ic_player_audiotrack",
)

/**
 * The icon families of the style picker, by the suffix of the bundled
 * drawables: thin (Phosphor thin), bold (Phosphor bold), phosphor (Phosphor
 * regular), phosphor_light (Phosphor light), fluent (Microsoft Fluent UI
 * regular) and ionicons (Ionic outline).
 */
private val styles = listOf(
    "thin" to "Thin (Phosphor)",
    "bold" to "Bold (Phosphor)",
    "fluent" to "Fluent",
    "phosphor" to "Phosphor",
    "phosphor_light" to "Phosphor Light",
    "ionicons" to "Ionicons",
)

/**
 * Adds a "Player icon style" setting to the Morphe settings, following the
 * Player icon style patch of the official Morphe YouTube patches.
 *
 * <p>The style families are open-source icons bundled as white vector
 * drawables of the same 32dp size as VLC's own player icons (see
 * patches/src/main/resources/vlc/playericons): Phosphor thin / light /
 * regular / bold, Microsoft Fluent UI System Icons regular, and Ionic
 * outline.
 *
 * <p>VLC sets the icons of its player buttons from the HUD layouts and from
 * code, so the patch hooks all three:
 *
 * <ul>
 * <li>the head of the end of {@code VideoPlayerOverlayDelegate.initOverlay()},
 *     which runs after the HUD layouts are inflated, applies the style to
 *     every button of the two HUD layouts;</li>
 * <li>{@code setImageResource} calls of the overlay delegate (the play/pause
 *     button) are routed through the extension, which swaps in the style
 *     variant and passes everything else through unchanged;</li>
 * <li>{@code ContextCompat.getDrawable} and {@code AppCompatResources.getDrawable}
 *     calls of the video player classes (the orientation button and the cast
 *     button, which VLC loads from code) are routed the same way.</li>
 * </ul>
 *
 * <p>Icons the selected family does not cover (lock, screenshot, subtitles,
 * speed, sleep timer, play queue, screen share) keep VLC's own icon, the
 * same way the YouTube patch treats styles that do not cover every icon.
 * The choice is a runtime setting, so no re-patching is needed to try them.
 */
@Suppress("unused")
val playerIconStylePatch = patch(
    name = "Player icon style",
    description = "Adds a setting to change the style of the player button " +
            "icons (play, pause, previous, next, rewind, forward, ratio, menu, " +
            "audio track) to an open-source icon family: Phosphor thin, light, " +
            "regular and bold, Microsoft Fluent, or Ionic outline.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    dependsOn(morpheSettingsPatch)

    execute {
        addScreen(
            "player",
            title = "Player",
            summary = "The interface of the video player.",
            preferences = arrayOf(
            MorphePreferenceCategory(
                "Icons",
                MorpheListPreference(
                    key = "morphe_vlc_player_icon_style",
                    title = "Player icon style",
                    summary = "The icon family of the player buttons.",
                    default = "default",
                    entries = listOf("default" to "Default (VLC)") + styles,
                ),
            ),
        ))

        // Copy the style variants of every covered icon into the app. New
        // files under res/ are added to the resource table by the patcher.
        // The vectors are embedded in this patch's code (BundledPlayerIcons),
        // since the class loader of patch classes does not always see the
        // bundle's resource entries.
        val drawables = resourceFile("res/drawable", false).apply { mkdirs() }
        val iconNames = buildList {
            for (icon in styledIcons) {
                for ((style, _) in styles) {
                    add("morphe_vlc_${icon}_$style.xml")
                }
            }
            // The icon of the Morphe entry in VLC's settings is in the
            // settings patch's screen, but bundled here as well for other uses.
            add("morphe_vlc_ic_settings.xml")
        }
        for (name in iconNames) {
            val xml = bundledPlayerIcons[name]
                ?: throw PatchException("Bundled icon not found: $name")
            drawables.resolve(name).writeText(xml)
        }

        // Verify the targets first: the rewrites below change the very
        // instructions the pause/play fingerprint matches.
        OverlayDelegateUpdatePausePlayFingerprint.method

        // Apply the style after the HUD layouts are inflated.
        val initOverlay = OverlayDelegateInitOverlayFingerprint.method
        val returnIndexes = initOverlay.implementation!!.instructions
            .withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        if (returnIndexes.isEmpty()) {
            throw PatchException("initOverlay has no return to inject at")
        }
        for (index in returnIndexes.reversed()) {
            initOverlay.addInstructions(
                index,
                "invoke-static { p0 }, $EXTENSION_CLASS->applyToHud(Ljava/lang/Object;)V",
            )
        }

        // The play/pause icon VLC sets from code.
        OverlayDelegateSetImageResourceFingerprint.matchAllMethodIndicesForEach { index ->
            replaceInstruction(
                index,
                "invoke-static { ${invokeRegisters(index)} }, $EXTENSION_CLASS->" +
                        "setImageResource(Landroid/widget/ImageView;I)V",
            )
        }

        // The orientation and cast icons VLC loads from code.
        VideoClassesContextCompatGetDrawableFingerprint.matchAllMethodIndicesForEach { index ->
            replaceInstruction(
                index,
                "invoke-static { ${invokeRegisters(index)} }, $EXTENSION_CLASS->" +
                        "getDrawable(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;",
            )
        }
        VideoClassesAppCompatGetDrawableFingerprint.matchAllMethodIndicesForEach { index ->
            replaceInstruction(
                index,
                "invoke-static { ${invokeRegisters(index)} }, $EXTENSION_CLASS->" +
                        "getDrawable(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;",
            )
        }

    }
}
