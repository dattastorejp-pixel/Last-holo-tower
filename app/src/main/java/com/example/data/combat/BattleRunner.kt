package com.example.data.combat

import com.example.data.TraitModifiers
import com.example.data.db.GameItemEntity
import com.example.data.db.OwnedItem
import com.example.data.UnitTagCatalog
import com.example.ui.BattleOutcome
import com.example.ui.ShopUiState
import kotlin.math.ceil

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
        val durationSeconds: Double,
        val events: List<CombatEvent>,
        val initialPlayerSnapshot: TowerSnapshot?,
        val initialEnemySnapshot: TowerSnapshot?,
        val finalPlayerSnapshot: TowerSnapshot? = null,
        val finalEnemySnapshot: TowerSnapshot? = null,
        val newMaxTowerHpFromEngine: Int,
        val permanentBonusesBySlot: Map<Int, Map<String, Double>> = emptyMap(),
        val addedTypesBySlot: Map<Int, List<String>> = emptyMap(),
    )

    fun runBattle(
        towerSlots: List<OwnedItem?>,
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
        isEndlessMode: Boolean = false,
        modifiers: TraitModifiers = TraitModifiers(),
    ): BattleOutcomeDelta {
        val playerBoard: List<CombatItem?> = List(9) { idx ->
            towerSlots.getOrNull(idx)?.let { owned -> toCombatItem(owned) }
        }

        val enemyPool = towerSlots.filterNotNull().map { it.entity }
        val enemyItems = EnemyTowerGenerator.generate(day, level, enemyPool, currentMaxTowerHp.toDouble(), modifiers)

        val engine = CombatEngine()
        val result = engine.startBattle(playerBoard, enemyItems, currentMaxTowerHp.toDouble(), modifiers)

        val outcome = when (result.winner) {
            "PLAYER" -> BattleOutcome.VICTORY
            else -> BattleOutcome.DEFEAT
        }

        var goldChange = (result.playerGoldGained * modifiers.goldMult).toInt()
        val xpGained = when (outcome) {
            BattleOutcome.VICTORY -> (15 * modifiers.xpMult).toInt()
            BattleOutcome.DEFEAT, BattleOutcome.NONE -> (11 * modifiers.xpMult).toInt()
        }
        var heartsChange = 0
        val newMaxTowerHp = (currentMaxTowerHp + result.playerMaxHpDelta).coerceAtLeast(1)

        when (outcome) {
            BattleOutcome.VICTORY -> {
                goldChange = goldChange.coerceAtLeast(0)
            }
            BattleOutcome.DEFEAT, BattleOutcome.NONE -> {
                heartsChange = -1
                goldChange = 0
            }
        }

        val nextDay = day + 1
        val income = (40 + (5 * currentLevel) + modifiers.incomeFlat).coerceAtLeast(0)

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
            durationSeconds = result.durationSeconds,
            events = result.events,
            initialPlayerSnapshot = result.initialPlayerSnapshot,
            initialEnemySnapshot = result.initialEnemySnapshot,
            finalPlayerSnapshot = result.finalPlayerSnapshot,
            finalEnemySnapshot = result.finalEnemySnapshot,
            newMaxTowerHpFromEngine = result.newMaxTowerHp,
            permanentBonusesBySlot = result.permanentBonusesBySlot,
            addedTypesBySlot = result.addedTypesBySlot,
        )
    }

    fun toCombatItem(owned: OwnedItem, modifiers: TraitModifiers = TraitModifiers()): CombatItem {
        val entity = owned.entity
        val baseStats = CombatStats(
            damage = (entity.damage ?: 0).toDouble(),
            cooldown = (entity.cooldown ?: 1.0).coerceAtLeast(1.0),
            charge = entity.charge ?: -1,
            crit = (entity.crit ?: 0).toDouble(),
            crit_multiplier_bonus = 0.0,
            multicast = entity.multicast ?: 0,
            poison = entity.poison ?: 0,
            burn = entity.burn ?: 0,
            bleed = entity.bleed ?: 0,
            shock = entity.shock ?: 0,
            shield = (entity.shield ?: 0).toDouble(),
            heal = (entity.heal ?: 0).toDouble(),
            lifesteal = (entity.lifesteal ?: 0).toDouble(),
        )

        val ability = CombatAbilityData.fromEntity(entity)
            ?: CombatAbilityData.fromLegacyDescription(entity.ability, entity.abilityTrigger)
        val charges = entity.charge ?: -1

        val allTypes = mutableListOf<String>()
        allTypes.add(entity.itemType)
        allTypes.addAll(owned.addedItemTypes)

        return CombatItem(
            itemId = owned.entity.drawableKey,
            name = entity.name,
            unitTag = UnitTagCatalog.unitTagsForPack(entity.packId, entity.secondaryPackId, entity.tags).singleOrNull()?.code ?: entity.tags,
            itemTypes = allTypes.distinct(),
            rarity = entity.rarityTierName,
            cost = entity.cost,
            baseStats = baseStats,
            ability = ability,
            charges = charges,
            maxCharges = charges,
            active = charges != 0,
            nextActivationAt = baseStats.cooldown,
            pendingMulticast = 0,
            nextMulticastAt = 0.0,
            triggerCount = 0,
            shockDelayTotal = 0.0,
            permanentBonusStats = owned.permanentBonusStats.toMutableMap(),
            temporaryBonusStats = mutableMapOf(),
        )
    }

    private fun guessAbility(text: String): String {
        val t = text.lowercase()
        return when {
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
            t.contains("magic") && t.contains("poison") -> "left_magic_enemy_poison"
            t.contains("heal") && t.contains("poison") -> "heal_per_enemy_poison"
            t.contains("charge") && t.contains("right") -> "restore_right_charge"
            t.contains("gold") -> "gain_gold"
            t.contains("weapon") && t.contains("shield") -> "shield_if_side_weapon"
            t.contains("burn") && t.contains("tag") -> "burn_per_adjacent_tag"
            t.contains("cooldown") -> "reduce_own_remaining_cooldown"
            t.contains("left") && t.contains("damage") -> "buff_left_item_damage"
            t.contains("bottom") && t.contains("mascot") -> "bottom_mascot_multicast"
            t.contains("magic") && t.contains("side") -> "heal_if_side_magic"
            t.contains("consumable") -> "consumable_add_stats"
            else -> "on_trigger_gain_block"
        }
    }
}
