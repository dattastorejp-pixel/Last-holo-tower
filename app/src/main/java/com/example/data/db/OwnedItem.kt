package com.example.data.db

/**
 * An owned item instance with its actual purchase price.
 * Required for Holo-Siege sell refund: ceil(purchasePrice * 0.60)
 */
data class OwnedItem(
    val entity: GameItemEntity,
    val purchasePrice: Int,
)
