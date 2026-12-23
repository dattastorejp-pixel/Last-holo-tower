package com.example.data

import kotlin.random.Random

enum class PerkRarity(val label: String, val colorHex: Long) {
  COMMON("Common", 0xFF94A3B8),
  RARE("Rare", 0xFF38BDF8),
  EPIC("Epic", 0xFFC084FC),
  LEGEND("Legend", 0xFFF59E0B),
}

data class TowerPerk(
  val id: String,
  val name: String,
  val rarity: PerkRarity,
  val icon: String,
  val description: String,
  val bonusHp: Int = 0,
  val bonusGold: Int = 0,
  val bonusLuckPercent: Int = 0,
)

object TowerPerkCatalog {
  val allPerks: List<TowerPerk> = listOf(
    TowerPerk(
      id = "perk_iron_foundation",
      name = "Iron Foundation",
      rarity = PerkRarity.COMMON,
      icon = "🛡️",
      description = "Reinforces your tower frame with +120 Max HP.",
      bonusHp = 120,
    ),
    TowerPerk(
      id = "perk_merchant_favor",
      name = "Merchant's Favor",
      rarity = PerkRarity.COMMON,
      icon = "🪙",
      description = "Grants +15 Gold immediately for extra shop flexibility.",
      bonusGold = 15,
    ),
    TowerPerk(
      id = "perk_lucky_charm",
      name = "Idol Lucky Charm",
      rarity = PerkRarity.RARE,
      icon = "🍀",
      description = "Increases Legendary shop odds by +4%.",
      bonusLuckPercent = 4,
    ),
    TowerPerk(
      id = "perk_stage_spotlight",
      name = "Stage Spotlight",
      rarity = PerkRarity.RARE,
      icon = "✨",
      description = "Boosts tower morale with +200 Max HP and +10 Gold.",
      bonusHp = 200,
      bonusGold = 10,
    ),
    TowerPerk(
      id = "perk_golden_encore",
      name = "Golden Encore",
      rarity = PerkRarity.EPIC,
      icon = "👑",
      description = "Grants +30 Gold and +3% Legendary shop odds.",
      bonusGold = 30,
      bonusLuckPercent = 3,
    ),
    TowerPerk(
      id = "perk_aegis_protocol",
      name = "Aegis Protocol",
      rarity = PerkRarity.EPIC,
      icon = "💠",
      description = "Fortifies the tower with +320 Max HP.",
      bonusHp = 320,
    ),
    TowerPerk(
      id = "perk_holo_blessing",
      name = "Holo Blessing",
      rarity = PerkRarity.LEGEND,
      icon = "🌟",
      description = "Grants +450 Max HP, +25 Gold, and +6% Legendary odds.",
      bonusHp = 450,
      bonusGold = 25,
      bonusLuckPercent = 6,
    ),
  )

  fun randomPerk(random: Random = Random.Default): TowerPerk {
    return allPerks[random.nextInt(allPerks.size)]
  }
}
