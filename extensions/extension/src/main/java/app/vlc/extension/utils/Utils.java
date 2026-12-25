package app.vlc.extension.utils;

import android.content.Context;
import android.view.HapticFeedbackConstants;
import android.view.View;

import java.util.Locale;

/**
 * Small helpers of the extension, resolving the resources the patches added
 * by name, since the extension cannot reference the app's R class.
 */
public final class Utils {

    private Utils() {
    }

    /**
     * @return The identifier of the resource of the given type and name, or
     * 0 when the patch that adds it is not included.
     */
    public static int getResourceId(Context context, String type, String name) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    /**
     * @return The string of the given name, or the name itself when the patch
     * that adds it is not included.
     */
    public static String getString(Context context, String name) {
        final int id = getResourceId(context, "string", name);
        return id == 0 ? name : context.getString(id);
    }

    /**
     * @return The formatted string of the given name, or the name itself when
     * the patch that adds it is not included.
     */
    public static String getString(Context context, String name, Object... args) {
        final int id = getResourceId(context, "string", name);
        return id == 0 ? name : context.getString(id, args);
    }

    public static int dp(Context context, int value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    /**
     * A short tick for gesture feedback, silent on devices without a vibrator.
     */
    public static void hapticTick(View view) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /**
     * Formats a duration the way VLC's own Tools.millisToString does:
     * H:MM:SS from an hour on, M:SS below.
     */
    public static String millisToString(long millis) {
        final long totalSeconds = Math.max(0, millis) / 1000;
        final long hours = totalSeconds / 3600;
        final long minutes = (totalSeconds % 3600) / 60;
        final long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.US, "%d:%02d", minutes, seconds);
    }
}
