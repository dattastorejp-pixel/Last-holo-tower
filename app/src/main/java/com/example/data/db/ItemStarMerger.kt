package com.example.data.db

/**
 * Applies automatic duplicate fusion to the run inventory.
 *
 * Two matching copies at the same star tier become one copy at the next tier.
 * The catalogue is authoritative for the upgraded item's stats and ability.
 */
object ItemStarMerger {

  data class Result(
    val towerSlots: List<OwnedItem?>,
    val benchSlots: List<OwnedItem?>,
    val merges: Int,
  )

  fun addAndMerge(
    towerSlots: List<OwnedItem?>,
    benchSlots: List<OwnedItem?>,
    incoming: OwnedItem,
    catalogue: List<GameItemEntity>,
  ): Result? {
    val capacity = towerSlots.size + benchSlots.size
    val inventory = (towerSlots + benchSlots).toMutableList()
    val emptyIndex = inventory.indexOfFirst { it == null }

    // A temporary extra slot allows a purchase to merge even when storage is full.
    if (emptyIndex >= 0) {
      inventory[emptyIndex] = incoming
    } else {
      inventory.add(incoming)
    }

    var mergeCount = 0
    while (true) {
      var merged = false
      for (firstIndex in inventory.indices) {
        val first = inventory[firstIndex] ?: continue
        if (first.entity.starTier >= MAX_STAR_TIER) continue

        for (secondIndex in firstIndex + 1 until inventory.size) {
          val second = inventory[secondIndex] ?: continue
          if (first.entity.starTier != second.entity.starTier) continue
          if (!sameFamily(first.entity, second.entity)) continue

          val upgradedEntity = catalogue.firstOrNull { candidate ->
            candidate.starTier == first.entity.starTier + 1 &&
              sameFamily(first.entity, candidate)
          } ?: continue

          inventory[firstIndex] = first.copy(
            entity = upgradedEntity,
            purchasePrice = first.purchasePrice + second.purchasePrice,
          )
          inventory[secondIndex] = null
          mergeCount++
          merged = true
          break
        }
        if (merged) break
      }
      if (!merged) break
    }

    if (inventory.count { it != null } > capacity) return null

    // If a temporary slot was used, a successful merge must have emptied it.
    while (inventory.size > capacity && inventory.lastOrNull() == null) {
      inventory.removeAt(inventory.lastIndex)
    }
    if (inventory.size > capacity) return null
    while (inventory.size < capacity) inventory.add(null)

    return Result(
      towerSlots = inventory.take(towerSlots.size),
      benchSlots = inventory.drop(towerSlots.size).take(benchSlots.size),
      merges = mergeCount,
    )
  }

  private fun sameFamily(first: GameItemEntity, second: GameItemEntity): Boolean =
    first.drawableKey == second.drawableKey &&
      first.packId == second.packId &&
      first.secondaryPackId == second.secondaryPackId &&
      first.itemType == second.itemType

  private const val MAX_STAR_TIER = 2
}
