package com.github.libretube.ui.preferences

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.Preference
import com.github.libretube.R
import com.github.libretube.constants.PreferenceKeys
import com.github.libretube.helpers.PreferenceHelper
import com.github.libretube.ui.base.BasePreferenceFragment
import com.github.libretube.util.CalmPreferences
import java.io.File

class CalmSettings : BasePreferenceFragment() {
    private val pickWallpaper =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            val stored = persistWallpaper(uri)
            if (stored != null) {
                CalmPreferences.setWallpaperUri(stored)
            }
        }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.calm_settings, rootKey)

        findPreference<Preference>("calm_wallpaper_pick")?.setOnPreferenceClickListener {
            pickWallpaper.launch(
                arrayOf("image/*", "image/jpeg", "image/png", "image/webp", "image/gif", "image/bmp")
            )
            true
        }

        findPreference<Preference>("calm_wallpaper_reset")?.setOnPreferenceClickListener {
            PreferenceHelper.remove(PreferenceKeys.CALM_WALLPAPER_URI)
            runCatching { File(requireContext().filesDir, "calm/wallpaper").delete() }
            true
        }
    }

    /**
     * Copy the picked image into app-private storage so it remains readable
     * across restarts (content URI grants are often not persistable).
     */
    private fun persistWallpaper(source: Uri): String? {
        return runCatching {
            val dir = File(requireContext().filesDir, "calm").apply { mkdirs() }
            val outFile = File(dir, "wallpaper")
            requireContext().contentResolver.openInputStream(source)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            outFile.absolutePath
        }.getOrNull()
    }
}
