package com.github.libretube.util

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.util.Log
import android.widget.ImageView
import androidx.media3.common.Effect
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.effect.HslAdjustment

/**
 * Applies CalmTube's monochrome aesthetic to video playback and thumbnails.
 */
object CalmVideoEffects {
    private const val TAG = "CalmVideoEffects"

    private val grayscaleColorFilter = ColorMatrixColorFilter(
        ColorMatrix().apply { setSaturation(0f) }
    )

    /**
     * Media3 applies GL effects to decoded video frames before they reach the
     * display surface, so this works with both SurfaceView and TextureView.
     */
    @OptIn(UnstableApi::class)
    fun applyToPlayer(player: ExoPlayer) {
        runCatching {
            player.setVideoEffects(
                if (CalmPreferences.grayscaleVideos) {
                    listOf<Effect>(HslAdjustment.Builder().adjustSaturation(-1f).build())
                } else {
                    emptyList()
                }
            )
        }.onFailure { error ->
            Log.w(TAG, "Unable to apply grayscale video effect", error)
        }
    }

    fun applyToImageView(imageView: ImageView) {
        imageView.colorFilter = if (CalmPreferences.grayscaleVideos) grayscaleColorFilter else null
    }
}
