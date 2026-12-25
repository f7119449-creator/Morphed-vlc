package app.vlc.patches.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.util.addPatchInterface
import app.vlc.patches.misc.settings.MorphePreferenceCategory
import app.vlc.patches.misc.settings.MorpheSeekbarPreference
import app.vlc.patches.misc.settings.MorpheSwitchPreference
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addScreen
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addString
import app.vlc.patches.misc.settings.morpheSettingsPatch
import app.vlc.patches.player.gestures.VideoTouchDelegateOnTouchEventFingerprint
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

private const val EXTENSION_CLASS = "Lapp/vlc/extension/gestures/AdvancedGesturesPatch;"

private const val PLAYER_ACTIVITY = "Lorg/videolan/vlc/gui/video/VideoPlayerActivity;"
private const val TOUCH_DELEGATE = "Lorg/videolan/vlc/gui/video/VideoTouchDelegate;"
private const val PLAYER_HOOK = "Lapp/vlc/extension/gestures/PlayerHook;"
private const val TOUCH_DELEGATE_HOOK = "Lapp/vlc/extension/gestures/TouchDelegateHook;"

/**
 * The gesture patch of the Morphe VLC patches, the VLC adaptation of the
 * Morphe YouTube gesture family ("Double tap to seek", swipe controls, the
 * tap zones of "Tap to seek", "Slide to seek", the press-and-hold gestures).
 *
 * <p>VLC already ships part of the gestures themselves (volume, brightness,
 * swipe-to-seek, pinch-to-zoom, double-tap seek); what is missing compared to
 * YouTube is discoverability, defaults and configuration. This patch covers
 * both halves:
 *
 * <ul>
 * <li><b>Defaults (patch-time options)</b>: turns the shipped-but-hidden
 *     features on and pre-sets their strengths by editing the default values
 *     of res/xml/preferences_video_controls.xml - `enable_fastplay` (press
 *     and hold anywhere to temporarily speed up playback, VLC's own version
 *     of YouTube's press-to-2x, with `fastplay_speed` from 11% to 80%),
 *     `enable_seek_buttons` (the rewind / forward buttons of the bottom HUD)
 *     and `enable_brightness_gesture` (off in stock VLC), and optionally
 *     `video_double_tap_jump_delay` (a NumberPickerPreference that declares
 *     its key in the `app` namespace, which is what the lookup matches).
 *     `android:defaultValue` applies only when the preference has never been
 *     written, so users keep their own choices.</li>
 * <li><b>Advanced engine (extension, in-app settings)</b>: injects the
 *     gesture engine of the extension into the head of
 *     {@code VideoTouchDelegate.onTouchEvent}, the funnel every touch on the
 *     video surface goes through. The engine implements tap-to-seek zones,
 *     hold-to-seek, hold-for-speed, an adjustable slide-to-seek and advanced
 *     volume/brightness swipe controls with sensitivity, press-to-engage and
 *     haptics, each of them a toggle in the Morphe settings screen; anything
 *     it does not handle falls through to VLC's own gesture code unchanged.
 *     The engine controls the player through the {@code PlayerHook} interface
 *     this patch adds to VideoPlayerActivity with addPatchInterface, and
 *     turns the gestures it takes over off in VLC's own flag bit set through
 *     the {@code TouchDelegateHook} interface it adds to VideoTouchDelegate,
 *     so VLC and the engine never both act on the same touch.</li>
 * </ul>
 *
 * <p>All keys verified in res/xml/preferences_video_controls.xml on the 3.x.x
 * maintenance branch (what 3.6.x releases ship) and master:
 * https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/xml/preferences_video_controls.xml
 */
