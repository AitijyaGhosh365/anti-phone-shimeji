package com.example.myapplication.data.billing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Single source of truth for Pro status and owned packs.
 *
 * Dummy implementation — replace the body of purchase()/restore()
 * with RevenueCat calls when ready.
 */
object ProManager {

    private val _isPro = MutableStateFlow(false)
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    private val _ownedPacks = MutableStateFlow<Set<String>>(emptySet())
    val ownedPacks: StateFlow<Set<String>> = _ownedPacks.asStateFlow()

    /** Dummy purchase — immediately grants Pro. Replace with RevenueCat. */
    fun purchasePro() {
        // TODO: RevenueCat — Purchases.sharedInstance.purchase(activity, package)
        _isPro.value = true
    }

    /** Dummy restore — does nothing for now. Replace with RevenueCat. */
    fun restorePurchases() {
        // TODO: RevenueCat — Purchases.sharedInstance.restorePurchases()
    }

    /** Dummy seasonal pack purchase. */
    fun purchasePack(packId: String) {
        // TODO: RevenueCat
        _ownedPacks.value = _ownedPacks.value + packId
    }

    /** Check if a specific pack is owned. */
    fun ownsPack(packId: String): Boolean = packId in _ownedPacks.value

    // ── Pack IDs ─────────────────────────────────────────────────────────────

    const val PACK_HALLOWEEN = "pack_halloween"
    const val PACK_WINTER = "pack_winter"
    const val PACK_SPRING = "pack_spring"

    // ── Prices (display only — real prices come from RevenueCat/Play) ────────

    const val PRICE_PRO = "$3.99"
    const val PRICE_PACK = "$0.99"
    const val PRICE_SUPPORTER = "$9.99"
}
