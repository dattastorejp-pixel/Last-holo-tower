package com.example.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.MatchMode
import com.example.data.UnitTag
import com.example.data.UnitTagCatalog
import com.example.data.combat.CombatAbilityData
import com.example.data.db.GameItemEntity
import com.example.data.db.HoloTowerDatabase
import com.example.data.db.ItemRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DesignBibleRulesTest {

  private fun newViewModel(): MainMenuViewModel {
    val app = ApplicationProvider.getApplicationContext<Application>()
    return MainMenuViewModel(app)
  }

  @Test
  fun `default run starts Ranked with Bible economy and empty board`() {
    val vm = newViewModel()
    vm.openShopFromLobby()

    val shop = vm.uiState.value.shopState
    assertEquals(MatchMode.RANKED, shop.mode)
    assertEquals(1, shop.day)
    assertEquals(0, shop.wins)
    assertEquals(10, shop.maxWins)
    assertEquals(5, shop.hearts)
    assertEquals(5, shop.maxHearts)
    assertEquals(69, shop.gold)
    assertEquals(1, shop.level)
    assertEquals(0, shop.xp)
    assertEquals(60, shop.maxXp)
    assertEquals(60, shop.xpCost)
    assertEquals(45, shop.income)
    assertEquals(800, shop.towerHp)
    assertEquals(800, shop.maxTowerHp)
    assertEquals(10, shop.shopOffers.size)
    assertTrue("Expected empty 3x3 Siege on run start", shop.towerSlots.all { it == null })
    assertTrue("Expected empty 6-slot Backpack on run start", shop.benchSlots.all { it == null })
  }

  @Test
  fun `freeze blocks reroll and preserves unbought offers across next day`() {
    val vm = newViewModel()
    vm.openShopFromLobby()

    val initialGold = vm.uiState.value.shopState.gold
    val initialOffers = vm.uiState.value.shopState.shopOffers
    val initialRerolls = vm.uiState.value.shopState.rerollsThisShop

    vm.toggleFreezeShop()
    assertTrue(vm.uiState.value.shopState.isFrozen)

    vm.rerollShop()
    val afterBlockedReroll = vm.uiState.value.shopState
    assertEquals(initialGold, afterBlockedReroll.gold)
    assertEquals(initialRerolls, afterBlockedReroll.rerollsThisShop)
    assertEquals(initialOffers, afterBlockedReroll.shopOffers)
    assertTrue(afterBlockedReroll.isFrozen)

    vm.leaveShopNextDay()
    val day2 = vm.uiState.value.shopState
    assertEquals(2, day2.day)
    assertFalse(day2.isFrozen)
    assertEquals(initialOffers, day2.shopOffers)
    // Day 2 awards 40 + 5 * 1 = 45 income
    assertEquals(initialGold + 45, day2.gold)
  }

  @Test
  fun `instant level up uses 1 to 1 gold to xp, does not reset rerolls, and updates income`() {
    val vm = newViewModel()
    vm.openShopFromLobby()

    vm.rerollShop()
    val afterReroll = vm.uiState.value.shopState
    assertEquals(1, afterReroll.rerollsThisShop)
    assertEquals(66, afterReroll.gold) // 69 - 3

    vm.buyShopXp()
    val afterLevelUp = vm.uiState.value.shopState
    assertEquals(2, afterLevelUp.level)
    assertEquals(0, afterLevelUp.xp)
    assertEquals(64, afterLevelUp.maxXp) // 56 + 4*2
    assertEquals(64, afterLevelUp.xpCost)
    assertEquals(6, afterLevelUp.gold) // 66 - 60
    assertEquals(50, afterLevelUp.income) // 40 + 5*2
    assertEquals(800, afterLevelUp.maxTowerHp) // No invented +350 HP
    assertEquals(1, afterLevelUp.rerollsThisShop)

    vm.leaveShopNextDay()
    val day2 = vm.uiState.value.shopState
    assertEquals(2, day2.day)
    assertEquals(56, day2.gold) // 6 + 50
    assertEquals(0, day2.rerollsThisShop)
  }

  @Test
  fun `day pricing compounds 3 percent rounded up`() {
    val vm = newViewModel()
    val sample = GameItemEntity(
      id = 999,
      name = "Sample",
      drawableKey = "test_item",
      cost = 10,
      tags = "Test",
      packId = "gen0",
      itemType = "Weapon",
      ability = "",
      rarityTierName = "ZERO_BLUE",
    )
    assertEquals(10, vm.getCurrentItemPrice(sample, 1)) // ceil(10 * 1.03^0) = 10
    assertEquals(11, vm.getCurrentItemPrice(sample, 2)) // ceil(10 * 1.03^1) = 11
    assertEquals(14, vm.getCurrentItemPrice(sample, 11)) // ceil(10 * 1.03^10) = 14
  }

  @Test
  fun `sell refund uses ceil 60 percent of paid price with no minimum floor of 5`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val db = HoloTowerDatabase.getInstance(app)
    val repo = ItemRepository(db.itemDao(), app)
    repo.ensureSeeded()
    val seeded = repo.allItems.first()
    val cheapItem = seeded.minByOrNull { it.cost }
    assertNotNull("Expected seeded items in database", cheapItem)

    val paid = 3
    val expectedRefund = kotlin.math.ceil(paid * 0.60).toInt() // 2, NOT 5
    assertEquals(2, expectedRefund)

    val vm = MainMenuViewModel(app)
    vm.openShopFromLobby()
    // Verify that selling a 1-3G item gives exact ceil(price * 0.60) in helper math & ShopState integration
    val sampleCheap = GameItemEntity(
      id = 12345,
      name = "Cheap Charm",
      drawableKey = "test_item",
      cost = paid,
      tags = "JP GEN0",
      packId = "gen0",
      itemType = "Gear",
      ability = "",
      rarityTierName = "ONE_SILVER",
    )
    val owned = com.example.data.db.OwnedItem(sampleCheap, paid)
    val shop = vm.uiState.value.shopState.copy(
      towerSlots = listOf(owned) + List(8) { null },
      selectedTowerIndex = 0,
      gold = 10,
    )
    // Inject via reflection only for this state check isn't ideal; use direct field verification through real API:
    val field = vm.javaClass.getDeclaredField("_uiState")
    field.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    val stateFlow = field.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<MainMenuUiState>
    stateFlow.value = stateFlow.value.copy(shopState = shop)

    vm.sellSelectedItem()
    assertEquals(12, vm.uiState.value.shopState.gold) // 10 + ceil(3 * 0.60) = 12
    assertTrue(vm.uiState.value.shopState.towerSlots[0] == null)
  }

  @Test
  fun `each catalogue item resolves to at most one fixed UnitTag`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val db = HoloTowerDatabase.getInstance(app)
    val repo = ItemRepository(db.itemDao(), app)
    repo.ensureSeeded()
    val allItems = repo.allItems.first()

    val duplicateAssignments = allItems.mapNotNull { item ->
      val tags = UnitTagCatalog.unitTagsForPack(item.packId, item.secondaryPackId, item.tags)
      item.name.takeIf { tags.size > 1 }
    }
    assertTrue("Items must never be duplicated across Unit Tag pools: $duplicateAssignments", duplicateAssignments.isEmpty())
    assertEquals(allItems.size, allItems.map { it.id }.toSet().size)
    val unassigned = allItems.filter {
      UnitTagCatalog.unitTagsForPack(it.packId, it.secondaryPackId, it.tags).isEmpty()
    }.map { it.name }
    assertTrue("Every catalogue item must belong to a selectable Unit Tag: $unassigned", unassigned.isEmpty())

    val asobiPass = allItems.single { it.name == "Asobi Mawaritai Pass (Asobi Mawaritai)" }
    assertEquals(
      setOf(UnitTag.ASOBI_MAWARITAI),
      UnitTagCatalog.unitTagsForPack(asobiPass.packId, asobiPass.secondaryPackId, asobiPass.tags),
    )
    assertEquals(18, UnitTagCatalog.allTags.size)
    assertEquals(18, UnitTagCatalog.maxTags)
  }

  @Test
  fun `catalogue IDs remain stable when CSV rows are inserted or reordered`() {
    val header = "Name,Damage,Cooldown,Charge,Crit,Multicast,Poison,Burn,Bleed,Shock,Shield,Heal,Lifesteal,Tags,Item Type,Cost,Ability,Ability Trigger,Ability Data JSON,Rarity,Crit Resistance,Catalog ID"
    fun row(name: String, id: Int) = (listOf(name) + List(12) { "" } + listOf("JP GEN0", "Weapon", "10", "", "", "", "", "", id.toString())).joinToString(",")

    val original = ItemRepository.parseCsvText("$header\n${row("Stable Alpha", 123456)}")
    val reordered = ItemRepository.parseCsvText("$header\n${row("New Row", 123457)}\n${row("Stable Alpha", 123456)}")

    assertEquals(123456, original.single().id)
    assertEquals(original.single().id, reordered.last().id)
    assertEquals(reordered.size, reordered.map { it.id }.toSet().size)
  }

  @Test
  fun `consumables apply every described stat and added item type`() {
    val vm = newViewModel()
    vm.openShopFromLobby()

    val targetEntity = GameItemEntity(
      id = 9001,
      name = "Target Mascot",
      drawableKey = "target_mascot",
      tags = "JP GEN0",
      packId = "gen0",
      itemType = "Mascot",
      cost = 10,
      ability = "",
      rarityTierName = "COMMON",
    )
    val consumableEntity = GameItemEntity(
      id = 9002,
      name = "Asacoco Type Elixir",
      drawableKey = "asacoco_consumable",
      tags = "JP GEN4",
      packId = "gen4",
      itemType = "Consumable",
      cost = 20,
      ability = "Give +3 Burn and Bleed and Add Item Type: Magic",
      rarityTierName = "COMMON",
    )
    val shop = vm.uiState.value.shopState.copy(
      towerSlots = listOf(com.example.data.db.OwnedItem(targetEntity, 10)) + List(8) { null },
      consumableInventory = listOf(com.example.data.db.OwnedItem(consumableEntity, 20)),
    )
    val field = vm.javaClass.getDeclaredField("_uiState")
    field.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    val stateFlow = field.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<MainMenuUiState>
    stateFlow.value = stateFlow.value.copy(shopState = shop)

    vm.applyConsumable(0, 0)

    val updated = vm.uiState.value.shopState.towerSlots[0]!!
    assertEquals(3.0, updated.permanentBonusStats["burn"] ?: 0.0, 0.001)
    assertEquals(3.0, updated.permanentBonusStats["bleed"] ?: 0.0, 0.001)
    assertTrue("Magic should be added as a permanent item type", "Magic" in updated.addedItemTypes)
    assertTrue(vm.uiState.value.shopState.consumableInventory.isEmpty())
  }

  @Test
  fun `day start trigger grants permanent heal only when its position condition matches`() {
    val vm = newViewModel()
    vm.openShopFromLobby()
    val mascot = GameItemEntity(
      id = 9101,
      name = "Mascot Anchor",
      drawableKey = "mascot_anchor",
      tags = "JP GEN0",
      packId = "gen0",
      itemType = "Mascot",
      cost = 10,
      ability = "",
      rarityTierName = "COMMON",
    )
    val daily = GameItemEntity(
      id = 9102,
      name = "Daily Heal Relic",
      drawableKey = "daily_heal",
      tags = "JP GEN0",
      packId = "gen0",
      itemType = "Magic",
      cost = 10,
      ability = "Start of Day: Permanently gain +1 Heal if the item above has Item Type Mascot.",
      rarityTierName = "COMMON",
      abilityTrigger = "on_day_start",
      abilityDataJson = """{"trigger":"on_day_start","effect":"standard","text":"Start of Day: Permanently gain +1 Heal if the item above has Item Type Mascot."}""",
    )
    val shop = vm.uiState.value.shopState.copy(
      towerSlots = listOf(
        com.example.data.db.OwnedItem(mascot, 10),
        null, null,
        com.example.data.db.OwnedItem(daily, 10),
      ) + List(5) { null },
    )
    val field = vm.javaClass.getDeclaredField("_uiState")
    field.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    val stateFlow = field.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<MainMenuUiState>
    stateFlow.value = stateFlow.value.copy(shopState = shop)

    vm.leaveShopNextDay()

    assertEquals(1.0, vm.uiState.value.shopState.towerSlots[3]!!.permanentBonusStats["heal"] ?: 0.0, 0.001)
    assertEquals(2, vm.uiState.value.shopState.day)
  }

  @Test
  fun `every non-consumable catalogue ability has a recognized resolver`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val db = HoloTowerDatabase.getInstance(app)
    val repo = ItemRepository(db.itemDao(), app)
    repo.ensureSeeded()
    val items = repo.allItems.first()
    val unresolved = items.filter {
      it.ability.isNotBlank() && !it.itemType.equals("Consumable", ignoreCase = true)
    }.filter {
      val resolved = CombatAbilityData.fromEntity(it)
        ?: CombatAbilityData.fromLegacyDescription(it.ability, it.abilityTrigger)
      resolved.effectType == "none"
    }.map { it.name }

    assertTrue("Unmapped catalogue abilities: $unresolved", unresolved.isEmpty())
    val supportedCatalogueTriggers = setOf(
      "on_activate",
      "on_battle_start",
      "on_battle_end",
      "on_battle_win",
      "on_crit",
      "on_heal",
      "on_debuff_applied",
      "on_consume",
      "on_day_start",
    )
    val invalidTriggers = items.filter { it.abilityTrigger !in supportedCatalogueTriggers }
      .map { it.name to it.abilityTrigger }
    assertTrue("Invalid catalogue ability triggers: $invalidTriggers", invalidTriggers.isEmpty())

    val byName = items.associateBy { it.name }
    assertEquals("left_magic_enemy_poison", CombatAbilityData.fromEntity(byName["Garlic Spellbook (Shion)"]!!)!!.effectType)
    assertEquals("left_magic_enemy_poison", CombatAbilityData.fromEntity(byName["Ninomae Ina'nis's Tentacle Tome (Ina)"]!!)!!.effectType)
    assertEquals("heal_per_enemy_poison_and_cleanse", CombatAbilityData.fromEntity(byName["Nurse's Choco Syrup (Choco)"]!!)!!.effectType)
    assertEquals("heal_per_enemy_poison", CombatAbilityData.fromEntity(byName["Koyori's Lab Flask (Koyori)"]!!)!!.effectType)
    assertEquals("heal_if_adjacent_type", CombatAbilityData.fromEntity(byName["Moona Hoshinova's Moonlight Mascot (Moona)"]!!)!!.effectType)
    assertEquals(6.0, CombatAbilityData.fromEntity(byName["Nurse's Choco Syrup (Choco)"]!!)!!.extra["maximum_heal"].toString().toDouble(), 0.001)
    assertTrue("Koyori's healing has no specified cap", "maximum_heal" !in CombatAbilityData.fromEntity(byName["Koyori's Lab Flask (Koyori)"]!!)!!.extra)
  }

  @Test
  fun `structured standard payload resolves its description instead of passing as a no-op`() {
    val item = GameItemEntity(
      id = 9999,
      name = "Structured Standard",
      drawableKey = "test_item",
      tags = "JP GEN0",
      packId = "gen0",
      itemType = "Magic",
      cost = 10,
      ability = "Battle Start: Grant +1 Block if the item immediately to the left has Item Type Magic.",
      rarityTierName = "COMMON",
      abilityTrigger = "on_battle_start",
      abilityDataJson = """{"trigger":"on_battle_start","effect":"standard","text":"Battle Start: Grant +1 Block if the item immediately to the left has Item Type Magic."}""",
    )

    val ability = CombatAbilityData.fromEntity(item)

    assertNotNull(ability)
    assertEquals("on_trigger_gain_block", ability!!.effectType)
    assertEquals("on_battle_start", ability.trigger)
    assertEquals(1, ability.extra["block_bonus"])
    val conditions = ability.extra["conditions"] as List<*>
    assertEquals("left", (conditions.first() as Map<*, *>)["position"])
  }

  @Test
  fun `explicit rarity and Crit Resistance columns are parsed`() {
    val header = "Name,Damage,Cooldown,Charge,Crit,Multicast,Poison,Burn,Bleed,Shock,Shield,Heal,Lifesteal,Tags,Item Type,Cost,Ability,Ability Trigger,Ability Data JSON,Rarity,Crit Resistance"
    val row = (listOf("Resistant Relic") + List(12) { "" } + listOf("JP GEN0", "Magic", "30", "", "battle_start", "", "LEGENDARY", "25")).joinToString(",")

    val parsed = ItemRepository.parseCsvText("$header\n$row").single()

    assertEquals("LEGENDARY", parsed.rarityTierName)
    assertEquals(25, parsed.critResistance)
    assertEquals("battle_start", parsed.abilityTrigger)
  }

  @Test
  fun `battle escape does not hide a live Ranked battle`() {
    val vm = newViewModel()
    val field = vm.javaClass.getDeclaredField("_uiState")
    field.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    val stateFlow = field.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<MainMenuUiState>
    stateFlow.value = stateFlow.value.copy(
      showBattleScreen = true,
      isYagooBossBattle = false,
      battleOutcome = BattleOutcome.NONE,
    )

    vm.returnToShopFromBattle()

    assertTrue(vm.uiState.value.showBattleScreen)
    assertEquals(BattleOutcome.NONE, vm.uiState.value.battleOutcome)
  }

  @Test
  fun `starting new run resets prior traits, mode, hearts, wins, and board`() {
    val vm = newViewModel()
    vm.openModeLobby(MatchMode.CASUAL)
    vm.openUnitTagSelection()
    vm.openTraitSelection()
    (0 until 15).forEach { vm.toggleTraitCandidate(it) }
    vm.spinTraitSlots()

    assertEquals(MatchMode.CASUAL, vm.uiState.value.shopState.mode)
    assertTrue(vm.uiState.value.shopState.activeTraits.isNotEmpty())

    // Simulate run progress then start a fresh Ranked run
    vm.leaveShopNextDay()
    vm.openModeLobby(MatchMode.RANKED)
    vm.openShopFromLobby()

    val fresh = vm.uiState.value.shopState
    assertEquals(MatchMode.RANKED, fresh.mode)
    assertEquals(1, fresh.day)
    assertEquals(0, fresh.wins)
    assertEquals(5, fresh.hearts)
    assertEquals(69, fresh.gold)
    assertEquals(1, fresh.level)
    assertTrue(fresh.activeTraits.isEmpty())
    assertTrue(fresh.towerSlots.all { it == null })
    assertTrue(fresh.benchSlots.all { it == null })
    assertEquals(10, fresh.shopOffers.size)
  }
}
