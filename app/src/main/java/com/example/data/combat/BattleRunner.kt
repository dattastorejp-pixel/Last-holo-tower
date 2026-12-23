package com.example.data.combat

import com.example.data.db.GameItemEntity
import com.example.data.db.OwnedItem
import com.example.ui.BattleOutcome
import com.example.ui.ShopUiState
import kotlin.math.ceil

/**
 * Bridges the pure-Kotlin CombatEngine with your existing ShopUiState / ViewModel.
 * Converts GameItemEntity tower slots into CombatItems, runs a full auto-battle,
 * and returns the outcome plus deltas to apply to shop state (gold, XP, income, day, hearts, tower HP).
 */

object BattleRunner {

    data class BattleOutcomeDelta(
        val outcome: BattleOutcome,
        val goldChange: Int,
        val xpGained: Int,
        val income: Int,
        val nextDay: Int,
        val heartsChange: Int,
        val newMaxTowerHp: Int,
        val isEndlessModeUnlocked: Boolean,
        val battleLog: List<String>,
        val durationSeconds: Double
    )

    fun runBattle(
        towerSlots: List<GameItemEntity?>,
        day: Int,
        level: Int,
        currentGold: Int,
        currentXp: Int,
        currentMaxXp: Int,
        currentLevel: Int,
        currentMaxTowerHp: Int,
        currentWins: Int,
        currentHearts: Int,
        currentIncome: Int,
        maxWins: Int = 10,
        isEndlessMode: Boolean = false
    ): BattleOutcomeDelta {
        // --- build player combat items from shop tower slots ---
        val playerItems = towerSlots.filterNotNull().map { owned ->
            toCombatItem(owned)
        }

        // pad to 9 (empty slots fine)
        val playerBoard = List(9) { idx ->
            if (idx < playerItems.size) playerItems[idx] else null
        }.filterNotNull()

        // --- enemy tower ---
        val enemyItems = EnemyTowerGenerator.generate(day, level, towerSlots.filterNotNull(), currentMaxTowerHp.toDouble())

        // --- run engine ---
        val engine = CombatEngine()
        val result = engine.startBattle(playerBoard, enemyItems, currentMaxTowerHp.toDouble())

        // --- compute deltas ---
        val outcome = when (result.winner) {
            "PLAYER" -> BattleOutcome.VICTORY
            else -> BattleOutcome.DEFEAT
        }

        var goldChange = result.playerGoldGained
        var xpGained = 0
        var heartsChange = 0
        var newMaxTowerHp = currentMaxTowerHp

        when (outcome) {
            BattleOutcome.VICTORY -> {
                xpGained = 15
                goldChange = result.playerGoldGained.coerceAtLeast(0)
            }
            BattleOutcome.DEFEAT -> {
                xpGained = 11
                heartsChange = -1
                goldChange = 0
            }
        }

        val nextDay = day + 1
        val income = 40 + (5 * currentLevel) // Holo-Siege daily income from Day 2

        var newWins = currentWins
        if (outcome == BattleOutcome.VICTORY) {
            newWins = if (isEndlessMode) currentWins + 1 else (currentWins + 1).coerceAtMost(maxWins)
        }

        val isEndlessUnlocked = !isEndlessMode && newWins >= maxWins

        return BattleOutcomeDelta(
            outcome = outcome,
            goldChange = goldChange,
            xpGained = xpGained,
            income = income,
            nextDay = nextDay,
            heartsChange = heartsChange,
            newMaxTowerHp = newMaxTowerHp,
            isEndlessModeUnlocked = isEndlessUnlocked,
            battleLog = result.battleLog,
            durationSeconds = result.durationSeconds
        )
    }

    private fun toCombatItem(owned: OwnedItem): CombatItem {
        val entity = owned.entity
        val stats = CombatStats(
            damage = entity.damage ?: 0.0,
            cooldown = (entity.cooldown ?: 1.0).coerceAtLeast(1.0),
            charge = entity.charge ?: -1,
            crit = entity.crit ?: 0.0,
            crit_multiplier_bonus = 0.0,
            multicast = entity.multicast ?: 0,
            poison = entity.poison ?: 0,
            burn = entity.burn ?: 0,
            bleed = entity.bleed ?: 0,
            shock = entity.shock ?: 0,
            shield = entity.shield ?: 0.0,
            heal = entity.heal ?: 0.0,
            lifesteal = entity.lifesteal ?: 0.0
        )

        val isConsumable = entity.itemType.lowercase() == "consumable"
        val effectType = guessAbility(entity.ability, isConsumable)

        // Build ability extra data for consumables and other special types
        val extra = buildAbilityExtra(entity, effectType, isConsumable)

        val ability = CombatAbility(
            effectType = effectType,
            trigger = "on_activate",
            extra = extra
        )
        val charges = entity.charge ?: -1
        return CombatItem(
            itemId = entity.drawableKey,
            name = entity.name,
            unitTag = entity.tags,
            itemTypes = listOf(entity.itemType) + owned.addedItemTypes,
            rarity = entity.rarityTierName,
            cost = entity.cost,
            baseStats = stats,
            ability = ability,
            charges = charges,
            maxCharges = charges,
            active = charges != 0,
            nextActivationAt = stats.cooldown,
            pendingMulticast = 0,
            nextMulticastAt = 0.0,
            triggerCount = 0,
            shockDelayTotal = 0.0,
            permanentBonusStats = owned.permanentBonusStats.toMutableMap()
        )
    }