@Suppress("unused")
val gestureEnhancementsPatch = patch(
    name = "Player gestures",
    description = "The Morphe gesture family for VLC: enables the hidden fast-play " +
            "(press and hold to speed up), the rewind/forward seek buttons and the " +
            "brightness gesture by default, and adds tap zones to seek, hold-to-seek, " +
            "hold-for-speed, an adjustable slide-to-seek and volume/brightness swipes " +
            "with sensitivity and haptics - all configurable in the Morphe settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    dependsOn(morpheSettingsPatch)

    val enableFastplay by booleanOption(
        key = "enableFastplay",
        default = true,
        title = "Fast play by default",
        description = "Press and hold to temporarily speed up playback (VLC's answer to "
            + "YouTube's press-to-speed-up). Applies on fresh installs / cleared data.",
    )

    val fastplaySpeed by intOption(
        key = "fastplaySpeed",
        default = 20,
        title = "Fast play speed (%)",
        description = "How much faster playback gets while fast play is held, 11 to 80 "
            + "(VLC's SeekBarPreference range). Keep 20 for VLC's default.",
    )

    val seekButtons by booleanOption(
        key = "seekButtons",
        default = true,
        title = "Show rewind / forward buttons",
        description = "Shows the seek buttons in the bottom player HUD, using the jump "
            + "delay configured in VLC settings.",
    )

    val brightnessGesture by booleanOption(
        key = "brightnessGesture",
        default = true,
        title = "Brightness gesture by default",
        description = "Turns on the left-edge brightness swipe gesture on fresh installs "
            + "(VLC ships it disabled).",
    )

    val doubleTapSeekSeconds by intOption(
        key = "doubleTapSeekSeconds",
        default = 10,
        title = "Double-tap seek (seconds)",
        description = "Default jump distance for double-tap-to-seek, 5 to 60 seconds. "
            + "Keep 10 to leave VLC's default untouched.",
    )

    execute {
        // The patch-time defaults of VLC's own gesture settings.
        val seconds = doubleTapSeekSeconds
        if (seconds != null && (seconds < 5 || seconds > 60)) {
            throw PatchException("Double-tap seek must be between 5 and 60 seconds (got $seconds).")
        }
        val speed = fastplaySpeed
        if (speed != null && (speed < 11 || speed > 80)) {
            throw PatchException("Fast play speed must be between 11 and 80 percent (got $speed).")
        }

        resourceXmlOrNull("res/xml/preferences_video_controls.xml")?.use { prefs ->
            if (enableFastplay == true) {
                prefs.elementByAttributeOrNull("android:key", "enable_fastplay")
                    ?.setAttribute("android:defaultValue", "true")
            }
            if (speed != null && speed != 20) {
                prefs.elementByAttributeOrNull("android:key", "fastplay_speed")
                    ?.setAttribute("android:defaultValue", speed.toString())
            }
            if (seekButtons == true) {
                prefs.elementByAttributeOrNull("android:key", "enable_seek_buttons")
                    ?.setAttribute("android:defaultValue", "true")
            }
            if (brightnessGesture == true) {
                prefs.elementByAttributeOrNull("android:key", "enable_brightness_gesture")
                    ?.setAttribute("android:defaultValue", "true")
            }
            if (seconds != null && seconds != 10) {
                // NumberPickerPreference declares its key in the app namespace (app:key),
                // but the default value itself stays android:defaultValue.
                prefs.elementByAttributeOrNull("app:key", "video_double_tap_jump_delay")
                    ?.setAttribute("android:defaultValue", seconds.toString())
            }
        } ?: throw PatchException("res/xml/preferences_video_controls.xml not found in this APK.")

        // The Morphe settings screen of the advanced gesture engine.
        addScreen(
            "gestures",
            title = "Gestures",
            summary = "Tap zones, hold, slide and swipe gestures of the player.",
            preferences = arrayOf(
            MorphePreferenceCategory(
                "Tap to seek",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_tap_seek",
                    title = "Tap to seek",
                    summary = "A single tap in the left or the right edge zone seeks, a tap in the center shows the controls.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_tap_seek_step",
                    title = "Tap seek step",
                    summary = null,
                    default = 10, min = 5, max = 60,
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_tap_seek_zone",
                    title = "Edge zone width",
                    summary = "How far from the edge of the screen a tap still seeks.",
                    default = 25, min = 10, max = 45,
                ),
            ),
            MorphePreferenceCategory(
                "Hold gestures",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_hold_seek",
                    title = "Hold to seek",
                    summary = "Press and hold the left or the right edge zone to seek continuously.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_hold_seek_step",
                    title = "Hold seek step",
                    summary = null,
                    default = 10, min = 1, max = 60,
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_hold_seek_interval",
                    title = "Hold seek interval",
                    summary = "Milliseconds between two hold seek jumps.",
                    default = 500, min = 200, max = 1000,
                ),
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_hold_speed",
                    title = "Hold for speed",
                    summary = "Press and hold the center zone to speed playback up.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_hold_speed_rate",
                    title = "Hold speed",
                    summary = "The playback speed while held, 15 means 1.5x.",
                    default = 20, min = 15, max = 30,
                ),
            ),
            MorphePreferenceCategory(
                "Slide to seek",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_slide_seek",
                    title = "Slide to seek",
                    summary = "A horizontal drag scrubs the position, with a limit you set. Replaces VLC's swipe-to-seek while on.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_slide_seek_max",
                    title = "Slide seek limit",
                    summary = "The furthest one slide can jump, in minutes.",
                    default = 10, min = 1, max = 10,
                ),
            ),
            MorphePreferenceCategory(
                "Swipe controls",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_swipe",
                    title = "Swipe controls",
                    summary = "A vertical drag changes the volume on the right half and the brightness on the left half. Replaces VLC's own swipes while on.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_swipe_sensitivity",
                    title = "Swipe sensitivity",
                    summary = "How much a swipe changes, in percent.",
                    default = 100, min = 25, max = 200,
                ),
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_swipe_press_to_engage",
                    title = "Press to engage",
                    summary = "A swipe only starts after the finger was down for a moment.",
                ),
            ),
            MorphePreferenceCategory(
                "Feedback",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_haptics",
                    title = "Haptic feedback",
                    summary = null,
                    default = true,
                ),
            ),
        ))

        // The strings the gesture overlay of the extension shows.
        addString("morphe_vlc_overlay_volume", "Volume %1\$d%%")
        addString("morphe_vlc_overlay_brightness", "Brightness %1\$d%%")
        addString("morphe_vlc_overlay_unseekable", "This stream cannot be seeked")

        addPlayerHook()
        addTouchDelegateHook()

        // Inject the gesture engine at the head of the touch handler.
        val onTouchEvent = VideoTouchDelegateOnTouchEventFingerprint.method
        val playerField = VideoTouchDelegateOnTouchEventFingerprint.classDef.fields
            .firstOrNull { it.name == "player" }
            ?: throw PatchException("The player field of the touch delegate was not found")

        onTouchEvent.addInstructions(
            0,
            """
                iget-object t0, p0, $TOUCH_DELEGATE->${playerField.name}:${playerField.type}
                invoke-static { p0, p1, t0 }, $EXTENSION_CLASS->onTouchEvent(Ljava/lang/Object;Landroid/view/MotionEvent;Ljava/lang/Object;)Z
                move-result t1
                if-eqz t1, :morphe_gestures_continue
                const/4 t2, 0x1
                return t2
                :morphe_gestures_continue
                nop
            """,
        )
    }
}

