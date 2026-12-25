package com.github.libretube.util

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.util.Log
import android.widget.ImageView
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.RgbMatrix
import androidx.media3.exoplayer.ExoPlayer

/**
 * Applies CalmTube's monochrome aesthetic to video playback and thumbnails.
 */
object CalmVideoEffects {
    private const val TAG = "CalmVideoEffects"

    private val grayscaleColorFilter = ColorMatrixColorFilter(
        ColorMatrix().apply { setSaturation(0f) }
    )

    @OptIn(UnstableApi::class)
    private val grayscaleMatrixEffect: Effect = object : RgbMatrix {
        private val matrix = floatArrayOf(
            0.2126f, 0.7152f, 0.0722f, 0f,
            0.2126f, 0.7152f, 0.0722f, 0f,
            0.2126f, 0.7152f, 0.0722f, 0f,
            0f, 0f, 0f, 1f
        )

        override fun getMatrix(presentationTimeUs: Long, useHdr: Boolean): FloatArray = matrix
    }

    /**
     * Media3 applies GL effects to decoded video frames before they reach the
     * display surface, so this works with both SurfaceView and TextureView.
     */
    @OptIn(UnstableApi::class)
    fun applyToPlayer(player: ExoPlayer) {
        runCatching {
            player.setVideoEffects(
                if (CalmPreferences.grayscaleVideos) listOf(grayscaleMatrixEffect) else emptyList()
            )
        }.onFailure { error ->
            Log.w(TAG, "Unable to apply grayscale video effect", error)
        }
    }

    fun applyToImageView(imageView: ImageView) {
        imageView.colorFilter = if (CalmPreferences.grayscaleVideos) grayscaleColorFilter else null
    }
}
