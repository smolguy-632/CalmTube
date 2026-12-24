package com.github.libretube.ui.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import coil3.load
import com.github.libretube.R
import com.github.libretube.databinding.FragmentHomeBinding
import com.github.libretube.ui.activities.MainActivity
import com.github.libretube.ui.activities.SettingsActivity
import com.github.libretube.util.CalmPreferences

/**
 * Instead of an endless recommendation feed, the CalmTube home screen shows a
 * quiet wallpaper and a single search bar in the middle.
 *
 * To use a custom wallpaper, pick an image from Settings -> CalmTube (or place
 * your image at app/src/main/res/drawable-nodpi/calm_wallpaper.png before building).
 */
class HomeFragment : Fragment(R.layout.fragment_home) {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val pickWallpaperLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            runCatching {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            CalmPreferences.setWallpaperUri(uri.toString())
            loadWallpaper()
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentHomeBinding.bind(view)
        loadWallpaper()

        binding.calmSearchBar.setOnClickListener {
            (requireActivity() as? MainActivity)?.openSearch()
        }

        binding.calmSettingsButton.setOnClickListener {
            startActivity(
                Intent(requireContext(), SettingsActivity::class.java).apply {
                    putExtra(
                        SettingsActivity.REDIRECT_KEY,
                        SettingsActivity.REDIRECT_TO_CALM_SETTINGS
                    )
                }
            )
        }
    }

    private fun loadWallpaper() {
        val uri = CalmPreferences.wallpaperUri
        if (uri.isBlank()) {
            binding.calmWallpaper.setImageDrawable(
                ContextCompat.getDrawable(requireContext(), R.drawable.calm_wallpaper)
            )
            return
        }

        runCatching {
            binding.calmWallpaper.load(Uri.parse(uri)) {
                error(R.drawable.calm_wallpaper)
                fallback(R.drawable.calm_wallpaper)
            }
        }.onFailure {
            binding.calmWallpaper.setImageResource(R.drawable.calm_wallpaper)
        }
    }

    fun pickWallpaper() {
        pickWallpaperLauncher.launch(arrayOf("image/*"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
