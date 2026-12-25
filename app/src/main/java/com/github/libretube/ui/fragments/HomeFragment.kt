package com.github.libretube.ui.fragments

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import coil3.load
import com.github.libretube.R
import com.github.libretube.databinding.FragmentHomeBinding
import com.github.libretube.ui.activities.MainActivity
import com.github.libretube.util.CalmPreferences
import java.io.File

/**
 * CalmTube home screen: wallpaper + centered search bar only.
 */
class HomeFragment : Fragment(R.layout.fragment_home) {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentHomeBinding.bind(view)
        loadWallpaper()

        binding.calmSearchBar.setOnClickListener {
            (requireActivity() as? MainActivity)?.openSearch()
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-apply in case the wallpaper was changed from Settings.
        loadWallpaper()
    }

    private fun loadWallpaper() {
        val uri = CalmPreferences.wallpaperUri
        if (uri.isBlank()) {
            binding.calmWallpaper.setImageDrawable(
                ContextCompat.getDrawable(requireContext(), R.drawable.calm_wallpaper)
            )
            return
        }

        val model: Any = when {
            uri.startsWith("content://") || uri.startsWith("file://") -> Uri.parse(uri)
            uri.startsWith("/") -> {
                val file = File(uri)
                if (file.exists()) file else Uri.parse(uri)
            }
            else -> Uri.parse(uri)
        }

        runCatching {
            binding.calmWallpaper.load(model) {
                error(R.drawable.calm_wallpaper)
            }
        }.onFailure {
            binding.calmWallpaper.setImageResource(R.drawable.calm_wallpaper)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
