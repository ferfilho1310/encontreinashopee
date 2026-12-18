package br.com.encontreinashopee.domain.usecase

import br.com.encontreinashopee.domain.model.Offer
import br.com.encontreinashopee.domain.repository.OfferRepository

/** Devolve as ofertas sem ids repetidos, da mais nova para a mais antiga. */
class GetOffersUseCase(private val repository: OfferRepository) {
    suspend operator fun invoke(): Result<List<Offer>> =
        repository.getOffers().map { offers -> offers.distinctBy { it.id }.sortedByDescending { it.id } }
}
