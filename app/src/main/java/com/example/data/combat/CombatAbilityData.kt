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

    fun fromLegacyDescription(description: String, trigger: String = "on_activate"): CombatAbility {
        val text = description.lowercase()
        val number = Regex("""\\+(\\d+)""").find(text)?.groupValues?.get(1)?.toIntOrNull()
        val extra = when {
            text.contains("heal") && text.contains("poison") -> mapOf(
                "heal_per_stack" to (Regex("""\\+(\\d+)\\s+per poison""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 2.0),
                "maximum_heal" to (Regex("""max\\s*\\+?(\\d+)""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 6.0),
            )
            text.contains("magic") && text.contains("poison") -> mapOf(
                "enemy_poison" to (number ?: 1),
                "conditions" to listOf(mapOf("position" to "left", "item_type" to "Magic")),
            )
            text.contains("shield") && text.contains("mascot") -> mapOf(
                "required_item_type" to "Mascot",
                "shield_per_matching_item" to (number ?: 1),
            )
            text.contains("gold") -> mapOf("gold" to (number ?: 3))
            text.contains("block") -> mapOf("block_bonus" to (number ?: 1))
            text.contains("burn") && text.contains("non-crit") -> mapOf(
                "chance_percent" to (Regex("""(\\d+)\\s*%""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 5.0),
                "burn" to 1,
            )
            text.contains("bleed") && text.contains("crit") -> mapOf("bleed" to (number ?: 3))
            text.contains("lifesteal") -> mapOf("lifesteal_bonus_each_trigger" to (number ?: 5))
            text.contains("cooldown") -> mapOf("cooldown_reduction" to (Regex("""(\\d+(?:\\.\\d+)?)s""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.3))
            text.contains("damage") && text.contains("left") -> mapOf("damage_bonus" to (number ?: 10))
            text.contains("adjacent") && text.contains("mascot") && text.contains("heal") -> mapOf(
                "required_item_type" to "Mascot",
                "heal" to (number ?: 2),
            )
            text.contains("left") && text.contains("magic") && text.contains("poison") -> mapOf(
                "enemy_poison" to (number ?: 1),
                "conditions" to listOf(mapOf("position" to "left", "item_type" to "Magic")),
            )
            else -> emptyMap()
        }
        val effect = when {
            text.isBlank() -> "none"
            text.contains("heal") && text.contains("poison") -> "heal_per_enemy_poison"
            text.contains("magic") && text.contains("poison") -> "left_magic_enemy_poison"
            text.contains("chance") && text.contains("self") && text.contains("poison") -> "enemy_poison_ramp_and_chance_self_poison"
            text.contains("poison") && text.contains("self") -> "flat_self_poison"
            text.contains("shield") && text.contains("mascot") && text.contains("adjacent") -> "adjacent_type_count_shield"
            text.contains("shock") -> "self_and_enemy_shock_ramp"
            text.contains("crit") && text.contains("damage") -> "self_damage_on_crit"
            text.contains("burn") && (text.contains("non-crit") || text.contains("noncrit")) -> "chance_self_burn_on_non_crit"
            text.contains("above") && text.contains("crit") -> "buff_item_above_crit_chance"
            text.contains("mascot") && text.contains("heal") && text.contains("adjacent") -> "heal_if_adjacent_type"
            text.contains("mascot") && text.contains("heal") -> "left_mascot_self_heal_ramp"
            text.contains("bleed") && text.contains("crit") -> "bleed_on_crit"
            text.contains("lifesteal") -> "self_lifesteal_ramp"
            text.contains("charge") && text.contains("right") -> "restore_right_charge"
            text.contains("gold") -> "gain_gold"
            text.contains("weapon") && text.contains("shield") -> "shield_if_side_weapon"
            text.contains("burn") && text.contains("tag") -> "burn_per_adjacent_tag"
            text.contains("cooldown") -> "reduce_own_remaining_cooldown"
            text.contains("left") && text.contains("damage") -> "buff_left_item_damage"
            text.contains("bottom") && text.contains("mascot") -> "bottom_mascot_multicast"
            text.contains("magic") && text.contains("side") -> "heal_if_side_magic"
            text.contains("block") -> "on_trigger_gain_block"
            text.contains("consumable") -> "consumable_add_stats"
            else -> "none"
        }
        return CombatAbility(effectType = effect, trigger = trigger, extra = extra)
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
