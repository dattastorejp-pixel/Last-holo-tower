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

        val trigger = json.optString("trigger", entity.abilityTrigger).ifBlank { entity.abilityTrigger }
        val target = json.optString("target", "self")
        val structuredDuration = json.optString("duration", "")
        val structuredExtra = linkedMapOf<String, Any>().apply {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                if (key in setOf("effect", "trigger", "target", "duration", "text", "extra")) continue
                val value = json.opt(key)
                if (value != null && value !== JSONObject.NULL) put(key, value.toKotlinValue())
            }
            putAll(json.optJSONObject("extra")?.toValueMap() ?: emptyMap())
        }
        if (trigger.removePrefix("on_") == "debuff_applied" && effect == "left_magic_enemy_poison") {
            structuredExtra["ailment"] = "poison"
        }

        // "standard" is a catalogue payload marker, not an executable effect.
        // Resolve its human-readable text through the compatibility parser so
        // catalogue rows cannot pass validation while silently doing nothing.
        if (effect == "standard") {
            val description = entity.ability.ifBlank { json.optString("text") }
            val legacy = fromLegacyDescription(description, trigger)
            return legacy.copy(
                trigger = trigger,
                target = target,
                duration = structuredDuration.ifBlank { legacy.duration },
                extra = legacy.extra + structuredExtra,
            )
        }

        return CombatAbility(
            effectType = effect,
            trigger = trigger,
            target = target,
            duration = structuredDuration.ifBlank { "current_battle" },
            extra = scaleStructuredExtra(structuredExtra, 1 shl entity.starTier.coerceIn(0, 2)),
        )
    }

    fun fromLegacyDescription(description: String, trigger: String = "on_activate"): CombatAbility {
        val text = description.lowercase()
        if (text.isBlank()) return CombatAbility(effectType = "none", trigger = trigger)

        val amount = Regex("""(?:\+|gain\s+|give\s+)(\d+)""", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 1
        val itemType = listOf("mascot", "magic", "weapon", "gear", "food")
            .firstOrNull { text.contains(it) }
            ?.replaceFirstChar { it.uppercase() }
        val ailment = listOf("poison", "burn", "bleed", "shock").firstOrNull { text.contains(it) }
        val position = when {
            text.contains("left or right") -> "side"
            text.contains("adjacent") -> "adjacent"
            text.contains("left") -> "left"
            text.contains("right") -> "right"
            text.contains("above") || text.contains("top") -> "above"
            text.contains("below") || text.contains("bottom") -> "below"
            else -> "self"
        }
        val condition = if (itemType != null && position != "self") {
            mapOf("conditions" to listOf(mapOf("position" to position, "item_type" to itemType)))
        } else emptyMap()

        val effect = when {
            text.contains("on crit") && text.contains("inflict") && ailment != null -> "ailment_on_crit"
            text.contains("heal") && text.contains("if") && itemType != null && position != "self" -> "heal_if_position_type"
            text.contains("maximum hp") && text.contains("battle end") -> "battle_end_max_hp"
            text.contains("heal") && text.contains("poison") -> "heal_per_enemy_poison"
            text.contains("magic") && text.contains("poison") && text.contains("left") -> "left_magic_enemy_poison"
            text.contains("chance") && text.contains("self") && text.contains("poison") -> "enemy_poison_ramp_and_chance_self_poison"
            text.contains("poison") && text.contains("self") -> "flat_self_poison"
            text.contains("restore") && text.contains("charge") && text.contains("right") -> "restore_right_charge"
            text.contains("give") && text.contains("charge") -> "change_charge"
            text.contains("heal") && text.contains("per adjacent") -> "heal_per_adjacent_type"
            text.contains("heal") && text.contains("adjacent") && itemType != null -> "heal_if_adjacent_type"
            text.contains("heal") && text.contains("magic") && (text.contains("left") || text.contains("right")) -> "heal_if_side_magic"
            text.contains("crit") && text.contains("each adjacent") -> "gain_stat_per_adjacent_type"
            text.contains("give") && text.contains("damage") && (text.contains("left") || text.contains("right")) -> "buff_position_stat"
            text.contains("give") && text.contains("shield") && text.contains("adjacent") && itemType != null -> "buff_adjacent_type_stat"
            text.contains("inflict") && ailment != null && text.contains("adjacent") && itemType != null -> "ailment_if_adjacent_type"
            text.contains("inflict") && ailment != null && itemType != null && position != "self" -> "ailment_if_position_type"
            text.contains("gain") && text.contains("shield") && text.contains("bottom") && text.contains("left") && text.contains("right") && itemType != null -> "adjacent_type_count_shield"
            text.contains("gain") && text.contains("shield") && text.contains("adjacent") && itemType != null -> "gain_block_if_adjacent_type"
            text.contains("gain") && text.contains("shield") && itemType != null && position != "self" -> "gain_block_if_position_type"
            text.contains("gain") && (text.contains("damage") || text.contains("crit") || text.contains("multicast") || text.contains("heal")) && itemType != null && position != "self" -> "gain_stat_if_position_type"
            text.contains("gain") && (text.contains("bleed") || text.contains("burn") || text.contains("poison") || text.contains("lifesteal")) && text.contains("every trigger") -> "gain_self_stat"
            text.contains("gain") && text.contains("crit") && text.contains("each adjacent") -> "gain_stat_per_adjacent_type"
            text.contains("shield") && text.contains("mascot") && text.contains("adjacent") -> "adjacent_type_count_shield"
            text.contains("shock") -> "self_and_enemy_shock_ramp"
            text.contains("crit") && text.contains("damage") -> "self_damage_on_crit"
            text.contains("burn") && (text.contains("non-crit") || text.contains("noncrit") || text.contains("not crit")) -> "chance_self_burn_on_non_crit"
            (text.contains("above") || text.contains("top")) && text.contains("crit") -> "buff_item_above_crit_chance"
            text.contains("mascot") && text.contains("heal") && text.contains("adjacent") -> "heal_if_adjacent_type"
            text.contains("mascot") && text.contains("heal") -> "gain_stat_if_position_type"
            text.contains("bleed") && text.contains("crit") -> "bleed_on_crit"
            text.contains("lifesteal") -> "self_lifesteal_ramp"
            text.contains("gold") -> "gain_gold"
            text.contains("weapon") && text.contains("shield") -> "shield_if_side_weapon"
            text.contains("burn") && text.contains("tag") -> "burn_per_adjacent_tag"
            text.contains("cooldown") -> "reduce_own_remaining_cooldown"
            text.contains("damage") && text.contains("left") -> "buff_position_stat"
            text.contains("bottom") && text.contains("mascot") -> "bottom_mascot_multicast"
            text.contains("magic") && text.contains("side") -> "heal_if_side_magic"
            text.contains("block") -> "on_trigger_gain_block"
            text.contains("random") && ailment != null -> "random_enemy_ailment"
            else -> "none"
        }

        val extra = linkedMapOf<String, Any>()
        extra.putAll(condition)
        if (itemType != null) extra["required_item_type"] = itemType
        when (effect) {
            "heal_per_enemy_poison" -> {
                extra["heal_per_stack"] = Regex("""\+(\d+)\s+per poison""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 2.0
                Regex("""max\s*\+?(\d+)""").find(text)?.groupValues?.get(1)?.toDoubleOrNull()?.let {
                    extra["maximum_heal"] = it
                }
            }
            "left_magic_enemy_poison" -> extra["enemy_poison"] = amount
            "ailment_on_crit" -> { extra["ailment"] = ailment ?: "burn"; extra["amount"] = amount }
            "battle_end_max_hp" -> extra["max_hp_bonus"] = amount
            "enemy_poison_ramp_and_chance_self_poison" -> {
                extra["self_poison_chance_percent"] = Regex("""(\d+)\s*%""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 30.0
                extra["self_poison"] = 1
            }
            "flat_self_poison" -> extra["poison"] = amount
            "change_charge" -> {
                extra["amount"] = amount
                extra["position"] = position
                if (itemType != null) extra["required_item_type"] = itemType
            }
            "restore_right_charge" -> extra["charge_restore"] = amount
            "heal_if_adjacent_type", "heal_if_position_type" -> extra["heal"] = amount
            "heal_if_side_magic" -> extra["heal"] = amount
            "heal_per_adjacent_type" -> {
                extra["heal_per_item"] = amount
                if (itemType != null) extra["required_item_type"] = itemType
            }
            "gain_block_if_position_type", "gain_block_if_adjacent_type" -> extra["block"] = amount
            "gain_stat_if_position_type" -> {
                extra["stat_name"] = when {
                    text.contains("damage") -> "damage"
                    text.contains("crit") -> "crit"
                    text.contains("multicast") -> "multicast"
                    text.contains("heal") -> "heal"
                    else -> "damage"
                }
                extra["amount"] = amount
            }
            "gain_stat_per_adjacent_type" -> {
                extra["stat_name"] = if (text.contains("crit")) "crit" else "damage"
                extra["amount"] = amount
            }
            "gain_self_stat" -> {
                extra["stat_name"] = when {
                    text.contains("bleed") -> "bleed"
                    text.contains("burn") -> "burn"
                    text.contains("poison") -> "poison"
                    text.contains("lifesteal") -> "lifesteal"
                    else -> "damage"
                }
                extra["amount"] = amount
            }
            "buff_position_stat" -> {
                extra["position"] = position
                extra["stat_name"] = if (text.contains("damage")) "damage" else "shield"
                extra["amount"] = amount
            }
            "buff_adjacent_type_stat" -> {
                extra["stat_name"] = "shield"
                extra["amount"] = amount
            }
            "ailment_if_position_type", "ailment_if_adjacent_type" -> {
                extra["ailment"] = ailment ?: "poison"
                extra["amount"] = amount
            }
            "random_enemy_ailment" -> extra["amount"] = amount
            "self_damage_on_crit" -> extra["damage_bonus"] = amount
            "chance_self_burn_on_non_crit" -> {
                extra["chance_percent"] = Regex("""(\d+)\s*%""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 5.0
                extra["burn"] = 1
            }
            "buff_item_above_crit_chance" -> extra["crit_chance_bonus"] = amount
            "self_lifesteal_ramp" -> extra["lifesteal_bonus_each_trigger"] = amount
            "gain_gold" -> extra["gold"] = amount
            "on_trigger_gain_block" -> extra["block_bonus"] = amount
            "reduce_own_remaining_cooldown" -> extra["cooldown_reduction"] = Regex("""(\d+(?:\.\d+)?)s""").find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.3
            "burn_per_adjacent_tag" -> {
                extra["unit_tag"] = "JP: Gen 4"
                extra["burn_per_matching_item"] = amount
            }
            "adjacent_type_count_shield" -> {
                extra["shield_per_matching_item"] = amount
                if (text.contains("bottom") && text.contains("left") && text.contains("right")) {
                    extra["positions"] = listOf("below", "left", "right")
                }
            }
            "left_mascot_self_heal_ramp" -> extra["heal_bonus_each_trigger"] = amount
        }
        val duration = if (text.contains("permanent") || text.contains("for the rest of the run")) "permanent" else "current_battle"
        return CombatAbility(effectType = effect, trigger = trigger, duration = duration, extra = extra)
    }

    private fun scaleStructuredExtra(values: Map<String, Any>, multiplier: Int): Map<String, Any> {
        if (multiplier == 1) return values
        val fixedNumericKeys = setOf("cd_reduce", "freeze_sec", "delay_sec", "chance_percent", "self_poison_chance_percent")
        fun scale(key: String, value: Any): Any = when (value) {
            is Number -> if (key in fixedNumericKeys) value else {
                val scaled = value.toDouble() * multiplier
                if (value is Int || value is Long) scaled.toInt() else scaled
            }
            is Map<*, *> -> value.entries.associate { (nestedKey, nestedValue) ->
                val name = nestedKey?.toString() ?: ""
                name to if (nestedValue == null) "" else scale(name, nestedValue)
            }
            is List<*> -> value.map { nested ->
                if (nested is Map<*, *>) scale(key, nested) else nested ?: ""
            }
            else -> value
        }
        return values.mapValues { (key, value) -> scale(key, value) }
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
