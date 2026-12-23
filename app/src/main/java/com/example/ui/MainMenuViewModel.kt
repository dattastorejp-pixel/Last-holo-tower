package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CollectionTab
import com.example.data.HoloPackCatalog
import com.example.data.ItemRarityTier
import com.example.data.UnitTag
import com.example.data.MatchMode
import com.example.data.OshiCrestPreset
import com.example.data.ServerRegion
import com.example.data.db.GameItemEntity
import com.example.data.db.OwnedItem
import com.example.data.db.HoloTowerDatabase
import com.example.data.db.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.data.combat.BattleRunner
import com.example.data.combat.EnemyTowerGenerator
import com.example.data.combat.BattleRunner
import com.example.data.combat.BattleRunner.BattleOutcomeDelta
import com.example.data.combat.CombatEngine
import com.example.data.combat.EnemyTowerGenerator
import com.example.data.combat.EnemyTowerGenerator

import kotlin.math.ceil
import kotlin.random.Random

enum class BattleOutcome {
  NONE,
  VICTORY,
  DEFEAT,
}

enum class RunEndReason {
  TEN_WINS,
  TEN_LOSSES,
}

enum class HistoryTab {
  RECENT,
  FAVOURITES,
}

data class MatchHistoryEntry(
  val id: Long,
  val dateLabel: String,
  val towerSlots: List<GameItemEntity?>,
  val day: Int,
  val wins: Int,
  val hearts: Int,
  val isFavorite: Boolean = false,
)

data class LiveBattleState(
    val isActive: Boolean = false,
    val timerSeconds: Int = 60,
    val isOvertime: Boolean = false,
    val playerHp: Double = 800.0,
    val playerMaxHp: Double = 800.0,
    val playerBlock: Double = 0.0,
    val playerAilments: Map<String, Int> = emptyMap(),
    val enemyHp: Double = 800.0,
    val enemyMaxHp: Double = 800.0,
    val enemyBlock: Double = 0.0,
    val enemyAilments: Map<String, Int> = emptyMap(),
    val battleLog: List<String> = emptyList(),
    val outcome: BattleOutcome = BattleOutcome.NONE,
)

data class PlaceholderModalData(
  val title: String,
  val category: String,
  val description: String,
)

data class ShopUiState(
  val mode: MatchMode = MatchMode.RANKED,
  val day: Int = 1,
  val wins: Int = 0,
  val maxWins: Int = 10,
  val hearts: Int = 10,
  val maxHearts: Int = 10,
  val gold: Int = 65,
  val income: Int = 55,
  val level: Int = 3,
  val xp: Int = 12,
  val maxXp: Int = 60,
  val towerHp: Int = 1695,
  val maxTowerHp: Int = 1695,
  val luckPercent: Int = 1,
  val rerollCost: Int = 3,
  val rerollsThisShop: Int = 0,
  val selectedUnitTags: Set<UnitTag> = setOf(),
  val xpCost: Int = 4,
  val isFrozen: Boolean = false,
  val isEndlessMode: Boolean = false,
  // 3x3 Tower = 9 slots (row-major 0..8)
  val towerSlots: List<OwnedItem?> = List(9) { null },
  // Bottom bench tray = 6 slots
  val benchSlots: List<OwnedItem?> = List(6) { null },
  // 7 shop shelf offers (top row 4, bottom row 3)
  val shopOffers: List<GameItemEntity?> = emptyList(),
  val selectedTowerIndex: Int? = null,
  val selectedBenchIndex: Int? = null,
  val luckyCalloutItem: String = "Sora mascot",
  val statusBanner: String? = null,
  // Enemy tower generated for battle (9 slots)
  val enemyTowerSlots: List<GameItemEntity?> = List(9) { null },
  val enemyMaxTowerHp: Int = 800,
  // Consumable inventory (items that can be applied to other items)
  val consumableInventory: List<OwnedItem> = emptyList(),
)

data class MainMenuUiState(
  val producerHandle: String = "HOSSHI",
  val selectedCrest: OshiCrestPreset = OshiCrestPreset(
    id = "comet",
    handle = "HOSSHI",
    unitTitle = "Starlight",
    rankTitle = "Grandmaster",
    primaryColor = Color(0xFF27C7FF),
    accentColor = Color(0xFFFFD166),
    emblemGlyph = "✦",
  ),
  val serverRegion: ServerRegion = ServerRegion.JP_EN,
  val rating: Int = 10097,
  val particlesEnabled: Boolean = true,
  val activeModeLobby: MatchMode? = null,
  val showShopScreen: Boolean = false,
  val showUnitTagSelection: Boolean = false,
  val showTraitSelection: Boolean = false,
  val showBattleScreen: Boolean = false,
  val isYagooBossBattle: Boolean = false,
  val previousRunEndReason: RunEndReason? = null,
  val playerDamageDealtToBoss: Int = 0,
  val battleOutcome: BattleOutcome = BattleOutcome.NONE,
  val showBattleOutcomeSelector: Boolean = false,
  val runEndReason: RunEndReason? = null,
  val showCollectionScreen: Boolean = false,
  val showHistoryScreen: Boolean = false,
  val historyTab: HistoryTab = HistoryTab.RECENT,
  val matchHistory: List<MatchHistoryEntry> = emptyList(),
  val collectionTab: CollectionTab = CollectionTab.ITEMS,
  val selectedStarFilter: ItemRarityTier? = null,
  val items: List<GameItemEntity> = emptyList(),
  val selectedItemDetail: GameItemEntity? = null,
  val selectedPackIds: Set<String> = setOf("gen0", "myth", "holox", "advent", "flow_glow"),
  val randomPackCount: Int = 3,
  val selectedPerkPlaceholders: List<Int> = listOf(0, 1, 2, 3),
  val shopState: ShopUiState = ShopUiState(),
  val activePlaceholder: PlaceholderModalData? = null,
  val showQuitConfirm: Boolean = false,
)

class MainMenuViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: ItemRepository = ItemRepository(
    itemDao = HoloTowerDatabase.getInstance(application).itemDao(),
    context = application.applicationContext,
  )

  private val _uiState = MutableStateFlow(MainMenuUiState())
  val uiState: StateFlow<MainMenuUiState> = _uiState.asStateFlow()

  private val _liveBattle = MutableStateFlow(LiveBattleState())
  val liveBattle: StateFlow<LiveBattleState> = _liveBattle.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
    viewModelScope.launch {
      repository.allItems.collect { dbItems ->
        _uiState.update { it.copy(items = dbItems) }
      }
    }
  }

  fun openModeLobby(mode: MatchMode) {
    _uiState.update {
      it.copy(
        activeModeLobby = mode,
        showShopScreen = false,
        showCollectionScreen = false,
        showHistoryScreen = false,
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
      )
    }
  }

  fun closeModeLobby() {
    _uiState.update {
      it.copy(
        activeModeLobby = null,
        showShopScreen = false,
        activePlaceholder = null,
      )
    }
  }

  fun openUnitTagSelection() {
    _uiState.update {
      it.copy(
        showUnitTagSelection = true,
        showShopScreen = false,
        showCollectionScreen = false,
        showHistoryScreen = false,
        showBattleScreen = false,
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
        activeModeLobby = null,
      )
    }
  }

  fun openTraitSelection() {
    _uiState.update {
      it.copy(
        showTraitSelection = true,
        showShopScreen = false,
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
        activeModeLobby = null,
        showBattleScreen = false,
      )
    }
  }

  fun toggleUnitTag(tag: UnitTag) {
    _uiState.update { state ->
      val current = state.shopState.selectedUnitTags
      val updated = if (tag in current) {
        current - tag
      } else if (current.size < UnitTagCatalog.maxTags) {
        current + tag
      } else {
        current
      }
      state.copy(
        shopState = state.shopState.copy(selectedUnitTags = updated),
      )
    }
  }

  fun openShopFromLobby() {
    val state = _uiState.value
    _uiState.update {
      it.copy(
        showUnitTagSelection = false,
        showTraitSelection = false,
      )
    }
    val mode = state.activeModeLobby ?: MatchMode.CASUAL
    val pool = filteredItemPool(state.items, state.selectedPackIds)
    val offers = rollOffers(pool, count = 7)
    val starterTower = List(9) { idx ->
      when (idx) {
        0 -> pool.getOrNull(0)?.let { OwnedItem(it, currentItemPrice(it.cost, 1)) }
        1 -> pool.getOrNull(1)?.let { OwnedItem(it, currentItemPrice(it.cost, 1)) }
        else -> null
      }
    }
    _uiState.update {
      it.copy(
        showShopScreen = true,
        showBattleScreen = false,
        isYagooBossBattle = false,
        previousRunEndReason = null,
        playerDamageDealtToBoss = 0,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        runEndReason = null,
        activePlaceholder = null,
        selectedItemDetail = null,
        activeModeLobby = null,
        shopState = ShopUiState(
          mode = mode,
          day = 1,
          gold = 65,
          income = 55,
          rerollsThisShop = 0,
          consumableInventory = emptyList(),
          selectedUnitTags = state.shopState.selectedUnitTags,
          towerSlots = starterTower,
          shopOffers = offers,
          luckyCalloutItem = offers.filterNotNull().maxByOrNull { o -> o.cost }?.name ?: "Hololive Relic",
          statusBanner = "Tap an item for details, or its price to buy.",
        ),
      )
    }
  }

  fun enterShopFromLobby() {
    val state = _uiState.value
    val mode = state.activeModeLobby ?: MatchMode.CASUAL
    val pool = filteredItemPool(state.items, state.selectedPackIds)
    val offers = rollOffers(pool, count = 7)
    val starterTower = List(9) { idx ->
      when (idx) {
        0 -> pool.getOrNull(0)?.let { OwnedItem(it, currentItemPrice(it.cost, 1)) }
        1 -> pool.getOrNull(1)?.let { OwnedItem(it, currentItemPrice(it.cost, 1)) }
        else -> null
      }
    }
    _uiState.update {
      it.copy(
        showShopScreen = true,
        showBattleScreen = false,
        isYagooBossBattle = false,
        previousRunEndReason = null,
        playerDamageDealtToBoss = 0,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        runEndReason = null,
        activePlaceholder = null,
        selectedItemDetail = null,
        shopState = ShopUiState(
          mode = mode,
          day = 1,
          gold = 65,
          income = 55,
          rerollsThisShop = 0,
          consumableInventory = emptyList(),
          selectedUnitTags = state.shopState.selectedUnitTags,
          towerSlots = starterTower,
          shopOffers = offers,
          luckyCalloutItem = offers.filterNotNull().maxByOrNull { o -> o.cost }?.name ?: "Hololive Relic",
          statusBanner = "Tap an item for details, or its price to buy.",
        ),
      )
    }
  }

  fun exitShopToLobby() {
    _uiState.update {
      it.copy(
        showShopScreen = false,
        showBattleScreen = false,
        isYagooBossBattle = false,
        previousRunEndReason = null,
        playerDamageDealtToBoss = 0,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        runEndReason = null,
        activePlaceholder = null,
        selectedItemDetail = null,
      )
    }
  }

  fun openBattleFromShop() {
    val state = _uiState.value
    val shop = state.shopState
    val pool = state.items

    // Generate enemy tower from available items (non-consumables)
    val enemyItems = EnemyTowerGenerator.generate(
      day = shop.day,
      level = shop.level,
      pool = pool,
      enemyMaxHp = shop.maxTowerHp.toDouble(),
    )

    _uiState.update {
      it.copy(
        showBattleScreen = true,
        isYagooBossBattle = false,
        previousRunEndReason = null,
        playerDamageDealtToBoss = 0,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        runEndReason = null,
        activePlaceholder = null,
        selectedItemDetail = null,
        shopState = shop.copy(
          enemyTowerSlots = enemyItems,
          enemyMaxTowerHp = shop.maxTowerHp,
        ),
      )
    }
  }

  fun openYagooBossBattle() {
    _uiState.update { state ->
      state.copy(
        previousRunEndReason = state.runEndReason,
        runEndReason = null,
        showBattleScreen = true,
        isYagooBossBattle = true,
        playerDamageDealtToBoss = 0,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        activePlaceholder = null,
        selectedItemDetail = null,
        shopState = state.shopState.copy(
          enemyTowerSlots = List(9) { ItemDrawableRegistry.YAGOO_GOD_BOSS_ITEM },
          enemyMaxTowerHp = state.shopState.maxTowerHp,
        ),
      )
    }
  }

  fun returnToShopFromBattle() {
    _uiState.update { state ->
      if (state.isYagooBossBattle) {
        state.copy(
          showBattleScreen = false,
          isYagooBossBattle = false,
          runEndReason = state.previousRunEndReason ?: RunEndReason.TEN_WINS,
          previousRunEndReason = null,
          playerDamageDealtToBoss = 0,
          battleOutcome = BattleOutcome.NONE,
          showBattleOutcomeSelector = false,
          activePlaceholder = null,
          selectedItemDetail = null,
        )
      } else {
        state.copy(
          showBattleScreen = false,
          isYagooBossBattle = false,
          previousRunEndReason = null,
          playerDamageDealtToBoss = 0,
          battleOutcome = BattleOutcome.NONE,
          showBattleOutcomeSelector = false,
          activePlaceholder = null,
          selectedItemDetail = null,
        )
      }
    }
  }

  fun openBattleOutcomeSelector() {
    _uiState.update {
      it.copy(
        showBattleOutcomeSelector = true,
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
      )
    }
  }

  fun selectBattleOutcome(outcome: BattleOutcome) {
    _uiState.update { state ->
      val shop = state.shopState
      val updatedShop = if (state.isYagooBossBattle) {
        shop
      } else {
        when (outcome) {
          BattleOutcome.VICTORY -> shop.copy(
            wins = if (shop.isEndlessMode) shop.wins + 1 else (shop.wins + 1).coerceAtMost(shop.maxWins),
          )
          BattleOutcome.DEFEAT -> shop.copy(hearts = (shop.hearts - 1).coerceAtLeast(0))
          BattleOutcome.NONE -> shop
        }
      }
      state.copy(
        shopState = updatedShop,
        battleOutcome = outcome,
        showBattleOutcomeSelector = false,
      )
    }
  }

  fun previewRunEnd(reason: RunEndReason) {
    _uiState.update { state ->
      val shop = state.shopState
      val updatedShop = when (reason) {
        RunEndReason.TEN_WINS -> shop.copy(wins = shop.maxWins)
        RunEndReason.TEN_LOSSES -> shop.copy(hearts = 0)
      }
      state.copy(
        shopState = updatedShop,
        showBattleScreen = false,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        runEndReason = reason,
        matchHistory = recordRunToHistory(state.matchHistory, updatedShop),
        activePlaceholder = null,
        selectedItemDetail = null,
      )
    }
  }

  fun continueAfterBattle() {
    val state = _uiState.value
    if (state.isYagooBossBattle) {
      returnToShopFromBattle()
      return
    }
    val shop = state.shopState
    when {
      !shop.isEndlessMode && shop.wins >= shop.maxWins -> {
        _uiState.update {
          it.copy(
            showBattleScreen = false,
            battleOutcome = BattleOutcome.NONE,
            showBattleOutcomeSelector = false,
            runEndReason = RunEndReason.TEN_WINS,
            matchHistory = recordRunToHistory(it.matchHistory, shop),
            activePlaceholder = null,
            selectedItemDetail = null,
          )
        }
      }
      shop.hearts <= 0 -> {
        _uiState.update {
          it.copy(
            showBattleScreen = false,
            battleOutcome = BattleOutcome.NONE,
            showBattleOutcomeSelector = false,
            runEndReason = RunEndReason.TEN_LOSSES,
            matchHistory = recordRunToHistory(it.matchHistory, shop),
            activePlaceholder = null,
            selectedItemDetail = null,
          )
        }
      }
      else -> {
        leaveShopNextDay()
        _uiState.update {
          it.copy(
            showBattleScreen = false,
            battleOutcome = BattleOutcome.NONE,
            showBattleOutcomeSelector = false,
            activePlaceholder = null,
            selectedItemDetail = null,
          )
        }
      }
    }
  }

  fun enterEndlessModeFromRunEnd() {
    leaveShopNextDay()
    _uiState.update { state ->
      state.copy(
        runEndReason = null,
        showShopScreen = true,
        showBattleScreen = false,
        isYagooBossBattle = false,
        previousRunEndReason = null,
        playerDamageDealtToBoss = 0,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        activePlaceholder = null,
        selectedItemDetail = null,
        shopState = state.shopState.copy(
          isEndlessMode = true,
          statusBanner = "Endless Mode active! Day ${state.shopState.day} shop ready.",
        ),
      )
    }
  }

  fun returnToMainMenuFromRunEnd() {
    _uiState.update {
      it.copy(
        runEndReason = null,
        showBattleScreen = false,
        isYagooBossBattle = false,
        previousRunEndReason = null,
        playerDamageDealtToBoss = 0,
        showShopScreen = false,
        activeModeLobby = null,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        activePlaceholder = null,
        selectedItemDetail = null,
      )
    }
  }

  fun applyConsumable(consumableIndex: Int, targetSlot: Int, targetIsTower: Boolean) {
    _uiState.update { state ->
      val shop = state.shopState
      val consumable = shop.consumableInventory.getOrNull(consumableIndex) ?: return@update state
      val consumableEntity = consumable.entity

      // Find target item
      val targetOwned: OwnedItem? = if (targetIsTower) {
        shop.towerSlots.getOrNull(targetSlot)
      } else {
        shop.benchSlots.getOrNull(targetSlot)
      } ?: return@update state

      // Apply consumable stat bonuses permanently to target's OwnedItem
      val stats = consumableEntity
      val newBonuses = mutableMapOf<String, Double>()
      if (stats.damage != null && stats.damage > 0) newBonuses["damage"] = stats.damage.toDouble()
      if (stats.burn != null && stats.burn > 0) newBonuses["burn"] = stats.burn.toDouble()
      if (stats.bleed != null && stats.bleed > 0) newBonuses["bleed"] = stats.bleed.toDouble()
      if (stats.poison != null && stats.poison > 0) newBonuses["poison"] = stats.poison.toDouble()
      if (stats.heal != null && stats.heal > 0) newBonuses["heal"] = stats.heal.toDouble()
      if (stats.shield != null && stats.shield > 0) newBonuses["shield"] = stats.shield.toDouble()
      if (stats.lifesteal != null && stats.lifesteal > 0) newBonuses["lifesteal"] = stats.lifesteal.toDouble()
      if (stats.crit != null && stats.crit > 0) newBonuses["crit"] = stats.crit.toDouble()
      if (stats.multicast != null && stats.multicast > 0) newBonuses["multicast"] = stats.multicast.toDouble()

      // Merge with existing permanent bonuses
      val mergedBonuses = targetOwned.permanentBonusStats.toMutableMap()
      for ((key, value) in newBonuses) {
        mergedBonuses[key] = (mergedBonuses[key] ?: 0.0) + value
      }

      val updatedOwned = targetOwned.copy(permanentBonusStats = mergedBonuses)

      // Remove consumable from inventory
      val nextConsumables = shop.consumableInventory.toMutableList()
      nextConsumables.removeAt(consumableIndex)

      val nextTower = shop.towerSlots.toMutableList()
      val nextBench = shop.benchSlots.toMutableList()
      if (targetIsTower) {
        nextTower[targetSlot] = updatedOwned
      } else {
        nextBench[targetSlot] = updatedOwned
      }

      state.copy(
        shopState = shop.copy(
          consumableInventory = nextConsumables,
          towerSlots = nextTower,
          benchSlots = nextBench,
          selectedTowerIndex = null,
          selectedBenchIndex = null,
          statusBanner = "Applied ${consumableEntity.name} to ${targetOwned.entity.name}! Permanent bonuses added.",
        ),
      )
    }
  }

  fun buyShopOffer(offerIndex: Int) {
    _uiState.update { state ->
      val shop = state.shopState
      val item = shop.shopOffers.getOrNull(offerIndex) ?: return@update state
      val price = currentItemPrice(item.cost, shop.day)
      if (shop.gold < price) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "Need $price Gold to buy ${item.name}."),
        )
      }
      val emptyTowerIdx = shop.towerSlots.indexOfFirst { it == null }
      val emptyBenchIdx = shop.benchSlots.indexOfFirst { it == null }
      if (emptyTowerIdx == -1 && emptyBenchIdx == -1) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "3x3 Tower & Bench are full! Sell an item first."),
        )
      }

      val ownedItem = OwnedItem(item, price)
      // Consumables go to consumable inventory, not tower/bench
      if (item.itemType.lowercase() == "consumable") {
        val nextConsumables = shop.consumableInventory + ownedItem
        val nextOffers = shop.shopOffers.toMutableList().apply { this[offerIndex] = null }
        state.copy(
          shopState = shop.copy(
            gold = shop.gold - price,
            consumableInventory = nextConsumables,
            shopOffers = nextOffers,
            selectedTowerIndex = null,
            selectedBenchIndex = null,
            statusBanner = "Purchased ${item.name} (consumable). Tap it in the consumable tray to apply.",
          ),
        )
        return@update state
      }

      val nextTower = shop.towerSlots.toMutableList()
      val nextBench = shop.benchSlots.toMutableList()
      if (emptyTowerIdx != -1) {
        nextTower[emptyTowerIdx] = ownedItem
      } else {
        nextBench[emptyBenchIdx] = ownedItem
      }
      val nextOffers = shop.shopOffers.toMutableList().apply { this[offerIndex] = null }

      state.copy(
        shopState = shop.copy(
          gold = shop.gold - price,
          towerSlots = nextTower,
          benchSlots = nextBench,
          shopOffers = nextOffers,
          selectedTowerIndex = null,
          selectedBenchIndex = null,
          statusBanner = "Placed ${item.name} into ${if (emptyTowerIdx != -1) "Tower slot ${emptyTowerIdx + 1}" else "Bench"}.",
        ),
      )
    }
  }

  fun tapTowerSlot(slotIndex: Int) {
    _uiState.update { state ->
      val shop = state.shopState
      val selTower = shop.selectedTowerIndex
      val selBench = shop.selectedBenchIndex

      when {
        selTower == slotIndex -> {
          // Second tap on same slot opens item detail if occupied
          val owned = shop.towerSlots[slotIndex]
          val item = owned?.entity
          if (item != null) {
            state.copy(
              selectedItemDetail = item,
              shopState = shop.copy(selectedTowerIndex = null, selectedBenchIndex = null),
            )
          } else {
            state.copy(shopState = shop.copy(selectedTowerIndex = null))
          }
        }
        selTower != null -> {
          val nextTower = shop.towerSlots.toMutableList()
          val temp = nextTower[selTower]
          nextTower[selTower] = nextTower[slotIndex]
          nextTower[slotIndex] = temp
          state.copy(
            shopState = shop.copy(
              towerSlots = nextTower,
              selectedTowerIndex = null,
              selectedBenchIndex = null,
              statusBanner = "Moved item in 3x3 Tower.",
            ),
          )
        }
        selBench != null -> {
          val nextTower = shop.towerSlots.toMutableList()
          val nextBench = shop.benchSlots.toMutableList()
          val temp = nextBench[selBench]
          nextBench[selBench] = nextTower[slotIndex]
          nextTower[slotIndex] = temp
          state.copy(
            shopState = shop.copy(
              towerSlots = nextTower,
              benchSlots = nextBench,
              selectedTowerIndex = null,
              selectedBenchIndex = null,
              statusBanner = "Swapped Bench & 3x3 Tower slot.",
            ),
          )
        }
        shop.towerSlots[slotIndex] != null -> {
          state.copy(
            shopState = shop.copy(
              selectedTowerIndex = slotIndex,
              selectedBenchIndex = null,
              statusBanner = "Tap another slot to move, or tap again to inspect.",
            ),
          )
        }
        else -> state
      }
    }
  }

  fun tapBenchSlot(slotIndex: Int) {
    _uiState.update { state ->
      val shop = state.shopState
      val selTower = shop.selectedTowerIndex
      val selBench = shop.selectedBenchIndex

      when {
        selBench == slotIndex -> {
          val owned = shop.benchSlots[slotIndex]
          val item = owned?.entity
          if (item != null) {
            state.copy(
              selectedItemDetail = item,
              shopState = shop.copy(selectedTowerIndex = null, selectedBenchIndex = null),
            )
          } else {
            state.copy(shopState = shop.copy(selectedBenchIndex = null))
          }
        }
        selBench != null -> {
          val nextBench = shop.benchSlots.toMutableList()
          val temp = nextBench[selBench]
          nextBench[selBench] = nextBench[slotIndex]
          nextBench[slotIndex] = temp
          state.copy(
            shopState = shop.copy(
              benchSlots = nextBench,
              selectedTowerIndex = null,
              selectedBenchIndex = null,
            ),
          )
        }
        selTower != null -> {
          val nextTower = shop.towerSlots.toMutableList()
          val nextBench = shop.benchSlots.toMutableList()
          val temp = nextTower[selTower]
          nextTower[selTower] = nextBench[slotIndex]
          nextBench[slotIndex] = temp
          state.copy(
            shopState = shop.copy(
              towerSlots = nextTower,
              benchSlots = nextBench,
              selectedTowerIndex = null,
              selectedBenchIndex = null,
            ),
          )
        }
        shop.benchSlots[slotIndex] != null -> {
          state.copy(
            shopState = shop.copy(
              selectedBenchIndex = slotIndex,
              selectedTowerIndex = null,
              statusBanner = "Tap a 3x3 Tower slot to equip, or tap again to inspect.",
            ),
          )
        }
        else -> state
      }
    }
  }

  fun sellSelectedItem() {
    _uiState.update { state ->
      val shop = state.shopState
      val towerIdx = shop.selectedTowerIndex
      val benchIdx = shop.selectedBenchIndex
      when {
        towerIdx != null && shop.towerSlots[towerIdx] != null -> {
          val owned = shop.towerSlots[towerIdx]!!
          val item = owned.entity
          val refund = ceil(owned.purchasePrice * 0.60).toInt().coerceAtLeast(5)
          val nextTower = shop.towerSlots.toMutableList().apply { this[towerIdx] = null }
          state.copy(
            shopState = shop.copy(
              gold = shop.gold + refund,
              towerSlots = nextTower,
              selectedTowerIndex = null,
              statusBanner = "Sold ${item.name} for +$refund Gold.",
            ),
          )
        }
        benchIdx != null && shop.benchSlots[benchIdx] != null -> {
          val owned = shop.benchSlots[benchIdx]!!
          val item = owned.entity
          val refund = ceil(owned.purchasePrice * 0.60).toInt().coerceAtLeast(5)
          val nextBench = shop.benchSlots.toMutableList().apply { this[benchIdx] = null }
          state.copy(
            shopState = shop.copy(
              gold = shop.gold + refund,
              benchSlots = nextBench,
              selectedBenchIndex = null,
              statusBanner = "Sold ${item.name} for +$refund Gold.",
            ),
          )
        }
        else -> state
      }
    }
  }

  private fun currentRerollCost(rerolls: Int): Int {
    // Holo-Siege: first 15 rerolls cost 3G each, then +2G each additional
    return if (rerolls < 15) 3 else 3 + (2 * (rerolls - 14))
  }

  private fun currentItemPrice(baseCost: Int, day: Int): Int {
    // Holo-Siege: base cost increases by 3% per day, compounded, rounded up
    // Day 1 uses base cost
    return ceil(baseCost * Math.pow(1.03, (day - 1).coerceAtLeast(0).toDouble())).toInt()
  }

  fun getCurrentItemPrice(item: GameItemEntity, day: Int): Int {
    return currentItemPrice(item.cost, day)
  }

  fun rerollShop() {
    _uiState.update { state ->
      val shop = state.shopState
      val cost = currentRerollCost(shop.rerollsThisShop)
      if (shop.gold < cost) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "Need $cost Gold to reroll."),
        )
      }
      val pool = filteredItemPool(state.items, state.selectedPackIds)
      val offers = rollOffers(pool, count = 7)
      state.copy(
        shopState = shop.copy(
          gold = shop.gold - cost,
          rerollsThisShop = shop.rerollsThisShop + 1,
          isFrozen = false,
          shopOffers = offers,
          luckyCalloutItem = offers.filterNotNull().maxByOrNull { it.cost }?.name ?: "Hololive Relic",
          statusBanner = "Shop refreshed! Next reroll: ${currentRerollCost(shop.rerollsThisShop + 1)}G.",
        ),
      )
    }
  }

  fun toggleFreezeShop() {
    _uiState.update { state ->
      val shop = state.shopState
      val nextFrozen = !shop.isFrozen
      state.copy(
        shopState = shop.copy(
          isFrozen = nextFrozen,
          statusBanner = if (nextFrozen) "Shop offers frozen for next day." else "Shop offers unfrozen.",
        ),
      )
    }
  }

  fun buyShopXp() {
    _uiState.update { state ->
      val shop = state.shopState
      if (shop.gold < shop.xpCost) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "Need ${shop.xpCost} Gold to buy XP."),
        )
      }
      val nextXp = shop.xp + 12
      val leveledUp = nextXp >= shop.maxXp
      val newLevel = if (leveledUp) shop.level + 1 else shop.level
      val remXp = if (leveledUp) nextXp - shop.maxXp else nextXp
      val newMaxHp = if (leveledUp) shop.maxTowerHp + 350 else shop.maxTowerHp

      state.copy(
        shopState = shop.copy(
          gold = shop.gold - shop.xpCost,
          level = newLevel,
          xp = remXp,
          towerHp = newMaxHp,
          maxTowerHp = newMaxHp,
          statusBanner = if (leveledUp) "Tower reached Level $newLevel!" else "+12 Tower XP.",
        ),
      )
    }
  }

  fun leaveShopNextDay() {
    _uiState.update { state ->
      val shop = state.shopState
      val pool = filteredItemPool(state.items, state.selectedPackIds)
      val nextOffers = if (shop.isFrozen) shop.shopOffers else rollOffers(pool, count = 7)
      val nextDay = shop.day + 1
      state.copy(
        shopState = shop.copy(
          day = nextDay,
          rerollsThisShop = 0,
          consumableInventory = emptyList(),
          selectedUnitTags = state.shopState.selectedUnitTags,
          gold = shop.gold + shop.income,
          isFrozen = false,
          shopOffers = nextOffers,
          luckyCalloutItem = nextOffers.filterNotNull().maxByOrNull { it.cost }?.name ?: "Hololive Relic",
          statusBanner = "Day $nextDay arrived! +${shop.income} Income Gold.",
        ),
      )
    }
  }

  private fun filteredItemPool(all: List<GameItemEntity>, selectedPackIds: Set<String>): List<GameItemEntity> {
    if (all.isEmpty()) return emptyList()
    
    // If unit tags are selected, filter by unit tag instead of packs
    val selectedTags = shopState.selectedUnitTags
    if (selectedTags.isNotEmpty()) {
      val tagCodes = selectedTags.map { it.code }.toSet()
      val filtered = all.filter { item ->
        val legacyTag = item.tags
        UnitTagCatalog.legacyTagToCode(legacyTag) in tagCodes
      }
      return filtered.ifEmpty { all }
    }
    
    val filtered = if (selectedPackIds.isEmpty()) {
      all
    } else {
      all.filter { item ->
        item.packId in selectedPackIds ||
          (item.secondaryPackId != null && item.secondaryPackId in selectedPackIds) ||
          ("alum" in selectedPackIds && item.isAlumni)
      }
    }
    return filtered.ifEmpty { all }
  }

  private fun rollOffers(pool: List<GameItemEntity>, count: Int): List<GameItemEntity?> {
    if (pool.isEmpty()) return List(count) { null }
    return List(count) { pool.random() }
  }

  fun openCollection() {
    _uiState.update {
      it.copy(
        showCollectionScreen = true,
        showHistoryScreen = false,
        activeModeLobby = null,
        showShopScreen = false,
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
      )
    }
  }

  fun closeCollection() {
    _uiState.update {
      it.copy(
        showCollectionScreen = false,
        activePlaceholder = null,
        selectedItemDetail = null,
      )
    }
  }

  fun openHistory() {
    _uiState.update {
      it.copy(
        showHistoryScreen = true,
        showCollectionScreen = false,
        activeModeLobby = null,
        showShopScreen = false,
        showBattleScreen = false,
        runEndReason = null,
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
      )
    }
  }

  fun closeHistory() {
    _uiState.update {
      it.copy(
        showHistoryScreen = false,
        activePlaceholder = null,
        selectedItemDetail = null,
      )
    }
  }

  fun selectHistoryTab(tab: HistoryTab) {
    _uiState.update { it.copy(historyTab = tab) }
  }

  fun toggleHistoryFavorite(entryId: Long) {
    _uiState.update { state ->
      state.copy(
        matchHistory = state.matchHistory.map { entry ->
          if (entry.id == entryId) entry.copy(isFavorite = !entry.isFavorite) else entry
        },
      )
    }
  }

  fun addSampleHistoryPreview() {
    _uiState.update { state ->
      val pool = state.items
      if (pool.isEmpty()) return@update state
      val nineItems = List(9) { idx -> pool[(idx * 7) % pool.size] }
      val dateLabel = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
      val previewEntry = MatchHistoryEntry(
        id = System.nanoTime(),
        dateLabel = dateLabel,
        towerSlots = nineItems,
        day = 14,
        wins = 10,
        hearts = 4,
        isFavorite = false,
      )
      state.copy(matchHistory = listOf(previewEntry) + state.matchHistory)
    }
  }

  private fun recordRunToHistory(
    existing: List<MatchHistoryEntry>,
    shop: ShopUiState,
  ): List<MatchHistoryEntry> {
    val dateLabel = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val slots = List(9) { idx -> shop.towerSlots.getOrNull(idx)?.entity }
    val entry = MatchHistoryEntry(
      id = System.nanoTime(),
      dateLabel = dateLabel,
      towerSlots = slots,
      day = shop.day,
      wins = shop.wins,
      hearts = shop.hearts,
    )
    return listOf(entry) + existing
  }

  fun selectCollectionTab(tab: CollectionTab) {
    _uiState.update { it.copy(collectionTab = tab) }
  }

  fun toggleStarFilter(tier: ItemRarityTier) {
    _uiState.update { state ->
      val next = if (state.selectedStarFilter == tier) null else tier
      state.copy(selectedStarFilter = next)
    }
  }

  fun openItemDetail(item: GameItemEntity) {
    _uiState.update {
      it.copy(
        selectedItemDetail = item,
        activePlaceholder = null,
        showQuitConfirm = false,
      )
    }
  }

  fun togglePack(packId: String) {
    _uiState.update { state ->
      val current = state.selectedPackIds
      val updated = if (packId in current) {
        current - packId
      } else if (current.size < HoloPackCatalog.MAX_SELECTED_PACKS) {
        current + packId
      } else {
        current
      }
      state.copy(selectedPackIds = updated)
    }
  }

  fun selectAllPacks() {
    _uiState.update { state ->
      val updated = HoloPackCatalog.packs
        .take(HoloPackCatalog.MAX_SELECTED_PACKS)
        .map { it.id }
        .toSet()
      state.copy(selectedPackIds = updated)
    }
  }

  fun clearAllPacks() {
    _uiState.update { it.copy(selectedPackIds = emptySet()) }
  }

  fun randomizePacks() {
    _uiState.update { state ->
      val randomCount = Random.nextInt(3, HoloPackCatalog.MAX_SELECTED_PACKS + 1)
      val picked = HoloPackCatalog.packs
        .shuffled()
        .take(randomCount)
        .map { it.id }
        .toSet()
      state.copy(
        selectedPackIds = picked,
        randomPackCount = randomCount,
      )
    }
  }

  fun togglePerkPlaceholder(tileIndex: Int) {
    _uiState.update { state ->
      val current = state.selectedPerkPlaceholders
      val updated = if (tileIndex in current) {
        current
      } else {
        (current.drop(1) + tileIndex).take(4)
      }
      state.copy(selectedPerkPlaceholders = updated)
    }
  }

  fun openPlaceholder(title: String, category: String, description: String) {
    _uiState.update {
      it.copy(
        activePlaceholder = PlaceholderModalData(
          title = title,
          category = category,
          description = description,
        ),
        selectedItemDetail = null,
        showQuitConfirm = false,
      )
    }
  }

  fun openQuitConfirm() {
    _uiState.update {
      it.copy(
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = true,
      )
    }
  }

  fun closeOverlays() {
    _uiState.update {
      it.copy(
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
        showBattleOutcomeSelector = false,
      )
    }
  }

  fun cycleServerRegion() {
    val regions = ServerRegion.entries
    val nextIdx = (regions.indexOf(_uiState.value.serverRegion) + 1) % regions.size
    _uiState.update { it.copy(serverRegion = regions[nextIdx]) }
  }


  fun runCombatFromShop() {
    val state = _uiState.value
    val shop = state.shopState

    // Validation: prevent battle if already in progress
    if (state.showBattleScreen && state.battleOutcome != BattleOutcome.NONE) {
      _uiState.update {
        it.copy(
          shopState = shop.copy(statusBanner = "Battle already in progress.")
        )
      }
      return
    }

    // Validation: tower must have at least one item
    val playerItems = shop.towerSlots.filterNotNull()
    if (playerItems.isEmpty()) {
      _uiState.update {
        it.copy(
          shopState = shop.copy(statusBanner = "Place at least one item in your tower before fighting.")
        )
      }
      return
    }

    // Validation: day and level must be positive
    if (shop.day < 1 || shop.level < 1) {
      _uiState.update {
        it.copy(
          shopState = shop.copy(statusBanner = "Invalid run state. Return to lobby.")
        )
      }
      return
    }

    val delta = BattleRunner.runBattle(
      towerSlots = shop.towerSlots,
      day = shop.day,
      level = shop.level,
      currentGold = shop.gold,
      currentXp = shop.xp,
      currentMaxXp = shop.maxXp,
      currentLevel = shop.level,
      currentMaxTowerHp = shop.maxTowerHp,
      currentWins = shop.wins,
      currentHearts = shop.hearts,
      currentIncome = shop.income,
      maxWins = shop.maxWins,
      isEndlessMode = shop.isEndlessMode
    )

    val nextXp = shop.xp + delta.xpGained
    var newLevel = shop.level
    var remXp = nextXp
    var newMaxHp = shop.maxTowerHp
    var leveledUp = false
    while (remXp >= newLevel * 4 + 56) {
      remXp -= (newLevel * 4 + 56)
      newLevel++
      leveledUp = true
      newMaxHp += 350
    }
    // apply boss/ability max HP changes from engine (newMaxTowerHp reflects engine state)
    newMaxHp = delta.newMaxTowerHp.coerceAtLeast(newMaxHp)

    val nextWins = if (delta.outcome == BattleOutcome.VICTORY) {
      if (shop.isEndlessMode) shop.wins + 1 else (shop.wins + 1).coerceAtMost(shop.maxWins)
    } else shop.wins

    val nextHearts = if (delta.outcome == BattleOutcome.DEFEAT) (shop.hearts - 1).coerceAtLeast(0) else shop.hearts

    val isEndlessUnlocked = !shop.isEndlessMode && nextWins >= shop.maxWins

    _uiState.update {
      it.copy(
        showBattleScreen = true,
        battleOutcome = delta.outcome,
        shopState = shop.copy(
          gold = shop.gold + delta.goldChange,
          xp = remXp,
          level = newLevel,
          maxXp = if (leveledUp) newLevel * 4 + 56 else shop.maxXp,
          towerHp = newMaxHp,
          maxTowerHp = newMaxHp,
          wins = nextWins,
          hearts = nextHearts,
          statusBanner = "${delta.outcome.toString().capitalize()} in ${delta.durationSeconds.toInt()}s.",
        ),
      )
    }

    // If endless unlocked, signal run end so summary offers endless choice
    if (isEndlessUnlocked) {
      _uiState.update {
        it.copy(
          runEndReason = com.example.ui.RunEndReason.TEN_WINS,
          battleOutcome = BattleOutcome.NONE,
        )
      }
    }
  }

  fun runLiveCombat() {
    val state = _uiState.value
    val shop = state.shopState

    // Validation
    if (state.showBattleScreen && state.battleOutcome != BattleOutcome.NONE) {
      return
    }
    val playerItems = shop.towerSlots.filterNotNull()
    if (playerItems.isEmpty()) {
      _uiState.update {
        it.copy(
          shopState = shop.copy(statusBanner = "Place at least one item in your tower before fighting.")
        )
      }
      return
    }

    // Build combat items from tower slots
    val combatItems = playerItems.map { owned ->
      BattleRunner.toCombatItem(owned)
    }

    val enemyItems = EnemyTowerGenerator.generate(
      day = shop.day,
      level = shop.level,
      pool = state.items,
      enemyMaxHp = shop.maxTowerHp.toDouble(),
    )

    // Run combat engine
    val engine = CombatEngine()
    val result = engine.startBattle(combatItems, enemyItems, shop.maxTowerHp.toDouble())

    // Initialize live battle state
    _liveBattle.update {
      it.copy(
        isActive = true,
        timerSeconds = 60,
        isOvertime = false,
        playerHp = result.initialPlayerSnapshot?.hp ?: shop.maxTowerHp.toDouble(),
        playerMaxHp = result.initialPlayerSnapshot?.maxHp ?: shop.maxTowerHp.toDouble(),
        playerBlock = result.initialPlayerSnapshot?.block ?: 0.0,
        playerAilments = result.initialPlayerSnapshot?.ailments ?: emptyMap(),
        enemyHp = result.initialEnemySnapshot?.hp ?: shop.maxTowerHp.toDouble(),
        enemyMaxHp = result.initialEnemySnapshot?.maxHp ?: shop.maxTowerHp.toDouble(),
        enemyBlock = result.initialEnemySnapshot?.block ?: 0.0,
        enemyAilments = result.initialEnemySnapshot?.ailments ?: emptyMap(),
        battleLog = result.battleLog,
        outcome = BattleOutcome.NONE,
      )
    }

    // Replay events with delay using coroutine
    viewModelScope.launch {
      val events = result.events.sortedBy { it.time }
      var lastTime = 0.0
      for (event in events) {
        val delayMs = ((event.time - lastTime) * 1000).toLong().coerceAtLeast(0).coerceAtMost(200)
        if (delayMs > 0) {
          delay(delayMs)
        }
        lastTime = event.time

        // Update live state based on event
        _liveBattle.update { battle ->
          val updatedLog = battle.battleLog + listOf("T${event.time.toInt().toString().padStart(3, '0')}s [${if (event.side == 0) "P" else "E"}] ${event.message}")
          val timerSeconds = (60 - event.time).coerceAtLeast(0).toInt()
          val isOvertime = event.time > 60.0

          // Update HP from snapshots if available (we don't have per-event snapshots,
          // so we approximate by tracking damage from log messages)
          it.copy(
            timerSeconds = timerSeconds,
            isOvertime = isOvertime,
            battleLog = updatedLog.takeLast(20),
          )
        }
      }

      // Apply final result
      _uiState.update {
        it.copy(
          battleOutcome = when (result.winner) {
            "PLAYER" -> BattleOutcome.VICTORY
            else -> BattleOutcome.DEFEAT
          },
        )
      }

      _liveBattle.update {
        it.copy(
          isActive = false,
          outcome = when (result.winner) {
            "PLAYER" -> BattleOutcome.VICTORY
            else -> BattleOutcome.DEFEAT
          },
        )
      }

      // Apply shop deltas after battle ends
      val nextXp = shop.xp + result.durationSeconds.toInt() // simplified XP
      _uiState.update { state ->
        val shop = state.shopState
        it.copy(
          shopState = shop.copy(
            gold = shop.gold + result.playerGoldGained,
            statusBanner = "Battle complete: ${result.winner}",
          ),
        )
      }
    }
  }

}

