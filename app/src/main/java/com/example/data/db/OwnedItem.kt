package com.example.data.db

/**
 * An owned item instance with its actual purchase price and permanent bonuses.
 * Required for Holo-Siege sell refund and consumable permanent buffs.
 */
data class OwnedItem(
    val entity: GameItemEntity,
    val purchasePrice: Int,
    val permanentBonusStats: Map<String, Double> = emptyMap(),
    val addedItemTypes: List<String> = emptyList(),
)
