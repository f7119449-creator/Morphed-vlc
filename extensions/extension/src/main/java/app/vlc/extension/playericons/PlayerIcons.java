package app.vlc.extension.playericons;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import app.vlc.extension.settings.MorpheSettings;

/**
 * The "Player icon style" runtime of the VLC Morphe patches, a port of the
 * same patch of the Morphe YouTube patches.
 *
 * <p>The patch bundles the style variants of the player icons as vector
 * drawables named {@code morphe_vlc_<icon>_<style>}, where icon is the base
 * name of VLC's own drawable (ic_pause_player, ic_player_next, ...) and
 * style is one of thin, bold, fluent, phosphor, phosphor_light and ionicons.
 * This class swaps the drawables at runtime:
 *
 * <ul>
 * <li>{@link #applyToHud(Object)} runs after the HUD layouts are inflated and
 *     swaps the icon of every mapped player button to the selected style;</li>
 * <li>{@link #setImageResource(ImageView, int)} is what the patched
 *     VideoPlayerOverlayDelegate calls for the play/pause button, so the
 *     style survives VLC toggling it between play and pause;</li>
 * <li>{@link #getDrawable(Context, int)} is what the patched video player
 *     classes get instead of ContextCompat/AppCompatResources.getDrawable,
 *     covering the icons VLC loads from code.</li>
 * </ul>
 *
 * <p>Icons the styles do not bundle (lock, screenshot, subtitles, speed, sleep
 * timer, play queue, screen share) keep VLC's own icon, the same way the
 * YouTube patch treats styles that do not cover every icon.
 */
public final class PlayerIcons {

    /**
     * The name of the style setting, and the value that means "VLC's own".
     */
    private static final String SETTING_KEY = "morphe_vlc_player_icon_style";
    private static final String STYLE_DEFAULT = "default";

    /**
     * The player buttons of the HUD layouts by the name of their view id and
     * the base name of the drawable they show. The play button shows
     * ic_pause_player in the layout and VLC swaps it with setImageResource,
     * which the patched overlay delegate routes through this class.
     */
    private static final Map<String, String> VIEW_ICONS = new HashMap<>();

    static {
        VIEW_ICONS.put("player_overlay_play", "ic_pause_player");
        VIEW_ICONS.put("playlist_previous", "ic_player_previous");
        VIEW_ICONS.put("playlist_next", "ic_player_next");
        VIEW_ICONS.put("player_overlay_rewind", "ic_player_rewind_10");
        VIEW_ICONS.put("player_overlay_forward", "ic_player_forward_10");
        VIEW_ICONS.put("player_resize", "ic_player_ratio");
        VIEW_ICONS.put("player_overlay_adv_function", "ic_player_more");
        VIEW_ICONS.put("player_overlay_tracks", "ic_player_audiotrack");
    }

    private PlayerIcons() {
    }

    /**
     * Injection point, called at the end of VideoPlayerOverlayDelegate
     * .initOverlay(), after both HUD layouts are inflated.
     *
     * @param delegateObject The VideoPlayerOverlayDelegate that inflated the
     *                       HUDs.
     */
    public static void applyToHud(Object delegateObject) {
        try {
            final Activity activity = findActivity(delegateObject);
            if (activity == null) {
                return;
            }
            applyToViewTree(activity.getWindow().getDecorView());
        } catch (Exception ignored) {
            // A broken style must never break the player.
        }
    }

    /**
     * Injection point, replacing VideoPlayerOverlayDelegate's calls of
     * ImageView.setImageResource.
     */
    public static void setImageResource(@NonNull ImageView view, int resourceId) {
        try {
            final int mapped = mappedResourceId(view.getContext(), resourceId);
            view.setImageResource(mapped != 0 ? mapped : resourceId);
        } catch (Exception ex) {
            view.setImageResource(resourceId);
        }
    }

    /**
     * Injection point, replacing the video player classes' calls of
     * ContextCompat.getDrawable and AppCompatResources.getDrawable.
     */
    @Nullable
    public static android.graphics.drawable.Drawable getDrawable(
            @NonNull android.content.Context context, int resourceId) {
        try {
            final int mapped = mappedResourceId(context, resourceId);
            return AppCompatResources.getDrawable(context, mapped != 0 ? mapped : resourceId);
        } catch (Exception ex) {
            return AppCompatResources.getDrawable(context, resourceId);
        }
    }

    /**
     * @return The resource id of the style variant of the given drawable, or
     * 0 when the style is the default or the style does not bundle the icon.
     */
    private static int mappedResourceId(@NonNull android.content.Context context, int resourceId) {
        final String style = style(context);
        if (STYLE_DEFAULT.equals(style) || resourceId == 0) {
            return 0;
        }
        final String entryName = context.getResources().getResourceEntryName(resourceId);
        return context.getResources().getIdentifier(
                "morphe_vlc_" + entryName + "_" + style, "drawable", context.getPackageName());
    }

    private static String style(@NonNull android.content.Context context) {
        return MorpheSettings.getString(context, SETTING_KEY, STYLE_DEFAULT);
    }

    /**
     * Swaps the icon of every mapped player button of the view tree.
     */
    private static void applyToViewTree(@NonNull View view) {
        if (view instanceof ImageView) {
            final ImageView imageView = (ImageView) view;
            final String idName = viewIdName(view);
            final String icon = idName == null ? null : VIEW_ICONS.get(idName);
            if (icon != null) {
                final int mapped = view.getResources().getIdentifier(
                        "morphe_vlc_" + icon + "_" + style(view.getContext()),
                        "drawable", view.getContext().getPackageName());
                if (mapped != 0) {
                    imageView.setImageResource(mapped);
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyToViewTree(group.getChildAt(i));
            }
        }
    }

    @Nullable
    private static String viewIdName(@NonNull View view) {
        final int id = view.getId();
        if (id == View.NO_ID) {
            return null;
        }
        try {
            return view.getResources().getResourceEntryName(id);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * @return The activity that owns the delegate, found as the first field
     * of the delegate or one of its classes that holds an activity.
     */
    @Nullable
    private static Activity findActivity(@Nullable Object delegate) {
        for (Class<?> type = delegate == null ? null : delegate.getClass();
             type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                try {
                    final Object value = field.get(delegate);
                    if (value instanceof Activity) {
                        return (Activity) value;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }
}
