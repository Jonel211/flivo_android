package com.flivo.core.data

import com.flivo.core.network.DebtsService
import com.flivo.core.network.FiadoApi
import com.flivo.core.network.StoreSummary
import com.flivo.core.network.SummaryService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DebtsUiState(
    val fiadosApi: List<FiadoApi> = emptyList(),
    val storeSummaries: List<StoreSummary> = emptyList(),
    val clientScore: Int? = null,
    val clientCategory: String = "Sin historial",
    val totalOwed: Double = 0.0,
    val hasLoadedOnce: Boolean = false,
    val errorMessage: String? = null,
    val refreshBannerMessage: String? = null
)

class DebtsStore(
    private val debtsService: DebtsService,
    private val summaryService: SummaryService
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(DebtsUiState())
    val state: StateFlow<DebtsUiState> = _state.asStateFlow()

    private var isRefreshing = false
    private var lastAttemptMs: Long = 0L
    private var consecutiveFailures = 0
    private var bannerDismissJob: Job? = null

    suspend fun refresh(profileStore: ProfileStore, manually: Boolean = false) {
        if (isRefreshing) return
        val now = System.currentTimeMillis()
        if (!manually && lastAttemptMs > 0 && now - lastAttemptMs < RefreshPolicy.MINIMUM_INTERVAL_MS) return

        isRefreshing = true
        lastAttemptMs = now

        try {
            val (debts, summary) = coroutineScope {
                val debtsDeferred = async { debtsService.fetchMyDebts() }
                val summaryDeferred = async { summaryService.fetchMySummary() }
                debtsDeferred.await() to summaryDeferred.await()
            }
            profileStore.updateScoring(score = summary.score, category = summary.category)
            consecutiveFailures = 0
            bannerDismissJob?.cancel()
            _state.update {
                it.copy(
                    fiadosApi = debts,
                    storeSummaries = summary.stores,
                    totalOwed = summary.totalOwed,
                    clientScore = summary.score,
                    clientCategory = summary.category,
                    hasLoadedOnce = true,
                    errorMessage = null,
                    refreshBannerMessage = null
                )
            }
        } catch (e: Exception) {
            if (RefreshFailure.isCancellation(e)) {
                lastAttemptMs = 0L
                throw e
            }
            val unavailable = RefreshFailure.isAvailabilityFailure(e)
            consecutiveFailures = if (unavailable) consecutiveFailures + 1 else 0
            if (_state.value.hasLoadedOnce) {
                if (manually && consecutiveFailures >= 2) {
                    showBanner()
                }
            } else {
                _state.update {
                    it.copy(errorMessage = e.message ?: "No se pudieron cargar los datos.")
                }
            }
        } finally {
            isRefreshing = false
        }
    }

    fun resetOnLogout() {
        bannerDismissJob?.cancel()
        lastAttemptMs = 0L
        consecutiveFailures = 0
        _state.value = DebtsUiState()
    }

    private fun showBanner() {
        bannerDismissJob?.cancel()
        _state.update {
            it.copy(refreshBannerMessage = "No se pudo actualizar. Mostrando últimos datos guardados.")
        }
        bannerDismissJob = scope.launch {
            delay(4_000L)
            _state.update { it.copy(refreshBannerMessage = null) }
        }
    }
}
