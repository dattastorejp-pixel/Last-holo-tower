package com.example.data.combat

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class Ailment {
    POISON, BURN, BLEED, SHOCK
}

data class CombatStats(
    val damage: Double = 0.0,
    val cooldown: Double = 1.0,
    val charge: Int = -1,
    val crit: Double = 0.0,
    val crit_multiplier_bonus: Double = 0.0,
    val multicast: Int = 0,
    val poison: Int = 0,
    val burn: Int = 0,
    val bleed: Int = 0,
    val shock: Int = 0,
    val shield: Double = 0.0,
    val heal: Double = 0.0,
    val lifesteal: Double = 0.0,
    val critResistance: Double = 0.0,
)

data class CombatAbility(
    val effectType: String,
    val trigger: String = "on_activate",
    val target: String = "self",
    val duration: String = "current_battle",
    val extra: Map<String, Any> = emptyMap(),
)

data class CombatItem(
    val itemId: String,
    val name: String,
    val unitTag: String,
    val itemTypes: List<String>,
    val rarity: String,
    val cost: Int,
    val baseStats: CombatStats,
    val ability: CombatAbility,
    var charges: Int,
    var maxCharges: Int,
    var active: Boolean,
    var nextActivationAt: Double,
    var pendingMulticast: Int,
    var nextMulticastAt: Double,
    var triggerCount: Int,
    var shockDelayTotal: Double,
    var runBonusStats: MutableMap<String, Double> = mutableMapOf(),
    var temporaryBonusStats: MutableMap<String, Double> = mutableMapOf(),
    var permanentBonusStats: MutableMap<String, Double> = mutableMapOf(),
    var addedItemTypes: MutableList<String> = mutableListOf(),
    var attackTimestamps: MutableList<Double> = mutableListOf(),
) {
    val allItemTypes: List<String>
        get() = (itemTypes + addedItemTypes).distinct()

    fun stat(name: String): Double {
        val base = when (name) {
            "damage" -> baseStats.damage
            "cooldown" -> baseStats.cooldown
            "crit" -> baseStats.crit
            "crit_multiplier_bonus" -> baseStats.crit_multiplier_bonus
            "crit_resistance" -> baseStats.critResistance
            "multicast" -> baseStats.multicast.toDouble()
            "poison" -> baseStats.poison.toDouble()
            "burn" -> baseStats.burn.toDouble()
            "bleed" -> baseStats.bleed.toDouble()
            "shock" -> baseStats.shock.toDouble()
            "shield" -> baseStats.shield
            "heal" -> baseStats.heal
            "lifesteal" -> baseStats.lifesteal
            else -> 0.0
        }
        val bonus = temporaryBonusStats[name] ?: 0.0
        val perm = permanentBonusStats[name] ?: 0.0
        val run = runBonusStats[name] ?: 0.0
        return base + bonus + perm + run
    }

    fun hasType(type: String): Boolean = allItemTypes.contains(type)
}

data class TowerCombatState(
    val name: String,
    var maxHp: Double,
    var hp: Double,
    var block: Double = 0.0,
    val ailments: MutableMap<Ailment, Int> = mutableMapOf(
        Ailment.POISON to 0,
        Ailment.BURN to 0,
        Ailment.BLEED to 0,
        Ailment.SHOCK to 0
    ),
    val items: MutableList<CombatItem?> = mutableListOf(),
    var goldGained: Int = 0,
)

data class TowerSnapshot(
    val hp: Double,
    val maxHp: Double,
    val block: Double,
    val ailments: Map<String, Int>,
)

data class BattleResult(
    val winner: String,
    val reason: String,
    val durationSeconds: Double,
    val battleLog: List<String>,
    val playerGoldGained: Int,
    val permanentBonuses: Map<String, Map<String, Double>>,
    val permanentBonusesBySlot: Map<Int, Map<String, Double>> = emptyMap(),
    val addedTypesBySlot: Map<Int, List<String>> = emptyMap(),
    val events: List<CombatEvent> = emptyList(),
    val initialPlayerSnapshot: TowerSnapshot? = null,
    val initialEnemySnapshot: TowerSnapshot? = null,
    val finalPlayerSnapshot: TowerSnapshot? = null,
    val finalEnemySnapshot: TowerSnapshot? = null,
    val newMaxTowerHp: Int = 0,
    val playerMaxHpDelta: Int = 0,
    val xpGained: Int = 0,
)

data class CombatEvent(
    val time: Double,
    val message: String,
    val side: Int,
    val type: String,
    val slot: Int = -1,
    val playerHp: Double = 0.0,
    val playerMaxHp: Double = 0.0,
    val playerBlock: Double = 0.0,
    val playerAilments: Map<String, Int> = emptyMap(),
    val enemyHp: Double = 0.0,
    val enemyMaxHp: Double = 0.0,
    val enemyBlock: Double = 0.0,
    val enemyAilments: Map<String, Int> = emptyMap(),
    val damageDealt: Double = 0.0,
    val isCrit: Boolean = false,
)

fun clamp01(v: Double): Double = max(0.0, min(1.0, v))

fun rollCrit(chancePercent: Double): Boolean {
    val c = clamp01(chancePercent / 100.0)
    return Random.nextDouble() < c
}

fun critMultiplierFromBonus(bonus: Double): Double = max(1.1, 2.0 + bonus)

fun criticalAilmentAmount(base: Int, mult: Double, critResistancePercent: Double = 0.0): Int {
    if (base <= 0) return 0
    val bonusStacks = max(0.0, base.toDouble() * mult - base)
    val resistance = (critResistancePercent / 100.0).coerceIn(0.0, 1.0)
    return ceil(base + bonusStacks * (1.0 - resistance)).toInt()
}

fun itemStat(item: CombatItem, name: String): Double = item.stat(name)
