package com.example.myapplication.overlay

import android.content.Context
import kotlin.random.Random

/**
 * Loads base sprite sheets once, then provides recolored lookups per breed.
 * Recolored sheets are cached — each breed's full set is created once on first access.
 */
class CatAnimations(private val context: Context) {

    /** Base (orange tabby) sheets keyed by name (e.g. "walk_front") */
    private val baseSheets = mutableMapOf<String, SpriteSheet>()

    /** Per-breed recolored sheet caches: breedName → (sheetKey → SpriteSheet) */
    private val breedCache = mutableMapOf<String, MutableMap<String, SpriteSheet>>()

    init {
        val files = context.assets.list("sprites") ?: emptyArray()
        for (file in files) {
            if (file.endsWith(".png")) {
                val key = file.removeSuffix(".png")
                baseSheets[key] = SpriteSheet.load(context, "sprites/$file")
            }
        }
    }

    // ── Sheet access (palette-aware) ─────────────────────────────────────────

    /** Get a sheet for a specific breed. Uses cached recolored version. */
    private fun getSheet(key: String, palette: CatPalette): SpriteSheet? {
        // Orange tabby = original, no recolor needed
        if (palette === CatPalette.ORANGE_TABBY) return baseSheets[key]

        val cache = breedCache.getOrPut(palette.breedName) { mutableMapOf() }
        return cache.getOrPut(key) {
            val base = baseSheets[key] ?: return null
            base.recolored(palette.buildSwapMap())
        }
    }

    private fun resolveDirectional(prefix: String, facing: CatFacing, palette: CatPalette): SpriteSheet? {
        getSheet("${prefix}_${facing.key}", palette)?.let { return it }
        for (fb in facing.fallbacks) {
            getSheet("${prefix}_${fb.key}", palette)?.let { return it }
        }
        return null
    }

    // ── Public API ───────────────────────────────────────────────────────────

    fun getWalk(facing: CatFacing, palette: CatPalette = CatPalette.ORANGE_TABBY): SpriteSheet =
        resolveDirectional("walk", facing, palette) ?: getSheet("walk_front", palette)!!

    fun getIdle(facing: CatFacing, palette: CatPalette = CatPalette.ORANGE_TABBY): SpriteSheet =
        resolveDirectional("idle", facing, palette) ?: getSheet("idle_front", palette)!!

    fun forceHiss(palette: CatPalette = CatPalette.ORANGE_TABBY): ResolvedAction? {
        val key = listOf("hiss_left", "hiss_right").random()
        val sheet = getSheet(key, palette) ?: return null
        return ResolvedAction(sheet = sheet, looping = false, loopTicks = 0, ticksPerFrame = 15)
    }

    fun forceSleep(facing: CatFacing, palette: CatPalette = CatPalette.ORANGE_TABBY): ResolvedAction? {
        val sheet = resolveDirectional("sleep", facing, palette)
            ?: baseSheets.keys.firstOrNull { it.startsWith("sleep_") }
                ?.let { getSheet(it, palette) }
            ?: return null
        return ResolvedAction(sheet = sheet, looping = true, loopTicks = Int.MAX_VALUE, ticksPerFrame = 15)
    }

    fun forceWake(palette: CatPalette = CatPalette.ORANGE_TABBY): ResolvedAction? {
        val sheet = getSheet("sit_to_stand", palette) ?: return null
        return ResolvedAction(sheet = sheet, looping = false, loopTicks = 0, ticksPerFrame = 10)
    }

    // ── Idle action definitions ──────────────────────────────────────────────

    private val actionDefs = listOf(
        //                weight  loop   ticks  fps
        ActionDef( 4f,    true,  150,   15, ActionType.Directional("sleep")),   // rare, short nap (~2.5s)
        ActionDef( 6f,    true,  120,   10, ActionType.Directional("drool")),   // ~2s drool
        ActionDef(15f,    false,   0,    8, ActionType.Directional("paw")),     // most common action
        ActionDef(15f,    false,   0,   10, ActionType.RandomKey(listOf("meow_sit_front", "meow_stand_front", "meow_laid_front", "meow_laid2_front"))),
        ActionDef(12f,    false,   0,   10, ActionType.RandomKey(listOf("yawn_sit_front", "yawn_stand_front", "yawn_laid_front", "yawn_laid2_front"))),
        ActionDef(10f,    false,   0,    8, ActionType.RandomKey(listOf("lick_sit_front", "lick_stand_front", "lick_laid_front"))),
        ActionDef( 8f,    false,   0,    6, ActionType.RandomKey(listOf("itch_front"))),
        ActionDef(10f,    false,   0,   15, ActionType.RandomKey(listOf("hiss_left", "hiss_right"))),
    )

    private val totalWeight = actionDefs.sumOf { it.weight.toDouble() }.toFloat()

    fun pickAction(facing: CatFacing, palette: CatPalette = CatPalette.ORANGE_TABBY): ResolvedAction? {
        var roll = Random.nextFloat() * totalWeight
        for (def in actionDefs) {
            roll -= def.weight
            if (roll <= 0f) {
                val sheet = resolveActionSheet(def, facing, palette) ?: continue
                return ResolvedAction(sheet, def.looping, def.loopTicks, def.ticksPerFrame)
            }
        }
        for (def in actionDefs) {
            val sheet = resolveActionSheet(def, facing, palette)
            if (sheet != null) return ResolvedAction(sheet, def.looping, def.loopTicks, def.ticksPerFrame)
        }
        return null
    }

    private fun resolveActionSheet(def: ActionDef, facing: CatFacing, palette: CatPalette): SpriteSheet? {
        return when (def.type) {
            is ActionType.Directional -> resolveDirectional(def.type.prefix, facing, palette)
            is ActionType.RandomKey -> getSheet(def.type.keys.random(), palette)
        }
    }
}

// ── Internal types ───────────────────────────────────────────────────────────

private sealed class ActionType {
    data class Directional(val prefix: String) : ActionType()
    data class RandomKey(val keys: List<String>) : ActionType()
}

private data class ActionDef(
    val weight: Float,
    val looping: Boolean,
    val loopTicks: Int,
    val ticksPerFrame: Int,
    val type: ActionType,
)

data class ResolvedAction(
    val sheet: SpriteSheet,
    val looping: Boolean,
    val loopTicks: Int,
    val ticksPerFrame: Int,
)
