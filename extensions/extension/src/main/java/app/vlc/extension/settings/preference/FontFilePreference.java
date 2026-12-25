package app.vlc.extension.settings.preference;

import android.content.Context;
import android.net.Uri;
import android.util.AttributeSet;

import app.vlc.extension.subtitles.SubtitleFontPatch;
import app.vlc.extension.utils.Utils;

import java.io.IOException;
import java.io.InputStream;

/**
 * "Custom subtitles font" picker of the Morphe settings.
 *
 * <p>Copies a picked TTF/OTF font into the app's private storage, where the
 * libVLC option added by the subtitle font patch picks it up on the next
 * start of the app (a restart of the media player is enough).
 */
public final class FontFilePreference extends ImportFilePreference {

    public FontFilePreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public FontFilePreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public FontFilePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public FontFilePreference(Context context) {
        super(context);
    }

    @Override
    protected String pickerMimeType() {
        return "*/*";
    }

    @Override
    protected boolean validate(InputStream stream) throws IOException {
        final int size = 12;
        final byte[] header = new byte[size];
        final int read = readFully(stream, header);
        if (read < size) return false;

        // TrueType, OpenType with CFF outlines, or a TrueType collection.
        return (header[0] == 0x00 && header[1] == 0x01 && header[2] == 0x00 && header[3] == 0x00)
                || (header[0] == 'O' && header[1] == 'T' && header[2] == 'T' && header[3] == 'O')
                || (header[0] == 't' && header[1] == 't' && header[2] == 'c' && header[3] == 'f');
    }

    private static int readFully(InputStream in, byte[] buffer) throws IOException {
        int total = 0;
        while (total < buffer.length) {
            final int read = in.read(buffer, total, buffer.length - total);
            if (read < 0) break;
            total += read;
        }
        return total;
    }

    @Override
    public void onFilePicked(Uri uri) {
        final Context context = getContext();
        if (!isValidFile(uri)) {
            setSummary(Utils.getString(context, "morphe_vlc_subtitle_font_invalid"));
            return;
        }

        final String fileName = SubtitleFontPatch.importFontFile(context, uri);
        if (fileName == null) {
            setSummary(Utils.getString(context, "morphe_vlc_subtitle_font_invalid"));
            return;
        }

        SubtitleFontPatch.setFontEnabled(context, true);
        persistString(fileName);
        refreshSummary(context, fileName);
    }

    public void refreshSummary(Context context, String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            setSummary(Utils.getString(context, "morphe_vlc_subtitle_font_none"));
        } else {
            setSummary(context.getString(
                    Utils.getResourceId(context, "string", "morphe_vlc_subtitle_font_current"),
                    fileName));
        }
    }
}
