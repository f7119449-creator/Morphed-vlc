package app.vlc.extension.gestures;

import android.app.Activity;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

import java.util.Locale;

import app.vlc.extension.settings.MorpheSettings;
import app.vlc.extension.utils.Utils;

/**
 * The "Advanced player gestures" feature of the VLC Morphe patches, modelled
 * after the gesture family of the Morphe YouTube patches.
 *
 * <p>The patch injects {@link #onTouchEvent} at the head of
 * {@code VideoTouchDelegate.onTouchEvent}, and gives the engine control over
 * every touch on the video surface. The engine implements:
 *
 * <ul>
 * <li><b>Tap to seek</b> - a single tap in the left or the right edge zone
 *     seeks by a configurable step, a tap in the center toggles the HUD.</li>
 * <li><b>Hold to seek</b> - press and hold the left or the right edge zone to
 *     seek continuously, like holding the YouTube forward/rewind ripple.</li>
 * <li><b>Hold for speed</b> - press and hold the center zone to speed
 *     playback up by a configurable rate, restored on release.</li>
 * <li><b>Slide to seek</b> - a horizontal drag scrubs the position with a
 *     configurable maximum jump, replacing VLC's own swipe-to-seek.</li>
 * <li><b>Swipe controls</b> - a vertical drag changes the volume on the right
 *     half and the brightness on the left half, with a sensitivity setting
 *     and an optional "press to engage" mode, replacing VLC's own
 *     volume/brightness swipes.</li>
 * </ul>
 *
 * <p>Everything the engine does not handle falls through to VLC's own touch
 * code unchanged, including the pinch-to-zoom, the 3-finger screenshot, the
 * double tap seek, locked mode and 360° video panning. The gestures the
 * engine takes over are masked out of VLC's own flag bit set for the time of
 * the gesture, and are restored when a feature is turned off again.
 */
public final class AdvancedGesturesPatch {

    // Touch flags of VideoTouchDelegate.
    private static final int FLAG_AUDIO_VOLUME = 1;
    private static final int FLAG_BRIGHTNESS = 1 << 1;
    private static final int FLAG_SWIPE_SEEK = 1 << 4;
    private static final int FLAG_FASTPLAY = 1 << 7;

    // The touch the engine is currently processing.
    private static final int MODE_NONE = 0;
    private static final int MODE_HOLD_SEEK = 1;
    private static final int MODE_HOLD_SPEED = 2;
    private static final int MODE_SLIDE_SEEK = 3;
    private static final int MODE_SWIPE = 4;

    /**
     * How long the finger must stay down before a hold gesture engages.
     */
    private static final long HOLD_THRESHOLD_MS = 300;
    /**
     * How far the finger must move before a slide counts as a slide.
     */
    private static final int SLIDE_SLOP_DP = 10;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static int mode = MODE_NONE;
    private static float downX, downY, lastX, lastY;
    private static long downAt;
    private static int holdZone; // -1 left, 0 center, 1 right
    private static long slideAnchorTime;
    private static float savedRate;
    private static int swipeAnchorValue;
    private static float swipeAnchorBrightness;
    private static boolean swipeHadFeedback;
    private static boolean holdEngaged;

    private AdvancedGesturesPatch() {
    }

    /**
     * Injection point, at the head of {@code VideoTouchDelegate.onTouchEvent}.
     *
     * @param delegateObject The {@code VideoTouchDelegate} the event goes to.
     * @param event          The touch event.
     * @param playerObject   The {@code VideoPlayerActivity} that owns the delegate.
     * @return True if the engine consumed the event and VLC must not see it.
     */
    public static boolean onTouchEvent(Object delegateObject, MotionEvent event, Object playerObject) {
        try {
            if (!(playerObject instanceof PlayerHook) || !(delegateObject instanceof TouchDelegateHook)) {
                return false;
            }
            return handleEvent((TouchDelegateHook) delegateObject, event, (PlayerHook) playerObject);
        } catch (Exception ex) {
            reset();
            return false;
        }
    }

