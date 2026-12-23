package com.example.data.combat

import com.example.data.db.GameItemEntity
import kotlin.random.Random

/**
 * Generates an enemy 3x3 tower from a list of candidate items, scaled by day/level.
 * Mirrors Holo-Siege: enemy lineups use non-consumable items, duplicates allowed.
 */

object EnemyTowerGenerator {

    fun generate(
        day: Int,
        level: Int,
        pool: List<GameItemEntity>,
        enemyMaxHp: Double = 800.0
    ): List<CombatItem> {
        val eligible = pool.filter { it.itemType.lowercase() != "consumable" }
        if (eligible.isEmpty()) return List(9) { null }

        val items = mutableListOf<CombatItem>()
        for (slot in 0 until 9) {
            val item = eligible.random()
            items.add(toCombatItem(item, day, level))
        }
        return items
    }

    fun generateYagooBoss(day: Int, level: Int): List<CombatItem> {
        // Yagoo Best Girl boss: occupies all 9 slots with a single powerful relic item.
        val boss = CombatItem(
            itemId = "yagoo_god",
            name = "yagoo_god",
            unitTag = "Boss",
            itemTypes = listOf("Boss Relic"),
            rarity = "THREE_CRIMSON",
            cost = 0,
            baseStats = CombatStats(
                damage = 50.0 + (day * 5.0),
                cooldown = 2.0,
                charge = -1,
                crit = 15.0,
                multicast = 1,
                poison = 0,
                burn = 0,
                bleed = 0,
                shock = 0,
                shield = 0.0,
                heal = 0.0,
                lifesteal = 0.0
            ),
            ability = CombatAbility("on_trigger_gain_block", trigger = "on_activate", extra = mapOf("block_bonus" to 5.0)),
            charges = -1,
            maxCharges = -1,
            active = true,
            nextActivationAt = 2.0,
            pendingMulticast = 0,
            nextMulticastAt = 0.0,
            triggerCount = 0,
            shockDelayTotal = 0.0
        )
        return List(9) { boss.copy() }
    }

    private fun toCombatItem(entity: GameItemEntity, day: Int, level: Int): CombatItem {
        val stats = parseStats(entity)
        val ability = parseAbility(entity)
        val charges = entity.charge ?: -1

        // Consumables: apply their stat bonus as a permanent buff to themselves
        var abilityExtra = ability.extra
        if (entity.itemType.lowercase() == "consumable") {
            abilityExtra = abilityExtra + mapOf(
                "target" to "self",
                "stat_name" to entity.ability.takeIf { it.contains("damage", ignoreCase = true) } ?: "damage",
                "amount" to (entity.damage ?: 5.0).toString(),
                "duration" to "permanent"
            )
        }

        return CombatItem(
            itemId = entity.drawableKey,
            name = entity.name,
            unitTag = entity.tags,
            itemTypes = listOf(entity.itemType),
            rarity = entity.rarityTierName,
            cost = entity.cost,
            baseStats = stats,
            ability = CombatAbility(ability.effectType, trigger = ability.trigger, extra = abilityExtra),
            charges = charges,
            maxCharges = charges,
            active = charges != 0,
            nextActivationAt = max(1.0, stats.cooldown + Random.nextDouble() * 0.5),
            pendingMulticast = 0,
            nextMulticastAt = 0.0,
            triggerCount = 0,
            shockDelayTotal = 0.0
        )
    }

    private fun parseStats(entity: GameItemEntity): CombatStats {
        return CombatStats(
            damage = entity.damage ?: 0.0,
            cooldown = (entity.cooldown ?: 1.0).coerceAtLeast(1.0),
            charge = entity.charge ?: -1,
            crit = entity.crit ?: 0.0,
            multicast = entity.multicast ?: 0,
            poison = entity.poison ?: 0,
            burn = entity.burn ?: 0,
            bleed = entity.bleed ?: 0,
            shock = entity.shock ?: 0,
            shield = entity.shield ?: 0.0,
            heal = entity.heal ?: 0.0,
            lifesteal = entity.lifesteal ?: 0.0
        )
    }

    private fun parseAbility(entity: GameItemEntity): CombatAbility {
        val text = entity.ability.lowercase()
        val effectType = when {
            text.contains("shield") && text.contains("mascot") -> "adjacent_type_count_shield"
            text.contains("shock") -> "self_and_enemy_shock_ramp"
            text.contains("crit") && text.contains("damage") -> "self_damage_on_crit"
            text.contains("burn") && (text.contains("non-crit") || text.contains("noncrit")) -> "chance_self_burn_on_non_crit"
            text.contains("above") && text.contains("crit") -> "buff_item_above_crit_chance"
            text.contains("poison") && text.contains("self") -> "enemy_poison_ramp_and_chance_self_poison"
            text.contains("mascot") && text.contains("heal") -> "left_mascot_self_heal_ramp"
            text.contains("bleed") && text.contains("crit") -> "bleed_on_crit"
            text.contains("lifesteal") -> "self_lifesteal_ramp"
            text.contains("poison") -> "flat_self_poison"
            text.contains("block") -> "on_trigger_gain_block"
            text.contains("magic") && text.contains("poison") -> "left_magic_enemy_poison"
            text.contains("heal") && text.contains("poison") -> "heal_per_enemy_poison"
            text.contains("charge") && text.contains("right") -> "restore_right_charge"
            text.contains("gold") -> "gain_gold"
            text.contains("weapon") && text.contains("shield") -> "shield_if_side_weapon"
            text.contains("burn") && text.contains("tag") -> "burn_per_adjacent_tag"
            text.contains("cooldown") -> "reduce_own_remaining_cooldown"
            text.contains("left") && text.contains("damage") -> "buff_left_item_damage"
            text.contains("bottom") && text.contains("mascot") -> "bottom_mascot_multicast"
            text.contains("magic") && text.contains("side") -> "heal_if_side_magic"
            text.contains("consumable") -> "consumable_add_stats"
            else -> "on_trigger_gain_block"
        }
        return CombatAbility(
            effectType = effectType,
            trigger = "on_activate",
            extra = mapOf()
        )
    }
}
