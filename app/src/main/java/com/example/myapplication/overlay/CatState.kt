package com.example.myapplication.overlay

import kotlin.random.Random

// ── Facing direction ─────────────────────────────────────────────────────────

enum class CatFacing(val key: String) {
    FRONT("front"),
    BACK("back"),
    LEFT("left"),
    RIGHT("right"),
    FRONT_LEFT("front_left"),
    FRONT_RIGHT("front_right"),
    BACK_LEFT("back_left"),
    BACK_RIGHT("back_right");

    /** Fallback directions to try when exact match isn't available */
    val fallbacks: List<CatFacing> by lazy {
        when (this) {
            FRONT -> listOf()
            BACK -> listOf(FRONT)
            LEFT -> listOf(FRONT_LEFT, FRONT)
            RIGHT -> listOf(FRONT_RIGHT, FRONT)
            FRONT_LEFT -> listOf(LEFT, FRONT)
            FRONT_RIGHT -> listOf(RIGHT, FRONT)
            BACK_LEFT -> listOf(LEFT, BACK, FRONT_LEFT, FRONT)
            BACK_RIGHT -> listOf(RIGHT, BACK, FRONT_RIGHT, FRONT)
        }
    }
}

// ── Behavior state ───────────────────────────────────────────────────────────

enum class CatBehavior {
    WALKING,
    IDLE,
    PERFORMING_ACTION,
}

// ── Cat state ────────────────────────────────────────────────────────────────

class CatState(
    var x: Float,
    var y: Float,
    var facing: CatFacing,
    var speed: Float,
    val palette: CatPalette = CatPalette.ORANGE_TABBY,
) {
    var behavior: CatBehavior = CatBehavior.WALKING
    var behaviorTimer: Int = randomWalkTimer()

    var frameIndex: Int = 0
    var frameTicks: Int = 0
    var ticksPerFrame: Int = WALK_TICKS_PER_FRAME

    /** Set when behavior == PERFORMING_ACTION */
    var currentAction: ResolvedAction? = null

    /**
     * Advance the frame animation.
     * Returns true when the animation loops back to frame 0 (one cycle completed).
     */
    fun advanceFrame(frameCount: Int): Boolean {
        if (frameCount <= 1) return false // static sprite, no animation
        frameTicks++
        if (frameTicks >= ticksPerFrame) {
            frameTicks = 0
            frameIndex++
            if (frameIndex >= frameCount) {
                frameIndex = 0
                return true // completed one cycle
            }
        }
        return false
    }

    fun resetAnimation() {
        frameIndex = 0
        frameTicks = 0
    }

    companion object {
        const val WALK_TICKS_PER_FRAME = 8
        const val MIN_WALK_TICKS = 90     // ~1.5s
        const val MAX_WALK_TICKS = 360    // ~6s
        const val IDLE_PAUSE_TICKS = 45   // ~0.75s pause before action
        /** Chance to just resume walking instead of doing an idle action */
        const val WALK_AGAIN_CHANCE = 0.45f

        fun randomWalkTimer(): Int = Random.nextInt(MIN_WALK_TICKS, MAX_WALK_TICKS)
    }

    /** Flip horizontal component for wall bounce */
    fun flipHorizontal() {
        facing = when (facing) {
            CatFacing.LEFT -> CatFacing.RIGHT
            CatFacing.RIGHT -> CatFacing.LEFT
            CatFacing.FRONT_LEFT -> CatFacing.FRONT_RIGHT
            CatFacing.FRONT_RIGHT -> CatFacing.FRONT_LEFT
            CatFacing.BACK_LEFT -> CatFacing.BACK_RIGHT
            CatFacing.BACK_RIGHT -> CatFacing.BACK_LEFT
            else -> facing
        }
    }

    /** Flip vertical component for wall bounce */
    fun flipVertical() {
        facing = when (facing) {
            CatFacing.FRONT -> CatFacing.BACK
            CatFacing.BACK -> CatFacing.FRONT
            CatFacing.FRONT_LEFT -> CatFacing.BACK_LEFT
            CatFacing.FRONT_RIGHT -> CatFacing.BACK_RIGHT
            CatFacing.BACK_LEFT -> CatFacing.FRONT_LEFT
            CatFacing.BACK_RIGHT -> CatFacing.FRONT_RIGHT
            else -> facing
        }
    }
}
