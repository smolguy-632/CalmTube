package com.github.libretube.ui.preferences

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.Preference
import com.github.libretube.R
import com.github.libretube.constants.PreferenceKeys
import com.github.libretube.helpers.PreferenceHelper
import com.github.libretube.ui.base.BasePreferenceFragment
import com.github.libretube.util.CalmPreferences

class CalmSettings : BasePreferenceFragment() {
    private val pickWallpaper =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            runCatching {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            CalmPreferences.setWallpaperUri(uri.toString())
        }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.calm_settings, rootKey)

        findPreference<Preference>("calm_wallpaper_pick")?.setOnPreferenceClickListener {
            pickWallpaper.launch(arrayOf("image/*"))
            true
        }

        findPreference<Preference>("calm_wallpaper_reset")?.setOnPreferenceClickListener {
            PreferenceHelper.remove(PreferenceKeys.CALM_WALLPAPER_URI)
            true
        }
    }
}
