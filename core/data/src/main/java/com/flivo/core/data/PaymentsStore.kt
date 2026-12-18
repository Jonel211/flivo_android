package com.flivo.core.data

import com.flivo.core.network.PaymentApi
import com.flivo.core.network.PaymentService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PaymentsUiState(
    val pagosApi: List<PaymentApi> = emptyList(),
    val hasLoadedOnce: Boolean = false,
    val errorMessage: String? = null,
    val refreshBannerMessage: String? = null
)

class PaymentsStore(
    private val paymentService: PaymentService
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(PaymentsUiState())
    val state: StateFlow<PaymentsUiState> = _state.asStateFlow()

    private var isRefreshing = false
    private var lastAttemptMs: Long = 0L
    private var consecutiveFailures = 0
    private var bannerDismissJob: Job? = null

    suspend fun refresh(manually: Boolean = false) {
        if (isRefreshing) return
        val now = System.currentTimeMillis()
        if (!manually && lastAttemptMs > 0 && now - lastAttemptMs < RefreshPolicy.MINIMUM_INTERVAL_MS) return

        isRefreshing = true
        lastAttemptMs = now

        try {
            val payments = paymentService.fetchMyPayments()
            consecutiveFailures = 0
            bannerDismissJob?.cancel()
            _state.update {
                it.copy(
                    pagosApi = payments,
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
                    it.copy(errorMessage = e.message ?: "No se pudieron cargar los pagos.")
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
        _state.value = PaymentsUiState()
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