    private static boolean handleEvent(TouchDelegateHook delegate, MotionEvent event, PlayerHook player) {
        // Multi-touch, 360° videos, the playlist panel and the locked state
        // stay exactly as VLC handles them.
        if (event.getPointerCount() > 1 || player.patch_getFov() != 0f
                || player.patch_isPlaylistVisible() || player.patch_isLocked()) {
            reset();
            return false;
        }

        final Activity activity = (Activity) player;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                return onDown(delegate, event, player, activity);
            case MotionEvent.ACTION_MOVE:
                return onMove(event, player, activity);
            case MotionEvent.ACTION_UP:
                return onUp(delegate, event, player, activity);
            case MotionEvent.ACTION_CANCEL:
                reset();
                return false;
            default:
                return mode != MODE_NONE;
        }
    }

    // ---------------------------------------------------------------- DOWN

    private static boolean onDown(TouchDelegateHook delegate, MotionEvent event, PlayerHook player, Activity activity) {
        downX = event.getX();
        downY = event.getY();
        lastX = downX;
        lastY = downY;
        downAt = SystemClock.elapsedRealtime();
        mode = MODE_NONE;
        holdEngaged = false;

        // The flags of the gestures the engine takes over are masked out of
        // VLC, so VLC ignores those touches as long as a feature is on.
        delegate.patch_setTouchControls(delegate.patch_getTouchControls() & ~maskedFlags(activity));

        if (anyHoldGestureEnabled(activity)) {
            // Decide on hold later: the finger may still turn into a slide.
            MAIN.postDelayed(() -> {
                if (mode == MODE_NONE && !holdEngaged
                        && SystemClock.elapsedRealtime() - downAt >= HOLD_THRESHOLD_MS) {
                    engageHold(player, activity);
                }
            }, HOLD_THRESHOLD_MS);
        }
        return false;
    }

    /**
     * @return The VLC touch flags to mask out, following the settings.
     */
    private static int maskedFlags(Activity activity) {
        int mask = 0;
        if (MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_slide_seek", false)) {
            mask |= FLAG_SWIPE_SEEK;
        }
        if (MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_swipe", false)) {
            mask |= FLAG_AUDIO_VOLUME | FLAG_BRIGHTNESS;
        }
        if (MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_hold_speed", false)
                || MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_hold_seek", false)) {
            mask |= FLAG_FASTPLAY;
        }
        return mask;
    }

    private static boolean anyHoldGestureEnabled(Activity activity) {
        return MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_hold_seek", false)
                || MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_hold_speed", false);
    }

    /**
     * Turns a held finger into a hold gesture: seek in the edge zones, speed in
     * the center zone.
     */
    private static void engageHold(PlayerHook player, Activity activity) {
        holdZone = zoneOf(activity, downX);
        if (holdZone < 0 && MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_hold_seek", false)) {
            mode = MODE_HOLD_SEEK;
            holdEngaged = true;
            startHoldSeek(player, activity, -1);
        } else if (holdZone > 0 && MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_hold_seek", false)) {
            mode = MODE_HOLD_SEEK;
            holdEngaged = true;
            startHoldSeek(player, activity, 1);
        } else if (holdZone == 0 && MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_hold_speed", false)) {
            mode = MODE_HOLD_SPEED;
            holdEngaged = true;
            savedRate = player.patch_getRate();
            // The setting is a whole number slider, 15 means 1.5x.
            float rate = Math.max(1.0f, MorpheSettings.getInt(activity, "morphe_vlc_gesture_hold_speed_rate", 20) / 10f);
            player.patch_setRate(rate);
            player.patch_showInfo(String.format(Locale.US, "%.1fx", rate));
        } else {
            mode = MODE_NONE;
        }
    }

    /**
     * @return -1 for the left edge zone, 1 for the right edge zone, 0 for
     * the center zone. The zone width follows the tap-to-seek setting.
     */
    private static int zoneOf(Activity activity, float x) {
        final int zonePercent = Math.max(5, Math.min(45,
                MorpheSettings.getInt(activity, "morphe_vlc_gesture_tap_seek_zone", 25)));
        final float width = activity.getResources().getDisplayMetrics().widthPixels;
        if (x < width * zonePercent / 100f) {
            return -1;
        }
        if (x > width * (100 - zonePercent) / 100f) {
            return 1;
        }
        return 0;
    }

    // ---------------------------------------------------------------- MOVE

    private static boolean onMove(MotionEvent event, PlayerHook player, Activity activity) {
        lastX = event.getX();
        lastY = event.getY();

        if (mode == MODE_HOLD_SEEK || mode == MODE_HOLD_SPEED) {
            return true; // A hold stays a hold until the finger goes up.
        }

        final float dx = lastX - downX;
        final float dy = lastY - downY;
        final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();

        if (mode == MODE_SLIDE_SEEK || mode == MODE_SWIPE) {
            continueGesture(player, activity, dx, dy);
            return true;
        }

        if (holdEngaged) {
            return true;
        }

        final int slideSlop = Utils.dp(activity, SLIDE_SLOP_DP);
        if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > slop
                && MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_slide_seek", false)) {
            if (!player.patch_isSeekable()) {
                player.patch_showInfo(Utils.getString(activity, "morphe_vlc_overlay_unseekable"));
                mode = MODE_NONE;
                holdEngaged = true; // Keep the touch to ourselves, there is nothing to slide.
                return true;
            }
            mode = MODE_SLIDE_SEEK;
            slideAnchorTime = player.patch_getTime();
            continueGesture(player, activity, dx, dy);
            return true;
        }

        if (Math.abs(dy) > Math.abs(dx) && Math.abs(dy) > slop
                && MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_swipe", false)) {
            if (pressToEngageNotReached(activity)) {
                return false; // The finger has to stay down first.
            }
            mode = MODE_SWIPE;
            swipeHadFeedback = false;
            if (zoneOf(activity, downX) < 0) {
                swipeAnchorBrightness = activity.getWindow().getAttributes().screenBrightness;
                if (swipeAnchorBrightness < 0f) {
                    swipeAnchorBrightness = 0.5f;
                }
            } else {
                player.patch_initVolume();
                swipeAnchorValue = currentVolume(activity);
            }
            continueGesture(player, activity, dx, dy);
            return true;
        }

        return mode != MODE_NONE;
    }

    private static boolean pressToEngageNotReached(Activity activity) {
        return MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_swipe_press_to_engage", false)
                && SystemClock.elapsedRealtime() - downAt < HOLD_THRESHOLD_MS;
    }

    /**
     * Updates the active slide-to-seek or swipe gesture for the new position.
     */
    private static void continueGesture(PlayerHook player, Activity activity, float dx, float dy) {
        if (mode == MODE_SLIDE_SEEK) {
            // The same bi-cubic curve VLC uses for its own swipe-to-seek, but
            // with the maximum jump following the setting.
            final int maxJumpMs = MorpheSettings.getInt(activity, "morphe_vlc_gesture_slide_seek_max", 10) * 60_000;
            final float movedCm = Math.abs(dx) / (activity.getResources().getDisplayMetrics().xdpi / 2.54f);
            double jump = Math.signum(dx) * (maxJumpMs * Math.pow(movedCm / 8f, 4.0) + 3_000);
            if (movedCm < 1f) {
                jump = Math.signum(dx) * 3_000;
            }
            long target = slideAnchorTime + (long) jump;
            final long length = player.patch_getLength();
            if (length > 0) {
                target = Math.max(0, Math.min(target, length));
            }
            player.patch_showInfo(String.format(Locale.US, "%s%s (%s)",
                    jump >= 0 ? "+" : "-",
                    Utils.millisToString(Math.abs((long) jump)),
                    Utils.millisToString(target)));
            player.patch_seekTo(target);
            return;
        }

        if (mode == MODE_SWIPE) {
            final int sensitivity = Math.max(25, Math.min(200,
                    MorpheSettings.getInt(activity, "morphe_vlc_gesture_swipe_sensitivity", 100)));
            if (!swipeHadFeedback && MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_haptics", true)) {
                Utils.hapticTick(activity.getWindow().getDecorView());
                swipeHadFeedback = true;
            }
            final float height = activity.getResources().getDisplayMetrics().heightPixels;
            if (zoneOf(activity, downX) < 0) {
                // Brightness on the left half, like VLC's own gesture.
                float value = swipeAnchorBrightness - dy / height * 1.25f * sensitivity / 100f;
                value = Math.max(0.02f, Math.min(1f, value));
                final android.view.WindowManager.LayoutParams attributes =
                        activity.getWindow().getAttributes();
                attributes.screenBrightness = value;
                activity.getWindow().setAttributes(attributes);
                player.patch_showInfo(activity.getString(
                        Utils.getResourceId(activity, "string", "morphe_vlc_overlay_brightness"),
                        Math.round(value * 100)));
            } else {
                // Volume on the right half.
                final AudioManager audio = (AudioManager) activity.getSystemService(Activity.AUDIO_SERVICE);
                final int max = audio == null ? 0 : audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                final int delta = Math.round(-dy / height * max * 1.25f * sensitivity / 100f);
                int volume = Math.max(0, Math.min(max, swipeAnchorValue + delta));
                player.patch_setVolume(volume);
                player.patch_showInfo(activity.getString(
                        Utils.getResourceId(activity, "string", "morphe_vlc_overlay_volume"),
                        max == 0 ? 0 : Math.round(volume * 100f / max)));
            }
        }
    }

    private static int currentVolume(Activity activity) {
        final AudioManager audio = (AudioManager) activity.getSystemService(Activity.AUDIO_SERVICE);
        return audio == null ? 0
                : audio.getStreamVolume(AudioManager.STREAM_MUSIC);
    }

    // ------------------------------------------------------------------ UP

    private static boolean onUp(TouchDelegateHook delegate, MotionEvent event, PlayerHook player, Activity activity) {
        final int currentMode = mode;
        final boolean wasEngaged = holdEngaged;
        final long duration = SystemClock.elapsedRealtime() - downAt;
        final float moved = (float) Math.hypot(event.getX() - downX, event.getY() - downY);
        final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        reset();

        if (currentMode == MODE_HOLD_SPEED) {
            player.patch_setRate(savedRate);
            return true;
        }
        if (currentMode == MODE_HOLD_SEEK || currentMode == MODE_SLIDE_SEEK || currentMode == MODE_SWIPE) {
            return true;
        }

        // A short tap inside the slop is a tap.
        if (wasEngaged || moved > slop || duration > 2 * ViewConfiguration.getDoubleTapTimeout()) {
            return false;
        }

        return handleTap(delegate, event, player, activity);
    }

    /**
     * Handles a single tap: seek in the edge zones when enabled, toggle the
     * HUD in the center, the way the Morphe YouTube tap-to-seek zones work.
     */
    private static boolean handleTap(TouchDelegateHook delegate, MotionEvent event, PlayerHook player, Activity activity) {
        if (!MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_tap_seek", false)) {
            return false; // VLC's own single-tap behavior (show/hide the HUD).
        }

        if (player.patch_isShowing()) {
            // Any tap hides the HUD, VLC behaves the same way.
            return false;
        }

        final int zone = zoneOf(activity, event.getX());
        if (zone == 0) {
            // The center toggles the HUD, like the tap that is replaced here.
            player.patch_toggleOverlay();
            return true;
        }

        if (!player.patch_isSeekable()) {
            player.patch_showInfo(Utils.getString(activity, "morphe_vlc_overlay_unseekable"));
            return true;
        }

        final int stepSeconds = Math.max(5, Math.min(60,
                MorpheSettings.getInt(activity, "morphe_vlc_gesture_tap_seek_step", 10)));
        final long target = player.patch_getTime() + zone * stepSeconds * 1000L;
        final long length = player.patch_getLength();
        player.patch_seekTo(length > 0 ? Math.max(0, Math.min(target, length)) : Math.max(0, target));
        if (MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_haptics", true)) {
            Utils.hapticTick(activity.getWindow().getDecorView());
        }
        player.patch_showInfo(String.format(Locale.US, "%s%d%s (%s)",
                zone > 0 ? "+" : "-", stepSeconds, "s",
                Utils.millisToString(player.patch_getTime())));
        return true;
    }

    // ---------------------------------------------------------------- hold

    /**
     * Repeats the hold-to-seek jump until the finger goes up.
     */
    private static void startHoldSeek(PlayerHook player, Activity activity, int direction) {
        if (mode != MODE_HOLD_SEEK) {
            return;
        }
        final int stepSeconds = Math.max(1, Math.min(60,
                MorpheSettings.getInt(activity, "morphe_vlc_gesture_hold_seek_step", 10)));
        final int interval = Math.max(200, Math.min(1000,
                MorpheSettings.getInt(activity, "morphe_vlc_gesture_hold_seek_interval", 500)));

        if (!player.patch_isSeekable()) {
            player.patch_showInfo(Utils.getString(activity, "morphe_vlc_overlay_unseekable"));
            return;
        }
        if (!holdEngaged) {
            return;
        }
        if (MorpheSettings.getBoolean(activity, "morphe_vlc_gesture_haptics", true)) {
            Utils.hapticTick(activity.getWindow().getDecorView());
        }

        final long length = player.patch_getLength();
        long target = player.patch_getTime() + direction * stepSeconds * 1000L;
        if (length > 0) {
            target = Math.max(0, Math.min(target, length));
        }
        player.patch_seekTo(target);
        player.patch_showInfo(String.format(Locale.US, "%s%d%s (%s)",
                direction > 0 ? "+" : "-", stepSeconds, "s",
                Utils.millisToString(player.patch_getTime())));

        MAIN.postDelayed(() -> startHoldSeek(player, activity, direction), interval);
    }

    /**
     * Clears the state of the engine, including the repeated hold-to-seek.
     */
    private static void reset() {
        MAIN.removeCallbacksAndMessages(null);
        mode = MODE_NONE;
        holdEngaged = false;
    }
}