/**
 * Adds the {@code PlayerHook} interface to VideoPlayerActivity, with one
 * method per player control the gesture engine needs. The smali bodies are
 * the calls of VLC's own gesture code, so the engine acts exactly like VLC.
 */
private fun addPlayerHook() {
    val playerClass = mutableClassDefBy(PLAYER_ACTIVITY)
    val serviceField = playerClass.fields.firstOrNull { it.name == "service" }
        ?: throw PatchException("The service field of the player activity was not found")
    val service = "${serviceField.definingClass}->service:${serviceField.type}"
    val player = PLAYER_ACTIVITY

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getFov",
        """
            invoke-virtual { p0 }, $player->getFov${'$'}vlc_android_release()F
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getTime",
        """
            invoke-virtual { p0 }, $player->getTime()J
            move-result-wide v0
            return-wide v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getLength",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            invoke-virtual { v0 }, ${serviceField.type}->getLength()J
            move-result-wide v0
            return-wide v0
            :no_service
            const-wide/16 v0, 0
            return-wide v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isSeekable",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            invoke-virtual { v0 }, ${serviceField.type}->isSeekable()Z
            move-result v0
            return v0
            :no_service
            const/4 v0, 0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getRate",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            invoke-virtual { v0 }, ${serviceField.type}->getRate()F
            move-result v0
            return v0
            :no_service
            const/high16 v0, 0x3f800000
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_setRate",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            const/4 v1, 0
            invoke-virtual { v0, p1, v1 }, ${serviceField.type}->setRate(FZ)V
            :no_service
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_seekTo",
        """
            const/4 v0, 1
            invoke-virtual { p0, p1, p2, v0 }, $player->seek(JZ)V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isLocked",
        """
            invoke-virtual { p0 }, $player->isLocked()Z
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isShowing",
        """
            invoke-virtual { p0 }, $player->isShowing()Z
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isPlaylistVisible",
        """
            invoke-virtual { p0 }, $player->isPlaylistVisible()Z
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_toggleOverlay",
        """
            invoke-virtual { p0 }, $player->getOverlayDelegate()Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;
            move-result-object v0
            invoke-virtual { v0 }, Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;->toggleOverlay()V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_showInfo",
        """
            invoke-virtual { p0 }, $player->getOverlayDelegate()Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;
            move-result-object v0
            const/16 v1, 0x2ee
            const-string v2, ""
            invoke-virtual { v0, p1, v1, v2 }, Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;->showInfo(Ljava/lang/String;ILjava/lang/String;)V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_setVolume",
        """
            invoke-virtual { p0, p1 }, $player->setAudioVolume${'$'}vlc_android_release(I)V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_initVolume",
        """
            invoke-virtual { p0 }, $player->initAudioVolume${'$'}vlc_android_release()Lkotlin/Unit;
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_doPlayPause",
        """
            invoke-virtual { p0 }, $player->doPlayPause()V
            return-void
        """,
    )
}

/**
 * Adds the {@code TouchDelegateHook} interface to VideoTouchDelegate, which
 * maps both methods to the {@code touchControls} flag field.
 */
private fun addTouchDelegateHook() {
    val delegateClass = mutableClassDefBy(TOUCH_DELEGATE)
    val touchControlsField = delegateClass.fields.firstOrNull { it.name == "touchControls" }
        ?: throw PatchException("The touchControls field of the touch delegate was not found")

    delegateClass.addPatchInterface(TOUCH_DELEGATE_HOOK, "patch_getTouchControls", touchControlsField)
    delegateClass.addPatchInterface(TOUCH_DELEGATE_HOOK, "patch_setTouchControls", touchControlsField)
}
