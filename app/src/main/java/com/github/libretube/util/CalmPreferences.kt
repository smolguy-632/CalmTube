package com.github.libretube.util

import com.github.libretube.api.obj.Streams
import com.github.libretube.constants.PreferenceKeys
import com.github.libretube.helpers.PreferenceHelper

/**
 * CalmTube specific settings and constants.
 *
 * Everything is opt-out: the calm experience is enabled by default, and users can
 * still fine-tune individual behaviours from Settings -> CalmTube.
 */
object CalmPreferences {
    /** Slower, less frantic default speed for short-form videos. */
    const val SHORTS_PLAYBACK_SPEED = 0.85f

    /** Mute the last few seconds of a short, where phonk stingers usually hit. */
    const val SHORTS_END_MUTE_WINDOW_MS = 3_000L

    val hideAiVideos: Boolean
        get() = PreferenceHelper.getBoolean(PreferenceKeys.HIDE_AI_VIDEOS, true)

    val hideBrainrot: Boolean
        get() = PreferenceHelper.getBoolean(PreferenceKeys.HIDE_BRAINROT, true)

    val grayscaleVideos: Boolean
        get() = PreferenceHelper.getBoolean(PreferenceKeys.GRAYSCALE_VIDEOS, true)

    val calmShorts: Boolean
        get() = PreferenceHelper.getBoolean(PreferenceKeys.CALM_SHORTS, true)

    val silencePhonkShorts: Boolean
        get() = PreferenceHelper.getBoolean(PreferenceKeys.SILENCE_PHONK_SHORTS, true)

    val muteShortEnd: Boolean
        get() = PreferenceHelper.getBoolean(PreferenceKeys.MUTE_SHORT_END, true)

    /** Comma separated terms or channel names supplied by the user. */
    val customBlockedTerms: List<String>
        get() = PreferenceHelper.getString(PreferenceKeys.CALM_BLOCKED_TERMS, "")
            .split(',')
            .map { it.trim().lowercase() }
            .filter { it.length >= 2 }

    val wallpaperUri: String
        get() = PreferenceHelper.getString(PreferenceKeys.CALM_WALLPAPER_URI, "")

    fun setWallpaperUri(uri: String?) {
        PreferenceHelper.putString(PreferenceKeys.CALM_WALLPAPER_URI, uri.orEmpty())
    }

    /**
     * Detects phonk / high-energy trend music from metadata.
     * If the title contains "phonk" (any casing), it's treated as phonk and must
     * never be audible. Audio content itself is not analysed on-device.
     */
    fun isPhonkShort(streams: Streams): Boolean {
        val title = streams.title.orEmpty()
        if (PHONK_TITLE.containsMatchIn(title)) return true

        if (!calmShorts || !silencePhonkShorts) return false
        val text = listOfNotNull(
            streams.title,
            streams.description,
            streams.uploader
        ).plus(streams.tags).joinToString(" ").lowercase()

        return PHONK_PATTERNS.any { it.containsMatchIn(text) }
    }

    private val PHONK_TITLE = Regex("""\bphonk\b""", RegexOption.IGNORE_CASE)

    private val PHONK_PATTERNS = listOf(
        Regex("""\bphonk\b"""),
        Regex("""\bdrift\s*phonk\b"""),
        Regex("""\bcowbell\b"""),
        Regex("""\bbrazilian\s*phonk\b"""),
        Regex("""\bphonk\s*(mix|edit|remix|music|song|trend)\b"""),
        Regex("""#phonk\b"""),
    )
}
