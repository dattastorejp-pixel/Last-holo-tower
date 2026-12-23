package com.example.data.combat

import com.example.data.db.GameItemEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads the optional structured ability payload from the catalogue.
 *
 * Shape:
 * {
 *   "effect": "effect_id",
 *   "trigger": "on_activate | battle_start | battle_end | battle_win | battle_lose",
 *   "target": "self",
 *   "duration": "current_battle | permanent",
 *   "extra": { ... }
 * }
 *
 * An absent payload returns null so legacy catalogue rows can continue through
 * the compatibility resolver until their data is migrated.
 */
object CombatAbilityData {
    fun fromEntity(entity: GameItemEntity): CombatAbility? {
        val raw = entity.abilityDataJson.trim()
        if (raw.isEmpty()) return null

        val json = JSONObject(raw)
        val effect = json.optString("effect").trim()
        require(effect.isNotEmpty()) { "Structured ability for ${entity.name} is missing 'effect'." }

        return CombatAbility(
            effectType = effect,
            trigger = json.optString("trigger", entity.abilityTrigger).ifBlank { entity.abilityTrigger },
            target = json.optString("target", "self"),
            duration = json.optString("duration", "current_battle"),
            extra = json.optJSONObject("extra")?.toValueMap() ?: emptyMap(),
        )
    }

    private fun JSONObject.toValueMap(): Map<String, Any> {
        val result = linkedMapOf<String, Any>()
        val keys = keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = opt(key)
            if (value == null || value === JSONObject.NULL) continue
            result[key] = value.toKotlinValue()
        }
        return result
    }

    private fun JSONArray.toValueList(): List<Any> =
        (0 until length()).mapNotNull { index ->
            val value = opt(index)
            if (value == null || value === JSONObject.NULL) null else value.toKotlinValue()
        }

    private fun Any.toKotlinValue(): Any = when (this) {
        is JSONObject -> toValueMap()
        is JSONArray -> toValueList()
        else -> this
    }
}
