package com.example.myapplication.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

/**
 * Renders animated cat sprites as a screen overlay.
 * Each cat gets a random breed (palette) on spawn, so multiple colors appear on screen.
 */
class CatOverlayView(
    context: Context,
    initialCount: Int,
) : View(context) {

    private val anims = CatAnimations(context)

    /** Display size of each cat in pixels (scaled up from 32px) */
    private val displaySize: Int = (128 * context.resources.displayMetrics.density).toInt()

    private val DIAG = 0.7071f

    private val paint = Paint().apply {
        isFilterBitmap = false
        isAntiAlias = false
    }
    private val srcRect = Rect()
    private val dstRect = RectF()

    private val cats = mutableListOf<CatState>()
    private var screenW = 0
    private var screenH = 0
    private var readyToRender = false
    private var pendingCount = initialCount

    companion object {
        var enableHissOnTap = true
    }

    var onScreenTapped: (() -> Unit)? = null
    private var awaitingWakeTouch = false
    fun isAwaitingWake(): Boolean = awaitingWakeTouch

    // ── Public API ───────────────────────────────────────────────────────────

    fun sleepAllCats() {
        awaitingWakeTouch = true
        cats.forEach { cat ->
            val sleepAction = anims.forceSleep(cat.facing, cat.palette)
            if (sleepAction != null) {
                cat.behavior = CatBehavior.PERFORMING_ACTION
                cat.currentAction = sleepAction
                cat.ticksPerFrame = sleepAction.ticksPerFrame
                cat.behaviorTimer = Int.MAX_VALUE
                cat.resetAnimation()
            }
        }
    }

    fun wakeAllCats() {
        awaitingWakeTouch = false
        cats.forEach { cat ->
            val wakeAction = anims.forceWake(cat.palette)
            if (wakeAction != null) {
                cat.behavior = CatBehavior.PERFORMING_ACTION
                cat.currentAction = wakeAction
                cat.ticksPerFrame = wakeAction.ticksPerFrame
                cat.behaviorTimer = Int.MAX_VALUE
                cat.resetAnimation()
            } else {
                startWalking(cat)
            }
        }
    }

    @Suppress("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (awaitingWakeTouch && event.action == MotionEvent.ACTION_DOWN) {
            onScreenTapped?.invoke()
            return true
        }
        return super.onTouchEvent(event)
    }

    fun triggerHissAll() {
        if (!enableHissOnTap) return
        cats.forEach { cat ->
            val hissAction = anims.forceHiss(cat.palette)
            if (hissAction != null) {
                cat.behavior = CatBehavior.PERFORMING_ACTION
                cat.currentAction = hissAction
                cat.ticksPerFrame = hissAction.ticksPerFrame
                cat.behaviorTimer = Int.MAX_VALUE
                cat.resetAnimation()
            }
        }
    }

    fun setCatCount(count: Int) {
        if (!readyToRender) { pendingCount = count; return }
        when {
            count > cats.size -> repeat(count - cats.size) { spawnCat() }
            count < cats.size -> repeat(cats.size - count) { cats.removeLastOrNull() }
        }
    }

    fun update() {
        if (!readyToRender) return
        cats.forEach { cat ->
            when (cat.behavior) {
                CatBehavior.WALKING -> updateWalking(cat)
                CatBehavior.IDLE -> updateIdle(cat)
                CatBehavior.PERFORMING_ACTION -> updateAction(cat)
            }
        }
        separateCats()
        invalidate()
    }

    // ── FSM updates ──────────────────────────────────────────────────────────

    private fun updateWalking(cat: CatState) {
        val walkSheet = anims.getWalk(cat.facing, cat.palette)
        cat.ticksPerFrame = CatState.WALK_TICKS_PER_FRAME
        cat.advanceFrame(walkSheet.frameCount)

        val spd = cat.speed
        when (cat.facing) {
            CatFacing.RIGHT -> cat.x += spd
            CatFacing.LEFT -> cat.x -= spd
            CatFacing.FRONT -> cat.y += spd
            CatFacing.BACK -> cat.y -= spd
            CatFacing.FRONT_RIGHT -> { cat.x += spd * DIAG; cat.y += spd * DIAG }
            CatFacing.FRONT_LEFT -> { cat.x -= spd * DIAG; cat.y += spd * DIAG }
            CatFacing.BACK_RIGHT -> { cat.x += spd * DIAG; cat.y -= spd * DIAG }
            CatFacing.BACK_LEFT -> { cat.x -= spd * DIAG; cat.y -= spd * DIAG }
        }

        var hitEdge = false
        if (cat.x < -displaySize * 0.25f) { cat.x = -displaySize * 0.25f; hitEdge = true }
        if (cat.x > screenW - displaySize * 0.75f) { cat.x = screenW - displaySize * 0.75f; hitEdge = true }
        if (cat.y < -displaySize * 0.25f) { cat.y = -displaySize * 0.25f; hitEdge = true }
        if (cat.y > screenH - displaySize * 0.75f) { cat.y = screenH - displaySize * 0.75f; hitEdge = true }
        if (hitEdge) {
            val edgeRestTicks = 90 + Random.nextInt(90) // ~1.5-3s rest
            val action = anims.pickAction(cat.facing, cat.palette)
                ?: anims.forceSleep(cat.facing, cat.palette)
            if (action != null) {
                cat.behavior = CatBehavior.PERFORMING_ACTION
                cat.currentAction = action
                cat.ticksPerFrame = action.ticksPerFrame
                cat.behaviorTimer = edgeRestTicks
                cat.resetAnimation()
            } else {
                transitionToIdle(cat)
            }
            return
        }

        cat.behaviorTimer--
        if (cat.behaviorTimer <= 0) {
            cat.behavior = CatBehavior.IDLE
            cat.behaviorTimer = CatState.IDLE_PAUSE_TICKS
            cat.resetAnimation()
        }
    }

    private fun updateIdle(cat: CatState) {
        cat.behaviorTimer--
        if (cat.behaviorTimer <= 0) {
            if (Random.nextFloat() < CatState.WALK_AGAIN_CHANCE) {
                startWalking(cat)
            } else {
                val action = anims.pickAction(cat.facing, cat.palette)
                if (action != null) {
                    cat.behavior = CatBehavior.PERFORMING_ACTION
                    cat.currentAction = action
                    cat.ticksPerFrame = action.ticksPerFrame
                    cat.behaviorTimer = if (action.looping) action.loopTicks else Int.MAX_VALUE
                    cat.resetAnimation()
                } else {
                    startWalking(cat)
                }
            }
        }
    }

    private fun updateAction(cat: CatState) {
        val action = cat.currentAction ?: run { startWalking(cat); return }
        val completed = cat.advanceFrame(action.sheet.frameCount)
        if (action.looping) {
            cat.behaviorTimer--
            if (cat.behaviorTimer <= 0) transitionToIdle(cat)
        } else if (completed) {
            transitionToIdle(cat)
        }
    }

    private fun transitionToIdle(cat: CatState) {
        cat.behavior = CatBehavior.IDLE
        cat.behaviorTimer = CatState.IDLE_PAUSE_TICKS
        cat.currentAction = null
        cat.resetAnimation()
    }

    private fun startWalking(cat: CatState) {
        cat.behavior = CatBehavior.WALKING
        cat.facing = CatFacing.entries.random()
        cat.behaviorTimer = CatState.randomWalkTimer()
        cat.ticksPerFrame = CatState.WALK_TICKS_PER_FRAME
        cat.currentAction = null
        cat.resetAnimation()
    }

    // ── Separation ────────────────────────────────────────────────────────────

    private fun separateCats() {
        val minDist = displaySize * 0.7f
        val half = displaySize * 0.5f
        for (i in cats.indices) {
            for (j in i + 1 until cats.size) {
                val a = cats[i]
                val b = cats[j]
                val dx = (a.x + half) - (b.x + half)
                val dy = (a.y + half) - (b.y + half)
                val distSq = dx * dx + dy * dy
                if (distSq >= minDist * minDist || distSq < 0.001f) continue
                val dist = Math.sqrt(distSq.toDouble()).toFloat()
                val overlap = (minDist - dist) * 0.5f
                val nx = dx / dist
                val ny = dy / dist
                val aMovable = a.behavior != CatBehavior.PERFORMING_ACTION
                val bMovable = b.behavior != CatBehavior.PERFORMING_ACTION
                when {
                    aMovable && bMovable -> {
                        a.x += nx * overlap; a.y += ny * overlap
                        b.x -= nx * overlap; b.y -= ny * overlap
                    }
                    aMovable -> { a.x += nx * overlap * 2f; a.y += ny * overlap * 2f }
                    bMovable -> { b.x -= nx * overlap * 2f; b.y -= ny * overlap * 2f }
                }
            }
        }
    }

    // ── Spawning ─────────────────────────────────────────────────────────────

    private fun spawnCat() {
        val edge = Random.nextInt(4)
        val speed = 2f + Random.nextFloat() * 2f
        val x: Float
        val y: Float
        val facing: CatFacing

        when (edge) {
            0 -> {
                x = Random.nextFloat() * screenW; y = -displaySize.toFloat()
                facing = listOf(CatFacing.FRONT, CatFacing.FRONT_LEFT, CatFacing.FRONT_RIGHT).random()
            }
            1 -> {
                x = Random.nextFloat() * screenW; y = screenH.toFloat()
                facing = listOf(CatFacing.BACK, CatFacing.BACK_LEFT, CatFacing.BACK_RIGHT).random()
            }
            2 -> {
                x = -displaySize.toFloat(); y = Random.nextFloat() * screenH
                facing = listOf(CatFacing.RIGHT, CatFacing.FRONT_RIGHT, CatFacing.BACK_RIGHT).random()
            }
            else -> {
                x = screenW.toFloat(); y = Random.nextFloat() * screenH
                facing = listOf(CatFacing.LEFT, CatFacing.FRONT_LEFT, CatFacing.BACK_LEFT).random()
            }
        }

        // Random breed from all available palettes
        val palette = CatPalette.ALL_BREEDS.random()

        cats.add(CatState(x = x, y = y, facing = facing, speed = speed, palette = palette))
    }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        screenW = w; screenH = h
        readyToRender = true
        cats.clear()
        repeat(pendingCount) { spawnCat() }
    }

    // ── Rendering ────────────────────────────────────────────────────────────

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        cats.forEach { cat ->
            val sheet = when (cat.behavior) {
                CatBehavior.WALKING -> anims.getWalk(cat.facing, cat.palette)
                CatBehavior.IDLE -> anims.getIdle(cat.facing, cat.palette)
                CatBehavior.PERFORMING_ACTION -> cat.currentAction?.sheet
                    ?: anims.getIdle(cat.facing, cat.palette)
            }
            val frame = sheet.frames[cat.frameIndex % sheet.frameCount]
            srcRect.set(0, 0, frame.width, frame.height)
            dstRect.set(cat.x, cat.y, cat.x + displaySize, cat.y + displaySize)
            canvas.drawBitmap(frame, srcRect, dstRect, paint)
        }
    }
}
