package com.example.myapplication.overlay

import android.graphics.Bitmap
import android.graphics.Color

/**
 * Defines the color swap map for a cat breed.
 * Only the 4 fur colors are swapped — outline, nose, eyes, mouth stay the same.
 */
data class CatPalette(
    val breedName: String,
    val body: Int,
    val shadow: Int,
    val highlight: Int,
    val muzzle: Int,
    /** Optional outline override (for light-colored breeds like Persian) */
    val outline: Int? = null,
    /** Optional nose override */
    val nose: Int? = null,
) {
    companion object {
        // Original orange tabby colors (source)
        val SRC_BODY      = Color.rgb(171, 87, 44)
        val SRC_SHADOW    = Color.rgb(143, 54, 34)
        val SRC_HIGHLIGHT = Color.rgb(204, 127, 63)
        val SRC_MUZZLE    = Color.rgb(194, 177, 169)
        val SRC_OUTLINE   = Color.rgb(18, 14, 20)
        val SRC_NOSE      = Color.rgb(202, 113, 159)

        // ── Breed definitions ────────────────────────────────────────

        val ORANGE_TABBY = CatPalette(
            breedName = "Orange Tabby",
            body = SRC_BODY, shadow = SRC_SHADOW,
            highlight = SRC_HIGHLIGHT, muzzle = SRC_MUZZLE,
        )

        val TUXEDO = CatPalette(
            breedName = "Tuxedo",
            body = Color.rgb(61, 61, 61),
            shadow = Color.rgb(37, 37, 37),
            highlight = Color.rgb(90, 90, 90),
            muzzle = Color.rgb(224, 224, 224),
        )

        val RUSSIAN_BLUE = CatPalette(
            breedName = "Russian Blue",
            body = Color.rgb(107, 123, 141),
            shadow = Color.rgb(77, 93, 109),
            highlight = Color.rgb(143, 160, 176),
            muzzle = Color.rgb(208, 212, 216),
        )

        val CALICO = CatPalette(
            breedName = "Calico",
            body = Color.rgb(212, 160, 72),
            shadow = Color.rgb(176, 120, 48),
            highlight = Color.rgb(232, 192, 112),
            muzzle = Color.rgb(240, 232, 224),
        )

        val SIAMESE = CatPalette(
            breedName = "Siamese",
            body = Color.rgb(200, 184, 160),
            shadow = Color.rgb(139, 115, 85),
            highlight = Color.rgb(221, 208, 184),
            muzzle = Color.rgb(245, 240, 232),
        )

        val BLACK_CAT = CatPalette(
            breedName = "Black Cat",
            body = Color.rgb(42, 42, 46),
            shadow = Color.rgb(24, 24, 24),
            highlight = Color.rgb(64, 64, 72),
            muzzle = Color.rgb(85, 85, 96),
            nose = Color.rgb(51, 51, 51),
        )

        val SCOTTISH_FOLD = CatPalette(
            breedName = "Scottish Fold",
            body = Color.rgb(122, 122, 122),
            shadow = Color.rgb(85, 85, 85),
            highlight = Color.rgb(154, 154, 154),
            muzzle = Color.rgb(216, 216, 216),
        )

        val MAINE_COON = CatPalette(
            breedName = "Maine Coon",
            body = Color.rgb(139, 101, 64),
            shadow = Color.rgb(107, 69, 40),
            highlight = Color.rgb(168, 133, 96),
            muzzle = Color.rgb(216, 204, 192),
        )

        val BENGAL = CatPalette(
            breedName = "Bengal",
            body = Color.rgb(200, 133, 64),
            shadow = Color.rgb(139, 85, 32),
            highlight = Color.rgb(224, 168, 96),
            muzzle = Color.rgb(232, 221, 208),
        )

        val PERSIAN = CatPalette(
            breedName = "Persian",
            body = Color.rgb(224, 224, 224),
            shadow = Color.rgb(192, 192, 192),
            highlight = Color.rgb(240, 240, 240),
            muzzle = Color.rgb(250, 250, 250),
            // outline = Color.rgb(96, 96, 96),
        )

        val RAGDOLL = CatPalette(
            breedName = "Ragdoll",
            body = Color.rgb(176, 168, 192),
            shadow = Color.rgb(136, 120, 152),
            highlight = Color.rgb(200, 192, 216),
            muzzle = Color.rgb(232, 228, 240),
        )

        val SPHINX = CatPalette(
            breedName = "Sphinx",
            body = Color.rgb(200, 160, 144),
            shadow = Color.rgb(160, 120, 104),
            highlight = Color.rgb(216, 184, 168),
            muzzle = Color.rgb(232, 216, 208),
        )

        val GOLDEN = CatPalette(
            breedName = "Golden Cat",
            body = Color.rgb(212, 168, 48),
            shadow = Color.rgb(176, 136, 32),
            highlight = Color.rgb(232, 200, 72),
            muzzle = Color.rgb(240, 232, 192),
            // outline = Color.rgb(107, 90, 16),
        )

        /** All breeds in display order */
        val ALL_BREEDS = listOf(
            ORANGE_TABBY, TUXEDO, CALICO, RUSSIAN_BLUE,
            SIAMESE, BLACK_CAT, SCOTTISH_FOLD, MAINE_COON,
            BENGAL, PERSIAN, RAGDOLL, SPHINX, GOLDEN,
        )
    }

    /** Build the pixel-swap map: source ARGB → target ARGB */
    fun buildSwapMap(): Map<Int, Int> {
        val map = mutableMapOf<Int, Int>()
        map[SRC_BODY] = body
        map[SRC_SHADOW] = shadow
        map[SRC_HIGHLIGHT] = highlight
        map[SRC_MUZZLE] = muzzle
        outline?.let { map[SRC_OUTLINE] = it }
        nose?.let { map[SRC_NOSE] = it }
        return map
    }
}

/** Apply a palette swap to a Bitmap. Returns a new Bitmap (original is untouched). */
fun Bitmap.recolor(swapMap: Map<Int, Int>): Bitmap {
    val w = width
    val h = height
    val pixels = IntArray(w * h)
    getPixels(pixels, 0, w, 0, 0, w, h)

    for (i in pixels.indices) {
        val px = pixels[i]
        if (px ushr 24 == 0) continue // transparent
        // Compare ignoring alpha (source sprites are fully opaque where colored)
        val rgb = px or (0xFF shl 24) // force full alpha for lookup
        swapMap[rgb]?.let { newRgb ->
            // Keep original alpha, replace RGB
            pixels[i] = (px and (0xFF shl 24)) or (newRgb and 0x00FFFFFF)
        }
    }

    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}
