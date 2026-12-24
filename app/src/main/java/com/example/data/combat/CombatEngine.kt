package com.example.data.combat

import com.example.data.TraitModifiers
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class CombatEngine {

    companion object {
        private const val BATTLE_SECONDS = 60.0
        private const val STEP_SECONDS = 0.01
    }

    private var elapsed = 0.0
    private var nextAilmentTick = 1.0
    private var overtime = false
    private var overtimeElapsed = 0.0
    private var overtimeRatePercent = 1.0
    private var overtimeTickCount = 0
    private var finished = false
    private var battleStartResolved = false
    private var battleEndStarted = false
    private var winner = ""
    private var finishReason = ""
    private val towers = mutableListOf<TowerCombatState>()
    private val chainQueue = mutableListOf<ChainBranch>()
    private var resolvingChain = false
    private val log = mutableListOf<CombatEvent>()
    private var modifiers: TraitModifiers = TraitModifiers()
    private var isBossBattle = false
    private var newMaxTowerHp = 0
    private var playerMaxHpDelta = 0.0
    private val bleedHoldTicks = intArrayOf(0, 0)
    private var dispatchingHealTrigger = false
    private var dispatchingDebuffTrigger = false
    private var initialSnapshots: List<TowerSnapshot> = emptyList()

    private data class DamageResolution(val hpDamage: Double, val absorbed: Double) {
        val total: Double get() = hpDamage + absorbed
    }

    val isFinished: Boolean get() = finished
    val currentElapsed: Double get() = elapsed
    val isInOvertime: Boolean get() = overtime
    val currentOvertimeRatePercent: Double get() = overtimeRatePercent

    fun beginBattle(
        playerItems: List<CombatItem?>,
        enemyItems: List<CombatItem?>,
        playerMaxHp: Double = 800.0,
        enemyMaxHp: Double = playerMaxHp,
        mods: TraitModifiers = TraitModifiers(),
        isBoss: Boolean? = null,
    ) {
        modifiers = mods
        reset()
        randomize()
        isBossBattle = isBoss ?: enemyItems.any { it?.itemId == "yagoo_god" }
        val playerTower = makeTower(0, "PLAYER", playerItems, (playerMaxHp * mods.maxHpMult).coerceAtLeast(1.0))
        val enemyTower = makeTower(1, "ENEMY", enemyItems, enemyMaxHp.coerceAtLeast(1.0))
        towers.add(playerTower)
        towers.add(enemyTower)
        newMaxTowerHp = playerTower.maxHp.toInt()
        initialSnapshots = listOf(
            getTowerSnapshot(0),
            getTowerSnapshot(1),
        )
        log(0.0, "BATTLE START", 0, "start")
        log(0.0, "Enemy Siege deployed", 1, "start")
    }

    fun step(deltaSeconds: Double) {
        if (finished || deltaSeconds <= 0.0) return
        advance(deltaSeconds)
    }

    fun finalizeBattle(): BattleResult {
        check(finished) { "Battle cannot be finalized before a tower is defeated." }
        val events = log.toList()
        val finalSnapshots = listOf(
            getTowerSnapshot(0),
            getTowerSnapshot(1),
        )
        val playerItems = towers.getOrNull(0)?.items ?: emptyList()
        val bonusesBySlot = mutableMapOf<Int, Map<String, Double>>()
        val typesBySlot = mutableMapOf<Int, List<String>>()
        playerItems.forEachIndexed { idx, combatItem ->
            if (combatItem != null) {
                if (combatItem.permanentBonusStats.isNotEmpty()) {
                    bonusesBySlot[idx] = combatItem.permanentBonusStats.toMap()
                }
                if (combatItem.addedItemTypes.isNotEmpty()) {
                    typesBySlot[idx] = combatItem.addedItemTypes.toList()
                }
            }
        }
        return BattleResult(
            winner = winner,
            reason = finishReason,
            durationSeconds = elapsed,
            battleLog = log.map { "T${it.time.toInt().toString().padStart(3, '0')}s [${if (it.side == 0) "P" else "E"}] ${it.message}" },
            playerGoldGained = towers.getOrNull(0)?.goldGained ?: 0,
            permanentBonuses = playerItems
                .filterNotNull()
                .associate { it.itemId to it.permanentBonusStats.toMap() }
                .filter { it.value.isNotEmpty() },
            permanentBonusesBySlot = bonusesBySlot,
            addedTypesBySlot = typesBySlot,
            events = events,
            initialPlayerSnapshot = initialSnapshots.getOrNull(0),
            initialEnemySnapshot = initialSnapshots.getOrNull(1),
            finalPlayerSnapshot = finalSnapshots[0],
            finalEnemySnapshot = finalSnapshots[1],
            newMaxTowerHp = towers.getOrNull(0)?.maxHp?.toInt() ?: newMaxTowerHp,
            playerMaxHpDelta = playerMaxHpDelta.toInt(),
            xpGained = if (winner == "PLAYER") 15 else 11,
        )
    }

    fun startBattle(
        playerItems: List<CombatItem?>,
        enemyItems: List<CombatItem?>,
        playerMaxHp: Double = 800.0,
        mods: TraitModifiers = TraitModifiers(),
        isBoss: Boolean? = null,
    ): BattleResult {
        beginBattle(
            playerItems = playerItems,
            enemyItems = enemyItems,
            playerMaxHp = playerMaxHp,
            enemyMaxHp = playerMaxHp,
            mods = mods,
            isBoss = isBoss,
        )
        while (!finished) {
            advance(STEP_SECONDS)
        }
        return finalizeBattle()
    }

    private fun reset() {
        elapsed = 0.0
        nextAilmentTick = 1.0
        overtime = false
        overtimeElapsed = 0.0
        overtimeRatePercent = 1.0
        overtimeTickCount = 0
        finished = false
        battleStartResolved = false
        battleEndStarted = false
        winner = ""
        finishReason = ""
        towers.clear()
        chainQueue.clear()
        resolvingChain = false
        log.clear()
        isBossBattle = false
        newMaxTowerHp = 0
        playerMaxHpDelta = 0.0
        bleedHoldTicks[0] = 0
        bleedHoldTicks[1] = 0
        initialSnapshots = emptyList()
    }

    private fun effectiveCooldown(side: Int, item: CombatItem): Double {
        val base = max(1.0, item.stat("cooldown"))
        if (side != 0) return base
        val weaponMult = if (item.hasType("Weapon")) modifiers.weaponCooldownMult else 1.0
        return max(1.0, base * modifiers.cooldownMult * weaponMult)
    }

    private fun makeTower(side: Int, name: String, items: List<CombatItem?>, initialMaxHp: Double): TowerCombatState {
        val startingMaxHp = max(1.0, initialMaxHp)
        val tower = TowerCombatState(
            name = name,
            maxHp = startingMaxHp,
            hp = startingMaxHp,
            items = MutableList(9) { null }
        )
        for (i in 0 until min(9, items.size)) {
            val item = items[i] ?: continue
            val permanentChargeBonus = item.permanentBonusStats["charge"]?.toInt() ?: 0
            val initialCharges = if (item.baseStats.charge < 0) -1 else (item.baseStats.charge + permanentChargeBonus).coerceAtLeast(0)
            val isActive = initialCharges != 0
            tower.items[i] = item.copy(
                nextActivationAt = if (isActive) effectiveCooldown(side, item) else Double.POSITIVE_INFINITY,
                charges = initialCharges,
                maxCharges = initialCharges,
                active = isActive,
                pendingMulticast = 0,
                shockDelayTotal = 0.0,
                triggerCount = 0,
                runBonusStats = item.runBonusStats.toMutableMap(),
                temporaryBonusStats = item.temporaryBonusStats.toMutableMap(),
                permanentBonusStats = item.permanentBonusStats.toMutableMap(),
                addedItemTypes = item.addedItemTypes.toMutableList(),
                attackTimestamps = mutableListOf(),
            )
        }
        return tower
    }

    private fun canExecuteAttackWithinRateCap(item: CombatItem): Boolean {
        item.attackTimestamps.removeAll { elapsed - it >= 1.0 - 1e-6 }
        return item.attackTimestamps.size < 10
    }

    private fun advance(delta: Double) {
        if (finished || towers.size != 2) return
        var remaining = delta
        while (remaining > 0.0 && !finished) {
            val step = min(STEP_SECONDS, remaining)
            remaining -= step
            elapsed += step

            val wasOvertime = overtime
            if (!overtime && elapsed + 1e-9 >= BATTLE_SECONDS) {
                overtime = true
                overtimeElapsed = 0.0
                overtimeRatePercent = 1.0
            }

            if (!battleStartResolved && elapsed + 0.0001 >= 1.0) {
                battleStartResolved = true
                resolveBattleStart()
                if (finished) break
            }

            if (elapsed + 0.0001 >= nextAilmentTick) {
                resolveAilmentTick()
                nextAilmentTick += 1.0
                if (finished) break
            }

            processAttackEvents()
            if (finished) break

            if (wasOvertime) {
                overtimeElapsed += step
                while (overtimeElapsed + 0.0001 >= 1.0 && !finished) {
                    overtimeElapsed -= 1.0
                    overtimeTickCount++
                    overtimeRatePercent = 1.0 + 5.0 * floor((overtimeTickCount - 1).toDouble() / 10.0)
                    applyOvertimeTick()
                }
            }
        }
    }

    private fun processAttackEvents() {
        for (side in 0 until 2) {
            for (slot in 0 until 9) {
                if (finished) return
                val item = towers[side].items[slot] ?: continue
                if (item.pendingMulticast > 0) {
                    if (elapsed + 0.0001 >= item.nextMulticastAt) {
                        item.shockDelayTotal = 0.0
                        if (canExecuteAttackWithinRateCap(item)) {
                            item.attackTimestamps.add(elapsed)
                            executeAttack(side, slot, item)
                        }
                        item.pendingMulticast--
                        item.nextMulticastAt += 0.1
                        towers[side].items[slot] = item
                    }
                } else if (!item.active) {
                    continue
                } else if (elapsed + 0.0001 >= item.nextActivationAt) {
                    startItemActivation(side, slot, item)
                }
                if (finished) return
            }
        }
    }

    private fun startItemActivation(side: Int, slot: Int, item: CombatItem) {
        val cooldown = effectiveCooldown(side, item)
        var multicast = max(0, item.stat("multicast").toInt())
        if (side == 0) {
            multicast += modifiers.multicastFlat
            if (item.hasType("Magic") && modifiers.magicMulticastFlat > 0 && Random.nextDouble() * 100.0 < modifiers.magicMulticastFlat) {
                multicast++
            }
            if (modifiers.multicastChance > 0.0 && Random.nextDouble() * 100.0 < modifiers.multicastChance) {
                multicast++
            }
        }

        if (item.charges == 0) {
            item.active = false
            item.nextActivationAt = Double.POSITIVE_INFINITY
            item.pendingMulticast = 0
            towers[side].items[slot] = item
            return
        }
        if (item.charges > 0) {
            item.charges--
            if (item.charges == 0) {
                item.active = false
                item.nextActivationAt = Double.POSITIVE_INFINITY
            } else {
                item.nextActivationAt = elapsed + cooldown
            }
        } else {
            item.nextActivationAt = elapsed + cooldown
        }

        item.shockDelayTotal = 0.0
        item.pendingMulticast = multicast
        item.nextMulticastAt = elapsed + 0.1
        if (canExecuteAttackWithinRateCap(item)) {
            item.attackTimestamps.add(elapsed)
            executeAttack(side, slot, item)
        }
        towers[side].items[slot] = item
    }

    private fun executeAttack(side: Int, slot: Int, item: CombatItem) {
        val enemySide = 1 - side
        val isPlayer = side == 0
        val abilityType = item.ability.effectType
        item.triggerCount++

        val critChance = (item.stat("crit") + if (isPlayer) modifiers.critChanceFlat else 0.0).coerceIn(0.0, 100.0)
        val isCritical = rollCrit(critChance)
        val critResistance = towers[enemySide].items.filterNotNull()
            .sumOf { it.stat("crit_resistance") }.coerceIn(0.0, 100.0)
        val rawCritMult = critMultiplierFromBonus(item.stat("crit_multiplier_bonus")) *
            (if (isPlayer) modifiers.critDamageMult else 1.0)
        // Resistance reduces the bonus above a normal 1x hit; the crit floor remains 1.1x.
        val critBonus = max(0.0, rawCritMult - 1.0)
        val critMult = if (rawCritMult > 1.0) {
            max(1.1, 1.0 + critBonus * (1.0 - critResistance / 100.0))
        } else rawCritMult
        var baseDamage = max(0.0, item.stat("damage"))

        if (isPlayer) {
            baseDamage *= modifiers.damageMult
            if (item.hasType("Mascot")) {
                baseDamage *= modifiers.mascotDamageMult
            }
            if (isBossBattle) {
                baseDamage *= modifiers.bossDamageMult
            }
        } else if (isBossBattle) {
            baseDamage *= (1.0 - modifiers.bossResist.coerceIn(0.0, 0.90))
        }

        var damage = baseDamage
        if (isCritical) {
            damage = baseDamage * critMult
        }

        val damageRes = dealDamage(enemySide, damage, bypassBlock = false, allowReflect = true)
        val dealt = damageRes.hpDamage

        var poison = max(0, item.stat("poison").toInt())
        var burn = max(0, item.stat("burn").toInt())
        var bleed = max(0, item.stat("bleed").toInt())
        var shock = max(0, item.stat("shock").toInt())

        if (isCritical) {
            poison = criticalAilmentAmount(poison, critMult, critResistance)
            burn = criticalAilmentAmount(burn, critMult, critResistance)
            bleed = criticalAilmentAmount(bleed, critMult, critResistance)
            shock = criticalAilmentAmount(shock, critMult, critResistance)
        }

        if (abilityType != "enemy_poison_ramp_and_chance_self_poison") {
            val finalPoison = if (isPlayer) (poison * modifiers.poisonMult).toInt() else poison
            addAilment(enemySide, Ailment.POISON, finalPoison)
        }
        addAilment(enemySide, Ailment.BURN, burn)
        if (isPlayer && burn > 0 && modifiers.burnChain > 0) {
            val extraTargets = min(modifiers.burnChain, max(0, towers[enemySide].items.count { it != null } - 1))
            if (extraTargets > 0) {
                addAilment(enemySide, Ailment.BURN, burn * extraTargets)
            }
        }
        if (abilityType != "enemy_bleed_ramp_counter_owned_by_self") {
            addAilment(enemySide, Ailment.BLEED, bleed)
            if (isPlayer && bleed > 0 && modifiers.bleedExtraSeconds > 0) {
                bleedHoldTicks[enemySide] = max(bleedHoldTicks[enemySide], modifiers.bleedExtraSeconds)
            }
        }
        if (abilityType != "self_and_enemy_shock_ramp") {
            addAilment(enemySide, Ailment.SHOCK, shock)
            if (isPlayer && shock > 0 && modifiers.shockChainChance > 0.0 && Random.nextDouble() < modifiers.shockChainChance.coerceIn(0.0, 1.0)) {
                val activeEnemyItems = towers[enemySide].items.withIndex().filter { it.value != null && it.value!!.active }
                if (activeEnemyItems.isNotEmpty()) {
                    val picked = activeEnemyItems.random()
                    picked.value?.let { targetItem ->
                        targetItem.nextActivationAt += 0.25 * shock
                        towers[enemySide].items[picked.index] = targetItem
                    }
                    addAilment(enemySide, Ailment.SHOCK, 1)
                }
            }
        }

        if (poison > 0) dispatchEventAbilities(side, "debuff_applied", Ailment.POISON)
        if (burn > 0) dispatchEventAbilities(side, "debuff_applied", Ailment.BURN)
        if (bleed > 0) dispatchEventAbilities(side, "debuff_applied", Ailment.BLEED)
        if (shock > 0) dispatchEventAbilities(side, "debuff_applied", Ailment.SHOCK)

        val foodBonus = if (isPlayer && item.hasType("Food")) modifiers.foodHealFlat.toDouble() else 0.0
        val heal = item.stat("heal") + foodBonus
        if (heal >= 0.0) {
            heal(side, heal)
        } else {
            dealDamage(side, abs(heal), bypassBlock = false, allowReflect = false)
        }

        val gearBonus = if (isPlayer && item.hasType("Gear")) modifiers.gearBlockFlat.toDouble() else 0.0
        val shieldBonus = if (isPlayer) modifiers.shieldFlat else 0.0
        val blockAmt = max(0.0, item.stat("shield")) + shieldBonus + gearBonus
        towers[side].block += blockAmt

        val lifestealPct = max(0.0, item.stat("lifesteal")) + (if (isPlayer) modifiers.lifestealFlat else 0.0)
        if (lifestealPct > 0.0 && damageRes.total > 0.0) {
            heal(side, damageRes.total * lifestealPct / 100.0, allowOvercap = false)
        }

        dispatchEventAbilities(side, "crit", isCritical = isCritical)
        if (isCritical) {
            if (abilityType == "bleed_on_crit") {
                val critBleed = item.ability.extra["bleed"]?.toString()?.toIntOrNull() ?: 3
                addAilment(enemySide, Ailment.BLEED, critBleed)
                if (isPlayer && modifiers.bleedExtraSeconds > 0) {
                    bleedHoldTicks[enemySide] = max(bleedHoldTicks[enemySide], modifiers.bleedExtraSeconds)
                }
            }
            if (abilityType == "self_damage_on_crit") {
                val bonus = item.ability.extra["damage_bonus"]?.toString()?.toDoubleOrNull() ?: 3.0
                addBonus(item, "damage", bonus, item.ability.duration)
            }
        } else {
            if (abilityType == "chance_self_burn_on_non_crit" && Random.nextDouble() * 100.0 < (item.ability.extra["chance_percent"]?.toString()?.toDoubleOrNull() ?: 5.0)) {
                addAilment(side, Ailment.BURN, item.ability.extra["burn"]?.toString()?.toIntOrNull() ?: 1)
            }
        }

        towers[side].items[slot] = item
        applyActivationAbility(side, enemySide, slot, item, abilityType)
        if (item.ability.extra["on_activate"]?.toString() == "heal_per_enemy_poison") {
            val poisonCount = towers[enemySide].ailments[Ailment.POISON] ?: 0
            val perStack = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0
            heal(side, poisonCount * perStack)
        }
        val summary = buildString {
            append(item.name)
            if (dealt > 0.0) {
                append(": ${dealt.toInt()} DMG")
                if (isCritical) append(" CRIT!")
            } else if (damage > 0.0) {
                append(": BLOCKED")
            } else if (blockAmt > 0.0) {
                append(": +${blockAmt.toInt()} BLK")
            } else if (heal > 0.0) {
                append(": +${heal.toInt()} HP")
            } else {
                append(" activated")
            }
        }
        log(elapsed, summary, side, "attack", slot = slot, damageDealt = dealt, isCrit = isCritical)
        checkBattleEnd()
    }

    private fun applyActivationAbility(
        ownSide: Int, enemySide: Int, slot: Int, item: CombatItem, abilityType: String, allowChains: Boolean = true
    ) {
        val trigger = normalizeTrigger(item.ability.trigger)
        if (allowChains && trigger != "activate") return
        if (!allowChains && trigger != "battle_start") return
        if (!conditionsPass(item.ability, towers[ownSide], slot)) return
        // Store the current activation state before resolving nested chains so branches
        // observe and preserve this item's trigger count and accumulated bonuses.
        towers[ownSide].items[slot] = item

        when (abilityType) {
            "self_and_enemy_shock" -> {
                val scale = item.ability.extra["scaling"]?.toString()?.toIntOrNull() ?: 1
                addAilment(ownSide, Ailment.SHOCK, (item.ability.extra["self_shock"]?.toString()?.toIntOrNull() ?: 0) + (item.triggerCount - 1) * scale)
                addAilment(enemySide, Ailment.SHOCK, (item.ability.extra["enemy_shock"]?.toString()?.toIntOrNull() ?: 0) + (item.triggerCount - 1) * scale)
            }
            "buff_and_chain_trigger" -> {
                val position = item.ability.extra["position"]?.toString() ?: "above"
                val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                if (targetSlot >= 0) {
                    val stat = item.ability.extra["stat"]?.toString() ?: "crit"
                    addBonusToSlot(ownSide, targetSlot, stat, item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 0.0, item.ability.duration)
                    resolveChainBranch(ownSide, slot, targetSlot)
                }
            }
            "lifesteal_buff" -> addBonus(item, "lifesteal", item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 0.0, item.ability.duration)
            "cleanse_all" -> {
                val position = item.ability.extra["position"]?.toString() ?: "above"
                val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                val requiredType = item.ability.extra["item_type"]?.toString()
                if (targetSlot >= 0 && (requiredType == null || slotHasType(ownSide, targetSlot, requiredType))) {
                    val amount = item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 1
                    Ailment.values().forEach { ailment ->
                        towers[ownSide].ailments[ailment] = max(0, (towers[ownSide].ailments[ailment] ?: 0) - amount)
                    }
                }
            }
            "block_and_crit_resist" -> {
                towers[ownSide].block += item.ability.extra["block"]?.toString()?.toDoubleOrNull() ?: 0.0
                addBonus(item, "crit_resistance", item.ability.extra["crit_resistance"]?.toString()?.toDoubleOrNull() ?: 0.0, item.ability.duration)
            }
            "heal_per_enemy_poison_and_cleanse" -> {
                val poisonCount = towers[enemySide].ailments[Ailment.POISON] ?: 0
                val perStack = item.ability.extra["heal_per_stack"]?.toString()?.toDoubleOrNull() ?: 2.0
                val maxHeal = item.ability.extra["max_heal"]?.toString()?.toDoubleOrNull() ?: Double.POSITIVE_INFINITY
                heal(ownSide, min(poisonCount * perStack, maxHeal))
                val cleanse = item.ability.extra["cleanse_poison"]?.toString()?.toIntOrNull() ?: 0
                towers[ownSide].ailments[Ailment.POISON] = max(0, (towers[ownSide].ailments[Ailment.POISON] ?: 0) - cleanse)
            }
            "restore_charge_and_chain" -> {
                val position = item.ability.extra["position"]?.toString() ?: "right"
                val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                val target = towers[ownSide].items.getOrNull(targetSlot)
                if (target != null && target.maxCharges > 0) {
                    val restore = item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 1
                    target.charges = min(target.maxCharges, target.charges + restore)
                    target.active = target.charges > 0
                    towers[ownSide].items[targetSlot] = target
                    resolveChainBranch(ownSide, slot, targetSlot)
                }
            }
            "cooldown_reduce_and_freeze", "cd_reduce_and_delay" -> {
                val reduction = item.ability.extra["cd_reduce"]?.toString()?.toDoubleOrNull() ?: 0.2
                item.nextActivationAt = max(elapsed + 1.0, item.nextActivationAt - reduction)
                val delay = item.ability.extra["freeze_sec"]?.toString()?.toDoubleOrNull()
                    ?: item.ability.extra["delay_sec"]?.toString()?.toDoubleOrNull() ?: 0.4
                val candidates = towers[enemySide].items.withIndex().filter { it.value != null && it.value!!.active }
                candidates.randomOrNull()?.value?.let { target ->
                    target.nextActivationAt = max(elapsed, target.nextActivationAt) + delay
                }
            }
            "charge_and_cd_reduce" -> {
                val position = item.ability.extra["position"]?.toString() ?: "right"
                val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                val target = towers[ownSide].items.getOrNull(targetSlot)
                if (target != null && target.maxCharges > 0) {
                    val restore = item.ability.extra["charge"]?.toString()?.toIntOrNull() ?: 1
                    target.charges = min(target.maxCharges, target.charges + restore)
                    target.active = target.charges > 0
                    val reduction = item.ability.extra["cd_reduce"]?.toString()?.toDoubleOrNull() ?: 0.2
                    target.nextActivationAt = max(elapsed + 1.0, target.nextActivationAt - reduction)
                    towers[ownSide].items[targetSlot] = target
                }
            }
            "block_and_crit_mult" -> {
                towers[ownSide].block += item.ability.extra["block"]?.toString()?.toDoubleOrNull() ?: 0.0
                addBonus(item, "crit_multiplier_bonus", item.ability.extra["crit_mult_bonus"]?.toString()?.toDoubleOrNull() ?: 0.0, item.ability.duration)
            }
            "conditional_block" -> {
                val position = item.ability.extra["position"]?.toString() ?: "above"
                val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                val requiredType = item.ability.extra["item_type"]?.toString() ?: "Mascot"
                if (targetSlot >= 0 && slotHasType(ownSide, targetSlot, requiredType)) {
                    towers[ownSide].block += item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 0.0
                }
            }
            "enemy_burn" -> {
                addAilment(enemySide, Ailment.BURN, item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 0)
                towers[ownSide].block += item.ability.extra["on_activate_block"]?.toString()?.toDoubleOrNull() ?: 0.0
            }
            "enemy_poison" -> addAilment(enemySide, Ailment.POISON, item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 0)
            "crit_and_multicast" -> {
                val position = item.ability.extra["position"]?.toString() ?: "left"
                val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                val requiredType = item.ability.extra["item_type"]?.toString()
                if (targetSlot >= 0 && (requiredType == null || slotHasType(ownSide, targetSlot, requiredType))) {
                    addBonusToSlot(ownSide, targetSlot, "crit", item.ability.extra["crit"]?.toString()?.toDoubleOrNull() ?: 0.0, "current_battle")
                    addBonusToSlot(ownSide, targetSlot, "multicast", item.ability.extra["multicast"]?.toString()?.toDoubleOrNull() ?: 0.0, "current_battle")
                }
            }
            "multicast_buff" -> addBonus(item, "multicast", item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0, "current_battle")
            "permanent_heal" -> {
                val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0
                addBonus(item, "heal", amount, "permanent")
                val poisonCount = towers[enemySide].ailments[Ailment.POISON] ?: 0
                heal(ownSide, poisonCount * amount)
            }
            "on_trigger_gain_block" -> {
                towers[ownSide].block += item.ability.extra["block_bonus"]?.toString()?.toDoubleOrNull() ?: 1.0
            }
            "shield_if_side_weapon" -> {
                if (sideHasType(ownSide, slot, "Weapon")) {
                    towers[ownSide].block += item.ability.extra["block"]?.toString()?.toDoubleOrNull() ?: 1.0
                }
            }
            "adjacent_type_count_shield" -> {
                var matching = 0
                val reqType = item.ability.extra["required_item_type"]?.toString() ?: "Mascot"
                val configuredPositions = item.ability.extra["positions"] as? List<*>
                val neighbors = if (configuredPositions.isNullOrEmpty()) {
                    resolvePositions("adjacent", slot)
                } else {
                    configuredPositions.flatMap { resolvePositions(it.toString(), slot) }
                }.distinct().sorted()
                for (neighbor in neighbors) {
                    if (isValidAdjacent(slot, neighbor) && slotHasType(ownSide, neighbor, reqType)) {
                        matching++
                    }
                }
                val perMatch = item.ability.extra["shield_per_matching_item"]?.toString()?.toIntOrNull() ?: 2
                towers[ownSide].block += matching * perMatch
            }
            "gain_block_if_position_type", "gain_block_if_adjacent_type" -> {
                towers[ownSide].block += item.ability.extra["block"]?.toString()?.toDoubleOrNull() ?: 1.0
            }
            "gain_stat_if_position_type", "gain_self_stat" -> {
                val statName = item.ability.extra["stat_name"]?.toString() ?: "damage"
                val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0
                addBonus(item, statName, amount, item.ability.duration)
            }
            "gain_stat_per_adjacent_type" -> {
                val requiredType = item.ability.extra["required_item_type"]?.toString() ?: "Weapon"
                val matching = resolvePositions("adjacent", slot).count { slotHasType(ownSide, it, requiredType) }
                if (matching > 0) {
                    val statName = item.ability.extra["stat_name"]?.toString() ?: "crit"
                    val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0
                    addBonus(item, statName, amount * matching, item.ability.duration)
                }
            }
            "buff_position_stat" -> {
                val position = item.ability.extra["position"]?.toString() ?: "left"
                val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                val statName = item.ability.extra["stat_name"]?.toString() ?: "damage"
                val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0
                addBonusToSlot(ownSide, targetSlot, statName, amount, item.ability.duration)
            }
            "buff_adjacent_type_stat" -> {
                val requiredType = item.ability.extra["required_item_type"]?.toString() ?: "Mascot"
                val statName = item.ability.extra["stat_name"]?.toString() ?: "shield"
                val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0
                for (targetSlot in resolvePositions("adjacent", slot).sorted()) {
                    if (slotHasType(ownSide, targetSlot, requiredType)) {
                        addBonusToSlot(ownSide, targetSlot, statName, amount, item.ability.duration)
                    }
                }
            }
            "heal_per_adjacent_type" -> {
                val requiredType = item.ability.extra["required_item_type"]?.toString() ?: "Magic"
                val matching = resolvePositions("adjacent", slot).count { slotHasType(ownSide, it, requiredType) }
                val amount = item.ability.extra["heal_per_item"]?.toString()?.toDoubleOrNull() ?: 1.0
                heal(ownSide, matching * amount)
            }
            "ailment_if_position_type", "ailment_if_adjacent_type" -> {
                val ailmentName = item.ability.extra["ailment"]?.toString() ?: "poison"
                val ailment = Ailment.values().firstOrNull { it.name.equals(ailmentName, ignoreCase = true) }
                val amount = item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 1
                if (ailment != null) addAilment(enemySide, ailment, amount)
            }
            "random_enemy_ailment" -> {
                val ailment = listOf(Ailment.BURN, Ailment.POISON, Ailment.BLEED).random()
                val amount = item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 1
                addAilment(enemySide, ailment, amount)
            }
            "heal_if_adjacent_type" -> {
                val requiredType = item.ability.extra["required_item_type"]?.toString() ?: "Mascot"
                val hasAdjacent = listOf(slot - 3, slot - 1, slot + 1, slot + 3)
                    .any { neighbor -> isValidAdjacent(slot, neighbor) && slotHasType(ownSide, neighbor, requiredType) }
                if (hasAdjacent) {
                    heal(ownSide, item.ability.extra["heal"]?.toString()?.toDoubleOrNull() ?: 2.0)
                }
            }
            "self_lifesteal_ramp" -> {
                val bonus = item.ability.extra["lifesteal_bonus_each_trigger"]?.toString()?.toDoubleOrNull() ?: 5.0
                addBonus(item, "lifesteal", bonus, item.ability.duration)
            }
            "heal_per_enemy_poison" -> {
                val poisonCount = towers[enemySide].ailments[Ailment.POISON] ?: 0
                val healPerStack = item.ability.extra["heal_per_stack"]?.toString()?.toDoubleOrNull() ?: 2.0
                val maxHeal = item.ability.extra["maximum_heal"]?.toString()?.toDoubleOrNull() ?: Double.POSITIVE_INFINITY
                val extraHeal = min(poisonCount * healPerStack, maxHeal)
                heal(ownSide, extraHeal)
            }
            "heal_if_side_magic" -> {
                if (sideHasType(ownSide, slot, "Magic")) {
                    heal(ownSide, item.ability.extra["heal"]?.toString()?.toDoubleOrNull() ?: 2.0)
                }
            }
            "left_mascot_self_heal_ramp" -> {
                if (slot % 3 > 0 && slotHasType(ownSide, slot - 1, "Mascot")) {
                    val bonus = item.ability.extra["heal_bonus_each_trigger"]?.toString()?.toDoubleOrNull() ?: 2.0
                    addBonus(item, "heal", bonus, item.ability.duration)
                }
            }
            "flat_self_poison" -> {
                addAilment(ownSide, Ailment.POISON, item.ability.extra["poison"]?.toString()?.toIntOrNull() ?: 1)
            }
            "left_magic_enemy_poison" -> {
                addAilment(enemySide, Ailment.POISON, item.ability.extra["enemy_poison"]?.toString()?.toIntOrNull() ?: 3)
            }
            "enemy_poison_ramp_and_chance_self_poison" -> {
                val poisonAmt = item.stat("poison").toInt() + item.triggerCount - 1
                addAilment(enemySide, Ailment.POISON, poisonAmt)
                val chance = item.ability.extra["self_poison_chance_percent"]?.toString()?.toDoubleOrNull() ?: 30.0
                if (Random.nextDouble() * 100.0 < chance) {
                    val selfPoison = item.ability.extra["self_poison"]?.toString()?.toIntOrNull() ?: 1
                    addAilment(ownSide, Ailment.POISON, selfPoison)
                }
            }
            "enemy_bleed_ramp_counter_owned_by_self" -> {
                val bleedAmt = item.stat("bleed").toInt() + item.triggerCount - 1
                addAilment(enemySide, Ailment.BLEED, bleedAmt)
                if (ownSide == 0 && bleedAmt > 0 && modifiers.bleedExtraSeconds > 0) {
                    bleedHoldTicks[enemySide] = max(bleedHoldTicks[enemySide], modifiers.bleedExtraSeconds)
                }
            }
            "self_and_enemy_shock_ramp" -> {
                val enemyAmount = item.stat("shock").toInt() + item.triggerCount - 1
                val selfInitial = item.ability.extra["self_initial_shock"]?.toString()?.toIntOrNull() ?: 2
                val selfAmount = selfInitial + item.triggerCount - 1
                addAilment(enemySide, Ailment.SHOCK, enemyAmount)
                addAilment(ownSide, Ailment.SHOCK, selfAmount)
                if (ownSide == 0 && enemyAmount > 0 && modifiers.shockChainChance > 0.0 && Random.nextDouble() < modifiers.shockChainChance.coerceIn(0.0, 1.0)) {
                    val activeEnemyItems = towers[enemySide].items.withIndex().filter { it.value != null && it.value!!.active }
                    if (activeEnemyItems.isNotEmpty()) {
                        val picked = activeEnemyItems.random()
                        picked.value?.let { targetItem ->
                            targetItem.nextActivationAt += 0.25 * enemyAmount
                            towers[enemySide].items[picked.index] = targetItem
                        }
                        addAilment(enemySide, Ailment.SHOCK, 1)
                    }
                }
            }
            "burn_per_adjacent_tag" -> {
                val tag = item.ability.extra["unit_tag"]?.toString() ?: "JP: Gen 4"
                var matching = 0
                for (pos in listOf("left", "right")) {
                    val target = adjacentSlot(slot, pos)
                    if (target >= 0) {
                        val t = towers[ownSide].items[target]
                        if (t != null && t.unitTag == tag) matching++
                    }
                }
                val perMatch = item.ability.extra["burn_per_matching_item"]?.toString()?.toIntOrNull() ?: 1
                val totalBurn = matching * perMatch
                addAilment(enemySide, Ailment.BURN, totalBurn)
                if (ownSide == 0 && totalBurn > 0 && modifiers.burnChain > 0) {
                    val extraTargets = min(modifiers.burnChain, max(0, towers[enemySide].items.count { it != null } - 1))
                    if (extraTargets > 0) {
                        addAilment(enemySide, Ailment.BURN, totalBurn * extraTargets)
                    }
                }
            }
            "chance_self_burn_on_non_crit" -> {}
            "change_charge" -> {
                val amount = item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 0
                if (amount <= 0) return
                val position = item.ability.extra["position"]?.toString() ?: item.ability.target
                val targets = resolvePositions(position, slot).sorted()
                for (targetSlot in targets) {
                    val target = towers[ownSide].items[targetSlot] ?: continue
                    // Unlimited-charge items do not need a charge increase.
                    if (target.maxCharges < 0) continue
                    val requiredType = item.ability.extra["required_item_type"]?.toString()
                    if (requiredType != null && !target.hasType(requiredType)) continue
                    val wasEmpty = target.charges == 0
                    addBonus(target, "charge", amount.toDouble(), item.ability.duration)
                    target.maxCharges += amount
                    target.charges += amount
                    target.active = true
                    if (wasEmpty) {
                        target.nextActivationAt = elapsed + effectiveCooldown(ownSide, target)
                        target.pendingMulticast = 0
                        target.shockDelayTotal = 0.0
                    }
                    towers[ownSide].items[targetSlot] = target
                }
            }
            "restore_right_charge" -> {
                val rightSlot = slot + 1
                if (slot % 3 < 2 && rightSlot < 9 && rightSlot != slot) {
                    val rightItem = towers[ownSide].items[rightSlot] ?: return
                    if (rightItem.maxCharges > 0) {
                        val prev = rightItem.charges
                        val restore = item.ability.extra["charge_restore"]?.toString()?.toIntOrNull() ?: 1
                        rightItem.charges = min(rightItem.maxCharges, prev + restore)
                        rightItem.active = rightItem.charges != 0
                        if (prev == 0 && rightItem.charges > 0) {
                            rightItem.nextActivationAt = elapsed + effectiveCooldown(ownSide, rightItem)
                            rightItem.pendingMulticast = 0
                            rightItem.shockDelayTotal = 0.0
                        }
                        towers[ownSide].items[rightSlot] = rightItem
                    }
                }
            }
            "consumable_add_stats" -> {
                val targetPos = item.ability.extra["target"]?.toString() ?: "self"
                val statName = item.ability.extra["stat_name"]?.toString() ?: "damage"
                val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 5.0
                val duration = item.ability.extra["duration"]?.toString() ?: "run"

                val targetSlot = when (targetPos) {
                    "self" -> slot
                    "left" -> if (slot % 3 > 0) slot - 1 else -1
                    "right" -> if (slot % 3 < 2) slot + 1 else -1
                    "above" -> if (slot >= 3) slot - 3 else -1
                    "below" -> if (slot < 6) slot + 3 else -1
                    else -> slot
                }

                if (targetSlot in 0 until 9) {
                    val targetItem = towers[ownSide].items[targetSlot]
                    if (targetItem != null) {
                        addBonus(targetItem, statName, amount, duration)
                        towers[ownSide].items[targetSlot] = targetItem
                    }
                }
            }
            "bottom_mascot_multicast" -> {
                val bottomSlot = slot + 3
                if (bottomSlot < 9 && slotHasType(ownSide, bottomSlot, "Mascot")) {
                    val bonus = item.ability.extra["multicast_bonus"]?.toString()?.toDoubleOrNull() ?: 1.0
                    addBonus(item, "multicast", bonus, item.ability.duration)
                }
            }
            "reduce_own_remaining_cooldown" -> {
                val reduction = item.ability.extra["cooldown_reduction"]?.toString()?.toDoubleOrNull() ?: 0.3
                item.nextActivationAt = max(elapsed, item.nextActivationAt - reduction)
            }
            "buff_left_item_damage" -> {
                if (slot % 3 > 0) {
                    addBonusToSlot(ownSide, slot - 1, "damage", item.ability.extra["damage_bonus"]?.toString()?.toDoubleOrNull() ?: 10.0, item.ability.duration)
                }
            }
            "buff_item_above_crit_chance" -> {
                val above = slot - 3
                if (above >= 0) {
                    addBonusToSlot(ownSide, above, "crit", item.ability.extra["crit_chance_bonus"]?.toString()?.toDoubleOrNull() ?: 5.0, item.ability.duration)
                }
            }
            "self_lifesteal_ramp" -> {
                val bonus = item.ability.extra["lifesteal_bonus_each_trigger"]?.toString()?.toDoubleOrNull() ?: 5.0
                addBonus(item, "lifesteal", bonus, item.ability.duration)
            }
            "self_damage_on_crit" -> {}
            "gain_gold" -> {
                val gold = (item.ability.extra["gold"]?.toString()?.toIntOrNull() ?: 3) * modifiers.goldMult.toInt()
                towers[ownSide].goldGained += gold
            }
            "bleed_on_crit" -> {}
        }

        checkBattleEnd()
        if (finished || !allowChains) return
        resolveChainTargets(ownSide, slot, item)
    }

    private fun sideHasType(side: Int, slot: Int, itemType: String): Boolean {
        val left = slot % 3 > 0 && slotHasType(side, slot - 1, itemType)
        val right = slot % 3 < 2 && slotHasType(side, slot + 1, itemType)
        return left || right
    }

    private fun slotHasType(side: Int, slot: Int, itemType: String): Boolean {
        if (slot < 0 || slot >= 9) return false
        val item = towers[side].items[slot] ?: return false
        return item.allItemTypes.contains(itemType)
    }

    private fun addBonus(item: CombatItem, stat: String, amount: Double, duration: String) {
        val bonuses = when (duration) {
            "run", "permanent" -> item.permanentBonusStats
            else -> item.temporaryBonusStats
        }
        bonuses[stat] = (bonuses[stat] ?: 0.0) + amount
    }

    private fun addBonusToSlot(side: Int, slot: Int, stat: String, amount: Double, duration: String) {
        if (slot < 0 || slot >= 9) return
        val target = towers[side].items[slot] ?: return
        addBonus(target, stat, amount, duration)
        towers[side].items[slot] = target
    }

    private fun addAilment(side: Int, ailment: Ailment, amount: Int) {
        if (amount <= 0) return
        towers[side].ailments[ailment] = (towers[side].ailments[ailment] ?: 0) + amount
    }

    private fun dealDamage(side: Int, amount: Double, bypassBlock: Boolean, allowReflect: Boolean = false): DamageResolution {
        val dmg = max(0.0, amount)
        var absorbed = 0.0
        if (!bypassBlock) {
            absorbed = min(towers[side].block, dmg)
            towers[side].block = max(0.0, towers[side].block - absorbed)
        }
        val hpDmg = dmg - absorbed
        val minHp = if (side == 0 && modifiers.immortal) 1.0 else 0.0
        towers[side].hp = max(minHp, towers[side].hp - hpDmg)
        if (allowReflect && side == 0 && hpDmg > 0.0 && modifiers.reflectFlat > 0.0) {
            val reflected = hpDmg * modifiers.reflectFlat / 100.0
            if (reflected > 0.0) {
                dealDamage(1, reflected, bypassBlock = false, allowReflect = false)
            }
        }
        return DamageResolution(hpDamage = hpDmg, absorbed = absorbed)
    }

    private fun heal(side: Int, amount: Double, allowOvercap: Boolean = true) {
        if (amount <= 0.0) return
        val maxHp = towers[side].maxHp
        val cap = maxHp * (if (allowOvercap && side == 0) modifiers.overheatCap else if (allowOvercap) 1.5 else 1.0)
        val before = towers[side].hp
        if (before < cap) {
            towers[side].hp = min(cap, before + amount)
        }
        if (towers[side].hp > before) dispatchEventAbilities(side, "heal")
    }

    private fun dispatchEventAbilities(side: Int, trigger: String, ailment: Ailment? = null, isCritical: Boolean? = null) {
        if (trigger == "heal" && dispatchingHealTrigger) return
        if (trigger == "debuff_applied" && dispatchingDebuffTrigger) return
        if (trigger == "heal") dispatchingHealTrigger = true
        if (trigger == "debuff_applied") dispatchingDebuffTrigger = true
        try {
            for (slot in 0 until 9) {
                val item = towers[side].items[slot] ?: continue
                val isSecondaryHeal = trigger == "heal" &&
                    item.ability.extra["secondary_trigger"]?.toString()?.removePrefix("on_") == "heal"
                if (normalizeTrigger(item.ability.trigger) != trigger && !isSecondaryHeal) continue
                if (isSecondaryHeal && normalizeTrigger(item.ability.trigger) != trigger) {
                    if (item.ability.extra["secondary_effect"]?.toString() == "block") {
                        towers[side].block += item.ability.extra["secondary_amount"]?.toString()?.toDoubleOrNull() ?: 0.0
                    }
                    continue
                }
                val requiredAilment = item.ability.extra["ailment"]?.toString()
                if (requiredAilment != null && (ailment == null || !ailment.name.equals(requiredAilment, true))) continue
                if (trigger == "crit" && item.ability.effectType != "chance_self_burn_on_non_crit" && isCritical != true) continue
                if (trigger == "crit" && item.ability.effectType == "chance_self_burn_on_non_crit" && isCritical == null) continue
                if (!conditionsPass(item.ability, towers[side], slot)) continue
                item.triggerCount++
                when (item.ability.effectType) {
                    "stat_buff", "gain_stat_if_position_type", "gain_self_stat" -> {
                        val stat = item.ability.extra["stat"]?.toString()
                            ?: item.ability.extra["stat_name"]?.toString() ?: "damage"
                        val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull() ?: 1.0
                        addBonus(item, stat, amount, item.ability.duration)
                    }
                    "ailment_on_crit" -> {
                        val name = item.ability.extra["ailment"]?.toString() ?: "burn"
                        val target = Ailment.values().firstOrNull { it.name.equals(name, true) }
                        val amount = item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 1
                        if (target != null) addAilment(1 - side, target, amount)
                    }
                    "chance_self_burn_on_non_crit" -> {
                        if (isCritical == true) {
                            addAilment(1 - side, Ailment.BURN, 1)
                        } else if (isCritical == false &&
                            Random.nextDouble() * 100.0 < (item.ability.extra["chance_percent"]?.toString()?.toDoubleOrNull() ?: 5.0)
                        ) {
                            addAilment(side, Ailment.BURN, item.ability.extra["burn"]?.toString()?.toIntOrNull() ?: 1)
                        }
                    }
                    "ailment_if_position_type", "left_magic_enemy_poison" -> {
                        val name = if (item.ability.effectType == "left_magic_enemy_poison") "poison"
                            else item.ability.extra["ailment"]?.toString() ?: "poison"
                        val target = Ailment.values().firstOrNull { it.name.equals(name, true) }
                        val amount = item.ability.extra["enemy_poison"]?.toString()?.toIntOrNull()
                            ?: item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 1
                        if (target != null) addAilment(1 - side, target, amount)
                    }
                    "heal_if_position_type", "heal_if_adjacent_type" -> {
                        val requiredType = item.ability.extra["required_item_type"]?.toString() ?: "Mascot"
                        val positions = item.ability.extra["conditions"] as? List<*>
                        val hasMatch = if (!positions.isNullOrEmpty()) {
                            conditionsPass(item.ability, towers[side], slot)
                        } else {
                            resolvePositions("adjacent", slot).any { slotHasType(side, it, requiredType) }
                        }
                        if (hasMatch) {
                            heal(side, item.ability.extra["heal"]?.toString()?.toDoubleOrNull() ?: 2.0)
                        }
                    }
                    "heal_per_enemy_poison", "heal_per_enemy_poison_and_cleanse" -> {
                        val poisonCount = towers[1 - side].ailments[Ailment.POISON] ?: 0
                        val perStack = item.ability.extra["heal_per_stack"]?.toString()?.toDoubleOrNull() ?: 2.0
                        val maxHeal = item.ability.extra["maximum_heal"]?.toString()?.toDoubleOrNull() ?: Double.POSITIVE_INFINITY
                        heal(side, min(poisonCount * perStack, maxHeal))
                        if (item.ability.effectType.endsWith("_and_cleanse")) {
                            Ailment.values().forEach { towers[side].ailments[it] = 0 }
                        }
                    }
                    "chain_trigger", "block_and_chain" -> {
                        if (item.ability.effectType == "block_and_chain") {
                            towers[side].block += item.ability.extra["block"]?.toString()?.toDoubleOrNull() ?: 0.0
                        }
                        val position = item.ability.extra["position"]?.toString() ?: "above"
                        val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
                        val requiredType = item.ability.extra["item_type"]?.toString()
                        if (targetSlot >= 0 && (requiredType == null || slotHasType(side, targetSlot, requiredType))) {
                            resolveChainBranch(side, slot, targetSlot)
                        }
                    }
                }
                towers[side].items[slot] = item
            }
        } finally {
            if (trigger == "heal") dispatchingHealTrigger = false
            if (trigger == "debuff_applied") dispatchingDebuffTrigger = false
        }
    }

    private fun resolveAilmentTick() {
        val anyAilments = (0..1).any { side ->
            (towers[side].ailments[Ailment.BURN] ?: 0) > 0 ||
                (towers[side].ailments[Ailment.BLEED] ?: 0) > 0 ||
                (towers[side].ailments[Ailment.POISON] ?: 0) > 0 ||
                (towers[side].ailments[Ailment.SHOCK] ?: 0) > 0
        }
        for (side in 0 until 2) {
            val burnStacks = towers[side].ailments[Ailment.BURN] ?: 0
            val bleedStacks = towers[side].ailments[Ailment.BLEED] ?: 0
            val combined = burnStacks + bleedStacks
            if (combined > 0) {
                dealDamage(side, combined.toDouble(), bypassBlock = false, allowReflect = false)
                checkBattleEnd()
                if (finished) return
            }
            towers[side].ailments[Ailment.BURN] = max(0, burnStacks - 1)
            if (bleedStacks > 0) {
                if (bleedHoldTicks[side] > 0) {
                    bleedHoldTicks[side]--
                } else {
                    towers[side].ailments[Ailment.BLEED] = max(0, bleedStacks - 1)
                }
            }
        }
        checkBattleEnd()
        if (finished) return

        for (side in 0 until 2) {
            val shockStacks = towers[side].ailments[Ailment.SHOCK] ?: 0
            if (shockStacks > 0) {
                val delay = shockStacks * 0.01
                val activeIndices = (0 until 9).filter { idx ->
                    val candidate = towers[side].items[idx]
                    candidate != null && candidate.active
                }
                if (activeIndices.isNotEmpty()) {
                    val pickedSlot = activeIndices.random()
                    towers[side].items[pickedSlot]?.let { item ->
                        item.nextActivationAt = max(item.nextActivationAt, elapsed) + delay
                        if (item.pendingMulticast > 0) {
                            item.nextMulticastAt = max(item.nextMulticastAt, elapsed) + delay
                        }
                        item.shockDelayTotal += delay
                        towers[side].items[pickedSlot] = item
                    }
                }
                towers[side].ailments[Ailment.SHOCK] = shockStacks - 1
            }
        }
        checkBattleEnd()
        if (finished) return

        for (side in 0 until 2) {
            val poisonStacks = towers[side].ailments[Ailment.POISON] ?: 0
            if (poisonStacks > 0) {
                dealDamage(side, poisonStacks.toDouble(), bypassBlock = true, allowReflect = false)
                checkBattleEnd()
                if (finished) return
                towers[side].ailments[Ailment.POISON] = poisonStacks - 1
            }
        }
        if (anyAilments) {
            log(elapsed, "Ailments dealt periodic damage", 0, "ailment")
        }
        checkBattleEnd()
    }

    private fun applyOvertimeTick() {
        for (side in 0 until 2) {
            val currentHp = towers[side].hp
            val dmg = currentHp * overtimeRatePercent / 100.0
            dealDamage(side, dmg, bypassBlock = false, allowReflect = false)
        }
        log(elapsed, "Overtime ${overtimeRatePercent.toInt()}% surge", 0, "overtime")
        checkBattleEnd()
    }

    private fun resolveBattleStart() {
        for (side in 0 until 2) {
            for (slot in 0 until 9) {
                if (finished) return
                val item = towers[side].items[slot] ?: continue
                val trig = normalizeTrigger(item.ability.trigger)
                if (trig != "battle_start") continue
                if (!conditionsPass(item.ability, towers[side], slot)) continue
                item.triggerCount++
                towers[side].items[slot] = item
                applyActivationAbility(side, 1 - side, slot, item, item.ability.effectType, allowChains = false)
                towers[side].items[slot] = item
            }
        }
    }

    private fun checkBattleEnd() {
        if (finished || battleEndStarted) return
        val playerDead = towers[0].hp <= 0.0 && !modifiers.immortal
        val enemyDead = towers[1].hp <= 0.0
        if (playerDead && enemyDead) {
            finish("PLAYER", "Both towers reached 0 HP at the same resolution.")
        } else if (enemyDead) {
            finish("PLAYER", "Enemy Siege reached 0 HP.")
        } else if (playerDead) {
            finish("ENEMY", "Your Siege reached 0 HP.")
        }
    }

    private fun finish(result: String, reason: String) {
        if (battleEndStarted || finished) return
        battleEndStarted = true
        winner = result
        finishReason = reason

        chainQueue.clear()
        resolvingChain = false
        for (side in 0 until 2) {
            for (slot in 0 until 9) {
                val item = towers[side].items[slot] ?: continue
                val mutableItem = item.copy(pendingMulticast = 0)
                towers[side].items[slot] = mutableItem
            }
        }

        for (slot in 0 until 9) {
            for (side in 0 until 2) {
                val item = towers[side].items[slot] ?: continue
                val trig = normalizeTrigger(item.ability.trigger)
                val secondaryTrigger = normalizeTrigger(item.ability.extra["battle_end_trigger"]?.toString() ?: "")
                val activeTrigger = if (secondaryTrigger.isNotBlank()) secondaryTrigger else trig
                val qualifies = when (activeTrigger) {
                    "battle_end" -> true
                    "battle_win" -> (side == 0 && winner == "PLAYER") || (side == 1 && winner == "ENEMY")
                    "battle_lose" -> (side == 0 && winner == "ENEMY") || (side == 1 && winner == "PLAYER")
                    else -> false
                }
                if (qualifies) {
                    applyBattleEndAbility(side, slot, item)
                }
            }
        }
        finished = true
        log(elapsed, "$result wins! $reason", if (result == "PLAYER") 0 else 1, "end")
    }

    private fun applyBattleEndAbility(side: Int, slot: Int, item: CombatItem) {
        if (!conditionsPass(item.ability, towers[side], slot)) return
        item.triggerCount++
        val maxHpBonus = item.ability.extra["max_hp_bonus"]?.toString()?.toDoubleOrNull()
            ?: item.ability.extra["battle_end_amount"]?.toString()?.toDoubleOrNull()
            ?: if (item.ability.effectType == "max_hp" || item.ability.extra["battle_end_effect"] == "max_hp") {
                item.ability.extra["amount"]?.toString()?.toDoubleOrNull()
            } else null
        if (maxHpBonus != null) {
            changeMaxHp(side, maxHpBonus)
        }
        if (item.ability.effectType == "permanent_charge") {
            val position = item.ability.extra["position"]?.toString() ?: "above"
            val targetSlot = resolvePositions(position, slot).firstOrNull() ?: -1
            val target = towers[side].items.getOrNull(targetSlot)
            if (target != null && target.maxCharges > 0) {
                val amount = item.ability.extra["amount"]?.toString()?.toIntOrNull() ?: 1
                target.maxCharges += amount
                target.charges += amount
                target.active = target.charges > 0
                towers[side].items[targetSlot] = target
            }
        }
        if (item.ability.effectType in setOf("gain_stat_if_position_type", "gain_self_stat", "stat_buff")) {
            val statName = item.ability.extra["stat_name"]?.toString()
                ?: item.ability.extra["stat"]?.toString()
            val amount = item.ability.extra["amount"]?.toString()?.toDoubleOrNull()
            if (statName != null && amount != null) addBonus(item, statName, amount, "permanent")
        }
        val permanentBuffs = item.ability.extra["permanent_buffs"] as? Map<*, *> ?: emptyMap<Any?, Any?>()
        for ((statName, amount) in permanentBuffs) {
            addBonus(item, statName.toString(), amount.toString().toDoubleOrNull() ?: 0.0, "permanent")
        }
        towers[side].items[slot] = item
    }

    private fun changeMaxHp(side: Int, amount: Double) {
        if (amount == 0.0) return
        val oldMax = towers[side].maxHp
        val newMax = max(1.0, oldMax + amount)
        val actualChange = newMax - oldMax
        towers[side].maxHp = newMax
        val newHp = towers[side].hp + actualChange
        val overcapLimit = newMax * (if (side == 0) modifiers.overheatCap else 1.5)
        towers[side].hp = max(0.0, min(newHp, overcapLimit))
        if (side == 0) {
            playerMaxHpDelta += actualChange
            newMaxTowerHp = newMax.toInt()
        }
        checkBattleEnd()
    }

    private fun normalizeTrigger(trigger: String): String {
        var t = trigger.lowercase().trim().replace(" ", "_")
        return if (t.startsWith("on_")) t.substring(3) else t
    }

    private fun log(
        time: Double,
        message: String,
        side: Int,
        type: String,
        slot: Int = -1,
        damageDealt: Double = 0.0,
        isCrit: Boolean = false,
    ) {
        val p = towers.getOrNull(0)
        val e = towers.getOrNull(1)
        log.add(
            CombatEvent(
                time = time,
                message = message,
                side = side,
                type = type,
                slot = slot,
                playerHp = p?.hp ?: 0.0,
                playerMaxHp = p?.maxHp ?: 0.0,
                playerBlock = p?.block ?: 0.0,
                playerAilments = p?.ailments?.mapKeys { it.key.name.lowercase() }?.mapValues { it.value } ?: emptyMap(),
                enemyHp = e?.hp ?: 0.0,
                enemyMaxHp = e?.maxHp ?: 0.0,
                enemyBlock = e?.block ?: 0.0,
                enemyAilments = e?.ailments?.mapKeys { it.key.name.lowercase() }?.mapValues { it.value } ?: emptyMap(),
                damageDealt = damageDealt,
                isCrit = isCrit,
            ),
        )
    }

    private fun randomize() {}

    private data class ChainBranch(val side: Int, val sourceSlot: Int, val targetSlot: Int)

    private fun resolveChainTargets(side: Int, sourceSlot: Int, sourceItem: CombatItem) {
        val rawTargets = sourceItem.ability.extra["chain_targets"] as? List<*> ?: emptyList<Any?>()
        val targets = mutableListOf<Int>()
        for (raw in rawTargets) {
            var targetSlot = -1
            when (raw) {
                is Int -> targetSlot = raw
                is String -> {
                    targetSlot = when (raw) {
                        "left" -> if (sourceSlot % 3 > 0) sourceSlot - 1 else -1
                        "right" -> if (sourceSlot % 3 < 2) sourceSlot + 1 else -1
                        "above" -> if (sourceSlot >= 3) sourceSlot - 3 else -1
                        "below" -> if (sourceSlot < 6) sourceSlot + 3 else -1
                        else -> -1
                    }
                }
            }
            if (targetSlot in 0 until 9 && targetSlot != sourceSlot) targets.add(targetSlot)
        }
        targets.sort()
        for (ts in targets.asReversed()) chainQueue.add(0, ChainBranch(side, sourceSlot, ts))
        if (resolvingChain) return
        resolvingChain = true
        while (chainQueue.isNotEmpty() && !finished) {
            val branch = chainQueue.removeAt(0)
            resolveChainBranch(branch.side, branch.sourceSlot, branch.targetSlot)
        }
        resolvingChain = false
        chainQueue.clear()
    }

    private fun resolveChainBranch(side: Int, sourceSlot: Int, targetSlot: Int) {
        if (finished || targetSlot == sourceSlot) return
        val target = towers[side].items[targetSlot] ?: return
        if (!target.active) return
        if (target.charges == 0) return
        val ability = target.ability
        val trig = normalizeTrigger(ability.trigger)
        if (trig in setOf("battle_start", "battle_end", "battle_win", "battle_lose")) return
        val mutableTarget = target.copy(triggerCount = target.triggerCount + 1)
        towers[side].items[targetSlot] = mutableTarget
        if (!conditionsPass(ability, towers[side], targetSlot)) {
            towers[side].items[targetSlot] = target
            return
        }
        applyActivationAbility(side, 1 - side, targetSlot, mutableTarget, ability.effectType)
    }

    private fun adjacentSlot(slot: Int, position: String): Int {
        return when (position) {
            "left" -> if (slot % 3 > 0) slot - 1 else -1
            "right" -> if (slot % 3 < 2) slot + 1 else -1
            "above" -> if (slot >= 3) slot - 3 else -1
            "below" -> if (slot < 6) slot + 3 else -1
            else -> -1
        }
    }

    private fun isValidAdjacent(origin: Int, target: Int): Boolean {
        if (target < 0 || target >= 9) return false
        return target == origin - 3 ||
            target == origin + 3 ||
            (target == origin - 1 && origin % 3 > 0) ||
            (target == origin + 1 && origin % 3 < 2)
    }

    private fun conditionsPass(ability: CombatAbility, tower: TowerCombatState, sourceSlot: Int): Boolean {
        val conditions = ability.extra["conditions"] as? List<*> ?: emptyList<Any?>()
        if (conditions.isEmpty()) return true
        val logic = (ability.extra["logic"] as? String ?: "AND").uppercase()
        var matches = 0
        for (raw in conditions) {
            val cond = raw as? Map<*, *> ?: emptyMap<Any?, Any?>()
            var result = conditionMatches(cond, tower, sourceSlot)
            if (cond["negate"] == true) result = !result
            if (result) {
                matches++
                if (logic == "OR") return true
            } else if (logic != "OR") {
                return false
            }
        }
        return if (logic == "OR") matches > 0 else true
    }

    private fun conditionMatches(cond: Map<*, *>, tower: TowerCombatState, sourceSlot: Int): Boolean {
        if (cond.containsKey("empty_slots")) {
            return compare(tower.items.count { it == null }.toDouble(),
                cond["operator"] as? String ?: ">=", cond["empty_slots"].toString().toDouble())
        }
        if (cond.containsKey("count_item_type")) {
            val expected = cond["count_item_type"].toString()
            val count = tower.items.count { it != null && it.allItemTypes.contains(expected) }.toDouble()
            return compare(count, cond["operator"] as? String ?: ">=", (cond["value"] ?: 1).toString().toDouble())
        }
        if (cond.containsKey("count_unit_tag")) {
            val expected = cond["count_unit_tag"].toString()
            val count = tower.items.count { it != null && it.unitTag == expected }.toDouble()
            return compare(count, cond["operator"] as? String ?: ">=", (cond["value"] ?: 1).toString().toDouble())
        }
        if (cond.containsKey("trigger_count")) {
            val src = tower.items[sourceSlot] ?: return false
            return compare(src.triggerCount.toDouble(), cond["operator"] as? String ?: ">=", cond["trigger_count"].toString().toDouble())
        }

        val positions = resolvePositions((cond["position"] ?: cond["target"] ?: "self").toString(), sourceSlot)

        if (cond.containsKey("tower_stat")) {
            val statName = cond["tower_stat"].toString()
            val statValue = when (statName) {
                "max_hp" -> tower.maxHp
                "hp" -> tower.hp
                "block" -> tower.block
                else -> 0.0
            }
            return compare(statValue, cond["operator"] as? String ?: ">=", cond["value"].toString().toDouble())
        }
        if (cond.containsKey("hp_percent")) {
            val maxHp = max(1.0, tower.maxHp)
            val pct = tower.hp / maxHp * 100.0
            return compare(pct, cond["operator"] as? String ?: ">=", cond["hp_percent"].toString().toDouble())
        }
        if (cond.containsKey("tower_ailment")) {
            val ailmentName = cond["tower_ailment"].toString()
            val ailment = when (ailmentName) {
                "poison" -> Ailment.POISON
                "burn" -> Ailment.BURN
                "bleed" -> Ailment.BLEED
                "shock" -> Ailment.SHOCK
                else -> return false
            }
            val value = (tower.ailments[ailment] ?: 0).toDouble()
            return compare(value, cond["operator"] as? String ?: ">=", cond["value"].toString().toDouble())
        }

        for (targetSlot in positions) {
            if (targetSlot < 0 || targetSlot >= 9) continue
            val item = tower.items[targetSlot] ?: continue
            val types = item.allItemTypes
            if (cond.containsKey("item_type") && !types.contains(cond["item_type"].toString())) continue
            val allTypes = (cond["item_types_all"] as? List<*> ?: emptyList<Any?>())
            if (allTypes.any { !types.contains(it.toString()) }) continue
            val anyTypes = (cond["item_types_any"] as? List<*> ?: emptyList<Any?>())
            if (anyTypes.isNotEmpty() && !anyTypes.any { types.contains(it.toString()) }) continue
            if (cond.containsKey("unit_tag") && item.unitTag != cond["unit_tag"].toString()) continue
            if (cond.containsKey("stat")) {
                val statName = cond["stat"].toString()
                val stats = item.baseStats
                val bonus = item.temporaryBonusStats[statName] ?: 0.0
                val perm = item.permanentBonusStats[statName] ?: 0.0
                val run = item.runBonusStats[statName] ?: 0.0
                val base = when (statName) {
                    "damage" -> stats.damage
                    "cooldown" -> stats.cooldown
                    "crit" -> stats.crit
                    "crit_resistance" -> stats.critResistance
                    "multicast" -> stats.multicast.toDouble()
                    "poison" -> stats.poison.toDouble()
                    "burn" -> stats.burn.toDouble()
                    "bleed" -> stats.bleed.toDouble()
                    "shock" -> stats.shock.toDouble()
                    "shield" -> stats.shield
                    "heal" -> stats.heal
                    "lifesteal" -> stats.lifesteal
                    else -> 0.0
                }
                val statValue = base + bonus + perm + run
                if (!compare(statValue, cond["operator"] as? String ?: ">=", cond["value"].toString().toDouble())) continue
            }
            if (cond.containsKey("charges_state")) {
                val charge = item.charges
                val state = cond["charges_state"].toString()
                if (state == "remaining" && charge == 0) continue
                if (state == "empty" && charge != 0) continue
            }
            if (cond.containsKey("active") && item.active != (cond["active"] == true)) continue
            if (cond.containsKey("buff_stat")) {
                val buffName = cond["buff_stat"].toString()
                val kind = (cond["buff_kind"] as? String ?: "any")
                val hasBuff = when (kind) {
                    "permanent" -> (item.permanentBonusStats[buffName] ?: 0.0) != 0.0
                    "temporary" -> (item.temporaryBonusStats[buffName] ?: 0.0) != 0.0
                    else -> (item.temporaryBonusStats[buffName] ?: 0.0) != 0.0 || (item.permanentBonusStats[buffName] ?: 0.0) != 0.0
                }
                if (!hasBuff) continue
            }
            return true
        }
        return false
    }

    private fun resolvePositions(position: String, sourceSlot: Int): List<Int> {
        return when (position) {
            "self" -> listOf(sourceSlot)
            "left", "immediately_left" -> if (sourceSlot % 3 > 0) listOf(sourceSlot - 1) else emptyList()
            "right", "immediately_right" -> if (sourceSlot % 3 < 2) listOf(sourceSlot + 1) else emptyList()
            "above", "immediately_above" -> if (sourceSlot >= 3) listOf(sourceSlot - 3) else emptyList()
            "side" -> listOfNotNull(if (sourceSlot % 3 > 0) sourceSlot - 1 else null, if (sourceSlot % 3 < 2) sourceSlot + 1 else null)
            "below", "immediately_below" -> if (sourceSlot < 6) listOf(sourceSlot + 3) else emptyList()
            "adjacent" -> {
                val result = mutableListOf<Int>()
                if (sourceSlot >= 3) result.add(sourceSlot - 3)
                if (sourceSlot % 3 > 0) result.add(sourceSlot - 1)
                if (sourceSlot % 3 < 2) result.add(sourceSlot + 1)
                if (sourceSlot < 6) result.add(sourceSlot + 3)
                result
            }
            else -> emptyList()
        }
    }

    private fun compare(actual: Double, op: String, expected: Double): Boolean {
        return when (op) {
            ">" -> actual > expected
            ">=" -> actual >= expected
            "<" -> actual < expected
            "<=" -> actual <= expected
            "==", "=" -> abs(actual - expected) < 0.0001
            "!=" -> abs(actual - expected) >= 0.0001
            else -> false
        }
    }

    fun getEvents(): List<CombatEvent> {
        return log.toList()
    }

    fun getTemporaryBonusStats(side: Int): Map<Int, Map<String, Double>> {
        val items = towers.getOrNull(side)?.items ?: return emptyMap()
        return items.mapIndexedNotNull { slot, item ->
            item?.temporaryBonusStats
                ?.takeIf { it.isNotEmpty() }
                ?.let { slot to it.toMap() }
        }.toMap()
    }

    fun getTowerSnapshot(side: Int): TowerSnapshot {
        if (side < 0 || side >= towers.size) {
            return TowerSnapshot(0.0, 0.0, 0.0, emptyMap())
        }
        val tower = towers[side]
        return TowerSnapshot(
            hp = tower.hp,
            maxHp = tower.maxHp,
            block = tower.block,
            ailments = tower.ailments.mapKeys { it.key.name.lowercase() }.mapValues { it.value }
        )
    }
}
