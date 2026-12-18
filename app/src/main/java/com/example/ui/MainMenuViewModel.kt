package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CollectionTab
import com.example.data.HoloPackCatalog
import com.example.data.ItemRarityTier
import com.example.data.MatchMode
import com.example.data.OshiCrestPreset
import com.example.data.ServerRegion
import com.example.data.db.GameItemEntity
import com.example.data.db.HoloTowerDatabase
import com.example.data.db.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class PlaceholderModalData(
  val title: String,
  val category: String,
  val description: String,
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
  val showCollectionScreen: Boolean = false,
  val collectionTab: CollectionTab = CollectionTab.ITEMS,
  val selectedStarFilter: ItemRarityTier? = null,
  val items: List<GameItemEntity> = emptyList(),
  val selectedItemDetail: GameItemEntity? = null,
  val selectedPackIds: Set<String> = setOf("gen0", "myth", "holox", "advent", "flow_glow"),
  val randomPackCount: Int = 3,
  val selectedPerkPlaceholders: List<Int> = listOf(0, 1, 2, 3),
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
        showCollectionScreen = false,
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
        activePlaceholder = null,
      )
    }
  }

  fun openCollection() {
    _uiState.update {
      it.copy(
        showCollectionScreen = true,
        activeModeLobby = null,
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
      )
    }
  }

  fun cycleServerRegion() {
    val regions = ServerRegion.entries
    val nextIdx = (regions.indexOf(_uiState.value.serverRegion) + 1) % regions.size
    _uiState.update { it.copy(serverRegion = regions[nextIdx]) }
  }
}
