package app.vlc.extension.settings;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import app.vlc.extension.utils.Utils;

/**
 * The root screen of the Morphe settings inside VLC's own settings.
 *
 * <p>The settings patch adds a "Morphe" entry to VLC's preferences root screen,
 * and the patched click handler of VLC's {@code PreferencesFragment} loads this
 * fragment into VLC's settings activity, styled by VLC's own preferences
 * theme. Every sub-screen (player icons, gestures, subtitles, seekbar) is
 * declared in the preference XML the patch adds, and is opened by
 * {@link MorpheScreenFragment} in the same way VLC opens its own sub-screens.
 */
public final class MorpheSettingsFragment extends PreferenceFragmentCompat {

    /**
     * The container id of VLC's preferences activity, resolved once.
     */
    private static int settingsContainerId;

    /**
     * Injection point of the patch. Called from the start of VLC's
     * {@code PreferencesFragment.onPreferenceTreeClick} for every click in
     * the root settings screen.
     *
     * @param preference The clicked preference.
     * @return True if the click opened the Morphe settings and VLC must not
     *         handle it any further.
     */
    public static boolean openFromVlcSettings(Preference preference) {
        final String key = preference.getKey();
        if (!"morphe_settings".equals(key)) {
            return false;
        }
        final Context context = preference.getContext();
        if (!(context instanceof AppCompatActivity)) {
            return false;
        }
        if (settingsContainerId == 0) {
            settingsContainerId = Utils.getResourceId(context, "id", "fragment_placeholder");
        }
        ((AppCompatActivity) context).getSupportFragmentManager().beginTransaction()
                .replace(settingsContainerId, new MorpheSettingsFragment())
                .addToBackStack("main")
                .commit();
        return true;
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        addPreferencesFromResource(Utils.getResourceId(requireContext(), "xml", "morphe_vlc_prefs_root"));
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (requireActivity() instanceof AppCompatActivity) {
            final ActionBar actionBar = ((AppCompatActivity) requireActivity()).getSupportActionBar();
            if (actionBar != null) {
                actionBar.setTitle(Utils.getResourceId(requireContext(), "string", "morphe_vlc_settings_title"));
            }
        }
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        return MorpheScreenFragment.handleNavigationClick(requireContext(), preference)
                || super.onPreferenceTreeClick(preference);
    }
}
