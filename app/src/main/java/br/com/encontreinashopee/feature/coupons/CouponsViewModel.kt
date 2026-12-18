package br.com.encontreinashopee.feature.coupons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.encontreinashopee.core.analytics.AnalyticsTracker
import br.com.encontreinashopee.core.common.UiError
import br.com.encontreinashopee.core.common.toUiError
import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.domain.usecase.GetCouponsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CouponsUiState(
    val coupons: List<Coupon> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: UiError? = null
)

class CouponsViewModel(
    private val getCoupons: GetCouponsUseCase,
    private val tracker: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(CouponsUiState())
    val uiState: StateFlow<CouponsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(refreshing = false)
    }

    fun refresh() = load(refreshing = true)

    fun retry() = load(refreshing = false)

    fun onCouponClick(coupon: Coupon) {
        tracker.trackCouponClick(coupon)
    }

    fun onErrorShown() {
        _uiState.update { it.copy(error = null) }
    }

    private fun load(refreshing: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !refreshing && it.coupons.isEmpty(),
                    isRefreshing = refreshing,
                    error = null
                )
            }
            getCoupons()
                .onSuccess { coupons ->
                    _uiState.update { it.copy(coupons = coupons, isLoading = false, isRefreshing = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, error = throwable.toUiError())
                    }
                }
        }
    }
}
