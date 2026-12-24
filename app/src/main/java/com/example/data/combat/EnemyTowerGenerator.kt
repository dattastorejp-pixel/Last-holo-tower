package com.example.data.combat

import com.example.data.TraitModifiers
import com.example.data.db.GameItemEntity
import com.example.data.UnitTagCatalog
import kotlin.math.max
import kotlin.random.Random

object EnemyTowerGenerator {

    fun generateEntities(
        day: Int,
        pool: List<GameItemEntity>,
    ): List<GameItemEntity?> {
        val eligible = pool.filter { it.itemType.lowercase() != "consumable" }
        if (eligible.isEmpty()) return List(9) { null }
        val slotCount = (2 + day).coerceIn(2, 9)
        return List(9) { slot ->
            if (slot < slotCount) eligible.random() else null
        }
    }

    fun generate(
        day: Int,
        level: Int,
        pool: List<GameItemEntity>,
        enemyMaxHp: Double = 800.0,
        modifiers: TraitModifiers = TraitModifiers(),
    ): List<CombatItem?> {
        val eligible = pool.filter { it.itemType.lowercase() != "consumable" }
        if (eligible.isEmpty()) return List(9) { null }

        val slotCount = (2 + day).coerceIn(2, 9)
        return List(9) { slot ->
            if (slot < slotCount) {
                toCombatItem(eligible.random(), day, level, modifiers)
            } else {
                null
            }
        }
    }

    fun generateYagooBoss(day: Int, level: Int, modifiers: TraitModifiers = TraitModifiers()): List<CombatItem> {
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
            shockDelayTotal = 0.0,
        )
        return List(9) { boss.copy() }
    }

    fun toCombatItem(
        entity: GameItemEntity,
        day: Int,
        level: Int,
        modifiers: TraitModifiers = TraitModifiers(),
    ): CombatItem {
        val stats = parseStats(entity)
        val ability = parseAbility(entity)
        val charges = entity.charge ?: -1

        var abilityExtra = ability.extra
        if (entity.itemType.lowercase() == "consumable") {
            abilityExtra = abilityExtra + mapOf(
                "target" to "self",
                "stat_name" to (entity.ability.takeIf { it.contains("damage", ignoreCase = true) } ?: "damage"),
                "amount" to (entity.damage ?: 5).toDouble().toString(),
                "duration" to "permanent"
            )
        }

        return CombatItem(
            itemId = entity.drawableKey,
            name = entity.name,
            unitTag = UnitTagCatalog.unitTagsForPack(entity.packId, entity.secondaryPackId, entity.tags).singleOrNull()?.code ?: entity.tags,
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
            shockDelayTotal = 0.0,
        )
    }

    private fun parseStats(entity: GameItemEntity): CombatStats {
        return CombatStats(
            damage = (entity.damage ?: 0).toDouble(),
            cooldown = (entity.cooldown ?: 1.0).coerceAtLeast(1.0),
            charge = entity.charge ?: -1,
            crit = (entity.crit ?: 0).toDouble(),
            multicast = entity.multicast ?: 0,
            poison = entity.poison ?: 0,
            burn = entity.burn ?: 0,
            bleed = entity.bleed ?: 0,
            shock = entity.shock ?: 0,
            shield = (entity.shield ?: 0).toDouble(),
            heal = (entity.heal ?: 0).toDouble(),
            lifesteal = (entity.lifesteal ?: 0).toDouble(),
            critResistance = (entity.critResistance ?: 0).toDouble()
        )
    }

    private fun parseAbility(entity: GameItemEntity): CombatAbility {
        return CombatAbilityData.fromEntity(entity)
            ?: CombatAbilityData.fromLegacyDescription(entity.ability, entity.abilityTrigger)
    }
}
