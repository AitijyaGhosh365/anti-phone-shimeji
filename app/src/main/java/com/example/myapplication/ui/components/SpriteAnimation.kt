package com.example.myapplication.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.overlay.CatPalette
import com.example.myapplication.overlay.recolor
import kotlinx.coroutines.delay

/**
 * Composable that loads a horizontal sprite strip from assets and
 * animates through its frames. Optionally recolors using a CatPalette.
 */
@Composable
fun SpriteAnimation(
    assetPath: String,
    frameSize: Int = 32,
    displaySize: Dp = 96.dp,
    fps: Int = 8,
    palette: CatPalette? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val frames = remember(assetPath, palette?.breedName) {
        val raw = loadSpriteFrames(context, assetPath, frameSize)
        if (palette != null && palette !== CatPalette.ORANGE_TABBY) {
            val swapMap = palette.buildSwapMap()
            raw.map { it.recolor(swapMap) }
        } else {
            raw
        }
    }

    if (frames.isEmpty()) return

    var frameIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(assetPath, fps) {
        while (true) {
            delay(1000L / fps)
            frameIndex = (frameIndex + 1) % frames.size
        }
    }

    val paint = remember {
        android.graphics.Paint().apply {
            isFilterBitmap = false
            isAntiAlias = false
        }
    }

    Canvas(modifier = modifier.size(displaySize)) {
        val frame = frames[frameIndex % frames.size]
        val src = android.graphics.Rect(0, 0, frame.width, frame.height)
        val dst = android.graphics.RectF(0f, 0f, size.width, size.height)
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawBitmap(frame, src, dst, paint)
        }
    }
}

private fun loadSpriteFrames(
    context: android.content.Context,
    assetPath: String,
    frameSize: Int
): List<Bitmap> {
    return try {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val strip = context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        } ?: return emptyList()

        val count = strip.width / frameSize
        (0 until count).map { i ->
            Bitmap.createBitmap(strip, i * frameSize, 0, frameSize, frameSize)
        }
    } catch (_: Exception) {
        emptyList()
    }
}
