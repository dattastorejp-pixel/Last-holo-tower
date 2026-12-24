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
import com.example.data.db.ItemStarMerger
import com.example.data.combat.BattleRunner
import com.example.data.combat.BattleRunner.BattleOutcomeDelta
import com.example.data.combat.CombatEngine
import com.example.data.combat.CombatAbilityData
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
    val overtimeSeconds: Int = 0,
    val overtimeRatePercent: Int = 1,
    val speedMultiplier: Int = 1,
    val playerHp: Double = 800.0,
    val playerMaxHp: Double = 800.0,
    val playerBlock: Double = 0.0,
    val playerAilments: Map<String, Int> = emptyMap(),
    val playerItemTemporaryBonusStats: Map<Int, Map<String, Double>> = emptyMap(),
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
  val hearts: Int = 5,
  val maxHearts: Int = 5,
  val gold: Int = 69,
  val income: Int = 45,
  val level: Int = 1,
  val xp: Int = 0,
  val maxXp: Int = 60,
  val towerHp: Int = 800,
  val maxTowerHp: Int = 800,
  val luckPercent: Int = 1,
  val rerollCost: Int = 3,
  val rerollsThisShop: Int = 0,
  val selectedUnitTags: Set<UnitTag> = setOf(),
  val activeTraits: List<ActiveTrait> = emptyList(),
  val xpCost: Int = 60,
  val isFrozen: Boolean = false,
  val isEndlessMode: Boolean = false,
  val towerSlots: List<OwnedItem?> = List(9) { null },
  val benchSlots: List<OwnedItem?> = List(6) { null },
  val shopOffers: List<GameItemEntity?> = emptyList(),
  val selectedTowerIndex: Int? = null,
  val selectedBenchIndex: Int? = null,
  val luckyCalloutItem: String = "Sora mascot",
  val statusBanner: String? = null,
  val activePerk: com.example.data.TowerPerk? = null,
  val showPerkModal: Boolean = false,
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
  val selectedMatchMode: MatchMode = MatchMode.RANKED,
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
  val selectedPerkPlaceholders: List<Int> = emptyList(),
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

  private fun calculateDailyIncome(level: Int, modifiers: TraitModifiers): Int {
    return (40 + 5 * level + modifiers.incomeFlat).coerceAtLeast(0)
  }

  private fun xpRequiredForLevel(level: Int): Int {
    return 56 + 4 * level
  }

  fun openModeLobby(mode: MatchMode) {
    battlePlaybackJob?.cancel()
    _uiState.update {
      it.copy(
        activeModeLobby = null,
        selectedMatchMode = mode,
        showUnitTagSelection = true,
        showTraitSelection = false,
        showShopScreen = false,
        showBattleScreen = false,
        showCollectionScreen = false,
        showHistoryScreen = false,
        isYagooBossBattle = false,
        previousRunEndReason = null,
        playerDamageDealtToBoss = 0,
        battleOutcome = BattleOutcome.NONE,
        showBattleOutcomeSelector = false,
        runEndReason = null,
        selectedPerkPlaceholders = emptyList(),
        shopState = ShopUiState(mode = mode),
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

    // Convert to ActiveTrait entries for this new run (replace, do not merge prior run traits)
    val newTraits = mutableListOf<ActiveTrait>()
    for (idx in wonTraitIndices) {
      val def = TraitCatalog.ALL_TRAITS.getOrNull(idx)
      if (def != null) {
        val existing = newTraits.find { it.definition.id == def.id }
        if (existing != null) {
          newTraits.remove(existing)
          newTraits.add(ActiveTrait(def, existing.stackCount + 1))
        } else {
          newTraits.add(ActiveTrait(def, 1))
        }
      }
    }

    _uiState.update {
      it.copy(
        showTraitSelection = false,
        shopState = it.shopState.copy(activeTraits = newTraits),
      )
    }
    openShopFromLobby()
  }

  fun applyTraitsToShop() {
    val state = _uiState.value
    val shop = state.shopState
    val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
    val baseReroll = if (shop.rerollsThisShop < 15) 3 else 3 + (2 * (shop.rerollsThisShop - 14))
    val remainingXp = (shop.maxXp - shop.xp).coerceAtLeast(1)
    _uiState.update {
      it.copy(
        shopState = shop.copy(
          income = calculateDailyIncome(shop.level, modifiers),
          rerollCost = (baseReroll * (1.0 - modifiers.rerollDiscount)).toInt().coerceAtLeast(1),
          xpCost = remainingXp,
          luckPercent = 1 + (modifiers.legendaryRateFlat * 100).toInt(),
        ),
      )
    }
  }

  fun openShopFromLobby() {
    val state = _uiState.value
    val mode = state.activeModeLobby ?: state.selectedMatchMode
    val activeTraits = state.shopState.activeTraits
    val modifiers = TraitModifierCalculator.calculate(activeTraits)
    val pool = filteredItemPool(state.items, state.selectedPackIds)
    val offerCount = (10 + modifiers.shopSlotsExtra).coerceIn(10, 16)
    val offers = rollOffers(pool, count = offerCount, modifiers = modifiers, allItems = state.items)
    val emptyTower = List<OwnedItem?>(9) { null }
    val emptyBench = List<OwnedItem?>(6) { null }
    val startingHearts = (5 + modifiers.startingHeartsFlat).coerceAtLeast(1)
    val startingLevel = 1
    val startingMaxXp = xpRequiredForLevel(startingLevel)
    val startingRerollCost = (3 * (1.0 - modifiers.rerollDiscount)).toInt().coerceAtLeast(1)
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
          wins = 0,
          maxWins = 10,
          hearts = startingHearts,
          maxHearts = startingHearts,
          gold = 69 + modifiers.startingGoldFlat,
          income = calculateDailyIncome(startingLevel, modifiers),
          level = startingLevel,
          xp = 0,
          maxXp = startingMaxXp,
          towerHp = 800,
          maxTowerHp = 800,
          enemyMaxTowerHp = 800,
          luckPercent = 1 + (modifiers.legendaryRateFlat * 100).toInt(),
          rerollCost = startingRerollCost,
          xpCost = startingMaxXp,
          rerollsThisShop = 0,
          isFrozen = false,
          isEndlessMode = false,
          consumableInventory = emptyList(),
          selectedUnitTags = state.shopState.selectedUnitTags,
          activeTraits = activeTraits,
          towerSlots = emptyTower,
          benchSlots = emptyBench,
          shopOffers = offers,
          luckyCalloutItem = offers.filterNotNull().maxByOrNull { o -> o.cost }?.name ?: "Hololive Relic",
          statusBanner = "Tap an item for details, or its price to buy.",
        ),
      )
    }
  }

  fun enterShopFromLobby() {
    openShopFromLobby()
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
    val current = _uiState.value
    if (!current.isYagooBossBattle || _liveBattle.value.isActive || current.battleOutcome == BattleOutcome.NONE) return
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

      val mergedInventory = ItemStarMerger.addAndMerge(
        towerSlots = shop.towerSlots,
        benchSlots = shop.benchSlots,
        incoming = ownedItem,
        catalogue = state.items,
      ) ?: return@update state.copy(
        shopState = shop.copy(statusBanner = "3x3 Tower & Bench are full! Sell an item first."),
      )
      val nextOffers = shop.shopOffers.toMutableList().apply { this[offerIndex] = null }
      val mergeMessage = if (mergedInventory.merges > 0) {
        " Auto-merged ${mergedInventory.merges} pair${if (mergedInventory.merges == 1) "" else "s"}."
      } else {
        ""
      }

      state.copy(
        shopState = shop.copy(
          gold = shop.gold - price,
          towerSlots = mergedInventory.towerSlots,
          benchSlots = mergedInventory.benchSlots,
          shopOffers = nextOffers,
          selectedTowerIndex = null,
          selectedBenchIndex = null,
          statusBanner = "Purchased ${item.name}.$mergeMessage",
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
      val consumableText = cEntity.ability
      val bonuses = linkedMapOf<String, Double>()
      val statPattern = Regex("""\+(\d+)\s+(damage|poison|burn|bleed|shock|shield|block|heal|lifesteal|crit|multicast|charge)(?:\s+and\s+(damage|poison|burn|bleed|shock|shield|block|heal|lifesteal|crit|multicast|charge))?""", RegexOption.IGNORE_CASE)
      statPattern.findAll(consumableText).forEach { match ->
        val amount = match.groupValues[1].toDoubleOrNull() ?: 0.0
        listOf(match.groupValues[2], match.groupValues[3]).filter { it.isNotBlank() }.forEach { rawStat ->
          val key = if (rawStat.equals("block", true)) "shield" else rawStat.lowercase()
          bonuses[key] = (bonuses[key] ?: 0.0) + amount
        }
      }
      val entityStats = mapOf(
        "damage" to cEntity.damage,
        "poison" to cEntity.poison,
        "burn" to cEntity.burn,
        "bleed" to cEntity.bleed,
        "shock" to cEntity.shock,
        "shield" to cEntity.shield,
        "heal" to cEntity.heal,
        "lifesteal" to cEntity.lifesteal,
        "crit" to cEntity.crit,
        "multicast" to cEntity.multicast,
      )
      entityStats.forEach { (key, value) ->
        if (value != null && value > 0 && key !in bonuses) bonuses[key] = value.toDouble()
      }
      val addedTypeMatch = Regex("""(?i)(?:add|give)\s+item\s+type\s*:?\s*([a-z]+)|(?:add|give)\s+(?:an?\s+)?([a-z]+)\s+(?:item\s+)?type""").find(consumableText)
      val addedType = addedTypeMatch?.groupValues?.drop(1)?.firstOrNull { it.isNotBlank() }

      if (bonuses.isEmpty() && addedType == null) {
        return@update state.copy(shopState = shop.copy(statusBanner = "${cEntity.name} has no supported consumable effect."))
      }

      val nextPermanentBonuses = target.permanentBonusStats.toMutableMap().apply {
        bonuses.forEach { (key, amount) -> this[key] = (this[key] ?: 0.0) + amount }
      }
      val nextAddedTypes = (target.addedItemTypes + listOfNotNull(addedType)).distinct()
      targetSlots[resolvedIdx] = target.copy(
        permanentBonusStats = nextPermanentBonuses,
        addedItemTypes = nextAddedTypes,
      )
      val nextConsumables = shop.consumableInventory.toMutableList().apply { removeAt(consumableIdx) }
      state.copy(
        shopState = shop.copy(
          towerSlots = if (applyToTower) targetSlots else shop.towerSlots,
          benchSlots = if (applyToTower) shop.benchSlots else targetSlots,
          consumableInventory = nextConsumables,
          statusBanner = "Used ${cEntity.name}: ${bonuses.entries.joinToString { (key, amount) -> "+${amount.toInt()} $key" }} TEMP on ${target.entity.name} (next battle)." + (addedType?.let { " Added type: $it." } ?: ""),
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
          val refund = ceil(owned.purchasePrice * 0.60 * modifiers.sellMult).toInt().coerceAtLeast(0)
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
          val refund = ceil(owned.purchasePrice * 0.60 * modifiers.sellMult).toInt().coerceAtLeast(0)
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
      if (shop.isFrozen) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "Shop is frozen! Unfreeze before rerolling."),
        )
      }
      val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
      val baseCost = if (shop.rerollsThisShop < 15) 3 else 3 + (2 * (shop.rerollsThisShop - 14))
      val cost = (baseCost * (1.0 - modifiers.rerollDiscount)).toInt().coerceAtLeast(1)
      if (shop.gold < cost) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "Need $cost Gold to reroll."),
        )
      }
      val pool = filteredItemPool(state.items, state.selectedPackIds)
      val offerCount = (10 + modifiers.shopSlotsExtra).coerceIn(10, 16)
      val offers = rollOffers(pool, count = offerCount, modifiers = modifiers, allItems = state.items)
      val nextRerolls = shop.rerollsThisShop + 1
      val nextBaseCost = if (nextRerolls < 15) 3 else 3 + (2 * (nextRerolls - 14))
      val nextCost = (nextBaseCost * (1.0 - modifiers.rerollDiscount)).toInt().coerceAtLeast(1)
      state.copy(
        shopState = shop.copy(
          gold = shop.gold - cost,
          rerollCost = nextCost,
          rerollsThisShop = nextRerolls,
          shopOffers = offers,
          luckyCalloutItem = offers.filterNotNull().maxByOrNull { it.cost }?.name ?: "Hololive Relic",
          statusBanner = "Shop refreshed! Next reroll: ${nextCost}G.",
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
      val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
      val levelUpCost = (shop.maxXp - shop.xp).coerceAtLeast(1)
      if (shop.gold < levelUpCost) {
        return@update state.copy(
          shopState = shop.copy(statusBanner = "Need $levelUpCost Gold to level up."),
        )
      }
      val newLevel = shop.level + 1
      val nextMaxXp = xpRequiredForLevel(newLevel)
      val nextIncome = calculateDailyIncome(newLevel, modifiers)

      state.copy(
        shopState = shop.copy(
          gold = shop.gold - levelUpCost,
          level = newLevel,
          xp = 0,
          maxXp = nextMaxXp,
          xpCost = nextMaxXp,
          income = nextIncome,
          statusBanner = "Tower reached Level $newLevel! Daily income: ${nextIncome}G.",
        ),
      )
    }
  }

  fun leaveShopNextDay() {
    _uiState.update { state ->
      val shop = state.shopState
      val modifiers = TraitModifierCalculator.calculate(shop.activeTraits)
      val pool = filteredItemPool(state.items, state.selectedPackIds)
      val offerCount = (10 + modifiers.shopSlotsExtra).coerceIn(10, 16)
      val nextOffers = if (shop.isFrozen) {
        val existing = shop.shopOffers
        if (existing.size >= offerCount) existing else existing + List(offerCount - existing.size) { null }
      } else {
        rollOffers(pool, count = offerCount, modifiers = modifiers, allItems = state.items)
      }
      val nextDay = shop.day + 1
      val resetRerollCost = (3 * (1.0 - modifiers.rerollDiscount)).toInt().coerceAtLeast(1)
      val awardedIncome = calculateDailyIncome(shop.level, modifiers)
      val nextXpCost = (shop.maxXp - shop.xp).coerceAtLeast(1)

      fun applyDayStart(slots: List<OwnedItem?>): List<OwnedItem?> {
        return slots.mapIndexed { index, owned ->
          if (owned == null) return@mapIndexed null
          val ability = CombatAbilityData.fromEntity(owned.entity)
            ?: CombatAbilityData.fromLegacyDescription(owned.entity.ability, owned.entity.abilityTrigger)
          if (owned.entity.abilityTrigger != "on_day_start") return@mapIndexed owned

          val description = owned.entity.ability.lowercase()
          val requiredType = listOf("mascot", "magic", "weapon", "gear", "food")
            .firstOrNull { description.contains(it) }
          val position = when {
            description.contains("immediately to the left") || description.contains("left") -> "left"
            description.contains("immediately to the right") || description.contains("right") -> "right"
            description.contains("above") || description.contains("top") -> "above"
            description.contains("below") || description.contains("bottom") -> "below"
            else -> null
          }
          val targetIndex = when (position) {
            "left" -> if (index % 3 > 0) index - 1 else -1
            "right" -> if (index % 3 < 2) index + 1 else -1
            "above" -> if (index >= 3) index - 3 else -1
            "below" -> if (index < slots.size - 3) index + 3 else -1
            else -> -1
          }
          val target = slots.getOrNull(targetIndex)
          val matches = requiredType == null || (
            target != null && (
              target.entity.itemType.equals(requiredType, true) ||
                requiredType in target.addedItemTypes.map { it.lowercase() }
            )
          )
          if (!matches) return@mapIndexed owned

          val stat = when (ability.effectType) {
            "permanent_heal" -> "heal"
            "stat_buff" -> ability.extra["stat"]?.toString() ?: "damage"
            else -> ability.extra["stat_name"]?.toString() ?: if (description.contains("heal")) "heal" else return@mapIndexed owned
          }
          val amount = ability.extra["amount"]?.toString()?.toDoubleOrNull()
            ?: Regex("""(?:\\+|gain\\s+)(\\d+)""").find(description)?.groupValues?.get(1)?.toDoubleOrNull()
            ?: return@mapIndexed owned
          val bonuses = owned.permanentBonusStats.toMutableMap()
          bonuses[stat] = (bonuses[stat] ?: 0.0) + amount
          owned.copy(permanentBonusStats = bonuses)
        }
      }

      val dayStartTower = applyDayStart(shop.towerSlots)
      val dayStartBench = applyDayStart(shop.benchSlots)
      state.copy(
        shopState = shop.copy(
          day = nextDay,
          rerollsThisShop = 0,
          rerollCost = resetRerollCost,
          xpCost = nextXpCost,
          income = awardedIncome,
          luckPercent = 1 + (modifiers.legendaryRateFlat * 100).toInt(),
          consumableInventory = emptyList(),
          gold = shop.gold + awardedIncome,
          towerHp = shop.maxTowerHp,
          towerSlots = dayStartTower,
          benchSlots = dayStartBench,
          isFrozen = false,
          shopOffers = nextOffers,
          luckyCalloutItem = nextOffers.filterNotNull().maxByOrNull { it.cost }?.name ?: "Hololive Relic",
          statusBanner = "Day $nextDay arrived! +${awardedIncome} Income Gold.",
        ),
      )
    }
  }

  private fun filteredItemPool(all: List<GameItemEntity>, selectedPackIds: Set<String>): List<GameItemEntity> {
    if (all.isEmpty()) return emptyList()
    val selectedTags = _uiState.value.shopState.selectedUnitTags
    if (selectedTags.isNotEmpty()) {
      val filtered = all.filter { item ->
        UnitTagCatalog.unitTagsForPack(item.packId, item.secondaryPackId, item.tags).any { it in selectedTags }
      }
      return filtered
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
    return filtered
  }

  private fun rollOffers(
    pool: List<GameItemEntity>,
    count: Int,
    modifiers: TraitModifiers = TraitModifiers(),
    allItems: List<GameItemEntity> = pool,
  ): List<GameItemEntity?> {
    if (pool.isEmpty()) return List(count) { null }
    val consumablePool = pool.filter { it.itemType.equals("Consumable", ignoreCase = true) }
    val legendaryPool = pool.filter {
      it.rarityTierName in setOf(ItemRarityTier.LEGENDARY.name, ItemRarityTier.THREE_CRIMSON.name)
    }.ifEmpty {
      pool.filter { it.rarityTierName in setOf(ItemRarityTier.EPIC.name, ItemRarityTier.TWO_PURPLE.name) }
    }
    val legendaryChance = (0.01 + modifiers.legendaryRateFlat).coerceIn(0.01, 0.50)

    return List(count) {
      when {
        consumablePool.isNotEmpty() && modifiers.consumableDropRate > 0.0 && Random.nextDouble() < modifiers.consumableDropRate -> {
          consumablePool.random()
        }
        legendaryPool.isNotEmpty() && Random.nextDouble() < legendaryChance -> {
          legendaryPool.random()
        }
        else -> pool.random()
      }
    }
  }

  private fun currentItemPrice(baseCost: Int, day: Int): Int {
    val modifiers = TraitModifierCalculator.calculate(_uiState.value.shopState.activeTraits)
    val dayDiscount = modifiers.dayDiscount
    val adjustedRate = (1.03 - dayDiscount).coerceAtLeast(1.00)
    return ceil(baseCost * Math.pow(adjustedRate, (day - 1).coerceAtLeast(0).toDouble())).toInt()
  }

  fun getCurrentItemPrice(item: GameItemEntity, day: Int): Int {
    return currentItemPrice(item.cost, day)
  }

  fun cycleBattleSpeed() {
    _liveBattle.update { current ->
      val nextSpeed = when (current.speedMultiplier) {
        1 -> 2
        2 -> 4
        else -> 1
      }
      current.copy(speedMultiplier = nextSpeed)
    }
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

    if (shop.towerSlots.none { it != null }) {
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

    // Preserve exact 3x3 slot positions (0..8) and avoid pre-applying TraitModifiers here
    val combatItems = List(9) { idx ->
      shop.towerSlots.getOrNull(idx)?.let { BattleRunner.toCombatItem(it) }
    }

    val enemyItems: List<com.example.data.combat.CombatItem?> = when {
      state.isYagooBossBattle -> EnemyTowerGenerator.generateYagooBoss(
        day = shop.day,
        level = shop.level,
      )
      shop.enemyTowerSlots.any { it != null } -> List(9) { idx ->
        shop.enemyTowerSlots.getOrNull(idx)?.let { EnemyTowerGenerator.toCombatItem(it, shop.day, shop.level) }
      }
      else -> EnemyTowerGenerator.generate(
        day = shop.day,
        level = shop.level,
        pool = state.items,
        enemyMaxHp = shop.enemyMaxTowerHp.toDouble(),
      )
    }

    val startPlayerMaxHp = (shop.maxTowerHp * modifiers.maxHpMult).toInt().coerceAtLeast(1).toDouble()
    val startEnemyMaxHp = shop.enemyMaxTowerHp.coerceAtLeast(1).toDouble()

    val engine = CombatEngine()
    engine.beginBattle(
      playerItems = combatItems,
      enemyItems = enemyItems,
      playerMaxHp = shop.maxTowerHp.toDouble(),
      enemyMaxHp = startEnemyMaxHp,
      mods = modifiers,
      isBoss = state.isYagooBossBattle,
    )

    val preservedSpeed = _liveBattle.value.speedMultiplier
    _liveBattle.value = LiveBattleState(
      isActive = true,
      timerSeconds = 60,
      isOvertime = false,
      overtimeSeconds = 0,
      overtimeRatePercent = 1,
      speedMultiplier = preservedSpeed,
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
      val tickRealMs = 50L
      val baseSimDelta = 0.05
      val streamedLog = mutableListOf<String>()
      var seenEventCount = engine.getEvents().size

      while (!engine.isFinished) {
        delay(tickRealMs)
        val speed = _liveBattle.value.speedMultiplier.coerceIn(1, 4)
        engine.step(baseSimDelta * speed)

        val allEvents = engine.getEvents()
        val newEvents = if (allEvents.size > seenEventCount) {
          allEvents.subList(seenEventCount, allEvents.size).also {
            seenEventCount = allEvents.size
          }
        } else {
          emptyList()
        }

        for (event in newEvents) {
          val line = "T${event.time.toInt().toString().padStart(2, '0')}s [${if (event.side == 0) "P" else "E"}] ${event.message}"
          streamedLog.add(line)
        }

        val lastPlayerEvent = newEvents.lastOrNull { it.side == 0 && it.slot in 0..8 }
        val lastEnemyEvent = newEvents.lastOrNull { it.side == 1 && it.slot in 0..8 }
        val latestActionEvent = newEvents.lastOrNull { it.type != "start" } ?: newEvents.lastOrNull()

        val pSnap = engine.getTowerSnapshot(0)
        val eSnap = engine.getTowerSnapshot(1)
        val elapsedSec = engine.currentElapsed
        val isOt = engine.isInOvertime
        val elapsedWhole = kotlin.math.floor(elapsedSec + 1e-6).toInt()
        val countdownSec = (60 - elapsedWhole).coerceIn(1, 60)
        val otSec = if (isOt) kotlin.math.max(0, kotlin.math.floor(elapsedSec - 60.0 + 1e-6).toInt()) else 0
        val otRate = engine.currentOvertimeRatePercent.toInt()

        _liveBattle.update { battle ->
          battle.copy(
            timerSeconds = countdownSec,
            isOvertime = isOt,
            overtimeSeconds = otSec,
            overtimeRatePercent = otRate,
            playerHp = pSnap.hp,
            playerMaxHp = pSnap.maxHp.coerceAtLeast(1.0),
            playerBlock = pSnap.block,
            playerAilments = pSnap.ailments,
            playerItemTemporaryBonusStats = engine.getTemporaryBonusStats(0),
            enemyHp = eSnap.hp,
            enemyMaxHp = eSnap.maxHp.coerceAtLeast(1.0),
            enemyBlock = eSnap.block,
            enemyAilments = eSnap.ailments,
            activePlayerSlot = lastPlayerEvent?.slot,
            activeEnemySlot = lastEnemyEvent?.slot,
            playerPulseId = if (lastPlayerEvent != null) battle.playerPulseId + 1 else battle.playerPulseId,
            enemyPulseId = if (lastEnemyEvent != null) battle.enemyPulseId + 1 else battle.enemyPulseId,
            lastActionLabel = latestActionEvent?.message ?: battle.lastActionLabel,
            battleLog = streamedLog.takeLast(80),
          )
        }
      }

      delay(180L)

      val result = engine.finalizeBattle()
      val finalOutcome = if (result.winner == "PLAYER") BattleOutcome.VICTORY else BattleOutcome.DEFEAT
      val goldGainFinal = if (finalOutcome == BattleOutcome.VICTORY) {
        (result.playerGoldGained * modifiers.goldMult).toInt()
      } else {
        0
      }

      val endP = result.finalPlayerSnapshot
      val endE = result.finalEnemySnapshot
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
        while (remXp >= xpRequiredForLevel(newLevel)) {
          remXp -= xpRequiredForLevel(newLevel)
          newLevel++
        }
        val newMaxXp = xpRequiredForLevel(newLevel)
        val newMaxHp = (latestShop.maxTowerHp + result.playerMaxHpDelta).coerceAtLeast(1)
        val newIncome = calculateDailyIncome(newLevel, latestMods)
        val newXpCost = (newMaxXp - remXp).coerceAtLeast(1)

        val updatedTowerSlots = latestShop.towerSlots.mapIndexed { idx, owned ->
          if (owned == null) {
            null
          } else {
            // Consumable and in-battle temporary buffs expire when this battle ends.
            val withoutTemporary = owned.copy(temporaryBonusStats = emptyMap())
            val slotBonuses = result.permanentBonusesBySlot[idx]
            val slotAddedTypes = result.addedTypesBySlot[idx]
            if (slotBonuses.isNullOrEmpty() && slotAddedTypes.isNullOrEmpty()) {
              withoutTemporary
            } else {
              val mergedBonuses = withoutTemporary.permanentBonusStats.toMutableMap()
              slotBonuses?.forEach { (stat, value) -> mergedBonuses[stat] = value }
              val mergedTypes = (withoutTemporary.addedItemTypes + (slotAddedTypes ?: emptyList())).distinct()
              withoutTemporary.copy(
                permanentBonusStats = mergedBonuses,
                addedItemTypes = mergedTypes,
              )
            }
          }
        }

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
            maxXp = newMaxXp,
            xpCost = newXpCost,
            income = newIncome,
            towerHp = newMaxHp,
            maxTowerHp = newMaxHp,
            towerSlots = updatedTowerSlots,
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

  fun randomizeUnitTags() {
    val allTags = UnitTag.entries.toList()
    val count = kotlin.random.Random.nextInt(UnitTagCatalog.minTags, UnitTagCatalog.maxTags + 1)
      .coerceAtMost(allTags.size)
    val picked = allTags.shuffled().take(count).toSet()
    _uiState.update { state ->
      state.copy(
        shopState = state.shopState.copy(selectedUnitTags = picked),
      )
    }
  }

  fun randomizeTraitCandidates() {
    val picked = (0 until 20).shuffled().take(15)
    _uiState.update { state ->
      state.copy(
        selectedPerkPlaceholders = picked,
      )
    }
  }

  fun openPerkModal() {
    _uiState.update { state ->
      state.copy(
        shopState = state.shopState.copy(showPerkModal = true),
        activePlaceholder = null,
        selectedItemDetail = null,
        showQuitConfirm = false,
      )
    }
  }

  fun closePerkModal() {
    _uiState.update { state ->
      state.copy(
        shopState = state.shopState.copy(showPerkModal = false),
      )
    }
  }

  fun claimRandomPerk(perk: com.example.data.TowerPerk) {
    _uiState.update { state ->
      val shop = state.shopState
      if (shop.activePerk != null) return@update state
      state.copy(
        shopState = shop.copy(
          activePerk = perk,
          towerHp = shop.towerHp + perk.bonusHp,
          maxTowerHp = shop.maxTowerHp + perk.bonusHp,
          gold = shop.gold + perk.bonusGold,
          luckPercent = shop.luckPercent + perk.bonusLuckPercent,
          statusBanner = "Perk Activated: ${perk.name}!",
        ),
      )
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
}
