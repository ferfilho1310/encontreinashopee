package br.com.encontreinashopee.feature.offers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.encontreinashopee.core.analytics.AnalyticsTracker
import br.com.encontreinashopee.core.common.toUiError
import br.com.encontreinashopee.domain.model.Offer
import br.com.encontreinashopee.domain.usecase.GetOffersUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OffersViewModel(
    private val getOffers: GetOffersUseCase,
    private val tracker: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(OffersUiState())
    val uiState: StateFlow<OffersUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(refreshing = false)
    }

    fun refresh() = load(refreshing = true)

    fun retry() = load(refreshing = false)

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onOfferClick(offer: Offer) {
        tracker.trackOfferClick(offer)
    }

    /** Chamado depois que a interface mostra o erro de atualização num snackbar. */
    fun onErrorShown() {
        _uiState.update { it.copy(error = null) }
    }

    private fun load(refreshing: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !refreshing && it.offers.isEmpty(),
                    isRefreshing = refreshing,
                    error = null
                )
            }
            getOffers()
                .onSuccess { offers ->
                    _uiState.update { it.copy(offers = offers, isLoading = false, isRefreshing = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, error = throwable.toUiError())
                    }
                }
        }
    }
}
