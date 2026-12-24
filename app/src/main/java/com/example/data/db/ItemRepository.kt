package com.example.data.db

import android.content.Context
import com.example.data.ItemRarityTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.ByteArrayInputStream
import android.util.Base64
import java.util.zip.GZIPInputStream

class ItemRepository(
  private val itemDao: ItemDao,
  private val context: Context,
) {
  val allItems: Flow<List<GameItemEntity>> = itemDao.getAllItems()

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    val parsed = parseCsvFromAssets(context)
    if (parsed.isNotEmpty()) {
      itemDao.replaceAll(parsed)
    }
  }

  internal fun parseCsvFromAssets(ctx: Context): List<GameItemEntity> {
    val encoded = ctx.assets.open("item_list.csv.gz.b64").use { stream ->
      BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
    }
    val compressed = Base64.decode(encoded, Base64.DEFAULT)
    val csvText = GZIPInputStream(ByteArrayInputStream(compressed)).use { stream ->
      BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
    }
    return parseCsvText(csvText)
  }

  companion object {
    private val alumniTokens = setOf(
      "Mel", "Rushia", "Coco", "Aqua", "Shion", "Chloe",
      "Fauna", "Mumei", "Gura", "Amelia", "Ao",
    )

    fun parseCsvText(rawCsv: String): List<GameItemEntity> {
      val rows = parseCsvRows(rawCsv.removePrefix("\uFEFF"))
      if (rows.size <= 1) return emptyList()

      return rows.drop(1).mapIndexedNotNull { index, cols ->
        if (cols.isEmpty() || cols[0].isBlank()) return@mapIndexedNotNull null
        val padded = cols + List((23 - cols.size).coerceAtLeast(0)) { "" }

        val name = padded[0].trim()
        val slug = name.lowercase()
          .replace(Regex("[^a-z0-9]+"), "_")
          .trim('_')
        val tags = padded[13].trim()
        val itemType = padded[14].trim().ifEmpty { "Mascot" }
        val cost = parseWholeNumber(padded[15]) ?: 25
        val starTier = padded[22].trim().toIntOrNull()?.coerceIn(0, 2) ?: 0
        val catalogId = padded[21].trim().toIntOrNull()
        val ability = padded[16].replace("\u200B", "").trim()
        val abilityTrigger = padded[17].trim().ifEmpty { "on_activate" }
        val abilityDataJson = padded[18].trim()

        val (packId, secondaryPackId) = resolvePackIds(tags, name)
        val isAlumni = alumniTokens.any { token ->
          name.contains(token, ignoreCase = true)
        }

        val explicitRarity = padded[19].trim()
        val rarity = ItemRarityTier.entries.firstOrNull { it.name.equals(explicitRarity, ignoreCase = true) }
          ?: when {
            cost >= 31 -> ItemRarityTier.THREE_CRIMSON
            cost >= 28 -> ItemRarityTier.TWO_PURPLE
            cost >= 25 -> ItemRarityTier.ONE_GOLD
            else -> ItemRarityTier.ONE_SILVER
          }

        GameItemEntity(
          id = uniqueItemId(catalogId, name, starTier),
          name = name,
          drawableKey = "img_${slug}_placeholder",
          damage = parseWholeNumber(padded[1]),
          cooldown = padded[2].trim().toDoubleOrNull(),
          charge = parseWholeNumber(padded[3]),
          crit = parseWholeNumber(padded[4]),
          multicast = parseWholeNumber(padded[5]),
          poison = parseWholeNumber(padded[6]),
          burn = parseWholeNumber(padded[7]),
          bleed = parseWholeNumber(padded[8]),
          shock = parseWholeNumber(padded[9]),
          shield = parseWholeNumber(padded[10]),
          heal = parseWholeNumber(padded[11]),
          lifesteal = parseWholeNumber(padded[12]),
          tags = tags,
          packId = packId,
          secondaryPackId = secondaryPackId,
          isAlumni = isAlumni,
          itemType = itemType,
          cost = cost,
          ability = ability,
          rarityTierName = rarity.name,
          abilityTrigger = abilityTrigger,
          abilityDataJson = abilityDataJson,
          critResistance = parseWholeNumber(padded[20]),
          starTier = starTier,
        )
      }
    }

    private fun parseWholeNumber(value: String): Int? {
      val text = value.trim()
      return text.toIntOrNull() ?: text.toDoubleOrNull()
        ?.takeIf { it.isFinite() && it % 1.0 == 0.0 && it >= Int.MIN_VALUE && it <= Int.MAX_VALUE }
        ?.toInt()
    }

    private fun uniqueItemId(catalogId: Int?, name: String, starTier: Int): Int {
      val baseId = catalogId ?: stableItemId(name)
      return if (starTier == 0) baseId else stableItemId("$baseId:star:$starTier")
    }

    /**
     * Fallback FNV-1a catalogue key for older/test rows without an explicit Catalog ID.
     * Production catalogue IDs are stored explicitly in item_list.csv.
     */
    private fun stableItemId(name: String): Int {
      var hash = 0x811C9DC5.toInt()
      name.lowercase().forEach { character ->
        hash = (hash xor character.code) * 0x01000193
      }
      return (hash and 0x7FFFFFFF).coerceAtLeast(1)
    }

    private fun resolvePackIds(tags: String, name: String): Pair<String, String?> {
      return when (tags) {
        "JP GEN0" -> "gen0" to null
        "JP GEN1" -> "gen1" to null
        "JP GAMERS" -> "gamer" to null
        "JP GEN2" -> "gen2" to null
        "JP GEN3" -> "gen3" to null
        "JP GEN4" -> "gen4" to null
        "JP GEN5" -> "gen5" to null
        "JP holoX" -> "holox" to null
        "ReGLOSS" -> "regions" to null
        "FLOW GLOW" -> "flow_glow" to null
        "ASOBI MAWARITAI" -> "asobi_mawari_tai" to null
        "ID" -> when {
          name.contains("Risu") || name.contains("Moona") || name.contains("Iofi") -> "area15" to null
          name.contains("Ollie") || name.contains("Anya") || name.contains("Reine") -> "holoro" to null
          else -> "holoh3ro" to null
        }
        "EN" -> when {
          name.contains("Calliope") || name.contains("Kiara") || name.contains("Ina") ||
            name.contains("Gura") || name.contains("Amelia") -> "myth" to null
          name.contains("IRyS") || name.contains("Fauna") || name.contains("Kronii") ||
            name.contains("Mumei") || name.contains("Baelz") -> "council" to null
          name.contains("Shiori") || name.contains("Bijou") || name.contains("Nerissa") ||
            name.contains("Fuwawa") || name.contains("Mococo") -> "advent" to null
          else -> "justice" to null
        }
        else -> "unassigned" to null
      }
    }

    private fun parseCsvRows(input: String): List<List<String>> {
      val result = mutableListOf<List<String>>()
      var currentRow = mutableListOf<String>()
      val currentField = StringBuilder()
      var inQuotes = false
      var i = 0

      while (i < input.length) {
        val ch = input[i]
        when {
          ch == '"' -> {
            if (inQuotes && i + 1 < input.length && input[i + 1] == '"') {
              currentField.append('"')
              i++
            } else {
              inQuotes = !inQuotes
            }
          }
          ch == ',' && !inQuotes -> {
            currentRow.add(currentField.toString())
            currentField.setLength(0)
          }
          (ch == '\n' || ch == '\r') && !inQuotes -> {
            if (ch == '\r' && i + 1 < input.length && input[i + 1] == '\n') i++
            currentRow.add(currentField.toString())
            currentField.setLength(0)
            if (currentRow.any { it.isNotBlank() }) {
              result.add(currentRow)
            }
            currentRow = mutableListOf()
          }
          else -> currentField.append(ch)
        }
        i++
      }

      if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
        currentRow.add(currentField.toString())
        if (currentRow.any { it.isNotBlank() }) {
          result.add(currentRow)
        }
      }
      return result
    }
  }
}
