package br.com.encontreinashopee.feature.offers

import br.com.encontreinashopee.core.common.UiError
import br.com.encontreinashopee.domain.model.Offer
import java.text.Normalizer

data class OffersUiState(
    val offers: List<Offer> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: UiError? = null
) {
    /** Ofertas filtradas pela busca, ignorando maiúsculas e acentos. */
    val visibleOffers: List<Offer>
        get() {
            val term = query.normalizedForSearch()
            if (term.isEmpty()) return offers
            return offers.filter { it.title.normalizedForSearch().contains(term) }
        }
}

private val DIACRITICS = "\\p{Mn}+".toRegex()

internal fun String.normalizedForSearch(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(DIACRITICS, "")
