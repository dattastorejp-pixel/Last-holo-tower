package com.example.data

/**
 * Holo-Siege Unit Tags - 17 selectable groups that determine item shop eligibility.
 * Each tag owns a separate item pool containing all 5 rarities.
 */
enum class UnitTag(val code: String, val displayName: String, val group: String) {
  JP_GEN0("JP: Gen 0", "JP Gen 0", "JP"),
  JP_GEN1("JP: Gen 1", "JP Gen 1", "JP"),
  JP_GEN2("JP: Gen 2", "JP Gen 2", "JP"),
  JP_GEN3("JP: Gen 3", "JP Gen 3", "JP"),
  JP_GEN4("JP: Gen 4", "JP Gen 4", "JP"),
  JP_GEN5("JP: Gen 5", "JP Gen 5", "JP"),
  JP_GEN6("JP: Gen 6", "JP Gen 6", "JP"),
  JP_GAMERS("JP: GAMERS", "JP Gamers", "JP"),
  DEV_IS_RG("DEV_IS: RG", "ReGLOSS", "DEV_IS"),
  DEV_IS_FG("DEV_IS: FG", "FLOW GLOW", "DEV_IS"),
  EN_GEN1("EN: Gen 1", "EN Gen 1 (Myth)", "EN"),
  EN_GEN2("EN: Gen 2", "EN Gen 2 (Council)", "EN"),
  EN_GEN3("EN: Gen 3", "EN Gen 3 (Promise)", "EN"),
  EN_GEN4("EN: Gen 4", "EN Gen 4 (Advent)", "EN"),
  ID_GEN1("ID: Gen 1", "ID Gen 1", "ID"),
  ID_GEN2("ID: Gen 2", "ID Gen 2", "ID"),
  ID_GEN3("ID: Gen 3", "ID Gen 3", "ID"),
}

object UnitTagCatalog {
  val allTags: List<UnitTag> = UnitTag.values().toList()

  val tagsByGroup: Map<String, List<UnitTag>> = allTags.groupBy { it.group }

  val minTags: Int = 10
  val maxTags: Int = 17

  /**
   * Map legacy CSV tag strings to UnitTag enum values.
   */
  fun fromLegacyTag(legacyTag: String): UnitTag? {
    return when (legacyTag) {
      "JP GEN0" -> UnitTag.JP_GEN0
      "JP GEN1" -> UnitTag.JP_GEN1
      "JP GEN2" -> UnitTag.JP_GEN2
      "JP GEN3" -> UnitTag.JP_GEN3
      "JP GEN4" -> UnitTag.JP_GEN4
      "JP GEN5" -> UnitTag.JP_GEN5
      "JP GAMERS" -> UnitTag.JP_GAMERS
      "JP holoX" -> UnitTag.JP_GEN6  // Map holoX to Gen 6 as closest equivalent
      "ReGLOSS" -> UnitTag.DEV_IS_RG
      "FLOW GLOW" -> UnitTag.DEV_IS_FG
      "EN" -> UnitTag.EN_GEN1  // Legacy EN maps to Gen 1
      "ID" -> UnitTag.ID_GEN1  // Legacy ID maps to Gen 1
      "ASOBI MAWARITAI" -> null  // No direct equivalent
      else -> null
    }
  }

  /**
   * Get UnitTag code for legacy tag string.
   */
  fun legacyTagToCode(legacyTag: String): String? {
    return fromLegacyTag(legacyTag)?.code
  }
}
