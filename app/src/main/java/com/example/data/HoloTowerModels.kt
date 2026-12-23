package com.example.data

import androidx.compose.ui.graphics.Color

enum class ServerRegion(val code: String, val pingMs: Int) {
  JP_EN("JP/EN", 24),
  US_EU("US/EU", 42),
  SEA_ID("SEA/ID", 31),
  GLOBAL("GLOBAL", 58),
}

enum class MatchMode(val title: String) {
  CASUAL("Casual"),
  RANKED("Ranked"),
}

enum class CollectionTab(val title: String) {
  ITEMS("Items"),
  PERKS("Perks"),
  TOWERS("Towers"),
  TITLES("Titles"),
}

enum class ItemRarityTier(val stars: Int, val label: String, val color: Color) {
  COMMON(1, "★", Color(0xFF94A3B8)),
  UNCOMMON(2, "★★", Color(0xFF4ADE80)),
  RARE(3, "★★★", Color(0xFF60A5FA)),
  EPIC(4, "★★★★", Color(0xFFC084FC)),
  LEGENDARY(5, "★★★★★", Color(0xFFFACC15)),
  // Legacy values remain readable for already-authored catalogue entries during migration.
  ONE_SILVER(1, "★", Color(0xFF94A3B8)),
  ONE_GOLD(1, "★", Color(0xFFFACC15)),
  TWO_PURPLE(2, "★★", Color(0xFFC084FC)),
  THREE_CRIMSON(3, "★★★", Color(0xFFFB7185)),
}

data class OshiCrestPreset(
  val id: String,
  val handle: String,
  val unitTitle: String,
  val rankTitle: String,
  val primaryColor: Color,
  val accentColor: Color,
  val emblemGlyph: String,
)

data class HoloPack(
  val id: String,
  val name: String,
  val accentColor: Color,
)

object HoloPackCatalog {
  const val MAX_SELECTED_PACKS = 8

  val packs: List<HoloPack> = listOf(
    HoloPack("gen0", "Gen0", Color(0xFF27C7FF)),
    HoloPack("gen1", "Gen1", Color(0xFF60A5FA)),
    HoloPack("gen2", "Gen2", Color(0xFFA78BFA)),
    HoloPack("gamer", "Gamer", Color(0xFF34D399)),
    HoloPack("gen3", "Gen3", Color(0xFFFBBF24)),
    HoloPack("gen4", "Gen4", Color(0xFFF472B6)),
    HoloPack("gen5", "Gen5", Color(0xFF38BDF8)),
    HoloPack("holox", "holoX", Color(0xFFC084FC)),
    HoloPack("area15", "Area15", Color(0xFFFB7185)),
    HoloPack("holoro", "Holoro", Color(0xFFF87171)),
    HoloPack("holoh3ro", "HoloH3ro", Color(0xFF2DD4BF)),
    HoloPack("myth", "Myth", Color(0xFF38BDF8)),
    HoloPack("council", "Council", Color(0xFFFACC15)),
    HoloPack("promise", "Promise", Color(0xFFEC4899)),
    HoloPack("advent", "Advent", Color(0xFF818CF8)),
    HoloPack("justice", "Justice", Color(0xFFEF4444)),
    HoloPack("regions", "Regions", Color(0xFF4ADE80)),
    HoloPack("flow_glow", "Flow Glow", Color(0xFFE879F9)),
    HoloPack("asobi_mawari_tai", "Asobi-Mawari-Tai", Color(0xFFFB923C)),
    HoloPack("alum", "Alum", Color(0xFF94A3B8)),
  )
}
