package app.vlc.patches.player.icons

/**
 * The player icon style vectors the bundle ships, file name to XML.
 *
 * The icons are embedded in the patch code instead of the bundle's
 * resource entries, because the class loader of patch classes does not
 * always expose the bundle's resources: the patcher loads patch classes
 * from the DEX inside the .mpp, and a DEX class loader does not see the
 * jar's resource entries.
 *
 * Generated from patches/src/main/resources/vlc/playericons by
 * scripts/gen_bundled_icons.py. Sources of the icon families and their
 * licenses are noted inside every vector.
 */
internal val bundledPlayerIcons: Map<String, String> = mapOf(
    "morphe_vlc_ic_pause_player_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/pause-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,28H160a20,20,0,0,0-20,20V208a20,20,0,0,0,20,20h40a20,20,0,0,0,20-20V48A20,20,0,0,0,200,28Zm-4,176H164V52h32ZM96,28H56A20,20,0,0,0,36,48V208a20,20,0,0,0,20,20H96a20,20,0,0,0,20-20V48A20,20,0,0,0,96,28ZM92,204H60V52H92Z" />
</vector>
""",
    "morphe_vlc_ic_pause_player_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Pause/SVG/ic_fluent_pause_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M6.25 3C5.00736 3 4 4.00736 4 5.25V18.75C4 19.9926 5.00736 21 6.25 21H8.75C9.99264 21 11 19.9926 11 18.75V5.25C11 4.00736 9.99264 3 8.75 3H6.25ZM5.5 5.25C5.5 4.83579 5.83579 4.5 6.25 4.5H8.75C9.16421 4.5 9.5 4.83579 9.5 5.25V18.75C9.5 19.1642 9.16421 19.5 8.75 19.5H6.25C5.83579 19.5 5.5 19.1642 5.5 18.75V5.25ZM15.25 3C14.0074 3 13 4.00736 13 5.25V18.75C13 19.9926 14.0074 21 15.25 21H17.75C18.9926 21 20 19.9926 20 18.75V5.25C20 4.00736 18.9926 3 17.75 3H15.25ZM14.5 5.25C14.5 4.83579 14.8358 4.5 15.25 4.5H17.75C18.1642 4.5 18.5 4.83579 18.5 5.25V18.75C18.5 19.1642 18.1642 19.5 17.75 19.5H15.25C14.8358 19.5 14.5 19.1642 14.5 18.75V5.25Z" />
</vector>
""",
    "morphe_vlc_ic_pause_player_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/pause-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M176,96 h16 v320 h-16 z"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M320,96 h16 v320 h-16 z"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
</vector>
""",
    "morphe_vlc_ic_pause_player_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/pause.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,32H160a16,16,0,0,0-16,16V208a16,16,0,0,0,16,16h40a16,16,0,0,0,16-16V48A16,16,0,0,0,200,32Zm0,176H160V48h40ZM96,32H56A16,16,0,0,0,40,48V208a16,16,0,0,0,16,16H96a16,16,0,0,0,16-16V48A16,16,0,0,0,96,32Zm0,176H56V48H96Z" />
</vector>
""",
    "morphe_vlc_ic_pause_player_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/pause-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,34H160a14,14,0,0,0-14,14V208a14,14,0,0,0,14,14h40a14,14,0,0,0,14-14V48A14,14,0,0,0,200,34Zm2,174a2,2,0,0,1-2,2H160a2,2,0,0,1-2-2V48a2,2,0,0,1,2-2h40a2,2,0,0,1,2,2ZM96,34H56A14,14,0,0,0,42,48V208a14,14,0,0,0,14,14H96a14,14,0,0,0,14-14V48A14,14,0,0,0,96,34Zm2,174a2,2,0,0,1-2,2H56a2,2,0,0,1-2-2V48a2,2,0,0,1,2-2H96a2,2,0,0,1,2,2Z" />
</vector>
""",
    "morphe_vlc_ic_pause_player_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/pause-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,36H160a12,12,0,0,0-12,12V208a12,12,0,0,0,12,12h40a12,12,0,0,0,12-12V48A12,12,0,0,0,200,36Zm4,172a4,4,0,0,1-4,4H160a4,4,0,0,1-4-4V48a4,4,0,0,1,4-4h40a4,4,0,0,1,4,4ZM96,36H56A12,12,0,0,0,44,48V208a12,12,0,0,0,12,12H96a12,12,0,0,0,12-12V48A12,12,0,0,0,96,36Zm4,172a4,4,0,0,1-4,4H56a4,4,0,0,1-4-4V48a4,4,0,0,1,4-4H96a4,4,0,0,1,4,4Z" />
</vector>
""",
    "morphe_vlc_ic_play_player_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/play-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M234.49,111.07,90.41,22.94A20,20,0,0,0,60,39.87V216.13a20,20,0,0,0,30.41,16.93l144.08-88.13a19.82,19.82,0,0,0,0-33.86ZM84,208.85V47.15L216.16,128Z" />
</vector>
""",
    "morphe_vlc_ic_play_player_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Play/SVG/ic_fluent_play_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M7.60846 4.61489C7.1087 4.34296 6.5 4.70472 6.5 5.27368V18.726C6.5 19.2949 7.1087 19.6567 7.60846 19.3848L19.97 12.6586C20.4921 12.3746 20.4921 11.6251 19.97 11.341L7.60846 4.61489ZM5 5.27368C5 3.56682 6.82609 2.48151 8.32538 3.2973L20.687 10.0235C22.2531 10.8756 22.2531 13.124 20.687 13.9762L8.32538 20.7024C6.82609 21.5181 5 20.4328 5 18.726V5.27368Z" />
</vector>
""",
    "morphe_vlc_ic_play_player_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/play-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M112,111V401c0,17.44,17,28.52,31,20.16l247.9-148.37c12.12-7.25,12.12-26.33,0-33.58L143,90.84C129,82.48,112,93.56,112,111Z" />
</vector>
""",
    "morphe_vlc_ic_play_player_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/play.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M232.4,114.49,88.32,26.35a16,16,0,0,0-16.2-.3A15.86,15.86,0,0,0,64,39.87V216.13A15.94,15.94,0,0,0,80,232a16.07,16.07,0,0,0,8.36-2.35L232.4,141.51a15.81,15.81,0,0,0,0-27ZM80,215.94V40l143.83,88Z" />
</vector>
""",
    "morphe_vlc_ic_play_player_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/play-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M231.36,116.19,87.28,28.06a14,14,0,0,0-14.18-.27A13.69,13.69,0,0,0,66,39.87V216.13a13.69,13.69,0,0,0,7.1,12.08,14,14,0,0,0,14.18-.27l144.08-88.13a13.82,13.82,0,0,0,0-23.62Zm-6.26,13.38L81,217.7a2,2,0,0,1-2.06,0,1.78,1.78,0,0,1-1-1.61V39.87a1.78,1.78,0,0,1,1-1.61A2.06,2.06,0,0,1,80,38a2,2,0,0,1,1,.31L225.1,126.43a1.82,1.82,0,0,1,0,3.14Z" />
</vector>
""",
    "morphe_vlc_ic_play_player_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/play-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M230.32,117.9,86.24,29.79a11.91,11.91,0,0,0-12.17-.23A11.71,11.71,0,0,0,68,39.89V216.11a11.71,11.71,0,0,0,6.07,10.33,11.91,11.91,0,0,0,12.17-.23L230.32,138.1a11.82,11.82,0,0,0,0-20.2Zm-4.18,13.37L82.06,219.39a4,4,0,0,1-4.07.07,3.77,3.77,0,0,1-2-3.35V39.89a3.77,3.77,0,0,1,2-3.35,4,4,0,0,1,4.07.07l144.08,88.12a3.8,3.8,0,0,1,0,6.54Z" />
</vector>
""",
    "morphe_vlc_ic_player_audiotrack_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/music-note-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M211.45,52.51l-80-24A12,12,0,0,0,116,40V140.22A52,52,0,1,0,140,184V104.13l64.55,19.36A12,12,0,0,0,220,112V64A12,12,0,0,0,211.45,52.51ZM88,212a28,28,0,1,1,28-28A28,28,0,0,1,88,212ZM196,95.87l-56-16.8V56.13l56,16.8Z" />
</vector>
""",
    "morphe_vlc_ic_player_audiotrack_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Music%20Note%202/SVG/ic_fluent_music_note_2_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M19.6977 2.14829C19.8879 2.28981 20 2.51293 20 2.75001V16.25C20 16.2767 19.9986 16.303 19.9959 16.329C19.9986 16.3856 20 16.4427 20 16.5C20 18.433 18.433 20 16.5 20C14.567 20 13 18.433 13 16.5C13 14.567 14.567 13 16.5 13C17.2436 13 17.9331 13.2319 18.5 13.6273V7.75803L10 10.308V18.25C10 18.2766 9.99861 18.303 9.99589 18.3289C9.99862 18.3856 10 18.4426 10 18.5C10 20.433 8.433 22 6.5 22C4.567 22 3 20.433 3 18.5C3 16.567 4.567 15 6.5 15C7.24362 15 7.93308 15.2319 8.5 15.6273V5.75001C8.5 5.4188 8.71725 5.12681 9.03449 5.03164L19.0345 2.03164C19.2616 1.96351 19.5075 2.00677 19.6977 2.14829ZM10 8.74198L18.5 6.19198V3.75803L10 6.30803V8.74198ZM6.5 16.5C5.39543 16.5 4.5 17.3954 4.5 18.5C4.5 19.6046 5.39543 20.5 6.5 20.5C7.60457 20.5 8.5 19.6046 8.5 18.5C8.5 17.3954 7.60457 16.5 6.5 16.5ZM14.5 16.5C14.5 17.6046 15.3954 18.5 16.5 18.5C17.6046 18.5 18.5 17.6046 18.5 16.5C18.5 15.3954 17.6046 14.5 16.5 14.5C15.3954 14.5 14.5 15.3954 14.5 16.5Z" />
</vector>
""",
    "morphe_vlc_ic_player_audiotrack_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/musical-notes-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M192,218v-6c0-14.84,10-27,24.24-30.59l174.59-46.68A20,20,0,0,1,416,154V176"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M416,295.94v80c0,13.91-8.93,25.59-22,30l-22,8c-25.9,8.72-52-10.42-52-38h0a33.37,33.37,0,0,1,23-32l51-18.15c13.07-4.4,22-15.94,22-29.85V58a10,10,0,0,0-12.6-9.61L204,102a16.48,16.48,0,0,0-12,16v226c0,13.91-8.93,25.6-22,30l-52,18c-13.88,4.68-22,17.22-22,32h0c0,27.58,26.52,46.55,52,38l22-8c13.07-4.4,22-16.08,22-30v-80"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
</vector>
""",
    "morphe_vlc_ic_player_audiotrack_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/music-note.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M210.3,56.34l-80-24A8,8,0,0,0,120,40V148.26A48,48,0,1,0,136,184V98.75l69.7,20.91A8,8,0,0,0,216,112V64A8,8,0,0,0,210.3,56.34ZM88,216a32,32,0,1,1,32-32A32,32,0,0,1,88,216ZM200,101.25l-64-19.2V50.75L200,70Z" />
</vector>
""",
    "morphe_vlc_ic_player_audiotrack_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/music-note-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M209.72,58.25l-80-24A6,6,0,0,0,122,40V153.05A46,46,0,1,0,134,184V96.06l72.28,21.69A6,6,0,0,0,214,112V64A6,6,0,0,0,209.72,58.25ZM88,218a34,34,0,1,1,34-34A34,34,0,0,1,88,218ZM202,103.94l-68-20.4V48.06l68,20.4Z" />
</vector>
""",
    "morphe_vlc_ic_player_audiotrack_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/music-note-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M209.15,60.17l-80-24A4,4,0,0,0,124,40V158.75A44,44,0,1,0,132,184V93.38l74.85,22.45A4,4,0,0,0,212,112V64A4,4,0,0,0,209.15,60.17ZM88,220a36,36,0,1,1,36-36A36,36,0,0,1,88,220ZM204,106.62,132,85V45.38L204,67Z" />
</vector>
""",
    "morphe_vlc_ic_player_forward_10_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/fast-forward-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M246.81,111.29,158.63,55.12A19.91,19.91,0,0,0,128,71.84v30L54.63,55.12A19.91,19.91,0,0,0,24,71.84V184.16a19.93,19.93,0,0,0,30.63,16.72L128,154.15v30a19.93,19.93,0,0,0,30.63,16.72l88.18-56.17a19.79,19.79,0,0,0,0-33.42ZM48,176.64V79.36L124.38,128Zm104,0V79.36L228.38,128Z" />
</vector>
""",
    "morphe_vlc_ic_player_forward_10_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Fast%20Forward/SVG/ic_fluent_fast_forward_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M11.5 5.50289C11.5 4.22384 12.9981 3.5316 13.9722 4.36058L21.3819 10.6668C22.203 11.3656 22.203 12.6334 21.3819 13.3322L13.9721 19.6381C12.9981 20.4671 11.5 19.7748 11.5 18.4958V14.5091L5.47215 19.639C4.4981 20.4679 3 19.7757 3 18.4966V5.50373C3 4.22468 4.49813 3.53244 5.47218 4.36142L11.5 9.49148V5.50289ZM11.5 11.4612L4.5 5.50373V18.4966L11.5 12.5395V11.4612ZM20.4098 11.8091L13 5.50289V18.4958L20.4098 12.1899C20.5271 12.0901 20.5271 11.9089 20.4098 11.8091Z" />
</vector>
""",
    "morphe_vlc_ic_player_forward_10_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/play-forward-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M32,145.52v221c0,13.28,13,21.72,23.63,15.35l188.87-113c9.24-5.53,9.24-20.07,0-25.6l-188.87-113C45,123.8,32,132.24,32,145.52Z" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M260.57,145.52v221c0,13.28,13,21.72,23.63,15.35l188.87-113c9.24-5.53,9.24-20.07,0-25.6l-188.87-113C273.56,123.8,260.57,132.24,260.57,145.52Z" />
</vector>
""",
    "morphe_vlc_ic_player_forward_10_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/fast-forward.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M248.67,114.66,160.48,58.5A15.91,15.91,0,0,0,136,71.84v37.3L56.48,58.5A15.91,15.91,0,0,0,32,71.84V184.16A15.92,15.92,0,0,0,56.48,197.5L136,146.86v37.3a15.92,15.92,0,0,0,24.48,13.34l88.19-56.16a15.8,15.8,0,0,0,0-26.68ZM48,183.94V72.07L135.82,128Zm104,0V72.07L239.82,128Z" />
</vector>
""",
    "morphe_vlc_ic_player_forward_10_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/fast-forward-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M247.59,116.35,159.41,60.18a14,14,0,0,0-14.22-.46A13.83,13.83,0,0,0,138,71.84v41L55.41,60.18a14,14,0,0,0-14.22-.46A13.83,13.83,0,0,0,34,71.84V184.16a13.83,13.83,0,0,0,7.19,12.12,14,14,0,0,0,14.22-.46L138,143.21v40.95a13.83,13.83,0,0,0,7.19,12.12,14,14,0,0,0,14.22-.46l88.18-56.17a13.79,13.79,0,0,0,0-23.3ZM137.15,129.53,49,185.69a1.9,1.9,0,0,1-2,.06,1.73,1.73,0,0,1-1-1.59V71.84a1.73,1.73,0,0,1,1-1.59,2,2,0,0,1,1-.26,1.87,1.87,0,0,1,1,.32l88.19,56.16a1.8,1.8,0,0,1,0,3.06Zm104,0L153,185.69a1.9,1.9,0,0,1-2,.06,1.73,1.73,0,0,1-1-1.59V71.84a1.73,1.73,0,0,1,1-1.59,2,2,0,0,1,1-.26,1.87,1.87,0,0,1,1,.32l88.19,56.16a1.8,1.8,0,0,1,0,3.06Z" />
</vector>
""",
    "morphe_vlc_ic_player_forward_10_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/fast-forward-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M246.52,118,158.33,61.87a12,12,0,0,0-12.18-.39A11.66,11.66,0,0,0,140,71.84v44.59L54.33,61.87a12,12,0,0,0-12.18-.39A11.66,11.66,0,0,0,36,71.84V184.16a11.66,11.66,0,0,0,6.15,10.36,12,12,0,0,0,12.18-.39L140,139.57v44.59a11.66,11.66,0,0,0,6.15,10.36,12,12,0,0,0,12.18-.39L246.52,138a11.81,11.81,0,0,0,0-19.94Zm-108.3,13.19L50,187.38a3.91,3.91,0,0,1-4,.13,3.76,3.76,0,0,1-2-3.35V71.84a3.76,3.76,0,0,1,2-3.35,4,4,0,0,1,1.91-.5,3.94,3.94,0,0,1,2.13.63l88.18,56.16a3.8,3.8,0,0,1,0,6.44Zm104,0L154,187.38a3.91,3.91,0,0,1-4,.13,3.76,3.76,0,0,1-2-3.35V71.84a3.76,3.76,0,0,1,2-3.35,4,4,0,0,1,1.91-.5,3.94,3.94,0,0,1,2.13.63l88.18,56.16a3.8,3.8,0,0,1,0,6.44Z" />
</vector>
""",
    "morphe_vlc_ic_player_more_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/dots-three-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M144,128a16,16,0,1,1-16-16A16,16,0,0,1,144,128ZM60,112a16,16,0,1,0,16,16A16,16,0,0,0,60,112Zm136,0a16,16,0,1,0,16,16A16,16,0,0,0,196,112Z" />
</vector>
""",
    "morphe_vlc_ic_player_more_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/More%20Horizontal/SVG/ic_fluent_more_horizontal_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M7.75 12C7.75 12.9665 6.9665 13.75 6 13.75C5.0335 13.75 4.25 12.9665 4.25 12C4.25 11.0335 5.0335 10.25 6 10.25C6.9665 10.25 7.75 11.0335 7.75 12ZM13.75 12C13.75 12.9665 12.9665 13.75 12 13.75C11.0335 13.75 10.25 12.9665 10.25 12C10.25 11.0335 11.0335 10.25 12 10.25C12.9665 10.25 13.75 11.0335 13.75 12ZM18 13.75C18.9665 13.75 19.75 12.9665 19.75 12C19.75 11.0335 18.9665 10.25 18 10.25C17.0335 10.25 16.25 11.0335 16.25 12C16.25 12.9665 17.0335 13.75 18 13.75Z" />
</vector>
""",
    "morphe_vlc_ic_player_more_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/ellipsis-horizontal-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M224,256 a32,32 0 1,0 64,0 a32,32 0 1,0 -64,0 z" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M384,256 a32,32 0 1,0 64,0 a32,32 0 1,0 -64,0 z" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M64,256 a32,32 0 1,0 64,0 a32,32 0 1,0 -64,0 z" />
</vector>
""",
    "morphe_vlc_ic_player_more_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/dots-three.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M140,128a12,12,0,1,1-12-12A12,12,0,0,1,140,128Zm56-12a12,12,0,1,0,12,12A12,12,0,0,0,196,116ZM60,116a12,12,0,1,0,12,12A12,12,0,0,0,60,116Z" />
</vector>
""",
    "morphe_vlc_ic_player_more_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/dots-three-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M138,128a10,10,0,1,1-10-10A10,10,0,0,1,138,128ZM60,118a10,10,0,1,0,10,10A10,10,0,0,0,60,118Zm136,0a10,10,0,1,0,10,10A10,10,0,0,0,196,118Z" />
</vector>
""",
    "morphe_vlc_ic_player_more_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/dots-three-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M136,128a8,8,0,1,1-8-8A8,8,0,0,1,136,128Zm-76-8a8,8,0,1,0,8,8A8,8,0,0,0,60,120Zm136,0a8,8,0,1,0,8,8A8,8,0,0,0,196,120Z" />
</vector>
""",
    "morphe_vlc_ic_player_next_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/skip-forward-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,28a12,12,0,0,0-12,12v62l-113.45-71A20,20,0,0,0,44,47.88V208.12A20,20,0,0,0,74.55,225L188,154v62a12,12,0,0,0,24,0V40A12,12,0,0,0,200,28ZM68,200.73V55.27L184.3,128Z" />
</vector>
""",
    "morphe_vlc_ic_player_next_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Next/SVG/ic_fluent_next_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M3.00012 4.753C3.00012 3.34519 4.57793 2.51363 5.73928 3.30937L16.2377 10.5028C17.2479 11.1949 17.2531 12.6839 16.2478 13.3831L5.74932 20.6847C4.58899 21.4917 3.00012 20.6613 3.00012 19.248V4.753ZM4.89143 4.54677C4.72552 4.43309 4.50012 4.55189 4.50012 4.753V19.248C4.50012 19.4499 4.72711 19.5685 4.89287 19.4532L15.3913 12.1517C15.5349 12.0518 15.5342 11.8391 15.3899 11.7402L4.89143 4.54677ZM21 3.75C21 3.33579 20.6642 3 20.25 3C19.8358 3 19.5 3.33579 19.5 3.75V20.25C19.5 20.6642 19.8358 21 20.25 21C20.6642 21 21 20.6642 21 20.25V3.75Z" />
</vector>
""",
    "morphe_vlc_ic_player_next_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/play-skip-forward-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M112,111V401c0,17.44,17,28.52,31,20.16l247.9-148.37c12.12-7.25,12.12-26.33,0-33.58L143,90.84C129,82.48,112,93.56,112,111Z" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M400,80 L400,432"
            android:strokeLineCap="round" />
</vector>
""",
    "morphe_vlc_ic_player_next_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/skip-forward.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,32a8,8,0,0,0-8,8v69.23L72.43,34.45A15.95,15.95,0,0,0,48,47.88V208.12a16,16,0,0,0,24.43,13.43L192,146.77V216a8,8,0,0,0,16,0V40A8,8,0,0,0,200,32ZM64,207.93V48.05l127.84,80Z" />
</vector>
""",
    "morphe_vlc_ic_player_next_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/skip-forward-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,34a6,6,0,0,0-6,6v72.84L71.37,36.14a14,14,0,0,0-14.21-.37A13.69,13.69,0,0,0,50,47.88V208.12a13.69,13.69,0,0,0,7.16,12.11,14,14,0,0,0,14.21-.37L194,143.17V216a6,6,0,0,0,12,0V40A6,6,0,0,0,200,34Zm-6.88,95.56L65,209.69a2,2,0,0,1-2,.05,1.79,1.79,0,0,1-1-1.62V47.88a1.79,1.79,0,0,1,1-1.62A2.1,2.1,0,0,1,64,46a2,2,0,0,1,1,.31l128.12,80.13a1.82,1.82,0,0,1,0,3.12Z" />
</vector>
""",
    "morphe_vlc_ic_player_next_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/skip-forward-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M200,36a4,4,0,0,0-4,4v76.44L70.31,37.84a12,12,0,0,0-12.18-.32A11.69,11.69,0,0,0,52,47.88V208.12a11.69,11.69,0,0,0,6.13,10.36,12,12,0,0,0,12.18-.32L196,139.56V216a4,4,0,0,0,8,0V40A4,4,0,0,0,200,36Zm-5.82,95.26L66.06,211.38a4,4,0,0,1-4.06.11,3.8,3.8,0,0,1-2-3.37V47.88a3.8,3.8,0,0,1,2-3.37A4,4,0,0,1,64,44a4,4,0,0,1,2.11.62l128.12,80.12a3.83,3.83,0,0,1,0,6.52Z" />
</vector>
""",
    "morphe_vlc_ic_player_previous_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/skip-back-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M201.75,30.52a20,20,0,0,0-20.3.53L68,102V40a12,12,0,0,0-24,0V216a12,12,0,0,0,24,0V154l113.45,71A20,20,0,0,0,212,208.12V47.88A19.86,19.86,0,0,0,201.75,30.52ZM188,200.73,71.7,128,188,55.27Z" />
</vector>
""",
    "morphe_vlc_ic_player_previous_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Previous/SVG/ic_fluent_previous_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M20.9999 4.753C20.9999 3.34519 19.4221 2.51363 18.2607 3.30937L7.76228 10.5028C6.7521 11.1949 6.74691 12.6839 7.75223 13.3831L18.2507 20.6847C19.411 21.4917 20.9999 20.6613 20.9999 19.248V4.753ZM19.1086 4.54677C19.2745 4.43309 19.4999 4.55189 19.4999 4.753V19.248C19.4999 19.4499 19.2729 19.5685 19.1072 19.4532L8.60869 12.1517C8.46507 12.0518 8.46581 11.8391 8.61013 11.7402L19.1086 4.54677ZM3 3.75C3 3.33579 3.33579 3 3.75 3C4.16421 3 4.5 3.33579 4.5 3.75V20.25C4.5 20.6642 4.16421 21 3.75 21C3.33579 21 3 20.6642 3 20.25V3.75Z" />
</vector>
""",
    "morphe_vlc_ic_player_previous_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/play-skip-back-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M400,111V401c0,17.44-17,28.52-31,20.16L121.09,272.79c-12.12-7.25-12.12-26.33,0-33.58L369,90.84C383,82.48,400,93.56,400,111Z" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M112,80 L112,432"
            android:strokeLineCap="round" />
</vector>
""",
    "morphe_vlc_ic_player_previous_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/skip-back.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M199.81,34a16,16,0,0,0-16.24.43L64,109.23V40a8,8,0,0,0-16,0V216a8,8,0,0,0,16,0V146.77l119.57,74.78A15.95,15.95,0,0,0,208,208.12V47.88A15.86,15.86,0,0,0,199.81,34ZM192,208,64.16,128,192,48.07Z" />
</vector>
""",
    "morphe_vlc_ic_player_previous_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/skip-back-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M198.84,35.77a14,14,0,0,0-14.21.37L62,112.83V40a6,6,0,0,0-12,0V216a6,6,0,0,0,12,0V143.16l122.63,76.7a14,14,0,0,0,14.21.37A13.69,13.69,0,0,0,206,208.12V47.88A13.69,13.69,0,0,0,198.84,35.77ZM194,208.12a1.79,1.79,0,0,1-1,1.62,2,2,0,0,1-2-.05L62.88,129.56a1.82,1.82,0,0,1,0-3.12L191,46.31a2,2,0,0,1,1-.31,2.1,2.1,0,0,1,1,.26,1.79,1.79,0,0,1,1,1.62Z" />
</vector>
""",
    "morphe_vlc_ic_player_previous_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/skip-back-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M197.87,37.52a12,12,0,0,0-12.18.32L60,116.44V40a4,4,0,0,0-8,0V216a4,4,0,0,0,8,0V139.56l125.69,78.6a12,12,0,0,0,12.18.32A11.69,11.69,0,0,0,204,208.12V47.88A11.69,11.69,0,0,0,197.87,37.52ZM196,208.12a3.8,3.8,0,0,1-2,3.37,4,4,0,0,1-4.06-.11L61.82,131.26a3.83,3.83,0,0,1,0-6.52L189.94,44.62a4,4,0,0,1,2.11-.62,4,4,0,0,1,1.95.51,3.8,3.8,0,0,1,2,3.37Z" />
</vector>
""",
    "morphe_vlc_ic_player_ratio_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/corners-out-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M220,48V88a12,12,0,0,1-24,0V60H168a12,12,0,0,1,0-24h40A12,12,0,0,1,220,48ZM88,196H60V168a12,12,0,0,0-24,0v40a12,12,0,0,0,12,12H88a12,12,0,0,0,0-24Zm120-40a12,12,0,0,0-12,12v28H168a12,12,0,0,0,0,24h40a12,12,0,0,0,12-12V168A12,12,0,0,0,208,156ZM88,36H48A12,12,0,0,0,36,48V88a12,12,0,0,0,24,0V60H88a12,12,0,0,0,0-24Z" />
</vector>
""",
    "morphe_vlc_ic_player_ratio_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Full%20Screen%20Maximize/SVG/ic_fluent_full_screen_maximize_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M4.5 5.75C4.5 5.05964 5.05964 4.5 5.75 4.5H7.75C8.16421 4.5 8.5 4.16421 8.5 3.75C8.5 3.33579 8.16421 3 7.75 3H5.75C4.23122 3 3 4.23122 3 5.75V7.75C3 8.16421 3.33579 8.5 3.75 8.5C4.16421 8.5 4.5 8.16421 4.5 7.75V5.75ZM4.5 18.25C4.5 18.9404 5.05964 19.5 5.75 19.5H7.75C8.16421 19.5 8.5 19.8358 8.5 20.25C8.5 20.6642 8.16421 21 7.75 21H5.75C4.23122 21 3 19.7688 3 18.25V16.25C3 15.8358 3.33579 15.5 3.75 15.5C4.16421 15.5 4.5 15.8358 4.5 16.25V18.25ZM18.25 4.5C18.9404 4.5 19.5 5.05964 19.5 5.75V7.75C19.5 8.16421 19.8358 8.5 20.25 8.5C20.6642 8.5 21 8.16421 21 7.75V5.75C21 4.23122 19.7688 3 18.25 3H16.25C15.8358 3 15.5 3.33579 15.5 3.75C15.5 4.16421 15.8358 4.5 16.25 4.5H18.25ZM19.5 18.25C19.5 18.9404 18.9404 19.5 18.25 19.5H16.25C15.8358 19.5 15.5 19.8358 15.5 20.25C15.5 20.6642 15.8358 21 16.25 21H18.25C19.7688 21 21 19.7688 21 18.25V16.25C21 15.8358 20.6642 15.5 20.25 15.5C19.8358 15.5 19.5 15.8358 19.5 16.25V18.25Z" />
</vector>
""",
    "morphe_vlc_ic_player_ratio_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/expand-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M432,320 L432,432 L320,432"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M421.8,421.77 L304,304"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M80,192 L80,80 L192,80"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M90.2,90.23 L208,208"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M320,80 L432,80 L432,192"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M421.77,90.2 L304,208"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M192,432 L80,432 L80,320"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M90.23,421.8 L208,304"
            android:strokeLineCap="round"
            android:strokeLineJoin="round" />
</vector>
""",
    "morphe_vlc_ic_player_ratio_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/corners-out.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M216,48V88a8,8,0,0,1-16,0V56H168a8,8,0,0,1,0-16h40A8,8,0,0,1,216,48ZM88,200H56V168a8,8,0,0,0-16,0v40a8,8,0,0,0,8,8H88a8,8,0,0,0,0-16Zm120-40a8,8,0,0,0-8,8v32H168a8,8,0,0,0,0,16h40a8,8,0,0,0,8-8V168A8,8,0,0,0,208,160ZM88,40H48a8,8,0,0,0-8,8V88a8,8,0,0,0,16,0V56H88a8,8,0,0,0,0-16Z" />
</vector>
""",
    "morphe_vlc_ic_player_ratio_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/corners-out-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M214,48V88a6,6,0,0,1-12,0V54H168a6,6,0,0,1,0-12h40A6,6,0,0,1,214,48ZM88,202H54V168a6,6,0,0,0-12,0v40a6,6,0,0,0,6,6H88a6,6,0,0,0,0-12Zm120-40a6,6,0,0,0-6,6v34H168a6,6,0,0,0,0,12h40a6,6,0,0,0,6-6V168A6,6,0,0,0,208,162ZM88,42H48a6,6,0,0,0-6,6V88a6,6,0,0,0,12,0V54H88a6,6,0,0,0,0-12Z" />
</vector>
""",
    "morphe_vlc_ic_player_ratio_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/corners-out-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M212,48V88a4,4,0,0,1-8,0V52H168a4,4,0,0,1,0-8h40A4,4,0,0,1,212,48ZM88,204H52V168a4,4,0,0,0-8,0v40a4,4,0,0,0,4,4H88a4,4,0,0,0,0-8Zm120-40a4,4,0,0,0-4,4v36H168a4,4,0,0,0,0,8h40a4,4,0,0,0,4-4V168A4,4,0,0,0,208,164ZM88,44H48a4,4,0,0,0-4,4V88a4,4,0,0,0,8,0V52H88a4,4,0,0,0,0-8Z" />
</vector>
""",
    "morphe_vlc_ic_player_rewind_10_bold.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/bold/rewind-bold.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M225.7,54.46a20,20,0,0,0-20.33.66L132,101.85v-30a19.91,19.91,0,0,0-30.63-16.72L13.19,111.29a19.79,19.79,0,0,0,0,33.42l88.18,56.17A19.91,19.91,0,0,0,132,184.16v-30l73.37,46.73A19.91,19.91,0,0,0,236,184.16V71.84A19.84,19.84,0,0,0,225.7,54.46ZM108,176.64,31.63,128,108,79.36Zm104,0L135.63,128,212,79.36Z" />
</vector>
""",
    "morphe_vlc_ic_player_rewind_10_fluent.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/microsoft/fluentui-system-icons/main/assets/Rewind/SVG/ic_fluent_rewind_24_regular.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="24"
    android:viewportHeight="24">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M12.5007 5.50289C12.5007 4.22384 11.0026 3.5316 10.0285 4.36058L2.61872 10.6668C1.79765 11.3656 1.79767 12.6334 2.61875 13.3322L10.0285 19.6381C11.0026 20.4671 12.5007 19.7748 12.5007 18.4958V14.5081L18.5295 19.6387C19.5035 20.4677 21.0016 19.7754 21.0016 18.4964V5.50352C21.0016 4.22446 19.5035 3.53223 18.5295 4.36121L12.5007 9.49209V5.50289ZM12.5007 12.5384V11.4618L19.5016 5.50352V18.4964L12.5007 12.5384ZM3.5909 11.8091L11.0007 5.50289V18.4958L3.5909 12.1899C3.47361 12.0901 3.4736 11.9089 3.5909 11.8091Z" />
</vector>
""",
    "morphe_vlc_ic_player_rewind_10_ionicons.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/ionic-team/ionicons/main/src/svg/play-back-outline.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="512"
    android:viewportHeight="512">
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M480,145.52v221c0,13.28-13,21.72-23.63,15.35L267.5,268.8c-9.24-5.53-9.24-20.07,0-25.6l188.87-113C467,123.8,480,132.24,480,145.52Z" />
        <path
            android:strokeColor="#FFFFFFFF"
            android:strokeWidth="32"
            android:pathData="M251.43,145.52v221c0,13.28-13,21.72-23.63,15.35L38.93,268.8c-9.24-5.53-9.24-20.07,0-25.6l188.87-113C238.44,123.8,251.43,132.24,251.43,145.52Z" />
</vector>
""",
    "morphe_vlc_ic_player_rewind_10_phosphor.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/rewind.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M223.77,58a16,16,0,0,0-16.25.53L128,109.14V71.84A15.91,15.91,0,0,0,103.52,58.5L15.33,114.66a15.8,15.8,0,0,0,0,26.68l88.19,56.16A15.91,15.91,0,0,0,128,184.16v-37.3l79.52,50.64A15.91,15.91,0,0,0,232,184.16V71.84A15.83,15.83,0,0,0,223.77,58ZM112,183.93,24.18,128,112,72.06Zm104,0L128.18,128,216,72.06Z" />
</vector>
""",
    "morphe_vlc_ic_player_rewind_10_phosphor_light.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/light/rewind-light.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M222.81,59.72a14,14,0,0,0-14.22.46L126,112.79V71.84a13.83,13.83,0,0,0-7.19-12.12,14,14,0,0,0-14.22.46L16.41,116.35a13.79,13.79,0,0,0,0,23.3l88.18,56.17a14,14,0,0,0,14.22.46A13.83,13.83,0,0,0,126,184.16V143.21l82.59,52.61a14,14,0,0,0,14.22.46A13.83,13.83,0,0,0,230,184.16V71.84A13.83,13.83,0,0,0,222.81,59.72ZM114,184.16a1.73,1.73,0,0,1-1,1.59,1.9,1.9,0,0,1-2-.06L22.85,129.53a1.8,1.8,0,0,1,0-3.06L111,70.31a1.87,1.87,0,0,1,1-.32,2,2,0,0,1,1,.26,1.73,1.73,0,0,1,1,1.59Zm104,0a1.73,1.73,0,0,1-1,1.59,1.9,1.9,0,0,1-2-.06l-88.19-56.16a1.8,1.8,0,0,1,0-3.06L215,70.31a1.87,1.87,0,0,1,1-.32,2,2,0,0,1,1,.26,1.73,1.73,0,0,1,1,1.59Z" />
</vector>
""",
    "morphe_vlc_ic_player_rewind_10_thin.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/thin/rewind-thin.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="32dp"
    android:height="32dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M221.85,61.48a12,12,0,0,0-12.18.39L124,116.43V71.84a11.66,11.66,0,0,0-6.15-10.36,12,12,0,0,0-12.18.39L17.48,118a11.81,11.81,0,0,0,0,19.94l88.19,56.16a12,12,0,0,0,12.18.39A11.66,11.66,0,0,0,124,184.16V139.57l85.67,54.56a12,12,0,0,0,12.18.39A11.66,11.66,0,0,0,228,184.16V71.84A11.66,11.66,0,0,0,221.85,61.48ZM116,184.16a3.76,3.76,0,0,1-2,3.35,3.91,3.91,0,0,1-4-.13L21.78,131.22a3.8,3.8,0,0,1,0-6.44L110,68.62a3.94,3.94,0,0,1,2.13-.63,4,4,0,0,1,1.91.5,3.76,3.76,0,0,1,2,3.35Zm104,0a3.76,3.76,0,0,1-2,3.35,3.91,3.91,0,0,1-4-.13l-88.18-56.16a3.8,3.8,0,0,1,0-6.44L214,68.62a3.94,3.94,0,0,1,2.13-.63,4,4,0,0,1,1.91.5,3.76,3.76,0,0,1,2,3.35Z" />
</vector>
""",
    "morphe_vlc_ic_settings.xml" to
"""
<!--
    Source: https://raw.githubusercontent.com/phosphor-icons/core/main/assets/regular/sliders-horizontal.svg
    License: MIT (Phosphor Icons / Ionic / Microsoft Fluent UI System Icons).
    Converted to an Android vector drawable for the VLC Morphe icon style patch.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:tint="#FFFFFF"
    android:viewportWidth="256"
    android:viewportHeight="256">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M40,88H73a32,32,0,0,0,62,0h81a8,8,0,0,0,0-16H135a32,32,0,0,0-62,0H40a8,8,0,0,0,0,16Zm64-24A16,16,0,1,1,88,80,16,16,0,0,1,104,64ZM216,168H199a32,32,0,0,0-62,0H40a8,8,0,0,0,0,16h97a32,32,0,0,0,62,0h17a8,8,0,0,0,0-16Zm-48,24a16,16,0,1,1,16-16A16,16,0,0,1,168,192Z" />
</vector>
""",
)
