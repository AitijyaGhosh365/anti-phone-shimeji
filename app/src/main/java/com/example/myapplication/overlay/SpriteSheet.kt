package com.example.myapplication.overlay

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * Loads a horizontal sprite strip from assets and slices it into frames.
 */
class SpriteSheet private constructor(val frames: List<Bitmap>) {

    val frameCount: Int get() = frames.size

    /** Returns a new SpriteSheet with every frame recolored using the swap map. */
    fun recolored(swapMap: Map<Int, Int>): SpriteSheet {
        return SpriteSheet(frames.map { it.recolor(swapMap) })
    }

    companion object {
        /** Load from assets. */
        fun load(context: Context, assetPath: String, frameSize: Int = 32): SpriteSheet {
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val strip = context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: throw IllegalArgumentException("Failed to load sprite: $assetPath")

            val count = strip.width / frameSize
            val frames = (0 until count).map { i ->
                Bitmap.createBitmap(strip, i * frameSize, 0, frameSize, frameSize)
            }
            return SpriteSheet(frames)
        }
    }
}
