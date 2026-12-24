package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.ItemRarityTier

@Entity(tableName = "items")
data class GameItemEntity(
  @PrimaryKey val id: Int,
  val name: String,
  val drawableKey: String,
  val damage: Int? = null,
  val cooldown: Double? = null,
  val charge: Int? = null,
  val crit: Int? = null,
  val multicast: Int? = null,
  val poison: Int? = null,
  val burn: Int? = null,
  val bleed: Int? = null,
  val shock: Int? = null,
  val shield: Int? = null,
  val heal: Int? = null,
  val lifesteal: Int? = null,
  val tags: String,
  val packId: String,
  val secondaryPackId: String? = null,
  val isAlumni: Boolean = false,
  val itemType: String,
  val cost: Int,
  val ability: String,
  val rarityTierName: String,
  val abilityTrigger: String = "on_activate",
  val abilityDataJson: String = "",
  val critResistance: Int? = null,
  val starTier: Int = 0,

) {
  val rarityTier: ItemRarityTier
    get() = ItemRarityTier.entries.firstOrNull { it.name == rarityTierName }
      ?: ItemRarityTier.ONE_SILVER
}
