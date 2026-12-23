package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveTrait
import com.example.data.CollectionTab
import com.example.data.HoloPackCatalog
import com.example.data.ItemRarityTier
import com.example.data.MatchMode
import com.example.data.OshiCrestPreset
import com.example.data.ServerRegion
import com.example.data.TraitCatalog
import com.example.data.TraitEffectType
import com.example.data.TraitModifierCalculator
import com.example.data.TraitModifiers
import com.example.data.UnitTag
import com.example.data.UnitTagCatalog
import com.example.data.db.GameItemEntity
import com.example.data.db.HoloTowerDatabase
import com.example.data.db.ItemDrawableRegistry
import com.example.data.db.ItemRepository
import com.example.data.db.OwnedItem
import com.example.data.combat.BattleRunner
import com.example.data.combat.BattleRunner.BattleOutcomeDelta
import com.example.data.combat.CombatEngine
import com.example.data.combat.EnemyTowerGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    val activePlayerSlot: Int? = null,
    val activeEnemySlot: Int? = null,
    val playerPulseId: Int = 0,
    val enemyPulseId: Int = 0,
    val lastActionLabel: String = "",
    val goldGained: Int = 0,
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
  val activeTraits: List<ActiveTrait> = emptyList(),
  val xpCost: Int = 4,
  val isFrozen: Boolean = false,
  val isEndlessMode: Boolean = false,
  val towerSlots: List<OwnedItem?> = List(9) { null },
  val benchSlots: List<OwnedItem?> = List(6) { null },
  val shopOffers: List<GameItemEntity?> = emptyList(),
  val selectedTowerIndex: Int? = null,
  val selectedBenchIndex: Int? = null,
  val luckyCalloutItem: String = "Sora mascot",
  val statusBanner: String? = null,
  val enemyTowerSlots: List<GameItemEntity?> = List(9) { null },
  val enemyMaxTowerHp: Int = 800,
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

  private var battlePlaybackJob: Job? = null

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
        showUnitTagSelection = false,
        showTraitSelection = false,
        showShopScreen = false,
        showBattleScreen = false,
        showCollectionScreen = false,
        showHistoryScreen = false,
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
      )
    }
  }

  fun closeModeLobby() {
    battlePlaybackJob?.cancel()
    _uiState.update {
      it.copy(
        activeModeLobby = null,
        showUnitTagSelection = false,
        showTraitSelection = false,
        showShopScreen = false,
        activePlaceholder = null,
      )
    }
  }

  fun openUnitTagSelection() {
    _uiState.update {
      it.copy(
        showUnitTagSelection = true,
        showTraitSelection = false,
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
        showUnitTagSelection = false,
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

  fun toggleTraitCandidate(traitIndex: Int) {
    _uiState.update { state ->
      val current = state.selectedPerkPlaceholders
      val updated = if (traitIndex in current) {
        current - traitIndex
      } else if (current.size < 15) {
        current + traitIndex
      } else {
        current
      }
      state.copy(selectedPerkPlaceholders = updated)
    }
  }

  fun spinTraitSlots() {
    val state = _uiState.value
    val selected = state.selectedPerkPlaceholders
    if (selected.size != 15) return

    // Spin 3 winning slots with replacement
    val winningSlots = List(3) { Random.nextInt(selected.size) }
    val wonTraitIndices = winningSlots.map { selected[it] }

    // Convert to ActiveTrait entries
    val newTraits = mutableListOf<ActiveTrait>()
    for (idx in wonTraitIndices) {
      val def = TraitCatalog.ALL_TRAITS.getOrNull(idx)
      if (def != null) {
        // Check if already active, increment stack
        val existing = newTraits.find { it.definition.id == def.id }
        if (existing != null) {
          newTraits.remove(existing)
          newTraits.add(ActiveTrait(def, existing.stackCount + 1))
        } else {
          newTraits.add(ActiveTrait(def, 1))
        }
      }
    }

    // Merge with existing active traits
    val allTraits = mutableListOf<ActiveTrait>()
    allTraits.addAll(state.shopState.activeTraits)
    for (newTrait in newTraits) {
      val existing = allTraits.find { it.definition.id == newTrait.definition.id }
      if (existing != null) {
        allTraits.remove(existing)
        allTraits.add(ActiveTrait(newTrait.definition, existing.stackCount + newTrait.stackCount))
      } else {
        allTraits.add(newTrait)
      }
    }

    _uiState.update {
      it.copy(
        showTraitSelection = false,
        shopState = it.shopState.copy(activeTraits = allTraits),
      )
    }
    openShopFromLobby()
  }

  fun applyTraitsToShop() {
    val state = _uiState.value
    val shop = state.shopState
    val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)

    _uiState.update {
      it.copy(
        shopState = shop.copy(
          income = (shop.income + modifiers.incomeFlat).toInt(),
          rerollCost = (shop.rerollCost * (1.0 - modifiers.rerollDiscount).coerceAtLeast(0.0)).toInt(),
          xpCost = (shop.xpCost * (1.0 - modifiers.rerollDiscount).coerceAtLeast(0.0)).toInt(),
        ),
      )
    }
  }

  fun openShopFromLobby() {
    applyTraitsToShop()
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
        showUnitTagSelection = false,
        showTraitSelection = false,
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
          gold = 65 + state.shopState.activeTraits.fold(0) { acc, t ->
            if (t.definition.effectType == TraitEffectType.STARTING_GOLD) {
              acc + TraitCatalog.calculateStackedValue(t.definition, t.stackCount).toInt()
            } else {
              acc
            }
          },
          income = (55 + TraitModifierCalculator.calculate(state.shopState.activeTraits).incomeFlat).toInt(),
          rerollsThisShop = 0,
          consumableInventory = emptyList(),
          selectedUnitTags = state.shopState.selectedUnitTags,
          activeTraits = state.shopState.activeTraits,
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
        showUnitTagSelection = false,
        showTraitSelection = false,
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
          activeTraits = state.shopState.activeTraits,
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
    battlePlaybackJob?.cancel()
    val state = _uiState.value
    val shop = state.shopState
    val pool = state.items

    val enemyEntities = EnemyTowerGenerator.generateEntities(
      day = shop.day,
      pool = pool,
    )

    _liveBattle.value = LiveBattleState(
      isActive = false,
      playerHp = shop.maxTowerHp.toDouble(),
      playerMaxHp = shop.maxTowerHp.toDouble(),
      enemyHp = shop.maxTowerHp.toDouble(),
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
          enemyTowerSlots = enemyEntities,
          enemyMaxTowerHp = shop.maxTowerHp,
        ),
      )
    }
  }

  fun openYagooBossBattle() {
    battlePlaybackJob?.cancel()
    val hp = _uiState.value.shopState.maxTowerHp.toDouble()
    _liveBattle.value = LiveBattleState(
      isActive = false,
      playerHp = hp,
      playerMaxHp = hp,
      enemyHp = hp,
      enemyMaxHp = hp,
    )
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
    battlePlaybackJob?.cancel()
    _liveBattle.update { it.copy(isActive = false, activePlayerSlot = null, activeEnemySlot = null) }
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
    battlePlaybackJob?.cancel()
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
      if (item.itemType.lowercase() == "consumable") {
        val nextConsumables = shop.consumableInventory + ownedItem
        val nextOffers = shop.shopOffers.toMutableList().apply { this[offerIndex] = null }
        return@update state.copy(
          shopState = shop.copy(
            gold = shop.gold - price,
            consumableInventory = nextConsumables,
            shopOffers = nextOffers,
            selectedTowerIndex = null,
            selectedBenchIndex = null,
            statusBanner = "Purchased ${item.name} (consumable). Tap it to apply.",
          ),
        )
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

  fun applyConsumable(consumableIdx: Int, targetSlotIdx: Int, applyToTower: Boolean = true) {
    _uiState.update { state ->
      val shop = state.shopState
      val consumable = shop.consumableInventory.getOrNull(consumableIdx) ?: return@update state
      val targetSlots = (if (applyToTower) shop.towerSlots else shop.benchSlots).toMutableList()
      val resolvedIdx = when {
        targetSlotIdx in targetSlots.indices && targetSlots[targetSlotIdx] != null -> targetSlotIdx
        else -> targetSlots.indexOfFirst { it != null }
      }
      if (resolvedIdx == -1) {
        return@update state.copy(
          shopState = shop.copy(
            statusBanner = "Place an item in your ${if (applyToTower) "Tower" else "Bench"} before using ${consumable.entity.name}.",
          ),
        )
      }
      val target = targetSlots[resolvedIdx]!!
      val cEntity = consumable.entity
      val statKey = when {
        (cEntity.shield ?: 0) > 0 -> "shield"
        (cEntity.heal ?: 0) > 0 -> "heal"
        (cEntity.crit ?: 0) > 0 -> "crit"
        else -> "damage"
      }
      val bonusAmt = when (statKey) {
        "shield" -> (cEntity.shield ?: 5).toDouble()
        "heal" -> (cEntity.heal ?: 5).toDouble()
        "crit" -> (cEntity.crit ?: 5).toDouble()
        else -> (cEntity.damage ?: 5).coerceAtLeast(1).toDouble()
      }
      val nextBonuses = target.permanentBonusStats.toMutableMap().apply {
        this[statKey] = (this[statKey] ?: 0.0) + bonusAmt
      }
      targetSlots[resolvedIdx] = target.copy(permanentBonusStats = nextBonuses)
      val nextConsumables = shop.consumableInventory.toMutableList().apply { removeAt(consumableIdx) }
      state.copy(
        shopState = shop.copy(
          towerSlots = if (applyToTower) targetSlots else shop.towerSlots,
          benchSlots = if (applyToTower) shop.benchSlots else targetSlots,
          consumableInventory = nextConsumables,
          statusBanner = "Applied ${cEntity.name}: +${bonusAmt.toInt()} $statKey to ${target.entity.name}.",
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
          val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
          val refund = ceil(owned.purchasePrice * 0.60 * modifiers.sellMult).toInt().coerceAtLeast(5)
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
          val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
          val refund = ceil(owned.purchasePrice * 0.60 * modifiers.sellMult).toInt().coerceAtLeast(5)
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

  fun rerollShop() {
    _uiState.update { state ->
      val shop = state.shopState
      val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
      val baseCost = if (shop.rerollsThisShop < 15) 3 else 3 + (2 * (shop.rerollsThisShop - 14))
      val cost = (baseCost * (1.0 - modifiers.rerollDiscount).coerceAtLeast(0.0)).toInt()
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
          statusBanner = "Shop refreshed! Next reroll: ${(if (shop.rerollsThisShop + 1 < 15) 3 else 3 + (2 * (shop.rerollsThisShop + 1 - 14))) * (1.0 - modifiers.rerollDiscount).toInt()}G.",
        ),
      )
    }
  }

  fun toggleFreezeShop() {
    _uiState.update { state ->
      val shop = state.shopState
      val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
      val nextFrozen = !shop.isFrozen
      // If Freeze Master trait is active, freezing doesn't cost a reroll
      val actuallyFrozen = if (nextFrozen && modifiers.freezeFreeReroll) true else nextFrozen
      state.copy(
        shopState = shop.copy(
          isFrozen = actuallyFrozen,
          statusBanner = if (actuallyFrozen) "Shop offers frozen for next day." else "Shop offers unfrozen.",
        ),
      )
    }
  }

  fun buyShopXp() {
    _uiState.update { state ->
      val shop = state.shopState
      val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
      val baseXpCost = 56 + (4 * shop.level)
      val xpCost = (baseXpCost * (1.0 - modifiers.rerollDiscount).coerceAtLeast(0.0)).toInt()
      if (shop.gold < xpCost) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "Need $xpCost Gold to buy XP."),
        )
      }
      val nextXp = shop.xp + 12
      val leveledUp = nextXp >= shop.maxXp
      val newLevel = if (leveledUp) shop.level + 1 else shop.level
      val remXp = if (leveledUp) nextXp - shop.maxXp else nextXp
      val newMaxHp = if (leveledUp) shop.maxTowerHp + 350 else shop.maxTowerHp

      state.copy(
        shopState = shop.copy(
          gold = shop.gold - xpCost,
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
    val selectedTags = _uiState.value.shopState.selectedUnitTags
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

  private fun currentItemPrice(baseCost: Int, day: Int): Int {
    val modifiers = TraitModifierCalculator.calculate(_uiState.value.shopState.activeTraits)
    val dayDiscount = modifiers.dayDiscount
    val adjustedRate = 1.03 - dayDiscount
    return ceil(baseCost * Math.pow(adjustedRate, (day - 1).coerceAtLeast(0).toDouble())).toInt()
  }

  fun getCurrentItemPrice(item: GameItemEntity, day: Int): Int {
    return currentItemPrice(item.cost, day)
  }

  fun runLiveCombat() = runCombatFromShop()

  fun runCombatFromShop() {
    val state = _uiState.value
    val shop = state.shopState
    val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)

    if (_liveBattle.value.isActive || (state.showBattleScreen && state.battleOutcome != BattleOutcome.NONE)) {
      _uiState.update {
        it.copy(
          shopState = shop.copy(statusBanner = "Battle already in progress.")
        )
      }
      return
    }

    val playerSlotIndices = shop.towerSlots.mapIndexedNotNull { idx, item -> if (item != null) idx else null }
    val playerItems = shop.towerSlots.filterNotNull()
    if (playerItems.isEmpty()) {
      _uiState.update {
        it.copy(
          shopState = shop.copy(statusBanner = "Place at least one item in your tower before fighting.")
        )
      }
      return
    }

    if (shop.day < 1 || shop.level < 1) {
      _uiState.update {
        it.copy(
          shopState = shop.copy(statusBanner = "Invalid run state. Return to lobby.")
        )
      }
      return
    }

    val combatItems = playerItems.map { owned ->
      BattleRunner.toCombatItem(owned, modifiers)
    }

    val enemySlotIndices = shop.enemyTowerSlots.mapIndexedNotNull { idx, item -> if (item != null) idx else null }
    val enemyItems = when {
      state.isYagooBossBattle -> EnemyTowerGenerator.generateYagooBoss(
        day = shop.day,
        level = shop.level,
        modifiers = modifiers,
      )
      shop.enemyTowerSlots.any { it != null } -> shop.enemyTowerSlots.filterNotNull().map {
        EnemyTowerGenerator.toCombatItem(it, shop.day, shop.level, modifiers)
      }
      else -> EnemyTowerGenerator.generate(
        day = shop.day,
        level = shop.level,
        pool = state.items,
        enemyMaxHp = shop.maxTowerHp.toDouble(),
        modifiers = modifiers,
      )
    }

    val engine = CombatEngine()
    val result = engine.startBattle(combatItems, enemyItems, shop.maxTowerHp.toDouble(), modifiers)
    val startPlayerMaxHp = (shop.maxTowerHp * modifiers.maxHpMult).toInt().coerceAtLeast(1).toDouble()
    val startEnemyMaxHp = shop.enemyMaxTowerHp.coerceAtLeast(1).toDouble()
    val finalOutcome = if (result.winner == "PLAYER") BattleOutcome.VICTORY else BattleOutcome.DEFEAT
    val goldGainFinal = if (finalOutcome == BattleOutcome.VICTORY) {
      (result.playerGoldGained * modifiers.goldMult).toInt()
    } else {
      0
    }

    _liveBattle.value = LiveBattleState(
      isActive = true,
      timerSeconds = 60,
      isOvertime = false,
      playerHp = startPlayerMaxHp,
      playerMaxHp = startPlayerMaxHp,
      playerBlock = 0.0,
      playerAilments = emptyMap(),
      enemyHp = startEnemyMaxHp,
      enemyMaxHp = startEnemyMaxHp,
      enemyBlock = 0.0,
      enemyAilments = emptyMap(),
      activePlayerSlot = null,
      activeEnemySlot = null,
      lastActionLabel = "Battle starting...",
      goldGained = 0,
      battleLog = emptyList(),
      outcome = BattleOutcome.NONE,
    )

    battlePlaybackJob?.cancel()
    battlePlaybackJob = viewModelScope.launch {
      val sorted = result.events.sortedBy { it.time }
      val maxKeyframes = 42
      val keyframes = if (sorted.size <= maxKeyframes) {
        sorted
      } else {
        val step = sorted.size.toDouble() / (maxKeyframes - 1)
        (0 until maxKeyframes - 1).map { i -> sorted[(i * step).toInt().coerceIn(sorted.indices)] } + sorted.last()
      }

      var lastTime = 0.0
      val streamedLog = mutableListOf<String>()
      for (event in keyframes) {
        val delayMs = if (event.time <= 0.0) {
          110L
        } else {
          ((event.time - lastTime) * 350.0).toLong().coerceIn(90L, 240L)
        }
        delay(delayMs)
        lastTime = event.time

        val line = "T${event.time.toInt().toString().padStart(2, '0')}s [${if (event.side == 0) "P" else "E"}] ${event.message}"
        streamedLog.add(line)

        val mappedPlayerSlot = if (event.side == 0 && event.slot >= 0) {
          playerSlotIndices.getOrNull(event.slot) ?: event.slot.takeIf { it in 0..8 }
        } else {
          null
        }
        val mappedEnemySlot = if (event.side == 1 && event.slot >= 0) {
          if (state.isYagooBossBattle) event.slot.takeIf { it in 0..8 }
          else enemySlotIndices.getOrNull(event.slot) ?: event.slot.takeIf { it in 0..8 }
        } else {
          null
        }

        _liveBattle.update { battle ->
          val isOvertime = event.time > 60.0
          val timerSeconds = if (isOvertime) {
            60 - (event.time - 60.0).toInt()
          } else {
            (60.0 - event.time).coerceAtLeast(0.0).toInt()
          }
          battle.copy(
            timerSeconds = timerSeconds,
            isOvertime = isOvertime,
            playerHp = event.playerHp,
            playerMaxHp = event.playerMaxHp.coerceAtLeast(1.0),
            playerBlock = event.playerBlock,
            playerAilments = event.playerAilments,
            enemyHp = event.enemyHp,
            enemyMaxHp = event.enemyMaxHp.coerceAtLeast(1.0),
            enemyBlock = event.enemyBlock,
            enemyAilments = event.enemyAilments,
            activePlayerSlot = mappedPlayerSlot,
            activeEnemySlot = mappedEnemySlot,
            playerPulseId = if (mappedPlayerSlot != null) battle.playerPulseId + 1 else battle.playerPulseId,
            enemyPulseId = if (mappedEnemySlot != null) battle.enemyPulseId + 1 else battle.enemyPulseId,
            lastActionLabel = event.message,
            battleLog = streamedLog.takeLast(80),
          )
        }
      }

      delay(220L)

      val endP = result.initialPlayerSnapshot
      val endE = result.initialEnemySnapshot
      _liveBattle.update { battle ->
        battle.copy(
          isActive = false,
          playerHp = endP?.hp ?: battle.playerHp,
          playerMaxHp = (endP?.maxHp ?: battle.playerMaxHp).coerceAtLeast(1.0),
          playerBlock = endP?.block ?: battle.playerBlock,
          playerAilments = endP?.ailments ?: battle.playerAilments,
          enemyHp = endE?.hp ?: battle.enemyHp,
          enemyMaxHp = (endE?.maxHp ?: battle.enemyMaxHp).coerceAtLeast(1.0),
          enemyBlock = endE?.block ?: battle.enemyBlock,
          enemyAilments = endE?.ailments ?: battle.enemyAilments,
          activePlayerSlot = null,
          activeEnemySlot = null,
          goldGained = goldGainFinal,
          battleLog = result.battleLog,
          outcome = finalOutcome,
        )
      }

      _uiState.update { latest ->
        val latestShop = latest.shopState
        val latestMods = TraitModifierCalculator.calculate(latestShop.activeTraits)
        val goldGain = if (finalOutcome == BattleOutcome.VICTORY) {
          (result.playerGoldGained * latestMods.goldMult).toInt()
        } else {
          0
        }
        val xpGain = (result.xpGained * latestMods.xpMult).toInt()

        val nextXp = latestShop.xp + xpGain
        var newLevel = latestShop.level
        var remXp = nextXp
        var newMaxHp = latestShop.maxTowerHp
        var leveledUp = false
        while (remXp >= newLevel * 4 + 56) {
          remXp -= (newLevel * 4 + 56)
          newLevel++
          leveledUp = true
          newMaxHp += 350
        }
        newMaxHp = result.newMaxTowerHp.coerceAtLeast(newMaxHp)

        val nextWins = if (!latest.isYagooBossBattle && result.winner == "PLAYER") {
          if (latestShop.isEndlessMode) latestShop.wins + 1 else (latestShop.wins + 1).coerceAtMost(latestShop.maxWins)
        } else {
          latestShop.wins
        }

        val nextHearts = if (!latest.isYagooBossBattle && result.winner == "ENEMY") {
          (latestShop.hearts - 1).coerceAtLeast(0)
        } else {
          latestShop.hearts
        }

        val bossDamage = if (latest.isYagooBossBattle) {
          ((endE?.maxHp ?: startEnemyMaxHp) - (endE?.hp ?: 0.0)).toInt().coerceAtLeast(0)
        } else {
          latest.playerDamageDealtToBoss
        }

        latest.copy(
          showBattleScreen = true,
          battleOutcome = finalOutcome,
          playerDamageDealtToBoss = bossDamage,
          shopState = latestShop.copy(
            gold = latestShop.gold + goldGain,
            xp = remXp,
            level = newLevel,
            maxXp = if (leveledUp) newLevel * 4 + 56 else latestShop.maxXp,
            towerHp = newMaxHp,
            maxTowerHp = newMaxHp,
            wins = nextWins,
            hearts = nextHearts,
            statusBanner = "${result.winner} in ${result.durationSeconds.toInt()}s.",
          ),
        )
      }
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
    toggleTraitCandidate(tileIndex)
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
}
