package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BikeProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.StageProgressEntity
import com.example.data.repository.MotoriRepository
import com.example.data.repository.StageOutcomeSummary
import com.example.domain.model.GameCatalog
import com.example.domain.model.UpgradeStat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MotoriUiState(
  val isLoading: Boolean = true,
  val profile: PlayerProfileEntity = PlayerProfileEntity(),
  val bikes: List<BikeProgressEntity> = emptyList(),
  val stages: List<StageProgressEntity> = emptyList(),
  val totalStars: Int = 0,
  val maxStars: Int = GameCatalog.stages.size * 3,
  val latestAvailableStage: Int = 1,
  val toastMessage: String? = null
)

class MotoriViewModel(
  private val repository: MotoriRepository
) : ViewModel() {

  private val toastFlow = MutableStateFlow<String?>(null)

  val uiState: StateFlow<MotoriUiState> = combine(
    repository.profileFlow,
    repository.bikesFlow,
    repository.stagesFlow,
    toastFlow
  ) { profile, bikes, stages, toast ->
    val totalStars = stages.sumOf { it.stars }
    val latestUnlocked = stages.lastOrNull { it.unlocked }?.stageNumber ?: 1
    MotoriUiState(
      isLoading = bikes.isEmpty() || stages.isEmpty(),
      profile = profile,
      bikes = bikes,
      stages = stages,
      totalStars = totalStars,
      latestAvailableStage = latestUnlocked,
      toastMessage = toast
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = MotoriUiState()
  )

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  fun selectBike(bikeId: String) {
    viewModelScope.launch {
      repository.selectBike(bikeId)
    }
  }

  fun purchaseBike(bikeId: String) {
    viewModelScope.launch {
      val ok = repository.purchaseBike(bikeId)
      toastFlow.value = if (ok) {
        "موتور جدید خریداری و انتخاب شد!"
      } else {
        "سکه کافی برای خرید این موتور ندارید."
      }
    }
  }

  fun upgradeBikeStat(bikeId: String, stat: UpgradeStat) {
    viewModelScope.launch {
      val ok = repository.upgradeBikeStat(bikeId, stat)
      toastFlow.value = if (ok) {
        "${stat.titleFa} ارتقا یافت!"
      } else {
        "سکه کافی ندارید یا به حداکثر سطح رسیده است."
      }
    }
  }

  fun clearToast() {
    toastFlow.value = null
  }

  fun toggleSound() {
    viewModelScope.launch { repository.toggleSound() }
  }

  fun toggleHaptics() {
    viewModelScope.launch { repository.toggleHaptics() }
  }

  suspend fun recordOutcome(
    stageNumber: Int,
    won: Boolean,
    score: Int,
    coinsCollected: Int,
    nearMisses: Int
  ): StageOutcomeSummary = repository.recordStageOutcome(
    stageNumber = stageNumber,
    won = won,
    score = score,
    coinsCollected = coinsCollected,
    nearMisses = nearMisses
  )

  companion object {
    fun factory(repository: MotoriRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return MotoriViewModel(repository) as T
        }
      }
  }
}
