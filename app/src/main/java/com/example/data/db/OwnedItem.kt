package com.example.data.db

/**
 * An owned item instance with its purchase price and run-scoped stat modifiers.
 * Temporary bonuses last through the next battle and are then cleared.
 */
data class OwnedItem(
    val entity: GameItemEntity,
    val purchasePrice: Int,
    val permanentBonusStats: Map<String, Double> = emptyMap(),
    val addedItemTypes: List<String> = emptyList(),
    val temporaryBonusStats: Map<String, Double> = emptyMap(),
)
