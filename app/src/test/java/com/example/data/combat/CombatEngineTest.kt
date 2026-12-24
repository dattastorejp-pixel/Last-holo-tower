package com.example.data.combat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatEngineTest {

  private fun item(
    id: String,
    damage: Double = 0.0,
    cooldown: Double = 1.0,
    charge: Int = -1,
    multicast: Int = 0,
    abilityEffect: String = "on_trigger_gain_block",
    block: Double = 0.0,
    crit: Double = 0.0,
    shock: Int = 0,
    abilityExtra: Map<String, Any> = emptyMap()
  ): CombatItem {
    return CombatItem(
      itemId = id,
      name = id,
      unitTag = "Test",
      itemTypes = listOf("Mascot"),
      rarity = "Common",
      cost = 10,
      baseStats = CombatStats(
        damage = damage,
        cooldown = cooldown,
        charge = charge,
        crit = crit,
        crit_multiplier_bonus = 0.0,
        multicast = multicast,
        poison = 0,
        burn = 0,
        bleed = 0,
        shock = shock,
        shield = block,
        heal = 0.0,
        lifesteal = 0.0
      ),
      ability = CombatAbility(abilityEffect, extra = abilityExtra),
      charges = charge,
      maxCharges = charge,
      active = true,
      nextActivationAt = cooldown,
      pendingMulticast = 0,
      nextMulticastAt = 0.0,
      triggerCount = 0,
      shockDelayTotal = 0.0
    )
  }

  @Test
  fun `player with high damage defeats enemy quickly`() {
    val engine = CombatEngine()
    val player = listOf(item("p1", damage = 9999.0, cooldown = 0.5))
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("PLAYER", result.winner)
    assertTrue(result.durationSeconds <= 60.0)
  }

  @Test
  fun `enemy with high damage defeats player`() {
    val engine = CombatEngine()
    val player = listOf(item("p1", damage = 0.0, cooldown = 999.0))
    val enemy = listOf(item("e1", damage = 9999.0, cooldown = 0.5))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("ENEMY", result.winner)
  }

  @Test
  fun `low damage battle resolves through overtime`() {
    val engine = CombatEngine()
    val player = listOf(item("p1", damage = 1.0, cooldown = 1.0))
    val enemy = listOf(item("e1", damage = 1.0, cooldown = 1.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertTrue("Expected battle to continue into overtime", result.durationSeconds > 60.0)
  }

  @Test
  fun `multicast item fires extra attacks`() {
    val engine = CombatEngine()
    val player = listOf(item("p1", damage = 10.0, cooldown = 0.5, multicast = 2))
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 1000.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `empty player tower loses to any enemy`() {
    val engine = CombatEngine()
    val player = emptyList<CombatItem>()
    val enemy = listOf(item("e1", damage = 5.0, cooldown = 1.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("ENEMY", result.winner)
  }

  @Test
  fun `consumable_add_stats applies permanent buff to self`() {
    val engine = CombatEngine()
    val consumable = item(
      "consumable_1",
      damage = 5.0,
      cooldown = 1.0,
      charge = 1,
      abilityEffect = "consumable_add_stats",
      abilityExtra = mapOf(
        "target" to "self",
        "stat_name" to "damage",
        "amount" to 10.0,
        "duration" to "permanent"
      )
    )
    val player = listOf(consumable)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)

    // Consumable should have permanent damage bonus of 10
    val permBonus = result.permanentBonuses["consumable_1"]
    assertTrue("Expected permanent bonus for consumable_1", permBonus != null)
    assertEquals(10.0, permBonus!!["damage"] ?: 0.0, 0.001)
  }

  @Test
  fun `two adjacent Baelz Chaos Dice each gain their own temporary multicast`() {
    val ability = CombatAbilityData.fromLegacyDescription(
      "On trigger: Gain +1 Multicast if adjacent item is Gear."
    )
    val firstDice = item("bae_1", damage = 0.0, cooldown = 0.5).copy(
      itemTypes = listOf("Gear"),
      ability = ability,
    )
    val secondDice = item("bae_2", damage = 0.0, cooldown = 0.5).copy(
      itemTypes = listOf("Gear"),
      ability = ability,
    )
    val engine = CombatEngine()
    engine.beginBattle(
      playerItems = listOf(firstDice, secondDice),
      enemyItems = listOf(item("enemy", damage = 0.0, cooldown = 999.0)),
      playerMaxHp = 1000.0,
      enemyMaxHp = 1000.0,
    )

    // Combat activations have a 1.0s minimum cooldown, even when the item data is lower.
    engine.step(1.05)

    val bonuses = engine.getTemporaryBonusStats(0)
    assertEquals(1.0, bonuses[0]?.get("multicast") ?: 0.0, 0.001)
    assertEquals(1.0, bonuses[1]?.get("multicast") ?: 0.0, 0.001)
  }

  @Test
  fun `on crit stat buff is dispatched and persists`() {
    val engine = CombatEngine()
    val critter = item("crit_event", damage = 5000.0, cooldown = 0.5, crit = 100.0).copy(
      ability = CombatAbility(
        effectType = "stat_buff",
        trigger = "on_crit",
        duration = "permanent",
        extra = mapOf("stat" to "damage", "amount" to 3.0),
      ),
    )
    val result = engine.startBattle(
      playerItems = listOf(critter),
      enemyItems = listOf(item("target", damage = 0.0, cooldown = 999.0)),
      playerMaxHp = 100.0,
    )
    assertEquals(3.0, result.permanentBonuses["crit_event"]?.get("damage") ?: 0.0, 0.001)
  }

  @Test
  fun `on debuff applied stat buff is dispatched for matching ailment`() {
    val engine = CombatEngine()
    val poisoner = item("poison_event", damage = 5000.0, cooldown = 0.5).copy(
      baseStats = item("poison_event_stats").baseStats.copy(poison = 2),
      ability = CombatAbility(
        effectType = "stat_buff",
        trigger = "on_debuff_applied",
        duration = "permanent",
        extra = mapOf("ailment" to "poison", "stat" to "damage", "amount" to 1.0),
      ),
    )
    val result = engine.startBattle(
      playerItems = listOf(poisoner),
      enemyItems = listOf(item("target", damage = 0.0, cooldown = 999.0)),
      playerMaxHp = 100.0,
      enemyMaxHp = 10000.0,
    )
    assertTrue((result.permanentBonuses["poison_event"]?.get("damage") ?: 0.0) > 0.0)
  }

  @Test
  fun `on heal stat buff is dispatched only after actual healing`() {
    val engine = CombatEngine()
    val healer = item("heal_event", damage = 0.0, cooldown = 1.0).copy(
      baseStats = item("heal_event_stats").baseStats.copy(heal = 10.0),
      ability = CombatAbility(
        effectType = "stat_buff",
        trigger = "on_heal",
        duration = "current_battle",
        extra = mapOf("stat" to "damage", "amount" to 2.0),
      ),
    )
    engine.beginBattle(
      playerItems = listOf(healer),
      enemyItems = listOf(item("enemy", damage = 50.0, cooldown = 1.0)),
      playerMaxHp = 100.0,
      enemyMaxHp = 10000.0,
    )
    engine.step(2.1)
    assertEquals(2.0, engine.getTemporaryBonusStats(0)[0]?.get("damage") ?: 0.0, 0.001)
  }

  @Test
  fun `on_trigger_gain_block adds block to tower`() {
    val engine = CombatEngine()
    val blockItem = item("blocker", damage = 0.0, cooldown = 0.5, block = 5.0, abilityEffect = "on_trigger_gain_block", abilityExtra = mapOf("block_bonus" to 5.0))
    val player = listOf(blockItem)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `adjacent_type_count_shield gives shield per adjacent matching type`() {
    val engine = CombatEngine()
    // Slot 0: shield item, Slot 1: adjacent Mascot
    val shieldItem = item("shield", damage = 0.0, cooldown = 0.5, abilityEffect = "adjacent_type_count_shield", abilityExtra = mapOf("required_item_type" to "Mascot", "shield_per_matching_item" to 2))
    val mascotItem = item("mascot", damage = 1.0, cooldown = 999.0)
    val player = listOf(shieldItem, mascotItem)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `gain_gold adds gold to tower`() {
    val engine = CombatEngine()
    val goldItem = item("gold_item", damage = 0.0, cooldown = 0.5, abilityEffect = "gain_gold", abilityExtra = mapOf("gold" to 10))
    val player = listOf(goldItem)
    val enemy = listOf(item("e1", damage = 9999.0, cooldown = 999.0)) // enemy never attacks
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    // Player wins because enemy never attacks (cooldown 999s > 60s battle)
    assertEquals("PLAYER", result.winner)
    assertTrue(result.playerGoldGained >= 10)
  }

  @Test
  fun `restore_right_charge restores charge to right item`() {
    val engine = CombatEngine()
    val charger = item("charger", damage = 0.0, cooldown = 0.5, charge = 1, abilityEffect = "restore_right_charge", abilityExtra = mapOf("charge_restore" to 1))
    val receiver = item("receiver", damage = 50.0, cooldown = 999.0, charge = 0) // starts with 0 charges, inactive
    val player = listOf(charger, receiver)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `self_and_enemy_shock_ramp applies shock to both sides`() {
    val engine = CombatEngine()
    val shockItem = item("shock", damage = 0.0, cooldown = 0.5, shock = 2, abilityEffect = "self_and_enemy_shock_ramp", abilityExtra = mapOf("self_initial_shock" to 2))
    val player = listOf(shockItem)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `burn_per_adjacent_tag burns adjacent same-tag items`() {
    val engine = CombatEngine()
    val burner = itemWithTag("burner", "Test", damage = 0.0, cooldown = 0.5, abilityEffect = "burn_per_adjacent_tag", abilityExtra = mapOf("unit_tag" to "Test", "burn_per_matching_item" to 1))
    val adjacent = itemWithTag("adjacent", "Test", damage = 0.0, cooldown = 999.0)
    val player = listOf(burner, adjacent)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `reduce_own_remaining_cooldown speeds up next activation`() {
    val engine = CombatEngine()
    val reducer = item("reducer", damage = 10.0, cooldown = 2.0, abilityEffect = "reduce_own_remaining_cooldown", abilityExtra = mapOf("cooldown_reduction" to 0.5))
    val player = listOf(reducer)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 1000.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `buff_left_item_damage buffs left neighbor`() {
    val engine = CombatEngine()
    val buffer = item("buffer", damage = 0.0, cooldown = 0.5, abilityEffect = "buff_left_item_damage", abilityExtra = mapOf("damage_bonus" to 10.0))
    val receiver = item("receiver", damage = 5.0, cooldown = 0.5)
    // buffer at slot 1, receiver at slot 0 (left of buffer)
    val player = listOf(receiver, buffer)
    val enemy = listOf(item("e1", damage = 9999.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 1000.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `crit_multiplier_bonus increases crit damage`() {
    val engine = CombatEngine()
    val critItem = item("crit", damage = 10.0, cooldown = 0.1, crit = 100.0, abilityEffect = "on_trigger_gain_block")
    // Manually set crit_multiplier_bonus
    val critItemWithBonus = critItem.copy(
      baseStats = critItem.baseStats.copy(crit_multiplier_bonus = 1.0) // 3x crit multiplier
    )
    val player = listOf(critItemWithBonus)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 1000.0)
    assertEquals("PLAYER", result.winner)
  }

  // Helper to create item with custom unitTag
  private fun itemWithTag(
    id: String,
    unitTag: String,
    damage: Double = 0.0,
    cooldown: Double = 1.0,
    charge: Int = -1,
    abilityEffect: String = "on_trigger_gain_block",
    abilityExtra: Map<String, Any> = emptyMap()
  ): CombatItem {
    return CombatItem(
      itemId = id,
      name = id,
      unitTag = unitTag,
      itemTypes = listOf("Mascot"),
      rarity = "Common",
      cost = 10,
      baseStats = CombatStats(
        damage = damage,
        cooldown = cooldown,
        charge = charge,
        crit = 0.0,
        crit_multiplier_bonus = 0.0,
        multicast = 0,
        poison = 0,
        burn = 0,
        bleed = 0,
        shock = 0,
        shield = 0.0,
        heal = 0.0,
        lifesteal = 0.0
      ),
      ability = CombatAbility(abilityEffect, extra = abilityExtra),
      charges = charge,
      maxCharges = charge,
      active = true,
      nextActivationAt = cooldown,
      pendingMulticast = 0,
      nextMulticastAt = 0.0,
      triggerCount = 0,
      shockDelayTotal = 0.0
    )
  }

  @Test
  fun `burn_per_adjacent_tag only burns matching tag`() {
    val engine = CombatEngine()
    val burner = itemWithTag("burner", "Gen4", abilityEffect = "burn_per_adjacent_tag", abilityExtra = mapOf("unit_tag" to "Gen4", "burn_per_matching_item" to 1))
    val matchingAdjacent = itemWithTag("adj_match", "Gen4", damage = 0.0, cooldown = 999.0)
    val nonMatchingAdjacent = itemWithTag("adj_nonmatch", "Gen1", damage = 0.0, cooldown = 999.0)
    // burner at slot 1, matching at slot 0, non-matching at slot 2
    val player = listOf(matchingAdjacent, burner, nonMatchingAdjacent)
    val enemy = listOf(item("e1", damage = 0.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertEquals("PLAYER", result.winner)
  }

  @Test
  fun `chance_self_burn_on_non_crit can apply self burn`() {
    val engine = CombatEngine()
    val burnItem = item("burn_self", damage = 0.0, cooldown = 0.1, crit = 0.0, abilityEffect = "chance_self_burn_on_non_crit", abilityExtra = mapOf("chance_percent" to 100.0, "burn" to 1))
    val player = listOf(burnItem)
    val enemy = listOf(item("e1", damage = 9999.0, cooldown = 999.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    // Should complete without error
    assertTrue(result.winner.isNotEmpty())
  }

  private fun typedItem(
    id: String,
    itemType: String,
    damage: Double = 0.0,
    cooldown: Double = 1.0,
    crit: Double = 0.0,
    block: Double = 0.0,
    heal: Double = 0.0,
    lifesteal: Double = 0.0,
    burn: Int = 0,
    bleed: Int = 0,
    shock: Int = 0,
    abilityEffect: String = "none",
    abilityExtra: Map<String, Any> = emptyMap(),
  ): CombatItem {
    return item(
      id = id,
      damage = damage,
      cooldown = cooldown,
      crit = crit,
      block = block,
      shock = shock,
      abilityEffect = abilityEffect,
      abilityExtra = abilityExtra,
    ).copy(
      itemTypes = listOf(itemType),
      baseStats = CombatStats(
        damage = damage,
        cooldown = cooldown,
        charge = -1,
        crit = crit,
        crit_multiplier_bonus = 0.0,
        multicast = 0,
        poison = 0,
        burn = burn,
        bleed = bleed,
        shock = shock,
        shield = block,
        heal = heal,
        lifesteal = lifesteal,
      ),
    )
  }

  @Test
  fun `tower 3x3 preserves null slots so slot 3 has no left neighbor`() {
    val engine = CombatEngine()
    val receiver = item("receiver", damage = 10.0, cooldown = 1.0)
    val buffer = item(
      "buffer",
      damage = 0.0,
      cooldown = 1.0,
      abilityEffect = "buff_left_item_damage",
      abilityExtra = mapOf("damage_bonus" to 100.0),
    )
    // Slot 2 is top-right; slot 3 is row 1 col 0 (has no left neighbor).
    val playerSlots = listOf<CombatItem?>(
      null, null, receiver,
      buffer, null, null,
      null, null, null,
    )
    val enemySlots = listOf<CombatItem?>(item("dummy", damage = 0.0, cooldown = 999.0))

    engine.beginBattle(playerSlots, enemySlots, playerMaxHp = 500.0, enemyMaxHp = 500.0)
    engine.step(2.05)
    val enemySnap = engine.getTowerSnapshot(1)
    // receiver deals 10.0 twice (t=1.0s, t=2.0s); buffer did NOT buff slot 2 across row boundary.
    assertEquals(480.0, enemySnap.hp, 0.01)
  }

  @Test
  fun `trait modifiers apply once in CombatEngine and never boost enemy`() {
    val entity = com.example.data.db.GameItemEntity(
      id = 1,
      name = "Test Blade",
      drawableKey = "test_weapon",
      damage = 100,
      cooldown = 1.0,
      tags = "Test",
      packId = "gen0",
      itemType = "Weapon",
      cost = 10,
      ability = "",
      rarityTierName = "ZERO_BLUE",
    )
    val owned = com.example.data.db.OwnedItem(entity, 10)
    val combatPlayerItem = BattleRunner.toCombatItem(owned)
    val combatEnemyItem = BattleRunner.toCombatItem(owned)
    val mods = com.example.data.TraitModifiers(damageMult = 1.15)

    // BattleRunner.toCombatItem leaves baseStats unbuffed (100.0) so modifiers aren't doubled.
    assertEquals(100.0, combatPlayerItem.baseStats.damage, 0.01)

    val engine = CombatEngine()
    engine.beginBattle(listOf(combatPlayerItem), listOf(combatEnemyItem), playerMaxHp = 1000.0, enemyMaxHp = 1000.0, mods = mods)
    engine.step(1.05)

    // Enemy took 115.0 (single +15% bonus -> 885.0, NOT 132.25).
    // Empty catalogue abilities are no-ops; player takes the full unbuffed 100.0 hit.
    assertEquals(900.0, engine.getTowerSnapshot(0).hp, 0.01)
    assertEquals(885.0, engine.getTowerSnapshot(1).hp, 0.01)
  }

  @Test
  fun `base crit deals 2x damage and critDamageMult scales multiplicatively`() {
    val engine = CombatEngine()
    val critSword = item("crit_sword", damage = 50.0, cooldown = 1.0, crit = 100.0)
    val dummy = item("dummy", damage = 0.0, cooldown = 999.0)

    engine.beginBattle(listOf(critSword), listOf(dummy), playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    engine.step(1.05)
    assertEquals(900.0, engine.getTowerSnapshot(1).hp, 0.01) // 50 * 2.0 = 100

    val mods = com.example.data.TraitModifiers(critDamageMult = 1.25)
    engine.beginBattle(listOf(critSword), listOf(dummy), playerMaxHp = 1000.0, enemyMaxHp = 1000.0, mods = mods)
    engine.step(1.05)
    assertEquals(875.0, engine.getTowerSnapshot(1).hp, 0.01) // 50 * 2.0 * 1.25 = 125
  }

  @Test
  fun `boss traits increase player damage vs Yagoo and reduce Yagoo damage via bossResist`() {
    val bossSlayer = com.example.data.TraitCatalog.getTrait("trait_boss_slayer")!!
    val bossResist = com.example.data.TraitCatalog.getTrait("trait_boss_resistant")!!
    val mods = com.example.data.TraitModifierCalculator.calculate(
      listOf(
        com.example.data.ActiveTrait(bossSlayer, 1), // +40% boss damage
        com.example.data.ActiveTrait(bossResist, 1), // -30% boss damage taken
      )
    )
    assertEquals(1.0, mods.enemyDamageMult, 0.001)
    assertEquals(1.40, mods.bossDamageMult, 0.001)
    assertEquals(0.30, mods.bossResist, 0.001)

    val player = listOf(typedItem("p_hit", "Weapon", damage = 100.0, cooldown = 1.0))
    val boss = listOf(typedItem("yagoo_god", "Boss Relic", damage = 100.0, cooldown = 1.0))
    val engine = CombatEngine()
    engine.beginBattle(player, boss, playerMaxHp = 1000.0, enemyMaxHp = 1000.0, mods = mods, isBoss = true)
    engine.step(1.05)

    // Player dealt 100 * 1.40 = 140 -> boss HP 860
    // Boss dealt 100 * (1 - 0.30) = 70 -> player HP 930
    assertEquals(860.0, engine.getTowerSnapshot(1).hp, 0.01)
    assertEquals(930.0, engine.getTowerSnapshot(0).hp, 0.01)
  }

  @Test
  fun `lifesteal includes blocked damage and never overcaps`() {
    val engine = CombatEngine()
    // Cooldowns clamp to min 1.0s.
    // t=1.0s: Player hits for 20 (enemy block=0), no overcap heal (stays 1000). Enemy gains 100 block, hits for 50 -> pHp 950.
    // t=2.0s: Player hits for 20 (100% absorbed by enemy block) -> Bible §9 lifesteal heals +20 -> pHp 970. Enemy hits for 50 -> pHp 920.
    val player = listOf(typedItem("vamp", "Weapon", damage = 20.0, cooldown = 1.0, lifesteal = 100.0))
    val enemy = listOf(typedItem("tank", "Gear", damage = 50.0, cooldown = 1.0, block = 100.0))

    engine.beginBattle(player, enemy, playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    engine.step(2.05)

    assertEquals(920.0, engine.getTowerSnapshot(0).hp, 0.01)
  }

  @Test
  fun `reflect, burnChain, bleedExtraSeconds, shockChain, immortal, and type synergies apply accurately`() {
    val engine = CombatEngine()

    // Test Immortal prevents death and Reflect returns unblocked damage (min cooldown 1.0s)
    val immortalMods = com.example.data.TraitModifiers(immortal = true, reflectFlat = 50.0)
    val zeroItem = typedItem("wall", "Gear", damage = 0.0, cooldown = 999.0)
    val nuke = typedItem("nuke", "Weapon", damage = 500.0, cooldown = 0.5)
    engine.beginBattle(listOf(zeroItem), listOf(nuke), playerMaxHp = 100.0, enemyMaxHp = 1000.0, mods = immortalMods)
    engine.step(1.05)
    assertEquals(1.0, engine.getTowerSnapshot(0).hp, 0.01)
    assertEquals(750.0, engine.getTowerSnapshot(1).hp, 0.01) // 50% of 500 = 250 reflected

    // Test Gear block + Food heal + Mascot damage ONLY affect matching item types
    val synergyMods = com.example.data.TraitModifiers(
      gearBlockFlat = 10,
      foodHealFlat = 8,
      mascotDamageMult = 1.5,
      burnChain = 1,
      bleedExtraSeconds = 2,
      shockChainChance = 1.0,
    )
    val gear = typedItem("gear", "Gear", cooldown = 0.5, block = 5.0)
    val food = typedItem("food", "Food", cooldown = 0.5, heal = 2.0, burn = 2, bleed = 3, shock = 1).copy(
      baseStats = CombatStats(cooldown = 0.5, charge = 1, heal = 2.0, burn = 2, bleed = 3, shock = 1)
    )
    val weapon = typedItem("wep", "Weapon", cooldown = 0.5, damage = 10.0)
    val inactiveDummy = typedItem("dummy", "Gear", cooldown = 999.0).copy(baseStats = CombatStats(cooldown = 999.0, charge = 0))
    engine.beginBattle(listOf(gear, food, weapon), listOf(nuke.copy(baseStats = nuke.baseStats.copy(damage = 30.0)), inactiveDummy), playerMaxHp = 1000.0, enemyMaxHp = 1000.0, mods = synergyMods)
    engine.step(1.05)
    // Player went first at t=1.0s: +15 block, +10 heal (1010 HP), shockChain delayed enemy nuke (1.0 -> 1.25) so nuke hasn't fired yet!
    assertEquals(1010.0, engine.getTowerSnapshot(0).hp, 0.01)
    assertEquals(990.0, engine.getTowerSnapshot(1).hp, 0.01)
    assertEquals(4, engine.getTowerSnapshot(1).ailments["burn"])
    assertEquals(3, engine.getTowerSnapshot(1).ailments["bleed"])
    assertEquals(2, engine.getTowerSnapshot(1).ailments["shock"])

    // At t=1.30s, delayed enemy nuke has fired (30 dmg - 15 block = 15 dmg -> 995 HP)
    engine.step(0.25)
    assertEquals(995.0, engine.getTowerSnapshot(0).hp, 0.01)

    // Step past t=2.0s ailment tick: bleedExtraSeconds = 2 holds bleed at 3 stacks
    engine.step(0.75)
    assertEquals(3, engine.getTowerSnapshot(1).ailments["bleed"])
  }

  @Test
  fun `snapshots distinguish t=0 initial state from post-battle final state and overtime progresses smoothly`() {
    val engine = CombatEngine()
    val turtleA = typedItem("turtleA", "Gear", damage = 0.0, cooldown = 10.0, block = 0.0)
    val turtleB = typedItem("turtleB", "Gear", damage = 0.0, cooldown = 10.0, block = 0.0)

    engine.beginBattle(listOf(turtleA), listOf(turtleB), playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    assertEquals(60, 60 - engine.currentElapsed.toInt())

    engine.step(59.0)
    assertTrue(!engine.isInOvertime)
    assertEquals(59.0, engine.currentElapsed, 0.05)

    engine.step(2.0) // t = 61.0s -> 1st overtime tick (1%)
    assertTrue(engine.isInOvertime)
    assertEquals(1.0, engine.currentOvertimeRatePercent, 0.001)
    assertEquals(990.0, engine.getTowerSnapshot(0).hp, 0.5)

    engine.step(10.0) // t = 71.0s -> 11th overtime tick (6%)
    assertEquals(6.0, engine.currentOvertimeRatePercent, 0.001)

    while (!engine.isFinished) engine.step(1.0)
    val result = engine.finalizeBattle()
    assertEquals(1000.0, result.initialPlayerSnapshot?.hp ?: -1.0, 0.01)
    assertTrue((result.finalPlayerSnapshot?.hp ?: 1000.0) < 900.0)
  }

  @Test
  fun `legendary and utility traits calculate exact expected modifiers`() {
    val blessing = com.example.data.TraitCatalog.getTrait("trait_hololive_blessing")!!
    val infMana = com.example.data.TraitCatalog.getTrait("trait_infinite_mana")!!
    val goldenAge = com.example.data.TraitCatalog.getTrait("trait_golden_age")!!
    val yagooNem = com.example.data.TraitCatalog.getTrait("trait_yagoo_nemesis")!!
    val thrifty = com.example.data.TraitCatalog.getTrait("trait_thrifty")!!

    val mods = com.example.data.TraitModifierCalculator.calculate(
      listOf(
        com.example.data.ActiveTrait(blessing, 1),
        com.example.data.ActiveTrait(infMana, 1),
        com.example.data.ActiveTrait(goldenAge, 1),
        com.example.data.ActiveTrait(yagooNem, 1),
        com.example.data.ActiveTrait(thrifty, 3), // 45% reroll discount
      )
    )

    assertEquals(1.10, mods.damageMult, 0.001)
    assertEquals(1.10, mods.maxHpMult, 0.001)
    assertEquals(0.50, mods.cooldownMult, 0.001)
    assertEquals(2, mods.multicastFlat)
    assertEquals(2.20, mods.goldMult, 0.001) // 1.10 * 2.0
    assertEquals(1.65, mods.xpMult, 0.001)   // 1.10 * 1.50
    assertEquals(2, mods.incomeFlat)
    assertEquals(2.00, mods.bossDamageMult, 0.001)
    assertEquals(0.50, mods.bossResist, 0.001)
    assertEquals(0.45, mods.rerollDiscount, 0.001)
  }

  @Test
  fun `minimum cooldown is clamped to 1 second even with cooldown reduction traits`() {
    val engine = CombatEngine()
    val fast = typedItem("fast", "Weapon", damage = 10.0, cooldown = 0.2)
    val dummy = typedItem("dummy", "Gear", damage = 0.0, cooldown = 999.0)
    val mods = com.example.data.TraitModifiers(cooldownMult = 0.2, weaponCooldownMult = 0.2)

    engine.beginBattle(listOf(fast), listOf(dummy), playerMaxHp = 1000.0, enemyMaxHp = 1000.0, mods = mods)
    engine.step(0.95)
    assertEquals(1000.0, engine.getTowerSnapshot(1).hp, 0.01)

    engine.step(0.10) // t = 1.05s
    assertEquals(990.0, engine.getTowerSnapshot(1).hp, 0.01)
  }

  @Test
  fun `item attacks are capped at 10 per second regardless of multicast`() {
    val engine = CombatEngine()
    val spammer = item("spammer", damage = 1.0, cooldown = 1.0, multicast = 20)
    val dummy = item("dummy", damage = 0.0, cooldown = 999.0)

    engine.beginBattle(listOf(spammer), listOf(dummy), playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    // Fires at t=1.0 then multicast every 0.1s up to 1.99s (10 attacks total within 1s window)
    engine.step(1.98)
    val damageTaken = 1000.0 - engine.getTowerSnapshot(1).hp
    assertEquals(10.0, damageTaken, 0.01)
  }

  @Test
  fun `lifesteal preserves pre-existing overcap hp without pushing higher`() {
    val engine = CombatEngine()
    val healer = typedItem("healer", "Food", cooldown = 1.0, heal = 200.0)
    val vamp = typedItem("vamp", "Weapon", damage = 50.0, cooldown = 1.0, lifesteal = 100.0)
    val dummy = typedItem("dummy", "Gear", cooldown = 999.0)

    engine.beginBattle(listOf(healer, vamp), listOf(dummy), playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    engine.step(1.05)
    // Healer pushed HP to 1200 (overcap); lifesteal sees hp >= maxHp cap so it neither lowers nor raises 1200.
    assertEquals(1200.0, engine.getTowerSnapshot(0).hp, 0.01)
  }

  @Test
  fun `shock delays only one random active enemy item per tick`() {
    val engine = CombatEngine()
    val shocker = typedItem("shocker", "Weapon", damage = 0.0, cooldown = 1.0, shock = 50).copy(
      baseStats = CombatStats(cooldown = 1.0, charge = 1, shock = 50),
    )
    val enemyA = typedItem("eA", "Weapon", damage = 10.0, cooldown = 2.0)
    val enemyB = typedItem("eB", "Weapon", damage = 10.0, cooldown = 2.0)

    engine.beginBattle(listOf(shocker), listOf(enemyA, enemyB), playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    // t=1.0s: shocker applies 50 shock to enemy (shock tick already ran before attack).
    engine.step(1.05)
    assertEquals(50, engine.getTowerSnapshot(1).ailments["shock"])

    // t=2.0s: shock tick runs BEFORE attacks, delaying ONE random enemy item by 0.50s (to t=2.50s).
    // So at t=2.05s, exactly one enemy item has fired (10 dmg -> 990 HP), NOT 0 and NOT 20!
    engine.step(1.00)
    assertEquals(990.0, engine.getTowerSnapshot(0).hp, 0.01)
    assertEquals(49, engine.getTowerSnapshot(1).ailments["shock"])
  }

  @Test
  fun `zero charge item never activates and restore_right_charge does not self-restore`() {
    val engine = CombatEngine()
    val selfCharger = item(
      "self_charger",
      damage = 25.0,
      cooldown = 1.0,
      charge = 1,
      abilityEffect = "restore_right_charge",
      abilityExtra = mapOf("charge_restore" to 5),
    )
    val dummy = item("dummy", damage = 0.0, cooldown = 999.0)

    engine.beginBattle(listOf(selfCharger), listOf(dummy), playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    engine.step(3.05)
    // Fired exactly once at t=1.0s, hit 0 charges, and did NOT restore its own charge.
    assertEquals(975.0, engine.getTowerSnapshot(1).hp, 0.01)
  }

  @Test
  fun `permanent bonuses are tracked by slot index for duplicate items`() {
    val engine = CombatEngine()
    val buffLeft = item(
      "dup_buffer",
      damage = 0.0,
      cooldown = 1.0,
      charge = 1,
      abilityEffect = "consumable_add_stats",
      abilityExtra = mapOf("target" to "self", "stat_name" to "damage", "amount" to 7.0, "duration" to "permanent"),
    )
    val unbuffedDup = item("dup_buffer", damage = 0.0, cooldown = 999.0)
    val dummy = item("dummy", damage = 0.0, cooldown = 999.0)

    engine.beginBattle(listOf(buffLeft, unbuffedDup), listOf(dummy), playerMaxHp = 500.0, enemyMaxHp = 500.0)
    engine.step(1.05)
    while (!engine.isFinished) engine.step(1.0)
    val result = engine.finalizeBattle()

    assertEquals(7.0, result.permanentBonusesBySlot[0]?.get("damage") ?: 0.0, 0.001)
    assertEquals(null, result.permanentBonusesBySlot[1])
  }

  @Test
  fun `changeMaxHp persists positive and negative playerMaxHpDelta across battle end`() {
    val engine = CombatEngine()
    val growthItem = item(
      "grow",
      damage = 0.0,
      cooldown = 999.0,
    ).copy(
      ability = CombatAbility(
        effectType = "battle_end_max_hp",
        trigger = "battle_end",
        extra = mapOf("max_hp_bonus" to 120.0),
      ),
    )
    val dummy = item("dummy", damage = 0.0, cooldown = 999.0)

    val growResult = engine.startBattle(listOf(growthItem), listOf(dummy), playerMaxHp = 800.0)
    assertEquals(120, growResult.playerMaxHpDelta)
    assertEquals(920, growResult.newMaxTowerHp)

    val shrinkItem = growthItem.copy(
      ability = growthItem.ability.copy(extra = mapOf("max_hp_bonus" to -150.0)),
    )
    val shrinkResult = engine.startBattle(listOf(shrinkItem), listOf(dummy), playerMaxHp = 800.0)
    assertEquals(-150, shrinkResult.playerMaxHpDelta)
    assertEquals(650, shrinkResult.newMaxTowerHp)
  }

  @Test
  fun `lethal burn tick stops before the opposing tower tick`() {
    val engine = CombatEngine()
    val player = item("player_burn", cooldown = 1.0, abilityEffect = "none").copy(baseStats = CombatStats(cooldown = 1.0, burn = 1))
    val enemy = item("enemy_burn", cooldown = 1.0, abilityEffect = "none").copy(baseStats = CombatStats(cooldown = 1.0, burn = 1))

    engine.beginBattle(listOf(player), listOf(enemy), playerMaxHp = 1.0, enemyMaxHp = 1.0)
    engine.step(2.05)
    val result = engine.finalizeBattle()

    assertEquals("ENEMY", result.winner)
    assertEquals(1.0, result.finalEnemySnapshot!!.hp, 0.001)
  }

  @Test
  fun `lethal poison tick stops before the opposing tower tick`() {
    val engine = CombatEngine()
    val player = item("player_poison", cooldown = 1.0, abilityEffect = "none").copy(
      baseStats = CombatStats(cooldown = 1.0, poison = 1)
    )
    val enemy = item("enemy_poison", cooldown = 1.0, abilityEffect = "none").copy(
      baseStats = CombatStats(cooldown = 1.0, poison = 1)
    )

    engine.beginBattle(listOf(player), listOf(enemy), playerMaxHp = 1.0, enemyMaxHp = 1.0)
    engine.step(2.05)
    val result = engine.finalizeBattle()

    assertEquals("ENEMY", result.winner)
    assertEquals(1.0, result.finalEnemySnapshot!!.hp, 0.001)
  }

  @Test
  fun `equal passive towers resolve through overtime instead of a simulation timeout`() {
    val engine = CombatEngine()
    val player = item("player_passive", damage = 0.0, cooldown = 999.0)
    val enemy = item("enemy_passive", damage = 0.0, cooldown = 999.0)

    val result = engine.startBattle(listOf(player), listOf(enemy), playerMaxHp = 100.0)

    assertTrue("Battle should continue into overtime", result.durationSeconds > 60.0)
    assertTrue("Overtime should determine the result", result.reason.contains("Overtime") || result.reason.contains("Both towers"))
  }


  @Test
  fun `permanent charge increases are returned with the target item instance`() {
    val engine = CombatEngine()
    val charger = item("charger", cooldown = 1.0, charge = 1, abilityEffect = "change_charge").copy(
      ability = CombatAbility(
        effectType = "change_charge",
        target = "right",
        duration = "permanent",
        extra = mapOf("position" to "right", "amount" to 1),
      )
    )
    val receiver = item("receiver", damage = 100.0, cooldown = 1.0, charge = 1)
    val enemy = item("dummy", damage = 0.0, cooldown = 999.0)

    val result = engine.startBattle(listOf(charger, receiver), listOf(enemy), playerMaxHp = 1000.0)

    assertEquals(1.0, result.permanentBonusesBySlot[1]?.get("charge") ?: 0.0, 0.001)
  }


  @Test
  fun `crit resistance reduces bonus crit damage and bonus ailment stacks only`() {
    val engine = CombatEngine()
    val attacker = item("critical_attacker", damage = 100.0, cooldown = 1.0, crit = 100.0).copy(
      baseStats = CombatStats(damage = 100.0, cooldown = 1.0, crit = 100.0, poison = 2)
    )
    val defender = item("resistant_defender", damage = 0.0, cooldown = 999.0).copy(
      baseStats = CombatStats(cooldown = 999.0, critResistance = 50.0)
    )

    engine.beginBattle(listOf(attacker), listOf(defender), playerMaxHp = 1000.0, enemyMaxHp = 1000.0)
    engine.step(1.05)

    assertEquals(850.0, engine.getTowerSnapshot(1).hp, 0.01)
    assertEquals(3, engine.getTowerSnapshot(1).ailments["poison"])
  }


  @Test
  fun `nested chain branches can exceed ten thousand resolutions without a gameplay cap`() {
    val engine = CombatEngine()
    val chainCondition = listOf(mapOf("trigger_count" to 6000, "operator" to "<="))
    val itemA = item("chain_a", damage = 0.0, cooldown = 1.0, abilityEffect = "gain_self_stat").copy(
      ability = CombatAbility(
        effectType = "gain_self_stat",
        duration = "permanent",
        extra = mapOf(
          "stat_name" to "damage",
          "amount" to 1.0,
          "conditions" to chainCondition,
          "chain_targets" to listOf(1),
        ),
      )
    )
    val itemB = item("chain_b", damage = 0.0, cooldown = 999.0, abilityEffect = "gain_self_stat").copy(
      ability = CombatAbility(
        effectType = "gain_self_stat",
        duration = "permanent",
        extra = mapOf(
          "stat_name" to "damage",
          "amount" to 1.0,
          "conditions" to chainCondition,
          "chain_targets" to listOf(0),
        ),
      )
    )
    val enemy = item("chain_dummy", damage = 0.0, cooldown = 999.0)

    val result = engine.startBattle(listOf(itemA, itemB), listOf(enemy), playerMaxHp = 1000.0)
    val totalChainBuff = (result.permanentBonusesBySlot[0]?.get("damage") ?: 0.0) +
      (result.permanentBonusesBySlot[1]?.get("damage") ?: 0.0)

    assertTrue("Expected more than 10,000 chain resolutions, got $totalChainBuff", totalChainBuff > 11_000.0)
  }


  @Test
  fun `Battle Start structured trigger runs once and not again on normal activation`() {
    val engine = CombatEngine()
    val startAbility = item("start_gold", damage = 0.0, cooldown = 1.0, abilityEffect = "gain_gold").copy(
      ability = CombatAbility(
        effectType = "gain_gold",
        trigger = "battle_start",
        extra = mapOf("gold" to 5),
      )
    )
    val enemy = item("start_dummy", damage = 0.0, cooldown = 999.0)

    val result = engine.startBattle(listOf(startAbility), listOf(enemy), playerMaxHp = 1000.0)

    assertEquals(5, result.playerGoldGained)
  }


  @Test
  fun `overtime is not forcibly finalized at one thousand seconds`() {
    val engine = CombatEngine()
    fun shieldedStartItem(name: String) = item(name, damage = 0.0, cooldown = 999.0).copy(
      ability = CombatAbility(
        effectType = "on_trigger_gain_block",
        trigger = "battle_start",
        extra = mapOf("block_bonus" to 3_000_000.0),
      )
    )

    val result = engine.startBattle(
      listOf(shieldedStartItem("player_overtime_shield")),
      listOf(shieldedStartItem("enemy_overtime_shield")),
      playerMaxHp = 1000.0,
    )

    assertTrue("Expected genuine overtime resolution after 1,000s, got ${result.durationSeconds}", result.durationSeconds > 1000.0)
  }

}
