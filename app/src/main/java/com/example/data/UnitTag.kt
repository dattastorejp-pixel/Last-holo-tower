package com.example.data

/**
 * Holo-Siege Unit Tags - 18 selectable groups that determine item shop eligibility.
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
  ASOBI_MAWARITAI("ASOBI: MAWARITAI", "Asobi Mawaritai", "ASOBI"),
}

object UnitTagCatalog {
  val allTags: List<UnitTag> = UnitTag.values().toList()

  val tagsByGroup: Map<String, List<UnitTag>> = allTags.groupBy { it.group }

  val minTags: Int = 10
  val maxTags: Int = 18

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
      "JP holoX" -> UnitTag.JP_GEN6
      "ReGLOSS" -> UnitTag.DEV_IS_RG
      "FLOW GLOW" -> UnitTag.DEV_IS_FG
      "EN" -> UnitTag.EN_GEN1
      "ID" -> UnitTag.ID_GEN1
      "ASOBI MAWARITAI" -> UnitTag.ASOBI_MAWARITAI
      else -> null
    }
  }

  /**
   * Resolve the item's single fixed Unit Tag. Secondary pack metadata is intentionally
   * ignored so a catalogue item can never appear in two selectable Unit Tag pools.
   */
  @Suppress("UNUSED_PARAMETER")
  fun unitTagsForPack(packId: String?, secondaryPackId: String? = null, legacyTag: String = ""): Set<UnitTag> {
    val tags = mutableSetOf<UnitTag>()
    fun mapPack(id: String?) {
      when (id) {
        "gen0" -> tags += UnitTag.JP_GEN0
        "gen1" -> tags += UnitTag.JP_GEN1
        "gen2" -> tags += UnitTag.JP_GEN2
        "gamer" -> tags += UnitTag.JP_GAMERS
        "gen3" -> tags += UnitTag.JP_GEN3
        "gen4" -> tags += UnitTag.JP_GEN4
        "gen5" -> tags += UnitTag.JP_GEN5
        "holox" -> tags += UnitTag.JP_GEN6
        "regions" -> tags += UnitTag.DEV_IS_RG
        "flow_glow" -> tags += UnitTag.DEV_IS_FG
        "myth" -> tags += UnitTag.EN_GEN1
        "council" -> tags += UnitTag.EN_GEN2
        "promise" -> tags += UnitTag.EN_GEN3
        "advent", "justice" -> tags += UnitTag.EN_GEN4
        "area15" -> tags += UnitTag.ID_GEN1
        "holoro" -> tags += UnitTag.ID_GEN2
        "holoh3ro" -> tags += UnitTag.ID_GEN3
      }
    }
    mapPack(packId)
    if (tags.isEmpty()) {
      fromLegacyTag(legacyTag)?.let { tags += it }
    }
    return tags
  }

  /**
   * Get UnitTag code for legacy tag string.
   */
  fun legacyTagToCode(legacyTag: String): String? {
    return fromLegacyTag(legacyTag)?.code
  }
}