    private fun buildAbilityExtra(entity: GameItemEntity, effectType: String, isConsumable: Boolean): Map<String, Any> {
        return when (effectType) {
            "consumable_add_stats" -> {
                // Consumable: applies permanent stat bonus to itself when activated
                val statName = when {
                    entity.ability.contains("burn", ignoreCase = true) -> "burn"
                    entity.ability.contains("bleed", ignoreCase = true) -> "bleed"
                    entity.ability.contains("poison", ignoreCase = true) -> "poison"
                    entity.ability.contains("heal", ignoreCase = true) -> "heal"
                    else -> "damage"
                }
                mapOf(
                    "target" to "self",
                    "stat_name" to statName,
                    "amount" to (entity.damage ?: 5.0).toString(),
                    "duration" to "permanent"
                )
            }
            "on_trigger_gain_block" -> mapOf("block_bonus" to (entity.shield ?: 1.0).toString())
            "left_magic_enemy_poison" -> mapOf("enemy_poison" to (entity.poison ?: 3).toString())
            "heal_per_enemy_poison" -> mapOf("heal_per_stack" to (entity.heal ?: 2.0).toString(), "maximum_heal" to (entity.heal ?: 6.0).toString())
            "restore_right_charge" -> mapOf("charge_restore" to (entity.charge ?: 1).toString())
            "heal_if_side_magic" -> mapOf("heal" to (entity.heal ?: 2.0).toString())
            "bottom_mascot_multicast" -> mapOf("multicast_bonus" to (entity.multicast ?: 1).toString())
            "gain_gold" -> mapOf("gold" to 3)
            "shield_if_side_weapon" -> mapOf("block" to (entity.shield ?: 1.0).toString())
            "burn_per_adjacent_tag" -> mapOf("unit_tag" to entity.tags, "burn_per_matching_item" to 1)
            "reduce_own_remaining_cooldown" -> mapOf("cooldown_reduction" to 0.3)
            "buff_left_item_damage" -> mapOf("damage_bonus" to (entity.damage ?: 10.0).toString())
            "buff_item_above_crit_chance" -> mapOf("crit_chance_bonus" to (entity.crit ?: 5.0).toString())
            "self_and_enemy_shock_ramp" -> mapOf("self_initial_shock" to (entity.shock ?: 2).toString())
            "enemy_poison_ramp_and_chance_self_poison" -> mapOf(
                "self_poison_chance_percent" to 30.0,
                "self_poison" to 1
            )
            "left_mascot_self_heal_ramp" -> mapOf("heal_bonus_each_trigger" to (entity.heal ?: 2.0).toString())
            "enemy_bleed_ramp_counter_owned_by_self" -> emptyMap()
            "self_lifesteal_ramp" -> mapOf("lifesteal_bonus_each_trigger" to (entity.lifesteal ?: 5.0).toString())
            "flat_self_poison" -> mapOf("poison" to (entity.poison ?: 1).toString())
            "adjacent_type_count_shield" -> mapOf(
                "required_item_type" to entity.itemType,
                "shield_per_matching_item" to (entity.shield ?: 2.0).toInt()
            )
            else -> emptyMap()
        }
    }

    private fun guessAbility(text: String, isConsumable: Boolean): String {
        val t = text.lowercase()
        return when {
            isConsumable -> "consumable_add_stats"
            t.contains("shield") && t.contains("mascot") -> "adjacent_type_count_shield"
            t.contains("shock") -> "self_and_enemy_shock_ramp"
            t.contains("crit") && t.contains("damage") -> "self_damage_on_crit"
            t.contains("burn") && (t.contains("non-crit") || t.contains("noncrit")) -> "chance_self_burn_on_non_crit"
            t.contains("above") && t.contains("crit") -> "buff_item_above_crit_chance"
            t.contains("poison") && t.contains("self") -> "enemy_poison_ramp_and_chance_self_poison"
            t.contains("mascot") && t.contains("heal") -> "left_mascot_self_heal_ramp"
            t.contains("bleed") && t.contains("crit") -> "bleed_on_crit"
            t.contains("lifesteal") -> "self_lifesteal_ramp"
            t.contains("poison") -> "flat_self_poison"
            t.contains("block") -> "on_trigger_gain_block"
            t.contains("magic") && text.contains("poison") -> "left_magic_enemy_poison"
            t.contains("heal") && t.contains("poison") -> "heal_per_enemy_poison"
            t.contains("charge") && t.contains("right") -> "restore_right_charge"
            t.contains("gold") -> "gain_gold"
            t.contains("weapon") && t.contains("shield") -> "shield_if_side_weapon"
            t.contains("burn") && t.contains("tag") -> "burn_per_adjacent_tag"
            t.contains("cooldown") -> "reduce_own_remaining_cooldown"
            t.contains("left") && t.contains("damage") -> "buff_left_item_damage"
            t.contains("bottom") && t.contains("mascot") -> "bottom_mascot_multicast"
            t.contains("magic") && t.contains("side") -> "heal_if_side_magic"
            else -> "on_trigger_gain_block"
        }
    }
}
