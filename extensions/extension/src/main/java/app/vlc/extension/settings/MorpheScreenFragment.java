package app.vlc.extension.settings;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import app.vlc.extension.settings.preference.FontFilePreference;
import app.vlc.extension.settings.preference.ImageFilePreference;
import app.vlc.extension.settings.preference.ImportFilePreference;
import app.vlc.extension.utils.Utils;

/**
 * A single Morphe settings screen, such as "Player icons" or "Gestures".
 *
 * <p>The settings patch adds one preference XML per screen to the app's
 * resources ({@code res/xml/morphe_vlc_prefs_<screen>.xml}) and this fragment
 * inflates it. It also hosts the SAF file picker used by the file preferences.
 */
public final class MorpheScreenFragment extends PreferenceFragmentCompat {

    private static final String ARG_XML_NAME = "morphe_xml";
    private static final String ARG_TITLE_NAME = "morphe_title";

    /**
     * The container id of VLC's preferences activity, resolved once.
     */
    private static int settingsContainerId;

    @Nullable
    private ImportFilePreference pendingFilePreference;

    private final ActivityResultLauncher<Intent> filePicker =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                final ImportFilePreference preference = pendingFilePreference;
                pendingFilePreference = null;
                if (preference == null
                        || result.getResultCode() != android.app.Activity.RESULT_OK
                        || result.getData() == null
                        || result.getData().getData() == null) {
                    return;
                }
                preference.onFilePicked(result.getData().getData());
            });

    static MorpheScreenFragment newInstance(String xmlName, String titleName) {
        final MorpheScreenFragment fragment = new MorpheScreenFragment();
        final Bundle args = new Bundle();
        args.putString(ARG_XML_NAME, xmlName);
        args.putString(ARG_TITLE_NAME, titleName);
        fragment.setArguments(args);
        return fragment;
    }

    /**
     * Opens the screen, the same way VLC's own settings screens are opened.
     */
    static void loadInto(Context context, String xmlName, String titleName) {
        if (settingsContainerId == 0) {
            settingsContainerId = Utils.getResourceId(context, "id", "fragment_placeholder");
        }
        final AppCompatActivity activity = (AppCompatActivity) context;
        activity.getSupportFragmentManager().beginTransaction()
                .replace(settingsContainerId, newInstance(xmlName, titleName))
                .addToBackStack("main")
                .commit();
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        final String xmlName = requireArguments().getString(ARG_XML_NAME);
        addPreferencesFromResource(Utils.getResourceId(requireContext(), "xml", xmlName));
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // VLC's own settings fragments set the action bar title this way.
        final String titleName = requireArguments().getString(ARG_TITLE_NAME);
        if (titleName != null && requireActivity() instanceof AppCompatActivity) {
            final ActionBar actionBar = ((AppCompatActivity) requireActivity()).getSupportActionBar();
            if (actionBar != null) {
                actionBar.setTitle(Utils.getResourceId(requireContext(), "string", titleName));
            }
        }

        updateFilePreferenceSummaries();
    }

    @Override
    public void onStart() {
        super.onStart();
        // Route the picks of the file preferences of this screen while it shows.
        ImportFilePreference.setPicker(preference -> {
            pendingFilePreference = preference;
            filePicker.launch(preference.createPickerIntent());
        });
    }

    @Override
    public void onStop() {
        ImportFilePreference.setPicker(null);
        pendingFilePreference = null;
        super.onStop();
    }

    /**
     * Shows the picked file name of the file preferences after a restart or a
     * rotation, when their default summaries are not right.
     */
    private void updateFilePreferenceSummaries() {
        final FontFilePreference font = (FontFilePreference) findPreference("morphe_vlc_subtitle_font_file");
        if (font != null) {
            font.refreshSummary(requireContext(), font.getPersistedFile());
        }
        final ImageFilePreference thumb = (ImageFilePreference) findPreference("morphe_vlc_seekbar_thumb_file");
        if (thumb != null) {
            thumb.refreshSummary(requireContext(), thumb.getPersistedFile());
        }
    }

    /**
     * @return True if the preference is one of the screens of the root Morphe
     *         screen and was handled by opening the screen.
     */
    public static boolean handleNavigationClick(Context context, Preference preference) {
        final String key = preference.getKey();
        if (key == null || !key.startsWith("morphe_nav_")) {
            return false;
        }
        final String screen = key.substring("morphe_nav_".length());
        MorpheScreenFragment.loadInto(context,
                "morphe_vlc_prefs_" + screen,
                "morphe_vlc_screen_" + screen + "_title");
        return true;
    }
}
