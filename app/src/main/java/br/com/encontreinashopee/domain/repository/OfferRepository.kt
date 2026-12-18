package br.com.encontreinashopee.domain.repository

import br.com.encontreinashopee.domain.model.Offer

interface OfferRepository {
    suspend fun getOffers(): Result<List<Offer>>
}
