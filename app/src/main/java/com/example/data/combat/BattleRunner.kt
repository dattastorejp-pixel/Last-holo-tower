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
            critResistance = (entity.critResistance ?: 0).toDouble(),
        )

        val ability = CombatAbilityData.fromEntity(entity)
            ?: CombatAbilityData.fromLegacyDescription(entity.ability, entity.abilityTrigger)
        val charges = entity.charge ?: -1


        return CombatItem(
            itemId = owned.entity.drawableKey,
            name = entity.name,
            unitTag = UnitTagCatalog.unitTagsForPack(entity.packId, entity.secondaryPackId, entity.tags).singleOrNull()?.code ?: entity.tags,
            itemTypes = listOf(entity.itemType),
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
            temporaryBonusStats = owned.temporaryBonusStats.toMutableMap(),
            addedItemTypes = owned.addedItemTypes.toMutableList(),
        )
    }


}
