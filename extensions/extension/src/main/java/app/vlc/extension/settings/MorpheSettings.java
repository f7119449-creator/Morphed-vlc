package app.vlc.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

/**
 * The store of the Morphe settings, reading and writing the default
 * SharedPreferences of the app. The androidx preferences of the Morphe
 * settings screens persist into the same store, so the runtime hooks of the
 * patches see every change the user makes immediately, without any glue.
 */
public final class MorpheSettings {

    private MorpheSettings() {
    }

    private static SharedPreferences preferences(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
    }

    public static boolean getBoolean(Context context, String key, boolean defaultValue) {
        return preferences(context).getBoolean(key, defaultValue);
    }

    public static void putBoolean(Context context, String key, boolean value) {
        preferences(context).edit().putBoolean(key, value).apply();
    }

    public static String getString(Context context, String key, String defaultValue) {
        return preferences(context).getString(key, defaultValue);
    }

    public static void putString(Context context, String key, String value) {
        preferences(context).edit().putString(key, value).apply();
    }

    public static int getInt(Context context, String key, int defaultValue) {
        return preferences(context).getInt(key, defaultValue);
    }

    public static void putInt(Context context, String key, int value) {
        preferences(context).edit().putInt(key, value).apply();
    }
}
