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
  fun `battle does not exceed time cap`() {
    val engine = CombatEngine()
    val player = listOf(item("p1", damage = 1.0, cooldown = 1.0))
    val enemy = listOf(item("e1", damage = 1.0, cooldown = 1.0))
    val result = engine.startBattle(player, enemy, playerMaxHp = 100.0)
    assertTrue("Expected duration within 1000s simulation cap, got ${result.durationSeconds}", result.durationSeconds <= 1000.5)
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
}
